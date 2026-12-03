package site.remlit.aster.service.ap

import io.ktor.http.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.slf4j.LoggerFactory
import site.remlit.aster.db.entity.UserEntity
import site.remlit.aster.db.table.UserTable
import site.remlit.aster.event.user.UserCreateEvent
import site.remlit.aster.event.user.UserEditEvent
import site.remlit.aster.exception.ResolverException
import site.remlit.aster.model.Service
import site.remlit.aster.model.wellknown.WellKnown
import site.remlit.aster.model.ap.ApImage
import site.remlit.aster.service.*
import site.remlit.aster.util.extractBoolean
import site.remlit.aster.util.extractObject
import site.remlit.aster.util.extractString
import site.remlit.aster.util.jsonConfig
import site.remlit.aster.util.orNull
import site.remlit.aster.util.toLocalDateTime
import site.remlit.aster.util.toLocalInstant
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Service to handle ActivityPub actors.
 *
 * @since 2025.5.1.0-SNAPSHOT
 * */
object ApActorService : Service {
	private val logger = LoggerFactory.getLogger(ApActorService::class.java)

	/**
	 * Resolve an actor by their ID
	 *
	 * @param apId ActivityPub ID of an actor
	 * @param refetch Force a refetch
	 *
	 * @return UserEntity or null
	 * */
	@JvmStatic
	suspend fun resolve(apId: String, refetch: Boolean = false): UserEntity? {
		val existing = UserService.getByApId(apId)

		if ((existing != null) && !refetch) return existing

		CoroutineScope(Dispatchers.Default).launch { InstanceService.resolve(Url(apId).host) }
		val resolveResponse = ResolverService.resolveSigned(apId) ?: return null


		val extractedId = extractString { resolveResponse["id"] }

		if (extractedId.isNullOrBlank()) {
			logger.debug("Actor ID is null or blank")
			return null
		}

		val extractedType = extractString { resolveResponse["type"] }

		if (
			extractedType.isNullOrBlank() ||
			!listOf("Person", "Service").contains(extractedType)
		) {
			logger.debug("Actor type is null, is blank, or invalid")
			return null
		}

		val extractedPreferredUsername = extractString { resolveResponse["preferredUsername"] }

		if (extractedPreferredUsername.isNullOrBlank()) {
			logger.debug("Actor preferredUsername is null or blank")
			return null
		}

		val extractedSharedInbox = extractString { resolveResponse["sharedInbox"] }
		val extractedInbox = extractString { resolveResponse["inbox"] }

		val inbox = extractedSharedInbox ?: extractedInbox

		if (inbox == null || inbox.isBlank()) {
			logger.debug("Actor inbox is null or blank")
			return null
		}

		val extractedMisskeySummary = extractString { resolveResponse["_misskey_summary"] }
		val extractedSummary = extractString { resolveResponse["summary"] }

		val summary = extractedMisskeySummary ?: extractedSummary

		val extractedIcon = resolveResponse["icon"]
		val extractedImage = resolveResponse["image"]

		val icon = if (extractedIcon is JsonObject)
			jsonConfig.decodeFromJsonElement<ApImage>(extractedIcon) else null
		val image = if (extractedImage is JsonObject)
			jsonConfig.decodeFromJsonElement<ApImage>(extractedImage) else null

		val extractedPublicKey = extractString {
			extractObject { resolveResponse["publicKey"] }?.get("publicKeyPem")
		}

		if (extractedPublicKey.isNullOrBlank()) {
			logger.debug("Actor public key is null or blank")
			return null
		}

		val followers = extractString { resolveResponse["followers"] }
		val following = extractString { resolveResponse["following"] }

		val extractedPublished = extractString { resolveResponse["published"] }
		val published = if (extractedPublished != null)
			orNull { Instant.parse(extractedPublished) } ?: Clock.System.now()
		else Clock.System.now()


		if (existing == null)
			return register(
				apId = apId,

			)

		return update(
			user = existing,

		)
	}

	/**
	 * Resolve an actor by their handle
	 *
	 * @param handle Handle (@user, user, @user@example.com, or user@example.com)
	 *
	 * @return UserEntity or null
	 * */
	@JvmStatic
	suspend fun resolveHandle(handle: String): UserEntity? {
		val handle = if (!handle.startsWith("@")) "@$handle" else handle
		val split = handle.split("@")

		val username = split.getOrNull(1)
			?: throw IllegalArgumentException("Improperly formatted handle, no discernible username")

		val host = split.getOrNull(2)
			?: return UserService.getByUsername(username)

		val existing = UserService.get(UserTable.username eq username and (UserTable.host eq host))
		if (existing != null) return existing

		CoroutineScope(Dispatchers.Default).launch { InstanceService.resolve(host) }

		// Resolver service failure shouldn't be show stopping, they may be cached
		try {
			// This is stupid, but for some reason nobody does webfinger right.
			val webfingerResolve = ResolverService.resolveSigned("https://$host/.well-known/webfinger?resource=acct:$username@$host")
				?: ResolverService.resolveSigned("https://$host/.well-known/webfinger?resource=acct:@$username@$host")
				?: throw NullPointerException("Resource can't be found by WebFinger")

			val webfingerResponse = jsonConfig.decodeFromString<WellKnown>(
				jsonConfig.encodeToString(webfingerResolve)
			)

			val apId = webfingerResponse.links?.firstOrNull { it.rel == "self" }?.href
				?: return null

			return resolve(apId)
		} catch (_: ResolverException) {
			return null
		} catch (_: NullPointerException) {
			return null
		}
	}

