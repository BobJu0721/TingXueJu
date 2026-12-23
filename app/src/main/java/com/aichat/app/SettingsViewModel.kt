package com.aichat.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.AppSettings
import com.aichat.app.data.AppThemeId
import com.aichat.app.data.AppearanceLoadState
import com.aichat.app.data.AppearancePreferences
import com.aichat.app.data.CustomEndpointPreset
import com.aichat.app.data.DisplayMode
import com.aichat.app.data.Provider
import com.aichat.app.data.SecretStore
import com.aichat.app.launcher.LauncherIconState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val customEndpointPresets: List<CustomEndpointPreset> = emptyList(),
    val models: List<String> = emptyList(),
    val isLoadingModels: Boolean = false,
    val error: UiError? = null,
    val savedKeyIds: Set<String> = emptySet(),
)

class SettingsViewModel(private val appContainer: AppContainer) : ViewModel() {
    private val settingsRepository = appContainer.settingsRepository
    private val appearanceRepository = appContainer.appearanceRepository
    private val launcherIconController = appContainer.launcherIconController
    private val secretStore = appContainer.secretStore
    private val listModels by lazy { appContainer.listModelsUseCase }

    private val settings = settingsRepository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    private val customEndpointPresets = settingsRepository.customEndpointPresets.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val appearanceLoadState: StateFlow<AppearanceLoadState> = appearanceRepository.appearanceState
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppearanceLoadState.Loading)

    val appearance: StateFlow<AppearancePreferences> = appearanceRepository.appearance
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppearancePreferences())

    private val _appearanceError = MutableStateFlow<String?>(null)
    val appearanceError: StateFlow<String?> = _appearanceError.asStateFlow()

    val launcherIconState: StateFlow<LauncherIconState> = launcherIconController.state

    private val _models = MutableStateFlow<List<String>>(emptyList())
    private val _isLoadingModels = MutableStateFlow(false)
    private val _error = MutableStateFlow<UiError?>(null)
    private val _savedKeyIds = MutableStateFlow<Set<String>>(emptySet())
    private val _navigationEvents = MutableSharedFlow<Screen>()
    val navigationEvents = _navigationEvents.asSharedFlow()
    private val endpointConfiguration = combine(settings, customEndpointPresets, _savedKeyIds) { settings, presets, savedKeyIds ->
        Triple(settings, presets, savedKeyIds)
    }
    val uiState = combine(endpointConfiguration, _models, _isLoadingModels, _error) { configuration, models, isLoadingModels, error ->
        SettingsUiState(configuration.first, configuration.second, models, isLoadingModels, error, configuration.third)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsUiState())

    init {
        viewModelScope.launch { _savedKeyIds.value = secretStore.savedKeyIds() }
        reconcileLauncherIcon()
    }

    fun clearError() { _error.value = null }
    fun clearAppearanceError() { _appearanceError.value = null }

    fun openApiSettings() {
        viewModelScope.launch {
            _navigationEvents.emit(Screen.API_SETTINGS)
        }
    }

    fun openPersonalization() {
        reconcileLauncherIcon()
        viewModelScope.launch {
            _navigationEvents.emit(Screen.PERSONALIZATION)
        }
    }

    fun closeApiSettings() {
        viewModelScope.launch {
            _navigationEvents.emit(Screen.SETTINGS)
        }
    }

    fun saveLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.saveLanguage(language)
        }
    }

    fun selectTheme(themeId: AppThemeId) {
        _appearanceError.value = null
        appContainer.appScope.launch {
            runCatching { appearanceRepository.setThemeId(themeId) }
                .onFailure { err ->
                    _appearanceError.value = settings.value.language.pick(
                        "無法保存主題設定：${err.message ?: err.javaClass.simpleName}",
                        "无法保存主题设置：${err.message ?: err.javaClass.simpleName}",
                    )
                }
        }
    }

    fun selectDisplayMode(mode: DisplayMode) {
        _appearanceError.value = null
        appContainer.appScope.launch {
            runCatching { appearanceRepository.setDisplayMode(mode) }
                .onFailure { err ->
                    _appearanceError.value = settings.value.language.pick(
                        "無法保存顯示模式：${err.message ?: err.javaClass.simpleName}",
                        "无法保存显示模式：${err.message ?: err.javaClass.simpleName}",
                    )
                }
        }
    }

    fun selectLauncherIcon(iconId: String) {
        // Executed on appScope so leaving PersonalizationScreen mid-switch cannot abort the system call.
        appContainer.appScope.launch {
            launcherIconController.select(iconId)
        }
    }

    fun reconcileLauncherIcon() {
        appContainer.appScope.launch {
            launcherIconController.reconcile()
        }
    }

    fun saveAppearanceSettings(darkTheme: Boolean, language: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.appearance(darkTheme, language)
        }
    }

    fun saveBuiltInEndpoint(provider: Provider, apiKey: String, cloudflareAccountId: String = "", makeActive: Boolean) {
        if (provider == Provider.CUSTOM) return
        val accountId = cloudflareAccountId.trim()
        if (provider == Provider.CLOUDFLARE && accountId.isBlank()) return
        updateEndpoint(makeActive) { settingsRepository.builtin(provider, accountId, apiKey, makeActive, secretStore) }
    }

    private var sequence = 0L
    private var loading: kotlinx.coroutines.Job? = null

    private fun updateEndpoint(leave: Boolean, action: suspend () -> Unit) {
        sequence++
        loading?.cancel()
        _isLoadingModels.value = false
        _models.value = emptyList()
        _error.value = null
        viewModelScope.launch {
            try {
                action()
                _savedKeyIds.value = secretStore.savedKeyIds()
                if (leave) _navigationEvents.emit(Screen.SETTINGS)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                val l = settings.value.language
                _error.value = UiError(l.pick("無法保存端點", "无法保存端点"),
                    l.pick("請核對完整網址並重新輸入金鑰。", "请核对完整网址并重新输入密钥。"), "")
            }
        }
    }

    fun saveCustomEndpoint(expected: CustomEndpointPreset?, id: String, name: String, baseUrl: String,
                           apiKey: String, makeActive: Boolean, confirm: Boolean = false) =
        updateEndpoint(makeActive) {
            settingsRepository.bind(expected, id, name, baseUrl, apiKey, makeActive, secretStore, confirm)
        }

    fun deleteCustomEndpoint(id: String) = updateEndpoint(false) {
        settingsRepository.deleteCustomEndpointPreset(id, secretStore)
    }

    fun refreshModels() {
        val request = ++sequence
        val current = settings.value
        loading?.cancel()
        _models.value = emptyList()
        _isLoadingModels.value = true
        loading = viewModelScope.launch {
            try {
                val key = appContainer.endpointKey(current, listing = true)
                if (key.isBlank()) throw java.io.IOException(current.language.pick(
                    "請確認端點並輸入 API Key。", "请确认端点并输入 API Key。"))
                val models = listModels(current, key)
                if (request == sequence && current == settings.value) _models.value = models
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                if (request == sequence && current == settings.value)
                    _error.value = mapError(e, current.language.pick("無法載入模型", "无法载入模型"), current.language)
            } finally {
                if (request == sequence) _isLoadingModels.value = false
            }
        }
    }

    fun chooseModel(model: String) {
        val current = settings.value
        if (model.isBlank()) return
        updateEndpoint(false) {
            settingsRepository.chooseModel(current, model.trim())
            _navigationEvents.emit(Screen.CHAT)
        }
    }
}
