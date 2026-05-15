package com.nammakathey.data.model

import com.google.gson.annotations.SerializedName

data class QuizQuestion(
    val question: Map<String, String>,
    val options: Map<String, List<String>>,
    @SerializedName("correct_index") val correctIndex: Int
)
