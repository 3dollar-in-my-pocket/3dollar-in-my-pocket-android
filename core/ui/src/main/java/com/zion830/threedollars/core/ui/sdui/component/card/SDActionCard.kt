package com.zion830.threedollars.core.ui.sdui.component.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import base.compose.ColorWhite
import base.compose.dpToSp
import com.threedollar.common.sdui.model.element.SDActionEvent
import com.threedollar.common.sdui.model.element.SDButtonModel
import com.threedollar.common.sdui.model.element.SDSurfaceStyleModel
import com.threedollar.common.sdui.model.element.SDTextModel
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel
import com.zion830.threedollars.core.ui.sdui.element.SDButton
import com.zion830.threedollars.core.ui.sdui.element.SDButtonDefaults
import com.zion830.threedollars.core.ui.sdui.element.SDImage
import com.zion830.threedollars.core.ui.sdui.element.SDText
import com.zion830.threedollars.core.ui.sdui.foundation.sdSurface

private val CardShape = RoundedCornerShape(16.dp)
private val CardPadding = PaddingValues(horizontal = 14.dp, vertical = 17.dp)
private val CardContentSpacing = 12.dp
private val IconContainerSize = 44.dp
private val CardTextSpacing = 2.dp
private val CardButtonPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)

@Composable
fun SDActionCard(
    model: SDHomeSectionItemModel.ActionCard,
    onButtonClick: (SDActionEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .sdSurface(style = model.style, shape = CardShape)
            .padding(CardPadding),
        horizontalArrangement = Arrangement.spacedBy(CardContentSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        model.image?.let { image ->
            Box(
                modifier = Modifier
                    .size(IconContainerSize)
                    .background(ColorWhite, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                SDImage(model = image, contentScale = ContentScale.Fit)
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(CardTextSpacing),
        ) {
            model.title?.let {
                SDText(model = it, fontSize = dpToSp(14), lineHeight = dpToSp(20), fontWeight = FontWeight.Bold)
            }
            model.description?.let {
                SDText(model = it, fontSize = dpToSp(12), lineHeight = dpToSp(18), fontWeight = FontWeight.Normal)
            }
        }
        model.button?.let { button ->
            SDButton(
                model = button,
                onAction = onButtonClick,
                shape = SDButtonDefaults.PillShape,
                contentPadding = CardButtonPadding,
                fontSize = dpToSp(12),
                lineHeight = dpToSp(18),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SDActionCardPreview() {
    SDActionCard(
        model = SDHomeSectionItemModel.ActionCard(
            cardId = "NEW_STORE_ALERT",
            image = null,
            title = SDTextModel(text = "이 근처에 새 가게가 생기면", isHtml = false, fontColor = "#0F0F0F"),
            description = SDTextModel(text = "가장 먼저 알려 드릴게요", isHtml = false, fontColor = "#787878"),
            button = SDButtonModel(
                text = SDTextModel(text = "알림 받기", isHtml = false, fontColor = "#FFFFFF"),
                style = SDSurfaceStyleModel(backgroundColor = "#FF8181"),
            ),
            style = SDSurfaceStyleModel(backgroundColor = "#FFEFEF"),
        ),
        onButtonClick = {},
        modifier = Modifier.padding(16.dp),
    )
}
