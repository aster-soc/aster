package site.remlit.aster.service.ap

import site.remlit.aster.common.model.Visibility
import site.remlit.aster.model.Service
import site.remlit.aster.model.mastodon.MastodonVisibility

/**
 * Service for understanding visibility in ActivityPub terms.
 *
 * @since 2025.5.1.0-SNAPSHOT
 * */
object ApVisibilityService : Service {
	const val AS_PUBLIC = "https://www.w3.org/ns/activitystreams#Public"

	/**
	 * Convert a visibility to the `to` and `cc` fields of an ActivityPub object.
	 *
	 * @param visibility Visibility
	 * @param followersUrl URL of the actor's followers collection
	 * @param to List of other actors this object is addressed to, using their IDs
	 *
	 * @return Pair where the first is to and the second is cc.
	 * */
	@JvmStatic
	fun visibilityToCc(
		visibility: MastodonVisibility,
		followersUrl: String?,
		to: List<String>?
	): Pair<List<String>, List<String>> {
		return when (visibility) {
			MastodonVisibility.Public -> Pair(
				listOf(AS_PUBLIC),
				emptyList()
			)

			MastodonVisibility.Unlisted -> Pair(
				if (followersUrl != null) listOf(followersUrl) else listOf(),
				listOf(AS_PUBLIC)
			)

			MastodonVisibility.Private -> Pair(
				(if (followersUrl != null) listOf(followersUrl) else listOf()),
				emptyList()
			)

			MastodonVisibility.Direct -> Pair(
				to.orEmpty(),
				emptyList()
			)
		}
	}

	@JvmStatic
	fun determineVisibility(
		to: List<String>,
		cc: List<String>,
		followersUrl: String?,
		visibility: String? = null,
	): MastodonVisibility {
		when (visibility) {
			"public" -> return MastodonVisibility.Public
			"unlisted" -> return MastodonVisibility.Unlisted
			"followers" -> return MastodonVisibility.Private
			"direct" -> return MastodonVisibility.Direct
		}

		if (to.contains(followersUrl) && !cc.contains(AS_PUBLIC))
			return MastodonVisibility.Private

		if (to.contains(followersUrl) && cc.contains(AS_PUBLIC))
			return MastodonVisibility.Unlisted

		if (to.contains(AS_PUBLIC))
			return MastodonVisibility.Public

		return MastodonVisibility.Direct
	}
}
