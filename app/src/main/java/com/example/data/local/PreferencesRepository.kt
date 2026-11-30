package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CalculatorDraft
import com.example.data.model.DraftFlavor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private val Context.smokefitDataStore: DataStore<Preferences> by preferencesDataStore(name = "smokefit_prefs")

class PreferencesRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val flavorListSerializer = ListSerializer(DraftFlavor.serializer())

    private object Keys {
        val TARGET_VOLUME_ML = stringPreferencesKey("target_volume_ml")
        val NICOTINE_BASE_MG = stringPreferencesKey("nicotine_base_mg")
        val TARGET_NICOTINE_MG = stringPreferencesKey("target_nicotine_mg")
        val PG_SHARE = stringPreferencesKey("pg_share")
        val VG_SHARE = stringPreferencesKey("vg_share")
        val WATER_PCT = stringPreferencesKey("water_pct")
        val MANUAL_FLAVOR_PCT = stringPreferencesKey("manual_flavor_pct")
        val FLAVORS_JSON = stringPreferencesKey("flavors_json")
        val LINKED_RECIPE_ID = longPreferencesKey("linked_recipe_id")
        val LINKED_RECIPE_NAME = stringPreferencesKey("linked_recipe_name")
    }

    val calculatorDraft: Flow<CalculatorDraft> = context.smokefitDataStore.data.map { prefs ->
        val flavorsRaw = prefs[Keys.FLAVORS_JSON]
        val parsedFlavors = if (!flavorsRaw.isNullOrBlank()) {
            runCatching { json.decodeFromString(flavorListSerializer, flavorsRaw) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val linkedId = prefs[Keys.LINKED_RECIPE_ID]
        CalculatorDraft(
            targetVolumeMl = prefs[Keys.TARGET_VOLUME_ML] ?: "60",
            nicotineBaseMg = prefs[Keys.NICOTINE_BASE_MG] ?: "48",
            targetNicotineMg = prefs[Keys.TARGET_NICOTINE_MG] ?: "3",
            pgShare = prefs[Keys.PG_SHARE] ?: "50",
            vgShare = prefs[Keys.VG_SHARE] ?: "50",
            waterPct = prefs[Keys.WATER_PCT] ?: "0",
            manualFlavorPct = prefs[Keys.MANUAL_FLAVOR_PCT] ?: "8",
            flavors = parsedFlavors,
            linkedRecipeId = if (linkedId != null && linkedId > 0L) linkedId else null,
            linkedRecipeName = prefs[Keys.LINKED_RECIPE_NAME]?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun saveCalculatorDraft(draft: CalculatorDraft) {
        context.smokefitDataStore.edit { prefs ->
            prefs[Keys.TARGET_VOLUME_ML] = draft.targetVolumeMl
            prefs[Keys.NICOTINE_BASE_MG] = draft.nicotineBaseMg
            prefs[Keys.TARGET_NICOTINE_MG] = draft.targetNicotineMg
            prefs[Keys.PG_SHARE] = draft.pgShare
            prefs[Keys.VG_SHARE] = draft.vgShare
            prefs[Keys.WATER_PCT] = draft.waterPct
            prefs[Keys.MANUAL_FLAVOR_PCT] = draft.manualFlavorPct
            prefs[Keys.FLAVORS_JSON] = json.encodeToString(flavorListSerializer, draft.flavors)
            if (draft.linkedRecipeId != null && draft.linkedRecipeId > 0L) {
                prefs[Keys.LINKED_RECIPE_ID] = draft.linkedRecipeId
                prefs[Keys.LINKED_RECIPE_NAME] = draft.linkedRecipeName.orEmpty()
            } else {
                prefs.remove(Keys.LINKED_RECIPE_ID)
                prefs.remove(Keys.LINKED_RECIPE_NAME)
            }
        }
    }
}
