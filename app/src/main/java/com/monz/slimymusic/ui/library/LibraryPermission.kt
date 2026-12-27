package com.monz.slimymusic.ui.library

import android.Manifest.permission.READ_MEDIA_AUDIO
import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

/**
 * Asks for access to music when the screen is first shown without it.
 * Returns a function that asks again.
 */
@Composable
fun rememberLibraryPermissionRequest(viewModel: LibraryViewModel): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(RequestPermission()) { isGranted ->
        viewModel.onPermissionChanged(isGranted)
    }

    LaunchedEffect(Unit) {
        // Checked again here because it may have changed in system settings.
        val isGranted = context.checkSelfPermission(READ_MEDIA_AUDIO) == PERMISSION_GRANTED
        viewModel.onPermissionChanged(isGranted)
        if (!isGranted) {
            launcher.launch(READ_MEDIA_AUDIO)
        }
    }
    return { launcher.launch(READ_MEDIA_AUDIO) }
}
