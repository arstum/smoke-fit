package com.example.data.repository

import com.example.data.local.RecipeDao
import com.example.data.local.RecipeEntity
import com.example.data.local.RecipeFlavorEntity
import com.example.data.local.RecipeWithFlavors
import kotlinx.coroutines.flow.Flow

class RecipeRepository(private val dao: RecipeDao) {

    val recipes: Flow<List<RecipeWithFlavors>> = dao.observeRecipesWithFlavors()

    suspend fun createEmptyRecipe(defaultName: String): Long {
        return dao.insertRecipe(
            RecipeEntity(
                name = defaultName,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveRecipeWithFlavors(
        recipe: RecipeEntity,
        flavors: List<Pair<String, Double>>
    ): Long {
        return dao.saveRecipeWithFlavors(recipe, flavors)
    }

    suspend fun updateRecipe(recipe: RecipeEntity) {
        dao.updateRecipe(recipe.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteRecipe(recipeId: Long) {
        dao.deleteRecipeById(recipeId)
    }

    suspend fun addFlavor(recipeId: Long, flavorName: String, percentage: Double): Long {
        return dao.insertFlavor(
            RecipeFlavorEntity(
                recipeId = recipeId,
                flavorName = flavorName,
                percentage = percentage
            )
        )
    }

    suspend fun updateFlavor(flavor: RecipeFlavorEntity) {
        dao.updateFlavor(flavor)
    }

    suspend fun deleteFlavor(flavorId: Long) {
        dao.deleteFlavorById(flavorId)
    }
}
