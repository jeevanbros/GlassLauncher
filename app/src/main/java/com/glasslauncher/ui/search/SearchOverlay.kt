package com.glasslauncher.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.R
import com.glasslauncher.data.model.SearchResult
import com.glasslauncher.ui.components.GlassSurface
import com.glasslauncher.ui.theme.GlassPalette

@Composable
fun SearchOverlay(
    query: String,
    results: List<SearchResult>,
    hasContactsPermission: Boolean,
    isLightWallpaper: Boolean,
    onQueryChange: (String) -> Unit,
    onResultClick: (SearchResult) -> Unit,
    onRequestContactsPermission: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val ink = if (isLightWallpaper) GlassPalette.DarkInk else GlassPalette.LightInk
    val inkMuted = if (isLightWallpaper) GlassPalette.DarkInkMuted else GlassPalette.LightInkMuted

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    GlassSurface(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(0.dp),
        isLightBackdrop = isLightWallpaper,
        alpha = 0.56f,
        elevation = 0.dp,
        borderWidth = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            GlassSurface(
                shape = RoundedCornerShape(28.dp),
                isLightBackdrop = isLightWallpaper,
                alpha = 0.34f,
                elevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = ink
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_hint),
                                color = inkMuted,
                                fontSize = 15.sp
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(color = ink, fontSize = 15.sp),
                            cursorBrush = SolidColor(ink),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = inkMuted
                            )
                        }
                    }
                }
            }

            if (!hasContactsPermission) {
                Spacer(modifier = Modifier.height(10.dp))
                GlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    isLightBackdrop = isLightWallpaper,
                    alpha = 0.2f,
                    elevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.contacts_permission_hint),
                            color = inkMuted,
                            fontSize = 12.5.sp
                        )
                        TextButton(onClick = onRequestContactsPermission) {
                            Text(text = stringResource(R.string.grant))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results, key = { it.id }) { result ->
                    GlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onResultClick(result) },
                        shape = RoundedCornerShape(20.dp),
                        isLightBackdrop = isLightWallpaper,
                        alpha = 0.24f,
                        elevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when (result) {
                                is SearchResult.CalculatorResult -> {
                                    Icon(
                                        imageVector = Icons.Rounded.Calculate,
                                        contentDescription = null,
                                        tint = GlassPalette.AccentDefault,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = result.expression,
                                            color = inkMuted,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.calc_result,
                                                result.formattedResult
                                            ),
                                            color = ink,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                is SearchResult.AppResult -> {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = result.app.label,
                                            color = ink,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = if (result.app.isWorkProfile) "Work" else result.app.packageName,
                                            color = inkMuted,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }

                                is SearchResult.SettingResult -> {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = null,
                                        tint = inkMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = result.title,
                                            color = ink,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = result.subtitle,
                                            color = inkMuted,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }

                                is SearchResult.ContactResult -> {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = inkMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = result.name,
                                            color = ink,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (!result.phone.isNullOrBlank()) {
                                            Text(
                                                text = result.phone,
                                                color = inkMuted,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }

                                is SearchResult.WebSearchResult -> {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = inkMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = stringResource(R.string.search_web, result.query),
                                        color = ink,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
