package com.example.dogbreedsgallery.model

data class Breed(
    val id: Int,
    val name: String,
    val bredFor: String?,
    val breedGroup: String?,
    val lifeSpan: String?,
    val temperament: String?,
    val origin: String?,
    val imageUrl: String?
)