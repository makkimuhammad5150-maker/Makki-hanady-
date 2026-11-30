package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BrandEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.MediaStorageHelper
import com.example.data.local.ProductEntity
import com.example.data.local.SiteConfigEntity
import com.example.ui.components.AtelierMediaImage
import com.example.ui.components.BrandLogoBadge
import com.example.ui.components.CuratedMediaPresets
import com.example.ui.components.formatUsd
import com.example.ui.theme.LuxuryFonts
import com.example.ui.theme.LuxuryThemes
import com.example.ui.theme.parseHexColorOrNull
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AdminStudioScreen(
    siteConfig: SiteConfigEntity,
    categories: List<CategoryEntity>,
    brands: List<BrandEntity>,
    products: List<ProductEntity>,
    onUpdateSiteConfig: ((SiteConfigEntity) -> SiteConfigEntity) -> Unit,
    onSaveCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onSaveBrand: (BrandEntity) -> Unit,
    onDeleteBrand: (BrandEntity) -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onApplyBulkSale: (categoryId: Long?, onSale: Boolean, percentage: Int) -> Unit,
    onUpdatePassword: (current: String, next: String, confirm: String, hint: String) -> Unit,
    onLockAdmin: () -> Unit,
    onBackToShowcase: () -> Unit
) {
    BackHandler { onBackToShowcase() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showProductSheet by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingBrand by remember { mutableStateOf<BrandEntity?>(null) }
    var showBrandDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    val tabs = listOf("Identity", "Theme & Fonts", "Products & Sales", "Categories", "Ateliers & Privacy")

    Column(modifier = Modifier.fillMaxSize()) {
        // Owner Studio Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Owner Admin Studio",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Customize every aspect of your showcase",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    FilledTonalButton(
                        onClick = onLockAdmin,
                        modifier = Modifier.testTag("admin_lock_studio_button")
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.admin_lock_button))
                    }
                }

                Spacer(Modifier.height(8.dp))

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 0.dp,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                            modifier = Modifier.testTag("admin_tab_$index")
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> IdentityBrandingTab(
                siteConfig = siteConfig,
                onUpdateSiteConfig = onUpdateSiteConfig
            )
            1 -> ThemeFontsTab(
                siteConfig = siteConfig,
                onUpdateSiteConfig = onUpdateSiteConfig
            )
            2 -> ProductsSalesTab(
                products = products,
                categories = categories,
                brands = brands,
                onAddProduct = {
                    editingProduct = null
                    showProductSheet = true
                },
                onEditProduct = {
                    editingProduct = it
                    showProductSheet = true
                },
                onDeleteProduct = onDeleteProduct,
                onToggleProductSale = { product ->
                    val nextOnSale = !product.isOnSale
                    val pct = if (nextOnSale && product.salePercentage == 0) 20 else product.salePercentage
                    onSaveProduct(product.copy(isOnSale = nextOnSale, salePercentage = pct))
                },
                onApplyBulkSale = onApplyBulkSale
            )
            3 -> CategoriesTab(
                categories = categories,
                products = products,
                onAddCategory = {
                    editingCategory = null
                    showCategoryDialog = true
                },
                onEditCategory = {
                    editingCategory = it
                    showCategoryDialog = true
                },
                onDeleteCategory = onDeleteCategory
            )
            4 -> AteliersSecurityTab(
                brands = brands,
                onAddBrand = {
                    editingBrand = null
                    showBrandDialog = true
                },
                onEditBrand = {
                    editingBrand = it
                    showBrandDialog = true
                },
                onDeleteBrand = onDeleteBrand,
                onOpenChangePassword = { showPasswordDialog = true },
                onLockAdmin = onLockAdmin
            )
        }
    }

    if (showProductSheet) {
        ProductEditorSheet(
            initialProduct = editingProduct,
            categories = categories,
            brands = brands,
            onDismiss = { showProductSheet = false },
            onSave = {
                onSaveProduct(it)
                showProductSheet = false
            }
        )
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            initialCategory = editingCategory,
            onDismiss = { showCategoryDialog = false },
            onSave = {
                onSaveCategory(it)
                showCategoryDialog = false
            }
        )
    }

    if (showBrandDialog) {
        BrandEditorDialog(
            initialBrand = editingBrand,
            onDismiss = { showBrandDialog = false },
            onSave = {
                onSaveBrand(it)
                showBrandDialog = false
            }
        )
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onConfirm = { cur, next, confirm, hint ->
                onUpdatePassword(cur, next, confirm, hint)
                showPasswordDialog = false
            }
        )
    }
}

