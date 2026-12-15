package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BasketDataSnapshot
import com.example.data.model.CategoryEntity
import com.example.data.model.ProductEntity
import com.example.data.model.PurchaseEntity
import com.example.data.model.StoreEntity
import com.example.domain.LedgerMath
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassListRow
import com.example.ui.components.GlassSubCard
import com.example.ui.components.OneUiBadge
import com.example.ui.components.OneUiEmptyState
import com.example.ui.components.OneUiHeader
import com.example.ui.components.OneUiIconButton
import com.example.ui.components.OneUiPrimaryButton
import com.example.ui.components.OneUiSecondaryButton
import com.example.ui.components.OneUiSectionHeader
import com.example.ui.components.OneUiSubScreenNav
import com.example.ui.components.OneUiTextField
import com.example.ui.theme.BasketThemeTokens
import kotlin.math.abs

@Composable
fun ProductsScreen(
    data: BasketDataSnapshot,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onBack: () -> Unit,
    onAddProduct: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onHoldProduct: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val catMap = remember(data.categories) { data.categories.associateBy { it.id } }
    val filtered = remember(data.products, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) data.products else data.products.filter { it.name.lowercase().contains(q) }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = {
                OneUiIconButton(icon = Icons.Rounded.Add, contentDescription = "Add product", onClick = onAddProduct)
            }
        )
        OneUiHeader(
            title = "Products",
            subtitle = "Hold any product to edit or delete"
        )

        GlassCard {
            Text(
                text = "${data.products.size}",
                style = MaterialTheme.typography.displayLarge,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Total registered products",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        OneUiTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = "Search products...",
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textSecondary) }
        )

        Spacer(modifier = Modifier.height(12.dp))
        OneUiSectionHeader(title = "Your products")

        GlassCard {
            if (filtered.isEmpty()) {
                OneUiEmptyState(
                    icon = Icons.Rounded.Inventory2,
                    title = "No products registered",
                    subtitle = "Tap + above or log a purchase to build your product list."
                )
            } else {
                filtered.forEachIndexed { idx, p ->
                    val cat = catMap[p.categoryId]
                    val comp = LedgerMath.getProductUnitComparison(p.name, data.purchases, data.units)
                    val subLine = listOfNotNull(
                        cat?.name,
                        if (comp.latestPurchase != null) "${LedgerMath.fmtMoney(comp.latest ?: 0.0, sym)}/${comp.baseLabel}" else "Unit: ${p.preferredUnit}"
                    ).joinToString(" · ")

                    GlassListRow(
                        showDivider = idx < filtered.lastIndex,
                        onClick = { onOpenProduct(p.id) },
                        onLongClick = { onHoldProduct(p.id) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.accentMintSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = palette.accentMint, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = subLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (comp.hasHistory) {
                                val tone = when {
                                    comp.diff > 0.0 -> BadgeTone.RED
                                    comp.diff < 0.0 -> BadgeTone.MINT
                                    else -> BadgeTone.NEUTRAL
                                }
                                val txt = if (abs(comp.diff) < 0.01) "No change" else "${LedgerMath.fmtDelta(comp.diff, sym)}/${comp.baseLabel}"
                                OneUiBadge(text = txt, tone = tone)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductDetailScreen(
    productId: String,
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val prod = data.products.find { it.id == productId }
    if (prod == null) {
        GlassCard {
            OneUiEmptyState(
                icon = Icons.Rounded.Inventory2,
                title = "Product not found",
                subtitle = "This item may have been removed.",
                action = { OneUiSecondaryButton(text = "Go Back", onClick = onBack) }
            )
        }
        return
    }

    val cat = data.categories.find { it.id == prod.categoryId }
    val purchases = remember(prod.name, data.purchases) { LedgerMath.getProductPurchases(prod.name, data.purchases) }
    val comp = remember(prod.name, data.purchases, data.units) { LedgerMath.getProductUnitComparison(prod.name, data.purchases, data.units) }
    val unitPrices = remember(purchases, data.units) {
        purchases.map { LedgerMath.computeNormalizedUnitPrice(it, data.units).unitPrice }
    }
    val avgUnit = if (unitPrices.isNotEmpty()) unitPrices.average() else 0.0
    val maxUnit = unitPrices.maxOrNull() ?: 0.0
    val baseLbl = comp.baseLabel.ifBlank { LedgerMath.getUnitBySymbol(prod.preferredUnit, data.units).baseLabel }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = {
                OneUiIconButton(icon = Icons.Rounded.Edit, contentDescription = "Edit", onClick = { onEditProduct(prod) })
                OneUiIconButton(icon = Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = palette.accentRed, onClick = { onDeleteProduct(prod.id) })
            }
        )

        OneUiHeader(
            title = prod.name,
            subtitle = cat?.name ?: "Uncategorized"
        )

        GlassCard {
            Text(
                text = "LATEST RECORDED PRICE",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (comp.latestPurchase != null) "${LedgerMath.fmtMoney(comp.latest ?: 0.0, sym)}/$baseLbl" else "No purchases yet",
                style = MaterialTheme.typography.displayMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (comp.hasHistory) {
                val tone = when {
                    comp.diff > 0.0 -> BadgeTone.RED
                    comp.diff < 0.0 -> BadgeTone.MINT
                    else -> BadgeTone.NEUTRAL
                }
                val txt = if (abs(comp.diff) < 0.01) "No change vs previous" else "${LedgerMath.fmtDelta(comp.diff, sym)}/$baseLbl vs previous"
                OneUiBadge(text = txt, tone = tone)
            } else {
                OneUiBadge(text = "Insufficient historical data", tone = BadgeTone.NEUTRAL)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard {
            Text(text = "Product information", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            GlassListRow {
                Text("Product", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                Text(prod.name, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            }
            GlassListRow {
                Text("Category", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                Text(cat?.name ?: "None", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            }
            GlassListRow {
                Text("Preferred unit", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                Text(prod.preferredUnit, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            }
            GlassListRow(showDivider = false) {
                Text("Brand", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                Text(prod.brand.ifBlank { "Optional" }, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard {
            Text(text = "Price history", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            if (purchases.isEmpty()) {
                Text(text = "No purchase records for this product yet.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            } else {
                val reversed = purchases.reversed()
                reversed.forEachIndexed { idx, p ->
                    val norm = LedgerMath.computeNormalizedUnitPrice(p, data.units)
                    GlassListRow(showDivider = idx < reversed.lastIndex) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(LedgerMath.formatShortDate(p.date), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                            Text(
                                "${LedgerMath.formatPurchaseQuantity(p)} · ${LedgerMath.fmtMoney(norm.unitPrice, sym)}/${norm.baseLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Text(LedgerMath.fmtMoney(p.amount, sym), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard {
            Text(text = "Trend & statistics", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            PriceHistoryChartBlock(
                selectedName = prod.name,
                productNames = listOf(prod.name),
                data = data,
                hideSelector = true
            )
            if (purchases.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassSubCard(modifier = Modifier.weight(1f)) {
                        Text("Average unit price", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        Text(
                            "${LedgerMath.fmtMoney(avgUnit, sym)}/$baseLbl",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    GlassSubCard(modifier = Modifier.weight(1f)) {
                        Text("Highest unit price", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        Text(
                            "${LedgerMath.fmtMoney(maxUnit, sym)}/$baseLbl",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoriesScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddCategory: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onHoldCategory: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = {
                OneUiSecondaryButton(text = "Add category", icon = Icons.Rounded.Add, onClick = onAddCategory)
            }
        )
        OneUiHeader(
            title = "Categories",
            subtitle = "Hold a category to edit or delete"
        )

        if (data.categories.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.Rounded.LocalOffer,
                    title = "No categories yet",
                    subtitle = "Tap + Add category to organize your products."
                )
            }
        } else {
            data.categories.forEach { cat ->
                val count = data.products.count { it.categoryId == cat.id }
                GlassCard(
                    onClick = { onOpenCategory(cat.id) },
                    onLongClick = { onHoldCategory(cat.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.accentMintSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = palette.accentMint, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cat.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp), color = palette.textPrimary)
                                val sub = buildString {
                                    append("$count ${if (count == 1) "product" else "products"}")
                                    if (cat.note.isNotBlank()) append(" · ${cat.note}")
                                }
                                Text(sub, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.textSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun CategoryDetailScreen(
    categoryId: String,
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddProductsToCategory: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onHoldCategoryProduct: (productId: String, categoryId: String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val cat = data.categories.find { it.id == categoryId }
    if (cat == null) {
        GlassCard {
            OneUiEmptyState(
                icon = Icons.Rounded.LocalOffer,
                title = "Category not found",
                subtitle = "This category may have been deleted.",
                action = { OneUiSecondaryButton(text = "Go Back", onClick = onBack) }
            )
        }
        return
    }
    val prods = remember(data.products, cat.id) { data.products.filter { it.categoryId == cat.id } }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = {
                OneUiSecondaryButton(
                    text = "Add products",
                    icon = Icons.Rounded.Add,
                    onClick = { onAddProductsToCategory(cat.id) }
                )
            }
        )
        OneUiHeader(
            title = cat.name,
            subtitle = "${prods.size} ${if (prods.size == 1) "product" else "products"} · Hold item to edit or delete"
        )
        GlassCard {
            if (prods.isEmpty()) {
                OneUiEmptyState(
                    icon = Icons.Rounded.Inventory2,
                    title = "No products in ${cat.name}",
                    subtitle = "Tap + Add products above to add or assign items."
                )
            } else {
                prods.forEachIndexed { idx, p ->
                    val comp = LedgerMath.getProductUnitComparison(p.name, data.purchases, data.units)
                    GlassListRow(
                        showDivider = idx < prods.lastIndex,
                        onClick = { onOpenProduct(p.id) },
                        onLongClick = { onHoldCategoryProduct(p.id, cat.id) }
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                            Text(
                                text = if (comp.latestPurchase != null) "${LedgerMath.fmtMoney(comp.latest ?: 0.0, sym)}/${comp.baseLabel}" else "Unit: ${p.preferredUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun StoresScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onAddStore: () -> Unit,
    onOpenStore: (String) -> Unit,
    onHoldStore: (String) -> Unit,
    onMoveStoreUp: (Int) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val curYear = remember { LedgerMath.currentYearKey() }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = {
                OneUiIconButton(icon = Icons.Rounded.Add, contentDescription = "Add store", onClick = onAddStore)
            }
        )
        OneUiHeader(
            title = "All stores",
            subtitle = "${data.stores.size} ${if (data.stores.size == 1) "store" else "stores"} · Hold store to edit or delete"
        )

        if (data.stores.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.Rounded.Storefront,
                    title = "No stores added",
                    subtitle = "Add your supermarkets, kirana shops, or online grocery apps."
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        } else {
            data.stores.forEachIndexed { idx, st ->
                val yearSpend = data.purchases
                    .filter { it.storeId == st.id && it.date.startsWith(curYear) }
                    .sumOf { it.amount }
                GlassCard(
                    onClick = { onOpenStore(st.id) },
                    onLongClick = { onHoldStore(st.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.accentMintSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = palette.accentMint, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = st.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = st.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = LedgerMath.fmtMoney(yearSpend, sym),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                                Text("This year", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            if (data.stores.size > 1) {
                                OneUiIconButton(
                                    icon = Icons.Rounded.SwapVert,
                                    contentDescription = "Reorder store",
                                    size = 36.dp,
                                    onClick = { onMoveStoreUp(idx) }
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        GlassCard(onClick = onAddStore) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.accentMintSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.accentMint)
                    }
                    Column {
                        Text("Add new store", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                        Text("Create another shopping source", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.textSecondary)
            }
        }
    }
}

@Composable
fun StoreDetailScreen(
    storeId: String,
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onEditStore: (StoreEntity) -> Unit,
    onDeleteStore: (String) -> Unit,
    onOpenStoreMonth: (storeId: String, monthKey: String) -> Unit,
    onAddPurchaseForStore: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val st = data.stores.find { it.id == storeId }
    if (st == null) {
        GlassCard {
            OneUiEmptyState(
                icon = Icons.Rounded.Storefront,
                title = "Store not found",
                subtitle = "This store may have been removed.",
                action = { OneUiSecondaryButton(text = "Go Back", onClick = onBack) }
            )
        }
        return
    }
    val curYear = remember { LedgerMath.currentYearKey() }
    val storePurchases = remember(data.purchases, st.id) {
        data.purchases
            .filter { it.storeId == st.id }
            .sortedWith(compareByDescending<PurchaseEntity> { it.date }.thenByDescending { it.createdAt })
    }
    val yearPurchases = remember(storePurchases, curYear) { storePurchases.filter { it.date.startsWith(curYear) } }
    val yearTotal = remember(yearPurchases) { yearPurchases.sumOf { it.amount } }
    val allTimeTotal = remember(storePurchases) { storePurchases.sumOf { it.amount } }
    val monthGroups = remember(storePurchases) { LedgerMath.groupPurchasesByMonth(storePurchases) }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = {
                OneUiIconButton(icon = Icons.Rounded.Edit, contentDescription = "Edit", onClick = { onEditStore(st) })
                OneUiIconButton(icon = Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = palette.accentRed, onClick = { onDeleteStore(st.id) })
            }
        )
        OneUiHeader(title = st.name, subtitle = st.category)

        GlassCard {
            Text(
                text = "TOTAL SPENDING · $curYear",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(LedgerMath.fmtMoney(yearTotal, sym), style = MaterialTheme.typography.displayMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = buildString {
                    append("${yearPurchases.size} ${if (yearPurchases.size == 1) "purchase" else "purchases"} this year")
                    if (allTimeTotal > yearTotal + 0.005) {
                        append(" · All-time ${LedgerMath.fmtMoney(allTimeTotal, sym)}")
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        OneUiSectionHeader(
            title = "Monthly spending (${monthGroups.size})",
            trailingText = "Tap month to open"
        )
        if (monthGroups.isEmpty()) {
            GlassCard {
                OneUiEmptyState(
                    icon = Icons.Rounded.Storefront,
                    title = "No monthly purchases yet",
                    subtitle = "Add your first purchase at ${st.name} to view month-by-month spending."
                )
            }
        } else {
            GlassCard {
                monthGroups.forEachIndexed { idx, group ->
                    GlassListRow(
                        showDivider = idx < monthGroups.lastIndex,
                        onClick = { onOpenStoreMonth(st.id, group.monthKey) }
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = LedgerMath.formatMonthYear(group.monthKey),
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${group.items.size} ${if (group.items.size == 1) "purchase" else "purchases"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = LedgerMath.fmtMoney(group.total, sym),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open month",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        GlassCard {
            Text("Store information", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            GlassListRow {
                Text("Category", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                Text(st.category, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
            }
            GlassListRow(showDivider = false) {
                Text("Note", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                Text(st.note.ifBlank { "No note added" }, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        OneUiPrimaryButton(
            text = "Add purchase",
            icon = Icons.Rounded.Add,
            onClick = { onAddPurchaseForStore(st.id) }
        )
    }
}

@Composable
fun StoreMonthPurchasesScreen(
    storeId: String,
    monthKey: String,
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onEditPurchase: (PurchaseEntity) -> Unit,
    onAddPurchaseForStoreMonth: (storeId: String, monthKey: String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol
    val st = data.stores.find { it.id == storeId }
    if (st == null) {
        GlassCard {
            OneUiEmptyState(
                icon = Icons.Rounded.Storefront,
                title = "Store not found",
                subtitle = "This store may have been removed.",
                action = { OneUiSecondaryButton(text = "Go Back", onClick = onBack) }
            )
        }
        return
    }

    val items = remember(data.purchases, st.id, monthKey) {
        data.purchases
            .filter { it.storeId == st.id && it.date.startsWith(monthKey) }
            .sortedWith(compareByDescending<PurchaseEntity> { it.date }.thenByDescending { it.createdAt })
    }
    val monthTotal = remember(items) { items.sumOf { it.amount } }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(
            onBack = onBack,
            trailing = {
                OneUiIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Add purchase for ${st.name} in ${LedgerMath.formatMonthYear(monthKey)}",
                    tint = palette.onAccent,
                    containerColor = palette.accentMint,
                    onClick = { onAddPurchaseForStoreMonth(st.id, monthKey) }
                )
            }
        )

        OneUiHeader(
            title = LedgerMath.formatMonthYear(monthKey),
            subtitle = "${st.name} · Store purchases"
        )

        GlassCard {
            Text(
                text = "MONTHLY SPENDING · ${st.name.uppercase()}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = LedgerMath.fmtMoney(monthTotal, sym),
                style = MaterialTheme.typography.displayMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${items.size} ${if (items.size == 1) "purchase" else "purchases"} recorded",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        OneUiSectionHeader(title = "Purchases (${items.size})")

        GlassCard {
            if (items.isEmpty()) {
                OneUiEmptyState(
                    icon = Icons.Rounded.Storefront,
                    title = "No purchases in ${LedgerMath.formatMonthYear(monthKey)}",
                    subtitle = "Tap + in the top-right corner to add a purchase for ${st.name} in this month."
                )
            } else {
                items.forEachIndexed { idx, p ->
                    val norm = LedgerMath.computeNormalizedUnitPrice(p, data.units)
                    GlassListRow(
                        showDivider = idx < items.lastIndex,
                        onClick = { onEditPurchase(p) }
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = p.productName,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${LedgerMath.formatPurchaseQuantity(p)} · ${LedgerMath.fmtMoney(norm.unitPrice, sym)}/${norm.baseLabel} · ${LedgerMath.formatShortDate(p.date)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = LedgerMath.fmtMoney(p.amount, sym),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }
    }
}
