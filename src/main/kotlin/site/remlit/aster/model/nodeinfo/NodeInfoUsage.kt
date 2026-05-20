package site.remlit.aster.model.nodeinfo

import kotlinx.serialization.Serializable

@Serializable
data class NodeInfoUsage(
	val users: NodeInfoUsageUsers,
	val localPosts: Int,
)
