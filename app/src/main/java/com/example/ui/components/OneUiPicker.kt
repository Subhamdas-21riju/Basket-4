package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.BasketThemeTokens

data class OneUiPickerOption(
    val id: String,
    val label: String,
    val subtitle: String? = null
)

@Composable
fun OneUiPickerField(
    label: String?,
    pickerTitle: String,
    selectedId: String,
    selectedLabel: String,
    options: List<OneUiPickerOption>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    trailingActionLabel: String? = null,
    onTrailingAction: (() -> Unit)? = null,
    onAddNewClick: (() -> Unit)? = null,
    addNewContentDescription: String = "Add new option",
    enableSearchThreshold: Int = 7
) {
    val palette = BasketThemeTokens.palette
    var showPopup by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textSecondary
                )
                if (!trailingActionLabel.isNullOrBlank() && onTrailingAction != null) {
                    Text(
                        text = trailingActionLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.accentMint,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onTrailingAction)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.bgInput)
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp))
                    .clickable { showPopup = true }
                    .padding(horizontal = 15.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Open selector",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (onAddNewClick != null) {
                OneUiIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = addNewContentDescription,
                    tint = palette.onAccent,
                    containerColor = palette.accentMint,
                    size = 48.dp,
                    onClick = onAddNewClick,
                    modifier = Modifier.testTag("picker_add_new_button")
                )
            }
        }
    }

    if (showPopup) {
        OneUiPickerDialog(
            title = pickerTitle,
            selectedId = selectedId,
            options = options,
            enableSearch = options.size >= enableSearchThreshold,
            onDismiss = { showPopup = false },
            onSelect = { id ->
                onSelect(id)
                showPopup = false
            }
        )
    }
}

@Composable
fun OneUiSelectorBar(
    pickerTitle: String,
    selectedId: String,
    selectedLabel: String,
    options: List<OneUiPickerOption>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    leadingLabel: String? = null,
    enableSearchThreshold: Int = 7
) {
    val palette = BasketThemeTokens.palette
    var showPopup by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.bgInput)
            .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp))
            .clickable { showPopup = true }
            .padding(horizontal = 15.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (!leadingLabel.isNullOrBlank()) {
                Text(
                    text = leadingLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textSecondary
                )
            }
            Text(
                text = selectedLabel,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Select $pickerTitle",
            tint = palette.accentMint,
            modifier = Modifier.size(21.dp)
        )
    }

    if (showPopup) {
        OneUiPickerDialog(
            title = pickerTitle,
            selectedId = selectedId,
            options = options,
            enableSearch = options.size >= enableSearchThreshold,
            onDismiss = { showPopup = false },
            onSelect = { id ->
                onSelect(id)
                showPopup = false
            }
        )
    }
}

@Composable
fun OneUiPickerDialog(
    title: String,
    selectedId: String,
    options: List<OneUiPickerOption>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    enableSearch: Boolean = false
) {
    val palette = BasketThemeTokens.palette
    var search by remember { mutableStateOf("") }
    val visibleOptions = remember(options, search) {
        val q = search.trim().lowercase()
        if (q.isBlank()) options
        else options.filter {
            it.label.lowercase().contains(q) || (it.subtitle?.lowercase()?.contains(q) == true)
        }
    }

    val shape = RoundedCornerShape(28.dp)
    val rimBrush = remember(palette) {
        Brush.verticalGradient(listOf(palette.glassSpecular, palette.glassBorder))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(shape)
                .background(palette.glassSheet)
                .border(1.dp, rimBrush, shape)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                OneUiIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close picker",
                    size = 34.dp,
                    onClick = onDismiss
                )
            }

            if (enableSearch) {
                Spacer(modifier = Modifier.height(12.dp))
                OneUiTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = "Search...",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = palette.textSecondary
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (visibleOptions.isEmpty()) {
                    Text(
                        text = "No matching options",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    visibleOptions.forEach { opt ->
                        val isSelected = opt.id == selectedId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) palette.accentMintSoft else palette.bgInput)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) palette.accentMint else palette.glassBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelect(opt.id) }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) palette.accentMint else palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!opt.subtitle.isNullOrBlank()) {
                                    Text(
                                        text = opt.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(palette.accentMint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = palette.onAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
