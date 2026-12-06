package com.zion830.threedollars.ui.address

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.threedollar.common.R as CommonR

sealed interface AddressLabel {
    data object Loading : AddressLabel

    data class Found(val address: String) : AddressLabel

    data object NotFound : AddressLabel
}

fun Result<String?>.toAddressLabel(): AddressLabel =
    getOrNull()?.takeIf { it.isNotBlank() }?.let { AddressLabel.Found(it) } ?: AddressLabel.NotFound

fun AddressLabel.displayTextOrNull(context: Context): String? = when (this) {
    AddressLabel.Loading -> null
    is AddressLabel.Found -> address
    AddressLabel.NotFound -> context.getString(CommonR.string.location_no_address)
}

@Composable
fun AddressLabel.displayText(): String = displayTextOrNull().orEmpty()

@Composable
fun AddressLabel.rememberSettledDisplayText(): String {
    val settledText = remember { mutableStateOf("") }
    val currentText = displayTextOrNull()
    if (currentText != null) SideEffect { settledText.value = currentText }
    return currentText ?: settledText.value
}

@Composable
private fun AddressLabel.displayTextOrNull(): String? = when (this) {
    AddressLabel.Loading -> null
    is AddressLabel.Found -> address
    AddressLabel.NotFound -> stringResource(CommonR.string.location_no_address)
}
