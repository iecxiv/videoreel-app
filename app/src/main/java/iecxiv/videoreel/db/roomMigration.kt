package iecxiv.videoreel.db

import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Clean lambda-based [androidx.room.migration.Migration] implementation.
 */
internal fun roomMigration(
    from: Int,
    to: Int,
    migration: SupportSQLiteDatabase.() -> Unit,
) = object : androidx.room.migration.Migration(from, to) {
    override fun migrate(db: SupportSQLiteDatabase) = db.run(migration)
}
