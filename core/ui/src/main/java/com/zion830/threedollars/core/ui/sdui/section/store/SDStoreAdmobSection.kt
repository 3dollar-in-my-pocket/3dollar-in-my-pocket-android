package com.zion830.threedollars.core.ui.sdui.section.store

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import base.compose.ColorWhite
import com.threedollar.common.sdui.model.section.SDStoreAdmobSectionModel
import com.zion830.threedollars.core.ui.sdui.foundation.sdSurface

@Composable
fun SDStoreAdmobSection(
    model: SDStoreAdmobSectionModel,
    modifier: Modifier = Modifier,
    adContent: @Composable (card: SDStoreAdmobSectionModel.Card, modifier: Modifier) -> Unit = { _, _ -> },
) {
    val card = model.cards?.firstOrNull() ?: return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .sdSurface(style = model.style, defaultBackground = ColorWhite)
    ) {
        adContent(card, Modifier.fillMaxWidth())
    }
}
