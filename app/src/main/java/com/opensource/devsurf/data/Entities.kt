package com.opensource.devsurf.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabs") data class TabEntity(@PrimaryKey val tag: String, val url: String, val title: String = "", val extractedUrl: String? = null, val lastAccessed: Long = System.currentTimeMillis())
@Entity(tableName = "page_history") data class PageHistoryEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val url: String, val title: String, val visitedAt: Long = System.currentTimeMillis())
@Entity(tableName = "search_history") data class SearchQueryEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val query: String, val createdAt: Long = System.currentTimeMillis())
@Entity(tableName = "console_history") data class ConsoleHistoryEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val command: String, val createdAt: Long = System.currentTimeMillis())
@Entity(tableName = "js_scripts") data class JsUserScriptEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val fileName: String, val injectOnStart: Boolean = true, val autoInject: Boolean = false, val createdAt: Long = System.currentTimeMillis(), val updatedAt: Long = System.currentTimeMillis())
@Entity(tableName = "site_permissions", primaryKeys = ["origin", "permission"]) data class SitePermissionEntity(val origin: String, val permission: String, val decision: String, val updatedAt: Long = System.currentTimeMillis())

@Entity(tableName = "api_environments") data class ApiEnvironmentEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val variablesJson: String = "{}")
@Entity(tableName = "api_collections") data class ApiCollectionEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val parentId: Long? = null)
@Entity(tableName = "saved_api_requests") data class SavedApiRequestEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val collectionId: Long? = null, val name: String, val method: String, val url: String, val params: String = "{}", val headers: String = "{}", val auth: String = "", val bodyType: String = "none", val bodyRef: String? = null, val timeouts: String = "{}", val options: String = "{}", val updatedAt: Long = System.currentTimeMillis())
@Entity(tableName = "api_history") data class ApiHistoryEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val method: String, val url: String, val responseMeta: String = "{}", val bodyFile: String? = null, val createdAt: Long = System.currentTimeMillis())
@Entity(tableName = "override_rules") data class OverrideRuleEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val sitePattern: String, val urlGlob: String, val name: String, val type: String = "mock", val mockStatus: Int = 200, val headersJson: String = "{}", val bodyFile: String? = null, val enabled: Boolean = true, val sortOrder: Int = 0)
