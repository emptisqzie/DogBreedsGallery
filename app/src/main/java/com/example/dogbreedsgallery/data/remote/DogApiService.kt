package com.example.dogbreedsgallery.data.remote

import retrofit2.http.GET
import retrofit2.http.Header

interface DogApiService {

    @GET("breeds")
    suspend fun getBreeds(
        @Header("x-api-key") apiKey: String
    ): List<BreedDto>
}