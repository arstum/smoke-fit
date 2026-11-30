package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Transaction
    @Query("SELECT * FROM recipes ORDER BY updated_at DESC")
    fun observeRecipesWithFlavors(): Flow<List<RecipeWithFlavors>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Update
    suspend fun updateRecipe(recipe: RecipeEntity)

    @Query("DELETE FROM recipes WHERE id = :id")
    suspend fun deleteRecipeById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlavor(flavor: RecipeFlavorEntity): Long

    @Update
    suspend fun updateFlavor(flavor: RecipeFlavorEntity)

    @Query("DELETE FROM recipe_flavors WHERE id = :id")
    suspend fun deleteFlavorById(id: Long)

    @Query("DELETE FROM recipe_flavors WHERE recipe_id = :recipeId")
    suspend fun deleteFlavorsForRecipe(recipeId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlavors(flavors: List<RecipeFlavorEntity>)

    @Transaction
    suspend fun saveRecipeWithFlavors(
        recipe: RecipeEntity,
        flavors: List<Pair<String, Double>>
    ): Long {
        val recipeId = insertRecipe(recipe.copy(updatedAt = System.currentTimeMillis()))
        deleteFlavorsForRecipe(recipeId)
        if (flavors.isNotEmpty()) {
            insertFlavors(
                flavors.map { (name, pct) ->
                    RecipeFlavorEntity(
                        recipeId = recipeId,
                        flavorName = name,
                        percentage = pct
                    )
                }
            )
        }
        return recipeId
    }
}
