package iecxiv.videoreel.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import iecxiv.videoreel.features.ext.memories.data.model.MemoryDbEntity
import iecxiv.videoreel.features.ext.memories.data.storage.MemoriesDbDao
import iecxiv.videoreel.features.gallery.data.model.SearchBookmarksDbEntity
import iecxiv.videoreel.features.gallery.data.storage.SearchBookmarksDbDao

@Database(
    version = 8,
    entities = [
        SearchBookmarksDbEntity::class,
        MemoryDbEntity::class,
    ],
    autoMigrations = [
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
    ],
    exportSchema = true,
)
@TypeConverters(
    value = [
        AppDatabaseConverters::class,
    ]
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookmarks(): SearchBookmarksDbDao
    abstract fun memories(): MemoriesDbDao
}
