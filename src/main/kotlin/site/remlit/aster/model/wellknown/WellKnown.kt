package site.remlit.aster.model.wellknown

import kotlinx.serialization.Serializable

@Serializable
data class WellKnown(
	val subject: String? = null,
	val aliases: List<String>? = null,
	val links: List<WellKnownLink>? = null,
)
