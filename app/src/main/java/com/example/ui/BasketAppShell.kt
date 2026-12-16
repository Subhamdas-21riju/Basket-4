package com.example.ui

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Download
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MonthPdfGenerator
import com.example.domain.LedgerMath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.components.AmbientMintBackdrop
import com.example.ui.components.FloatingAddPurchasePill
import com.example.ui.components.FloatingGlassBottomNav
import com.example.ui.components.OneUiIconButton
import com.example.ui.components.OneUiStickyTopBar
import com.example.ui.components.OneUiToastPill
import com.example.ui.components.backdropBlurSource
import com.example.ui.components.icon
import com.example.ui.components.oneUiElasticOverscroll
import com.example.ui.components.rememberBackdropBlurState
import com.example.ui.components.rememberOneUiElasticOverscrollState
import com.example.ui.components.toSubScreen
import com.example.ui.screens.AboutAppScreen
import com.example.ui.screens.AllPriceChangesScreen
import com.example.ui.screens.AnalysisTabScreen
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.DuesScreen
import com.example.ui.screens.HomeTabScreen
import com.example.ui.screens.MenuTabScreen
import com.example.ui.screens.MonthDetailScreen
import com.example.ui.screens.MonthsTabScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.PaymentRecordsScreen
import com.example.ui.screens.PriceWatchScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShoppingPlanScreen
import com.example.ui.screens.StoreDetailScreen
import com.example.ui.screens.StoreMonthPurchasesScreen
import com.example.ui.screens.StorePaymentsDetailScreen
import com.example.ui.screens.StoresScreen
import com.example.ui.screens.UnitsScreen
import com.example.ui.sheets.BasketSheetHost
import com.example.viewmodel.BasketSheet
import com.example.viewmodel.BasketSubScreen
import com.example.viewmodel.BasketTab
import com.example.viewmodel.BasketViewModel

private data class PendingExport(
    val content: String,
    val label: String
)

private data class PendingPdfExport(
    val monthKey: String,
    val storeIdFilter: String,
    val fileName: String
)

