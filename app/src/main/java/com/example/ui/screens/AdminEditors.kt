package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.BrandEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.MediaStorageHelper
import com.example.data.local.ProductEntity
import com.example.ui.components.AtelierMediaImage
import com.example.ui.components.CuratedMediaPresets
import com.example.ui.components.formatUsd
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductEditorSheet(
    initialProduct: ProductEntity?,
    categories: List<CategoryEntity>,
    brands: List<BrandEntity>,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initialProduct?.title.orEmpty()) }
    var description by remember { mutableStateOf(initialProduct?.description.orEmpty()) }
    var priceText by remember {
        mutableStateOf(if (initialProduct != null) initialProduct.price.toString() else "180")
    }
    var isOnSale by remember { mutableStateOf(initialProduct?.isOnSale ?: false) }
    var salePercentage by remember {
        mutableFloatStateOf((initialProduct?.salePercentage?.takeIf { it > 0 } ?: 20).toFloat())
    }
    var selectedCategoryId by remember {
        mutableStateOf(initialProduct?.categoryId ?: categories.firstOrNull()?.id ?: 1L)
    }
    var selectedBrandId by remember {
        mutableStateOf(initialProduct?.brandId ?: brands.firstOrNull()?.id)
    }
    var imageSource by remember {
        mutableStateOf(initialProduct?.imageSource ?: "drawable:img_clothing_couture")
    }
    var aspectRatio by remember { mutableFloatStateOf(initialProduct?.aspectRatio ?: 0.75f) }
    var tagsCsv by remember { mutableStateOf(initialProduct?.tagsCsv ?: "Runway,New Drop") }
    var isFeatured by remember { mutableStateOf(initialProduct?.isFeatured ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.copyPickerUriToInternalMedia(context, uri)?.let { saved ->
                    imageSource = saved
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (initialProduct == null) "Add Showcase Piece" else "Edit Showcase Piece",
                style = MaterialTheme.typography.headlineSmall
            )

            // Image preview + Photo Picker
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AtelierMediaImage(
                    imageSource = imageSource,
                    contentDescription = title,
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("product_pick_photo_button")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick From Gallery")
                    }
                    Text(
                        text = "Or select a studio look below:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CuratedMediaPresets.productGalleryOptions) { (src, label) ->
                    val selected = imageSource == src
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { imageSource = src }
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AtelierMediaImage(
                                imageSource = src,
                                contentDescription = label,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Piece Title") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_title_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Editorial Description") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text("Base Price (USD)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_price_input")
            )

            // Sale controls
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Put On Sale", style = MaterialTheme.typography.titleMedium)
                            val parsedPrice = priceText.toDoubleOrNull() ?: 0.0
                            val pct = salePercentage.roundToInt()
                            val salePrice = parsedPrice * (1.0 - pct / 100.0)
                            Text(
                                text = if (isOnSale) "Sale Price: ${formatUsd(salePrice)} (-$pct%)" else "Regular retail price",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Switch(
                            checked = isOnSale,
                            onCheckedChange = { isOnSale = it },
                            modifier = Modifier.testTag("product_sale_switch")
                        )
                    }
                    if (isOnSale) {
                        Slider(
                            value = salePercentage,
                            onValueChange = { salePercentage = it },
                            valueRange = 5f..80f,
                            steps = 14
                        )
                    }
                }
            }

            // Category picker
            Text("Category", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { selectedCategoryId = cat.id },
                        label = { Text(cat.name) }
                    )
                }
            }

            // Designer / Brand picker
            Text("Designer or Brand", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedBrandId == null,
                    onClick = { selectedBrandId = null },
                    label = { Text("Independent") }
                )
                brands.forEach { brand ->
                    FilterChip(
                        selected = selectedBrandId == brand.id,
                        onClick = { selectedBrandId = brand.id },
                        label = { Text(brand.name) }
                    )
                }
            }

            // Pin Aspect Ratio for Pinterest Masonry
            Text("Pinterest Card Proportion", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.68f to "Tall Pin", 0.78f to "Portrait", 1.0f to "Square").forEach { (ratio, label) ->
                    FilterChip(
                        selected = kotlin.math.abs(aspectRatio - ratio) < 0.04f,
                        onClick = { aspectRatio = ratio },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = tagsCsv,
                onValueChange = { tagsCsv = it },
                label = { Text("Style Tags (comma separated)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Feature in Editorial Edit", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = isFeatured, onCheckedChange = { isFeatured = it })
            }

            if (!validationError.isNullOrBlank()) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val parsedPrice = priceText.toDoubleOrNull()
                    if (title.isBlank()) {
                        validationError = "Enter a piece title."
                        return@Button
                    }
                    if (parsedPrice == null || parsedPrice <= 0.0) {
                        validationError = "Enter a valid price greater than 0."
                        return@Button
                    }
                    onSave(
                        ProductEntity(
                            id = initialProduct?.id ?: 0L,
                            title = title.trim(),
                            description = description.trim().ifBlank { "Curated studio piece." },
                            price = parsedPrice,
                            isOnSale = isOnSale,
                            salePercentage = if (isOnSale) salePercentage.roundToInt() else 0,
                            categoryId = selectedCategoryId,
                            brandId = selectedBrandId,
                            imageSource = imageSource,
                            aspectRatio = aspectRatio,
                            tagsCsv = tagsCsv.trim(),
                            isFeatured = isFeatured,
                            isSaved = initialProduct?.isSaved ?: false,
                            createdAt = initialProduct?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_product_button")
            ) {
                Text(if (initialProduct == null) "Publish Piece" else "Save Changes")
            }
        }
    }
}

