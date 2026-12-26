package com.example.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.BuildConfig
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.ByteString.Companion.toByteString
import org.json.JSONException
import org.json.JSONObject

data class UpdateRelease internal constructor(
    val versionName: String,
    val versionCode: Long,
    val packageName: String,
    val minSdk: Int,
    val apkUrl: HttpUrl,
    val bytes: Long,
    val sha256: String,
)

object AppUpdate {
    private const val PREFS = "mobilesub_update"
    private const val MANIFEST_CACHE = "manifest"
    private const val CACHE_DIRECTORY = "updates"
    private const val WORK_NAME = "mobilesub-update-check"
    private const val APK_TYPE = "application/vnd.android.package-archive"
    private const val MANIFEST_MAX_BYTES = 32L * 1024
    private const val APK_MAX_BYTES = 512L * 1024 * 1024
    private const val MAX_VERSION_CODE = 2_100_000_000L
    private val versionPattern = Regex("[0-9A-Za-z][0-9A-Za-z._+\u002D]{0,63}")
    private val shaPattern = Regex("[a-f0-9]{64}")
    private val manifestUrl = parseHttpsUrl(BuildConfig.UPDATE_MANIFEST_URL)
    private val downloadLock = Mutex()
    private val checkLock = Mutex()
    private val httpClient = OkHttpClient.Builder()
        .followRedirects(false)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    val isConfigured: Boolean get() = manifestUrl != null

    fun schedule(context: Context) {
        if (!isConfigured) return
        val work = PeriodicWorkRequestBuilder<UpdateCheckWorker>(1, TimeUnit.DAYS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, work
        )
    }

    fun cached(context: Context): UpdateRelease? {
        val location = manifestUrl ?: return null
        val raw = prefs(context).getString(MANIFEST_CACHE, null) ?: return null
        return try {
            parseManifest(raw, location, context.packageName).takeIf(::isAvailable)
        } catch (_: IOException) {
            null
        }
    }

