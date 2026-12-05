package com.zion830.threedollars.core.ui.sdui.section.store

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import base.compose.ColorWhite
import com.threedollar.common.sdui.model.section.SDStorePreviewMoreSectionModel
import com.zion830.threedollars.core.ui.sdui.component.SDSectionDefaults
import com.zion830.threedollars.core.ui.sdui.component.SDSectionHeader
import com.zion830.threedollars.core.ui.sdui.foundation.sdSurface

@Composable
fun SDStorePreviewMoreSection(
    model: SDStorePreviewMoreSectionModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .sdSurface(style = model.style, defaultBackground = ColorWhite)
            .padding(top = SDSectionDefaults.VerticalPadding),
    ) {
        SDSectionHeader(model = model.header?.copy(trailingAction = null), onAction = {})
        Spacer(modifier = Modifier.height(SDStorePreviewMoreSectionDefaults.HiddenBodyHeight))
    }
}

object SDStorePreviewMoreSectionDefaults {
    val PeekHeight = 52.dp

    val HiddenBodyHeight = 40.dp
}
