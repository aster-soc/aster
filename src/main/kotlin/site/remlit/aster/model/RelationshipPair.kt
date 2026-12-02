package site.remlit.aster.model

import kotlinx.serialization.Serializable
import site.remlit.aster.db.entity.RelationshipEntity

data class RelationshipPair(
	val to: RelationshipEntity? = null,
	val from: RelationshipEntity? = null
)