@Composable
fun CategoryEditorDialog(
    initialCategory: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit
) {
    var name by remember { mutableStateOf(initialCategory?.name.orEmpty()) }
    var subtitle by remember { mutableStateOf(initialCategory?.subtitle.orEmpty()) }
    var iconKey by remember { mutableStateOf(initialCategory?.iconKey ?: "SPARKLE") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initialCategory == null) "New Category" else "Edit Category",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_name_input")
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle / Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!error.isNullOrBlank()) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                error = "Category name is required."
                                return@Button
                            }
                            onSave(
                                CategoryEntity(
                                    id = initialCategory?.id ?: 0L,
                                    name = name.trim(),
                                    subtitle = subtitle.trim(),
                                    iconKey = iconKey,
                                    sortOrder = initialCategory?.sortOrder ?: 99,
                                    createdAt = initialCategory?.createdAt ?: System.currentTimeMillis()
                                )
                            )
                        },
                        modifier = Modifier.testTag("save_category_button")
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

@Composable
fun BrandEditorDialog(
    initialBrand: BrandEntity?,
    onDismiss: () -> Unit,
    onSave: (BrandEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(initialBrand?.name.orEmpty()) }
    var entityType by remember { mutableStateOf(initialBrand?.entityType ?: "DESIGNER") }
    var specialty by remember { mutableStateOf(initialBrand?.specialty.orEmpty()) }
    var originCity by remember { mutableStateOf(initialBrand?.originCity.orEmpty()) }
    var bio by remember { mutableStateOf(initialBrand?.bio.orEmpty()) }
    var avatarSource by remember {
        mutableStateOf(initialBrand?.avatarSource ?: "drawable:img_clothing_couture")
    }
    var isVerified by remember { mutableStateOf(initialBrand?.isVerified ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.copyPickerUriToInternalMedia(context, uri)?.let { saved ->
                    avatarSource = saved
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (initialBrand == null) "Add Designer or Brand" else "Edit Designer / Brand",
                    style = MaterialTheme.typography.titleLarge
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("DESIGNER", "BRAND").forEach { type ->
                        FilterChip(
                            selected = entityType == type,
                            onClick = { entityType = type },
                            label = { Text(type) }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AtelierMediaImage(
                        imageSource = avatarSource,
                        contentDescription = name,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Photo")
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Designer / Brand Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("brand_name_input")
                )
                OutlinedTextField(
                    value = specialty,
                    onValueChange = { specialty = it },
                    label = { Text("Specialty (e.g. Sculptural Footwear)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = originCity,
                    onValueChange = { originCity = it },
                    label = { Text("Atelier City (e.g. Paris, Seoul)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Editorial Bio") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Verified Atelier Badge", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isVerified, onCheckedChange = { isVerified = it })
                }

                if (!error.isNullOrBlank()) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                error = "Name is required."
                                return@Button
                            }
                            onSave(
                                BrandEntity(
                                    id = initialBrand?.id ?: 0L,
                                    name = name.trim(),
                                    entityType = entityType,
                                    specialty = specialty.trim(),
                                    originCity = originCity.trim(),
                                    bio = bio.trim(),
                                    avatarSource = avatarSource,
                                    isVerified = isVerified,
                                    createdAt = initialBrand?.createdAt ?: System.currentTimeMillis()
                                )
                            )
                        },
                        modifier = Modifier.testTag("save_brand_button")
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

@Composable
fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (current: String, next: String, confirm: String, hint: String) -> Unit
) {
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Update Owner Password", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it },
                    label = { Text("Current Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = next,
                    onValueChange = { next = it },
                    label = { Text("New Password (min 6 chars)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = { Text("Confirm New Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it },
                    label = { Text("Updated Hint (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = { onConfirm(current, next, confirm, hint) },
                        modifier = Modifier.testTag("confirm_change_password_button")
                    ) {
                        Text("Update")
                    }
                }
            }
        }
    }
}
