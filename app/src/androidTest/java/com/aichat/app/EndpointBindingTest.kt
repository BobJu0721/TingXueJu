package com.aichat.app

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ApplicationProvider
import com.aichat.app.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class EndpointBindingTest {
    @Test fun legacySelectionRequiresExplicitConfirmationAndDoesNotBorrowSharedKey() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val app = AppContainer(context)
        val repo = app.settingsRepository
        val original = context.dataStore.data.first()
        val url = "https://legacy.invalid/v1"
        val a = CustomEndpointPreset("fixture-a", "A", url)
        val b = CustomEndpointPreset("fixture-b", "B", url)
        suspend fun seed(presets: List<CustomEndpointPreset>) {
            context.dataStore.edit { p ->
                p.clear()
                p[stringPreferencesKey("provider")] = Provider.CUSTOM.name
                p[stringPreferencesKey("custom_base_url")] = url
                p[stringPreferencesKey("custom_endpoint_presets")] = SettingsRepository.encodeCustomEndpointPresets(presets)
            }
        }
        try {
            app.secretStore.put(Provider.CUSTOM, "fake-shared")
            app.secretStore.putCustomEndpointPreset(a.id, "fake-a")
            seed(listOf(a, b))
            assertEquals("", repo.settings.first().endpointId)
            assertTrue(runCatching { repo.bind(b, b.id, "B", url, "", true, app.secretStore, true) }.isFailure)
            seed(listOf(a))
            assertEquals(a.id, repo.settings.first().endpointId)
            assertEquals("", app.endpointKey(repo.settings.first(), true))
            assertTrue(runCatching { repo.bind(a, a.id, "A", "$url/other", "", true, app.secretStore, true) }.isFailure)
            repo.bind(a, a.id, "A", url, "", true, app.secretStore, true)
            assertEquals("fake-a", app.endpointKey(repo.settings.first(), true))
            assertTrue(runCatching { repo.bind(a, a.id, "A", url, "", true, app.secretStore, true) }.isFailure)
            val confirmed = repo.customEndpointPresets.first().single()
            seed(listOf(confirmed.copy(baseUrl = "$url/other")))
            assertEquals("", app.endpointKey(repo.settings.first(), true))
            app.secretStore.removeCustomEndpointPreset(confirmed.storageId)
        } finally {
            context.dataStore.updateData { original }
        }
    }

    @Test fun sameAddressDoesNotShareKeysOrModels() = runBlocking {
        val app = AppContainer(ApplicationProvider.getApplicationContext<Context>())
        val store = app.settingsRepository
        val old = store.settings.first()
        val url = "https://example.invalid/V1"
        val a = java.util.UUID.randomUUID().toString()
        val b = java.util.UUID.randomUUID().toString()
        suspend fun preset(id: String) = store.customEndpointPresets.first().single { it.id == id }
        try {
            for (id in listOf(a, b)) {
                store.bind(null, id, id, url, "fake-$id", true, app.secretStore)
                assertEquals("", app.endpointKey(store.settings.first()))
                store.chooseModel(store.settings.first(), "model-$id")
            }
            val stale = store.settings.first()
            store.bind(preset(a), a, "rename", url, "", true, app.secretStore)
            val current = store.settings.first()
            assertEquals("model-$a", current.model)
            assertEquals("fake-$a", app.endpointKey(current))
            assertEquals("", app.endpointKey(stale))
            assertTrue(runCatching { store.bind(preset(a), a, a, "$url/other", "", true, app.secretStore) }.isFailure)
            store.deleteCustomEndpointPreset(b, app.secretStore)
            assertEquals("fake-$a", app.endpointKey(current))
            store.deleteCustomEndpointPreset(a, app.secretStore)
            assertEquals("", app.endpointKey(store.settings.first(), true))
            for (p in listOf(Provider.OPENROUTER, Provider.GROQ)) {
                store.builtin(p, "", "", true, app.secretStore)
                store.chooseModel(store.settings.first(), "chosen-$p")
            }
            store.builtin(Provider.OPENROUTER, "", "", true, app.secretStore)
            assertEquals("chosen-OPENROUTER", store.settings.first().model)
        } finally {
            store.save(old)
        }
    }
}
