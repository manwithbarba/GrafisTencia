package com.grafistencia.taxografo.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
enum class RankDto {
    ROOT, DOMAIN, KINGDOM, PHYLUM, CLASS, ORDER, FAMILY, GENUS, SPECIES
}

@Serializable
data class TaxonNodeDto(
    @SerialName("id") val id: String,
    @SerialName("snomedId") val snomedId: String? = null,
    @SerialName("scientificName") val scientificName: String,
    @SerialName("commonName") val commonName: String? = null,
    @SerialName("rank") val rank: RankDto,
    @SerialName("description") val description: String? = null,
    @SerialName("riskGroup") val riskGroup: Int? = null,
    @SerialName("pathogenType") val pathogenType: String? = null,
    @SerialName("children") val children: List<TaxonNodeDto> = emptyList()
)