	@JvmStatic
	fun toUser(
		json: JsonObject,
		existing: UserEntity? = null
	): PartialUser? {


		return PartialUser(
			id = existing?.id ?: IdentifierService.generate(),
			apId = existing?.apId ?: extractedId,

			username = SanitizerService.sanitize(extractedPreferredUsername),
			displayName = extractString { json["name"] },

			host = existing?.host ?: FormatService.toASCII(Url(extractedId).host),

			bio = if (summary != null) SanitizerService.sanitize(summary) else null,
			birthday = null,
			location = null,

			// TODO: Blurhashes for incoming remote actors

			avatar = icon?.url,
			avatarAlt = icon?.summary ?: icon?.name,
			avatarBlurHash = null,

			banner = image?.url,
			bannerAlt = image?.summary ?: image?.name,
			bannerBlurHash = null,

			inbox = inbox,
			outbox = extractString { json["outbox"] },

			activated = true,
			automated = extractedType != "Person",
			suspended = existing?.suspended ?: false,
			sensitive = extractBoolean { json["sensitive"] } ?: false,
			discoverable = extractBoolean { json["discoverable"] } ?: false,
			locked = extractBoolean { json["manuallyApprovesFollowers"] } ?: false,
			indexable = extractBoolean { json["noindex"] }?.let { !it } ?: true,
			isCat = extractBoolean { json["isCat"] } ?: false,
			speakAsCat = extractBoolean { json["speakAsCat"] } ?: false,

			followersUrl = followers,
			followingUrl = following,

			createdAt = published,
			updatedAt = if (existing != null) Clock.System.now() else null,

			publicKey = existing?.publicKey ?: extractedPublicKey,
		)
	}

	/**
	 * Update an existing actor
	 *
	 * @param user Converted actor to partial user
	 *
	 * @return UserEntity or null
	 * */
	@JvmStatic
	fun update(
		user: UserEntity,

		username: String,
		displayName: String?,

		bio: String?,
		birthday: String?,
		location: String?,

		avatar: String?,
		avatarAlt: String?,
		banner: String?,
		bannerAlt: String?,

		inbox: String = user.inbox,
		outbox: String? = user.outbox,

		activated: Boolean?,
		automated: Boolean?,
		suspended: Boolean?,
		sensitive: Boolean?,
		discoverable: Boolean?,
		locked: Boolean?,
		indexable: Boolean?,
		isCat: Boolean?,
		speakAsCat: Boolean?,

		followersUrl: String,
		followingUrl: String,

		createdAt: Instant = user.createdAt.toLocalInstant(),
		updatedAt: Instant? = Clock.System.now(),

		publicKey: String = user.publicKey
	): UserEntity? {
		transaction {
			UserEntity.findByIdAndUpdate(user.id.toString()) {
				it.username = username
				it.displayName = displayName

				it.bio = bio
				it.birthday = birthday
				it.location = location

				it.avatar = avatar
				it.avatarAlt = avatarAlt
				it.banner = banner
				it.bannerAlt = bannerAlt

				it.inbox = inbox
				it.outbox = outbox

				it.activated = activated ?: true
				it.automated = automated ?: false
				it.suspended = suspended ?: false
				it.sensitive = sensitive ?: false
				it.discoverable = discoverable ?: false
				it.locked = locked ?: false
				it.indexable = indexable ?: false
				it.isCat = isCat ?: false
				it.speakAsCat = speakAsCat ?: false

				it.followersUrl = followersUrl
				it.followingUrl = followingUrl

				it.createdAt = createdAt.toLocalDateTime()
				it.updatedAt = (updatedAt ?: Clock.System.now()).toLocalDateTime()

				it.publicKey = publicKey
			}
		}

		val newUser = UserService.getById(user.id.toString())!!
		UserEditEvent(newUser).call()

		return newUser
	}

	/**
	 * Register a new actor
	 *
	 * @param user Converted actor to partial user
	 *
	 * @return UserEntity or null
	 * */
	@JvmStatic
	fun register(
		apId: String,

		username: String,
		displayName: String?,

		host: String,

		bio: String?,
		birthday: String?,
		location: String?,

		avatar: String?,
		avatarAlt: String?,
		banner: String?,
		bannerAlt: String?,

		inbox: String,
		outbox: String?,

		activated: Boolean?,
		automated: Boolean?,
		suspended: Boolean?,
		sensitive: Boolean?,
		discoverable: Boolean?,
		locked: Boolean?,
		indexable: Boolean?,
		isCat: Boolean?,
		speakAsCat: Boolean?,

		followersUrl: String,
		followingUrl: String,

		createdAt: Instant,
		updatedAt: Instant?,

		publicKey: String
	): UserEntity {
		val id = IdentifierService.generate()
		transaction {
			UserEntity.new(id) {
				this.apId = apId

				this.username = username
				this.displayName = displayName

				this.host = host

				this.bio = bio
				this.birthday = birthday
				this.location = location

				this.avatar = avatar
				this.avatarAlt = avatarAlt
				this.banner = banner
				this.bannerAlt = bannerAlt

				this.inbox = inbox!!
				this.outbox = outbox

				this.activated = activated ?: true
				this.automated = automated ?: false
				this.suspended = suspended ?: false
				this.sensitive = sensitive ?: false
				this.discoverable = discoverable ?: false
				this.locked = locked ?: false
				this.indexable = indexable ?: false
				this.isCat = isCat ?: false
				this.speakAsCat = speakAsCat ?: false

				this.followersUrl = followersUrl
				this.followingUrl = followingUrl

				this.createdAt = (createdAt ?: Clock.System.now()).toLocalDateTime()
				this.updatedAt = updatedAt?.toLocalDateTime()

				this.publicKey = publicKey
			}
		}

		val newUser = UserService.getById(id)!!
		UserCreateEvent(newUser).call()

		return newUser
	}
}