private data class RouteTransitionKey(
    val route: Any,
    val tabIndex: Int,
    val depth: Int
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BasketAppShell(viewModel: BasketViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var pendingExport by remember { mutableStateOf<PendingExport?>(null) }
    var pendingPdfExport by remember { mutableStateOf<PendingPdfExport?>(null) }
    var monthDetailStoreFilter by remember { mutableStateOf("") }

    LaunchedEffect(state.currentSubScreen) {
        if (state.currentSubScreen is BasketSubScreen.MonthDetail) {
            monthDetailStoreFilter = ""
        }
    }

    val jsonExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val exp = pendingExport
        if (uri != null && exp != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(exp.content.toByteArray(Charsets.UTF_8))
                }
                viewModel.showToast("Exported ${exp.label}")
            }.onFailure {
                viewModel.showToast("Export failed")
            }
        }
        pendingExport = null
    }

    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        val exp = pendingExport
        if (uri != null && exp != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(exp.content.toByteArray(Charsets.UTF_8))
                }
                viewModel.showToast("Exported ${exp.label}")
            }.onFailure {
                viewModel.showToast("Export failed")
            }
        }
        pendingExport = null
    }

    val pdfExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        val exp = pendingPdfExport
        if (uri != null && exp != null) {
            val snapshot = state.data
            coroutineScope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        val bytes = MonthPdfGenerator.generateMonthPdfBytes(
                            monthKey = exp.monthKey,
                            data = snapshot,
                            storeIdFilter = exp.storeIdFilter
                        )
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(bytes)
                        } ?: error("Cannot open output stream")
                    }
                }
                if (result.isSuccess) {
                    viewModel.showToast("Saved ${exp.fileName}")
                } else {
                    viewModel.showToast("PDF export failed")
                }
            }
        }
        pendingPdfExport = null
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                var fileName: String? = null
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && cursor.moveToFirst()) {
                        fileName = cursor.getString(idx)
                    }
                }
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                viewModel.importFileContent(fileName, text)
            }.onFailure {
                viewModel.showToast("Could not read file")
            }
        }
    }

    val triggerJsonExport = {
        val name = "basket-backup-${LedgerMath.todayIso()}.json"
        pendingExport = PendingExport(viewModel.buildJsonBackup(), name)
        jsonExportLauncher.launch(name)
    }

    val triggerAllCsvExport = {
        val name = "basket-purchases-${LedgerMath.todayIso()}.csv"
        pendingExport = PendingExport(viewModel.buildAllPurchasesCsv(), name)
        csvExportLauncher.launch(name)
    }

    val triggerMonthPdfExport: (String, String) -> Unit = { monthKey, storeFilter ->
        val suffix = when (storeFilter) {
            "" -> ""
            LedgerMath.CASH_ONLY_FILTER -> "-cash"
            else -> {
                val raw = state.data.stores.find { it.id == storeFilter }?.name.orEmpty()
                val slug = raw.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
                if (slug.isNotBlank()) "-$slug" else ""
            }
        }
        val fileName = "basket-$monthKey$suffix.pdf"
        pendingPdfExport = PendingPdfExport(monthKey = monthKey, storeIdFilter = storeFilter, fileName = fileName)
        pdfExportLauncher.launch(fileName)
    }

    val triggerImport = {
        importLauncher.launch(arrayOf("application/json", "text/csv", "text/comma-separated-values", "text/plain"))
    }

    BackHandler(enabled = state.activeSheet != null || state.backStack.isNotEmpty() || state.activeTab != BasketTab.HOME) {
        viewModel.popScreen()
    }

    val routeKey = remember(state.activeTab, state.currentSubScreen) {
        state.currentSubScreen ?: state.activeTab
    }

    // Separate scroll states per route so outgoing tabs never snap to 0 mid-transition!
    val tabScrollStates = remember { BasketTab.entries.associateWith { ScrollState(0) } }
    val subScrollStates = remember { mutableMapOf<BasketSubScreen, ScrollState>() }
    val activeScrollState = remember(routeKey) {
        when (routeKey) {
            is BasketTab -> tabScrollStates.getValue(routeKey)
            is BasketSubScreen -> subScrollStates.getOrPut(routeKey) { ScrollState(0) }
            else -> ScrollState(0)
        }
    }
    LaunchedEffect(state.backStack.size) {
        // Prune scroll states for popped subscreens
        val activeSubs = state.backStack.toSet()
        subScrollStates.keys.retainAll(activeSubs)
    }

    val showStickyBar by remember(activeScrollState) { derivedStateOf { activeScrollState.value > 72 } }
    val fabCondensed by remember(activeScrollState) { derivedStateOf { activeScrollState.value > 110 } }
    val showFab = state.activeTab == BasketTab.HOME && state.currentSubScreen == null

    val stickyTitle = when (val sub = state.currentSubScreen) {
        null -> when (state.activeTab) {
            BasketTab.HOME -> "Basket"
            BasketTab.MONTHS -> "Months"
            BasketTab.ANALYSIS -> "Analysis"
            BasketTab.MENU -> "Menu"
        }
        is BasketSubScreen.MonthDetail -> LedgerMath.formatMonthYear(sub.monthKey)
        BasketSubScreen.PriceChangesAll -> "Price Changes"
        BasketSubScreen.Products -> "Products"
        is BasketSubScreen.ProductDetail -> state.data.products.find { it.id == sub.productId }?.name ?: "Product Details"
        BasketSubScreen.Categories -> "Categories"
        is BasketSubScreen.CategoryDetail -> state.data.categories.find { it.id == sub.categoryId }?.name ?: "Category"
        BasketSubScreen.Stores -> "Stores"
        is BasketSubScreen.StoreDetail -> state.data.stores.find { it.id == sub.storeId }?.name ?: "Store"
        is BasketSubScreen.StoreMonthPurchases -> {
            val stName = state.data.stores.find { it.id == sub.storeId }?.name ?: "Store"
            "$stName · ${LedgerMath.formatShortMonthYear(sub.monthKey)}"
        }
        BasketSubScreen.PaymentRecords, BasketSubScreen.Dues -> "Payment Records"
        is BasketSubScreen.StorePayments -> state.data.stores.find { it.id == sub.storeId }?.name ?: "Store Payments"
        BasketSubScreen.ShoppingPlan -> "Shopping Plan"
        BasketSubScreen.Notes -> "Notes"
        BasketSubScreen.Budgets -> "Budgets"
        BasketSubScreen.PriceWatch -> "Price Watch"
        BasketSubScreen.Reminders -> "Reminders"
        BasketSubScreen.Settings -> "Settings"
        BasketSubScreen.AboutApp -> "About App"
        BasketSubScreen.Units -> "Units & Measurements"
    }

    // O(1) invalidation counter so 90Hz scrolling never hashes lists per frame
    var dataVersion by remember { mutableIntStateOf(0) }
    LaunchedEffect(state.data, routeKey) {
        dataVersion++
    }

    val elasticState = rememberOneUiElasticOverscrollState()
    val backdropState = rememberBackdropBlurState(
        invalidationTick = {
            activeScrollState.value + dataVersion + (elasticState.offsetPx * 4f).toInt()
        }
    )

    val navTransitionKey = remember(state.activeTab, state.backStack) {
        RouteTransitionKey(
            route = routeKey,
            tabIndex = state.activeTab.ordinal,
            depth = state.backStack.size
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Backdrop Source Layer (Ambient Orbs + Elastic Scrollable Content) captured on GPU for real-time frosted blur
        Box(
            modifier = Modifier
                .fillMaxSize()
                .backdropBlurSource(backdropState)
        ) {
            // Ambient Mint / Emerald Glow Layer
            AmbientMintBackdrop()

            // Centered responsive One UI scrolling viewport with Elastic End-of-Scroll Bounce
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .align(Alignment.TopCenter)
            ) {
                CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
                    // Directional One UI 9 Horizontal Slide + Scale + Bounce Screen Transitions
                    AnimatedContent(
                        targetState = navTransitionKey,
                        transitionSpec = {
                            val forward = when {
                                targetState.depth > initialState.depth -> true
                                targetState.depth < initialState.depth -> false
                                else -> targetState.tabIndex >= initialState.tabIndex
                            }
                            val slideSpring = spring<IntOffset>(
                                dampingRatio = 0.88f,
                                stiffness = 620f
                            )
                            val enterOffset: (Int) -> Int = { fullWidth ->
                                if (forward) (fullWidth * 0.14f).toInt() else -(fullWidth * 0.12f).toInt()
                            }
                            val exitOffset: (Int) -> Int = { fullWidth ->
                                if (forward) -(fullWidth * 0.08f).toInt() else (fullWidth * 0.14f).toInt()
                            }
                            (slideInHorizontally(animationSpec = slideSpring, initialOffsetX = enterOffset) +
                                fadeIn(tween(120)) +
                                scaleIn(
                                    initialScale = 0.985f,
                                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 620f)
                                )) togetherWith (
                                slideOutHorizontally(animationSpec = tween(110), targetOffsetX = exitOffset) +
                                    fadeOut(tween(80))
                                )
                        },
                        label = "oneUiScreenTransition",
                        modifier = Modifier.fillMaxSize()
                    ) { transitionTarget ->
                        val currentRoute = transitionTarget.route
                        val targetScrollState = remember(currentRoute) {
                            when (currentRoute) {
                                is BasketTab -> tabScrollStates.getValue(currentRoute)
                                is BasketSubScreen -> subScrollStates.getOrPut(currentRoute) { ScrollState(0) }
                                else -> ScrollState(0)
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .oneUiElasticOverscroll(elasticState)
                                .verticalScroll(targetScrollState)
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp)
                                .padding(top = 10.dp)
                        ) {
                    when (currentRoute) {
                        BasketTab.HOME -> HomeTabScreen(
                            data = state.data,
                            onOpenCurrentMonth = { viewModel.pushScreen(BasketSubScreen.MonthDetail(LedgerMath.currentMonthKey())) },
                            onOpenPriceChanges = { viewModel.pushScreen(BasketSubScreen.PriceChangesAll) },
                            onOpenMonthsTab = { viewModel.selectTab(BasketTab.MONTHS) },
                            onOpenProductByName = { viewModel.openProductByName(it) },
                            onEditPurchase = { viewModel.openSheet(BasketSheet.PurchaseForm(existing = it)) },
                            onOpenPriorityTile = { viewModel.pushScreen(it) }
                        )
                        BasketTab.MONTHS -> MonthsTabScreen(
                            data = state.data,
                            onOpenMonth = { viewModel.pushScreen(BasketSubScreen.MonthDetail(it)) },
                            onOpenAnalysis = { viewModel.selectTab(BasketTab.ANALYSIS) }
                        )
                        BasketTab.ANALYSIS -> AnalysisTabScreen(
                            data = state.data,
                            selectedProduct = state.selectedAnalysisProduct,
                            onSelectProduct = { viewModel.selectAnalysisProduct(it) },
                            onOpenMonth = { viewModel.pushScreen(BasketSubScreen.MonthDetail(it)) },
                            onOpenProductByName = { viewModel.openProductByName(it) }
                        )
                        BasketTab.MENU -> MenuTabScreen(
                            data = state.data,
                            onOpenSubScreen = { viewModel.pushScreen(it) }
                        )
                        is BasketSubScreen.MonthDetail -> MonthDetailScreen(
                            monthKey = currentRoute.monthKey,
                            data = state.data,
                            searchQuery = state.searchQuery,
                            onSearchChange = { viewModel.updateSearchQuery(it) },
                            selectedStoreFilter = monthDetailStoreFilter,
                            onStoreFilterChange = { monthDetailStoreFilter = it },
                            onBack = { viewModel.popScreen() },
                            onExportMonthPdf = triggerMonthPdfExport,
                            onEditPurchase = { viewModel.openSheet(BasketSheet.PurchaseForm(existing = it)) }
                        )
                        BasketSubScreen.PriceChangesAll -> AllPriceChangesScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onOpenProductByName = { viewModel.openProductByName(it) }
                        )
                        BasketSubScreen.Products -> ProductsScreen(
                            data = state.data,
                            searchQuery = state.searchQuery,
                            onSearchChange = { viewModel.updateSearchQuery(it) },
                            onBack = { viewModel.popScreen() },
                            onAddProduct = { viewModel.openSheet(BasketSheet.ProductForm()) },
                            onOpenProduct = { viewModel.pushScreen(BasketSubScreen.ProductDetail(it)) },
                            onHoldProduct = { viewModel.openSheet(BasketSheet.ProductHoldActions(it)) }
                        )
                        is BasketSubScreen.ProductDetail -> ProductDetailScreen(
                            productId = currentRoute.productId,
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onEditProduct = { viewModel.openSheet(BasketSheet.ProductForm(it)) },
                            onDeleteProduct = { viewModel.deleteProduct(it) }
                        )
                        BasketSubScreen.Categories -> CategoriesScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onAddCategory = { viewModel.openSheet(BasketSheet.CategoryForm()) },
                            onOpenCategory = { viewModel.pushScreen(BasketSubScreen.CategoryDetail(it)) },
                            onHoldCategory = { viewModel.openSheet(BasketSheet.CategoryHoldActions(it)) }
                        )
                        is BasketSubScreen.CategoryDetail -> CategoryDetailScreen(
                            categoryId = currentRoute.categoryId,
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onAddProductsToCategory = { viewModel.openSheet(BasketSheet.CategoryAddProducts(it)) },
                            onOpenProduct = { viewModel.pushScreen(BasketSubScreen.ProductDetail(it)) },
                            onHoldCategoryProduct = { pid, cid -> viewModel.openSheet(BasketSheet.ProductHoldActions(pid, cid)) }
                        )
                        BasketSubScreen.Stores -> StoresScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onAddStore = { viewModel.openSheet(BasketSheet.StoreForm()) },
                            onOpenStore = { viewModel.pushScreen(BasketSubScreen.StoreDetail(it)) },
                            onHoldStore = { viewModel.openSheet(BasketSheet.StoreHoldActions(it)) },
                            onMoveStoreUp = { viewModel.moveStoreUp(it) }
                        )
                        is BasketSubScreen.StoreDetail -> StoreDetailScreen(
                            storeId = currentRoute.storeId,
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onEditStore = { viewModel.openSheet(BasketSheet.StoreForm(it)) },
                            onDeleteStore = { viewModel.deleteStore(it) },
                            onOpenStoreMonth = { sid, mk ->
                                viewModel.pushScreen(BasketSubScreen.StoreMonthPurchases(sid, mk))
                            },
                            onAddPurchaseForStore = { viewModel.openSheet(BasketSheet.PurchaseForm(presetStoreId = it)) }
                        )
                        is BasketSubScreen.StoreMonthPurchases -> StoreMonthPurchasesScreen(
                            storeId = currentRoute.storeId,
                            monthKey = currentRoute.monthKey,
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onEditPurchase = { viewModel.openSheet(BasketSheet.PurchaseForm(existing = it)) },
                            onAddPurchaseForStoreMonth = { sid, mk ->
                                viewModel.openSheet(
                                    BasketSheet.PurchaseForm(
                                        presetStoreId = sid,
                                        presetDate = LedgerMath.defaultDateForMonth(mk)
                                    )
                                )
                            }
                        )
                        BasketSubScreen.PaymentRecords, BasketSubScreen.Dues -> PaymentRecordsScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onAddStore = { viewModel.openSheet(BasketSheet.StoreForm()) },
                            onOpenStorePayments = { viewModel.pushScreen(BasketSubScreen.StorePayments(it)) },
                            onPayStoreDue = { viewModel.openSheet(BasketSheet.PaymentForm(storeId = it)) }
                        )
                        is BasketSubScreen.StorePayments -> StorePaymentsDetailScreen(
                            storeId = currentRoute.storeId,
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onAddPayment = { viewModel.openSheet(BasketSheet.PaymentForm(it)) },
                            onEditPayment = { viewModel.openSheet(BasketSheet.PaymentForm(it.storeId, it)) },
                            onDeletePayment = { viewModel.deletePayment(it) }
                        )
                        BasketSubScreen.ShoppingPlan -> ShoppingPlanScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onAddPlan = { viewModel.openSheet(BasketSheet.ShoppingPlanForm) },
                            onStepQuantity = { item, delta -> viewModel.stepShoppingPlanQuantity(item, delta) },
                            onToggleInCart = { viewModel.togglePlanItemInCart(it) },
                            onMarkBought = { viewModel.markPlanItemBought(it) },
                            onDeletePlanItem = { viewModel.deleteShoppingPlanItem(it) },
                            onCheckoutSelected = { viewModel.checkoutSelectedCartItems() }
                        )
                        BasketSubScreen.Notes -> NotesScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onAddNote = { viewModel.openSheet(BasketSheet.NoteForm()) },
                            onEditNote = { viewModel.openSheet(BasketSheet.NoteForm(it)) }
                        )
                        BasketSubScreen.Budgets -> BudgetsScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onAddBudget = { viewModel.openSheet(BasketSheet.BudgetForm()) },
                            onEditBudget = { viewModel.openSheet(BasketSheet.BudgetForm(it)) }
                        )
                        BasketSubScreen.PriceWatch -> PriceWatchScreen(
                            data = state.data,
                            searchQuery = state.searchQuery,
                            onSearchChange = { viewModel.updateSearchQuery(it) },
                            onBack = { viewModel.popScreen() },
                            onOpenProduct = { viewModel.pushScreen(BasketSubScreen.ProductDetail(it)) }
                        )
                        BasketSubScreen.Reminders -> RemindersScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onAddReminder = { viewModel.openSheet(BasketSheet.ReminderForm()) },
                            onToggleReminder = { viewModel.toggleReminder(it) },
                            onEditReminder = { viewModel.openSheet(BasketSheet.ReminderForm(it)) },
                            onDeleteReminder = { viewModel.deleteReminder(it) }
                        )
                        BasketSubScreen.Settings -> SettingsScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onSetTheme = { viewModel.setThemeMode(it) },
                            onSetAccentColor = { viewModel.setAccentColor(it) },
                            onSetHomeSpendingTimeframe = { viewModel.setHomeSpendingTimeframe(it) },
                            onSetPriceIncreaseRange = { viewModel.setPriceIncreaseRange(it) },
                            onAddScaleUnit = { viewModel.addScaleUnit(it) },
                            onRemoveScaleUnit = { viewModel.removeScaleUnit(it) },
                            onSetDefaultDateMode = { viewModel.setDefaultDateMode(it) },
                            onSetPriorityTile = { viewModel.setPriorityTile(it) },
                            onOpenExport = { viewModel.openSheet(BasketSheet.ExportOptions) },
                            onTriggerImport = triggerImport,
                            onOpenClearData = { viewModel.openSheet(BasketSheet.ClearDataConfirm) },
                            onOpenUnits = { viewModel.pushScreen(BasketSubScreen.Units) },
                            onOpenCategories = { viewModel.pushScreen(BasketSubScreen.Categories) },
                            onOpenAboutApp = { viewModel.pushScreen(BasketSubScreen.AboutApp) }
                        )
                        BasketSubScreen.AboutApp -> AboutAppScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onSaveGithubProfile = { viewModel.setGithubProfile(it) }
                        )
                        BasketSubScreen.Units -> UnitsScreen(
                            data = state.data,
                            onBack = { viewModel.popScreen() },
                            onAddUnit = { viewModel.openSheet(BasketSheet.UnitForm()) },
                            onEditUnit = { viewModel.openSheet(BasketSheet.UnitForm(it)) },
                            onDeleteUnit = { viewModel.deleteUnit(it) }
                        )
                    }

                        // Generous bottom clearance for Floating Add Pill + Floating Capsule Bottom Nav
                        Spacer(
                            modifier = Modifier
                                .navigationBarsPadding()
                                .height(152.dp)
                        )
                    }
                }
            }
        }
        }

        // Overlaid Frosted Glass Chrome Container (samples & blurs the live backdrop layer above)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            // Collapsible Sticky One UI Frosted Header
            Box(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()) {
                OneUiStickyTopBar(
                    visible = showStickyBar,
                    title = stickyTitle,
                    showBack = state.currentSubScreen != null,
                    onBack = { viewModel.popScreen() },
                    backdropState = backdropState,
                    trailing = {
                        when (val sub = state.currentSubScreen) {
                            is BasketSubScreen.MonthDetail -> OneUiIconButton(
                                icon = Icons.Rounded.Download,
                                contentDescription = "Download PDF",
                                size = 36.dp,
                                onClick = { triggerMonthPdfExport(sub.monthKey, monthDetailStoreFilter) }
                            )
                            BasketSubScreen.Products -> OneUiIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Add product",
                                size = 36.dp,
                                onClick = { viewModel.openSheet(BasketSheet.ProductForm()) }
                            )
                            BasketSubScreen.Categories -> OneUiIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Add category",
                                size = 36.dp,
                                onClick = { viewModel.openSheet(BasketSheet.CategoryForm()) }
                            )
                            BasketSubScreen.Stores -> OneUiIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Add store",
                                size = 36.dp,
                                onClick = { viewModel.openSheet(BasketSheet.StoreForm()) }
                            )
                            is BasketSubScreen.StoreMonthPurchases -> OneUiIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Add purchase",
                                size = 36.dp,
                                onClick = {
                                    viewModel.openSheet(
                                        BasketSheet.PurchaseForm(
                                            presetStoreId = sub.storeId,
                                            presetDate = LedgerMath.defaultDateForMonth(sub.monthKey)
                                        )
                                    )
                                }
                            )
                            BasketSubScreen.ShoppingPlan -> OneUiIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Add to shopping plan",
                                size = 36.dp,
                                onClick = { viewModel.openSheet(BasketSheet.ShoppingPlanForm) }
                            )
                            BasketSubScreen.Notes -> OneUiIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Add note",
                                size = 36.dp,
                                onClick = { viewModel.openSheet(BasketSheet.NoteForm()) }
                            )
                            BasketSubScreen.Budgets -> OneUiIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Add budget",
                                size = 36.dp,
                                onClick = { viewModel.openSheet(BasketSheet.BudgetForm()) }
                            )
                            BasketSubScreen.Reminders -> OneUiIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Add reminder",
                                size = 36.dp,
                                onClick = { viewModel.openSheet(BasketSheet.ReminderForm()) }
                            )
                            BasketSubScreen.Units -> OneUiIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Add unit",
                                size = 36.dp,
                                onClick = { viewModel.openSheet(BasketSheet.UnitForm()) }
                            )
                            else -> {
                                if (state.currentSubScreen == null && state.activeTab == BasketTab.HOME) {
                                    val tile = state.data.settings.priorityTile
                                    OneUiIconButton(
                                        icon = tile.icon(),
                                        contentDescription = tile.label,
                                        tint = com.example.ui.theme.BasketThemeTokens.palette.accentMint,
                                        size = 48.dp,
                                        onClick = { viewModel.pushScreen(tile.toSubScreen()) }
                                    )
                                }
                            }
                        }
                    }
                )
            }

            // Floating "Add purchase +" Pill (Home Tab) with live frosted glass blur
            FloatingAddPurchasePill(
                visible = showFab,
                condensed = fabCondensed,
                onClick = { viewModel.openSheet(BasketSheet.PurchaseForm()) },
                backdropState = backdropState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 88.dp)
            )

            // Floating Frosted Glass Capsule Bottom Navigation with live frosted glass blur
            FloatingGlassBottomNav(
                activeTab = state.activeTab,
                cartBadgeCount = state.cartCount,
                onSelectTab = { viewModel.selectTab(it) },
                backdropState = backdropState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Non-blocking One UI Top Toast Pill with live frosted glass blur
            OneUiToastPill(
                message = state.toastMessage,
                backdropState = backdropState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }

    // Interactive Frosted Bottom Sheet Modal
    BasketSheetHost(
        sheet = state.activeSheet,
        data = state.data,
        viewModel = viewModel,
        onExportJson = triggerJsonExport,
        onExportAllCsv = triggerAllCsvExport
    )
}
