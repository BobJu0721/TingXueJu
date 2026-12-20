package com.aichat.app

import com.aichat.app.data.AppSettings
import kotlinx.coroutines.flow.first

internal suspend fun AppContainer.confirmFakeEndpoint(input: AppSettings): AppSettings {
    val id = java.util.UUID.randomUUID().toString()
    settingsRepository.bind(null, id, "Fixture", input.customBaseUrl, "test", true, secretStore)
    settingsRepository.chooseModel(settingsRepository.settings.first(), input.model.ifBlank { "test" })
    return settingsRepository.settings.first()
}
