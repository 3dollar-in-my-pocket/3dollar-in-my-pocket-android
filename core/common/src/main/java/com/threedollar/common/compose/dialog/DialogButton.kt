package com.threedollar.common.compose.dialog

data class DialogButton(
    val text: String,
    val onClick: () -> Unit,
    val isPrimary: Boolean = false
)
