package com.grafistencia.domain.model

/**
 * Represents the viability status of an antibiotic against a specific resistance profile.
 *
 * @property antibiotic The antibiotic being evaluated
 * @property state Current resistance state (ACTIVE, HYDROLYZED, etc.)
 * @property causedByMechanism The mechanism causing the resistance (if applicable)
 */
data class AntibioticStatus(
    val antibiotic: Antibiotic,
    val state: ResistanceState,
    val causedByMechanism: Mechanism? = null
)
