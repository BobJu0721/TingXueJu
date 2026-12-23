package com.aichat.app

import android.app.Application
import kotlinx.coroutines.flow.first
import com.aichat.app.data.AppSettings
import com.aichat.app.data.Provider
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import com.aichat.app.data.AppDatabase
import com.aichat.app.data.AppearanceRepository
import com.aichat.app.data.ConversationRepository
import com.aichat.app.data.ProfileRepository
import com.aichat.app.data.SecretStore
import com.aichat.app.data.SettingsRepository
import com.aichat.app.data.WorldInfoRepository
import com.aichat.app.launcher.AndroidLauncherGateway
import com.aichat.app.launcher.LauncherIconController
import com.aichat.app.domain.DraftUserReplyUseCase
import com.aichat.app.domain.ListModelsUseCase
import com.aichat.app.domain.OrganizeProfileUseCase
import com.aichat.app.domain.OrganizeWorldSetUseCase
import com.aichat.app.domain.SaveImportedWorldSetUseCase
import com.aichat.app.domain.StreamConversationUseCase
import com.aichat.app.domain.SummarizeConversationUseCase
import com.aichat.app.network.AiApiClient

class AIChatApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}

/**
 * 依賴容器。
 *
 * [database] 只是為了讓測試能注入隔離的資料庫；正式路徑沿用 [AppDatabase.get] 的單例。
 */
class AppContainer(
    context: Context,
    database: AppDatabase = AppDatabase.get(context.applicationContext),
    apiClient: AiApiClient? = null,
) {
    val appContext: Context = context.applicationContext
    val appScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)
    private val dao = database.chatDao()

    val conversationRepository = ConversationRepository(dao)
    val profileRepository = ProfileRepository(dao)
    val worldInfoRepository = WorldInfoRepository(dao)
    val settingsRepository = SettingsRepository(appContext)
    val appearanceRepository = AppearanceRepository(appContext)
    val launcherIconController by lazy {
        LauncherIconController(
            gateway = AndroidLauncherGateway(appContext),
            readStoredId = appearanceRepository::readStoredLauncherIconId,
            writeStoredId = appearanceRepository::setLauncherIconId,
        )
    }
    val secretStore by lazy { SecretStore(appContext) }
    suspend fun endpointKey(expected: AppSettings, listing: Boolean = false): String {
        if (!listing && expected.model.isBlank()) return ""
        if (settingsRepository.settings.first() != expected) return ""
        val key = if (expected.provider == Provider.CUSTOM) {
            if (expected.endpointId.isBlank() || expected.credentialVersion.isBlank() || expected.customBaseUrl.isBlank()) return ""
            secretStore.getCustomEndpointPreset(com.aichat.app.data.boundStorageId(
                expected.endpointId, expected.credentialVersion, expected.customBaseUrl))
        } else secretStore.get(expected.provider)
        return if (settingsRepository.settings.first() == expected) key else ""
    }

    val api by lazy {
        (apiClient ?: AiApiClient()).also { client ->
            client.checkEndpoint = { expected, key, listing ->
                check(key.isNotBlank() && endpointKey(expected, listing) == key) { "API 設定已變更，請重新操作。" }
            }
        }
    }
    val listModelsUseCase by lazy { ListModelsUseCase(api) }
    val organizeProfileUseCase by lazy { OrganizeProfileUseCase(api) }
    val organizeWorldSetUseCase by lazy { OrganizeWorldSetUseCase(api) }
    val saveImportedWorldSetUseCase by lazy { SaveImportedWorldSetUseCase(worldInfoRepository) }
    val streamConversationUseCase by lazy { StreamConversationUseCase(conversationRepository, profileRepository, worldInfoRepository, api) }
    val summarizeConversationUseCase by lazy { SummarizeConversationUseCase(conversationRepository, api) }
    val draftUserReplyUseCase by lazy { DraftUserReplyUseCase(conversationRepository, profileRepository, worldInfoRepository, api) }
}

class AppViewModelFactory(private val appContainer: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: androidx.lifecycle.viewmodel.CreationExtras): T {
        return when {
            modelClass.isAssignableFrom(ChatViewModel::class.java) -> ChatViewModel(appContainer, extras.createSavedStateHandle()) as T
            modelClass.isAssignableFrom(BranchTreeViewModel::class.java) -> BranchTreeViewModel(appContainer, extras.createSavedStateHandle()) as T
            else -> create(modelClass)
        }
    }
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(ChatViewModel::class.java) -> ChatViewModel(appContainer)
        modelClass.isAssignableFrom(BranchTreeViewModel::class.java) -> BranchTreeViewModel(appContainer)
        modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(appContainer)
        modelClass.isAssignableFrom(ProfilesViewModel::class.java) -> ProfilesViewModel(appContainer)
        modelClass.isAssignableFrom(WorldSetsViewModel::class.java) -> WorldSetsViewModel(appContainer)
        modelClass.isAssignableFrom(NewChatViewModel::class.java) -> NewChatViewModel(appContainer)
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    } as T
}
