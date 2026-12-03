package com.example.dogbreedsgallery.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.dogbreedsgallery.model.Breed
import com.example.dogbreedsgallery.ui.viewmodel.BreedUiState
import com.example.dogbreedsgallery.ui.viewmodel.BreedViewModel
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import com.example.dogbreedsgallery.data.FavoriteRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedListScreen(
    breedViewModel: BreedViewModel = viewModel()
) {
    val uiState by breedViewModel.uiState.collectAsStateWithLifecycle()

    var selectedBreed by remember { mutableStateOf<Breed?>(null) }

    var searchQuery by remember { mutableStateOf("") }

    var selectedGroup by remember { mutableStateOf<String?>(null) }

    var isAscending by remember { mutableStateOf(true) }

    val context = LocalContext.current

    val favoriteRepository = remember {
        FavoriteRepository(context)
    }

    var favoriteIds by remember {
        mutableStateOf(favoriteRepository.getFavoriteIds())
    }

    var showFavorites by remember {
        mutableStateOf(false)
    }

    BackHandler(enabled = selectedBreed != null) {
        selectedBreed = null
    }

    if (selectedBreed != null) {
        BreedDetailScreen(
            breed = selectedBreed!!,
            isFavorite = selectedBreed!!.id in favoriteIds,
            onBack = { selectedBreed = null },
            onFavoriteClick = {
                val updatedFavorites = favoriteIds.toMutableSet()

                if (selectedBreed!!.id in updatedFavorites) {
                    updatedFavorites.remove(selectedBreed!!.id)
                } else {
                    updatedFavorites.add(selectedBreed!!.id)
                }

                favoriteIds = updatedFavorites
                favoriteRepository.saveFavoriteIds(updatedFavorites)
            }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("Галерея пород собак")
                    }
                )
            }
        ) { paddingValues ->

            when (val state = uiState) {

                is BreedUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }



                is BreedUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        // Поиск по названию
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            label = { Text("Поиск породы") },
                            placeholder = { Text("Например, Beagle") },
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    isAscending = !isAscending
                                }
                            ) {
                                Text(
                                    if (isAscending) {
                                        "Сортировка: A → Z"
                                    } else {
                                        "Сортировка: Z → A"
                                    }
                                )
                            }
                        }

                        // Получаем список уникальных групп пород
                        val groups = state.breeds
                            .mapNotNull { it.breedGroup }
                            .distinct()
                            .sorted()

                        // Фильтры по группам
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedGroup == null,
                                onClick = { selectedGroup = null },
                                label = { Text("Все") }
                            )

                            FilterChip(
                                selected = showFavorites,
                                onClick = {
                                    showFavorites = !showFavorites
                                },
                                label = { Text("Избранное") }
                            )

                            groups.forEach { group ->
                                FilterChip(
                                    selected = selectedGroup == group,
                                    onClick = {
                                        selectedGroup =
                                            if (selectedGroup == group) null else group
                                    },
                                    label = { Text(group) }
                                )
                            }
                        }

                        // Применяем поиск и фильтрацию одновременно
                        val filteredBreeds = state.breeds
                            .filter { breed ->
                                val matchesName = breed.name.contains(
                                    searchQuery,
                                    ignoreCase = true
                                )

                                val matchesGroup = selectedGroup == null ||
                                        breed.breedGroup == selectedGroup

                                val matchesFavorites = !showFavorites ||
                                        breed.id in favoriteIds

                                matchesName && matchesGroup && matchesFavorites
                            }
                            .sortedBy { it.name.lowercase() }
                            .let { breeds ->
                                if (isAscending) breeds else breeds.reversed()
                            }

                        if (filteredBreeds.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Породы не найдены")
                            }
                        } else {
                            BreedGrid(
                                breeds = filteredBreeds,
                                contentPadding = PaddingValues(),
                                favoriteIds = favoriteIds,
                                onBreedClick = { breed ->
                                    selectedBreed = breed
                                },
                                onFavoriteClick = { breed ->
                                    val updatedFavorites = favoriteIds.toMutableSet()

                                    if (breed.id in updatedFavorites) {
                                        updatedFavorites.remove(breed.id)
                                    } else {
                                        updatedFavorites.add(breed.id)
                                    }

                                    favoriteIds = updatedFavorites
                                    favoriteRepository.saveFavoriteIds(updatedFavorites)
                                }
                            )
                        }
                    }
                }

                is BreedUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Не удалось загрузить породы",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(text = state.message)

                        Button(
                            onClick = { breedViewModel.retry() }
                        ) {
                            Text("Повторить")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BreedGrid(
    breeds: List<Breed>,
    contentPadding: PaddingValues,
    favoriteIds: Set<Int>,
    onBreedClick: (Breed) -> Unit,
    onFavoriteClick: (Breed) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 8.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = breeds,
            key = { breed -> breed.id }
        ) { breed ->
            BreedCard(
                breed = breed,
                isFavorite = breed.id in favoriteIds,
                onClick = { onBreedClick(breed) },
                onFavoriteClick = { onFavoriteClick(breed) }
            )
        }
    }
}

@Composable
fun BreedCard(
    breed: Breed,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column {
            if (breed.imageUrl != null) {
                AsyncImage(
                    model = breed.imageUrl,
                    contentDescription = breed.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Нет изображения")
                }
            }

            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = breed.name,
                    style = MaterialTheme.typography.titleMedium
                )

                if (!breed.origin.isNullOrBlank()) {
                    Text(
                        text = "Происхождение: ${breed.origin}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (!breed.lifeSpan.isNullOrBlank()) {
                    Text(
                        text = "Продолжительность жизни: ${breed.lifeSpan}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                TextButton(
                    onClick = onFavoriteClick
                ) {
                    Text(
                        if (isFavorite) {
                            "★ В избранном"
                        } else {
                            "☆ В избранное"
                        }
                    )
                }
            }
        }
    }
}
