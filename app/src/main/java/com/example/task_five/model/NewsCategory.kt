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

package com.example.task_five.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.task_five.R

/**
 * The news categories shown on the home screen. [query] is the keyword sent to the
 * `/v2/everything` endpoint to fetch the articles of the category.
 */
enum class NewsCategory(
    val query: String,
    @StringRes val titleRes: Int,
    @DrawableRes val imageRes: Int,
) {
    General(
        query = "general",
        titleRes = R.string.general,
        imageRes = R.drawable.general_background_img,
    ),
    Business(
        query = "business",
        titleRes = R.string.business,
        imageRes = R.drawable.business_background_img,
    ),
    Sports(
        query = "sports",
        titleRes = R.string.sports,
        imageRes = R.drawable.sport_background_img,
    ),
    Technology(
        query = "technology",
        titleRes = R.string.technology,
        imageRes = R.drawable.technology_background_img,
    ),
    Entertainment(
        query = "entertainment",
        titleRes = R.string.entertainment,
        imageRes = R.drawable.entertainment_background_img,
    ),
    Health(
        query = "health",
        titleRes = R.string.health,
        imageRes = R.drawable.health_background_img,
    ),
    Science(
        query = "science",
        titleRes = R.string.science,
        imageRes = R.drawable.science_background_img,
    ),
}
