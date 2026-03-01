package com.grafistencia.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data Transfer Objects for deserializing the resistome_data.json knowledge base.
 */

@Serializable
data class ResistomeDto(
    val metadata: MetadataDto,
    val pathogens: List<PathogenDto>,
    val mechanisms: List<MechanismDto>,
    val antibiotics: List<AntibioticDto>,
    val relations: List<RelationDto>,
    val synergies: List<SynergyDto> = emptyList()
)

@Serializable
data class MetadataDto(
    val version: String,
    val description: String,
    @SerialName("last_updated") val lastUpdated: String,
    val source: String = "GrafisTencia Knowledge Base"
)

@Serializable
data class PathogenDto(
    val id: String,
    val name: String,
    @SerialName("gram_type") val gramType: String,
    val description: String = ""
)

@Serializable
data class MechanismDto(
    val id: String,
    val name: String,
    val type: String,
    val description: String = ""
)

@Serializable
data class AntibioticDto(
    val id: String,
    val name: String,
    val family: String,
    val spectrum: String = "BROAD",
    val description: String = ""
)

@Serializable
data class RelationDto(
    @SerialName("source_id") val sourceId: String,
    @SerialName("target_id") val targetId: String,
    val type: String,
    @SerialName("evidence_level") val evidenceLevel: String = "GUIDELINE",
    val notes: String = ""
)

@Serializable
data class SynergyDto(
    @SerialName("drug_ids") val drugIds: List<String>,
    val rationale: String,
    @SerialName("evidence_level") val evidenceLevel: String,
    @SerialName("target_mechanisms") val targetMechanisms: List<String> = emptyList()
)
