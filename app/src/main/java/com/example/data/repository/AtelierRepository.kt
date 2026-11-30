package com.example.data.repository

import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed interface AuthResult {
    data object Success : AuthResult
    data class Failed(val remainingAttempts: Int) : AuthResult
    data class LockedOut(val secondsRemaining: Int) : AuthResult
    data object NotConfigured : AuthResult
}

class AtelierRepository(private val dao: AtelierDao) {
    val siteConfig: Flow<SiteConfigEntity> = dao.observeSiteConfig().map { it ?: SiteConfigEntity() }
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val brands: Flow<List<BrandEntity>> = dao.observeBrands()
    val products: Flow<List<ProductEntity>> = dao.observeProducts()
    val hasAdminPasscode: Flow<Boolean> = dao.observeAdminAuth().map { it != null }
    val adminHint: Flow<String> = dao.observeAdminAuth().map { it?.hint.orEmpty() }

    suspend fun ensureSeeded() {
        if (dao.getSiteConfig() == null) {
            dao.upsertSiteConfig(SiteConfigEntity())
        }
        if (dao.getCategoryCount() == 0) {
            val clothingId = dao.insertCategory(
                CategoryEntity(
                    name = "Clothing",
                    subtitle = "Tailored silks, trench silhouettes & drape couture",
                    iconKey = "CLOTHING",
                    sortOrder = 1
                )
            )
            val footwearId = dao.insertCategory(
                CategoryEntity(
                    name = "Footwear",
                    subtitle = "Sculptural chrome heels, satin mules & runway boots",
                    iconKey = "FOOTWEAR",
                    sortOrder = 2
                )
            )
            val jewelryId = dao.insertCategory(
                CategoryEntity(
                    name = "Jewelry",
                    subtitle = "Baroque pearls, 18k gold hoops & stacked crystal rings",
                    iconKey = "JEWELRY",
                    sortOrder = 3
                )
            )
            val cosmeticsId = dao.insertCategory(
                CategoryEntity(
                    name = "Cosmetics",
                    subtitle = "Luminous skin serums, rosewood gloss & glass glow",
                    iconKey = "COSMETICS",
                    sortOrder = 4
                )
            )
            val hairId = dao.insertCategory(
                CategoryEntity(
                    name = "Hair Accessories",
                    subtitle = "Pearl acetate claws, silk bows & metallic pins",
                    iconKey = "HAIR",
                    sortOrder = 5
                )
            )

            val maisonAuraId = dao.insertBrand(
                BrandEntity(
                    name = "Maison Aura",
                    entityType = "BRAND",
                    specialty = "Quiet Luxury Tailoring",
                    originCity = "Paris",
                    bio = "Architectural trench silhouettes and liquid champagne silk essentials crafted for the new wave.",
                    avatarSource = "drawable:img_clothing_couture",
                    isVerified = true
                )
            )
            val soraVanceId = dao.insertBrand(
                BrandEntity(
                    name = "Sora Vance",
                    entityType = "DESIGNER",
                    specialty = "Avant-Garde Footwear",
                    originCity = "Seoul",
                    bio = "Chrome-dipped architectural heels and weightless satin platforms blending Y2K edge with gallery poise.",
                    avatarSource = "drawable:img_footwear_heels",
                    isVerified = true
                )
            )
            val kromaMilanoId = dao.insertBrand(
                BrandEntity(
                    name = "Kroma Milano",
                    entityType = "BRAND",
                    specialty = "Sculptural Fine Jewelry",
                    originCity = "Milan",
                    bio = "Organic baroque pearls set in hammered 18k gold hoops and razor-thin crystal stacking bands.",
                    avatarSource = "drawable:img_jewelry_pearls",
                    isVerified = true
                )
            )
            val lumieresId = dao.insertBrand(
                BrandEntity(
                    name = "Lumières Beauty",
                    entityType = "BRAND",
                    specialty = "Glass-Skin Cosmetics",
                    originCity = "Tokyo",
                    bio = "Botanical glow elixirs and weightless peptide lip oils packaged in frosted studio glass.",
                    avatarSource = "drawable:img_cosmetics_hair",
                    isVerified = true
                )
            )
            val vesperaId = dao.insertBrand(
                BrandEntity(
                    name = "Vespera Studio",
                    entityType = "DESIGNER",
                    specialty = "Heirloom Hair Art",
                    originCity = "London",
                    bio = "Hand-inlaid freshwater pearl tortoiseshell clips and sculptural hair pins for effortless updo drama.",
                    avatarSource = "drawable:img_cosmetics_hair",
                    isVerified = true
                )
            )

            val now = System.currentTimeMillis()
            val sampleProducts = listOf(
                ProductEntity(
                    title = "Champagne Silk Trench & Draped Midi",
                    description = "Double-faced silk twill cropped trench paired with an asymmetrical bias-cut drape skirt. Designed for gallery openings and golden-hour street style.",
                    price = 420.0,
                    isOnSale = true,
                    salePercentage = 20,
                    categoryId = clothingId,
                    brandId = maisonAuraId,
                    imageSource = "drawable:img_clothing_couture",
                    aspectRatio = 0.70f,
                    tagsCsv = "Runway,Quiet Luxury,Silk",
                    isFeatured = true,
                    createdAt = now - 1000L
                ),
                ProductEntity(
                    title = "Liquid Chrome Satin Platform Mule",
                    description = "Mirror-finish sculptural chrome block heel topped with a crossover ivory duchesse satin band. Cushioned memory footbed for all-night movement.",
                    price = 295.0,
                    isOnSale = true,
                    salePercentage = 25,
                    categoryId = footwearId,
                    brandId = soraVanceId,
                    imageSource = "drawable:img_footwear_heels",
                    aspectRatio = 0.78f,
                    tagsCsv = "Y2K Chrome,Drop 04,Evening",
                    isFeatured = true,
                    createdAt = now - 2000L
                ),
                ProductEntity(
                    title = "Baroque Pearl Hammered Gold Hoops",
                    description = "Hand-forged 18k gold-vermeil hoops suspending organic freshwater baroque pearls with natural iridescent luster.",
                    price = 185.0,
                    isOnSale = false,
                    salePercentage = 0,
                    categoryId = jewelryId,
                    brandId = kromaMilanoId,
                    imageSource = "drawable:img_jewelry_pearls",
                    aspectRatio = 0.96f,
                    tagsCsv = "18k Vermeil,Pearl,Editorial",
                    isFeatured = true,
                    createdAt = now - 3000L
                ),
                ProductEntity(
                    title = "Rosewood Peptide Lip Gloss & Aurora Serum",
                    description = "Mirror-shine rosewood peptide lip lacquer paired with golden illuminating niacinamide glow drops for dewy editorial skin.",
                    price = 94.0,
                    isOnSale = true,
                    salePercentage = 15,
                    categoryId = cosmeticsId,
                    brandId = lumieresId,
                    imageSource = "drawable:img_cosmetics_hair",
                    aspectRatio = 0.74f,
                    tagsCsv = "Clean Girl,Glass Skin,Vegan",
                    isFeatured = true,
                    createdAt = now - 4000L
                ),
                ProductEntity(
                    title = "Tortoiseshell & Pearl Inlay Claw Clip",
                    description = "Bio-acetate tortoiseshell hair claw hand-set with graduated freshwater cabochon pearls and a high-tension gold spring.",
                    price = 68.0,
                    isOnSale = false,
                    salePercentage = 0,
                    categoryId = hairId,
                    brandId = vesperaId,
                    imageSource = "drawable:img_cosmetics_hair",
                    aspectRatio = 0.88f,
                    tagsCsv = "Hair Couture,Acetate,Limited",
                    isFeatured = false,
                    createdAt = now - 5000L
                ),
                ProductEntity(
                    title = "Pavé Crystal & Gold Stacking Ring Set",
                    description = "Seven-band architectural stacking ring set alternating micro-pavé white topaz and mirror-polished 18k gold.",
                    price = 210.0,
                    isOnSale = true,
                    salePercentage = 30,
                    categoryId = jewelryId,
                    brandId = kromaMilanoId,
                    imageSource = "drawable:img_jewelry_pearls",
                    aspectRatio = 0.76f,
                    tagsCsv = "Stackable,Gift Edit,Sale",
                    isFeatured = false,
                    createdAt = now - 6000L
                ),
                ProductEntity(
                    title = "Travertine Studio Tailored Overshirt",
                    description = "Relaxed boxy atelier jacket with horn buttons and crisp storm flaps crafted from breathable silk-linen gabardine.",
                    price = 340.0,
                    isOnSale = false,
                    salePercentage = 0,
                    categoryId = clothingId,
                    brandId = maisonAuraId,
                    imageSource = "drawable:img_clothing_couture",
                    aspectRatio = 0.84f,
                    tagsCsv = "Capsule,Minimal,Unisex",
                    isFeatured = false,
                    createdAt = now - 7000L
                ),
                ProductEntity(
                    title = "Sculptural Mirror Heel Slip-On",
                    description = "Architectural open-toe slip-on with reflective liquid-metal platform and butter-soft champagne lining.",
                    price = 260.0,
                    isOnSale = true,
                    salePercentage = 35,
                    categoryId = footwearId,
                    brandId = soraVanceId,
                    imageSource = "drawable:img_footwear_heels",
                    aspectRatio = 0.72f,
                    tagsCsv = "Flash Drop,Runway,Chrome",
                    isFeatured = false,
                    createdAt = now - 8000L
                )
            )
            sampleProducts.forEach { dao.insertProduct(it) }
        }
    }

