package com.aichat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.aichat.app.network.ReasoningPolicy
import com.aichat.app.network.reasoningPolicy
import com.aichat.app.network.retiredModelNotice
import java.util.UUID
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.BookSerif

private val MonoLine = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 20.sp)

/** 設定＝條列文字：可選的值直接攤開，不藏在選單裡。 */
@Composable
internal fun SettingsScreen(viewModel: SettingsViewModel, onRootSelected: (Screen) -> Unit, settings: AppSettings, showBottomBar: Boolean = true) =
    WithSpine(showBottomBar, Screen.SETTINGS, settings.language, onRootSelected) {
        var language by remember(settings.language) { mutableStateOf(settings.language) }
        var dark by remember(settings.darkTheme) { mutableStateOf(settings.darkTheme) }
        val lang = settings.language
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { LargeTitleHeader(lang.pick("設定", "设置")) },
            bottomBar = {
                BottomActionBar {
                    PrimaryAction(lang.pick("套用設定", "应用设置"), { viewModel.saveAppearanceSettings(dark, language) }, Modifier.fillMaxWidth())
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
                Entry(onClick = viewModel::openApiSettings, verticalPadding = 22) {
                    Text(
                        lang.pick("API 與端點", "API 与端点"),
                        fontFamily = BookSerif, fontSize = 22.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Note(if (settings.provider == Provider.CUSTOM) lang.pick("自訂端點", "自定义端点") else lang.pick("目前使用：", "当前使用：") + settings.provider.label)
                }
                Column(Modifier.padding(horizontal = PageMargin)) {
                    Spacer(Modifier.height(22.dp))
                    LabeledField(lang.pick("語言", "语言")) {
                        InkTabs(AppLanguage.entries.map { it to it.label }, language, { language = it })
                    }
                    Spacer(Modifier.height(22.dp))
                    ToggleLine(lang.pick("深色模式", "深色模式"), lang.pick("App 自有主題切換", "App 自有主题切换"), dark) { dark = it }
                    Note(
                        lang.pick("API Key 使用 Android Keystore 保護。App 不會自動備份本機內容。", "API Key 使用 Android Keystore 保护。App 不会自动备份本机内容。"),
                        Modifier.padding(top = 20.dp, bottom = 28.dp),
                    )
                }
            }
        }
    }

@Composable
internal fun ApiSettingsScreen(
    viewModel: SettingsViewModel,
    language: AppLanguage,
    onBack: () -> Unit,
    onEditBuiltIn: (Provider) -> Unit,
    onEditCustom: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val presets = uiState.customEndpointPresets
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(language.pick("API 與端點", "API 与端点"), language, onBack) },
        bottomBar = {
            BottomActionBar {
                SecondaryAction(language.pick("新增自訂端點", "新增自定义端点"), { onEditCustom(UUID.randomUUID().toString()) }, Modifier.fillMaxWidth())
            }
        },
    ) { padding ->
        ApiEndpointList(
            settings,
            presets,
            uiState.savedKeyIds,
            language,
            Modifier.fillMaxSize().padding(padding),
            onEditBuiltIn,
            onEditCustom,
        )
    }
}

private enum class EndpointBadge { CURRENT, KEY_SAVED, NOT_SET, HTTP, PENDING }

