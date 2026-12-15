package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BasketDataSnapshot
import com.example.domain.LedgerMath
import com.example.ui.components.GlassCard
import com.example.ui.components.OneUiHeader
import com.example.ui.theme.BasketThemeTokens
import com.example.viewmodel.BasketSubScreen
import kotlin.math.max

private data class MenuTileItem(
    val screen: BasketSubScreen,
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val tint: Color,
    val tag: String,
    val highlightDesc: Boolean = false
)

@Composable
fun MenuTabScreen(
    data: BasketDataSnapshot,
    onOpenSubScreen: (BasketSubScreen) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val sym = data.settings.currencySymbol

    val cartCount = data.shoppingPlan.size
    val cartDesc = if (cartCount > 0) {
        "$cartCount ${if (cartCount == 1) "item" else "items"} in cart & plan."
    } else {
        "Plan upcoming monthly purchases."
    }

    val storeDueSummary = remember(data.stores, data.purchases, data.payments) {
        var totalDue = 0.0
        var dueStoreCount = 0
        data.stores.forEach { st ->
            val billed = data.purchases.filter { it.storeId == st.id }.sumOf { it.amount }
            val paid = data.payments.filter { it.storeId == st.id }.sumOf { it.amount }
            val due = max(0.0, billed - paid)
            if (due > 0.005) {
                totalDue += due
                dueStoreCount++
            }
        }
        totalDue to dueStoreCount
    }
    val (totalStoreDues, dueStoreCount) = storeDueSummary
    val duesDesc = if (totalStoreDues > 0.005) {
        "${LedgerMath.fmtMoney(totalStoreDues, sym)} due across $dueStoreCount ${if (dueStoreCount == 1) "store" else "stores"}."
    } else if (data.stores.isEmpty()) {
        "View store-wise remaining balances."
    } else {
        "All stores settled."
    }

    val gridTiles = listOf(
        MenuTileItem(BasketSubScreen.Products, "Products", "Manage products and price history.", Icons.Rounded.Inventory2, palette.accentBlue, "menu_products"),
        MenuTileItem(BasketSubScreen.Categories, "Categories", "Group items and organize shelves.", Icons.Rounded.LocalOffer, palette.accentMint, "menu_categories"),
        MenuTileItem(BasketSubScreen.Stores, "Stores", "Manage shops and retailers.", Icons.Rounded.Storefront, palette.accentRed, "menu_stores"),
        MenuTileItem(BasketSubScreen.PaymentRecords, "Payment records", "Track payments, dues and advances.", Icons.Rounded.CurrencyRupee, palette.accentMint, "menu_payments"),
        MenuTileItem(BasketSubScreen.Dues, "Dues", duesDesc, Icons.Rounded.AccountBalance, if (totalStoreDues > 0.005) palette.accentRed else palette.accentMint, "menu_dues", highlightDesc = totalStoreDues > 0.005),
        MenuTileItem(BasketSubScreen.ShoppingPlan, "Shopping Plan", cartDesc, Icons.Rounded.ShoppingBasket, palette.accentAmber, "menu_shopping_plan"),
        MenuTileItem(BasketSubScreen.Notes, "Notes", "Save lists, ideas and reminders.", Icons.Rounded.Description, palette.accentBlue, "menu_notes"),
        MenuTileItem(BasketSubScreen.Budgets, "Budgets", "Set monthly spending limits.", Icons.Rounded.AccountBalanceWallet, palette.accentRed, "menu_budgets"),
        MenuTileItem(BasketSubScreen.PriceWatch, "Price Watch", "Monitor regular product prices.", Icons.AutoMirrored.Rounded.TrendingUp, palette.accentMint, "menu_price_watch"),
        MenuTileItem(BasketSubScreen.Reminders, "Reminders", "Payment and shopping alerts.", Icons.Rounded.Notifications, palette.accentAmber, "menu_reminders")
    )

    val settingsTile = MenuTileItem(
        BasketSubScreen.Settings,
        "Settings",
        "Appearance, accent colors, import, export and units.",
        Icons.Rounded.Settings,
        palette.accentPurple,
        "menu_settings"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiHeader(
            title = "Menu",
            subtitle = "Everything in one place"
        )

        gridTiles.chunked(2).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowTiles.forEach { tile ->
                    MenuGridTileCard(
                        tile = tile,
                        onClick = { onOpenSubScreen(tile.screen) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Full-width Settings tile at bottom for balanced 2-column rhythm
        MenuGridTileCard(
            tile = settingsTile,
            onClick = { onOpenSubScreen(settingsTile.screen) },
            modifier = Modifier.fillMaxWidth(),
            minHeight = 96.dp
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun MenuGridTileCard(
    tile: MenuTileItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: androidx.compose.ui.unit.Dp = 122.dp
) {
    val palette = BasketThemeTokens.palette
    GlassCard(
        modifier = modifier
            .heightIn(min = minHeight)
            .testTag(tile.tag),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = tile.title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = tile.icon,
                contentDescription = null,
                tint = tile.tint,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = tile.desc,
                style = MaterialTheme.typography.bodySmall,
                color = if (tile.highlightDesc) palette.accentRed else palette.textSecondary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
