package site.remlit.aster.model.mastodon

import kotlinx.serialization.Serializable
import site.remlit.aster.model.Configuration

@Serializable
data class MastodonInstanceV1(
	val domain: String,
	val title: String,
) {
	companion object : Renderable<MastodonInstanceV1, Configuration, Any>() {
		override fun render(obj: Configuration, ctx: Any?): MastodonInstanceV1 {
			return MastodonInstanceV1(
				domain = obj.host,
				title = obj.name
			)
		}
	}
}
