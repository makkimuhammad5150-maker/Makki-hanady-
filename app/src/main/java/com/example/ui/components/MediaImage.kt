package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import java.io.File

object CuratedMediaPresets {
    val productGalleryOptions: List<Pair<String, String>> = listOf(
        "drawable:img_clothing_couture" to "Couture Silk Trench",
        "drawable:img_footwear_heels" to "Chrome Satin Mules",
        "drawable:img_jewelry_pearls" to "Baroque Pearl & Gold",
        "drawable:img_cosmetics_hair" to "Cosmetics & Pearl Clip"
    )

    val logoPresets: List<Pair<String, String>> = listOf(
        "preset:monogram_gold" to "Atelier Crest",
        "preset:diamond" to "Diamond Cut",
        "preset:crown" to "Couture Crown",
        "preset:spark" to "Runway Star",
        "preset:lotus" to "Botanical Silk"
    )
}

fun resolveDrawableRes(source: String): Int? = when (source) {
    "drawable:img_clothing_couture" -> R.drawable.img_clothing_couture
    "drawable:img_footwear_heels" -> R.drawable.img_footwear_heels
    "drawable:img_jewelry_pearls" -> R.drawable.img_jewelry_pearls
    "drawable:img_cosmetics_hair" -> R.drawable.img_cosmetics_hair
    "drawable:ic_launcher_art" -> R.drawable.ic_launcher_art
    else -> null
}

@Composable
fun AtelierMediaImage(
    imageSource: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val drawableRes = resolveDrawableRes(imageSource)
    when {
        drawableRes != null -> {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        imageSource.startsWith("file:") -> {
            val path = imageSource.removePrefix("file:")
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(path))
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        else -> {
            Image(
                painter = painterResource(id = R.drawable.img_clothing_couture),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
    }
}

@Composable
fun BrandLogoBadge(
    logoSource: String,
    contentDescription: String?,
    size: Dp = 40.dp,
    shape: Shape = CircleShape
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val surface = MaterialTheme.colorScheme.surfaceVariant

    if (logoSource.startsWith("file:") || logoSource.startsWith("drawable:")) {
        AtelierMediaImage(
            imageSource = logoSource,
            contentDescription = contentDescription,
            modifier = Modifier
                .size(size)
                .clip(shape)
                .border(1.5.dp, primary.copy(alpha = 0.65f), shape)
        )
    } else if (logoSource == "preset:monogram_gold") {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_art),
            contentDescription = contentDescription,
            modifier = Modifier
                .size(size)
                .clip(shape)
                .border(1.5.dp, primary.copy(alpha = 0.7f), shape),
            contentScale = ContentScale.Crop
        )
    } else {
        val icon = when (logoSource) {
            "preset:diamond" -> Icons.Rounded.Diamond
            "preset:crown" -> Icons.Rounded.WorkspacePremium
            "preset:lotus" -> Icons.Rounded.Spa
            "preset:spark" -> Icons.Rounded.Flare
            else -> Icons.Rounded.AutoAwesome
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        listOf(primary.copy(alpha = 0.25f), secondary.copy(alpha = 0.22f), surface)
                    )
                )
                .border(1.2.dp, primary.copy(alpha = 0.75f), shape)
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = primary,
                modifier = Modifier.fillMaxSize(0.75f)
            )
        }
    }
}
