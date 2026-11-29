package com.example.dogbreedsgallery.data

import com.example.dogbreedsgallery.BuildConfig
import com.example.dogbreedsgallery.data.remote.RetrofitClient
import com.example.dogbreedsgallery.model.Breed

class BreedRepository {

    suspend fun getBreeds(): List<Breed> {

        check(BuildConfig.DOG_API_KEY.isNotBlank()) {
            "API-ключ не найден. Проверь local.properties"
        }

        val breedsDto = RetrofitClient.dogApiService.getBreeds(
            apiKey = BuildConfig.DOG_API_KEY
        )

        return breedsDto.map { dto ->
            Breed(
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
    }
}
