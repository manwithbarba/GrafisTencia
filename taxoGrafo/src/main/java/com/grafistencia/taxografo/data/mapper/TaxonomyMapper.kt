package com.grafistencia.taxografo.data.mapper

import com.grafistencia.taxografo.data.dto.RankDto
import com.grafistencia.taxografo.data.dto.TaxonNodeDto
import com.grafistencia.taxografo.domain.model.TaxonomicRank
import com.grafistencia.taxografo.domain.model.TaxonNode

fun TaxonNodeDto.toDomain(): TaxonNode {
    return TaxonNode(
        id = this.id,
        snomedId = this.snomedId,
        scientificName = this.scientificName,
        commonName = this.commonName,
        rank = this.rank.toDomain(),
        description = this.description ?: "",
        riskGroup = this.riskGroup,
        pathogenType = this.pathogenType,
        children = this.children.map { it.toDomain() } // Recursive mapping
    )
}

fun RankDto.toDomain(): TaxonomicRank {
    return when(this) {
        RankDto.ROOT -> TaxonomicRank.ROOT
        RankDto.DOMAIN -> TaxonomicRank.DOMAIN
        RankDto.KINGDOM -> TaxonomicRank.KINGDOM
        RankDto.PHYLUM -> TaxonomicRank.PHYLUM
        RankDto.CLASS -> TaxonomicRank.CLASS
        RankDto.ORDER -> TaxonomicRank.ORDER
        RankDto.FAMILY -> TaxonomicRank.FAMILY
        RankDto.GENUS -> TaxonomicRank.GENUS
        RankDto.SPECIES -> TaxonomicRank.SPECIES
    }
}
