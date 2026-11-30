package com.example

import android.app.Application
import com.example.data.local.PreferencesRepository
import com.example.data.local.SmokefitDatabase
import com.example.data.repository.RecipeRepository

class SmokefitApp : Application() {
    lateinit var database: SmokefitDatabase
        private set
    lateinit var recipeRepository: RecipeRepository
        private set
    lateinit var preferencesRepository: PreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = SmokefitDatabase.create(this)
        recipeRepository = RecipeRepository(database.recipeDao())
        preferencesRepository = PreferencesRepository(this)
    }
}
