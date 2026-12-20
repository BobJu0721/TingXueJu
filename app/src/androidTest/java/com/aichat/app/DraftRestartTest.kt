package com.aichat.app

import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.aichat.app.data.AppDatabase
import com.aichat.app.data.ConversationEntity
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class DraftRestartTest {
    @Test fun persistentInput() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val phase = InstrumentationRegistry.getArguments().getString("draftPhase")
        val db = Room.databaseBuilder(context, AppDatabase::class.java, "isolated-restart.db").build()
        val app = AppContainer(context, db)
        val repo = app.conversationRepository
        val vm = ChatViewModel(app)
        try {
            val id = "restart-room"
            val content = "未送出\nsecond line"
            if (phase != "verify") {
                repo.upsertConversation(ConversationEntity(id, "Fixture", 1, 1))
                vm.selectConversation(id)
                vm.setInput(content)
                withTimeout(10000) { while (repo.readInput(id)?.content != content) delay(20) }
            }
            vm.selectConversation(id)
            withTimeout(10000) { while (vm.input.value != content || vm.selectedConversation.value == null) delay(20) }
            assertEquals(content, vm.input.value)
            assertTrue(repo.getMessages(id).isEmpty())
        } finally {
            vm.viewModelScope.cancel()
            db.close()
        }
    }
}
