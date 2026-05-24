package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SpiceProduct::class,
        CartItem::class,
        WishlistItem::class,
        OrderItem::class,
        SpiceRecipe::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SpiceDatabase : RoomDatabase() {
    abstract fun spiceDao(): SpiceDao

    companion object {
        @Volatile
        private var INSTANCE: SpiceDatabase? = null

        fun getDatabase(context: Context): SpiceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SpiceDatabase::class.java,
                    "rempah_nusantara_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
