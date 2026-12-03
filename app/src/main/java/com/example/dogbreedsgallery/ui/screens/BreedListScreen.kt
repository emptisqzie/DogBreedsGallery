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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedListScreen(
    breedViewModel: BreedViewModel = viewModel()
) {
    val uiState by breedViewModel.uiState.collectAsStateWithLifecycle()

    var selectedBreed by remember { mutableStateOf<Breed?>(null) }

    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = selectedBreed != null) {
        selectedBreed = null
    }

    if (selectedBreed != null) {
        BreedDetailScreen(
            breed = selectedBreed!!,
            onBack = { selectedBreed = null }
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

                        val filteredBreeds = state.breeds.filter { breed ->
                            breed.name.contains(searchQuery, ignoreCase = true)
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
                                onBreedClick = { breed -> selectedBreed = breed }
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
    onBreedClick: (Breed) -> Unit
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
                onClick = { onBreedClick(breed) }
            )
        }
    }
}

@Composable
fun BreedCard(
    breed: Breed,
    onClick: () -> Unit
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
            }
        }
    }
}
