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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import com.example.task_five.NewsApplication
import com.example.task_five.data.NewsRepository
import com.example.task_five.model.Article
import com.example.task_five.model.NewsCategory

/**
 * UI state for the news screen.
 */
sealed interface NewsUiState {
    data class Success(val articles: List<Article>) : NewsUiState
    object Error : NewsUiState
    object Loading : NewsUiState
}

class NewsViewModel(private val newsRepository: NewsRepository) : ViewModel() {
    /** The mutable state that stores the status of the most recent request */
    var newsUiState: NewsUiState by mutableStateOf(NewsUiState.Loading)
        private set

    /** The category the user picked on the home screen */
    var selectedCategory: NewsCategory by mutableStateOf(NewsCategory.General)
        private set

    private var newsJob: Job? = null

    /**
     * Gets the articles of the given [category] from the repository and updates the
     * [newsUiState]. It is called when the user picks a category, so it is not part of `init`.
     */
    fun getNews(category: NewsCategory) {
        selectedCategory = category
        newsJob?.cancel()
        newsJob = viewModelScope.launch {
            newsUiState = NewsUiState.Loading
            newsUiState = try {
                NewsUiState.Success(newsRepository.getNews(category))
            } catch (e: IOException) {
                NewsUiState.Error
            } catch (e: HttpException) {
                NewsUiState.Error
            } catch (e: SerializationException) {
                NewsUiState.Error
            }
        }
    }

    /**
     * Factory for [NewsViewModel] that takes [NewsRepository] as a dependency
     */
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as NewsApplication)
                val newsRepository = application.container.newsRepository
                NewsViewModel(newsRepository = newsRepository)
            }
        }
    }
}