@Composable
private fun ApiEndpointList(
    settings: AppSettings,
    presets: List<CustomEndpointPreset>,
    savedKeyIds: Set<String>,
    language: AppLanguage,
    modifier: Modifier,
    onEditBuiltIn: (Provider) -> Unit,
    onEditCustom: (String) -> Unit,
) {
    val activeCustom = presets.firstOrNull { settings.provider == Provider.CUSTOM && it.id == settings.endpointId && it.confirmed }
    val activeName = if (settings.provider == Provider.CUSTOM) activeCustom?.name ?: language.pick("自訂端點", "自定义端点") else settings.provider.label
    val currentKeySaved = when (settings.provider) {
        Provider.CUSTOM -> activeCustom?.let { SecretStore.customEndpointStorageKey(it.storageId) in savedKeyIds } ?: false
        else -> SecretStore.providerStorageKey(settings.provider) in savedKeyIds
    }
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(Modifier.padding(start = PageMargin, end = PageMargin, top = 26.dp, bottom = 10.dp)) {
                Text(language.pick("目前端點", "当前端点"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(
                    activeName, fontFamily = BookSerif, fontSize = 28.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground, maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Note(if (currentKeySaved) language.pick("API Key 已保存（不明文顯示）", "API Key 已保存（不明文显示）") else language.pick("尚未設定 Key", "尚未设定 Key"))
                Note(language.pick("模型在聊天頁右上角選擇。", "模型在聊天页右上角选择。"))
            }
        }
        item { SectionTitle(language.pick("內建端點", "内置端点"), modifier = Modifier.padding(horizontal = PageMargin)) }
        items(Provider.entries.filter { it != Provider.CUSTOM }, key = { it.name }) { provider ->
            val keySaved = SecretStore.providerStorageKey(provider) in savedKeyIds
            val badge = when {
                settings.provider == provider -> EndpointBadge.CURRENT
                keySaved -> EndpointBadge.KEY_SAVED
                else -> EndpointBadge.NOT_SET
            }
            EndpointEntry(provider.label, provider.baseUrl, badge, language) { onEditBuiltIn(provider) }
        }
        item { SectionTitle(language.pick("自訂端點", "自定义端点"), modifier = Modifier.padding(horizontal = PageMargin)) }
        if (presets.isEmpty()) {
            item { Note(language.pick("尚無自訂端點。", "尚无自定义端点。"), Modifier.padding(horizontal = PageMargin, vertical = 12.dp)) }
        }
        items(presets, key = { it.id }) { preset ->
            val badge = when {
                !preset.confirmed -> EndpointBadge.PENDING
                settings.provider == Provider.CUSTOM && preset.id == settings.endpointId -> EndpointBadge.CURRENT
                preset.baseUrl.startsWith("http://") -> EndpointBadge.HTTP
                SecretStore.customEndpointStorageKey(preset.storageId) in savedKeyIds -> EndpointBadge.KEY_SAVED
                else -> EndpointBadge.NOT_SET
            }
            EndpointEntry(preset.name, preset.baseUrl, badge, language) { onEditCustom(preset.id) }
        }
    }
}

@Composable
private fun EndpointEntry(title: String, detail: String, badge: EndpointBadge, language: AppLanguage, onClick: () -> Unit) {
    Entry(onClick = onClick, line = false, verticalPadding = 12) {
        LeaderRow(
            title,
            when (badge) {
                EndpointBadge.CURRENT -> language.pick("目前使用", "当前使用")
                EndpointBadge.KEY_SAVED -> language.pick("Key 已保存", "Key 已保存")
                EndpointBadge.NOT_SET -> language.pick("未設定", "未设定")
                EndpointBadge.PENDING -> language.pick("待確認", "待确认")
                EndpointBadge.HTTP -> "HTTP"
            },
            emphasized = badge == EndpointBadge.CURRENT || badge == EndpointBadge.HTTP || badge == EndpointBadge.PENDING,
        )
        Text(detail, style = MonoLine, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun BuiltInEndpointScreen(
    viewModel: SettingsViewModel,
    provider: Provider,
    language: AppLanguage,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BuiltInEndpointDetail(
        provider,
        uiState.settings.cloudflareAccountId,
        SecretStore.providerStorageKey(provider) in uiState.savedKeyIds,
        viewModel,
        language,
        onBack,
    )
}

@Composable
internal fun CustomEndpointScreen(
    viewModel: SettingsViewModel,
    id: String,
    language: AppLanguage,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preset = uiState.customEndpointPresets.firstOrNull { it.id == id }
    CustomEndpointDetail(
        id = id,
        preset = preset,
        initialName = preset?.name.orEmpty(),
        initialBaseUrl = preset?.baseUrl.orEmpty(),
        isExisting = preset != null,
        hasSavedKey = preset?.confirmed == true && SecretStore.customEndpointStorageKey(preset.storageId) in uiState.savedKeyIds,
        viewModel = viewModel,
        language = language,
        onClose = onBack,
    )
}

@Composable
private fun BuiltInEndpointDetail(
    provider: Provider,
    initialCloudflareAccountId: String,
    hasSavedKey: Boolean,
    viewModel: SettingsViewModel,
    language: AppLanguage,
    onBack: () -> Unit,
) {
    var key by remember(provider) { mutableStateOf("") }
    var accountId by remember(provider, initialCloudflareAccountId) { mutableStateOf(initialCloudflareAccountId) }
    var showKey by remember { mutableStateOf(false) }
    val cloudflareReady = provider != Provider.CLOUDFLARE || accountId.isNotBlank()
    val canSave = cloudflareReady && (key.isNotBlank() || (provider == Provider.CLOUDFLARE && hasSavedKey))
    val endpointUrl = if (provider == Provider.CLOUDFLARE) {
        provider.baseUrl.replace("{ACCOUNT_ID}", accountId.trim().ifBlank { "{ACCOUNT_ID}" })
    } else {
        provider.baseUrl
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(provider.label, language, onBack) },
        bottomBar = {
            BottomActionBar {
                SecondaryAction(
                    language.pick("儲存", "保存"),
                    { viewModel.saveBuiltInEndpoint(provider, key, accountId, makeActive = false); key = "" },
                    Modifier.weight(1f), enabled = canSave,
                )
                PrimaryAction(
                    language.pick("設為目前使用", "设为当前使用"),
                    { viewModel.saveBuiltInEndpoint(provider, key, accountId, makeActive = true); key = "" },
                    Modifier.weight(1.4f), enabled = cloudflareReady && (key.isNotBlank() || hasSavedKey),
                )
            }
        },
    ) { padding ->
        FormColumn(padding) {
            Text(endpointUrl, style = MonoLine, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (provider == Provider.CLOUDFLARE) {
                EndpointField(
                    label = "Account ID",
                    value = accountId,
                    onValueChange = { accountId = it },
                    placeholder = "Cloudflare Account ID",
                    required = true,
                )
            }
            EndpointField(
                label = "API Key",
                value = key,
                onValueChange = { key = it },
                placeholder = if (hasSavedKey) language.pick("已保存；留白可沿用", "已保存；留白可沿用") else language.pick("填入 API Key", "填入 API Key"),
                trailingLink = if (showKey) language.pick("隱藏", "隐藏") else language.pick("顯示", "显示"),
                onTrailingLink = { showKey = !showKey },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                hint = language.pick("金鑰只保存在你的裝置上，介面永不顯示明文。", "金钥只保存在你的装置上，界面永不显示明文。"),
            )
        }
    }
}

@Composable
private fun CustomEndpointDetail(
    preset: CustomEndpointPreset?,
    id: String,
    initialName: String,
    initialBaseUrl: String,
    isExisting: Boolean,
    hasSavedKey: Boolean,
    viewModel: SettingsViewModel,
    language: AppLanguage,
    onClose: () -> Unit,
) {
    var name by remember(id, initialName) { mutableStateOf(initialName) }
    var baseUrl by remember(id, initialBaseUrl) { mutableStateOf(initialBaseUrl) }
    var key by remember(id) { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    val canSave = name.isNotBlank() && baseUrl.isNotBlank() && (key.isNotBlank() || (isExisting && hasSavedKey && com.aichat.app.data.canonicalEndpoint(baseUrl) == initialBaseUrl))
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(if (isExisting) language.pick("編輯自訂端點", "编辑自定义端点") else language.pick("新增自訂端點", "新增自定义端点"), language, onClose) },
        bottomBar = {
            BottomActionBar {
                SecondaryAction(
                    language.pick("儲存", "保存"),
                    { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, key, makeActive = false); key = "" },
                    Modifier.weight(1f), enabled = canSave,
                )
                PrimaryAction(
                    language.pick("設為目前使用", "设为当前使用"),
                    { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, key, makeActive = true); key = "" },
                    Modifier.weight(1.4f), enabled = canSave,
                )
            }
        },
    ) { padding ->
        FormColumn(padding) {
            if (preset != null && !preset.confirmed && initialBaseUrl.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        language.pick("確認舊金鑰的完整目的地", "确认旧密钥的完整目的地") + "\n$initialName\n$initialBaseUrl",
                        fontSize = 15.sp, lineHeight = 25.sp, color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PrimaryAction(
                            language.pick("確認並沿用", "确认并沿用"),
                            { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, "", false, confirm = true) },
                            Modifier.weight(1f), enabled = baseUrl == initialBaseUrl && key.isEmpty(),
                        )
                        SecondaryAction(language.pick("稍後", "稍后"), onClose, Modifier.weight(1f))
                    }
                }
            }
            EndpointField(
                label = language.pick("端點名稱", "端点名称"),
                value = name,
                onValueChange = { name = it },
                placeholder = language.pick("例如：我的 Proxy", "例如：我的 Proxy"),
                required = true,
            )
            EndpointField(
                label = "Base URL",
                value = baseUrl,
                onValueChange = { baseUrl = it },
                placeholder = "https://…",
                required = true,
                hint = language.pick("自訂 HTTP 端點以明文發送請求，請確認您信任該位址。", "自定义 HTTP 端点以明文发送请求，请确认您信任该位址。"),
            )
            EndpointField(
                label = "API Key",
                value = key,
                onValueChange = { key = it },
                placeholder = if (hasSavedKey) language.pick("已保存；留白可沿用", "已保存；留白可沿用") else language.pick("貼上金鑰（僅保存在本機）", "贴上金钥（仅保存在本机）"),
                trailingLink = if (showKey) language.pick("隱藏", "隐藏") else language.pick("顯示", "显示"),
                onTrailingLink = { showKey = !showKey },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                hint = language.pick("金鑰只保存在你的裝置上，介面永不顯示明文。", "金钥只保存在你的装置上，界面永不显示明文。"),
            )
            if (isExisting) {
                SecondaryAction(
                    language.pick("刪除此端點", "删除此端点"),
                    { viewModel.deleteCustomEndpoint(id); onClose() },
                    Modifier.fillMaxWidth(), danger = true,
                )
            }
        }
    }
}

