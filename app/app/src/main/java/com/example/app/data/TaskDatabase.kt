package com.example.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Локальное SQLite-хранилище задач устройств (ЛР №7А). */
data class DeviceTask(
    val id: Long,
    val deviceId: String,
    val description: String,
    val createdAt: Long
)

class TaskDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE $TABLE_TASKS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_DEVICE_ID TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT NOT NULL,
                $COLUMN_CREATED_AT INTEGER NOT NULL
            )"""
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        onCreate(db)
    }

    fun getTasks(deviceId: String): List<DeviceTask> {
        val result = mutableListOf<DeviceTask>()
        readableDatabase.query(
            TABLE_TASKS,
            arrayOf(COLUMN_ID, COLUMN_DEVICE_ID, COLUMN_DESCRIPTION, COLUMN_CREATED_AT),
            "$COLUMN_DEVICE_ID = ?",
            arrayOf(deviceId),
            null,
            null,
            "$COLUMN_CREATED_AT DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += DeviceTask(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    deviceId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEVICE_ID)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
                )
            }
        }
        return result
    }

    fun addTask(deviceId: String, description: String): Long {
        val values = ContentValues().apply {
            put(COLUMN_DEVICE_ID, deviceId)
            put(COLUMN_DESCRIPTION, description)
            put(COLUMN_CREATED_AT, System.currentTimeMillis())
        }
        return writableDatabase.insertOrThrow(TABLE_TASKS, null, values)
    }

    fun deleteTask(id: Long): Int = writableDatabase.delete(
        TABLE_TASKS,
        "$COLUMN_ID = ?",
        arrayOf(id.toString())
    )

    companion object {
        private const val DATABASE_NAME = "smart_home.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_TASKS = "device_tasks"
        private const val COLUMN_ID = "id"
        private const val COLUMN_DEVICE_ID = "device_id"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_CREATED_AT = "created_at"
    }
}
