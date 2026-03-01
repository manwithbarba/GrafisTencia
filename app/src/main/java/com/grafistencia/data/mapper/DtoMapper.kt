package com.grafistencia.data.mapper

import com.grafistencia.data.dto.*
import com.grafistencia.domain.model.*

/**
 * Maps Data Transfer Objects (JSON layer) to Domain entities.
 */
object DtoMapper {

    fun mapResistome(dto: ResistomeDto): GraphData {
        return GraphData(
            pathogens = dto.pathogens.map { mapPathogen(it) },
            mechanisms = dto.mechanisms.map { mapMechanism(it) },
            antibiotics = dto.antibiotics.map { mapAntibiotic(it) },
            relations = dto.relations.map { mapRelation(it) }
        )
    }

    fun mapSynergies(
        synergyDtos: List<SynergyDto>,
        antibioticsMap: Map<String, Antibiotic>
    ): List<SynergyRecommendation> {
        return synergyDtos.map { dto ->
            SynergyRecommendation(
                drugs = dto.drugIds.mapNotNull { antibioticsMap[it] },
                rationale = dto.rationale,
                evidenceLevel = parseEvidenceLevel(dto.evidenceLevel),
                targetMechanisms = dto.targetMechanisms
            )
        }
    }

    private fun mapPathogen(dto: PathogenDto): Pathogen {
        return Pathogen(
            id = dto.id,
            name = dto.name,
            gramType = parseGramType(dto.gramType),
            description = dto.description
        )
    }

    private fun mapMechanism(dto: MechanismDto): Mechanism {
        return Mechanism(
            id = dto.id,
            name = dto.name,
            type = parseMechanismType(dto.type),
            description = dto.description
        )
    }

    private fun mapAntibiotic(dto: AntibioticDto): Antibiotic {
        return Antibiotic(
            id = dto.id,
            name = dto.name,
            family = parseAntibioticFamily(dto.family),
            spectrum = parseSpectrum(dto.spectrum),
            description = dto.description
        )
    }

    private fun mapRelation(dto: RelationDto): Relation {
        return Relation(
            sourceId = dto.sourceId,
            targetId = dto.targetId,
            type = parseRelationType(dto.type),
            evidenceLevel = parseEvidenceLevel(dto.evidenceLevel),
            notes = dto.notes
        )
    }

    private fun parseGramType(value: String): GramType = try {
        GramType.valueOf(value.uppercase())
    } catch (_: Exception) { GramType.GRAM_NEGATIVE }

    private fun parseMechanismType(value: String): MechanismType = try {
        MechanismType.valueOf(value.uppercase())
    } catch (_: Exception) { MechanismType.OTHER }

    private fun parseAntibioticFamily(value: String): AntibioticFamily = try {
        AntibioticFamily.valueOf(value.uppercase())
    } catch (_: Exception) { AntibioticFamily.OTHER }

    private fun parseSpectrum(value: String): Spectrum = try {
        Spectrum.valueOf(value.uppercase())
    } catch (_: Exception) { Spectrum.BROAD }

    private fun parseRelationType(value: String): RelationType = try {
        RelationType.valueOf(value.uppercase())
    } catch (_: Exception) { RelationType.HYDROLYZES }

    private fun parseEvidenceLevel(value: String): EvidenceLevel = try {
        EvidenceLevel.valueOf(value.uppercase())
    } catch (_: Exception) { EvidenceLevel.EXPERT_OPINION }
}
