package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "site_config")
data class SiteConfigEntity(
    @PrimaryKey val id: Int = 1,
    val brandName: String = "AURA ATELIER",
    val tagline: String = "CURATED COUTURE • GEN NEXT",
    val announcementText: String = "PRIVATE SEASON DROP • UP TO 35% OFF SELECTED ARCHIVES",
    val showAnnouncement: Boolean = true,
    val showHeroBanner: Boolean = true,
    val heroTitle: String = "The Sculptural Edit",
    val heroSubtitle: String = "Silk tailoring, chrome platforms, baroque pearls & luminous beauty.",
    val heroCtaLabel: String = "Shop Flash Drops",
    val logoSource: String = "preset:monogram_gold",
    val themePresetId: String = "OBSIDIAN_SILK",
    val darkModePreference: String = "DARK", // SYSTEM, DARK, LIGHT
    val customAccentHex: String = "", // empty = use theme preset accent
    val fontStyleId: String = "EDITORIAL_SERIF",
    val cardCornerStyle: String = "EDITORIAL_SOFT", // SHARP, EDITORIAL_SOFT, PILL
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val subtitle: String = "",
    val iconKey: String = "SPARKLE", // CLOTHING, FOOTWEAR, JEWELRY, COSMETICS, HAIR, SPARKLE
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "brands")
data class BrandEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val entityType: String = "DESIGNER", // DESIGNER or BRAND
    val specialty: String = "",
    val originCity: String = "",
    val bio: String = "",
    val avatarSource: String = "drawable:img_clothing_couture",
    val isVerified: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val price: Double,
    val isOnSale: Boolean = false,
    val salePercentage: Int = 0,
    val categoryId: Long,
    val brandId: Long? = null,
    val imageSource: String,
    val aspectRatio: Float = 0.75f,
    val tagsCsv: String = "",
    val isFeatured: Boolean = false,
    val isSaved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val effectivePrice: Double
        get() = if (isOnSale && salePercentage in 1..95) {
            price * (1.0 - salePercentage / 100.0)
        } else {
            price
        }
}

@Entity(tableName = "admin_auth")
data class AdminAuthEntity(
    @PrimaryKey val id: Int = 1,
    val passwordHashBase64: String,
    val saltBase64: String,
    val hint: String = "",
    val failedAttempts: Int = 0,
    val lockedUntilEpochMs: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)
