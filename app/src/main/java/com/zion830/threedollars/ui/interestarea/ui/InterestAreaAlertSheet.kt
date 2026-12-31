package com.zion830.threedollars.ui.interestarea.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import base.compose.AppButton
import base.compose.AppChip
import base.compose.AppChipStyle
import base.compose.ColorWhite
import base.compose.Gray10
import base.compose.Gray100
import base.compose.Gray20
import base.compose.Gray60
import base.compose.Gray70
import base.compose.Pink100
import base.compose.PretendardFontFamily
import base.compose.Red
import base.compose.dpToSp
import com.naver.maps.geometry.LatLng
import com.zion830.threedollars.core.ui.component.compose.components.noRippleClickable
import com.zion830.threedollars.ui.address.AddressLabel
import com.zion830.threedollars.ui.address.displayText
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAddress
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertIntent
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertPicker
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertUiState
import com.zion830.threedollars.ui.interestarea.model.InterestAreaRadius
import com.threedollar.common.R as CommonR
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

private val NoticeShape = RoundedCornerShape(12.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InterestAreaAlertSheet(
    state: InterestAreaAlertUiState,
    onIntent: (InterestAreaAlertIntent) -> Unit,
) {
    val location = state.location ?: return
    val isSaving by rememberUpdatedState(state.isSaving)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !isSaving },
    )
    ModalBottomSheet(
        onDismissRequest = { onIntent(InterestAreaAlertIntent.OnDismiss) },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = ColorWhite,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            SheetHandle(modifier = Modifier.align(Alignment.CenterHorizontally))
            SheetHeader(radiusMeters = state.radiusMeters, onClose = { onIntent(InterestAreaAlertIntent.OnDismiss) })
            LocationSection(state = state, location = location, onIntent = onIntent)
            CategorySection(state = state, onIntent = onIntent)
            RadiusSection(state = state, onIntent = onIntent)
            SheetNotice(state = state, onIntent = onIntent)
            AppButton(
                text = stringResource(state.submitTextRes()),
                onClick = { onIntent(InterestAreaAlertIntent.OnSubmitClick) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoggedIn || state.canSubmit,
            )
        }
    }
    InterestAreaPicker(state = state, location = location, onIntent = onIntent)
}

private fun InterestAreaAlertUiState.submitTextRes(): Int = when {
    !isLoggedIn -> CommonR.string.interest_area_alert_submit_with_login
    !isNotificationEnabled -> CommonR.string.interest_area_alert_submit_with_notification
    else -> CommonR.string.interest_area_alert_submit
}

@Composable
private fun InterestAreaPicker(
    state: InterestAreaAlertUiState,
    location: LatLng,
    onIntent: (InterestAreaAlertIntent) -> Unit,
) {
    when (state.picker) {
        InterestAreaAlertPicker.LOCATION -> InterestAreaLocationPicker(
            initialLocation = location,
            addressLabel = state.pickerAddressLabel,
            onLocationMoved = { onIntent(InterestAreaAlertIntent.OnPickerLocationMoved(it)) },
            onConfirm = { onIntent(InterestAreaAlertIntent.OnLocationPicked(it)) },
            onClose = { onIntent(InterestAreaAlertIntent.OnPickerClose) },
        )
        InterestAreaAlertPicker.CATEGORY -> InterestAreaCategoryPicker(
            categories = state.categories,
            initialCategoryIds = state.selectedCategoryIds,
            onConfirm = { onIntent(InterestAreaAlertIntent.OnCategoriesPicked(it)) },
            onClose = { onIntent(InterestAreaAlertIntent.OnPickerClose) },
        )
        null -> Unit
    }
}

@Composable
private fun SheetHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 36.dp, height = 4.dp)
            .background(Gray20, RoundedCornerShape(percent = 50)),
    )
}

@Composable
private fun SheetHeader(radiusMeters: Int, onClose: () -> Unit) {
    Row {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SheetText(
                text = stringResource(CommonR.string.interest_area_alert_title),
                color = Gray100,
                sizeDp = 18,
                weight = FontWeight.Bold,
            )
            SheetText(
                text = stringResource(
                    CommonR.string.interest_area_alert_description,
                    InterestAreaRadius.kilometers(radiusMeters),
                ),
                color = Gray60,
                sizeDp = 13,
            )
        }
        Icon(
            painter = painterResource(DesignSystemR.drawable.ic_close_24),
            contentDescription = stringResource(CommonR.string.close),
            tint = Gray100,
            modifier = Modifier
                .size(24.dp)
                .noRippleClickable(onClick = onClose),
        )
    }
}

