package com.woba.gestion

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class TransactionItem(val id: Long, val type: String, val amount: Long,
    val category: String, val note: String, val createdAt: Long)

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "woba_gestion.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE transactions (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL, amount INTEGER NOT NULL, category TEXT NOT NULL, note TEXT NOT NULL, created_at INTEGER NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun add(type: String, amount: Long, category: String, note: String) {
        val values = ContentValues().apply {
            put("type", type); put("amount", amount); put("category", category)
            put("note", note); put("created_at", System.currentTimeMillis())
        }
        writableDatabase.insert("transactions", null, values)
    }

    fun all(): List<TransactionItem> {
        val result = mutableListOf<TransactionItem>()
        readableDatabase.rawQuery("SELECT id,type,amount,category,note,created_at FROM transactions ORDER BY created_at DESC", null).use { c ->
            while (c.moveToNext()) result.add(TransactionItem(c.getLong(0), c.getString(1),
                c.getLong(2), c.getString(3), c.getString(4), c.getLong(5)))
        }
        return result
    }

    fun totals(start: Long, end: Long): Pair<Long, Long> {
        var income = 0L; var expense = 0L
        readableDatabase.rawQuery("SELECT type, COALESCE(SUM(amount),0) FROM transactions WHERE created_at >= ? AND created_at < ? GROUP BY type",
            arrayOf(start.toString(), end.toString())).use { c ->
            while (c.moveToNext()) {
                if (c.getString(0) == "ENTRÉE") income = c.getLong(1) else expense = c.getLong(1)
            }
        }
        return income to expense
    }
}
