package com.zion830.threedollars.ui.address

import android.content.Context
import androidx.compose.runtime.Composable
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
fun AddressLabel.displayText(): String = when (this) {
    AddressLabel.Loading -> ""
    is AddressLabel.Found -> address
    AddressLabel.NotFound -> stringResource(CommonR.string.location_no_address)
}
