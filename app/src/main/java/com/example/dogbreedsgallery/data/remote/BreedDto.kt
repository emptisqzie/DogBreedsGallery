package com.example.dogbreedsgallery.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = false)
data class BreedDto(
    val id: Int,
    val name: String,
    @Json(name = "bred_for")
    val bredFor: String?,
    @Json(name = "breed_group")
    val breedGroup: String?,
    @Json(name = "life_span")
    val lifeSpan: String?,
    val temperament: String?,
    val origin: String?,
    @Json(name = "reference_image_id")
    val referenceImageId: String?,
    val image: BreedImageDto?
)

@JsonClass(generateAdapter = false)
data class BreedImageDto(
    val id: String?,
    val url: String?
)