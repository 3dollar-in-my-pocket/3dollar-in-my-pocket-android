package com.zion830.threedollars.core.ui.sdui.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import base.compose.dpToSp
import com.threedollar.common.sdui.model.element.SDActionBarModel
import com.threedollar.common.sdui.model.element.SDActionEvent
import com.zion830.threedollars.core.ui.sdui.element.SDButton
import com.zion830.threedollars.core.ui.sdui.element.SDButtonDefaults

object SDActionBarRowDefaults {
    val ChipHeight = 36.dp
    val ChipPadding = PaddingValues(horizontal = 12.dp)
    const val CHIP_LINE_HEIGHT = 20
    val Spacing = 4.dp
}

@Composable
fun SDActionBarRow(
    actionBars: List<SDActionBarModel>,
    onAction: (SDActionEvent) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
    spacing: Dp = SDActionBarRowDefaults.Spacing
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        actionBars.forEach { bar ->
            val button = bar.button ?: return@forEach
            SDButton(
                model = button,
                onAction = onAction,
                fallbackLog = bar.clickLog,
                shape = SDButtonDefaults.PillShape,
                contentPadding = SDActionBarRowDefaults.ChipPadding,
                lineHeight = dpToSp(SDActionBarRowDefaults.CHIP_LINE_HEIGHT),
                modifier = Modifier.height(SDActionBarRowDefaults.ChipHeight)
            )
        }
    }
}
