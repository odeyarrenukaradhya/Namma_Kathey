package com.nammakathey.data.model

import com.google.gson.annotations.SerializedName

data class StoryPage(
    @SerializedName("page_number") val pageNumber: Int,
    val text: Map<String, String>,
    @SerializedName("image_res") val imageRes: String
)
