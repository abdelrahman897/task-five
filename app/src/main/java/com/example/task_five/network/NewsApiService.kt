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

package com.example.task_five.network

import com.example.task_five.model.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * A public interface that exposes the [getNews] method.
 */
interface NewsApiService {
    /**
     * Returns a [NewsResponse] and this method can be called from a Coroutine.
     * The @GET annotation indicates that the "v2/everything" endpoint will be requested
     * with the GET HTTP method.
     */
    @GET("v2/everything")
    suspend fun getNews(
        @Query("q") query: String,
        @Query("language") language: String,
        @Query("pageSize") pageSize: Int,
    ): NewsResponse
}
