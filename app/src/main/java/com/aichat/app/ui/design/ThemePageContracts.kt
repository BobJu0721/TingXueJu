package com.aichat.app.ui.design

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aichat.app.data.AppLanguage
import com.aichat.app.pick
import com.aichat.app.ui.Back
import com.aichat.app.ui.Hairline
import com.aichat.app.ui.chat.ChatHeaderAction
import com.aichat.app.ui.chat.MenuEntryUi

data class ChatSearchHitUi(
    val messageId: String,
    val snippet: String,
)

data class ChatPageUi(
    val title: String,
    val messageCount: Int,
    val modelName: String,
    val characterSeed: String,
    val hasBackgroundImage: Boolean,
    val darkTheme: Boolean,
    val waitingForBranch: Boolean,
    val isEmpty: Boolean,
    val legacyIncomplete: Boolean,
    val searchActive: Boolean,
    val searchQuery: String,
    val searchHits: List<ChatSearchHitUi>,
    val searchCurrentIndex: Int,
    val searchResultsMenuExpanded: Boolean,
    val searchMenuWidth: Dp,
    val searchMenuHeight: Dp,
    val moreMenuExpanded: Boolean,
    val input: String,
    val streaming: Boolean,
    val creativeMenuExpanded: Boolean,
    val headerActions: List<ChatHeaderAction>,
    val creativeEntries: List<MenuEntryUi>,
    val language: AppLanguage,
    val searchFocusRequester: FocusRequester,
)

class ChatPageEvents(
    val onBack: () -> Unit,
    val onRequestRename: () -> Unit,
    val onOpenModels: () -> Unit,
    val onToggleMoreMenu: (Boolean) -> Unit,
    val onSelectHeaderAction: (ChatHeaderAction) -> Unit,
    val onSearchQueryChange: (String) -> Unit,
    val onCloseSearch: () -> Unit,
    val onPreviousSearchResult: () -> Unit,
    val onNextSearchResult: () -> Unit,
    val onToggleSearchResultsMenu: (Boolean) -> Unit,
    val onSelectSearchResult: (Int) -> Unit,
    val onInputChange: (String) -> Unit,
    val onSend: () -> Unit,
    val onStopStreaming: () -> Unit,
    val onToggleCreativeMenu: (Boolean) -> Unit,
    val onSelectCreativeAction: (String) -> Unit,
)

data class ChatRowStyle(
    val itemSpacing: Dp = 10.dp,
    val horizontalPadding: Dp = 10.dp,
    val topPadding: Dp = 10.dp,
    val bottomPadding: Dp = 26.dp,
    val groupConsecutiveSpeakers: Boolean = false,
)

/**
 * Full-page ChatScreen chrome renderer. Every theme controls top bar, model picker placement,
 * search bar, composer layout, menus, floating vs. docked bars, and framing ornaments.
 *
 * Contract:
 * - Invoke [timeline] EXACTLY ONCE inside the visible content area.
 * - Render ALL items in [state.headerActions] and [state.creativeEntries] in order.
 * - Never receive a ViewModel or repository directly.
 */
interface ChatPageRenderer {
    @Composable
    fun Render(
        state: ChatPageUi,
        events: ChatPageEvents,
        backgroundLayer: @Composable () -> Unit,
        timeline: @Composable (modifier: Modifier, contentPadding: PaddingValues, rowStyle: ChatRowStyle) -> Unit,
    )
}

