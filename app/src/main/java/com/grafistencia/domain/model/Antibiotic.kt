package com.grafistencia.domain.model

/**
 * Represents an antimicrobial agent (antibiotic, antifungal, etc.).
 *
 * @property id Unique identifier (e.g., "abx_meropenem")
 * @property name Display name (e.g., "Meropenem")
 * @property family Pharmacological family
 * @property spectrum Spectrum of activity
 * @property description Additional clinical notes
 */
data class Antibiotic(
    val id: String,
    val name: String,
    val family: AntibioticFamily,
    val spectrum: Spectrum = Spectrum.BROAD,
    val description: String = ""
)
