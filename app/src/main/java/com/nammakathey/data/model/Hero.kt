package com.nammakathey.data.model

import com.google.gson.annotations.SerializedName

data class Hero(
    @SerializedName("hero_id") val heroId: String,
    @SerializedName("hero_name") val heroName: Map<String, String>,
    @SerializedName("short_bio") val shortBio: Map<String, String>,
    @SerializedName("story_pages") val storyPages: List<StoryPage>,
    @SerializedName("quiz_questions") val quizQuestions: List<QuizQuestion>,
    val memorial: Memorial?,
    @SerializedName("badge_id") val badgeId: String,
    @SerializedName("badge_name") val badgeName: Map<String, String>
)
