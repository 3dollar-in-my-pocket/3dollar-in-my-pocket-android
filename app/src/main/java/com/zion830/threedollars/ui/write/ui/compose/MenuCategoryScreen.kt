package com.zion830.threedollars.ui.write.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import base.compose.AppHeader
import base.compose.Gray100
import com.threedollar.common.R as CommonR
import base.compose.Pink
import base.compose.PretendardFontFamily
import base.compose.Red
import com.threedollar.domain.home.data.store.CategoryModel
import com.zion830.threedollars.ui.dialog.category.StoreCategory
import com.zion830.threedollars.ui.write.menuextraction.MenuExtractionBanner
import com.zion830.threedollars.ui.write.viewModel.AddStoreContract

data class CategorySection(
    val title: String,
    val categories: List<CategoryModel>
)

@Composable
fun MenuCategoryScreen(
    state: AddStoreContract.State,
    onIntent: (AddStoreContract.Intent) -> Unit,
    onMenuExtractionClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val selectedCategoryIds = state.selectCategoryList.map { it.menuType.categoryId }

    val categorySections = state.storeCategories.toCategorySections(selectedCategoryIds = selectedCategoryIds)

    MenuCategoryContent(
        categorySections = categorySections,
        onMenuExtractionClick = onMenuExtractionClick,
        onCategoryClick = { category ->
            val updatedCategory = category.copy(isSelected = !category.isSelected)
            onIntent(AddStoreContract.Intent.ChangeSelectCategory(updatedCategory))
        },
        modifier = modifier
    )
}

@Composable
private fun MenuCategoryContent(
    categorySections: List<CategorySection>,
    onMenuExtractionClick: (() -> Unit)?,
    onCategoryClick: (CategoryModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCount = categorySections.sumOf { section ->
        section.categories.count { it.isSelected }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        AppHeader(
            title = stringResource(CommonR.string.add_store_select_category_title),
            annotatedSubtitle = buildAnnotatedString {
                if (selectedCount == 10) {
                    withStyle(style = SpanStyle(color = Red)) {
                        append("($selectedCount/10)")
                    }
                } else {
                    append("(")
                    if (selectedCount > 0) {
                        withStyle(style = SpanStyle(color = Pink)) {
                            append("$selectedCount")
                        }
                    } else {
                        append("$selectedCount")
                    }
                    append("/10)")
                }
            },
        )
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(4.dp))

            if (onMenuExtractionClick != null) {
                MenuExtractionBanner(onClick = onMenuExtractionClick)
                Spacer(modifier = Modifier.height(32.dp))
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }

            CategorySections(categorySections = categorySections, onCategoryClick = onCategoryClick)
        }
    }
}

internal fun List<StoreCategory>.toCategorySections(selectedCategoryIds: Collection<String>): List<CategorySection> =
    map { storeCategory ->
        CategorySection(
            title = storeCategory.classification.name,
            categories = storeCategory.items.map { item ->
                CategoryModel(
                    categoryId = item.id,
                    name = item.name,
                    description = item.description,
                    imageUrl = item.imageUrl,
                    disableImageUrl = item.disableImageUrl,
                    isNew = item.isNew,
                    isSelected = item.id in selectedCategoryIds,
                )
            },
        )
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CategorySections(
    categorySections: List<CategorySection>,
    onCategoryClick: (CategoryModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        categorySections.forEachIndexed { index, section ->
            Text(
                text = section.title,
                fontFamily = PretendardFontFamily,
                fontWeight = FontWeight.W600,
                fontSize = 14.sp,
                color = Gray100
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                section.categories.forEach { category ->
                    CategoryChip(
                        category = category,
                        onClick = { onCategoryClick(category) }
                    )
                }
            }

            if (index < categorySections.size - 1) {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CategoryChipPreview() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CategoryChip(
            category = CategoryModel(categoryId = "1", name = "붕어빵", isSelected = true),
            onClick = {}
        )
        CategoryChip(
            category = CategoryModel(categoryId = "2", name = "꼬치", isSelected = false),
            onClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MenuCategoryContentPreview() {
    val categorySections = listOf(
        CategorySection(
            title = "간식",
            categories = listOf(
                CategoryModel(categoryId = "1", name = "🥖 붕어빵", isSelected = true),
                CategoryModel(categoryId = "2", name = "🍖 문어빵", isSelected = true),
                CategoryModel(categoryId = "3", name = "🥚 계란빵"),
                CategoryModel(categoryId = "4", name = "🍢 꼬치"),
                CategoryModel(categoryId = "5", name = "🍡 호떡"),
                CategoryModel(categoryId = "6", name = "🧇 와플"),
                CategoryModel(categoryId = "7", name = "🍥 어묵")
            )
        ),
        CategorySection(
            title = "식사",
            categories = listOf(
                CategoryModel(categoryId = "8", name = "🍚 한식"),
                CategoryModel(categoryId = "9", name = "🍝 양식"),
                CategoryModel(categoryId = "10", name = "🍣 일식"),
                CategoryModel(categoryId = "11", name = "🥟 중식")
            )
        )
    )

    MenuCategoryContent(
        categorySections = categorySections,
        onMenuExtractionClick = {},
        onCategoryClick = {}
    )
}
