package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.motion.HorizonMotion
import com.example.ui.motion.LocalReducedMotion
import com.example.ui.motion.pressBounceClickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Class
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cast.CastConnectionState
import com.example.ui.i18n.HorizonStrings
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.navigation.AppRoute
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LogoutRed
import com.example.ui.theme.SidebarActiveEnd
import com.example.ui.theme.SidebarActiveStart
import com.example.ui.theme.SidebarInactiveText
import com.example.ui.theme.SidebarNavyBottom
import com.example.ui.theme.SidebarNavyTop

data class SidebarNavItem(
    val route: AppRoute,
    val labelSelector: (HorizonStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val HorizonSidebarItems = listOf(
    SidebarNavItem(AppRoute.CheckIn, { it.navCheckIn }, Icons.Rounded.Fingerprint, Icons.Outlined.Fingerprint, "nav_checkin"),
    SidebarNavItem(AppRoute.Meals, { it.navMeals }, Icons.Rounded.RestaurantMenu, Icons.Outlined.RestaurantMenu, "nav_meals"),
    SidebarNavItem(AppRoute.Students, { it.navStudents }, Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_students"),
    SidebarNavItem(AppRoute.Classes, { it.navClasses }, Icons.Rounded.Class, Icons.Outlined.Class, "nav_classes"),
    SidebarNavItem(AppRoute.History, { it.navHistory }, Icons.Rounded.History, Icons.Outlined.History, "nav_history"),
    SidebarNavItem(AppRoute.Statistics, { it.navStatistics }, Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_statistics"),
    SidebarNavItem(AppRoute.TvDisplay, { it.navTvDisplay }, Icons.Rounded.Tv, Icons.Outlined.Tv, "nav_tv"),
    SidebarNavItem(AppRoute.Settings, { it.navSettings }, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

@Composable
fun SchoolSidebar(
    currentRoute: AppRoute,
    schoolDisplayName: String,
    onNavigate: (AppRoute) -> Unit,
    onKioskToggle: () -> Unit,
    isKioskLocked: Boolean,
    castState: CastConnectionState = CastConnectionState(),
    onCastToTv: () -> Unit = { onNavigate(AppRoute.TvDisplay) },
    isAdminPinConfigured: Boolean = false,
    onOpenAdminPinDialog: () -> Unit = {},
    onSwitchSpace: (() -> Unit)? = null,
    directorName: String = "",
    directorPhotoUri: String = "",
    onOpenDirectorProfile: (() -> Unit)? = null,
    isDarkTheme: Boolean = false,
    onToggleTheme: ((useDark: Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    val resolvedSchoolName = schoolDisplayName.ifBlank { strings.appName }
    var directorMenuExpanded by rememberSaveable { mutableStateOf(false) }
    val isCastConnected = castState.connectedDevice != null

    Column(
        modifier = modifier
            .width(238.dp)
            .fillMaxHeight()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SidebarNavyTop, SidebarNavyBottom)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        val roleLabel = when (strings.languageCode.uppercase()) {
            "AR" -> "المدير"
            "EN" -> "Director"
            else -> "Directeur"
        }
        val resolvedDirectorSubtitle = directorName.trim()
            .takeIf { it.isNotBlank() && !it.equals(roleLabel, ignoreCase = true) }
            .orEmpty()

        Column(modifier = Modifier.weight(1f)) {
            // Director Profile Menu Card (starts directly at the top of the sidebar)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("director_profile_menu")
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { directorMenuExpanded = !directorMenuExpanded }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .then(
                                    if (onOpenDirectorProfile != null) {
                                        Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("sidebar_director_avatar_button")
                                            .clip(CircleShape)
                                            .clickable { onOpenDirectorProfile() }
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            DirectorAvatar(
                                photoUri = directorPhotoUri,
                                contentDescription = resolvedDirectorSubtitle.ifBlank { roleLabel },
                                size = 44.dp,
                                borderColor = Color.White,
                                borderWidth = 1.5.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = roleLabel,
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (resolvedDirectorSubtitle.isNotBlank()) {
                                Text(
                                    text = resolvedDirectorSubtitle,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = if (directorMenuExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = strings.directorMenuDesc,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = directorMenuExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .testTag("director_cast_tv_button")
                                    .clickable { onCastToTv() }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isCastConnected) AcceptedGreenMid.copy(alpha = 0.16f)
                                                else SidebarNavyBottom.copy(alpha = 0.14f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isCastConnected) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                                            contentDescription = strings.directorCastToTvButton,
                                            tint = if (isCastConnected) AcceptedGreenMid else SidebarNavyTop,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.directorCastToTvButton,
                                            color = SidebarNavyTop,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isCastConnected) strings.directorCastLiveStatus else strings.directorCastReadyStatus,
                                            color = if (isCastConnected) AcceptedGreenMid else Color(0xFF57534E),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .testTag("sidebar_admin_pin_button")
                                    .clickable { onOpenAdminPinDialog() }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isAdminPinConfigured) AcceptedGreenMid.copy(alpha = 0.16f)
                                                else GoldAccent.copy(alpha = 0.24f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Key,
                                            contentDescription = if (isAdminPinConfigured) {
                                                strings.adminPinModifyButton
                                            } else {
                                                strings.adminPinDefineButton
                                            },
                                            tint = if (isAdminPinConfigured) AcceptedGreenMid else SidebarNavyTop,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isAdminPinConfigured) {
                                                strings.adminPinModifyButton
                                            } else {
                                                strings.adminPinDefineButton
                                            },
                                            color = SidebarNavyTop,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isAdminPinConfigured) {
                                                strings.adminPinConfiguredSubtitle
                                            } else {
                                                strings.adminPinUnconfiguredSubtitle
                                            },
                                            color = if (isAdminPinConfigured) AcceptedGreenMid else Color(0xFFB45309),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Nav items
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val reducedMotion = LocalReducedMotion.current
                HorizonSidebarItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    val itemLabel = item.labelSelector(strings)
                    val contentTint by animateColorAsState(
                        targetValue = if (isSelected) Color.White else SidebarInactiveText,
                        animationSpec = HorizonMotion.microTween(),
                        label = "canteen_nav_tint_${item.testTag}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected && !reducedMotion) 1.10f else 1f,
                        animationSpec = HorizonMotion.quickSpring(),
                        label = "canteen_nav_icon_scale_${item.testTag}"
                    )
                    val pillModifier = if (isSelected) {
                        Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(14.dp), ambientColor = SidebarActiveStart)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(SidebarActiveStart, SidebarActiveEnd)
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                    }

                    Row(
                        modifier = pillModifier
                            .minimumInteractiveComponentSize()
                            .testTag(item.testTag)
                            .pressBounceClickable(pressedScale = 0.965f) { onNavigate(item.route) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = itemLabel,
                            tint = contentTint,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = itemLabel,
                            color = contentTint,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // School name placed directly after Settings button
                if (resolvedSchoolName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("canteen_sidebar_school_name"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = resolvedSchoolName,
                                tint = Color.White.copy(alpha = 0.90f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = resolvedSchoolName,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Theme (Light / Dark) segmented toggle
        if (onToggleTheme != null) {
            val lightLabel = when (strings.languageCode.uppercase()) {
                "AR" -> "فاتح"
                "EN" -> "Light"
                else -> "Clair"
            }
            val darkLabel = when (strings.languageCode.uppercase()) {
                "AR" -> "داكن"
                "EN" -> "Dark"
                else -> "Sombre"
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        false to (Icons.Rounded.LightMode to lightLabel),
                        true to (Icons.Rounded.DarkMode to darkLabel)
                    ).forEach { (optionDark, iconAndLabel) ->
                        val active = isDarkTheme == optionDark
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) Color.White else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleTheme(optionDark) }
                                .testTag(if (optionDark) "canteen_sidebar_theme_dark" else "canteen_sidebar_theme_light")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
                            ) {
                                Icon(
                                    imageVector = iconAndLabel.first,
                                    contentDescription = iconAndLabel.second,
                                    tint = if (active) SidebarNavyTop else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = iconAndLabel.second,
                                    color = if (active) SidebarNavyTop else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Switch workspace (Cantine / Absences Hub)
        if (onSwitchSpace != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .minimumInteractiveComponentSize()
                    .testTag("switch_space_button")
                    .pressBounceClickable(pressedScale = 0.96f) { onSwitchSpace() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Changer d'espace",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Changer d'espace",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // Bottom logout / Kiosk mode toggle
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.12f),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .minimumInteractiveComponentSize()
                .testTag("nav_logout_kiosk")
                .pressBounceClickable(pressedScale = 0.96f) { onKioskToggle() }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.PowerSettingsNew,
                    contentDescription = if (isKioskLocked) strings.unlockAdminDesc else strings.navLogout,
                    tint = LogoutRed,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isKioskLocked) strings.navAdminMode else strings.navLogout,
                    color = LogoutRed,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}
