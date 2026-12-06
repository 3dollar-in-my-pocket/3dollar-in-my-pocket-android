package com.zion830.threedollars.ui.like

import com.threedollar.domain.home.data.store.StickerModel

private const val DEFAULT_LIKE_STICKER_ID = "LIKE"

val List<StickerModel>.likeSticker: StickerModel
    get() = firstOrNull() ?: StickerModel(stickerId = DEFAULT_LIKE_STICKER_ID, emoji = "", count = 0, reactedByMe = false)

fun List<StickerModel>.likeRequestStickerId(): String? = likeSticker.takeUnless { it.reactedByMe }?.stickerId

fun List<StickerModel>.toggledLike(): List<StickerModel> {
    val sticker = likeSticker
    val reacted = !sticker.reactedByMe
    val toggled = sticker.copy(
        reactedByMe = reacted,
        count = (sticker.count + if (reacted) 1 else -1).coerceAtLeast(0),
    )
    return listOf(toggled) + drop(1)
}
