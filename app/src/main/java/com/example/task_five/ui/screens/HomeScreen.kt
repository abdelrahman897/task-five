/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.task_five.ui.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.task_five.R
import com.example.task_five.model.NewsCategory
import com.example.task_five.ui.theme.Black
import com.example.task_five.ui.theme.Grey
import com.example.task_five.ui.theme.NewsTheme
import com.example.task_five.ui.theme.White
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.ui.platform.LocalConfiguration

private const val CategoryCardAspectRatio = 1.8f
private const val TabletMinWidthDp = 600

@Composable
fun HomeScreen(
    onCategoryClick: (NewsCategory) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val isTablet = LocalConfiguration.current.screenWidthDp >= TabletMinWidthDp

    if (isTablet) {
        HomeScreenGrid(
            onCategoryClick = onCategoryClick,
            modifier = modifier,
            contentPadding = contentPadding,
        )
    } else {
        HomeScreenList(
            onCategoryClick = onCategoryClick,
            modifier = modifier,
            contentPadding = contentPadding,
        )
    }
}

@Composable
private fun HomeHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.good_morning),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.news_for_you),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
@Composable
private fun HomeScreenList(
    onCategoryClick: (NewsCategory) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            HomeHeader()
        }
        itemsIndexed(
            items = NewsCategory.entries,
            key = { _, category -> category.name },
        ) { index, category ->
            CategoryCard(
                category = category,
                contentAtEnd = index % 2 == 0,
                onClick = { onCategoryClick(category) },
            )
        }
    }
}

@Composable
private fun HomeScreenGrid(
    onCategoryClick: (NewsCategory) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(
            key = "header",
            span = { GridItemSpan(maxLineSpan) },
        ) {
            HomeHeader()
        }
        gridItemsIndexed(
            items = NewsCategory.entries,
            key = { _, category -> category.name },
        ) { index, category ->
            CategoryCard(
                category = category,
                contentAtEnd = index % 2 == 0,
                onClick = { onCategoryClick(category) },
            )
        }
    }
}

/**
 * A category card. [contentAtEnd] places the title and the "View All" button on the end side
 * of the card; the background image is drawn behind them.
 */
@Composable
fun CategoryCard(
    category: NewsCategory,
    contentAtEnd: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(CategoryCardAspectRatio),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = Black,
            contentColor = White,
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(category.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Column(
                modifier = Modifier
                    .align(if (contentAtEnd) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(category.titleRes),
                    style = MaterialTheme.typography.headlineSmall,
                )
                ViewAllButton(arrowAtStart = !contentAtEnd)
            }
        }
    }
}

@Composable
private fun ViewAllButton(
    arrowAtStart: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Grey,
        contentColor = White,
    ) {
        Row(
            modifier = Modifier.padding(all = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (arrowAtStart) {
                ArrowCircle(icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft)
            }
            Text(
                text = stringResource(R.string.view_all),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 14.dp),
            )
            if (!arrowAtStart) {
                ArrowCircle(icon = Icons.AutoMirrored.Filled.KeyboardArrowRight)
            }
        }
    }
}

@Composable
private fun ArrowCircle(
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(32.dp)
            .background(color = White, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Black,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    NewsTheme {
        HomeScreen(onCategoryClick = {})
    }
}
