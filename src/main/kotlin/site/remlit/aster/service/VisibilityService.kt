package site.remlit.aster.service

import site.remlit.aster.common.model.User
import site.remlit.aster.model.Service
import site.remlit.aster.model.mastodon.MastodonVisibility
import site.remlit.aster.util.model.fromEntity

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
	 * @param author Author of the entity
	 * @param to List of user ids, other users who can see this entity
	 *           (for direct visibility). Not applicable to all entities.
	 * @param user User who is trying to view the entity
	 * @param ignoreRelationship Whether to take relationships into account
	 *
	 * @return If the user can see the entity
	 * */
	@JvmStatic
	fun canISee(
		visibility: MastodonVisibility,
		author: String,
		to: List<String>? = null,
		user: String? = null,
		ignoreRelationship: Boolean = false
	): Boolean {
		if (author == user)
			return true

		if (user == null && (visibility ==  MastodonVisibility.Unlisted || visibility == MastodonVisibility.Public))
			return true
		
		if (user == null)
			return false

		val author = User.fromEntity(UserService.getById(author)
			?: throw IllegalArgumentException("Author not found"))
		val user = User.fromEntity(UserService.getById(user)
			?: throw IllegalArgumentException("User not found"))

		var ignoreRelationship = ignoreRelationship

		// if neither are local, we don't have to take blocks or follows into account
		if (!author.isLocal() && !user.isLocal())
			ignoreRelationship = true

		if (!ignoreRelationship && RelationshipService.eitherBlocking(user.id, author.id))
			return false

		if (to != null && to.contains(user.id))
			return true

		if (
			!ignoreRelationship &&
			visibility == MastodonVisibility.Private &&
			!RelationshipService.followExists(user.id, author.id)
		) return false

		return when (visibility) {
			MastodonVisibility.Public -> true
			MastodonVisibility.Unlisted -> true
			MastodonVisibility.Private -> true
			MastodonVisibility.Direct -> false
		}
	}
}
