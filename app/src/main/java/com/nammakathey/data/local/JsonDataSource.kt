package com.nammakathey.data.local

import android.content.Context
import com.nammakathey.data.model.District
import com.nammakathey.data.model.DistrictResponse
import com.google.gson.Gson
import java.io.InputStreamReader

class JsonDataSource(private val context: Context) {
    fun loadDistricts(): List<District> {
        return try {
            val inputStream = context.assets.open("heroes.json")
            val reader = InputStreamReader(inputStream)
            val response = Gson().fromJson(reader, DistrictResponse::class.java)
            reader.close()
            response.districts
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
