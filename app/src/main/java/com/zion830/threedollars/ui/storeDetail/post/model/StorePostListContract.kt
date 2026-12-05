package com.zion830.threedollars.ui.storeDetail.post.model

import androidx.compose.runtime.Immutable
import com.threedollar.domain.home.data.store.NewsPostModel
import com.threedollar.domain.home.data.store.SectionTypeModel
import com.threedollar.domain.home.data.store.StickerModel
import com.threedollar.domain.store.model.NewsPostPageModel

@Immutable
data class StorePostListUiState(
    val posts: List<NewsPostModel> = emptyList(),
    val nextCursor: String? = null,
    val hasMore: Boolean = true,
    val isLoading: Boolean = false,
) {
    val storeName: String
        get() = posts.firstOrNull()?.storeName.orEmpty()

    val canLoadMore: Boolean
        get() = hasMore && !isLoading

    fun appendPage(page: NewsPostPageModel): StorePostListUiState = copy(
        posts = posts + page.posts,
        nextCursor = page.cursor.nextCursor,
        hasMore = page.cursor.hasMore && page.cursor.nextCursor != null,
    )

    fun replacePost(post: NewsPostModel): StorePostListUiState = copy(
        posts = posts.map { if (it.postId == post.postId) post else it },
    )
}

@Immutable
sealed interface StorePostListUiIntent {
    data object OnInit : StorePostListUiIntent
    data object OnLoadNextPage : StorePostListUiIntent
    data object OnBackClick : StorePostListUiIntent
    data class OnLikeClick(val postId: String) : StorePostListUiIntent
    data class OnImageClick(val postId: String, val imageIndex: Int) : StorePostListUiIntent
}

@Immutable
sealed interface StorePostListUiEffect {
    data object Close : StorePostListUiEffect
    data class ShowImages(val imageUrls: List<String>, val startIndex: Int) : StorePostListUiEffect
    data class ShowErrorAlert(val message: String?) : StorePostListUiEffect
}

val NewsPostModel.likeSticker: StickerModel
    get() = stickers.firstOrNull() ?: StickerModel(stickerId = DEFAULT_STICKER_ID, emoji = "", count = 0, reactedByMe = false)

val NewsPostModel.imageSections
    get() = sections.filter { it.sectionType == SectionTypeModel.IMAGE }

fun NewsPostModel.likeRequestStickerId(): String? = likeSticker.takeUnless { it.reactedByMe }?.stickerId

fun NewsPostModel.toggledLike(): NewsPostModel {
    val sticker = likeSticker
    val reacted = !sticker.reactedByMe
    val toggled = sticker.copy(
        reactedByMe = reacted,
        count = (sticker.count + if (reacted) 1 else -1).coerceAtLeast(0),
    )
    return copy(stickers = listOf(toggled) + stickers.drop(1))
}

private const val DEFAULT_STICKER_ID = "LIKE"
const val STORE_POST_PAGE_SIZE = 20
