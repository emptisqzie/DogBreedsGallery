package com.example.dogbreedsgallery.data

import android.content.Context
import com.example.dogbreedsgallery.BuildConfig
import com.example.dogbreedsgallery.data.local.AppDatabase
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.data.remote.RetrofitClient
import com.example.dogbreedsgallery.model.Breed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BreedRepository(context: Context) {

    private val breedDao = AppDatabase
        .getDatabase(context)
        .breedDao()

    fun getBreeds(): Flow<List<Breed>> {
        return breedDao.getAllBreeds().map { entities ->
            entities.map { entity ->
                entity.toBreed()
            }
        }
    }

    suspend fun refreshBreeds() {

        check(BuildConfig.DOG_API_KEY.isNotBlank()) {
            "API-ключ не найден. Проверь local.properties"
        }

        val breedsDto = RetrofitClient.dogApiService.getBreeds(
            apiKey = BuildConfig.DOG_API_KEY
        )

        val breedEntities = breedsDto.map { dto ->
            BreedEntity(
                id = dto.id,
                name = dto.name,
                bredFor = dto.bredFor,
                breedGroup = dto.breedGroup,
                lifeSpan = dto.lifeSpan,
                temperament = dto.temperament,
                origin = dto.origin,
                imageUrl = dto.image?.url
            )
        }

        breedDao.insertBreeds(breedEntities)
    }

    private fun BreedEntity.toBreed(): Breed {
        return Breed(
            id = id,
            name = name,
            bredFor = bredFor,
            breedGroup = breedGroup,
            lifeSpan = lifeSpan,
            temperament = temperament,
            origin = origin,
            imageUrl = imageUrl
        )
    }
}