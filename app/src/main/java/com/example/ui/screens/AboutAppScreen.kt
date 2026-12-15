package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BasketDataSnapshot
import com.example.ui.components.BadgeTone
import com.example.ui.components.GlassCard
import com.example.ui.components.OneUiBadge
import com.example.ui.components.OneUiHeader
import com.example.ui.components.OneUiIconButton
import com.example.ui.components.OneUiPrimaryButton
import com.example.ui.components.OneUiSecondaryButton
import com.example.ui.components.OneUiSectionHeader
import com.example.ui.components.OneUiSubScreenNav
import com.example.ui.components.OneUiTextField
import com.example.ui.theme.BasketThemeTokens

private enum class AboutSectionTab(val label: String) {
    FEATURES("All Features"),
    MANUAL("User Manual")
}

private data class FeatureGuideItem(
    val icon: ImageVector,
    val title: String,
    val description: String
)

private data class ManualStepItem(
    val stepNumber: String,
    val title: String,
    val details: String
)

private fun normalizeGithubUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return ""
    return when {
        trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        trimmed.startsWith("github.com/", ignoreCase = true) -> "https://$trimmed"
        else -> "https://github.com/${trimmed.removePrefix("@")}"
    }
}

private fun formatGithubDisplay(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return "Not linked yet"
    return trimmed
        .removePrefix("https://")
        .removePrefix("http://")
        .removePrefix("www.")
        .trimEnd('/')
}

