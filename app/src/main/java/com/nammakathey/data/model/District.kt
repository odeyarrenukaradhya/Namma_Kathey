package com.nammakathey.data.model

import com.google.gson.annotations.SerializedName

data class DistrictResponse(
    val districts: List<District>
)

data class District(
    @SerializedName("district_id") val districtId: String,
    @SerializedName("district_name") val districtName: Map<String, String>,
    val heroes: List<Hero>
)
