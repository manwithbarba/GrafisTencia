package com.grafistencia.taxografo.domain.model

/**
 * Niveles taxonómicos de clasificación biológica estándar.
 */
enum class TaxonomicRank(val displayName: String, val levelOffset: Int) {
    ROOT("Ancestro Común", 0),
    DOMAIN("Dominio", 1),
    KINGDOM("Reino", 2),
    PHYLUM("Filo", 3),
    CLASS("Clase", 4),
    ORDER("Orden", 5),
    FAMILY("Familia", 6),
    GENUS("Género", 7),
    SPECIES("Especie", 8)
}

/**
 * Representa un nodo en el árbol filogenético/taxonómico.
 * Es una estructura recursiva.
 *
 * @property id Identificador único (ej. "tax_bacteria", "tax_staphylococcus_aureus")
 * @property snomedId Código SNOMED CT asociado al taxón (opcional)
 * @property scientificName Nombre científico formal en latín
 * @property commonName Nombre común descriptivo (opcional)
 * @property rank Nivel taxonómico
 * @property description Descripción biológica o clínica
 * @property riskGroup Grupo de Riesgo (1, 2, 3, 4) según ePATHogen
 * @property pathogenType Tipo de agente (ej. "Bacteria", "Virus", "Hongo", "Prion")
 * @property children Sub-nodos descendientes jerárquicos
 */
data class TaxonNode(
    val id: String,
    val snomedId: String? = null,
    val scientificName: String,
    val commonName: String? = null,
    val rank: TaxonomicRank,
    val description: String = "",
    val riskGroup: Int? = null,
    val pathogenType: String? = null,
    val children: List<TaxonNode> = emptyList()
)
