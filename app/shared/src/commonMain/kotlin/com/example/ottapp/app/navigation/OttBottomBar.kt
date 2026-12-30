package com.example.ottapp.app.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ottapp.designsystem.token.OttColors
import org.jetbrains.compose.resources.stringResource
import ottapp.app.shared.generated.resources.Res
import ottapp.app.shared.generated.resources.nav_downloads
import ottapp.app.shared.generated.resources.nav_home
import ottapp.app.shared.generated.resources.nav_profile
import ottapp.app.shared.generated.resources.nav_watchlist

private data class BottomTab(
    val route: String,
    val labelRes: org.jetbrains.compose.resources.StringResource,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
fun OttBottomBar(
    currentRoute: String?,
    onTabSelected: (String) -> Unit,
) {
    val tabs = listOf(
        BottomTab(
            route = AppRoute.HOME,
            labelRes = Res.string.nav_home,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
        ),
        BottomTab(
            route = AppRoute.DOWNLOADS,
            labelRes = Res.string.nav_downloads,
            selectedIcon = Icons.Filled.Download,
            unselectedIcon = Icons.Outlined.Download,
        ),
        BottomTab(
            route = AppRoute.WATCHLIST,
            labelRes = Res.string.nav_watchlist,
            selectedIcon = Icons.Filled.Bookmark,
            unselectedIcon = Icons.Outlined.BookmarkBorder,
        ),
        BottomTab(
            route = AppRoute.PROFILE,
            labelRes = Res.string.nav_profile,
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person,
        ),
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp),
            color = OttColors.OnSurfaceMuted.copy(alpha = 0.18f),
            thickness = 1.dp,
        )
        NavigationBar(
            containerColor = OttColors.Surface,
            contentColor = OttColors.OnBackground,
            tonalElevation = 0.dp,
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onTabSelected(tab.route) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes),
                        )
                    },
                    label = {
                        Text(text = stringResource(tab.labelRes))
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OttColors.Accent,
                        selectedTextColor = OttColors.Accent,
                        unselectedIconColor = OttColors.OnSurfaceMuted,
                        unselectedTextColor = OttColors.OnSurfaceMuted,
                        indicatorColor = OttColors.Accent.copy(alpha = 0.18f),
                    ),
                )
            }
        }
    }
}
