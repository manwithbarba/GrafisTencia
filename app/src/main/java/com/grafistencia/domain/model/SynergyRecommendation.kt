package com.grafistencia.domain.model

/**
 * Represents a synergy recommendation for a complex resistance profile.
 *
 * @property drugs List of antibiotics that work synergistically
 * @property rationale Clinical rationale for the combination
 * @property evidenceLevel Level of clinical evidence
 * @property targetMechanisms Mechanisms that this combination addresses
 */
data class SynergyRecommendation(
    val drugs: List<Antibiotic>,
    val rationale: String,
    val evidenceLevel: EvidenceLevel,
    val targetMechanisms: List<String> = emptyList()
)
