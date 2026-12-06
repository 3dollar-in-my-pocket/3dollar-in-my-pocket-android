package com.zion830.threedollars.core.ui.sdui.section.store

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import base.compose.Gray0
import com.threedollar.common.sdui.model.section.SDStoreMarginSectionModel

@Composable
fun SDStoreMarginSection(
    model: SDStoreMarginSectionModel,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height((model.height ?: 0).dp)
            .background(Gray0)
    )
}