@Composable
private fun LocationSection(
    state: InterestAreaAlertUiState,
    location: LatLng,
    onIntent: (InterestAreaAlertIntent) -> Unit,
) {
    SheetSection(title = stringResource(CommonR.string.interest_area_alert_location)) {
        InterestAreaPreviewMap(
            center = location,
            radiusMeters = state.radiusMeters,
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
                .clip(NoticeShape),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            SheetText(
                text = state.addressLabel.nearText(),
                color = Gray100,
                sizeDp = 14,
                weight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            SheetText(
                text = stringResource(CommonR.string.interest_area_alert_change_location),
                color = Red,
                sizeDp = 13,
                weight = FontWeight.Medium,
                modifier = Modifier
                    .noRippleClickable { onIntent(InterestAreaAlertIntent.OnChangeLocationClick) }
                    .padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun AddressLabel.nearText(): String = when (this) {
    is AddressLabel.Found -> stringResource(
        CommonR.string.interest_area_near,
        InterestAreaAddress.withoutRegion(address),
    )
    else -> displayText()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategorySection(
    state: InterestAreaAlertUiState,
    onIntent: (InterestAreaAlertIntent) -> Unit,
) {
    SheetSection(title = stringResource(CommonR.string.interest_area_alert_category)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SheetChip(
                text = stringResource(CommonR.string.interest_area_all_categories),
                selected = state.isAllCategories,
                onClick = { onIntent(InterestAreaAlertIntent.OnAllCategoriesClick) },
            )
            state.shortcutCategories.forEach { category ->
                SheetChip(
                    text = category.name,
                    selected = category.id in state.selectedCategoryIds,
                    onClick = { onIntent(InterestAreaAlertIntent.OnCategoryClick(category.id)) },
                )
            }
            SheetChip(
                text = stringResource(CommonR.string.interest_area_alert_more_categories),
                selected = false,
                onClick = { onIntent(InterestAreaAlertIntent.OnMoreCategoriesClick) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RadiusSection(
    state: InterestAreaAlertUiState,
    onIntent: (InterestAreaAlertIntent) -> Unit,
) {
    SheetSection(title = stringResource(CommonR.string.interest_area_alert_radius)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.radiusChoices.forEach { meters ->
                SheetChip(
                    text = stringResource(
                        CommonR.string.interest_area_alert_radius_option,
                        InterestAreaRadius.kilometers(meters),
                        InterestAreaRadius.walkingMinutes(meters),
                    ),
                    selected = meters == state.radiusMeters,
                    onClick = { onIntent(InterestAreaAlertIntent.OnRadiusClick(meters)) },
                )
            }
        }
    }
}

@Composable
private fun SheetNotice(
    state: InterestAreaAlertUiState,
    onIntent: (InterestAreaAlertIntent) -> Unit,
) {
    val replacedArea = state.replacedArea
    if (state.isLoggedIn && replacedArea != null) {
        InfoNotice(
            title = stringResource(
                CommonR.string.interest_area_alert_replace_title,
                InterestAreaAddress.withoutRegion(replacedArea.address),
            ),
            description = stringResource(CommonR.string.interest_area_alert_replace_description),
        )
    }
    when {
        !state.isLoggedIn -> InfoNotice(
            title = stringResource(CommonR.string.interest_area_alert_login_title),
            description = stringResource(CommonR.string.interest_area_alert_login_description),
        )
        !state.isNotificationEnabled -> NotificationOffNotice(
            onTurnOnClick = { onIntent(InterestAreaAlertIntent.OnNotificationSettingClick) },
        )
    }
}

@Composable
private fun InfoNotice(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Gray10, NoticeShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        SheetText(text = title, color = Gray100, sizeDp = 13, weight = FontWeight.Bold)
        SheetText(text = description, color = Gray60, sizeDp = 12)
    }
}

@Composable
private fun NotificationOffNotice(onTurnOnClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Pink100, NoticeShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SheetText(
            text = stringResource(CommonR.string.interest_area_alert_notification_off),
            color = Gray70,
            sizeDp = 13,
            modifier = Modifier.weight(1f),
        )
        SheetText(
            text = stringResource(CommonR.string.interest_area_alert_turn_on_notification),
            color = Red,
            sizeDp = 13,
            weight = FontWeight.Bold,
            modifier = Modifier.noRippleClickable(onClick = onTurnOnClick),
        )
    }
}

@Composable
private fun SheetSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SheetText(text = title, color = Gray70, sizeDp = 13, weight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun SheetChip(text: String, selected: Boolean, onClick: () -> Unit) {
    AppChip(text = text, style = AppChipStyle.Outline, selected = selected, onClick = onClick)
}

@Composable
private fun SheetText(
    text: String,
    color: Color,
    sizeDp: Int,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Normal,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontFamily = PretendardFontFamily,
        fontWeight = weight,
        fontSize = dpToSp(sizeDp),
        lineHeight = dpToSp(sizeDp * 3 / 2),
    )
}
