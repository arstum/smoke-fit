package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.SmokefitApp
import com.example.data.local.PreferencesRepository
import com.example.data.local.RecipeEntity
import com.example.data.local.RecipeFlavorEntity
import com.example.data.local.RecipeWithFlavors
import com.example.data.model.CalculatorDraft
import com.example.data.model.DraftFlavor
import com.example.data.model.MixingResult
import com.example.data.repository.RecipeRepository
import com.example.util.MixingFormulaEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SmokefitTab {
    CALCULATOR,
    RECIPES
}

data class SmokefitUiState(
    val selectedTab: SmokefitTab = SmokefitTab.CALCULATOR,
    val recipes: List<RecipeWithFlavors> = emptyList(),
    val filteredRecipes: List<RecipeWithFlavors> = emptyList(),
    val searchQuery: String = "",
    val selectedRecipeId: Long? = null,
    val calculatorDraft: CalculatorDraft = CalculatorDraft(),
    val mixingResult: MixingResult = MixingFormulaEngine.calculate(CalculatorDraft())
) {
    val selectedRecipe: RecipeWithFlavors?
        get() = recipes.firstOrNull { it.recipe.id == selectedRecipeId }
}

class SmokefitViewModel(
    private val recipeRepository: RecipeRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(SmokefitTab.CALCULATOR)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedRecipeId = MutableStateFlow<Long?>(null)
    private val _draft = MutableStateFlow(CalculatorDraft())
    private var userModifiedDraft = false

    init {
        viewModelScope.launch {
            val saved = preferencesRepository.calculatorDraft.first()
            if (!userModifiedDraft) {
                _draft.value = saved
            }
        }
    }

    val uiState: StateFlow<SmokefitUiState> = combine(
        _selectedTab,
        recipeRepository.recipes,
        _searchQuery,
        _selectedRecipeId,
        _draft
    ) { tab, recipes, query, selectedId, draft ->
        val trimmed = query.trim().lowercase()
        val filtered = if (trimmed.isEmpty()) {
            recipes
        } else {
            recipes.filter { item ->
                item.recipe.name.lowercase().contains(trimmed) ||
                    item.recipe.notes.lowercase().contains(trimmed) ||
                    item.flavors.any { it.flavorName.lowercase().contains(trimmed) }
            }
        }
        val effectiveSelectedId = selectedId?.takeIf { id -> recipes.any { it.recipe.id == id } }
        SmokefitUiState(
            selectedTab = tab,
            recipes = recipes,
            filteredRecipes = filtered,
            searchQuery = query,
            selectedRecipeId = effectiveSelectedId,
            calculatorDraft = draft,
            mixingResult = MixingFormulaEngine.calculate(draft)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SmokefitUiState()
    )

    fun selectTab(tab: SmokefitTab) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectRecipe(id: Long?) {
        _selectedRecipeId.value = id
    }

    // ---- Calculator actions ----

    fun updateDraft(transform: (CalculatorDraft) -> CalculatorDraft) {
        userModifiedDraft = true
        val next = transform(_draft.value)
        _draft.value = next
        viewModelScope.launch {
            preferencesRepository.saveCalculatorDraft(next)
        }
    }

    fun applyPgVgPreset(pg: Int, vg: Int) {
        updateDraft { it.copy(pgShare = pg.toString(), vgShare = vg.toString()) }
    }

    fun applyVolumePreset(volumeMl: Int) {
        updateDraft { it.copy(targetVolumeMl = volumeMl.toString()) }
    }

    fun addDraftFlavor(defaultName: String) {
        updateDraft { current ->
            val nextId = (current.flavors.maxOfOrNull { it.localId } ?: 0L) + 1L
            val initialPct = if (current.flavors.isEmpty()) {
                current.manualFlavorPct.ifBlank { "5" }
            } else {
                "3"
            }
            current.copy(
                flavors = current.flavors + DraftFlavor(
                    localId = nextId,
                    name = "$defaultName #$nextId",
                    percentageText = initialPct
                )
            )
        }
    }

    fun updateDraftFlavor(localId: Long, name: String, percentageText: String) {
        updateDraft { current ->
            current.copy(
                flavors = current.flavors.map { flavor ->
                    if (flavor.localId == localId) {
                        flavor.copy(name = name, percentageText = percentageText)
                    } else {
                        flavor
                    }
                }
            )
        }
    }

    fun removeDraftFlavor(localId: Long) {
        updateDraft { current ->
            current.copy(flavors = current.flavors.filterNot { it.localId == localId })
        }
    }

    fun resetCalculator() {
        updateDraft { CalculatorDraft() }
    }

    fun saveCalculatorAsRecipe(
        recipeName: String,
        defaultFlavorName: String,
        onSaved: (Long) -> Unit = {}
    ) {
        val draft = _draft.value
        val existing = draft.linkedRecipeId?.let { id ->
            uiState.value.recipes.firstOrNull { it.recipe.id == id }?.recipe
        }
        val flavorsToSave = if (draft.flavors.isNotEmpty()) {
            draft.flavors.map {
                it.name.trim().ifBlank { defaultFlavorName } to
                    MixingFormulaEngine.parseDouble(it.percentageText).coerceAtLeast(0.0)
            }
        } else {
            val pct = MixingFormulaEngine.parseDouble(draft.manualFlavorPct).coerceAtLeast(0.0)
            if (pct > 0.0) listOf(defaultFlavorName to pct) else emptyList()
        }

        val entity = (existing ?: RecipeEntity()).copy(
            id = existing?.id ?: 0L,
            name = recipeName.trim().ifBlank { "新配方" },
            targetVolumeMl = MixingFormulaEngine.parseDouble(draft.targetVolumeMl).coerceAtLeast(1.0),
            nicotineBaseMg = MixingFormulaEngine.parseDouble(draft.nicotineBaseMg).coerceAtLeast(0.0),
            targetNicotineMg = MixingFormulaEngine.parseDouble(draft.targetNicotineMg).coerceAtLeast(0.0),
            pgShare = MixingFormulaEngine.parseDouble(draft.pgShare).coerceAtLeast(0.0),
            vgShare = MixingFormulaEngine.parseDouble(draft.vgShare).coerceAtLeast(0.0),
            waterPct = MixingFormulaEngine.parseDouble(draft.waterPct).coerceAtLeast(0.0),
            updatedAt = System.currentTimeMillis()
        )

        viewModelScope.launch {
            val savedId = recipeRepository.saveRecipeWithFlavors(entity, flavorsToSave)
            updateDraft { it.copy(linkedRecipeId = savedId, linkedRecipeName = entity.name) }
            onSaved(savedId)
        }
    }

    // ---- Recipe CRUD actions ----

    fun createEmptyRecipe(defaultName: String) {
        viewModelScope.launch {
            val id = recipeRepository.createEmptyRecipe(defaultName)
            _selectedRecipeId.value = id
            _selectedTab.value = SmokefitTab.RECIPES
        }
    }

    fun updateRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            recipeRepository.updateRecipe(recipe)
        }
    }

    fun deleteRecipe(recipeId: Long) {
        viewModelScope.launch {
            recipeRepository.deleteRecipe(recipeId)
            if (_selectedRecipeId.value == recipeId) {
                _selectedRecipeId.value = null
            }
            if (_draft.value.linkedRecipeId == recipeId) {
                updateDraft { it.copy(linkedRecipeId = null, linkedRecipeName = null) }
            }
        }
    }

    fun addRecipeFlavor(recipeId: Long, defaultFlavorName: String) {
        viewModelScope.launch {
            recipeRepository.addFlavor(recipeId, defaultFlavorName, 5.0)
        }
    }

    fun updateRecipeFlavor(flavor: RecipeFlavorEntity) {
        viewModelScope.launch {
            recipeRepository.updateFlavor(flavor)
        }
    }

    fun deleteRecipeFlavor(flavorId: Long) {
        viewModelScope.launch {
            recipeRepository.deleteFlavor(flavorId)
        }
    }

    fun loadRecipeIntoCalculator(item: RecipeWithFlavors) {
        val r = item.recipe
        val draftFlavors = item.flavors.mapIndexed { idx, f ->
            DraftFlavor(
                localId = (idx + 1).toLong(),
                name = f.flavorName,
                percentageText = MixingFormulaEngine.formatNumber(f.percentage)
            )
        }
        val newDraft = CalculatorDraft(
            targetVolumeMl = MixingFormulaEngine.formatNumber(r.targetVolumeMl),
            nicotineBaseMg = MixingFormulaEngine.formatNumber(r.nicotineBaseMg),
            targetNicotineMg = MixingFormulaEngine.formatNumber(r.targetNicotineMg),
            pgShare = MixingFormulaEngine.formatNumber(r.pgShare, 0),
            vgShare = MixingFormulaEngine.formatNumber(r.vgShare, 0),
            waterPct = MixingFormulaEngine.formatNumber(r.waterPct),
            manualFlavorPct = if (draftFlavors.isEmpty()) "0" else MixingFormulaEngine.formatNumber(item.flavors.sumOf { it.percentage }),
            flavors = draftFlavors,
            linkedRecipeId = r.id,
            linkedRecipeName = r.name
        )
        _draft.value = newDraft
        _selectedTab.value = SmokefitTab.CALCULATOR
        viewModelScope.launch {
            preferencesRepository.saveCalculatorDraft(newDraft)
        }
    }

    companion object {
        fun provideFactory(app: SmokefitApp): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SmokefitViewModel(
                        recipeRepository = app.recipeRepository,
                        preferencesRepository = app.preferencesRepository
                    ) as T
                }
            }
    }
}
