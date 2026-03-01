package com.grafistencia.data.datasource

import android.content.Context
import com.grafistencia.data.dto.ResistomeDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local data source that reads the antimicrobial resistance knowledge base
 * from the bundled resistome_data.json asset file.
 *
 * Data is parsed once and cached in memory for the lifetime of the application.
 * This supports the Offline-First architecture requirement.
 */
@Singleton
class LocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var cachedData: ResistomeDto? = null

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    /**
     * Loads and parses the resistome data from assets.
     * Returns cached data on subsequent calls.
     */
    suspend fun getResistomeData(): ResistomeDto {
        cachedData?.let { return it }

        val jsonString = context.assets
            .open("resistome_data.json")
            .bufferedReader()
            .use { it.readText() }

        val data = json.decodeFromString<ResistomeDto>(jsonString)
        cachedData = data
        return data
    }

    /** Forces a reload from disk (e.g., after data update). */
    fun invalidateCache() {
        cachedData = null
    }
}
