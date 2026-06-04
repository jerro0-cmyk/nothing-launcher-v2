// app/src/main/java/com/nothing/launcher/viewmodel/HomeViewModelFactory.kt
package com.nothing.launcher.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nothing.launcher.data.HomeScreenDao
import com.nothing.launcher.utils.AppLoader
import com.nothing.launcher.utils.LauncherPrefs

/**
 * Factory that satisfies [HomeViewModel]'s constructor dependencies.
 *
 * Usage (in Fragment or Activity):
 * ```
 * private val viewModel: HomeViewModel by viewModels {
 *     val app = requireActivity().application as NothingLauncherApp
 *     HomeViewModelFactory(
 *         app.database.homeScreenDao(),
 *         app.appLoader,
 *         app.prefs
 *     )
 * }
 * ```
 */
class HomeViewModelFactory(
    private val dao:    HomeScreenDao,
    private val loader: AppLoader,
    private val prefs:  LauncherPrefs
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            "HomeViewModelFactory can only create HomeViewModel, got ${modelClass.simpleName}"
        }
        return HomeViewModel(dao, loader, prefs) as T
    }
}
