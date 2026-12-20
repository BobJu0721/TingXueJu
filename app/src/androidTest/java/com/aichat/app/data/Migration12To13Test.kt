package com.aichat.app.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Migration12To13Test {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "migration12-to13-fixture.db"

    @Test fun upgradePreservesHistoryAndNewDraftSurvivesReopen() = runBlocking {
        createV9WithContent()
        val old = open(12, object : SupportSQLiteOpenHelper.Callback(12) {
            override fun onCreate(db: SupportSQLiteDatabase) = Unit
            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {
                AppDatabase.MIGRATION_9_10.migrate(db)
                AppDatabase.MIGRATION_10_11.migrate(db)
                AppDatabase.MIGRATION_11_12.migrate(db)
            }
        })
        old.writableDatabase.execSQL("UPDATE conversation_branches SET summary='old summary'")
        old.writableDatabase.execSQL("UPDATE message_versions SET authorName='Alice' WHERE id='m1v1'")
        fun snapshot(db: SupportSQLiteDatabase) = listOf("conversations", "conversation_branches",
            "branch_messages", "messages", "message_versions", "generation_contexts").map { table ->
            db.query("SELECT * FROM $table ORDER BY rowid").use { c ->
                buildList { while (c.moveToNext()) add(List(c.columnCount) { c.getString(it) }) }
            }
        }
        val before = snapshot(old.readableDatabase)
        old.close()
        fun reopen() = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(AppDatabase.MIGRATION_12_13).build()
        val room = reopen()
        val db = room.openHelper.readableDatabase
        assertEquals(13, db.version)
        assertEquals(before, snapshot(db))
        db.query("PRAGMA foreign_key_check").use { assertEquals(0, it.count) }
        val draft = ConversationInputDraftEntity("c", "甲\nB", "one")
        assertNull(room.chatDao().inputDraft("c"))
        room.chatDao().writeInput(draft)
        room.close()
        val again = reopen()
        assertEquals(draft, again.chatDao().inputDraft("c"))
        again.close()
        context.deleteDatabase(name)
        Unit
    }

    private fun createV9WithContent() {
        val file = File(context.getDatabasePath(name).absolutePath)
        file.parentFile?.mkdirs()
        file.delete()
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        Migration9To10Test.V9_SCHEMA.forEach(db::execSQL)
        db.execSQL(
            "INSERT INTO conversations (id, title, createdAt, updatedAt, contextStartAt, characterId, personaId, summary, " +
                "summaryThroughAt, backgroundImagePath, messageBubbleOpacity, reasoningMode, contextStartOrder, " +
                "summaryThroughOrder, replyLengthPreference, maxOutputTokens, tokenLimitField, historyRevision) " +
                "VALUES ('c','chat',100,200,0,NULL,NULL,'',0,'',1.0,'AUTO',0,0,'DEFAULT',NULL,'AUTO',1)",
        )
        db.execSQL("INSERT INTO messages VALUES ('m1','c','user','question',100,'m1v1',1,0)")
        db.execSQL("INSERT INTO messages VALUES ('m2','c','assistant','original',100,'m2v1',2,0)")
        db.execSQL("INSERT INTO message_versions VALUES ('m1v1','m1',1,'question',100,'ORIGINAL',NULL,'COMPLETE')")
        db.execSQL("INSERT INTO message_versions VALUES ('m2v1','m2',1,'original',100,'ORIGINAL',NULL,'COMPLETE')")
        db.execSQL(
            "INSERT INTO generation_contexts (versionId, activatedWorldEntriesJson, reasoningContent, outputTokenCount, " +
                "tokenCountEstimated, generationElapsedMillis) VALUES ('m2v1','[]','thinking',42,0,2000)",
        )
        db.version = 9
        db.close()
    }

    private fun open(version: Int, callback: SupportSQLiteOpenHelper.Callback): SupportSQLiteOpenHelper {
        val config = SupportSQLiteOpenHelper.Configuration.builder(context).name(name).callback(callback).build()
        return FrameworkSQLiteOpenHelperFactory().create(config).also { it.writableDatabase }
    }
}
