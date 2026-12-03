package site.remlit.aster.model.mastodon

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format
import kotlinx.serialization.Serializable
import site.remlit.aster.db.entity.NoteEntity
import site.remlit.aster.db.entity.UserEntity
import site.remlit.aster.service.NoteService

// todo: create Mastodon-specific JSON config
@Serializable
data class MastodonStatus(
	val id: String,
	val createdAt: String,
	val inReplyToId: String? = null,
	val inReplyToAccountId: String? = null,

	val sensitive: Boolean = false,
	val spoilerText: String? = null,
	val visibility: MastodonVisibility,

	val uri: String,
	val url: String,
	val repliesCount: Int,
	val reblogsCount: Int,
	val favouritesCount: Int,
	val reactionsCount: Int,
	val quotesCount: Int,
	val editedAt: String? = null,
	val conversationId: Int,

	val favourited: Boolean,
	val reblogged: Boolean,
	val muted: Boolean,
	val bookmarked: Boolean,
	val pinned: Boolean,
	val localOnly: Boolean,

	/** Content as HTML. */
	val content: String? = null,
	/** Content as raw text */
	val text: String? = null
) {
	companion object : EntityRenderable<MastodonStatus, NoteEntity, UserEntity>() {
		override fun render(obj: NoteEntity, ctx: UserEntity?): MastodonStatus {

			return MastodonStatus(
				id = obj.id.toString(),
				createdAt = obj.createdAt.format(LocalDateTime.Formats.ISO),
				inReplyToId = obj.replyingTo?.id?.toString(),
				inReplyToAccountId = obj.replyingTo?.user?.id?.toString(),

				sensitive = obj.cw != null,
				spoilerText = obj.cw,
				visibility = obj.visibility,
				uri = obj.apId,
				url = obj.apId,

				repliesCount = 0,
				reblogsCount = 0,
				favouritesCount = 0,
				reactionsCount = 0,
				quotesCount = 0,
				editedAt = obj.updatedAt?.format(LocalDateTime.Formats.ISO),
				conversationId = 0, // todo: implement

				favourited = ctx != null && NoteService.likeExists(ctx.id.toString(), obj.id.toString()),
				reblogged = ctx != null && NoteService.repeatExists(ctx.id.toString(), obj.id.toString()),
				muted = false, // todo: implement
				bookmarked = false, // todo: implement
				pinned = false, // todo: implement
				localOnly = false, // todo: implement

				content = obj.content, // todo: output html
				text = obj.content
			)
		}
	}
}