    suspend fun check(context: Context): UpdateRelease? = withContext(Dispatchers.IO) {
        val location = manifestUrl ?: return@withContext null
        checkLock.withLock {
            val request = Request.Builder()
                .url(location)
                .header("Cache-Control", "no-cache")
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    prefs(context).edit().remove(MANIFEST_CACHE).apply()
                    return@use null
                }
                if (response.code != 200) throw IOException("Update check failed (HTTP ${response.code})")
                val source = response.body?.source() ?: throw IOException("Empty update manifest")
                if (source.request(MANIFEST_MAX_BYTES + 1)) throw IOException("Update manifest is too large")
                val raw = source.readUtf8()
                val release = parseManifest(raw, location, context.packageName)
                prefs(context).edit().putString(MANIFEST_CACHE, raw).apply()
                release.takeIf(::isAvailable)
            }
        }
    }

    fun installPermissionIntent(context: Context): Intent? {
        if (context.packageManager.canRequestPackageInstalls()) return null
        return Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
    }

    suspend fun downloadAndInstallIntent(context: Context, release: UpdateRelease): Intent =
        withContext(Dispatchers.IO) {
            val location = manifestUrl ?: throw IOException("No update feed is configured")
            if (!isAvailable(release) || release.packageName != context.packageName ||
                !hasSameOrigin(release.apkUrl, location)
            ) {
                throw IOException("The update is not available for this app")
            }
            downloadLock.withLock {
                val directory = File(context.cacheDir, CACHE_DIRECTORY)
                if (!directory.isDirectory && !directory.mkdirs()) {
                    throw IOException("Could not create the update cache")
                }
                val apk = File(directory, "MobileSub-${release.versionCode}.apk")
                if (!apk.isFile || apk.length() != release.bytes || sha256(apk) != release.sha256) {
                    val partial = File.createTempFile("download-", ".apk", directory)
                    try {
                        download(release, partial)
                        verifyPackage(context, release, partial)
                        if (!partial.renameTo(apk)) throw IOException("Could not save the verified update")
                    } finally {
                        partial.delete()
                    }
                } else {
                    verifyPackage(context, release, apk)
                }
                directory.listFiles()?.filter { it.extension == "apk" && it != apk }?.forEach { it.delete() }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
                Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, APK_TYPE)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

    internal fun parseManifest(raw: String, location: HttpUrl, expectedPackage: String): UpdateRelease {
        try {
            val json = JSONObject(raw)
            val schema = json.integer("schemaVersion")
            val packageName = json.text("packageName")
            val versionCode = json.integer("versionCode")
            val versionName = json.text("versionName")
            val minSdk = json.integer("minSdk")
            val url = parseHttpsUrl(json.text("apkUrl"))
            val bytes = json.integer("bytes")
            val digest = json.text("sha256")
            Instant.parse(json.text("publishedAt"))
            if (schema != 1L || packageName != expectedPackage || versionCode !in 1L..MAX_VERSION_CODE ||
                !versionPattern.matches(versionName) || minSdk !in 29L..100L ||
                url == null || !hasSameOrigin(url, location) || !url.encodedPath.endsWith(".apk") ||
                bytes !in 1L..APK_MAX_BYTES || !shaPattern.matches(digest)
            ) {
                throw IOException("Invalid or incompatible update manifest")
            }
            return UpdateRelease(versionName, versionCode, packageName, minSdk.toInt(), url, bytes, digest)
        } catch (e: JSONException) {
            throw IOException("Malformed update manifest", e)
        } catch (e: DateTimeParseException) {
            throw IOException("Invalid update publication time", e)
        }
    }

    private fun JSONObject.integer(key: String): Long = when (val value = get(key)) {
        is Int -> value.toLong()
        is Long -> value
        else -> throw IOException("Expected an integer for ${key}")
    }

    private fun JSONObject.text(key: String): String =
        (get(key) as? String) ?: throw IOException("Expected text for ${key}")

    private fun isAvailable(release: UpdateRelease): Boolean =
        release.versionCode > BuildConfig.VERSION_CODE && release.minSdk <= Build.VERSION.SDK_INT

    private fun parseHttpsUrl(raw: String): HttpUrl? = raw.toHttpUrlOrNull()?.takeIf {
        it.isHttps && it.username.isEmpty() && it.password.isEmpty() && it.fragment == null
    }

    private fun hasSameOrigin(left: HttpUrl, right: HttpUrl): Boolean =
        left.scheme == right.scheme && left.host == right.host && left.port == right.port

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private suspend fun download(release: UpdateRelease, target: File) {
        val request = Request.Builder().url(release.apkUrl).header("Accept-Encoding", "identity").build()
        val digest = MessageDigest.getInstance("SHA-256")
        var bytes = 0L
        httpClient.newCall(request).execute().use { response ->
            if (response.code != 200) throw IOException("APK download failed (HTTP ${response.code})")
            val body = response.body ?: throw IOException("Empty APK download")
            val expected = body.contentLength()
            if (expected >= 0 && expected != release.bytes) throw IOException("APK size does not match the manifest")
            body.byteStream().use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count == -1) break
                        bytes += count
                        if (bytes > release.bytes) throw IOException("APK is larger than expected")
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                    }
                }
            }
        }
        if (bytes != release.bytes || digest.digest().toByteString().hex() != release.sha256) {
            throw IOException("APK failed the SHA-256 or size check")
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count == -1) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().toByteString().hex()
    }

    @Suppress("DEPRECATION")
    private fun verifyPackage(context: Context, release: UpdateRelease, apk: File) {
        val packageManager = context.packageManager
        val flags = PackageManager.GET_SIGNING_CERTIFICATES
        val candidate = packageManager.getPackageArchiveInfo(apk.absolutePath, flags)
            ?: throw IOException("The downloaded file is not a valid signed APK")
        val installed = packageManager.getPackageInfo(context.packageName, flags)
        val candidateSigners = candidate.signingInfo?.apkContentsSigners?.toSet().orEmpty()
        val installedSigners = installed.signingInfo?.apkContentsSigners?.toSet().orEmpty()
        if (candidate.packageName != context.packageName || candidate.longVersionCode != release.versionCode ||
            candidate.versionName != release.versionName || candidate.applicationInfo?.minSdkVersion != release.minSdk ||
            candidateSigners.isEmpty() || candidateSigners != installedSigners
        ) {
            throw IOException("The APK version, package, or signing certificate does not match")
        }
    }
}

class UpdateCheckWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        try {
            AppUpdate.check(applicationContext)
        } catch (_: IOException) {
            // Captions work offline; the next scheduled check will try again.
        }
        return Result.success()
    }
}