@Composable
fun AboutAppScreen(
    data: BasketDataSnapshot,
    onBack: () -> Unit,
    onSaveGithubProfile: (String) -> Unit
) {
    val palette = BasketThemeTokens.palette
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(AboutSectionTab.FEATURES) }

    val savedGithub = data.settings.githubProfile
    var editingGithub by remember { mutableStateOf(false) }
    var githubInput by remember(savedGithub) { mutableStateOf(savedGithub) }

    val features = remember {
        listOf(
            FeatureGuideItem(
                Icons.Rounded.CurrencyRupee,
                "Monthly Ledger & Carried-Forward Balance",
                "Tracks your monthly spending, recorded payments, and automatically carries unpaid balances or advance credits into the next month."
            ),
            FeatureGuideItem(
                Icons.Rounded.Straighten,
                "Smart Unit-Price Comparison",
                "Normalizes Kg, g, Lit, ml, dozen, sachet, piece, pack, or custom units to show exact ₹ price increases or drops across purchases."
            ),
            FeatureGuideItem(
                Icons.Rounded.AccountBalance,
                "Store-Wise Dues & Khata Records",
                "Dedicated Dues screen with All, Pending, and Settled filters, billed vs. paid breakdown per shop, and one-tap Pay due."
            ),
            FeatureGuideItem(
                Icons.Rounded.CalendarMonth,
                "Fast Add Purchase with Calendar",
                "Pop-up calendar date picker, live unit-rate preview, product autocomplete, and automatic selection of your most recently chosen store."
            ),
            FeatureGuideItem(
                Icons.Rounded.PictureAsPdf,
                "Monthly PDF Statement Export",
                "Open any month and tap Export PDF in the top-right corner to generate a clean, multi-page A4 purchase statement."
            ),
            FeatureGuideItem(
                Icons.Rounded.ShoppingBasket,
                "Interactive Shopping Plan & Cart",
                "Plan upcoming groceries with live +/− quantity steppers, auto-estimated costs from past unit prices, and one-tap checkout."
            ),
            FeatureGuideItem(
                Icons.Rounded.Analytics,
                "Annual Charts & Product Trends",
                "Visualize monthly expenditure bars, category shares, and per-product unit-price trend lines across the year."
            ),
            FeatureGuideItem(
                Icons.AutoMirrored.Rounded.TrendingUp,
                "Price Watch, Budgets, Notes & Reminders",
                "Monitor regular item price changes, set monthly or category spending limits, and save household notes and alerts."
            ),
            FeatureGuideItem(
                Icons.Rounded.Palette,
                "7 Accent Themes & Frosted Glass UI",
                "System, Dark, or Light mode paired with Mint, Red, Yellow, Blue, Purple, Stone Beige, and Black & White monochrome themes."
            ),
            FeatureGuideItem(
                Icons.Rounded.Lock,
                "100% Offline Privacy & Backups",
                "Every record stays privately on your device with full JSON backup/restore and CSV spreadsheet export."
            )
        )
    }

    val manualSteps = remember {
        listOf(
            ManualStepItem(
                "01",
                "Add a Purchase",
                "Tap 'Add purchase +' at the bottom of Home. Enter the product name, quantity, and amount, select the unit, tap the Date bar to pick a date from the pop-up calendar, confirm the store under 'Brought from' (your recent store is selected automatically), and tap Save."
            ),
            ManualStepItem(
                "02",
                "Track Store Dues & Payments",
                "First add your local shops under Menu → Stores. When logging purchases, select the store under 'Brought from'. Open Menu → Dues anytime to view every shop's remaining due and tap 'Pay due' to record a payment. Unpaid balances automatically carry forward into the next month."
            ),
            ManualStepItem(
                "03",
                "Download a Monthly PDF",
                "Go to the Months tab, tap any month to open its register, then tap 'Export PDF' (or the download icon in the top-right bar) to save a formatted A4 PDF statement to your phone."
            ),
            ManualStepItem(
                "04",
                "Plan Groceries with the Cart",
                "Open Menu → Shopping Plan to list items you plan to buy next. Basket auto-estimates each cost from your past unit prices. Adjust quantities live with + and −, check off items as you shop, and tap Checkout to move them into your ledger."
            ),
            ManualStepItem(
                "05",
                "Manage Products, Categories & Units",
                "Open Menu → Products, Categories, or Stores to inspect item price history. Press and hold any item card for quick edit or delete options. Add custom units anytime under Settings → Units & Measurements."
            ),
            ManualStepItem(
                "06",
                "Customize Appearance & Accent Colors",
                "Open Menu → Settings to switch between System, Dark, and Light themes, and choose from 7 accent colors including Mint, Red, Yellow, Blue, Purple, Stone Beige, and Black & White."
            ),
            ManualStepItem(
                "07",
                "Backup & Restore Your Data",
                "Open Menu → Settings → Export Data to save a full .json backup (all records and settings) or a .csv spreadsheet. Tap Import File anytime to restore a backup on a new phone."
            )
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OneUiSubScreenNav(onBack = onBack)
        OneUiHeader(
            title = "About App",
            subtitle = "Features, user manual & developer info"
        )

        // App Identity Card
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_basket_logo),
                    contentDescription = stringResource(id = R.string.cd_basket_logo),
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, palette.glassSpecular, RoundedCornerShape(18.dp))
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Basket",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textPrimary
                        )
                        OneUiBadge(text = "v1.0", tone = BadgeTone.MINT)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Offline Household Purchase, Khata & Unit-Price Ledger",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Developer GitHub Account Card
        OneUiSectionHeader(title = "Developer GitHub")
        GlassCard(modifier = Modifier.testTag("about_github_card")) {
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
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = "GitHub",
                            tint = palette.accentMint,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GitHub Account",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = formatGithubDisplay(savedGithub),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (savedGithub.isNotBlank()) palette.accentMint else palette.textSecondary
                        )
                    }
                }
                OneUiIconButton(
                    icon = Icons.Rounded.Edit,
                    contentDescription = "Edit GitHub profile",
                    size = 36.dp,
                    onClick = { editingGithub = !editingGithub },
                    modifier = Modifier.testTag("about_github_edit")
                )
            }

            if (editingGithub || savedGithub.isBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                OneUiTextField(
                    value = githubInput,
                    onValueChange = { githubInput = it },
                    label = "Your GitHub username or URL",
                    placeholder = "e.g. your-username or github.com/your-username",
                    modifier = Modifier.testTag("about_github_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OneUiPrimaryButton(
                    text = "Save GitHub Account",
                    enabled = githubInput.isNotBlank(),
                    modifier = Modifier.testTag("about_github_save"),
                    onClick = {
                        onSaveGithubProfile(normalizeGithubUrl(githubInput))
                        editingGithub = false
                    }
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                OneUiSecondaryButton(
                    text = "Open GitHub Profile",
                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_github_open"),
                    onClick = {
                        val url = normalizeGithubUrl(savedGithub)
                        if (url.isNotBlank()) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interactive Segmented Switcher: All Features | User Manual
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(palette.bgInput)
                .border(1.dp, palette.glassBorder, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AboutSectionTab.entries.forEach { tab ->
                val active = activeTab == tab
                val bg by animateColorAsState(
                    targetValue = if (active) palette.accentMint else Color.Transparent,
                    animationSpec = tween(180),
                    label = "aboutTabBg_${tab.name}"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("about_tab_${tab.name.lowercase()}")
                        .clip(CircleShape)
                        .background(bg)
                        .clickable { activeTab = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) palette.onAccent else palette.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (activeTab == AboutSectionTab.FEATURES) {
            OneUiSectionHeader(
                title = "All Features",
                trailingText = "${features.size} built-in"
            )
            GlassCard {
                features.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.accentMintSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = palette.accentMint,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    if (idx < features.lastIndex) {
                        HorizontalDivider(color = palette.glassBorder, thickness = 1.dp)
                    }
                }
            }
        } else {
            OneUiSectionHeader(
                title = "User Manual",
                trailingText = "Step-by-step guide"
            )
            manualSteps.forEach { step ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(palette.accentMint),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = step.stepNumber,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.onAccent
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = step.details,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
