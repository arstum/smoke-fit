package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.RecipeWithFlavors
import com.example.data.model.MixingResult
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.RecipeDetailPane
import com.example.ui.screens.RecipesListPane
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.TechCyan
import com.example.util.MixingFormulaEngine
import com.example.util.PdfRecipeHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class PdfExportPayload(
    val recipeName: String,
    val targetNicotineMg: Double,
    val nicotineBaseMg: Double,
    val pgShare: Double,
    val vgShare: Double,
    val steepDays: Int,
    val notes: String,
    val imageBytes: ByteArray?,
    val result: MixingResult
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmokefitRoot(
    viewModel: SmokefitViewModel,
    widthSizeClass: WindowWidthSizeClass
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isExpanded = widthSizeClass != WindowWidthSizeClass.Compact
    val showDetailOnlyOnCompact =
        !isExpanded && state.selectedTab == SmokefitTab.RECIPES && state.selectedRecipe != null

    if (showDetailOnlyOnCompact) {
        BackHandler {
            viewModel.selectRecipe(null)
        }
    }

    var pendingPdfPayload by remember { mutableStateOf<PdfExportPayload?>(null) }

    val pdfExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        val payload = pendingPdfPayload
        pendingPdfPayload = null
        if (uri != null && payload != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            PdfRecipeHelper.writeRecipePdf(
                                context = context,
                                outputStream = out,
                                recipeName = payload.recipeName,
                                targetNicotineMg = payload.targetNicotineMg,
                                nicotineBaseMg = payload.nicotineBaseMg,
                                pgShare = payload.pgShare,
                                vgShare = payload.vgShare,
                                steepDays = payload.steepDays,
                                notes = payload.notes,
                                imageBytes = payload.imageBytes,
                                result = payload.result
                            )
                        }
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_pdf_exported))
                }.onFailure { err ->
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.msg_export_failed, err.localizedMessage ?: "Error")
                    )
                }
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val currentRecipe = state.selectedRecipe?.recipe
        if (uri != null && currentRecipe != null) {
            scope.launch {
                val bytes = withContext(Dispatchers.IO) {
                    PdfRecipeHelper.decodeAndCompressImage(context, uri)
                }
                if (bytes != null) {
                    viewModel.updateRecipe(currentRecipe.copy(imageBytes = bytes))
                }
            }
        }
    }

    fun buildCalculatorPdfPayload(): PdfExportPayload {
        val draft = state.calculatorDraft
        return PdfExportPayload(
            recipeName = draft.linkedRecipeName?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.app_name),
            targetNicotineMg = MixingFormulaEngine.parseDouble(draft.targetNicotineMg),
            nicotineBaseMg = MixingFormulaEngine.parseDouble(draft.nicotineBaseMg),
            pgShare = MixingFormulaEngine.parseDouble(draft.pgShare),
            vgShare = MixingFormulaEngine.parseDouble(draft.vgShare),
            steepDays = 0,
            notes = "",
            imageBytes = null,
            result = state.mixingResult
        )
    }

    fun buildRecipePdfPayload(item: RecipeWithFlavors): PdfExportPayload {
        val r = item.recipe
        val calcResult = MixingFormulaEngine.calculate(
            com.example.data.model.CalculatorDraft(
                targetVolumeMl = MixingFormulaEngine.formatNumber(r.targetVolumeMl),
                nicotineBaseMg = MixingFormulaEngine.formatNumber(r.nicotineBaseMg),
                targetNicotineMg = MixingFormulaEngine.formatNumber(r.targetNicotineMg),
                pgShare = MixingFormulaEngine.formatNumber(r.pgShare, 0),
                vgShare = MixingFormulaEngine.formatNumber(r.vgShare, 0),
                waterPct = MixingFormulaEngine.formatNumber(r.waterPct),
                flavors = item.flavors.mapIndexed { idx, f ->
                    com.example.data.model.DraftFlavor(
                        localId = (idx + 1).toLong(),
                        name = f.flavorName,
                        percentageText = MixingFormulaEngine.formatNumber(f.percentage)
                    )
                }
            )
        )
        return PdfExportPayload(
            recipeName = r.name,
            targetNicotineMg = r.targetNicotineMg,
            nicotineBaseMg = r.nicotineBaseMg,
            pgShare = r.pgShare,
            vgShare = r.vgShare,
            steepDays = r.steepDays,
            notes = r.notes,
            imageBytes = r.imageBytes,
            result = calcResult
        )
    }

    fun launchPdfExport(payload: PdfExportPayload) {
        pendingPdfPayload = payload
        val safeName = payload.recipeName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "smokefit" }
        pdfExportLauncher.launch("${safeName}_formula.pdf")
    }

    fun sharePdf(payload: PdfExportPayload) {
        scope.launch {
            runCatching {
                val uri = withContext(Dispatchers.IO) {
                    PdfRecipeHelper.createShareableRecipePdfUri(
                        context = context,
                        recipeName = payload.recipeName,
                        targetNicotineMg = payload.targetNicotineMg,
                        nicotineBaseMg = payload.nicotineBaseMg,
                        pgShare = payload.pgShare,
                        vgShare = payload.vgShare,
                        steepDays = payload.steepDays,
                        notes = payload.notes,
                        imageBytes = payload.imageBytes,
                        result = payload.result
                    )
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, payload.recipeName)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(
                    Intent.createChooser(shareIntent, context.getString(R.string.action_share_pdf))
                )
            }.onFailure { err ->
                snackbarHostState.showSnackbar(
                    context.getString(R.string.msg_export_failed, err.localizedMessage ?: "Error")
                )
            }
        }
    }

    val defaultRecipeName = stringResource(R.string.recipe_default_name)
    val defaultFlavorName = stringResource(R.string.flavor_default_name)

    Row(modifier = Modifier.fillMaxSize()) {
        if (isExpanded) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxHeight()
            ) {
                Spacer(Modifier.size(16.dp))
                NavigationRailItem(
                    selected = state.selectedTab == SmokefitTab.CALCULATOR,
                    onClick = { viewModel.selectTab(SmokefitTab.CALCULATOR) },
                    icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_calculator)) },
                    modifier = Modifier.testTag("nav_rail_calculator")
                )
                NavigationRailItem(
                    selected = state.selectedTab == SmokefitTab.RECIPES,
                    onClick = { viewModel.selectTab(SmokefitTab.RECIPES) },
                    icon = { Icon(Icons.Default.LocalDrink, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_recipes)) },
                    modifier = Modifier.testTag("nav_rail_recipes")
                )
            }
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        navigationIcon = {
                            if (showDetailOnlyOnCompact) {
                                IconButton(
                                    onClick = { viewModel.selectRecipe(null) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("nav_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.action_back)
                                    )
                                }
                            }
                        },
                        title = {
                            if (showDetailOnlyOnCompact && state.selectedRecipe != null) {
                                Text(
                                    text = state.selectedRecipe!!.recipe.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = TechCyan
                                    )
                                    Text(
                                        text = stringResource(R.string.app_subtitle),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    )

                    if (state.selectedTab == SmokefitTab.RECIPES && !showDetailOnlyOnCompact) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            placeholder = { Text(stringResource(R.string.recipes_search_hint)) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = stringResource(R.string.action_cancel)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("recipes_search_input")
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            },
            bottomBar = {
                if (!isExpanded && !showDetailOnlyOnCompact) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        NavigationBarItem(
                            selected = state.selectedTab == SmokefitTab.CALCULATOR,
                            onClick = { viewModel.selectTab(SmokefitTab.CALCULATOR) },
                            icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_calculator)) },
                            modifier = Modifier.testTag("nav_tab_calculator")
                        )
                        NavigationBarItem(
                            selected = state.selectedTab == SmokefitTab.RECIPES,
                            onClick = { viewModel.selectTab(SmokefitTab.RECIPES) },
                            icon = { Icon(Icons.Default.LocalDrink, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_recipes)) },
                            modifier = Modifier.testTag("nav_tab_recipes")
                        )
                    }
                }
            },
            floatingActionButton = {
                if (state.selectedTab == SmokefitTab.RECIPES && !showDetailOnlyOnCompact) {
                    FloatingActionButton(
                        onClick = { viewModel.createEmptyRecipe(defaultRecipeName) },
                        containerColor = TechCyan,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_recipe_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.action_add)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (state.selectedTab) {
                    SmokefitTab.CALCULATOR -> {
                        CalculatorScreen(
                            draft = state.calculatorDraft,
                            result = state.mixingResult,
                            onUpdateDraft = viewModel::updateDraft,
                            onApplyPgVgPreset = viewModel::applyPgVgPreset,
                            onApplyVolumePreset = viewModel::applyVolumePreset,
                            onAddFlavor = viewModel::addDraftFlavor,
                            onUpdateFlavor = viewModel::updateDraftFlavor,
                            onRemoveFlavor = viewModel::removeDraftFlavor,
                            onSaveAsRecipe = { name ->
                                viewModel.saveCalculatorAsRecipe(name, defaultFlavorName) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            context.getString(R.string.msg_recipe_saved, name)
                                        )
                                    }
                                }
                            },
                            onExportPdf = { launchPdfExport(buildCalculatorPdfPayload()) },
                            onSharePdf = { sharePdf(buildCalculatorPdfPayload()) },
                            onReset = viewModel::resetCalculator
                        )
                    }

                    SmokefitTab.RECIPES -> {
                        if (isExpanded) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                RecipesListPane(
                                    recipes = state.filteredRecipes,
                                    selectedId = state.selectedRecipeId,
                                    onSelect = viewModel::selectRecipe,
                                    modifier = Modifier
                                        .weight(0.42f)
                                        .fillMaxHeight()
                                )
                                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                RecipeDetailPane(
                                    item = state.selectedRecipe,
                                    onUpdateRecipe = viewModel::updateRecipe,
                                    onDeleteRecipe = viewModel::deleteRecipe,
                                    onAddFlavor = viewModel::addRecipeFlavor,
                                    onUpdateFlavor = viewModel::updateRecipeFlavor,
                                    onDeleteFlavor = viewModel::deleteRecipeFlavor,
                                    onLoadToCalculator = { item ->
                                        viewModel.loadRecipeIntoCalculator(item)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                context.getString(R.string.msg_recipe_loaded, item.recipe.name)
                                            )
                                        }
                                    },
                                    onExportPdf = { item -> launchPdfExport(buildRecipePdfPayload(item)) },
                                    onSharePdf = { item -> sharePdf(buildRecipePdfPayload(item)) },
                                    onPickImage = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(0.58f)
                                        .fillMaxHeight()
                                )
                            }
                        } else if (showDetailOnlyOnCompact) {
                            RecipeDetailPane(
                                item = state.selectedRecipe,
                                onUpdateRecipe = viewModel::updateRecipe,
                                onDeleteRecipe = viewModel::deleteRecipe,
                                onAddFlavor = viewModel::addRecipeFlavor,
                                onUpdateFlavor = viewModel::updateRecipeFlavor,
                                onDeleteFlavor = viewModel::deleteRecipeFlavor,
                                onLoadToCalculator = { item ->
                                    viewModel.loadRecipeIntoCalculator(item)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            context.getString(R.string.msg_recipe_loaded, item.recipe.name)
                                        )
                                    }
                                },
                                onExportPdf = { item -> launchPdfExport(buildRecipePdfPayload(item)) },
                                onSharePdf = { item -> sharePdf(buildRecipePdfPayload(item)) },
                                onPickImage = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                        } else {
                            RecipesListPane(
                                recipes = state.filteredRecipes,
                                selectedId = state.selectedRecipeId,
                                onSelect = viewModel::selectRecipe
                            )
                        }
                    }
                }
            }
        }
    }
}
