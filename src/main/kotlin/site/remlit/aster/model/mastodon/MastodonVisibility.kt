package site.remlit.aster.model.mastodon

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class MastodonVisibility {
	@SerialName("public") Public,
	@SerialName("unlisted") Unlisted,
	@SerialName("private") Private,
	@SerialName("direct") Direct
}
