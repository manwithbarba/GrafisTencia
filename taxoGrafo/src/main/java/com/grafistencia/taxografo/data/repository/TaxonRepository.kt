package com.grafistencia.taxografo.data.repository

import android.content.Context
import com.grafistencia.taxografo.data.dto.TaxonNodeDto
import com.grafistencia.taxografo.data.mapper.toDomain
import com.grafistencia.taxografo.domain.model.TaxonNode
import kotlinx.serialization.json.Json
import kotlinx.serialization.builtins.ListSerializer

/**
 * Repositorio de la Ontología Patogénica.
 */
class TaxonRepository(private val context: Context) {
    
    // Ignorar claves desconocidas por robustez futura
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Carga y devuelve toda la jerarquía parseada en un dominio limpio.
     * En producción y grandes escalas, esta base de datos debería ser
     * SQLite/Room y este método solo retornaría hijos por ID.
     */
    fun loadFullTaxonomy(): List<TaxonNode> {
        val jsonString = context.assets.open("taxonomia_patogenos.json")
            .bufferedReader().use { it.readText() }
            
        val dtos = json.decodeFromString(ListSerializer(TaxonNodeDto.serializer()), jsonString)
        return dtos.map { it.toDomain() }
    }
}
