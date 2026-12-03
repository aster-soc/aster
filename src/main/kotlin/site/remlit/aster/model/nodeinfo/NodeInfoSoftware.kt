package site.remlit.aster.model.nodeinfo

import kotlinx.serialization.Serializable

@Serializable
data class NodeInfoSoftware(
	val name: String,
	val version: String,
)
