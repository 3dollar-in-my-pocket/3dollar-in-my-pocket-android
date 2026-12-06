package com.zion830.threedollars.ui.write.menuextraction

import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import base.compose.AppButton
import base.compose.AppButtonSize
import base.compose.AppButtonStyle
import base.compose.AppHeader
import base.compose.AppTop
import base.compose.AppTopIcon
import base.compose.ColorWhite
import base.compose.Gray0
import base.compose.Gray10
import base.compose.Gray100
import base.compose.Gray70
import base.compose.Gray80
import base.compose.PretendardFontFamily
import com.threedollar.common.R as CommonR
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.LogObjectId
import com.threedollar.common.analytics.LogObjectType
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.analytics.sendClick
import com.threedollar.common.compose.dialog.CommonDialog
import com.threedollar.common.compose.dialog.DialogButton
import com.threedollar.domain.home.data.store.SelectCategoryModel
import com.zion830.threedollars.core.designsystem.R as DesignSystemR
import com.zion830.threedollars.core.ui.component.compose.LottieFishLoading
import com.zion830.threedollars.ui.write.ui.compose.MenuCategoryStickyHeader
import com.zion830.threedollars.ui.write.ui.compose.menuCategoryEditorItems
import com.zion830.threedollars.ui.write.ui.compose.rememberMenuReorderState
import com.zion830.threedollars.ui.write.ui.compose.rememberScrollToAddedMenu
import java.io.File

@Composable
fun MenuExtractionHost(
    viewModel: MenuExtractionViewModel,
    screenTitle: String,
    flow: MenuExtractionFlow,
    onCompleted: (categories: List<SelectCategoryModel>, menuBoardImage: File?) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (openPhotoSource: (() -> Unit)?) -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val isAvailable by viewModel.isAvailable.collectAsState()
    val focusManager = LocalFocusManager.current
    val currentOnCompleted by rememberUpdatedState(onCompleted)
    var isPhotoSourceVisible by remember { mutableStateOf(false) }
    var errorAlert by remember { mutableStateOf<MenuExtractionEffect.ShowErrorAlert?>(null) }
    var captureUri by rememberSaveable { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::extract)
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { isSaved ->
        val uri = captureUri?.let(Uri::parse)
        if (isSaved && uri != null) viewModel.extract(uri)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is MenuExtractionEffect.Completed -> currentOnCompleted(effect.categories, effect.menuBoardImage)
                is MenuExtractionEffect.ShowErrorAlert -> errorAlert = effect
                is MenuExtractionEffect.ShowToast -> Toast.makeText(context, effect.messageRes, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        content(
            if (isAvailable) {
                {
                    focusManager.clearFocus(force = true)
                    isPhotoSourceVisible = true
                }
            } else {
                null
            },
        )

        when (state.phase) {
            MenuExtractionState.Phase.LOADING -> {
                BackHandler(onBack = viewModel::cancel)
                MenuExtractionLoadingScreen(title = screenTitle, onClose = viewModel::cancel)
            }
            MenuExtractionState.Phase.RESULT -> {
                BackHandler(onBack = viewModel::closeResult)
                MenuExtractionResultScreen(
                    title = screenTitle,
                    state = state,
                    onClose = viewModel::closeResult,
                    onSelectCategory = viewModel::selectCategory,
                    onAddMenu = viewModel::addMenu,
                    onRemoveMenu = viewModel::removeMenu,
                    onMoveMenu = viewModel::moveMenu,
                    onUpdateMenu = viewModel::updateMenu,
                    onRegister = {
                        if (state.categories.findMenuInputError() == null) {
                            LogManager.sendEvent(MenuExtractionLog.registerClickEvent(state, flow))
                        }
                        viewModel.register()
                    },
                )
            }
            MenuExtractionState.Phase.IDLE -> Unit
        }
    }

    if (isPhotoSourceVisible) {
        MenuPhotoSourceDialog(
            onDismiss = { isPhotoSourceVisible = false },
            onPickGallery = {
                LogManager.sendClick(ScreenName.WRITE_DETAIL_MENU_PHOTO_POPUP, LogObjectType.BUTTON, LogObjectId.SELECT_PHOTO)
                isPhotoSourceVisible = false
                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onTakePhoto = {
                LogManager.sendClick(ScreenName.WRITE_DETAIL_MENU_PHOTO_POPUP, LogObjectType.BUTTON, LogObjectId.TAKE_PHOTO)
                isPhotoSourceVisible = false
                val uri = viewModel.createCaptureUri()
                captureUri = uri.toString()
                try {
                    cameraLauncher.launch(uri)
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(context, CommonR.string.menu_extraction_camera_unavailable, Toast.LENGTH_SHORT).show()
                }
            },
        )
    }

    errorAlert?.let { alert ->
        CommonDialog(
            title = alert.message?.takeIf { it.isNotBlank() } ?: stringResource(alert.fallbackMessageRes),
            confirmButton = DialogButton(
                text = stringResource(CommonR.string.add_store_confirm),
                onClick = { errorAlert = null },
                isPrimary = true,
            ),
            onDismissRequest = { errorAlert = null },
        )
    }
}

@Composable
fun MenuExtractionBanner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Gray0)
            .border(BorderStroke(1.dp, Gray10), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Gray80),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_menu_extraction_camera),
                contentDescription = null,
                tint = ColorWhite,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(CommonR.string.menu_extraction_banner_title),
            fontSize = 14.sp,
            fontWeight = FontWeight.W600,
            fontFamily = PretendardFontFamily,
            color = Gray100,
            modifier = Modifier.weight(1f),
        )
        AppButton(
            text = stringResource(CommonR.string.menu_extraction_banner_button),
            onClick = onClick,
            size = AppButtonSize.Small,
        )
    }
}

