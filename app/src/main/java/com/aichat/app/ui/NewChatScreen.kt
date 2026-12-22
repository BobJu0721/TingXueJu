package com.aichat.app.ui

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

/** 新對話＝扉頁：角色名當書名，底下逐節挑開場白、Persona 與設定集。 */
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(language.pick("開始新對話", "开始新对话"), language, onBack) },
        bottomBar = {
            BottomActionBar {
                PrimaryAction(language.pick("開始對話", "开始对话"), viewModel::createConfiguredConversation, Modifier.fillMaxWidth())
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = PageMargin, top = 34.dp, end = PageMargin, bottom = 28.dp),
        ) {
            item {
                Text(
                    character?.name ?: language.pick("一般聊天", "一般聊天"),
                    fontFamily = BookSerif,
                    fontSize = 34.sp,
                    lineHeight = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (!character?.summary.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        character?.summary.orEmpty(),
                        fontFamily = BookSerif,
                        fontSize = 16.sp,
                        lineHeight = 28.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(10.dp))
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
            item {
                SectionTitle("Persona", badge = language.pick("可不指定", "可不指定"))
            }
            item {
                RadioCard(
                    selected = personaId == null,
                    title = language.pick("不指定 Persona", "不指定 Persona"),
                    subtitle = null,
                    onClick = { viewModel.selectNewChatPersona(null) },
                )
            }
            itemsIndexed(personas, key = { _, p -> p.id }) { _, p ->
                RadioCard(
                    selected = personaId == p.id,
                    title = p.name,
                    subtitle = p.summary.ifBlank { null },
                    onClick = { viewModel.selectNewChatPersona(p.id) },
                )
            }
            item {
                SectionTitle(language.pick("啟用世界設定集", "启用世界设定集"), badge = language.pick("可複選", "可复选"))
            }
            if (sets.isEmpty()) {
                item { Note(language.pick("尚未建立世界設定集。", "尚未建立世界设定集。"), Modifier.padding(vertical = 12.dp)) }
            }
            itemsIndexed(sets, key = { _, s -> s.id }) { _, s ->
                CheckCard(
                    checked = s.id in setIds,
                    title = s.name,
                    subtitle = null,
                    onClick = { viewModel.toggleNewChatWorldSet(s.id) },
                )
            }
        }
    }
}
