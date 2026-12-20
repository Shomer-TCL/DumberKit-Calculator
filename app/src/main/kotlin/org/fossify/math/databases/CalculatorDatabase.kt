package org.fossify.math.databases

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.concurrent.Executors
import org.fossify.math.interfaces.CalculatorDao
import org.fossify.math.models.History

@Database(entities = [History::class], version = 1)
abstract class CalculatorDatabase : RoomDatabase() {

    abstract fun CalculatorDao(): CalculatorDao

    companion object {
        @Volatile private var db: CalculatorDatabase? = null
        private val historyExecutor = Executors.newSingleThreadExecutor()
        private var historyOwner = 0L

        // Activity ownership is claimed and checked exclusively on the main thread.
        fun claimHistoryOwner(): Long = ++historyOwner
        fun ownsHistory(owner: Long): Boolean = historyOwner == owner

        // Submission order keeps earlier writes and clears ahead of a newly opened tape.
        fun enqueueHistory(task: () -> Unit) {
            historyExecutor.execute { task() }
        }

        fun getInstance(context: Context): CalculatorDatabase = db ?: synchronized(CalculatorDatabase::class) {
            db ?: Room.databaseBuilder(
                context.applicationContext,
                CalculatorDatabase::class.java,
                "calculator.db"
            ).build().also { opened ->
                opened.openHelper.setWriteAheadLoggingEnabled(true)
                db = opened
            }
        }
    }
}
