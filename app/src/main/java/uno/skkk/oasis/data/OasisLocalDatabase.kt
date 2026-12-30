package uno.skkk.oasis.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * 本地 SQLite 数据库（oasis.db）：持久化设备分组、设备分组映射、备注与置顶顺序。
 * 登录 token、主题和小部件参数仍保留在 SharedPreferences，以兼容官方凭据注入及现有小部件。
 */
class OasisLocalDatabase(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION,
) {
    private val gson = Gson()

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE device_groups (
                id TEXT PRIMARY KEY NOT NULL,
                name TEXT NOT NULL,
                device_ids TEXT NOT NULL DEFAULT '[]',
                sort_order INTEGER NOT NULL DEFAULT 0,
                is_default INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE device_group_map (
                device_id TEXT PRIMARY KEY NOT NULL,
                group_id TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE device_notes (
                device_id TEXT PRIMARY KEY NOT NULL,
                note TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE pinned_devices (
                device_id TEXT PRIMARY KEY NOT NULL,
                pin_order INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE meta (
                key TEXT PRIMARY KEY NOT NULL,
                value TEXT NOT NULL
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun isDeviceDataMigrated(): Boolean {
        readableDatabase.rawQuery("SELECT value FROM meta WHERE key = ?", arrayOf(KEY_DEVICE_MIGRATED)).use { cursor ->
            return cursor.moveToFirst() && cursor.getString(0) == "1"
        }
    }

    fun markDeviceDataMigrated() {
        writableDatabase.execSQL(
            "INSERT OR REPLACE INTO meta(key, value) VALUES(?, ?)",
            arrayOf(KEY_DEVICE_MIGRATED, "1"),
        )
    }

    fun loadDeviceGroups(): List<OasisDeviceGroup> {
        val result = mutableListOf<OasisDeviceGroup>()
        readableDatabase.rawQuery(
            "SELECT id, name, device_ids, sort_order, is_default FROM device_groups ORDER BY sort_order ASC, rowid ASC",
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val ids = runCatching {
                    gson.fromJson<List<String>>(cursor.getString(2), object : TypeToken<List<String>>() {}.type)
                }.getOrDefault(emptyList())
                result += OasisDeviceGroup(
                    id = cursor.getString(0),
                    name = cursor.getString(1),
                    deviceIds = ids ?: emptyList(),
                    sortOrder = cursor.getInt(3),
                    isDefault = cursor.getInt(4) != 0,
                )
            }
        }
        return result
    }

    fun loadGroupMap(): Map<String, String> {
        val result = linkedMapOf<String, String>()
        readableDatabase.rawQuery("SELECT device_id, group_id FROM device_group_map", null).use { cursor ->
            while (cursor.moveToNext()) result[cursor.getString(0)] = cursor.getString(1)
        }
        return result
    }

    fun loadNotes(): Map<String, String> {
        val result = linkedMapOf<String, String>()
        readableDatabase.rawQuery("SELECT device_id, note FROM device_notes", null).use { cursor ->
            while (cursor.moveToNext()) result[cursor.getString(0)] = cursor.getString(1)
        }
        return result
    }

    fun loadPinnedIds(): List<String> {
        val result = mutableListOf<String>()
        readableDatabase.rawQuery("SELECT device_id FROM pinned_devices ORDER BY pin_order ASC", null).use { cursor ->
            while (cursor.moveToNext()) result += cursor.getString(0)
        }
        return result
    }

    fun saveDeviceLocal(
        groups: List<OasisDeviceGroup>,
        groupMap: Map<String, String>,
        notes: Map<String, String>,
        pinnedIds: List<String>,
    ) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("device_groups", null, null)
            db.delete("device_group_map", null, null)
            db.delete("device_notes", null, null)
            db.delete("pinned_devices", null, null)
            groups.forEachIndexed { index, group ->
                db.insertOrThrow(
                    "device_groups",
                    null,
                    ContentValues().apply {
                        put("id", group.id)
                        put("name", group.name)
                        put("device_ids", gson.toJson(group.deviceIds))
                        put("sort_order", group.sortOrder.takeIf { it != 0 } ?: index)
                        put("is_default", if (group.isDefault) 1 else 0)
                    },
                )
            }
            groupMap.forEach { (deviceId, groupId) ->
                db.insertOrThrow(
                    "device_group_map",
                    null,
                    ContentValues().apply {
                        put("device_id", deviceId)
                        put("group_id", groupId)
                    },
                )
            }
            notes.forEach { (deviceId, note) ->
                db.insertOrThrow(
                    "device_notes",
                    null,
                    ContentValues().apply {
                        put("device_id", deviceId)
                        put("note", note)
                    },
                )
            }
            pinnedIds.forEachIndexed { index, deviceId ->
                db.insertOrThrow(
                    "pinned_devices",
                    null,
                    ContentValues().apply {
                        put("device_id", deviceId)
                        put("pin_order", index)
                    },
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        const val DATABASE_NAME = "oasis.db"
        const val DATABASE_VERSION = 1
        private const val KEY_DEVICE_MIGRATED = "device_local_migrated"
    }
}
