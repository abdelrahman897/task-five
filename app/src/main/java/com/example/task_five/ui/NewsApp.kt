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

@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.task_five.ui

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.task_five.R
import com.example.task_five.ui.screens.HomeScreen
import com.example.task_five.ui.screens.NewsScreen
import com.example.task_five.ui.screens.NewsViewModel
import com.example.task_five.ui.screens.SplashScreen

/**
 * The routes of the app, one per screen.
 */
enum class NewsDestination(val route: String) {
    Splash(route = "splash"),
    Home(route = "home"),
    News(route = "news"),
}

/**
 * Composable that displays the top bar and hosts the navigation between the screens.
 */
@Composable
fun NewsApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val newsViewModel: NewsViewModel = viewModel(factory = NewsViewModel.Factory)
    val uriHandler = LocalUriHandler.current
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val title = when (backStackEntry?.destination?.route) {
        NewsDestination.Home.route -> stringResource(R.string.home)
        NewsDestination.News.route -> stringResource(newsViewModel.selectedCategory.titleRes)
        else -> null
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            if (title != null) {
                NewsTopAppBar(
                    title = title,
                    scrollBehavior = scrollBehavior,
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NewsDestination.Splash.route,
        ) {
            composable(route = NewsDestination.Splash.route) {
                SplashScreen(
                    onSplashFinished = {
                        navController.navigate(NewsDestination.Home.route) {
                            popUpTo(NewsDestination.Splash.route) { inclusive = true }
                        }
                    },
                    contentPadding = innerPadding,
                )
            }
            composable(route = NewsDestination.Home.route) {
                HomeScreen(
                    onCategoryClick = { category ->
                        newsViewModel.getNews(category)
                        navController.navigate(NewsDestination.News.route)
                    },
                    contentPadding = innerPadding,
                )
            }
            composable(route = NewsDestination.News.route) {
                NewsScreen(
                    newsUiState = newsViewModel.newsUiState,
                    retryAction = { newsViewModel.getNews(newsViewModel.selectedCategory) },
                    onArticleClick = { article -> uriHandler.openUri(article.url) },
                    contentPadding = innerPadding,
                )
            }
        }
    }
}

@Composable
private fun NewsTopAppBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
) {
    CenterAlignedTopAppBar(
        scrollBehavior = scrollBehavior,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
        ),
        modifier = modifier,
    )
}
