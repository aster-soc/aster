package site.remlit.aster.service

import site.remlit.aster.common.model.User
import site.remlit.aster.model.Service
import site.remlit.aster.model.mastodon.MastodonVisibility

/**
 * Service for handling visibility in non-ActivityPub contexts.
 *
 * @since 2025.5.1.0-SNAPSHOT
 * */
object VisibilityService : Service {
	/**
	 * Determines if a user can see an entity
	 *
	 * @param visibility Visibility of the entity
	 * @param authorId Author of the entity
	 * @param to List of user ids, other users who can see this entity
	 *           (for direct visibility). Not applicable to all entities.
	 * @param userId User who is trying to view the entity
	 * @param ignoreRelationship Whether to take relationships into account
	 *
	 * @return If the user can see the entity
	 * */
	@JvmStatic
	fun canISee(
		visibility: MastodonVisibility,
		authorId: String,
		to: List<String>? = null,
		userId: String? = null,
		ignoreRelationship: Boolean = false
	): Boolean {
		if (authorId == userId)
			return true

		if (userId == null && (visibility ==  MastodonVisibility.Unlisted || visibility == MastodonVisibility.Public))
			return true
		
		if (userId == null)
			return false

		val author = UserService.getById(authorId)
			?: throw IllegalArgumentException("Author not found")
		val user = UserService.getById(userId)
			?: throw IllegalArgumentException("User not found")

		var ignoreRelationship = ignoreRelationship

		// if neither are local, we don't have to take blocks or follows into account
		if (!author.isLocal() && !user.isLocal())
			ignoreRelationship = true

		if (!ignoreRelationship && RelationshipService.eitherBlocking(user.id.toString(), author.id.toString()))
			return false

		if (to != null && to.contains(user.id.toString()))
			return true

		if (
			!ignoreRelationship &&
			visibility == MastodonVisibility.Private &&
			!RelationshipService.followExists(user.id.toString(), author.id.toString())
		) return false

		return when (visibility) {
			MastodonVisibility.Public -> true
			MastodonVisibility.Unlisted -> true
			MastodonVisibility.Private -> true
			MastodonVisibility.Direct -> false
		}
	}
}
