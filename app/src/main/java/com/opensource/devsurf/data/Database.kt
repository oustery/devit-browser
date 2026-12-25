package com.opensource.devsurf.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao interface TabDao {
    @Query("SELECT * FROM tabs ORDER BY lastAccessed DESC") suspend fun all(): List<TabEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(tab: TabEntity)
    @Query("DELETE FROM tabs WHERE tag=:tag") suspend fun delete(tag: String)
    @Query("DELETE FROM tabs") suspend fun clear()
}
@Dao interface HistoryDao {
    @Query("SELECT * FROM page_history ORDER BY visitedAt DESC LIMIT 500") fun pages(): Flow<List<PageHistoryEntity>>
    @Query("SELECT * FROM page_history ORDER BY visitedAt DESC LIMIT 8") suspend fun recent(): List<PageHistoryEntity>
    @Query("SELECT * FROM page_history WHERE title LIKE '%' || :query || '%' OR url LIKE '%' || :query || '%' ORDER BY visitedAt DESC LIMIT 12") suspend fun search(query: String): List<PageHistoryEntity>
    @Insert suspend fun add(item: PageHistoryEntity)
    @Query("DELETE FROM page_history WHERE id=:id") suspend fun delete(id: Long)
    @Query("DELETE FROM page_history") suspend fun clear()
    @Query("SELECT * FROM search_history ORDER BY createdAt DESC LIMIT 20") suspend fun searches(): List<SearchQueryEntity>
    @Insert suspend fun addSearch(item: SearchQueryEntity)
    @Query("DELETE FROM search_history") suspend fun clearSearch()
}
@Dao interface ConsoleDao {
    @Query("SELECT * FROM console_history ORDER BY createdAt DESC LIMIT 1000") suspend fun all(): List<ConsoleHistoryEntity>
    @Insert suspend fun add(item: ConsoleHistoryEntity)
    @Query("DELETE FROM console_history WHERE id NOT IN (SELECT id FROM console_history ORDER BY createdAt DESC LIMIT 1000)") suspend fun trim()
    @Query("DELETE FROM console_history") suspend fun clear()
}
@Dao interface ScriptDao {
    @Query("SELECT * FROM js_scripts ORDER BY updatedAt DESC") fun all(): Flow<List<JsUserScriptEntity>>
    @Query("SELECT * FROM js_scripts WHERE autoInject=1 AND injectOnStart=:start") suspend fun auto(start: Boolean): List<JsUserScriptEntity>
    @Query("SELECT * FROM js_scripts ORDER BY updatedAt DESC") suspend fun list(): List<JsUserScriptEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(item: JsUserScriptEntity): Long
    @Query("DELETE FROM js_scripts WHERE id=:id") suspend fun delete(id: Long)
}
@Dao interface PermissionDao {
    @Query("SELECT * FROM site_permissions ORDER BY updatedAt DESC") fun all(): Flow<List<SitePermissionEntity>>
    @Query("SELECT * FROM site_permissions WHERE origin=:origin AND permission=:permission LIMIT 1") suspend fun get(origin: String, permission: String): SitePermissionEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(item: SitePermissionEntity)
    @Query("DELETE FROM site_permissions") suspend fun clear()
}
@Database(entities = [TabEntity::class, PageHistoryEntity::class, SearchQueryEntity::class, ConsoleHistoryEntity::class, JsUserScriptEntity::class, SitePermissionEntity::class], version = 1, exportSchema = true)
abstract class BrowserDatabase : RoomDatabase() { abstract fun tabs(): TabDao; abstract fun history(): HistoryDao; abstract fun console(): ConsoleDao; abstract fun scripts(): ScriptDao; abstract fun permissions(): PermissionDao }

@Dao interface ToolsDao {
    @Query("SELECT * FROM api_environments ORDER BY name") fun environments(): Flow<List<ApiEnvironmentEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putEnvironment(item: ApiEnvironmentEntity): Long
    @Query("DELETE FROM api_environments WHERE id=:id") suspend fun deleteEnvironment(id: Long)
    @Query("SELECT * FROM api_collections ORDER BY name") fun collections(): Flow<List<ApiCollectionEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putCollection(item: ApiCollectionEntity): Long
    @Query("DELETE FROM api_collections WHERE id=:id") suspend fun deleteCollection(id: Long)
    @Query("SELECT * FROM saved_api_requests ORDER BY updatedAt DESC") fun saved(): Flow<List<SavedApiRequestEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putSaved(item: SavedApiRequestEntity): Long
    @Query("DELETE FROM saved_api_requests WHERE id=:id") suspend fun deleteSaved(id: Long)
    @Query("SELECT * FROM api_history ORDER BY createdAt DESC LIMIT 1000") fun history(): Flow<List<ApiHistoryEntity>>
    @Insert suspend fun addHistory(item: ApiHistoryEntity): Long
    @Query("DELETE FROM api_history") suspend fun clearHistory()
    @Query("SELECT * FROM override_rules ORDER BY sortOrder") fun overrides(): Flow<List<OverrideRuleEntity>>
    @Query("SELECT * FROM override_rules WHERE enabled=1 ORDER BY sortOrder") suspend fun activeOverrides(): List<OverrideRuleEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putOverride(item: OverrideRuleEntity): Long
    @Query("DELETE FROM override_rules WHERE id=:id") suspend fun deleteOverride(id: Long)
}
@Database(entities = [ApiEnvironmentEntity::class, ApiCollectionEntity::class, SavedApiRequestEntity::class, ApiHistoryEntity::class, OverrideRuleEntity::class], version = 1, exportSchema = true)
abstract class ToolsDatabase : RoomDatabase() { abstract fun tools(): ToolsDao }
