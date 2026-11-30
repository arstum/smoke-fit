package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RecipeEntity
import com.example.data.local.RecipeFlavorEntity
import com.example.data.local.RecipeWithFlavors
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.DeleteOutlineButton
import com.example.ui.components.EmptyListState
import com.example.ui.components.HalfStarRatingBar
import com.example.ui.components.ItemImageAvatar
import com.example.ui.components.ItemImageSection
import com.example.ui.components.StarRatingReadOnly
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.TechCyan
import com.example.ui.theme.TechGreen
import com.example.util.MixingFormulaEngine
import kotlinx.coroutines.delay

@Composable
fun RecipesListPane(
    recipes: List<RecipeWithFlavors>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (recipes.isEmpty()) {
        EmptyListState(
            icon = Icons.Default.LocalDrink,
            message = stringResource(R.string.recipes_empty),
            modifier = modifier.testTag("recipes_empty_state")
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("recipes_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(recipes, key = { it.recipe.id }) { item ->
            val recipe = item.recipe
            val isSelected = recipe.id == selectedId
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(recipe.id) }
                    .testTag("recipe_card_${recipe.id}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    }
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) TechCyan else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ItemImageAvatar(
                        imageBytes = recipe.imageBytes,
                        fallbackIcon = Icons.Default.LocalDrink,
                        contentDescription = recipe.name,
                        size = 48.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = recipe.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.recipe_steep_badge,
                                        recipe.steepDays.toString()
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TechCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = stringResource(
                                R.string.recipe_summary_line,
                                MixingFormulaEngine.formatNumber(recipe.targetVolumeMl, 0),
                                MixingFormulaEngine.formatNumber(recipe.targetNicotineMg, 1),
                                MixingFormulaEngine.formatNumber(recipe.pgShare, 0),
                                MixingFormulaEngine.formatNumber(recipe.vgShare, 0)
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StarRatingReadOnly(rating = recipe.rating)
                            if (item.flavors.isNotEmpty()) {
                                val flavorSummary = item.flavors.joinToString(" · ") {
                                    "${it.flavorName} ${MixingFormulaEngine.formatNumber(it.percentage, 1)}%"
                                }
                                Text(
                                    text = flavorSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TechGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeDetailPane(
    item: RecipeWithFlavors?,
    onUpdateRecipe: (RecipeEntity) -> Unit,
    onDeleteRecipe: (Long) -> Unit,
    onAddFlavor: (Long, String) -> Unit,
    onUpdateFlavor: (RecipeFlavorEntity) -> Unit,
    onDeleteFlavor: (Long) -> Unit,
    onLoadToCalculator: (RecipeWithFlavors) -> Unit,
    onExportPdf: (RecipeWithFlavors) -> Unit,
    onSharePdf: (RecipeWithFlavors) -> Unit,
    onPickImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (item == null) {
        EmptyListState(
            icon = Icons.Default.LocalDrink,
            message = stringResource(R.string.recipes_select_prompt),
            modifier = modifier
        )
        return
    }

    val recipe = item.recipe
    val defaultFlavorName = stringResource(R.string.flavor_default_name)

    var name by remember(recipe.id) { mutableStateOf(recipe.name) }
    var targetVolumeText by remember(recipe.id) {
        mutableStateOf(MixingFormulaEngine.formatNumber(recipe.targetVolumeMl))
    }
    var nicBaseText by remember(recipe.id) {
        mutableStateOf(MixingFormulaEngine.formatNumber(recipe.nicotineBaseMg))
    }
    var targetNicText by remember(recipe.id) {
        mutableStateOf(MixingFormulaEngine.formatNumber(recipe.targetNicotineMg))
    }
    var pgShareText by remember(recipe.id) {
        mutableStateOf(MixingFormulaEngine.formatNumber(recipe.pgShare, 0))
    }
    var vgShareText by remember(recipe.id) {
        mutableStateOf(MixingFormulaEngine.formatNumber(recipe.vgShare, 0))
    }
    var waterPctText by remember(recipe.id) {
        mutableStateOf(MixingFormulaEngine.formatNumber(recipe.waterPct))
    }
    var steepDaysText by remember(recipe.id) {
        mutableStateOf(recipe.steepDays.toString())
    }
    var rating by remember(recipe.id) { mutableIntStateOf(recipe.rating) }
    var notes by remember(recipe.id) { mutableStateOf(recipe.notes) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDeleteImageDialog by remember { mutableStateOf(false) }

    LaunchedEffect(
        recipe.id,
        name,
        targetVolumeText,
        nicBaseText,
        targetNicText,
        pgShareText,
        vgShareText,
        waterPctText,
        steepDaysText,
        rating,
        notes
    ) {
        delay(250)
        val updated = recipe.copy(
            name = name.ifBlank { recipe.name },
            targetVolumeMl = MixingFormulaEngine.parseDouble(targetVolumeText).coerceAtLeast(1.0),
            nicotineBaseMg = MixingFormulaEngine.parseDouble(nicBaseText).coerceAtLeast(0.0),
            targetNicotineMg = MixingFormulaEngine.parseDouble(targetNicText).coerceAtLeast(0.0),
            pgShare = MixingFormulaEngine.parseDouble(pgShareText).coerceAtLeast(0.0),
            vgShare = MixingFormulaEngine.parseDouble(vgShareText).coerceAtLeast(0.0),
            waterPct = MixingFormulaEngine.parseDouble(waterPctText).coerceAtLeast(0.0),
            steepDays = steepDaysText.trim().toIntOrNull()?.coerceAtLeast(0) ?: 0,
            rating = rating,
            notes = notes
        )
        if (updated != recipe) {
            onUpdateRecipe(updated)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Primary Actions Card
            Button(
                onClick = { onLoadToCalculator(item) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TechCyan,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("load_to_calculator_button")
            ) {
                Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_load_to_calculator),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onExportPdf(item) },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("recipe_export_pdf_button")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_export_pdf))
                }
                OutlinedButton(
                    onClick = { onSharePdf(item) },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("recipe_share_pdf_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_share_pdf))
                }
            }

            // Cover Photo
            ItemImageSection(
                imageBytes = recipe.imageBytes,
                fallbackIcon = Icons.Default.LocalDrink,
                onPickImage = onPickImage,
                onRequestDeleteImage = { showDeleteImageDialog = true }
            )

            // Basic Metadata
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.recipe_name_label)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recipe_name_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = targetVolumeText,
                            onValueChange = { targetVolumeText = it },
                            label = { Text(stringResource(R.string.calc_total_volume_ml)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("recipe_volume_input")
                        )
                        OutlinedTextField(
                            value = steepDaysText,
                            onValueChange = { steepDaysText = it },
                            label = { Text(stringResource(R.string.recipe_steep_days)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("recipe_steep_days_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = nicBaseText,
                            onValueChange = { nicBaseText = it },
                            label = { Text(stringResource(R.string.calc_nicotine_base_mg)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("recipe_nic_base_input")
                        )
                        OutlinedTextField(
                            value = targetNicText,
                            onValueChange = { targetNicText = it },
                            label = { Text(stringResource(R.string.calc_target_nicotine_mg)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("recipe_target_nic_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = pgShareText,
                            onValueChange = { pgShareText = it },
                            label = { Text(stringResource(R.string.calc_pg_share_pct)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = vgShareText,
                            onValueChange = { vgShareText = it },
                            label = { Text(stringResource(R.string.calc_vg_share_pct)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = waterPctText,
                            onValueChange = { waterPctText = it },
                            label = { Text(stringResource(R.string.calc_water_pct)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    HalfStarRatingBar(
                        rating = rating,
                        onRatingChange = { rating = it }
                    )
                }
            }

            // Flavor Components Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.recipe_flavors_title),
                            style = MaterialTheme.typography.titleSmall
                        )
                        TextButton(
                            onClick = { onAddFlavor(recipe.id, defaultFlavorName) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("recipe_add_flavor_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_add_flavor))
                        }
                    }

                    item.flavors.forEach { flavor ->
                        RecipeFlavorRow(
                            flavor = flavor,
                            onUpdateFlavor = onUpdateFlavor,
                            onDeleteFlavor = { onDeleteFlavor(flavor.id) }
                        )
                    }
                }
            }

            // Notes Card
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.recipe_notes)) },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recipe_notes_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                DeleteOutlineButton(onDelete = { showDeleteDialog = true })
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = stringResource(R.string.action_delete),
            message = stringResource(R.string.dialog_confirm_delete_recipe, recipe.name),
            confirmText = stringResource(R.string.action_delete),
            onConfirm = {
                showDeleteDialog = false
                onDeleteRecipe(recipe.id)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (showDeleteImageDialog) {
        ConfirmDialog(
            title = stringResource(R.string.action_remove_image),
            message = stringResource(R.string.dialog_confirm_delete_image),
            confirmText = stringResource(R.string.action_remove_image),
            onConfirm = {
                showDeleteImageDialog = false
                onUpdateRecipe(recipe.copy(imageBytes = null))
            },
            onDismiss = { showDeleteImageDialog = false }
        )
    }
}

@Composable
private fun RecipeFlavorRow(
    flavor: RecipeFlavorEntity,
    onUpdateFlavor: (RecipeFlavorEntity) -> Unit,
    onDeleteFlavor: () -> Unit
) {
    var name by remember(flavor.id) { mutableStateOf(flavor.flavorName) }
    var pctText by remember(flavor.id) {
        mutableStateOf(MixingFormulaEngine.formatNumber(flavor.percentage))
    }

    LaunchedEffect(flavor.id, name, pctText) {
        delay(250)
        val updated = flavor.copy(
            flavorName = name.ifBlank { flavor.flavorName },
            percentage = MixingFormulaEngine.parseDouble(pctText).coerceAtLeast(0.0)
        )
        if (updated != flavor) {
            onUpdateFlavor(updated)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.flavor_name_label)) },
            singleLine = true,
            modifier = Modifier
                .weight(1.4f)
                .testTag("recipe_flavor_name_${flavor.id}")
        )
        OutlinedTextField(
            value = pctText,
            onValueChange = { pctText = it },
            label = { Text(stringResource(R.string.flavor_pct_label)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .weight(0.8f)
                .testTag("recipe_flavor_pct_${flavor.id}")
        )
        IconButton(
            onClick = onDeleteFlavor,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("recipe_flavor_delete_${flavor.id}")
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = stringResource(R.string.action_delete),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}
