package io.github.denis201git.tgspyglass

import android.app.Application
import androidx.room.Room
import io.github.denis201git.tgspyglass.data.database.AppDatabase
import io.github.denis201git.tgspyglass.data.database.AppDatabaseProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TGParserApplication : Application() {

    private val warmUpScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "tgparser.db"
        )
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .addMigrations(AppDatabase.MIGRATION_2_3)
            .addMigrations(AppDatabase.MIGRATION_3_4)
            .addMigrations(AppDatabase.MIGRATION_4_5)
            .addMigrations(AppDatabase.MIGRATION_5_6)
            .addMigrations(AppDatabase.MIGRATION_6_7)
            .addMigrations(AppDatabase.MIGRATION_7_8)
            .addMigrations(AppDatabase.MIGRATION_8_9)
            .addMigrations(AppDatabase.MIGRATION_9_10)
            .addMigrations(AppDatabase.MIGRATION_10_11)
            .build()
    }

    override fun onCreate() {
        super.onCreate()

        val db = database
        AppDatabaseProvider.initialize(db)

        // Open SQLite and validate the schema off the main thread while the
        // activity is starting, so the first ChannelsScreen flows do not pay
        // the full database-open cost.
        warmUpScope.launch {
            runCatching { db.openHelper.writableDatabase }
        }
    }
}