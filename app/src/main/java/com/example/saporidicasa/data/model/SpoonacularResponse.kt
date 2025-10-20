package com.example.saporidicasa.data.model

import com.google.gson.annotations.SerializedName

data class SpoonacularResponse(
    @SerializedName("recipes") val recipes: List<SpoonacularRecipe>
)