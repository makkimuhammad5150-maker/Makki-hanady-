package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BrandEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SiteConfigEntity
import com.example.data.repository.AtelierRepository
import com.example.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FilterState(
    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val selectedBrandId: Long? = null,
    val onlyOnSale: Boolean = false
)

class AtelierViewModel(
    private val repository: AtelierRepository
) : ViewModel() {

    val siteConfig: StateFlow<SiteConfigEntity> = repository.siteConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SiteConfigEntity())

    val categories: StateFlow<List<CategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val brands: StateFlow<List<BrandEntity>> = repository.brands
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allProducts: StateFlow<List<ProductEntity>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val hasAdminPasscode: StateFlow<Boolean> = repository.hasAdminPasscode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val adminHint: StateFlow<String> = repository.adminHint
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "")

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        allProducts,
        brands,
        categories,
        _filterState
    ) { products, brandList, categoryList, filter ->
        val brandMap = brandList.associateBy { it.id }
        val categoryMap = categoryList.associateBy { it.id }
        val q = filter.searchQuery.trim().lowercase()
        products.filter { product ->
            val matchesCat = filter.selectedCategoryId == null || product.categoryId == filter.selectedCategoryId
            val matchesBrand = filter.selectedBrandId == null || product.brandId == filter.selectedBrandId
            val matchesSale = !filter.onlyOnSale || (product.isOnSale && product.salePercentage > 0)
            val matchesSearch = if (q.isEmpty()) {
                true
            } else {
                val brandName = product.brandId?.let { brandMap[it]?.name.orEmpty() }.orEmpty()
                val catName = categoryMap[product.categoryId]?.name.orEmpty()
                product.title.lowercase().contains(q) ||
                    product.description.lowercase().contains(q) ||
                    product.tagsCsv.lowercase().contains(q) ||
                    brandName.lowercase().contains(q) ||
                    catName.lowercase().contains(q)
            }
            matchesCat && matchesBrand && matchesSale && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val savedProducts: StateFlow<List<ProductEntity>> = allProducts
        .combine(MutableStateFlow(Unit)) { list, _ -> list.filter { it.isSaved } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    // Filter controls
    fun setSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(searchQuery = query)
    }

    fun selectCategory(categoryId: Long?) {
        _filterState.value = _filterState.value.copy(
            selectedCategoryId = if (_filterState.value.selectedCategoryId == categoryId) null else categoryId
        )
    }

    fun selectBrand(brandId: Long?) {
        _filterState.value = _filterState.value.copy(selectedBrandId = brandId)
    }

    fun toggleSaleFilter(onlyOnSale: Boolean? = null) {
        val next = onlyOnSale ?: !_filterState.value.onlyOnSale
        _filterState.value = _filterState.value.copy(onlyOnSale = next)
    }

    fun clearAllFilters() {
        _filterState.value = FilterState()
    }

    // Visitor Moodboard action
    fun toggleSavePin(product: ProductEntity) {
        viewModelScope.launch {
            repository.toggleSaveProduct(product.id, !product.isSaved)
        }
    }

    // Admin Auth actions
    fun clearAuthError() {
        _authError.value = null
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun claimAdminPassword(password: String, confirm: String, hint: String, onSuccess: () -> Unit) {
        if (password.length < 6) {
            _authError.value = "Password must be at least 6 characters."
            return
        }
        if (password != confirm) {
            _authError.value = "Passwords do not match."
            return
        }
        viewModelScope.launch {
            val ok = repository.claimAdminPassword(password, hint)
            if (ok) {
                _authError.value = null
                _isAdminUnlocked.value = true
                _statusMessage.value = "Owner Studio claimed & unlocked."
                onSuccess()
            } else {
                _authError.value = "Unable to save password."
            }
        }
    }

    fun verifyAndUnlockAdmin(password: String, onSuccess: () -> Unit) {
        if (password.isBlank()) {
            _authError.value = "Enter your owner password."
            return
        }
        viewModelScope.launch {
            when (val res = repository.verifyAdminPassword(password)) {
                is AuthResult.Success -> {
                    _authError.value = null
                    _isAdminUnlocked.value = true
                    _statusMessage.value = "Owner Studio unlocked."
                    onSuccess()
                }
                is AuthResult.Failed -> {
                    _authError.value = "Incorrect password (${res.remainingAttempts} attempts left)."
                }
                is AuthResult.LockedOut -> {
                    _authError.value = "Too many attempts. Try again in ${res.secondsRemaining}s."
                }
                AuthResult.NotConfigured -> {
                    _authError.value = "Please set an owner password first."
                }
            }
        }
    }

    fun lockAdmin() {
        _isAdminUnlocked.value = false
        _statusMessage.value = "Studio locked. Visitor read-only mode active."
    }

    fun updateAdminPassword(current: String, next: String, confirm: String, hint: String) {
        if (!_isAdminUnlocked.value) return
        if (next.length < 6) {
            _statusMessage.value = "New password must be at least 6 characters."
            return
        }
        if (next != confirm) {
            _statusMessage.value = "New passwords do not match."
            return
        }
        viewModelScope.launch {
            val ok = repository.updateAdminPassword(current, next, hint)
            _statusMessage.value = if (ok) {
                "Owner password updated securely."
            } else {
                "Current password was incorrect."
            }
        }
    }

    // Admin Storefront Customization
    fun updateSiteConfig(transform: (SiteConfigEntity) -> SiteConfigEntity) {
        if (!_isAdminUnlocked.value) return
        viewModelScope.launch {
            val updated = transform(siteConfig.value)
            repository.saveSiteConfig(updated)
        }
    }

    // Admin Categories
    fun saveCategory(category: CategoryEntity) {
        if (!_isAdminUnlocked.value) return
        viewModelScope.launch {
            repository.saveCategory(category)
            _statusMessage.value = "Saved category \"${category.name}\"."
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        if (!_isAdminUnlocked.value) return
        viewModelScope.launch {
            repository.deleteCategory(category)
            if (_filterState.value.selectedCategoryId == category.id) {
                _filterState.value = _filterState.value.copy(selectedCategoryId = null)
            }
            _statusMessage.value = "Removed category \"${category.name}\"."
        }
    }

    // Admin Designers & Brands
    fun saveBrand(brand: BrandEntity) {
        if (!_isAdminUnlocked.value) return
        viewModelScope.launch {
            repository.saveBrand(brand)
            _statusMessage.value = "Saved ${brand.entityType.lowercase()} \"${brand.name}\"."
        }
    }

    fun deleteBrand(brand: BrandEntity) {
        if (!_isAdminUnlocked.value) return
        viewModelScope.launch {
            repository.deleteBrand(brand)
            if (_filterState.value.selectedBrandId == brand.id) {
                _filterState.value = _filterState.value.copy(selectedBrandId = null)
            }
            _statusMessage.value = "Removed \"${brand.name}\"."
        }
    }

    // Admin Products & Sales
    fun saveProduct(product: ProductEntity) {
        if (!_isAdminUnlocked.value) return
        viewModelScope.launch {
            repository.saveProduct(product)
            _statusMessage.value = "Saved piece \"${product.title}\"."
        }
    }

    fun deleteProduct(product: ProductEntity) {
        if (!_isAdminUnlocked.value) return
        viewModelScope.launch {
            repository.deleteProduct(product)
            _statusMessage.value = "Deleted \"${product.title}\"."
        }
    }

    fun applyBulkSale(categoryId: Long?, onSale: Boolean, percentage: Int) {
        if (!_isAdminUnlocked.value) return
        viewModelScope.launch {
            repository.applyBulkSale(categoryId, onSale, percentage)
            _statusMessage.value = if (onSale && percentage > 0) {
                "Applied $percentage% flash sale!"
            } else {
                "Cleared sale pricing."
            }
        }
    }

    class Factory(private val repository: AtelierRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AtelierViewModel(repository) as T
        }
    }
}
