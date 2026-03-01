package com.grafistencia.domain.model

/**
 * Core enumerations for the GrafisTencia knowledge graph.
 * These represent the semantic categories used in antimicrobial resistance modeling.
 */

/** Type of node in the knowledge graph. */
enum class NodeType {
    PATHOGEN,
    MECHANISM,
    ANTIBIOTIC
}

/** Gram stain classification for pathogens. */
enum class GramType {
    GRAM_POSITIVE,
    GRAM_NEGATIVE,
    ATYPICAL,
    FUNGAL
}

/** Type of resistance mechanism. */
enum class MechanismType {
    CARBAPENEMASE,
    ESBL,                // Extended-Spectrum Beta-Lactamase
    AMPC,                // AmpC Beta-Lactamase
    PBP_MODIFICATION,    // Penicillin-Binding Protein modification (e.g., mecA)
    TARGET_MODIFICATION, // Ribosomal or other target modification
    EFFLUX_PUMP,
    PORIN_LOSS,
    GLYCOPEPTIDE_RESISTANCE,
    OTHER
}

/** Antibiotic family classification. */
enum class AntibioticFamily {
    CARBAPENEM,
    CEPHALOSPORIN,
    PENICILLIN,
    MONOBACTAM,
    FLUOROQUINOLONE,
    AMINOGLYCOSIDE,
    GLYCOPEPTIDE,
    POLYMYXIN,
    TETRACYCLINE,
    OXAZOLIDINONE,
    LIPOPEPTIDE,
    BL_BLI_COMBINATION,  // Beta-Lactam / Beta-Lactamase Inhibitor
    OTHER
}

/** Spectrum of activity for an antibiotic. */
enum class Spectrum {
    NARROW,
    BROAD,
    EXTENDED
}

/** Type of relationship between nodes. */
enum class RelationType {
    HYDROLYZES,          // Mechanism hydrolyzes/inactivates antibiotic
    RETAINS_ACTIVITY,    // Antibiotic retains activity despite mechanism
    EXPRESSES,           // Pathogen expresses mechanism
    SYNERGY,             // Synergistic combination against mechanism
    PARTIAL_ACTIVITY,    // Reduced but present activity
    INTRINSIC_RESISTANCE // Pathogen has intrinsic resistance
}

/**
 * Resistance state of an antibiotic against a given mechanism or pathogen.
 * Ordered by clinical priority (worst case first for aggregation).
 */
enum class ResistanceState {
    HYDROLYZED,        // Red — antibiotic is inactivated (Resistente)
    PARTIAL,           // Yellow/Orange — reduced activity (Dudoso/Intermedio)
    POTENTIAL_SYNERGY, // Amber — viable in combination
    ACTIVE,            // Green — antibiotic is effective (Sensible)
    UNKNOWN            // Gray — insufficient data
}

/** Level of clinical evidence for a relationship. */
enum class EvidenceLevel {
    GUIDELINE,     // Supported by international guidelines (CLSI/EUCAST)
    CLINICAL_STUDY,
    IN_VITRO,
    EXPERT_OPINION,
    THEORETICAL
}