    // Public / Visitor Action
    suspend fun toggleSaveProduct(productId: Long, saved: Boolean) {
        dao.setProductSaved(productId, saved)
    }

    // Admin Auth
    suspend fun claimAdminPassword(password: String, hint: String): Boolean {
        if (password.length < 6) return false
        val hashed = PasswordHasher.hashPassword(password)
        dao.upsertAdminAuth(
            AdminAuthEntity(
                id = 1,
                passwordHashBase64 = hashed.hashBase64,
                saltBase64 = hashed.saltBase64,
                hint = hint.trim(),
                failedAttempts = 0,
                lockedUntilEpochMs = 0L,
                updatedAt = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun verifyAdminPassword(password: String): AuthResult {
        val current = dao.getAdminAuth() ?: return AuthResult.NotConfigured
        val now = System.currentTimeMillis()
        if (current.lockedUntilEpochMs > now) {
            val secs = ((current.lockedUntilEpochMs - now) / 1000L).toInt().coerceAtLeast(1)
            return AuthResult.LockedOut(secs)
        }
        val ok = PasswordHasher.verifyPassword(password, current.passwordHashBase64, current.saltBase64)
        return if (ok) {
            dao.upsertAdminAuth(current.copy(failedAttempts = 0, lockedUntilEpochMs = 0L))
            AuthResult.Success
        } else {
            val attempts = current.failedAttempts + 1
            val lockUntil = if (attempts >= 5) now + 30_000L else 0L
            val nextAttempts = if (attempts >= 5) 0 else attempts
            dao.upsertAdminAuth(current.copy(failedAttempts = nextAttempts, lockedUntilEpochMs = lockUntil))
            if (lockUntil > now) {
                AuthResult.LockedOut(30)
            } else {
                AuthResult.Failed(5 - attempts)
            }
        }
    }

    suspend fun updateAdminPassword(currentPassword: String, newPassword: String, newHint: String): Boolean {
        if (newPassword.length < 6) return false
        if (verifyAdminPassword(currentPassword) !is AuthResult.Success) return false
        return claimAdminPassword(newPassword, newHint)
    }

    // Admin Storefront Customization
    suspend fun saveSiteConfig(config: SiteConfigEntity) {
        dao.upsertSiteConfig(config.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    // Admin Category Management
    suspend fun saveCategory(category: CategoryEntity): Long {
        return if (category.id == 0L) {
            dao.insertCategory(category)
        } else {
            dao.updateCategory(category)
            category.id
        }
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        dao.deleteCategory(category)
    }

    // Admin Brands & Designers Management
    suspend fun saveBrand(brand: BrandEntity): Long {
        return if (brand.id == 0L) {
            dao.insertBrand(brand)
        } else {
            dao.updateBrand(brand)
            brand.id
        }
    }

    suspend fun deleteBrand(brand: BrandEntity) {
        dao.deleteBrand(brand)
    }

    // Admin Products & Sales Management
    suspend fun saveProduct(product: ProductEntity): Long {
        return if (product.id == 0L) {
            dao.insertProduct(product)
        } else {
            dao.updateProduct(product)
            product.id
        }
    }

    suspend fun deleteProduct(product: ProductEntity) {
        dao.deleteProduct(product)
    }

    suspend fun applyBulkSale(categoryId: Long?, onSale: Boolean, percentage: Int) {
        val safePct = percentage.coerceIn(0, 90)
        if (categoryId == null) {
            dao.applyBulkSaleAll(onSale && safePct > 0, if (onSale) safePct else 0)
        } else {
            dao.applyBulkSaleByCategory(categoryId, onSale && safePct > 0, if (onSale) safePct else 0)
        }
    }
}
