package com.example

import com.example.update.AppUpdate
import java.io.IOException
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppUpdateTest {
    private val location = "https://updates.example.com/mobilesub/latest.json".toHttpUrl()
    private val packageName = "com.thanadet.mobilesub"
    private val valid = """
        {
          "schemaVersion": 1,
          "packageName": "$packageName",
          "versionCode": 100,
          "versionName": "0.1.0",
          "minSdk": 29,
          "apkUrl": "https://updates.example.com/mobilesub/MobileSub-100.apk",
          "bytes": 85000000,
          "sha256": "${"09".repeat(32)}",
          "publishedAt": "2026-12-26T12:00:00.000Z"
        }
    """.trimIndent()

    @Test
    fun manifestSuppliesVersionAndDownloadIntegrity() {
        val release = AppUpdate.parseManifest(valid, location, packageName)
        assertEquals(100L, release.versionCode)
        assertEquals("0.1.0", release.versionName)
        assertEquals(85_000_000L, release.bytes)
        assertEquals("09".repeat(32), release.sha256)
    }

    @Test
    fun installerRejectsWrongOriginPackageAndChecksum() {
        val invalid = listOf(
            valid.replace("https://updates.example.com/mobilesub/MobileSub", "http://updates.example.com/mobilesub/MobileSub"),
            valid.replace("https://updates.example.com/mobilesub/MobileSub", "https://other.example.com/mobilesub/MobileSub"),
            valid.replace(packageName, "com.example.other"),
            valid.replace("09".repeat(32), "00"),
            valid.replace("85000000", "0"),
        )
        invalid.forEach { manifest ->
            assertThrows(IOException::class.java) { AppUpdate.parseManifest(manifest, location, packageName) }
        }
    }
}
