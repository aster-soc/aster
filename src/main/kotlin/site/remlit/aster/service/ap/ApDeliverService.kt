package site.remlit.aster.service.ap

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.http.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.slf4j.LoggerFactory
import site.remlit.aster.common.model.type.PolicyType
import site.remlit.aster.db.entity.DeliverQueueEntity
import site.remlit.aster.db.entity.UserEntity
import site.remlit.aster.exception.ResolverException
import site.remlit.aster.model.ap.DeliverPreprocessor
import site.remlit.aster.service.*
import site.remlit.aster.util.jsonConfig
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.reflect.full.createInstance

/**
 * Service for handling activity delivery
 *
 * @since 2025.11.2.0-SNAPSHOT
 * */
object ApDeliverService {
	private val logger = LoggerFactory.getLogger(ApDeliverService::class.java)

	/**
	 * HTTP client for usage only for delivery
	 * */
	private val client = ResolverService.createClient()

	@JvmStatic
	val deliverPreprocessors = mutableSetOf<DeliverPreprocessor>()

	/**
	 * Registers a deliver preprocessor
	 *
	 * @param preprocessor Preprocessor for deliver job
	 * */
	@JvmStatic
	fun registerPreprocessor(preprocessor: DeliverPreprocessor) {
		deliverPreprocessors.add(preprocessor)
		logger.debug("Added deliver preprocessor ${preprocessor::class.qualifiedName}")
	}

	// todo: non-synthetic preprocessor registry

	/**
	 * Registers a deliver preprocessor
	 * */
	@JvmSynthetic
	inline fun <reified T : DeliverPreprocessor> registerPreprocessor() =
		registerPreprocessor(T::class.createInstance())

	/**
	 * Handles preprocessing for a deliver job
	 *
	 * @param job Job to preprocess
	 *
	 * @return Processed job, null if job is canceled
	 * */
	@JvmStatic
	suspend fun handlePreprocessing(job: DeliverQueueEntity): DeliverQueueEntity? {
		var modifiedJob: DeliverQueueEntity? = job

		logger.debug("Preprocessing for deliver job {}", job.id)

		var complete = false
		deliverPreprocessors.forEach {
			if (complete) return@forEach

			modifiedJob = it.preprocess(modifiedJob)
			if (modifiedJob == null) {
				complete = true
				return@forEach
			}

			logger.debug("Running preprocessor {} on deliver job {}", it::class.qualifiedName, modifiedJob.id)
		}

		if (modifiedJob == null)
			logger.debug("Deliver job {} cancelled by preprocessing", job.id)

		return modifiedJob
	}

	// TODO: Non-synthetic delivery methods

	/**
	 * Deliver an activity to an inbox
	 *
	 * @param activity Activity to send
	 * @param sender Activity sender
	 * @param inbox Inbox to deliver to
	 * */
	@JvmSynthetic
	inline fun <reified T> deliver(
		activity: T,
		sender: UserEntity?,
		inbox: String
	) = QueueService.insertDeliverJob(
			jsonConfig.encodeToString<T>(activity).encodeToByteArray(),
			sender,
			inbox
		)

	/**
	 * Deliver an activity to the inboxes of followers of the sender.
	 *
	 * @param activity Activity to send
	 * @param sender Activity sender
	 * @param and Other inboxes to send to
	 * */
	@JvmSynthetic
	inline fun <reified T> deliverToFollowers(
		activity: T,
		sender: UserEntity,
		and: List<String> = listOf()
	) = RelationshipService.getFollowers(sender).map { it.inbox }
			.toMutableList().apply { this.addAll(and) }.distinct()
			.forEach { deliver<T>(activity, sender, it) }

	/**
	 * Handle a deliver job
	 *
	 * @param job Job to handle
	 * */
	@JvmStatic
	suspend fun handle(job: DeliverQueueEntity) {
		val job = handlePreprocessing(job) ?: return

		try {
			val url = Url(job.inbox)

			val date = LocalDateTime.now(ZoneId.of("GMT"))
				.toHttpDateString()

			val blockPolicies = PolicyService.getAllByType(PolicyType.Block)
			if (blockPolicies.map { it.host }.contains(url.host))
				return

			val actor = transaction { job.sender } ?: UserService.getInstanceActor()
			val actorPrivate = UserService.getPrivateById(actor.id.toString())!!

			val digest = "SHA-256=${ApSignatureService.createDigest(job.content.bytes)}"

			val response = client.post(url) {
				headers {
					append("Host", url.host)
					append("Date", date)
					append("Digest", digest)
					append("Content-Type", "application/activity+json")
				}

				setBody(job.content.bytes)

				val sig = ApSignatureService.createSignature(
					url.encodedPath,
					HttpMethod.Post,
					KeypairService.pemToPrivateKey(actorPrivate.privateKey),
					actor.apId + "#main-key",
					mapOf(
						"Host" to listOf(url.host),
						"Date" to listOf(date),
						"Digest" to listOf(digest),
						"Content-Type" to listOf("application/activity+json")
					)
				)

				headers.append("Signature", sig.first)
			}

			if (response.status.isSuccess()) throw ResolverException(response.status, response.status.description)
			else {
				logger.info("${response.status} ${response.request.method} - ${response.request.url}")
				QueueService.completeDeliverJob(job)
			}
		} catch (e: Exception) {
			QueueService.errorDeliverJob(job, e)
		}
	}
}
