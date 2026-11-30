package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CalculatorDraft
import com.example.data.model.DraftFlavor
import com.example.data.model.MixingResult
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.TechAmber
import com.example.ui.theme.TechCyan
import com.example.ui.theme.TechGreen
import com.example.ui.theme.TechRed
import com.example.util.MixingFormulaEngine
import kotlin.math.abs

@Composable
fun CalculatorScreen(
    draft: CalculatorDraft,
    result: MixingResult,
    onUpdateDraft: ((CalculatorDraft) -> CalculatorDraft) -> Unit,
    onApplyPgVgPreset: (Int, Int) -> Unit,
    onApplyVolumePreset: (Int) -> Unit,
    onAddFlavor: (String) -> Unit,
    onUpdateFlavor: (Long, String, String) -> Unit,
    onRemoveFlavor: (Long) -> Unit,
    onSaveAsRecipe: (String) -> Unit,
    onExportPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    val defaultRecipeName = stringResource(R.string.recipe_default_name)
    var saveRecipeTitle by remember(draft.linkedRecipeName, showSaveDialog) {
        mutableStateOf(draft.linkedRecipeName ?: defaultRecipeName)
    }

    val scrollState = rememberScrollState()
    val defaultFlavorName = stringResource(R.string.flavor_default_name)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Linked recipe indicator pill
            if (!draft.linkedRecipeName.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, TechCyan.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.calc_linked_badge, draft.linkedRecipeName),
                            style = MaterialTheme.typography.labelLarge,
                            color = TechCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                onUpdateDraft { it.copy(linkedRecipeId = null, linkedRecipeName = null) }
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.action_cancel),
                                tint = TechCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // 1. High-Contrast Precision Output Readout
            PrecisionReadoutCard(draft = draft, result = result)

            // 2. Quick Presets (Volume & PG/VG)
            QuickPresetsCard(
                draft = draft,
                onApplyVolumePreset = onApplyVolumePreset,
                onApplyPgVgPreset = onApplyPgVgPreset
            )

            // 3. Core Parameters
            CoreParametersCard(
                draft = draft,
                hasCustomFlavors = draft.flavors.isNotEmpty(),
                onUpdateDraft = onUpdateDraft
            )

            // 4. Multi-Flavor Matrix
            FlavorMatrixCard(
                flavors = draft.flavors,
                onAddFlavor = { onAddFlavor(defaultFlavorName) },
                onUpdateFlavor = onUpdateFlavor,
                onRemoveFlavor = onRemoveFlavor
            )

            // 5. Actions Bar
            CalculatorActionsSection(
                showSavePanel = showSaveDialog,
                recipeTitle = saveRecipeTitle,
                onRecipeTitleChange = { saveRecipeTitle = it },
                onOpenSavePanel = { showSaveDialog = true },
                onCancelSavePanel = { showSaveDialog = false },
                onConfirmSave = {
                    showSaveDialog = false
                    onSaveAsRecipe(saveRecipeTitle)
                },
                onExportPdf = onExportPdf,
                onSharePdf = onSharePdf,
                onReset = onReset
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PrecisionReadoutCard(
    draft: CalculatorDraft,
    result: MixingResult
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calculator_readout_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        tint = TechCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.calc_section_readout),
                        style = MaterialTheme.typography.labelLarge,
                        color = TechCyan
                    )
                }
                Text(
                    text = "${MixingFormulaEngine.formatNumber(result.totalVolumeMl, 1)} ml",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("readout_total_volume")
                )
            }

            if (result.isExceedingVolume) {
                WarningBanner(
                    message = stringResource(R.string.calc_warning_exceeded),
                    color = TechRed,
                    modifier = Modifier.testTag("calc_exceeded_warning")
                )
            }

            if (abs(result.pgVgSum - 100.0) > 0.01) {
                WarningBanner(
                    message = stringResource(
                        R.string.calc_warning_pg_vg,
                        MixingFormulaEngine.formatNumber(result.pgVgSum, 0)
                    ),
                    color = TechAmber,
                    modifier = Modifier.testTag("calc_pg_vg_warning")
                )
            }

            // Proportional visual bar
            CompositionProportionBar(result = result)

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Primary liquid telemetry tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile(
                    label = stringResource(R.string.calc_clean_pg_detail),
                    volumeMl = result.cleanPgMl,
                    accent = TechCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_clean_pg")
                )
                MetricTile(
                    label = stringResource(R.string.calc_clean_vg_detail),
                    volumeMl = result.cleanVgMl,
                    accent = TechCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_clean_vg")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile(
                    label = stringResource(R.string.calc_nic_base_result),
                    volumeMl = result.nicotineBaseMl,
                    pct = result.nicotineBasePct,
                    accent = TechAmber,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_nic_base")
                )
                MetricTile(
                    label = stringResource(R.string.calc_flavors_result),
                    volumeMl = result.totalFlavorMl,
                    pct = result.totalFlavorPct,
                    accent = TechGreen,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_flavor_total")
                )
            }

            // Optional water & total base summary
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (result.waterMl > 0.0) {
                    ReadoutSummaryRow(
                        label = stringResource(R.string.calc_water_result),
                        valueText = "${MixingFormulaEngine.formatNumber(result.waterMl)} ml",
                        pctText = stringResource(
                            R.string.calc_pct_suffix,
                            MixingFormulaEngine.formatNumber(result.waterPct, 1)
                        )
                    )
                }
                ReadoutSummaryRow(
                    label = stringResource(R.string.calc_base_total_result),
                    valueText = "${MixingFormulaEngine.formatNumber(result.totalBaseMl)} ml",
                    pctText = stringResource(
                        R.string.calc_pct_suffix,
                        MixingFormulaEngine.formatNumber(result.totalBasePct, 1)
                    )
                )
                if (result.flavorBreakdown.isNotEmpty()) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                    result.flavorBreakdown.forEach { flavorVol ->
                        ReadoutSummaryRow(
                            label = "• ${flavorVol.name}",
                            valueText = "${MixingFormulaEngine.formatNumber(flavorVol.volumeMl)} ml",
                            pctText = "${MixingFormulaEngine.formatNumber(flavorVol.percentage, 1)}%",
                            valueColor = TechGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompositionProportionBar(result: MixingResult) {
    val total = result.totalVolumeMl.takeIf { it > 0.0 } ?: 1.0
    val baseFrac = (result.cleanBaseMl / total).toFloat().coerceIn(0f, 1f)
    val nicFrac = (result.nicotineBaseMl / total).toFloat().coerceIn(0f, 1f)
    val flavorFrac = (result.totalFlavorMl / total).toFloat().coerceIn(0f, 1f)
    val waterFrac = (result.waterMl / total).toFloat().coerceIn(0f, 1f)
    val sum = (baseFrac + nicFrac + flavorFrac + waterFrac).takeIf { it > 0f } ?: 1f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (baseFrac > 0.005f) {
            Box(
                Modifier
                    .weight(baseFrac / sum)
                    .fillMaxSize()
                    .background(TechCyan)
            )
        }
        if (nicFrac > 0.005f) {
            Box(
                Modifier
                    .weight(nicFrac / sum)
                    .fillMaxSize()
                    .background(TechAmber)
            )
        }
        if (flavorFrac > 0.005f) {
            Box(
                Modifier
                    .weight(flavorFrac / sum)
                    .fillMaxSize()
                    .background(TechGreen)
            )
        }
        if (waterFrac > 0.005f) {
            Box(
                Modifier
                    .weight(waterFrac / sum)
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    volumeMl: Double,
    accent: Color,
    pct: Double? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${MixingFormulaEngine.formatNumber(volumeMl)} ml",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            color = accent,
            maxLines = 1
        )
        if (pct != null) {
            Text(
                text = stringResource(
                    R.string.calc_pct_suffix,
                    MixingFormulaEngine.formatNumber(pct, 1)
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReadoutSummaryRow(
    label: String,
    valueText: String,
    pctText: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                color = valueColor
            )
            Text(
                text = pctText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WarningBanner(
    message: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = color
        )
    }
}

@Composable
private fun QuickPresetsCard(
    draft: CalculatorDraft,
    onApplyVolumePreset: (Int) -> Unit,
    onApplyPgVgPreset: (Int, Int) -> Unit
) {
    val volumePresets = listOf(10, 30, 60, 100)
    val ratioPresets = listOf(50 to 50, 30 to 70, 70 to 30, 20 to 80)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.calc_preset_ratios),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                volumePresets.forEach { vol ->
                    val selected = MixingFormulaEngine.parseDouble(draft.targetVolumeMl).toInt() == vol
                    FilterChip(
                        selected = selected,
                        onClick = { onApplyVolumePreset(vol) },
                        label = {
                            Text(
                                text = "${vol}ml",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = TechCyan
                        ),
                        modifier = Modifier.testTag("preset_vol_$vol")
                    )
                }
                ratioPresets.forEach { (pg, vg) ->
                    val selected = MixingFormulaEngine.parseDouble(draft.pgShare).toInt() == pg &&
                        MixingFormulaEngine.parseDouble(draft.vgShare).toInt() == vg
                    FilterChip(
                        selected = selected,
                        onClick = { onApplyPgVgPreset(pg, vg) },
                        label = {
                            Text(
                                text = "$pg/$vg",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = TechAmber
                        ),
                        modifier = Modifier.testTag("preset_ratio_${pg}_$vg")
                    )
                }
            }
        }
    }
}

@Composable
private fun CoreParametersCard(
    draft: CalculatorDraft,
    hasCustomFlavors: Boolean,
    onUpdateDraft: ((CalculatorDraft) -> CalculatorDraft) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = TechCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.calc_section_params),
                    style = MaterialTheme.typography.titleSmall
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NumericParamField(
                    label = stringResource(R.string.calc_total_volume_ml),
                    value = draft.targetVolumeMl,
                    onValueChange = { v -> onUpdateDraft { it.copy(targetVolumeMl = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_target_volume")
                )
                NumericParamField(
                    label = stringResource(R.string.calc_water_pct),
                    value = draft.waterPct,
                    onValueChange = { v -> onUpdateDraft { it.copy(waterPct = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_water_pct")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NumericParamField(
                    label = stringResource(R.string.calc_nicotine_base_mg),
                    value = draft.nicotineBaseMg,
                    onValueChange = { v -> onUpdateDraft { it.copy(nicotineBaseMg = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_nic_base")
                )
                NumericParamField(
                    label = stringResource(R.string.calc_target_nicotine_mg),
                    value = draft.targetNicotineMg,
                    onValueChange = { v -> onUpdateDraft { it.copy(targetNicotineMg = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_target_nic")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NumericParamField(
                    label = stringResource(R.string.calc_pg_share_pct),
                    value = draft.pgShare,
                    onValueChange = { v -> onUpdateDraft { it.copy(pgShare = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_pg_share")
                )
                NumericParamField(
                    label = stringResource(R.string.calc_vg_share_pct),
                    value = draft.vgShare,
                    onValueChange = { v -> onUpdateDraft { it.copy(vgShare = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_vg_share")
                )
            }

            if (!hasCustomFlavors) {
                NumericParamField(
                    label = stringResource(R.string.calc_flavor_total_pct),
                    value = draft.manualFlavorPct,
                    onValueChange = { v -> onUpdateDraft { it.copy(manualFlavorPct = v) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_manual_flavor_pct")
                )
            }
        }
    }
}

@Composable
private fun NumericParamField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

@Composable
private fun FlavorMatrixCard(
    flavors: List<DraftFlavor>,
    onAddFlavor: () -> Unit,
    onUpdateFlavor: (Long, String, String) -> Unit,
    onRemoveFlavor: (Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.calc_section_flavors),
                    style = MaterialTheme.typography.titleSmall
                )
                TextButton(
                    onClick = onAddFlavor,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("calc_add_flavor_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_add_flavor))
                }
            }

            if (flavors.isEmpty()) {
                Text(
                    text = stringResource(R.string.calc_no_flavors),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                flavors.forEach { flavor ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = flavor.name,
                            onValueChange = { onUpdateFlavor(flavor.localId, it, flavor.percentageText) },
                            label = { Text(stringResource(R.string.flavor_name_label)) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("calc_flavor_name_${flavor.localId}")
                        )
                        OutlinedTextField(
                            value = flavor.percentageText,
                            onValueChange = { onUpdateFlavor(flavor.localId, flavor.name, it) },
                            label = { Text("%") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(0.75f)
                                .testTag("calc_flavor_pct_${flavor.localId}")
                        )
                        IconButton(
                            onClick = { onRemoveFlavor(flavor.localId) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("calc_flavor_remove_${flavor.localId}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = TechRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorActionsSection(
    showSavePanel: Boolean,
    recipeTitle: String,
    onRecipeTitleChange: (String) -> Unit,
    onOpenSavePanel: () -> Unit,
    onCancelSavePanel: () -> Unit,
    onConfirmSave: () -> Unit,
    onExportPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showSavePanel) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_recipe_panel"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, TechCyan)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.dialog_save_recipe_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = TechCyan
                    )
                    OutlinedTextField(
                        value = recipeTitle,
                        onValueChange = onRecipeTitleChange,
                        label = { Text(stringResource(R.string.recipe_name_label)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_recipe_name_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancelSavePanel,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(stringResource(R.string.action_cancel))
                        }
                        Button(
                            onClick = onConfirmSave,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TechCyan,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("confirm_save_recipe_button")
                        ) {
                            Text(stringResource(R.string.action_save))
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = onOpenSavePanel,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TechCyan,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("save_as_recipe_button")
            ) {
                Icon(
                    imageVector = Icons.Default.BookmarkAdd,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_save_as_recipe),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onExportPdf,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("calc_export_pdf_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_export_pdf), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            OutlinedButton(
                onClick = onSharePdf,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("calc_share_pdf_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_share_pdf), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            IconButton(
                onClick = onReset,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("calc_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = stringResource(R.string.action_reset),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