@Composable
private fun FormColumn(padding: PaddingValues, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PageMargin, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        content = content,
    )
}

@Composable
private fun EndpointField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    required: Boolean = false,
    hint: String? = null,
    trailingLink: String? = null,
    onTrailingLink: (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    LabeledField(label, required = required, hint = hint, action = trailingLink, onAction = onTrailingLink) {
        PaperField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder,
            singleLine = true,
            visualTransformation = visualTransformation,
        )
    }
}

/** 選擇模型：上方是思考模式分段，下方是可搜尋的條列清單。 */
@Composable
internal fun ModelsScreen(
    viewModel: SettingsViewModel,
    selected: String,
    reasoningMode: ReasoningMode?,
    language: AppLanguage,
    onReasoningModeChange: (ReasoningMode) -> Unit,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val models = uiState.models
    val loading = uiState.isLoadingModels
    val policy = reasoningPolicy(uiState.settings.provider, selected)
    val retiredNotice = retiredModelNotice(uiState.settings.provider, selected, language)
    var query by remember { mutableStateOf("") }
    val filtered = remember(models, query) { filterModels(models, query) }
    val manualModel = remember(models, query) { manualModelCandidate(models, query) }
    val visibleModels = remember(filtered, manualModel) {
        buildList {
            manualModel?.let { add(it to true) }
            filtered.forEach { add(it to false) }
        }
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(language.pick("選擇模型", "选择模型"), language, onBack, actions = { BarAction(Icons.Default.Refresh, language.pick("重新載入", "重新载入"), viewModel::refreshModels) }) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = PageMargin)) {
                if (reasoningMode != null) {
                    SectionTitle(language.pick("思考模式", "思考模式"), badge = language.pick("僅在目前對話顯示", "仅在当前对话显示"))
                    Note(selected)
                    InkTabs(
                        ReasoningMode.entries.map { mode ->
                            mode to when (mode) {
                                ReasoningMode.AUTO -> language.pick("自動", "自动")
                                ReasoningMode.ON -> language.pick("開啟", "开启")
                                ReasoningMode.OFF -> language.pick("關閉", "关闭")
                            }
                        },
                        reasoningMode,
                        onReasoningModeChange,
                        enabled = { policy.supports(it) },
                    )
                    if (policy !in setOf(ReasoningPolicy.OPENROUTER_COMPATIBLE, ReasoningPolicy.AGNES)) {
                        Note(policy.description(language), Modifier.padding(top = 10.dp))
                    }
                    if (!policy.supports(reasoningMode)) {
                        Note(
                            language.pick("目前儲存的模式不受支援，請改選可用模式後再生成。", "当前保存的模式不受支持，请改选可用模式后再生成。"),
                            Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                retiredNotice?.let { Note(it, Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.error) }
                PaperField(
                    query,
                    { query = it },
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    placeholder = language.pick("搜尋或輸入模型 ID", "搜索或输入模型 ID"),
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, language.pick("清除", "清除")) } },
                )
            }
            when {
                visibleModels.isNotEmpty() -> LazyColumn(contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)) {
                    items(visibleModels, key = { it.first }) { (model, isManual) ->
                        val current = model == selected
                        Entry(onClick = { viewModel.chooseModel(model) }, verticalPadding = 14) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (isManual) language.pick("使用「$model」", "使用「$model」") else model,
                                    Modifier.weight(1f),
                                    fontSize = 16.sp,
                                    lineHeight = 25.sp,
                                    fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
                                    color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                                )
                                if (current) Text(
                                    language.pick("使用中", "使用中"),
                                    Modifier
                                        .padding(start = 12.dp)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                            if (isManual) Note(language.pick("自訂模型 ID", "自定义模型 ID"))
                            retiredModelNotice(uiState.settings.provider, model, language)?.let {
                                Note(language.pick("供應商已公告退役", "供应商已公告退役"), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                loading -> Column(Modifier.fillMaxSize().padding(PageMargin), verticalArrangement = Arrangement.Center) {
                    LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp), trackColor = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        language.pick("正在向供應商取得模型列表……", "正在向供应商取得模型列表……"),
                        fontFamily = BookSerif, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                models.isEmpty() -> EmptyState(language.pick("尚未取得模型", "尚未取得模型"), language.pick("輸入完整模型 ID，或重新載入清單。", "输入完整模型 ID，或重新载入列表。"))
                else -> EmptyState(language.pick("找不到符合的模型", "找不到符合的模型"), language.pick("可直接使用輸入的完整模型 ID。", "可直接使用输入的完整模型 ID。"))
            }
        }
    }
}
