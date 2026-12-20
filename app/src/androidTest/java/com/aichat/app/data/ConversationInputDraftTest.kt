package com.aichat.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ConversationInputDraftTest {
    @Test fun sendOnlyClearsMatchingEditAndNeverRecreatesDeletedRoom() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "draft-${java.util.UUID.randomUUID()}.db"
        fun open() = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        val first = open()
        val repo = ConversationRepository(first.chatDao())
        val a = ConversationInputDraftEntity("a", "甲\nA", "one")
        val b = ConversationInputDraftEntity("b", "B\n乙", "two")
        for (draft in listOf(a, b)) {
            repo.upsertConversation(ConversationEntity(draft.conversationId, "chat", 1, 1))
            repo.saveInput(draft)
        }
        first.close()
        val next = open()
        val restored = ConversationRepository(next.chatDao())
        assertEquals(a, restored.readInput("a"))
        assertEquals(b, restored.readInput("b"))
        val room = restored.getConversation("a")!!
        val newer = a.copy(editId = "three")
        restored.saveInput(newer)
        assertNull(restored.sendInput(a, "wrong", room.historyRevision))
        assertNotNull(restored.sendInput(a, room.activeBranchId, room.historyRevision))
        assertEquals(newer, restored.readInput("a"))
        restored.deleteConversation(room)
        restored.saveInput(a)
        assertNull(restored.readInput("a"))
        assertEquals(b, restored.readInput("b"))
        restored.saveInput(b.copy(content = ""))
        assertNull(restored.readInput("b"))
        next.close()
        context.deleteDatabase(name)
        Unit
    }
}