object DefaultChatPageRenderer : ChatPageRenderer {
    @Composable
    override fun Render(
        state: ChatPageUi,
        events: ChatPageEvents,
        backgroundLayer: @Composable () -> Unit,
        timeline: @Composable (modifier: Modifier, contentPadding: PaddingValues, rowStyle: ChatRowStyle) -> Unit,
    ) {
        val extras = LocalThemeExtras.current
        val theme = LocalAppTheme.current
        val scheme = MaterialTheme.colorScheme
        Box(Modifier.fillMaxSize().background(scheme.background)) {
            theme.ChatBackdrop(hasBackgroundImage = state.hasBackgroundImage, modifier = Modifier.fillMaxSize())
            backgroundLayer()
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0.dp),
                topBar = {
                    Column(Modifier.background(extras.barColor)) {
                        Row(
                            Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 68.dp).padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .padding(start = 6.dp)
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(scheme.surfaceVariant.copy(alpha = 0.55f)),
                                contentAlignment = Alignment.Center,
                            ) { Back(state.language, events.onBack) }
                            Column(
                                Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = events.onRequestRename)
                                    .padding(vertical = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    state.title,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Surface(
                                    modifier = Modifier.widthIn(max = 240.dp),
                                    shape = RoundedCornerShape(99.dp),
                                    color = scheme.primary.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.45f)),
                                    onClick = events.onOpenModels,
                                ) {
                                    Text(
                                        "⚡ " + state.modelName,
                                        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        fontSize = 13.sp,
                                        fontFamily = extras.metaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        color = scheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Box {
                                IconButton(onClick = { events.onToggleMoreMenu(true) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Default.MoreVert, state.language.pick("更多對話功能", "更多对话功能"), tint = scheme.primary)
                                }
                                val entries = state.headerActions.map { MenuEntryUi(id = it.id, label = it.label, icon = it.icon) }
                                theme.actionMenuRenderer.Render(
                                    expanded = state.moreMenuExpanded,
                                    entries = entries,
                                    onDismiss = { events.onToggleMoreMenu(false) },
                                    onSelect = { id ->
                                        state.headerActions.firstOrNull { it.id == id }?.let(events.onSelectHeaderAction)
                                    },
                                )
                            }
                        }
                        AnimatedVisibility(state.searchActive) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = state.searchQuery,
                                        onValueChange = events.onSearchQueryChange,
                                        modifier = Modifier.weight(1f).focusRequester(state.searchFocusRequester),
                                        placeholder = { Text(state.language.pick("搜尋目前分支的訊息…", "搜索当前分支的消息…")) },
                                        leadingIcon = { Icon(Icons.Default.Search, null) },
                                        singleLine = true,
                                        shape = extras.fieldShape,
                                    )
                                    IconButton(onClick = events.onCloseSearch) {
                                        Icon(Icons.Default.Close, state.language.pick("關閉搜尋", "关闭搜索"))
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (state.searchQuery.isNotBlank() && state.searchHits.isEmpty()) {
                                            state.language.pick("找不到符合的訊息", "找不到符合的消息")
                                        } else {
                                            state.language.pick(
                                                "第 ${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size} 則",
                                                "第 ${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size} 则",
                                            )
                                        },
                                        Modifier.weight(1f),
                                        fontSize = 13.sp,
                                    )
                                    IconButton(onClick = events.onPreviousSearchResult, enabled = state.searchHits.isNotEmpty()) {
                                        Icon(Icons.Default.KeyboardArrowUp, state.language.pick("上一則", "上一则"))
                                    }
                                    IconButton(onClick = events.onNextSearchResult, enabled = state.searchHits.isNotEmpty()) {
                                        Icon(Icons.Default.KeyboardArrowDown, state.language.pick("下一則", "下一则"))
                                    }
                                    Box {
                                        TextButton(
                                            onClick = { events.onToggleSearchResultsMenu(state.searchHits.isNotEmpty()) },
                                            enabled = state.searchHits.isNotEmpty(),
                                        ) {
                                            Text(state.language.pick("結果", "结果"))
                                        }
                                        DropdownMenu(
                                            expanded = state.searchActive && state.searchResultsMenuExpanded,
                                            onDismissRequest = { events.onToggleSearchResultsMenu(false) },
                                        ) {
                                            LazyColumn(Modifier.width(state.searchMenuWidth).height(state.searchMenuHeight)) {
                                                itemsIndexed(state.searchHits, key = { _, hit -> hit.messageId }) { index, hit ->
                                                    DropdownMenuItem(
                                                        text = { Text(hit.snippet, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                                                        onClick = { events.onSelectSearchResult(index) },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Hairline()
                    }
                },
                bottomBar = {
                    Surface(Modifier.navigationBarsPadding().imePadding(), color = extras.barColor) {
                        Column {
                            Hairline()
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box {
                                    Box(
                                        Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(scheme.surfaceVariant.copy(alpha = 0.55f))
                                            .clickable(enabled = !state.streaming) { events.onToggleCreativeMenu(true) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Default.AutoAwesome,
                                            state.language.pick("創作", "创作"),
                                            tint = scheme.onSurfaceVariant,
                                            modifier = Modifier.size(21.dp),
                                        )
                                    }
                                    theme.creativeMenuRenderer.Render(
                                        expanded = state.creativeMenuExpanded,
                                        entries = state.creativeEntries,
                                        onDismiss = { events.onToggleCreativeMenu(false) },
                                        onSelect = events.onSelectCreativeAction,
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                OutlinedTextField(
                                    value = state.input,
                                    onValueChange = events.onInputChange,
                                    modifier = Modifier.weight(1f),
                                    placeholder = { Text(state.language.pick("輸入訊息", "输入消息")) },
                                    maxLines = 5,
                                    shape = RoundedCornerShape(24.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = scheme.surfaceVariant.copy(alpha = 0.55f),
                                        unfocusedContainerColor = scheme.surfaceVariant.copy(alpha = 0.55f),
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                    ),
                                )
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (state.streaming) scheme.error else scheme.primary)
                                        .clickable {
                                            if (state.streaming) events.onStopStreaming() else events.onSend()
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        if (state.streaming) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                                        if (state.streaming) state.language.pick("停止", "停止") else state.language.pick("送出", "发送"),
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { padding ->
                timeline(
                    Modifier.fillMaxSize().padding(padding),
                    PaddingValues(
                        start = 10.dp,
                        top = if (state.legacyIncomplete) 46.dp else 10.dp,
                        end = 10.dp,
                        bottom = 26.dp,
                    ),
                    ChatRowStyle(itemSpacing = 10.dp, horizontalPadding = 10.dp),
                )
            }
        }
    }
}

/**
 * Semantic theme building blocks for sub-pages S01–S11 (`NewChatScreen`, `ProfileEditScreen`,
 * `WorldSetsScreen`, `ApiSettingsScreen`, `ModelsScreen`, `ChatSettingsPage`, `ChatStoryScreen`,
 * `ChatReplySettingsScreen`, `ChatMemoryScreen`, `ChatAppearanceScreen`, `ChatBranchScreen`,
 * `DraftReplyDialog`, `PersonalizationScreen`).
 */
interface ThemePageChrome {
    @Composable
    fun PageTopBar(
        title: String,
        language: AppLanguage,
        onBack: () -> Unit,
        subtitle: String? = null,
        actions: (@Composable RowScope.() -> Unit)? = null,
    )

    @Composable
    fun BottomActionBar(
        content: @Composable RowScope.() -> Unit,
    )

    @Composable
    fun SectionHeader(
        title: String,
        badge: String? = null,
        index: Int? = null,
        modifier: Modifier = Modifier,
    )

    @Composable
    fun FormCard(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit,
    )

    @Composable
    fun PrimaryButton(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        danger: Boolean = false,
        icon: ImageVector? = null,
    )

    @Composable
    fun SecondaryButton(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        danger: Boolean = false,
        icon: ImageVector? = null,
    )

    @Composable
    fun StyledField(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier,
        label: String? = null,
        placeholder: String? = null,
        singleLine: Boolean = false,
        minLines: Int = 1,
        maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
        isError: Boolean = false,
        enabled: Boolean = true,
        keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
        visualTransformation: VisualTransformation = VisualTransformation.None,
    )

    @Composable
    fun <T> SegmentPicker(
        options: List<Pair<T, String>>,
        selected: T?,
        onSelect: (T) -> Unit,
        modifier: Modifier = Modifier,
    )

    @Composable
    fun ToggleRow(
        title: String,
        detail: String?,
        checked: Boolean,
        onChange: (Boolean) -> Unit,
        modifier: Modifier = Modifier,
    )

    @Composable
    fun StepperRow(
        value: String,
        language: AppLanguage,
        onMinus: () -> Unit,
        onPlus: () -> Unit,
        minusEnabled: Boolean = true,
        plusEnabled: Boolean = true,
    )

    @Composable
    fun RadioRow(
        selected: Boolean,
        title: String,
        subtitle: String?,
        enabled: Boolean = true,
        onClick: () -> Unit,
    )

    @Composable
    fun CheckRow(
        checked: Boolean,
        title: String,
        subtitle: String?,
        onClick: () -> Unit,
    )

    @Composable
    fun DialogFrame(
        onDismissRequest: () -> Unit,
        title: String,
        text: @Composable () -> Unit,
        confirmButton: (@Composable () -> Unit)? = null,
        dismissButton: (@Composable () -> Unit)? = null,
        danger: Boolean = false,
    )

    @Composable
    fun Tag(
        text: String,
        modifier: Modifier = Modifier,
        filled: Boolean = false,
        tone: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

object DefaultThemePageChrome : ThemePageChrome {
    @Composable
    override fun PageTopBar(
        title: String,
        language: AppLanguage,
        onBack: () -> Unit,
        subtitle: String?,
        actions: (@Composable RowScope.() -> Unit)?,
    ) {
        val extras = LocalThemeExtras.current
        Column(Modifier.fillMaxWidth().background(extras.barColor).statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Back(language, onBack)
                Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                actions?.invoke(this)
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
    }

    @Composable
    override fun BottomActionBar(content: @Composable RowScope.() -> Unit) {
        Surface(Modifier.fillMaxWidth().navigationBarsPadding().imePadding(), color = LocalThemeExtras.current.barColor) {
            Column {
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        }
    }

    @Composable
    override fun SectionHeader(title: String, badge: String?, index: Int?, modifier: Modifier) {
        Row(modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            if (!badge.isNullOrBlank()) Tag(badge)
        }
    }

    @Composable
    override fun FormCard(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
        Surface(modifier.fillMaxWidth(), shape = LocalThemeExtras.current.cardShape, color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
        }
    }

    @Composable
    override fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) {
        val scheme = MaterialTheme.colorScheme
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = 50.dp),
            enabled = enabled,
            shape = LocalThemeExtras.current.buttonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (danger) scheme.error else scheme.primary,
                contentColor = if (danger) scheme.onError else scheme.onPrimary,
            ),
        ) {
            if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
            Text(text, fontWeight = FontWeight.Bold)
        }
    }

    @Composable
    override fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) {
        val scheme = MaterialTheme.colorScheme
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = 50.dp),
            enabled = enabled,
            shape = LocalThemeExtras.current.buttonShape,
            border = BorderStroke(1.dp, if (danger) scheme.error else scheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (danger) scheme.error else scheme.onSurface),
        ) {
            if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
            Text(text, fontWeight = FontWeight.SemiBold)
        }
    }

    @Composable
    override fun StyledField(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier,
        label: String?,
        placeholder: String?,
        singleLine: Boolean,
        minLines: Int,
        maxLines: Int,
        isError: Boolean,
        enabled: Boolean,
        keyboardOptions: KeyboardOptions,
        visualTransformation: VisualTransformation,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            label = label?.let { { Text(it) } },
            placeholder = placeholder?.let { { Text(it) } },
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            shape = LocalThemeExtras.current.fieldShape,
        )
    }

    @Composable
    override fun <T> SegmentPicker(options: List<Pair<T, String>>, selected: T?, onSelect: (T) -> Unit, modifier: Modifier) {
        SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
            options.forEachIndexed { idx, (value, title) ->
                SegmentedButton(
                    selected = value == selected,
                    onClick = { onSelect(value) },
                    shape = SegmentedButtonDefaults.itemShape(idx, options.size),
                ) { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
    }

    @Composable
    override fun ToggleRow(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier) {
        Row(
            modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                if (!detail.isNullOrBlank()) Text(detail, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }

    @Composable
    override fun StepperRow(value: String, language: AppLanguage, onMinus: () -> Unit, onPlus: () -> Unit, minusEnabled: Boolean, plusEnabled: Boolean) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMinus, enabled = minusEnabled) { Icon(Icons.Default.Remove, language.pick("減少", "减少")) }
            Text(value, Modifier.widthIn(min = 56.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            IconButton(onClick = onPlus, enabled = plusEnabled) { Icon(Icons.Default.Add, language.pick("增加", "增加")) }
        }
    }

    @Composable
    override fun RadioRow(selected: Boolean, title: String, subtitle: String?, enabled: Boolean, onClick: () -> Unit) {
        Row(
            Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick, enabled = enabled)
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    @Composable
    override fun CheckRow(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = checked, onCheckedChange = { onClick() })
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    @Composable
    override fun DialogFrame(
        onDismissRequest: () -> Unit,
        title: String,
        text: @Composable () -> Unit,
        confirmButton: (@Composable () -> Unit)?,
        dismissButton: (@Composable () -> Unit)?,
        danger: Boolean,
    ) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            shape = LocalThemeExtras.current.dialogShape,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(title, fontWeight = FontWeight.Bold, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface) },
            text = text,
            confirmButton = { confirmButton?.invoke() },
            dismissButton = dismissButton,
        )
    }

    @Composable
    override fun Tag(text: String, modifier: Modifier, filled: Boolean, tone: Color) {
        val scheme = MaterialTheme.colorScheme
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(99.dp),
            color = if (filled) scheme.primary else scheme.surfaceVariant,
        ) {
            Text(
                text,
                Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (filled) scheme.onPrimary else tone,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
