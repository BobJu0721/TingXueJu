package com.aichat.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.Hearth

/** 開新對話：角色大磚在上，選項是兩欄磚，開始鈕固定在底部。 */
@Composable
internal fun NewChatScreen(viewModel: NewChatViewModel, onBack: () -> Unit, language: AppLanguage) {
    val character by viewModel.newChatCharacter.collectAsStateWithLifecycle()
    val personas by viewModel.personas.collectAsStateWithLifecycle()
    val sets by viewModel.worldSets.collectAsStateWithLifecycle()
    val personaId by viewModel.newChatPersonaId.collectAsStateWithLifecycle()
    val setIds by viewModel.newChatWorldSetIds.collectAsStateWithLifecycle()
    val greeting by viewModel.newChatGreeting.collectAsStateWithLifecycle()
    val greetings = remember(character) {
        buildList {
            character?.greeting?.takeIf(String::isNotBlank)?.let(::add)
            character?.let { addAll(jsonStrings(it.alternateGreetingsJson)) }
        }.distinct()
    }
    // 第一格固定是「不指定」，其餘為使用者建立的 Persona。
    val personaRows = remember(personas) { (listOf<ProfileEntity?>(null) + personas).chunked(2) }
    val setRows = remember(sets) { sets.chunked(2) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { PageTopBar(language.pick("開始新對話", "开始新对话"), language, onBack) },
        bottomBar = {
            BottomActionBar {
                PrimaryAction(
                    language.pick("開始對話", "开始对话"), viewModel::createConfiguredConversation,
                    Modifier.weight(1f).heightIn(min = 64.dp), icon = Icons.AutoMirrored.Filled.ArrowForward,
                )
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
        ) {
            item {
                Tile(Modifier.fillMaxWidth(), pineTone(), padding = PaddingValues(22.dp)) {
                    HText((character?.name ?: "?").take(1), 56, weight = FontWeight.Black, line = 1.15f, maxLines = 1)
                    HText(
                        character?.name ?: language.pick("一般聊天", "一般聊天"), 28,
                        Modifier.padding(top = 18.dp), weight = FontWeight.Black, maxLines = 2,
                    )
                    if (!character?.summary.isNullOrBlank()) {
                        HText(character?.summary.orEmpty(), 15, Modifier.padding(top = 4.dp), weight = FontWeight.Medium, maxLines = 2)
                    }
                }
            }
            if (greetings.size > 1) {
                item { SectionTitle(language.pick("開場白", "开场白")) }
                itemsIndexed(greetings, key = { index, _ -> "greeting$index" }) { index, option ->
                    RadioCard(
                        selected = greeting == option,
                        title = if (index == 0) language.pick("預設開場白", "预设开场白") else language.pick("替代開場白 $index", "替代开场白 $index"),
                        subtitle = option.replace("*", ""),
                        subtitleMaxLines = Int.MAX_VALUE,
                        onClick = { viewModel.selectNewChatGreeting(option) },
                    )
                }
            }
            item { SectionTitle("Persona", badge = language.pick("可不指定", "可不指定")) }
            itemsIndexed(personaRows, key = { index, _ -> "persona$index" }) { _, row ->
                ChoiceRow(row.size) { column, modifier ->
                    val persona = row[column]
                    ChoiceTile(
                        selected = personaId == persona?.id,
                        title = persona?.name ?: language.pick("不指定 Persona", "不指定 Persona"),
                        subtitle = persona?.summary?.ifBlank { null },
                        modifier = modifier,
                        onClick = { viewModel.selectNewChatPersona(persona?.id) },
                    )
                }
            }
            item { SectionTitle(language.pick("啟用世界設定集", "启用世界设定集"), badge = language.pick("可複選", "可复选")) }
            if (sets.isEmpty()) {
                item {
                    HText(
                        language.pick("尚未建立世界設定集。", "尚未建立世界设定集。"), 15, Modifier.padding(horizontal = 4.dp),
                        weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            itemsIndexed(setRows, key = { index, _ -> "set$index" }) { _, row ->
                ChoiceRow(row.size) { column, modifier ->
                    val set = row[column]
                    ChoiceTile(
                        selected = set.id in setIds,
                        title = set.name,
                        subtitle = null,
                        modifier = modifier,
                        multi = true,
                        onClick = { viewModel.toggleNewChatWorldSet(set.id) },
                    )
                }
            }
        }
    }
}

/** 兩欄等高的一列；只有一格時該格佔滿整列。 */
@Composable
internal fun ChoiceRow(count: Int, modifier: Modifier = Modifier, content: @Composable (index: Int, modifier: Modifier) -> Unit) {
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
        repeat(count) { index -> content(index, Modifier.weight(1f).fillMaxHeight()) }
    }
}
