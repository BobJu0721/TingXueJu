package com.aichat.app.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.network.reasoningPolicy
import com.aichat.app.network.ReasoningPolicy
import com.aichat.app.network.retiredModelNotice
import java.util.UUID
@Composable
internal fun SettingsScreen(viewModel: SettingsViewModel, onRootSelected: (Screen) -> Unit, settings: AppSettings, showBottomBar: Boolean = true) {
    var language by remember(settings.language) { mutableStateOf(settings.language) }
    var languageMenu by remember { mutableStateOf(false) }
    var dark by remember(settings.darkTheme) { mutableStateOf(settings.darkTheme) }
    val lang = settings.language
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = { LargeTitleHeader(lang.pick("設定", "设置")) },
        bottomBar = { if (showBottomBar) RootBottomBar(Screen.SETTINGS, lang, onSelect = onRootSelected) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = LocalFloatingBarInset.current + 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ConnectionPanel(
                lang.pick("API 與端點", "API 与端点"),
                if (settings.provider == Provider.CUSTOM) lang.pick("自訂端點", "自定义端点") else lang.pick("目前使用：", "当前使用：") + settings.provider.label,
                viewModel::openApiSettings,
            )
            SectionTitle(lang.pick("一般", "一般"))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Box {
                    ItemCard(onClick = { languageMenu = true }, shape = stackedShape(0, 2)) {
                        SettingRow(Icons.Default.Public, lang.pick("語言", "语言")) {
                            StatusChip(language.label, MaterialTheme.colorScheme.primary)
                        }
                    }
                    DropdownMenu(languageMenu, { languageMenu = false }, border = iceMenuBorder()) {
                        AppLanguage.entries.forEach { option ->
                            DropdownMenuItem({ Text(option.label) }, { language = option; languageMenu = false })
                        }
                    }
                }
                ItemCard(shape = stackedShape(1, 2)) {
                    SettingRow(Icons.Default.DarkMode, lang.pick("深色模式", "深色模式"), lang.pick("App 自有主題切換", "App 自有主题切换")) {
                        Switch(dark, { dark = it }, colors = minimalSwitchColors())
                    }
                }
            }
            Button(
                onClick = { viewModel.saveAppearanceSettings(dark, language) },
                Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 54.dp),
                shape = appButtonShape(),
            ) { Text(lang.pick("套用設定", "应用设置"), style = MaterialTheme.typography.titleMedium) }
            Row(Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
                Icon(Icons.Default.Lock, null, Modifier.padding(top = 2.dp).size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    lang.pick("API Key 使用 Android Keystore 保護。App 不會自動備份本機內容。", "API Key 使用 Android Keystore 保护。App 不会自动备份本机内容。"),
                    Modifier.padding(start = 10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** 連線狀態：設定頁最上方的大冰板，點進去管理端點。 */
@Composable
private fun ConnectionPanel(title: String, detail: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(32.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 156.dp)
            .clippedClickable(shape, onClick)
            .iceSurface("connection", 176f)
            .background(Color(0x40061219))
            .border(1.dp, Color.White.copy(alpha = 0.32f), shape)
            .padding(24.dp),
        contentAlignment = Alignment.BottomStart,
    ) {
        Icon(Icons.Default.Hub, null, Modifier.align(Alignment.TopEnd).size(34.dp), tint = Color.White)
        Column(Modifier.padding(top = 44.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.92f))
        }
    }
}

@Composable
private fun SettingRow(icon: ImageVector, title: String, detail: String? = null, trailing: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        trailing()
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
        containerColor = Color.Transparent,
        topBar = { PageTopBar(language.pick("API 與端點", "API 与端点"), language, onBack) },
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
    val builtIn = Provider.entries.filter { it != Provider.CUSTOM }
    LazyColumn(
        modifier,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        item {
            val shape = RoundedCornerShape(32.dp)
            Column(
                Modifier.fillMaxWidth().clip(shape).iceSurface("connection", 176f).background(Color(0x66061219))
                    .border(1.dp, Color.White.copy(alpha = 0.32f), shape).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(language.pick("目前端點", "当前端点"), style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.92f))
                Text(activeName, style = MaterialTheme.typography.headlineMedium, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (currentKeySaved) Icons.Default.Lock else Icons.Default.LockOpen, null, Modifier.size(16.dp), tint = Color.White)
                    Text(
                        if (currentKeySaved) language.pick("API Key 已保存（不明文顯示）", "API Key 已保存（不明文显示）") else language.pick("尚未設定 Key", "尚未设定 Key"),
                        Modifier.padding(start = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                    )
                }
            }
        }
        item {
            Text(
                language.pick("模型在聊天頁的輸入框下方選擇。", "模型在聊天页的输入框下方选择。"),
                Modifier.padding(start = 6.dp, top = 9.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item { SectionTitle(language.pick("內建端點", "内置端点")) }
        itemsIndexed(builtIn, key = { _, it -> it.name }) { index, provider ->
            val keySaved = SecretStore.providerStorageKey(provider) in savedKeyIds
            val badge = when {
                settings.provider == provider -> EndpointBadge.CURRENT
                keySaved -> EndpointBadge.KEY_SAVED
                else -> EndpointBadge.NOT_SET
            }
            ApiEndpointCard(
                letter = provider.label.split(" ").take(2).map { it.first() }.joinToString("").uppercase(),
                title = provider.label,
                detail = provider.baseUrl,
                badge = badge,
                language = language,
                shape = stackedShape(index, builtIn.size),
            ) { onEditBuiltIn(provider) }
        }
        item { SectionTitle(language.pick("自訂端點", "自定义端点")) }
        if (presets.isEmpty()) {
            item {
                Text(
                    language.pick("尚無自訂端點。", "尚无自定义端点。"),
                    Modifier.padding(start = 6.dp, bottom = 6.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        itemsIndexed(presets, key = { _, it -> it.id }) { index, preset ->
            val badge = when {
                !preset.confirmed -> EndpointBadge.PENDING
                settings.provider == Provider.CUSTOM && preset.id == settings.endpointId -> EndpointBadge.CURRENT
                preset.baseUrl.startsWith("http://") -> EndpointBadge.HTTP
                SecretStore.customEndpointStorageKey(preset.storageId) in savedKeyIds -> EndpointBadge.KEY_SAVED
                else -> EndpointBadge.NOT_SET
            }
            ApiEndpointCard(
                letter = null,
                title = preset.name,
                detail = preset.baseUrl,
                badge = badge,
                language = language,
                shape = stackedShape(index, presets.size),
            ) { onEditCustom(preset.id) }
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .dashedIce(24.dp, MaterialTheme.colorScheme.primary)
                    .clippedClickable(RoundedCornerShape(24.dp)) { onEditCustom(UUID.randomUUID().toString()) }
                    .heightIn(min = 58.dp)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Default.Add, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(language.pick("新增自訂端點", "新增自定义端点"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun ApiEndpointCard(
    letter: String?,
    title: String,
    detail: String,
    badge: EndpointBadge,
    language: AppLanguage,
    shape: Shape,
    onClick: () -> Unit,
) {
    ItemCard(onClick = onClick, shape = shape) {
        Row(Modifier.fillMaxWidth().heightIn(min = 74.dp).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (letter == null) IconTile(Icons.Default.Cable) else Box(
                Modifier.size(46.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) { Text(letter, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, maxLines = 1) }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    detail,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            when (badge) {
                EndpointBadge.CURRENT -> StatusChip(language.pick("目前使用", "当前使用"), MaterialTheme.colorScheme.primary, Icons.Default.Check)
                EndpointBadge.KEY_SAVED -> StatusChip(language.pick("Key 已保存", "Key 已保存"))
                EndpointBadge.NOT_SET -> StatusChip(language.pick("未設定", "未设定"))
                EndpointBadge.PENDING -> StatusChip(language.pick("待確認", "待确认"))
                EndpointBadge.HTTP -> StatusChip("HTTP", MaterialTheme.colorScheme.error, Icons.Default.LockOpen)
            }
        }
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
        containerColor = Color.Transparent,
        topBar = { PageTopBar(provider.label, language, onBack) },
        bottomBar = {
            BottomActionBar {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.saveBuiltInEndpoint(provider, key, accountId, makeActive = false); key = "" },
                        enabled = canSave,
                        modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                        shape = appButtonShape(),
                    ) { Text(language.pick("儲存", "保存"), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) }
                    Button(
                        onClick = { viewModel.saveBuiltInEndpoint(provider, key, accountId, makeActive = true); key = "" },
                        enabled = cloudflareReady && (key.isNotBlank() || hasSavedKey),
                        modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                        shape = appButtonShape(),
                    ) { Text(language.pick("設為目前使用", "设为当前使用"), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) }
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .icePanel(RoundedCornerShape(28.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                endpointUrl,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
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
        containerColor = Color.Transparent,
        topBar = { PageTopBar(if (isExisting) language.pick("編輯自訂端點", "编辑自定义端点") else language.pick("新增自訂端點", "新增自定义端点"), language, onClose) },
        bottomBar = {
            BottomActionBar {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, key, makeActive = false); key = "" },
                        enabled = canSave,
                        modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                        shape = appButtonShape(),
                    ) { Text(language.pick("儲存", "保存"), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) }
                    Button(
                        onClick = { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, key, makeActive = true); key = "" },
                        enabled = canSave,
                        modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                        shape = appButtonShape(),
                    ) { Text(language.pick("設為目前使用", "设为当前使用"), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) }
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .icePanel(RoundedCornerShape(28.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (preset != null && !preset.confirmed && initialBaseUrl.isNotBlank()) {
                Text(language.pick("確認舊金鑰的完整目的地", "确认旧密钥的完整目的地") + "\n$initialName\n$initialBaseUrl", color = MaterialTheme.colorScheme.onSurface)
                Button(
                    enabled = baseUrl == initialBaseUrl && key.isEmpty(),
                    onClick = { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, "", false, confirm = true) }
                ) { Text(language.pick("確認並沿用", "确认并沿用")) }
                OutlinedButton(onClick = onClose) { Text(language.pick("稍後", "稍后")) }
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
                OutlinedButton(
                    onClick = { viewModel.deleteCustomEndpoint(id); onClose() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = appButtonShape(),
                ) {
                    Text(language.pick("刪除此端點", "删除此端点"), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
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
    Column {
        FieldLabel(label, required, trailingLink) { onTrailingLink?.invoke() }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
            singleLine = true,
            shape = appFieldShape(),
            visualTransformation = visualTransformation, colors = appFieldColors(),
        )
        hint?.let { Text(it, Modifier.padding(start = 4.dp, top = 6.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}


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
        containerColor = Color.Transparent,
        topBar = { PageTopBar(language.pick("選擇模型", "选择模型"), language, onBack, actions = { BarAction(Icons.Default.Refresh, language.pick("重新載入", "重新载入"), viewModel::refreshModels) }) },
        bottomBar = {
            // 搜尋放在拇指可及的底部，鍵盤彈出時貼著鍵盤。
            BottomActionBar {
                OutlinedTextField(
                    query,
                    { query = it },
                    Modifier.fillMaxWidth(),
                    placeholder = { Text(language.pick("搜尋或輸入模型 ID", "搜索或输入模型 ID")) },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, language.pick("清除", "清除")) } },
                    shape = appButtonShape(), colors = appFieldColors(),
                )
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (reasoningMode != null) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp).icePanel(RoundedCornerShape(28.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(language.pick("思考模式", "思考模式"), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        StatusChip(language.pick("僅在目前對話顯示", "仅在当前对话显示"))
                    }
                    Text(selected, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(Modifier.fillMaxWidth().icePanel(CircleShape).padding(4.dp)) {
                        ReasoningMode.entries.forEach { mode ->
                            val segSelected = reasoningMode == mode
                            val modeEnabled = policy.supports(mode)
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(if (segSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.20f) else Color.Transparent)
                                    .clickable(enabled = modeEnabled) { onReasoningModeChange(mode) }
                                    .heightIn(min = 48.dp)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    when (mode) {
                                        ReasoningMode.AUTO -> language.pick("自動", "自动")
                                        ReasoningMode.ON -> language.pick("開啟", "开启")
                                        ReasoningMode.OFF -> language.pick("關閉", "关闭")
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (!modeEnabled) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                        else if (segSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                    if (policy !in setOf(ReasoningPolicy.OPENROUTER_COMPATIBLE, ReasoningPolicy.AGNES)) {
                        Text(policy.description(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (!policy.supports(reasoningMode)) {
                        Text(language.pick("目前儲存的模式不受支援，請改選可用模式後再生成。", "当前保存的模式不受支持，请改选可用模式后再生成。"),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            retiredNotice?.let {
                Text(it, Modifier.padding(horizontal = 24.dp, vertical = 8.dp), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error)
            }
            when {
                visibleModels.isNotEmpty() -> LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    itemsIndexed(visibleModels, key = { _, it -> it.first }) { index, (model, isManual) ->
                        ItemCard(onClick = { viewModel.chooseModel(model) }, shape = stackedShape(index, visibleModels.size)) {
                            Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        if (isManual) language.pick("使用「$model」", "使用「$model」") else model,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (model == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (isManual) Text(
                                        language.pick("自訂模型 ID", "自定义模型 ID"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    retiredModelNotice(uiState.settings.provider, model, language)?.let {
                                        Text(language.pick("供應商已公告退役", "供应商已公告退役"),
                                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                                if (model == selected) {
                                    Spacer(Modifier.width(10.dp))
                                    StatusChip(language.pick("使用中", "使用中"), MaterialTheme.colorScheme.primary, Icons.Default.Check)
                                }
                            }
                        }
                    }
                }
                loading -> Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(Modifier.size(36.dp), strokeWidth = 3.dp)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        language.pick("正在向供應商取得模型列表……", "正在向供应商取得模型列表……"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                models.isEmpty() -> EmptyState(language.pick("尚未取得模型", "尚未取得模型"), language.pick("輸入完整模型 ID，或重新載入清單。", "输入完整模型 ID，或重新载入列表。"), icon = Icons.Default.Memory)
                else -> EmptyState(language.pick("找不到符合的模型", "找不到符合的模型"), language.pick("可直接使用輸入的完整模型 ID。", "可直接使用输入的完整模型 ID。"), icon = Icons.Default.SearchOff)
            }
        }
    }
}
