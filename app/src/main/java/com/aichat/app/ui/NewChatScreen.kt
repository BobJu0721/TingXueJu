package com.aichat.app.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*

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
        containerColor = Color.Transparent,
        topBar = { PageTopBar(language.pick("開始新對話", "开始新对话"), language, onBack) },
        bottomBar = {
            BottomActionBar {
                Button(
                    onClick = viewModel::createConfiguredConversation,
                    Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    shape = appButtonShape(),
                ) { Text(language.pick("開始對話", "开始对话"), style = MaterialTheme.typography.titleMedium) }
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                // 這場戲的主角：海報橫幅。
                val shape = RoundedCornerShape(32.dp)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 208.dp)
                        .clip(shape)
                        .iceSurface(character?.id ?: "none")
                        .border(1.dp, Color.White.copy(alpha = 0.32f), shape)
                        .padding(24.dp),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Column {
                        Text(
                            character?.name ?: language.pick("一般聊天", "一般聊天"),
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!character?.summary.isNullOrBlank()) Text(
                            character?.summary.orEmpty(),
                            Modifier.padding(top = 6.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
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
                item {
                    Text(
                        language.pick("尚未建立世界設定集。", "尚未建立世界设定集。"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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
