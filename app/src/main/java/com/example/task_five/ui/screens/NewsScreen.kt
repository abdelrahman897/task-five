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

import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.task_five.R
import com.example.task_five.model.Article
import com.example.task_five.model.ArticleSource
import com.example.task_five.ui.theme.NewsTheme

private val ArticleImageHeight = 180.dp

private val PreviewArticles = List(3) { index ->
    Article(
        source = ArticleSource(id = null, name = "News Source"),
        author = "Jon Haworth",
        title = "40-year-old man falls 200 feet to his death while canyoneering at national park",
        url = "https://example.com/$index",
    )
}

@Composable
fun NewsScreen(
    newsUiState: NewsUiState,
    retryAction: () -> Unit,
    onArticleClick: (Article) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    when (newsUiState) {
        is NewsUiState.Loading -> LoadingScreen(
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding),
        )
        is NewsUiState.Success -> ArticlesListScreen(
            articles = newsUiState.articles,
            onArticleClick = onArticleClick,
            modifier = modifier,
            contentPadding = contentPadding,
        )
        is NewsUiState.Error -> ErrorScreen(
            retryAction = retryAction,
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding),
        )
    }
}

/**
 * The home screen displaying the list of articles.
 */
@Composable
fun ArticlesListScreen(
    articles: List<Article>,
    onArticleClick: (Article) -> Unit,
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
        items(items = articles, key = { article -> article.url }) { article ->
            ArticleCard(
                article = article,
                onClick = { onArticleClick(article) },
            )
        }
    }
}

@Composable
fun ArticleCard(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val author = article.author?.takeIf { it.isNotBlank() } ?: article.source.name.orEmpty()
    val authorText = if (author.isBlank()) "" else stringResource(R.string.article_author, author)
    val timeAgo = remember(article.publishedAt) { formatTimeAgo(article.publishedAt) }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context = LocalContext.current)
                    .data(article.urlToImage)
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(R.string.article_image),
                contentScale = ContentScale.Crop,
                error = painterResource(R.drawable.ic_broken_image),
                placeholder = painterResource(R.drawable.ic_image_placeholder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ArticleImageHeight)
                    .clip(MaterialTheme.shapes.small),
            )
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = authorText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Text(
                    text = timeAgo,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * The screen displaying the loading indicator.
 */
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

/**
 * The screen displaying the error message with a re-attempt button.
 */
@Composable
fun ErrorScreen(
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.loading_failed),
            modifier = Modifier.padding(16.dp),
        )
        Button(onClick = retryAction) {
            Text(text = stringResource(R.string.retry))
        }
    }
}

/**
 * Converts the UTC ISO 8601 [publishedAt] value of the API to a relative text such as
 * "13 minutes ago". Returns an empty string when the value is missing or malformed.
 */
private fun formatTimeAgo(publishedAt: String?): String {
    if (publishedAt == null) return ""
    val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return try {
        val publishedMillis = formatter.parse(publishedAt)?.time ?: return ""
        DateUtils.getRelativeTimeSpanString(
            publishedMillis,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
        ).toString()
    } catch (e: ParseException) {
        ""
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingScreenPreview() {
    NewsTheme {
        LoadingScreen(modifier = Modifier.fillMaxSize())
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorScreenPreview() {
    NewsTheme {
        ErrorScreen(retryAction = {}, modifier = Modifier.fillMaxSize())
    }
}

@Preview(showBackground = true)
@Composable
fun ArticlesListScreenPreview() {
    NewsTheme {
        ArticlesListScreen(
            articles = PreviewArticles,
            onArticleClick = {},
        )
    }
}
