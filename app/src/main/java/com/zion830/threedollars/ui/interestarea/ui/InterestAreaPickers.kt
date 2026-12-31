package com.zion830.threedollars.ui.interestarea.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import base.compose.AppButton
import base.compose.AppTop
import base.compose.AppTopIcon
import base.compose.ColorWhite
import base.compose.Gray10
import base.compose.Gray70
import base.compose.PretendardFontFamily
import base.compose.dpToSp
import com.naver.maps.geometry.LatLng
import com.zion830.threedollars.ui.address.AddressLabel
import com.zion830.threedollars.ui.address.rememberSettledDisplayText
import com.zion830.threedollars.ui.dialog.category.StoreCategory
import com.zion830.threedollars.ui.write.ui.NaverMapSection
import com.zion830.threedollars.ui.write.ui.compose.CategorySections
import com.zion830.threedollars.ui.write.ui.compose.toCategorySections
import com.threedollar.common.R as CommonR
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

private const val PICKER_MAP_ZOOM = 15.0

@Composable
internal fun InterestAreaLocationPicker(
    initialLocation: LatLng,
    addressLabel: AddressLabel,
    onLocationMoved: (LatLng) -> Unit,
    onConfirm: (LatLng) -> Unit,
    onClose: () -> Unit,
) {
    var pickedLocation by remember { mutableStateOf(initialLocation) }
    var isMapMoving by remember { mutableStateOf(false) }
    FullScreenPicker(title = stringResource(CommonR.string.interest_area_location_picker_title), onClose = onClose) {
        NaverMapSection(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            selectedLocation = initialLocation,
            onCameraIdle = { location, _ ->
                pickedLocation = location
                isMapMoving = false
                onLocationMoved(location)
            },
            tracksMyLocation = false,
            zoom = PICKER_MAP_ZOOM,
            onCameraMoveStart = { isMapMoving = true },
        )
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = addressLabel.rememberSettledDisplayText(),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Gray10, shape = RoundedCornerShape(12.dp))
                    .padding(12.dp),
                color = Gray70,
                fontFamily = PretendardFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = dpToSp(16),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            AppButton(
                text = stringResource(CommonR.string.interest_area_location_picker_confirm),
                onClick = { onConfirm(pickedLocation) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isMapMoving && addressLabel != AddressLabel.Loading,
            )
        }
    }
}

@Composable
internal fun InterestAreaCategoryPicker(
    categories: List<StoreCategory>,
    initialCategoryIds: Set<String>,
    onConfirm: (Set<String>) -> Unit,
    onClose: () -> Unit,
) {
    var pickedCategoryIds by remember { mutableStateOf(initialCategoryIds) }
    FullScreenPicker(title = stringResource(CommonR.string.interest_area_category_picker_title), onClose = onClose) {
        CategorySections(
            categorySections = categories.toCategorySections(selectedCategoryIds = pickedCategoryIds),
            onCategoryClick = { category ->
                pickedCategoryIds = if (category.isSelected) {
                    pickedCategoryIds - category.categoryId
                } else {
                    pickedCategoryIds + category.categoryId
                }
            },
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        )
        AppButton(
            text = stringResource(CommonR.string.interest_area_category_picker_confirm),
            onClick = { onConfirm(pickedCategoryIds) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        )
    }
}

@Composable
private fun FullScreenPicker(
    title: String,
    onClose: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val view = LocalView.current
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ColorWhite)
                .systemBarsPadding(),
        ) {
            AppTop(title = title) {
                AppTopIcon(
                    painter = painterResource(DesignSystemR.drawable.ic_close_gray100_24),
                    contentDescription = stringResource(CommonR.string.close),
                    onClick = onClose,
                )
            }
            content()
        }
    }
}
