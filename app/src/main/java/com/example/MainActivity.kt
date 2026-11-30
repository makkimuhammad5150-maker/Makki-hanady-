package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AtelierDatabase
import com.example.data.local.ProductEntity
import com.example.data.repository.AtelierRepository
import com.example.ui.components.AdminAuthDialog
import com.example.ui.components.ProductDetailSheet
import com.example.ui.screens.AdminStudioScreen
import com.example.ui.screens.DesignersBrandsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.SavedBoardScreen
import com.example.ui.theme.AuraAtelierTheme
import com.example.ui.viewmodel.AtelierViewModel

object Routes {
    const val DISCOVER = "discover"
    const val ATELIERS = "ateliers"
    const val MOODBOARD = "moodboard"
    const val STUDIO = "studio"
}

private data class NavTabItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AuraAtelierApp()
        }
    }
}

@Composable
fun AuraAtelierApp() {
    val context = LocalContext.current
    val viewModel: AtelierViewModel = viewModel(
        factory = remember(context) {
            val db = AtelierDatabase.getInstance(context)
            AtelierViewModel.Factory(AtelierRepository(db.atelierDao()))
        }
    )

    val siteConfig by viewModel.siteConfig.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val brands by viewModel.brands.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val savedProducts by viewModel.savedProducts.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()
    val hasAdminPasscode by viewModel.hasAdminPasscode.collectAsStateWithLifecycle()
    val adminHint by viewModel.adminHint.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var selectedProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showAdminAuthDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Keep selectedProduct synced with live edits/saves
    val activeSelectedProduct = selectedProduct?.let { current ->
        allProducts.firstOrNull { it.id == current.id } ?: current
    }

    AuraAtelierTheme(
        themePresetId = siteConfig.themePresetId,
        darkModePreference = siteConfig.darkModePreference,
        customAccentHex = siteConfig.customAccentHex,
        fontStyleId = siteConfig.fontStyleId,
        cardCornerStyle = siteConfig.cardCornerStyle
    ) {
        val navItems = remember(isAdminUnlocked) {
            buildList {
                add(NavTabItem(Routes.DISCOVER, R.string.nav_discover, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_discover"))
                add(NavTabItem(Routes.ATELIERS, R.string.nav_brands, Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_ateliers"))
                add(NavTabItem(Routes.MOODBOARD, R.string.nav_saved, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_moodboard"))
                if (isAdminUnlocked) {
                    add(NavTabItem(Routes.STUDIO, R.string.nav_admin, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_studio"))
                }
            }
        }

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: Routes.DISCOVER

        val navigateToTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        // If admin locks studio while on Studio tab, return cleanly to Discover
        LaunchedEffect(isAdminUnlocked, currentRoute) {
            if (!isAdminUnlocked && currentRoute == Routes.STUDIO) {
                navigateToTab(Routes.DISCOVER)
            }
        }

        val openAdminGateOrStudio: () -> Unit = {
            if (isAdminUnlocked) {
                navigateToTab(Routes.STUDIO)
            } else {
                viewModel.clearAuthError()
                showAdminAuthDialog = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.DISCOVER
                        ) {
                            composable(Routes.DISCOVER) {
                                ExploreScreen(
                                    siteConfig = siteConfig,
                                    categories = categories,
                                    brands = brands,
                                    products = filteredProducts,
                                    filterState = filterState,
                                    isAdminUnlocked = isAdminUnlocked,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSelectBrand = viewModel::selectBrand,
                                    onToggleSaleOnly = viewModel::toggleSaleFilter,
                                    onClearFilters = viewModel::clearAllFilters,
                                    onProductClick = { selectedProduct = it },
                                    onToggleSave = viewModel::toggleSavePin,
                                    onOpenAdminGate = openAdminGateOrStudio,
                                    onNavigateToAteliers = { navigateToTab(Routes.ATELIERS) }
                                )
                            }

                            composable(Routes.ATELIERS) {
                                DesignersBrandsScreen(
                                    brands = brands,
                                    products = allProducts,
                                    onSelectBrand = { brandId ->
                                        viewModel.selectBrand(brandId)
                                        navigateToTab(Routes.DISCOVER)
                                    }
                                )
                            }

                            composable(Routes.MOODBOARD) {
                                SavedBoardScreen(
                                    savedProducts = savedProducts,
                                    brands = brands,
                                    categories = categories,
                                    isAdminUnlocked = isAdminUnlocked,
                                    onProductClick = { selectedProduct = it },
                                    onToggleSave = viewModel::toggleSavePin,
                                    onOpenAdminGate = openAdminGateOrStudio,
                                    onOpenAdminStudio = { navigateToTab(Routes.STUDIO) },
                                    onLockAdmin = { viewModel.lockAdmin() }
                                )
                            }

                            composable(Routes.STUDIO) {
                                if (isAdminUnlocked) {
                                    AdminStudioScreen(
                                        siteConfig = siteConfig,
                                        categories = categories,
                                        brands = brands,
                                        products = allProducts,
                                        onUpdateSiteConfig = viewModel::updateSiteConfig,
                                        onSaveCategory = viewModel::saveCategory,
                                        onDeleteCategory = viewModel::deleteCategory,
                                        onSaveBrand = viewModel::saveBrand,
                                        onDeleteBrand = viewModel::deleteBrand,
                                        onSaveProduct = viewModel::saveProduct,
                                        onDeleteProduct = viewModel::deleteProduct,
                                        onApplyBulkSale = viewModel::applyBulkSale,
                                        onUpdatePassword = viewModel::updateAdminPassword,
                                        onLockAdmin = {
                                            viewModel.lockAdmin()
                                            navigateToTab(Routes.DISCOVER)
                                        },
                                        onBackToShowcase = { navigateToTab(Routes.DISCOVER) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (activeSelectedProduct != null) {
            val product = activeSelectedProduct
            ProductDetailSheet(
                product = product,
                category = categories.firstOrNull { it.id == product.categoryId },
                brand = brands.firstOrNull { it.id == product.brandId },
                isAdminUnlocked = isAdminUnlocked,
                onDismiss = { selectedProduct = null },
                onToggleSave = { viewModel.toggleSavePin(product) },
                onFilterByBrand = { brandId ->
                    viewModel.selectBrand(brandId)
                    navigateToTab(Routes.DISCOVER)
                },
                onEditProductInAdmin = if (isAdminUnlocked) {
                    {
                        selectedProduct = null
                        navigateToTab(Routes.STUDIO)
                    }
                } else {
                    null
                }
            )
        }

        if (showAdminAuthDialog) {
            AdminAuthDialog(
                hasPasscodeConfigured = hasAdminPasscode,
                hint = adminHint,
                errorMessage = authError,
                onDismiss = {
                    viewModel.clearAuthError()
                    showAdminAuthDialog = false
                },
                onClaimPassword = { pass, confirm, hintText ->
                    viewModel.claimAdminPassword(pass, confirm, hintText) {
                        showAdminAuthDialog = false
                        navigateToTab(Routes.STUDIO)
                    }
                },
                onVerifyPassword = { pass ->
                    viewModel.verifyAndUnlockAdmin(pass) {
                        showAdminAuthDialog = false
                        navigateToTab(Routes.STUDIO)
                    }
                }
            )
        }
    }
}
