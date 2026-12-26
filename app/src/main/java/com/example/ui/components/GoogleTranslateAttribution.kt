package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CaptionScreen

/** Official unmodified white badge on a stable dark background. */
@Composable
internal fun GoogleTranslateAttribution(modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = CaptionScreen, shape = RoundedCornerShape(4.dp)) {
        Image(
            painter = painterResource(R.drawable.google_translate_attribution),
            contentDescription = "Powered by Google Translate",
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp).size(width = 154.dp, height = 14.dp)
        )
    }
}
