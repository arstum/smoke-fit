package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RecipeEntity::class,
        RecipeFlavorEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SmokefitDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao

    companion object {
        @Volatile
        private var INSTANCE: SmokefitDatabase? = null

        fun create(context: Context): SmokefitDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                SmokefitDatabase::class.java,
                "smokefit_recipes.db"
            ).build()
        }

        fun getInstance(context: Context): SmokefitDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: create(context).also { INSTANCE = it }
            }
        }
    }
}
