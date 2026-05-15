package com.nammakathey.data.repository

import com.nammakathey.data.local.JsonDataSource
import com.nammakathey.data.model.District
import com.nammakathey.data.model.Hero
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HeroRepository(private val jsonDataSource: JsonDataSource) {
    private var cachedDistricts: List<District>? = null

    suspend fun getAllDistricts(): List<District> = withContext(Dispatchers.IO) {
        if (cachedDistricts == null) {
            cachedDistricts = jsonDataSource.loadDistricts()
        }
        cachedDistricts ?: emptyList()
    }

    suspend fun getDistrictById(id: String): District? {
        return getAllDistricts().find { it.districtId == id }
    }

    suspend fun getHeroById(districtId: String, heroId: String): Hero? {
        val district = getDistrictById(districtId)
        return district?.heroes?.find { it.heroId == heroId }
    }
}
