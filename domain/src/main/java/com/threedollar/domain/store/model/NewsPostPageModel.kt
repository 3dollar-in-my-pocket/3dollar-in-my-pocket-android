package com.threedollar.domain.store.model

import com.threedollar.domain.home.data.store.CursorModel
import com.threedollar.domain.home.data.store.NewsPostModel

data class NewsPostPageModel(
    val posts: List<NewsPostModel>,
    val cursor: CursorModel,
)