@Composable
private fun MenuPhotoSourceDialog(
    onDismiss: () -> Unit,
    onPickGallery: () -> Unit,
    onTakePhoto: () -> Unit,
) {
    LaunchedEffect(Unit) {
        LogManager.sendPageView(ScreenName.WRITE_DETAIL_MENU_PHOTO_POPUP, "MenuPhotoSourceDialog")
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        (LocalView.current.parent as? DialogWindowProvider)?.window?.setDimAmount(PHOTO_SOURCE_DIM_AMOUNT)
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(ColorWhite)
                .padding(20.dp),
        ) {
            Text(
                text = stringResource(CommonR.string.menu_extraction_photo_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.W600,
                fontFamily = PretendardFontFamily,
                color = Gray100,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(CommonR.string.menu_extraction_photo_description),
                fontSize = 14.sp,
                fontWeight = FontWeight.W400,
                fontFamily = PretendardFontFamily,
                color = Gray70,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Image(
                painter = painterResource(DesignSystemR.drawable.img_menu_extraction_example),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(modifier = Modifier.height(20.dp))
            AppButton(
                text = stringResource(CommonR.string.menu_extraction_pick_gallery),
                onClick = onPickGallery,
                modifier = Modifier.fillMaxWidth(),
                style = AppButtonStyle.Outline,
                leadingIcon = painterResource(DesignSystemR.drawable.ic_menu_extraction_gallery),
            )
            Spacer(modifier = Modifier.height(12.dp))
            AppButton(
                text = stringResource(CommonR.string.menu_extraction_take_photo),
                onClick = onTakePhoto,
                modifier = Modifier.fillMaxWidth(),
                style = AppButtonStyle.Outline,
                leadingIcon = painterResource(DesignSystemR.drawable.ic_menu_extraction_camera),
            )
        }
    }
}

@Composable
private fun MenuExtractionLoadingScreen(
    title: String,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Gray0)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    ) {
        MenuExtractionTopBar(title = title, onBack = null, onClose = onClose)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LottieFishLoading(modifier = Modifier.size(120.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(CommonR.string.menu_extraction_loading_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.W700,
                fontFamily = PretendardFontFamily,
                color = Gray70,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(CommonR.string.menu_extraction_loading_description),
                fontSize = 12.sp,
                fontWeight = FontWeight.W500,
                fontFamily = PretendardFontFamily,
                color = Gray70,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MenuExtractionResultScreen(
    title: String,
    state: MenuExtractionState,
    onClose: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onAddMenu: (String) -> Unit,
    onRemoveMenu: (String, Int) -> Unit,
    onMoveMenu: (String, Int, Int) -> Unit,
    onUpdateMenu: (String, Int, String, String, Int?) -> Unit,
    onRegister: () -> Unit,
) {
    LaunchedEffect(Unit) {
        LogManager.sendPageView(ScreenName.WRITE_DETAIL_MENU_EXTRACTION_RESULT, "MenuExtractionResultScreen")
    }
    val selectedCategory = state.categories.find { it.menuType.categoryId == state.selectedCategoryId }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorWhite)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    ) {
        MenuExtractionTopBar(title = title, onBack = onClose, onClose = onClose)
        val listState = rememberLazyListState()
        val markMenuAdding = rememberScrollToAddedMenu(listState = listState, selectCategory = selectedCategory)
        val reorderState = rememberMenuReorderState(listState)
        LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
            item {
                AppHeader(
                    title = stringResource(CommonR.string.menu_extraction_result_title, state.recognizedMenuCount),
                )
            }
            stickyHeader {
                MenuCategoryStickyHeader(
                    categories = state.categories,
                    selectedCategory = selectedCategory,
                    onSelect = onSelectCategory,
                    onAddMenu = { categoryId ->
                        markMenuAdding()
                        onAddMenu(categoryId)
                    },
                )
            }
            selectedCategory?.let { category ->
                val categoryId = category.menuType.categoryId
                menuCategoryEditorItems(
                    selectCategory = category,
                    reorderState = reorderState,
                    onRemoveMenu = { index -> onRemoveMenu(categoryId, index) },
                    onMoveMenu = { fromIndex, toIndex -> onMoveMenu(categoryId, fromIndex, toIndex) },
                    onUpdateMenu = { index, name, price, count -> onUpdateMenu(categoryId, index, name, price, count) },
                )
            }
        }
        AppButton(
            text = stringResource(CommonR.string.menu_extraction_register),
            onClick = onRegister,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun MenuExtractionTopBar(
    title: String,
    onBack: (() -> Unit)?,
    onClose: () -> Unit,
) {
    AppTop(
        title = title,
        onBackClick = onBack,
        backContentDescription = stringResource(CommonR.string.cd_back),
    ) {
        AppTopIcon(
            painter = painterResource(DesignSystemR.drawable.ic_close_gray100_24),
            contentDescription = stringResource(CommonR.string.close),
            onClick = onClose,
        )
    }
}

private const val PHOTO_SOURCE_DIM_AMOUNT = 0.2f
