package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.model.PriorityMenuTile
import com.example.viewmodel.BasketSubScreen

fun PriorityMenuTile.icon(): ImageVector = when (this) {
    PriorityMenuTile.PRODUCTS -> Icons.Rounded.Inventory2
    PriorityMenuTile.CATEGORIES -> Icons.Rounded.LocalOffer
    PriorityMenuTile.STORES -> Icons.Rounded.Storefront
    PriorityMenuTile.PAYMENT_RECORDS -> Icons.Rounded.CurrencyRupee
    PriorityMenuTile.SHOPPING_PLAN -> Icons.Rounded.ShoppingBasket
    PriorityMenuTile.NOTES -> Icons.Rounded.Description
    PriorityMenuTile.BUDGETS -> Icons.Rounded.AccountBalanceWallet
    PriorityMenuTile.PRICE_WATCH -> Icons.AutoMirrored.Rounded.TrendingUp
    PriorityMenuTile.REMINDERS -> Icons.Rounded.Notifications
    PriorityMenuTile.SETTINGS -> Icons.Rounded.Settings
}

fun PriorityMenuTile.toSubScreen(): BasketSubScreen = when (this) {
    PriorityMenuTile.PRODUCTS -> BasketSubScreen.Products
    PriorityMenuTile.CATEGORIES -> BasketSubScreen.Categories
    PriorityMenuTile.STORES -> BasketSubScreen.Stores
    PriorityMenuTile.PAYMENT_RECORDS -> BasketSubScreen.PaymentRecords
    PriorityMenuTile.SHOPPING_PLAN -> BasketSubScreen.ShoppingPlan
    PriorityMenuTile.NOTES -> BasketSubScreen.Notes
    PriorityMenuTile.BUDGETS -> BasketSubScreen.Budgets
    PriorityMenuTile.PRICE_WATCH -> BasketSubScreen.PriceWatch
    PriorityMenuTile.REMINDERS -> BasketSubScreen.Reminders
    PriorityMenuTile.SETTINGS -> BasketSubScreen.Settings
}
