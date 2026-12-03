package site.remlit.aster.model.type

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class RelationshipType {
	@SerialName("block")
	Block,

	@SerialName("mute")
	Mute,

	@SerialName("follow")
	Follow
}
