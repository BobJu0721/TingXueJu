package com.aichat.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.MutablePreferences
import java.util.UUID
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

internal val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val revision = stringPreferencesKey("endpoint_revision")
        val endpointId = stringPreferencesKey("active_preset")
        fun providerModel(provider: Provider) = stringPreferencesKey("model_$provider")
        val provider = stringPreferencesKey("provider")
        val customBaseUrl = stringPreferencesKey("custom_base_url")
        val cloudflareAccountId = stringPreferencesKey("cloudflare_account_id")
        val model = stringPreferencesKey("model")
        val darkTheme = booleanPreferencesKey("dark_theme")
        val language = stringPreferencesKey("language")
        val customEndpointPresets = stringPreferencesKey("custom_endpoint_presets")
    }

    private fun Preferences.presets() = decodeCustomEndpointPresets(this[Keys.customEndpointPresets].orEmpty())

    private fun Preferences.readSettings(): AppSettings {
        val provider = Provider.fromId(this[Keys.provider])
        val custom = provider == Provider.CUSTOM
        val id = this[Keys.endpointId]
        val legacyUrl = if (custom && id == null) canonicalEndpoint(this[Keys.customBaseUrl].orEmpty()) else null
        val preset = if (!custom) null else presets().singleOrNull {
            if (id != null) it.id == id else it.baseUrl.isNotEmpty() && it.baseUrl == legacyUrl
        }
        return AppSettings(
            provider = provider,
            endpointId = preset?.id.orEmpty(),
            endpointRevision = this[Keys.revision].orEmpty(),
            credentialVersion = preset?.credentialVersion.orEmpty(),
            customBaseUrl = preset?.baseUrl.orEmpty(),
            cloudflareAccountId = this[Keys.cloudflareAccountId].orEmpty(),
            model = if (custom) preset?.model.orEmpty() else this[Keys.model] ?: provider.defaultModel,
            darkTheme = this[Keys.darkTheme] ?: false,
            language = AppLanguage.fromId(this[Keys.language]),
        )
    }

    val settings = context.dataStore.data.map { it.readSettings() }
    val customEndpointPresets = context.dataStore.data.map { it.presets() }

    private fun MutablePreferences.changeEndpoint() {
        this[Keys.revision] = UUID.randomUUID().toString()
    }

    suspend fun appearance(dark: Boolean, language: AppLanguage) {
        context.dataStore.edit {
            it[Keys.darkTheme] = dark
            it[Keys.language] = language.name
        }
    }

    /** Updates only the language key without modifying dark_theme or endpoint revision. */
    suspend fun saveLanguage(language: AppLanguage) {
        context.dataStore.edit {
            it[Keys.language] = language.name
        }
    }

    suspend fun save(settings: AppSettings) {
        context.dataStore.edit { p ->
            val old = p.readSettings()
            if (old.provider != Provider.CUSTOM) p[Keys.providerModel(old.provider)] = old.model
            p[Keys.provider] = settings.provider.name
            p[Keys.endpointId] = settings.endpointId
            p[Keys.customBaseUrl] = settings.customBaseUrl
            p[Keys.cloudflareAccountId] = settings.cloudflareAccountId
            p[Keys.model] = settings.model
            p[Keys.darkTheme] = settings.darkTheme
            p[Keys.language] = settings.language.name
            p.changeEndpoint()
        }
    }

    suspend fun builtin(provider: Provider, account: String, key: String, activate: Boolean, secrets: SecretStore) {
        require(provider != Provider.CUSTOM)
        context.dataStore.edit { p ->
            val old = p.readSettings()
            if (key.isNotBlank()) secrets.put(provider, key.trim())
            if (provider == Provider.CLOUDFLARE) p[Keys.cloudflareAccountId] = account
            if (activate) {
                if (old.provider != Provider.CUSTOM) p[Keys.providerModel(old.provider)] = old.model
                p[Keys.provider] = provider.name
                p[Keys.model] = p[Keys.providerModel(provider)] ?: provider.defaultModel
            }
            if (activate || old.provider == provider) p.changeEndpoint()
        }
    }

    suspend fun chooseModel(expected: AppSettings, model: String) {
        context.dataStore.edit { p ->
            check(p.readSettings() == expected)
            if (expected.provider == Provider.CUSTOM) {
                val presets = p.presets()
                val preset = presets.single { it.id == expected.endpointId && it.confirmed }
                p[Keys.customEndpointPresets] = encodeCustomEndpointPresets(upsertCustomEndpointPreset(presets, preset.copy(model = model)))
            } else {
                p[Keys.model] = model
                p[Keys.providerModel(expected.provider)] = model
            }
            p.changeEndpoint()
        }
    }

    suspend fun bind(
        expected: CustomEndpointPreset?, id: String, name: String, url: String, key: String,
        activate: Boolean, secrets: SecretStore, confirmLegacy: Boolean = false,
    ) {
        val destination = canonicalEndpoint(url) ?: error("Invalid endpoint")
        require(name.isNotBlank() && id.isNotBlank() && ':' !in id)
        var obsolete: String? = null
        context.dataStore.edit { p ->
            val presets = p.presets()
            val old = presets.singleOrNull { it.id == id }
            check(old == expected && presets.count { it.id == id } <= 1)
            val same = old?.baseUrl == destination
            val active = p.readSettings()
            val rotate = key.isNotBlank() || confirmLegacy
            val credential = if (key.isNotBlank()) key.trim() else {
                check(old != null && same && old.confirmed != confirmLegacy)
                secrets.getCustomEndpointPreset(old.storageId).also { check(it.isNotBlank()) }
            }
            val version = if (rotate) UUID.randomUUID().toString() else checkNotNull(old).credentialVersion
            val updated = CustomEndpointPreset(id, name.trim(), destination, version, if (same) old?.model.orEmpty() else "")
            if (rotate) {
                secrets.putCustomEndpointPreset(updated.storageId, credential)
                check(secrets.getCustomEndpointPreset(updated.storageId) == credential)
                obsolete = old?.storageId
            }
            p[Keys.customEndpointPresets] = encodeCustomEndpointPresets(upsertCustomEndpointPreset(presets, updated))
            if (activate || active.endpointId == id) {
                if (active.provider != Provider.CUSTOM) p[Keys.providerModel(active.provider)] = active.model
                p[Keys.provider] = Provider.CUSTOM.name
                p[Keys.endpointId] = id
                p[Keys.customBaseUrl] = destination
                p.changeEndpoint()
            }
        }
        obsolete?.let { secrets.removeCustomEndpointPreset(it) }
        secrets.removeLegacySharedKey()
    }

    suspend fun deleteCustomEndpointPreset(id: String, secrets: SecretStore) {
        var removed: CustomEndpointPreset? = null
        context.dataStore.edit { p ->
            val presets = p.presets()
            removed = presets.singleOrNull { it.id == id }
            val active = p.readSettings()
            if (active.provider == Provider.CUSTOM && (active.endpointId.isEmpty() || active.endpointId == id)) {
                p[Keys.endpointId] = ""
                p[Keys.customBaseUrl] = ""
                p.changeEndpoint()
            }
            p[Keys.customEndpointPresets] = encodeCustomEndpointPresets(removeCustomEndpointPreset(presets, id))
        }
        removed?.let { secrets.removeCustomEndpointPreset(it.storageId) }
    }

    companion object {
        fun upsertCustomEndpointPreset(presets: List<CustomEndpointPreset>, preset: CustomEndpointPreset): List<CustomEndpointPreset> =
            presets
                .filterNot { it.id == preset.id }
                .plus(preset.copy(name = preset.name.trim(), baseUrl = requireNotNull(canonicalEndpoint(preset.baseUrl))))

        fun removeCustomEndpointPreset(presets: List<CustomEndpointPreset>, id: String): List<CustomEndpointPreset> =
            presets.filterNot { it.id == id }

        fun encodeCustomEndpointPresets(presets: List<CustomEndpointPreset>): String {
            val array = JSONArray()
            presets.forEach {
                array.put(JSONObject().put("id", it.id).put("name", it.name).put("baseUrl", it.baseUrl)
                    .put("version", it.credentialVersion).put("model", it.model))
            }
            return array.toString()
        }

        fun decodeCustomEndpointPresets(value: String): List<CustomEndpointPreset> =
            runCatching {
                val array = JSONArray(value.ifBlank { "[]" })
                List(array.length()) { index ->
                    val item = array.getJSONObject(index)
                    CustomEndpointPreset(
                        id = item.optString("id"),
                        name = item.optString("name"),
                        baseUrl = canonicalEndpoint(item.optString("baseUrl")).orEmpty(),
                        credentialVersion = item.optString("version"),
                        model = item.optString("model"),
                    )
                }.filter { it.id.isNotBlank() && it.name.isNotBlank() }
            }.getOrDefault(emptyList())
    }
}

internal fun canonicalEndpoint(value: String): String? {
    val url = value.trim().toHttpUrlOrNull() ?: return null
    if (url.username.isNotEmpty() || url.password.isNotEmpty() || url.query != null || url.fragment != null) return null
    return url.toString().trimEnd('/')
}
