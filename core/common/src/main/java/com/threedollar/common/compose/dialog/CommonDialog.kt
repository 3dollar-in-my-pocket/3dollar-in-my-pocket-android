package com.threedollar.common.compose.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import base.compose.AppButton
import base.compose.AppButtonStyle
import base.compose.Gray100
import base.compose.Gray70
import base.compose.PretendardFontFamily
import base.compose.dpToSp

@Composable
fun CommonDialog(
    title: String,
    description: String? = null,
    confirmButton: DialogButton? = null,
    dismissButton: DialogButton? = null,
    content: (@Composable () -> Unit)? = null,
    onDismissRequest: () -> Unit = {},
    properties: DialogProperties = DialogProperties()
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(
                    horizontal = 20.dp,
                    vertical = 24.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontFamily = PretendardFontFamily,
                fontWeight = FontWeight.W600,
                modifier = Modifier.fillMaxWidth(),
                color = Gray100,
                fontSize = dpToSp(20)
            )

            if (content != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                ) {
                    content()
                }
            } else if (description != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = description,
                    fontFamily = PretendardFontFamily,
                    fontWeight = FontWeight.W400,
                    color = Gray70,
                    fontSize = dpToSp(14),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                )
            }

            DialogButtons(
                confirmButton = confirmButton,
                dismissButton = dismissButton
            )
        }
    }
}

@Composable
private fun DialogButtons(
    confirmButton: DialogButton?,
    dismissButton: DialogButton?
) {
    when {
        confirmButton != null && dismissButton != null -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DialogActionButton(
                    button = dismissButton,
                    modifier = Modifier.weight(1f)
                )

                DialogActionButton(
                    button = confirmButton,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        confirmButton != null -> {
            DialogActionButton(
                button = confirmButton,
                modifier = Modifier.fillMaxWidth()
            )
        }
        dismissButton != null -> {
            DialogActionButton(
                button = dismissButton,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DialogActionButton(
    button: DialogButton,
    modifier: Modifier = Modifier
) {
    AppButton(
        text = button.text,
        onClick = button.onClick,
        modifier = modifier,
        style = if (button.isPrimary) AppButtonStyle.Destructive else AppButtonStyle.Outline,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun CommonDialogTwoButtonsPreview() {
    CommonDialog(
        title = "다음에 할까요?",
        description = "지금까지 입력한 정보가 저장되지 않아요.",
        dismissButton = DialogButton(
            text = "닫기",
            onClick = {}
        ),
        confirmButton = DialogButton(
            text = "나가기",
            onClick = {},
            isPrimary = true
        )
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun CommonDialogOneButtonPreview() {
    CommonDialog(
        title = "저장되었습니다",
        description = "정상적으로 저장되었어요.",
        confirmButton = DialogButton(
            text = "확인",
            onClick = {},
            isPrimary = true
        )
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun CommonDialogTitleOnlyPreview() {
    CommonDialog(
        title = "알림",
        confirmButton = DialogButton(
            text = "확인",
            onClick = {},
            isPrimary = true
        )
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun CommonDialogLongTextPreview() {
    CommonDialog(
        title = "정말 삭제하시겠습니까?",
        description = "삭제된 데이터는 복구할 수 없습니다.\n정말로 삭제하시겠습니까?",
        dismissButton = DialogButton(
            text = "취소",
            onClick = {}
        ),
        confirmButton = DialogButton(
            text = "삭제",
            onClick = {},
            isPrimary = true
        )
    )
}
