package io.github.denis201git.tgspyglass.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.denis201git.tgspyglass.data.database.dao.ChannelDao
import io.github.denis201git.tgspyglass.data.database.dao.FolderDao
import io.github.denis201git.tgspyglass.data.database.dao.MediaDao
import io.github.denis201git.tgspyglass.data.database.dao.MessageDao
import io.github.denis201git.tgspyglass.data.database.entity.ChannelEntity
import io.github.denis201git.tgspyglass.data.database.entity.FolderEntity
import io.github.denis201git.tgspyglass.data.database.entity.MediaEntity
import io.github.denis201git.tgspyglass.data.database.entity.MessageEntity

@Database(
    entities = [
        ChannelEntity::class,
        FolderEntity::class,
        MessageEntity::class,
        MediaEntity::class
    ],
    version = 11,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun channelDao(): ChannelDao

    abstract fun folderDao(): FolderDao

    abstract fun messageDao(): MessageDao

    abstract fun mediaDao(): MediaDao

    companion object {

        val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE media ADD COLUMN notSupported INTEGER NOT NULL DEFAULT 0"
                )

            }

        }

        val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE messages ADD COLUMN links TEXT NOT NULL DEFAULT ''"
                )

            }

        }

        val MIGRATION_3_4 = object : Migration(3, 4) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE messages ADD COLUMN formatting TEXT NOT NULL DEFAULT ''"
                )

            }

        }

        val MIGRATION_4_5 = object : Migration(4, 5) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE messages ADD COLUMN reply TEXT NOT NULL DEFAULT ''"
                )

            }

        }

        val MIGRATION_5_6 = object : Migration(5, 6) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE messages ADD COLUMN forward TEXT NOT NULL DEFAULT ''"
                )

            }

        }

        val MIGRATION_6_7 = object : Migration(6, 7) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE messages ADD COLUMN notSupported INTEGER NOT NULL DEFAULT 0"
                )

            }

        }

        val MIGRATION_7_8 = object : Migration(7, 8) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE channels ADD COLUMN avatarUrl TEXT NOT NULL DEFAULT ''"
                )

            }

        }

        val MIGRATION_8_9 = object : Migration(8, 9) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `folders` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`sortOrder` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "ALTER TABLE channels ADD COLUMN folderId INTEGER"
                )

            }

        }

        val MIGRATION_10_11 = object : Migration(10, 11) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_channels_folderId_sortOrder_name_telegramId` " +
                        "ON `channels` (`folderId`, `sortOrder`, `name`, `telegramId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_channels_sortOrder_name_telegramId` " +
                        "ON `channels` (`sortOrder`, `name`, `telegramId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_folders_sortOrder_id` " +
                        "ON `folders` (`sortOrder`, `id`)"
                )

            }

        }

        val MIGRATION_9_10 = object : Migration(9, 10) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE channels ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0"
                )
                // Keep the existing alphabetical channel order after upgrading.
                db.execSQL(
                    "UPDATE channels SET sortOrder = (" +
                        "SELECT COUNT(*) FROM channels AS other " +
                        "WHERE other.name < channels.name " +
                        "OR (other.name = channels.name " +
                        "AND other.telegramId < channels.telegramId)" +
                        ")"
                )

            }

        }

    }

}