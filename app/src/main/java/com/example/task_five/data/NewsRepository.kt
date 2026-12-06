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

package com.example.task_five.data

import com.example.task_five.model.Article
import com.example.task_five.model.NewsCategory
import com.example.task_five.network.NewsApiService

private const val Language = "en"
private const val PageSize = 30
private const val RemovedTitle = "[Removed]"

/**
 * Repository that retrieves the articles of a news category.
 */
interface NewsRepository {
    /** Fetches the latest articles of the given [category]. */
    suspend fun getNews(category: NewsCategory): List<Article>
}

/**
 * Network implementation of the repository that retrieves articles from the News API.
 */
class NetworkNewsRepository(
    private val newsApiService: NewsApiService,
) : NewsRepository {
    override suspend fun getNews(category: NewsCategory): List<Article> =
        newsApiService.getNews(
            query = category.query,
            language = Language,
            pageSize = PageSize,
        ).articles
            .filter { article -> article.title != RemovedTitle }
            .distinctBy { article -> article.url }
}
