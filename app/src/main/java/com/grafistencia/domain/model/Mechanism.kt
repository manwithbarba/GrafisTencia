package com.grafistencia.domain.model

/**
 * Represents an antimicrobial resistance mechanism.
 *
 * @property id Unique identifier (e.g., "mech_kpc")
 * @property name Display name (e.g., "KPC (Klebsiella pneumoniae Carbapenemase)")
 * @property type Classification of the mechanism
 * @property description Clinical significance notes
 */
data class Mechanism(
    val id: String,
    val name: String,
    val type: MechanismType,
    val description: String = ""
)
