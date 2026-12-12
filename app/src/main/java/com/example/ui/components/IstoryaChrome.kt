package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.TempleBuddhist
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.OnSuccessContainerDeep
import com.example.ui.theme.SuccessContainerSoft
import com.example.ui.theme.SuccessGreen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.res.painterResource
import com.example.model.ArchivalToneMode

enum class IstoryaTab {
    EXPLORE,
    AR_CAMERA,
    MAP_ROUTES,
    HERITAGE_QUIZ
}

private val SepiaLithographColorMatrix = ColorMatrix(
    floatArrayOf(
        0.393f, 0.769f, 0.189f, 0f, 12f,
        0.349f, 0.686f, 0.168f, 0f, 6f,
        0.272f, 0.534f, 0.131f, 0f, -8f,
        0f, 0f, 0f, 1f, 0f
    )
)

@Composable
fun IstoryaAsyncImage(
    imageUrl: String = "",
    contentDescription: String?,
    modifier: Modifier = Modifier,
    @DrawableRes drawableResId: Int? = null,
    toneMode: ArchivalToneMode = ArchivalToneMode.PRESENT_DAY,
    contentScale: ContentScale = ContentScale.Crop
) {
    val resolvedResId = drawableResId ?: resolveBundledDrawableByUrl(imageUrl)
    val colorFilter = remember(toneMode) {
        when (toneMode) {
            ArchivalToneMode.SEPIA_LITHOGRAPH_1890 -> ColorFilter.colorMatrix(SepiaLithographColorMatrix)
            else -> null
        }
    }

    if (resolvedResId != null && resolvedResId != 0) {
        Image(
            painter = painterResource(id = resolvedResId),
            contentDescription = contentDescription,
            contentScale = contentScale,
            colorFilter = colorFilter,
            modifier = modifier
        )
    } else {
        val context = LocalContext.current
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            colorFilter = colorFilter,
            modifier = modifier,
            loading = {
                Image(
                    painter = painterResource(id = R.drawable.img_paoay_church),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            },
            error = {
                Image(
                    painter = painterResource(id = R.drawable.img_paoay_church),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    }
}

@DrawableRes
private fun resolveBundledDrawableByUrl(url: String): Int {
    return when {
        url.contains("CRuvDnIANG") -> R.drawable.img_cape_bojeador
        url.contains("Aj5iq6IXiU") -> R.drawable.img_bangui_windmills
        url.contains("BZ7PBdg_Y8") -> R.drawable.img_malacanang_north
        url.contains("C9Sa1A1m9y") -> R.drawable.img_la_paz_dunes
        else -> R.drawable.img_paoay_church
    }
}

@Composable
fun VettedTourismBadge(
    text: String = stringResource(R.string.vetted_tourism_office),
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SuccessContainerSoft,
        contentColor = OnSuccessContainerDeep,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = SuccessGreen,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = OnSuccessContainerDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun IstoryaBottomNavBar(
    activeTab: IstoryaTab,
    onSelectExplore: () -> Unit,
    onSelectArCamera: () -> Unit,
    onSelectMapRoutes: () -> Unit,
    onSelectQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Outer unclipped Box provides 16.dp of top overhang room so the 48.dp circular
    // amber AR Camera button and its drop shadow protrude cleanly above the top border.
    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        // White bar surface begins 16.dp below the top of the outer Box
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.navigationBarsPadding()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
                Spacer(modifier = Modifier.height(58.dp))
            }
        }

        // Foreground interactive tab row spanning the 16.dp overhang + 59.dp bar height (75.dp total)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp)
                .height(75.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            BottomNavTabItem(
                label = stringResource(R.string.nav_explore),
                selected = activeTab == IstoryaTab.EXPLORE,
                selectedIcon = Icons.Filled.Explore,
                unselectedIcon = Icons.Outlined.Explore,
                onClick = onSelectExplore,
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_explore")
            )

            // Elevated Circular Amber AR Camera Button (floats cleanly above the top divider)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(75.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = false),
                        role = Role.Tab,
                        onClick = onSelectArCamera
                    )
                    .padding(bottom = 8.dp)
                    .testTag("nav_ar_camera"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(elevation = 6.dp, shape = CircleShape)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                        .border(
                            BorderStroke(2.dp, MaterialTheme.colorScheme.surfaceContainer),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoCamera,
                        contentDescription = stringResource(R.string.nav_ar_camera),
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.nav_ar_camera),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activeTab == IstoryaTab.AR_CAMERA) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            BottomNavTabItem(
                label = stringResource(R.string.nav_map_routes),
                selected = activeTab == IstoryaTab.MAP_ROUTES,
                selectedIcon = Icons.Filled.Map,
                unselectedIcon = Icons.Outlined.Map,
                onClick = onSelectMapRoutes,
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_map_routes")
            )

            BottomNavTabItem(
                label = stringResource(R.string.nav_heritage_quiz),
                selected = activeTab == IstoryaTab.HERITAGE_QUIZ,
                selectedIcon = Icons.Filled.Quiz,
                unselectedIcon = Icons.Outlined.Quiz,
                onClick = onSelectQuiz,
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_heritage_quiz")
            )
        }
    }
}

@Composable
private fun BottomNavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .height(59.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(top = 8.dp, bottom = 8.dp, start = 2.dp, end = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IstoryaNavigationRail(
    activeTab: IstoryaTab,
    onSelectExplore: () -> Unit,
    onSelectArCamera: () -> Unit,
    onSelectMapRoutes: () -> Unit,
    onSelectQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier.statusBarsPadding().navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        header = {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary)
                    .clickable(onClick = onSelectArCamera)
                    .testTag("rail_ar_camera"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoCamera,
                    contentDescription = stringResource(R.string.nav_ar_camera),
                    tint = MaterialTheme.colorScheme.onSecondary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    ) {
        NavigationRailItem(
            selected = activeTab == IstoryaTab.EXPLORE,
            onClick = onSelectExplore,
            icon = {
                Icon(
                    imageVector = if (activeTab == IstoryaTab.EXPLORE) Icons.Filled.Explore else Icons.Outlined.Explore,
                    contentDescription = stringResource(R.string.nav_explore)
                )
            },
            label = { Text(stringResource(R.string.nav_explore)) }
        )
        NavigationRailItem(
            selected = activeTab == IstoryaTab.MAP_ROUTES,
            onClick = onSelectMapRoutes,
            icon = {
                Icon(
                    imageVector = if (activeTab == IstoryaTab.MAP_ROUTES) Icons.Filled.Map else Icons.Outlined.Map,
                    contentDescription = stringResource(R.string.nav_map_routes)
                )
            },
            label = { Text(stringResource(R.string.nav_map_routes)) }
        )
        NavigationRailItem(
            selected = activeTab == IstoryaTab.HERITAGE_QUIZ,
            onClick = onSelectQuiz,
            icon = {
                Icon(
                    imageVector = if (activeTab == IstoryaTab.HERITAGE_QUIZ) Icons.Filled.Quiz else Icons.Outlined.Quiz,
                    contentDescription = stringResource(R.string.nav_heritage_quiz)
                )
            },
            label = { Text(stringResource(R.string.nav_heritage_quiz)) }
        )
    }
}
