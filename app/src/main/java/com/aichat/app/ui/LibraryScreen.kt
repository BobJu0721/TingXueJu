package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.DOCUMENT_TYPES
import com.aichat.app.ImportTarget
import com.aichat.app.ProfilesViewModel
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.ProfileEntity
import com.aichat.app.data.ProfileType
import com.aichat.app.pick
import com.aichat.app.ui.design.LocalAppTheme

@Composable
internal fun LibraryScreen(
    onOpenWorldSets: () -> Unit,
    profilesViewModel: ProfilesViewModel,
    onRootSelected: (com.aichat.app.Screen) -> Unit,
    language: AppLanguage,
    showBottomBar: Boolean = true,
) {
    val personas by profilesViewModel.personas.collectAsStateWithLifecycle()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { profilesViewModel.importDocument(it, ImportTarget.PERSONA) }
    }
    var pendingDelete by remember { mutableStateOf<ProfileEntity?>(null) }
    val theme = LocalAppTheme.current

    theme.libraryLayoutRenderer.Render(
        personas = personas,
        language = language,
        onOpenWorldSets = onOpenWorldSets,
        onImportPersona = { launcher.launch(DOCUMENT_TYPES) },
        onAddPersona = { profilesViewModel.newProfile(ProfileType.PERSONA) },
        onEditPersona = { profilesViewModel.editProfile(it) },
        onRequestDeletePersona = { pendingDelete = it },
    )

    pendingDelete?.let { profile ->
        DeleteConfirmDialog(
            title = language.pick("刪除 Persona", "删除 Persona"),
            message = profile.name,
            language = language,
            onConfirm = {
                profilesViewModel.deleteProfile(profile)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}
