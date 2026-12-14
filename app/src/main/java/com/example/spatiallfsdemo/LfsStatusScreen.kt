package com.example.spatiallfsdemo

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.security.MessageDigest
import java.util.Locale

const val EXPECTED_SIZE = 2097152
const val EXPECTED_SHA256 = "c34e2e04a6fb7af4eddd6749599e5575f6b4b1d8e930f60fe24eebe0cc8a44ff"

private const val LFS_POINTER_PREFIX = "version https://git-lfs.github.com/spec/v1"

private data class AssetCheck(val title: String, val detail: String, val pass: Boolean)

private fun checkAsset(context: Context): AssetCheck {
    val bytes = context.assets.open("sample_cube.glb").use { it.readBytes() }
    val prefixBytes = LFS_POINTER_PREFIX.toByteArray(Charsets.US_ASCII)
    if (bytes.size >= prefixBytes.size && bytes.copyOfRange(0, prefixBytes.size).contentEquals(prefixBytes)) {
        return AssetCheck(
            title = "FAIL: LFS Pointer File Detected (NOT restored)",
            detail = "${bytes.size} bytes",
            pass = false,
        )
    }
    val magicOk = bytes.size >= 4 &&
        bytes.copyOfRange(0, 4).toString(Charsets.US_ASCII) == "glTF"
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    val hex = digest.joinToString(separator = "") { "%02x".format(it) }
    if (magicOk && bytes.size == EXPECTED_SIZE && hex == EXPECTED_SHA256) {
        val mb = bytes.size / (1024.0 * 1024.0)
        val mbText = String.format(Locale.US, "%.2f", mb)
        return AssetCheck(
            title = "PASS: LFS Binary Restored",
            detail = "${bytes.size} bytes / $mbText MB\nSHA-256 ${hex.take(16)}",
            pass = true,
        )
    }
    return AssetCheck(
        title = "FAIL: Size/Hash Mismatch",
        detail = "${bytes.size} bytes",
        pass = false,
    )
}

@Composable
fun LfsStatusScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val check = remember { checkAsset(context) }
    val background = if (check.pass) Color(0xFF1B5E20) else Color(0xFFB71C1C)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(background)
            .padding(32.dp),
    ) {
        BasicText(
            text = check.title,
            style = TextStyle(
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        BasicText(
            text = check.detail,
            modifier = Modifier.padding(top = 24.dp),
            style = TextStyle(
                color = Color.White,
                fontSize = 22.sp,
            ),
        )
    }
}