@Composable
private fun IdentityBrandingTab(
    siteConfig: SiteConfigEntity,
    onUpdateSiteConfig: ((SiteConfigEntity) -> SiteConfigEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var brandName by remember(siteConfig.brandName) { mutableStateOf(siteConfig.brandName) }
    var tagline by remember(siteConfig.tagline) { mutableStateOf(siteConfig.tagline) }
    var announcement by remember(siteConfig.announcementText) { mutableStateOf(siteConfig.announcementText) }
    var heroTitle by remember(siteConfig.heroTitle) { mutableStateOf(siteConfig.heroTitle) }
    var heroSubtitle by remember(siteConfig.heroSubtitle) { mutableStateOf(siteConfig.heroSubtitle) }
    var heroCta by remember(siteConfig.heroCtaLabel) { mutableStateOf(siteConfig.heroCtaLabel) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.copyPickerUriToInternalMedia(context, uri)?.let { saved ->
                    onUpdateSiteConfig { it.copy(logoSource = saved) }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Brand Logo", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BrandLogoBadge(
                    logoSource = siteConfig.logoSource,
                    contentDescription = stringResource(R.string.cd_app_logo),
                    size = 64.dp
                )
                OutlinedButton(
                    onClick = {
                        logoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("pick_custom_logo_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Upload Custom Logo")
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CuratedMediaPresets.logoPresets) { (presetKey, label) ->
                    val selected = siteConfig.logoSource == presetKey
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateSiteConfig { it.copy(logoSource = presetKey) } },
                        label = { Text(label) }
                    )
                }
            }
        }

        item {
            Text("Storefront Name & Copy", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = brandName,
                onValueChange = { brandName = it },
                label = { Text("App / Brand Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_brand_name_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = tagline,
                onValueChange = { tagline = it },
                label = { Text("Header Tagline") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = announcement,
                onValueChange = { announcement = it },
                label = { Text("Announcement Ticker Text") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = heroTitle,
                onValueChange = { heroTitle = it },
                label = { Text("Hero Lookbook Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = heroSubtitle,
                onValueChange = { heroSubtitle = it },
                label = { Text("Hero Lookbook Subtitle") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = heroCta,
                onValueChange = { heroCta = it },
                label = { Text("Hero Button Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    onUpdateSiteConfig {
                        it.copy(
                            brandName = brandName.trim().ifBlank { "AURA ATELIER" },
                            tagline = tagline.trim(),
                            announcementText = announcement.trim(),
                            heroTitle = heroTitle.trim().ifBlank { "The Sculptural Edit" },
                            heroSubtitle = heroSubtitle.trim(),
                            heroCtaLabel = heroCta.trim().ifBlank { "Shop Drops" }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_identity_button")
            ) {
                Text("Save Brand & Copy")
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Announcement Ticker", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = siteConfig.showAnnouncement,
                            onCheckedChange = { checked -> onUpdateSiteConfig { it.copy(showAnnouncement = checked) } }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Hero Lookbook Banner", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = siteConfig.showHeroBanner,
                            onCheckedChange = { checked -> onUpdateSiteConfig { it.copy(showHeroBanner = checked) } }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemeFontsTab(
    siteConfig: SiteConfigEntity,
    onUpdateSiteConfig: ((SiteConfigEntity) -> SiteConfigEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Luxury Theme Palettes", style = MaterialTheme.typography.titleLarge)
            Text(
                "Tap any aesthetic to transform the entire app instantly.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LuxuryThemes.all.forEach { preset ->
                    val selected = siteConfig.themePresetId == preset.id
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onUpdateSiteConfig {
                                    it.copy(
                                        themePresetId = preset.id,
                                        darkModePreference = if (preset.defaultDark) "DARK" else "LIGHT",
                                        customAccentHex = ""
                                    )
                                }
                            }
                            .testTag("theme_preset_${preset.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    preset.vibeSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val colors = if (preset.defaultDark) {
                                    listOf(preset.darkBackground, preset.darkPrimary, preset.darkSecondary)
                                } else {
                                    listOf(preset.lightBackground, preset.lightPrimary, preset.lightSecondary)
                                }
                                colors.forEach { swatch ->
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Surface Mode", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DARK" to "Noir Dark", "LIGHT" to "Ivory Light", "SYSTEM" to "System").forEach { (mode, label) ->
                    FilterChip(
                        selected = siteConfig.darkModePreference == mode,
                        onClick = { onUpdateSiteConfig { it.copy(darkModePreference = mode) } },
                        label = { Text(label) }
                    )
                }
            }
        }

        item {
            Text("Custom Accent Override", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LuxuryThemes.accentSwatches.forEach { (name, hex) ->
                    val selected = siteConfig.customAccentHex.equals(hex, ignoreCase = true)
                    val swatchColor = parseHexColorOrNull(hex) ?: MaterialTheme.colorScheme.primary
                    Surface(
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onUpdateSiteConfig { it.copy(customAccentHex = hex) } }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (hex.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                )
                            }
                            Text(name, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        item {
            Text("Typography Pairing", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LuxuryFonts.all.forEach { fontPreset ->
                    val selected = siteConfig.fontStyleId == fontPreset.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onUpdateSiteConfig { it.copy(fontStyleId = fontPreset.id) } }
                            .testTag("font_preset_${fontPreset.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = fontPreset.displayName,
                                fontFamily = fontPreset.displayFamily,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = fontPreset.subtitle,
                                fontFamily = fontPreset.bodyFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("Pinterest Card Corners", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("SHARP" to "Sharp Editorial", "EDITORIAL_SOFT" to "Soft Luxury", "PILL" to "Rounded Pill").forEach { (style, label) ->
                    FilterChip(
                        selected = siteConfig.cardCornerStyle == style,
                        onClick = { onUpdateSiteConfig { it.copy(cardCornerStyle = style) } },
                        label = { Text(label) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductsSalesTab(
    products: List<ProductEntity>,
    categories: List<CategoryEntity>,
    brands: List<BrandEntity>,
    onAddProduct: () -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onToggleProductSale: (ProductEntity) -> Unit,
    onApplyBulkSale: (categoryId: Long?, onSale: Boolean, percentage: Int) -> Unit
) {
    var bulkPct by remember { mutableFloatStateOf(25f) }
    var bulkCategoryId by remember { mutableStateOf<Long?>(null) }
    val categoryMap = remember(categories) { categories.associateBy { it.id } }
    val brandMap = remember(brands) { brands.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onAddProduct,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_add_product_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add New Design / Product")
            }
        }

        // Bulk Flash Sale Engine
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        Text("Flash Sale Manager (${bulkPct.roundToInt()}% OFF)", style = MaterialTheme.typography.titleMedium)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = bulkCategoryId == null,
                                onClick = { bulkCategoryId = null },
                                label = { Text("Entire Store") }
                            )
                        }
                        items(categories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = bulkCategoryId == cat.id,
                                onClick = { bulkCategoryId = cat.id },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                    Slider(
                        value = bulkPct,
                        onValueChange = { bulkPct = it },
                        valueRange = 5f..75f,
                        steps = 13
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onApplyBulkSale(bulkCategoryId, true, bulkPct.roundToInt()) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Launch Sale")
                        }
                        OutlinedButton(
                            onClick = { onApplyBulkSale(bulkCategoryId, false, 0) }
                        ) {
                            Text("Clear Sales")
                        }
                    }
                }
            }
        }

        items(products, key = { it.id }) { product ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AtelierMediaImage(
                        imageSource = product.imageSource,
                        contentDescription = product.title,
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(product.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        Text(
                            text = "${categoryMap[product.categoryId]?.name ?: "Uncategorized"} • ${product.brandId?.let { brandMap[it]?.name } ?: "Independent"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = formatUsd(product.effectivePrice),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (product.isOnSale) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (product.isOnSale) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onToggleProductSale(product) }
                            ) {
                                Text(
                                    text = if (product.isOnSale) "-${product.salePercentage}% ON" else "Put on Sale",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (product.isOnSale) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    IconButton(onClick = { onEditProduct(product) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.cd_edit_item))
                    }
                    IconButton(onClick = { onDeleteProduct(product) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete_item), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoriesTab(
    categories: List<CategoryEntity>,
    products: List<ProductEntity>,
    onAddCategory: () -> Unit,
    onEditCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit
) {
    val counts = remember(products) { products.groupingBy { it.categoryId }.eachCount() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onAddCategory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_add_category_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add New Category")
            }
        }

        items(categories, key = { it.id }) { category ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(category.name, style = MaterialTheme.typography.titleMedium)
                        if (category.subtitle.isNotBlank()) {
                            Text(
                                category.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${counts[category.id] ?: 0} pieces",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { onEditCategory(category) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.cd_edit_item))
                    }
                    IconButton(onClick = { onDeleteCategory(category) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete_item), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AteliersSecurityTab(
    brands: List<BrandEntity>,
    onAddBrand: () -> Unit,
    onEditBrand: (BrandEntity) -> Unit,
    onDeleteBrand: (BrandEntity) -> Unit,
    onOpenChangePassword: () -> Unit,
    onLockAdmin: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onAddBrand,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_add_brand_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add Designer or Brand")
            }
        }

        items(brands, key = { it.id }) { brand ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AtelierMediaImage(
                        imageSource = brand.avatarSource,
                        contentDescription = brand.name,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(brand.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${brand.entityType} • ${brand.originCity}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { onEditBrand(brand) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.cd_edit_item))
                    }
                    IconButton(onClick = { onDeleteBrand(brand) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete_item), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Privacy & Owner Password", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Visitors browse read-only and cannot modify products, categories, designers, or themes. Lock Studio before handing your device to anyone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onOpenChangePassword,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_change_password_button")
                        ) {
                            Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Change Password")
                        }
                        Button(onClick = onLockAdmin) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Lock Now")
                        }
                    }
                }
            }
        }
    }
}
