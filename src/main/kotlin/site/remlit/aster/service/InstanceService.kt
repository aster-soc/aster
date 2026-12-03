package site.remlit.aster.service

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.JsonObject
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.slf4j.LoggerFactory
import site.remlit.aster.util.extractArray
import site.remlit.aster.util.extractObject
import site.remlit.aster.util.extractString
import site.remlit.aster.util.toLocalDateTime
import site.remlit.aster.db.entity.InstanceEntity
import site.remlit.aster.db.table.InstanceTable
import site.remlit.aster.event.instance.InstanceDiscoverEvent
import site.remlit.aster.event.instance.InstanceEditEvent
import site.remlit.aster.model.Configuration
import site.remlit.aster.model.Service
import kotlin.time.Clock

/**
 * Service for managing remote instances and resolving nodeinfo.
 *
 * @since 2025.11.1.0-SNAPSHOT
 * */
object InstanceService : Service {
	private val logger = LoggerFactory.getLogger(InstanceService::class.java)

	/**
	 * Reference for NodeInfo 2.0
	 * */
	const val NODEINFO_2_0: String = "http://nodeinfo.diaspora.software/ns/schema/2.0"

	/**
	 * Reference for NodeInfo 2.1
	 * */
	const val NODEINFO_2_1: String = "http://nodeinfo.diaspora.software/ns/schema/2.1"

	/**
	 * Currently being processed hosts
	 * */
	@JvmStatic
	var lockedHosts = mutableSetOf<String>()

	/**
	 * Get an instance entity
	 *
	 * @param where Query for finding instance
	 *
	 * @return Instance entity, if it exists
	 * */
	@JvmStatic
	fun get(where: Op<Boolean>): InstanceEntity? = transaction {
		InstanceEntity
			.find { where }
			.singleOrNull()
	}

	/**
	 * Get an instance entity by ID
	 *
	 * @param id ID of instance
	 *
	 * @return Instance entity, if it exists
	 * */
	@JvmStatic
	fun getById(id: String): InstanceEntity? = get(InstanceTable.id eq id)

	/**
	 * Get an instance entities
	 *
	 * @param where Query for finding instances
	 * @param take Number of instances to take
	 * @param offset Offset for query
	 *
	 * @return Instance entities, if they exist
	 * */
	@JvmStatic
	fun getMany(
		where: Op<Boolean>,
		take: Int = Configuration.timeline.defaultObjects,
		offset: Long = 0
	): List<InstanceEntity> = transaction {
		InstanceEntity
			.find { where }
			.offset(offset)
			.take(take)
			.toList()
	}

	/**
	 * Count instance entities
	 *
	 * @param where Query to find instances
	 *
	 * @return Count of instances where query applies
	 * */
	@JvmStatic
	fun count(where: Op<Boolean>): Long = transaction {
		InstanceEntity
			.find { where }
			.count()
	}

	/**
	 * Resolve an instance's nodeinfo and other identifying information
	 *
	 * @param host Host of instance
	 * @param refetch Whether to force a refetch
	 *
	 * @return Instance entity, if it exists or can be resolved
	 * */
	@JvmStatic
	suspend fun resolve(host: String, refetch: Boolean = false): InstanceEntity? {
		val existing = get(InstanceTable.host eq host)

		if ((existing != null) && !refetch) return existing

		val wellknownNodeinfoResponse = ResolverService.resolveSigned("https://$host/.well-known/nodeinfo")
			?: return null

		val links = extractArray { wellknownNodeinfoResponse["links"] } ?: return null
		var nodeinfoHref = ""

		for (link in links) {
			link as JsonObject

			val rel = extractString { link["rel"] } ?: continue
			val href = extractString { link["href"] } ?: continue

			if (rel == NODEINFO_2_0 && nodeinfoHref.isBlank() || rel == NODEINFO_2_1)
				nodeinfoHref = href
		}

		val resolvedNodeinfo = ResolverService.resolveSigned(nodeinfoHref, "application/json")
			?: return null


		val id = existing?.id?.toString() ?: IdentifierService.generate()

		val metadata = extractObject { resolvedNodeinfo["metadata"] }

		val name = extractString { metadata?.get("nodeName") }
			?: throw Exception("Missing required instance element name")
		val description = extractString { metadata?.get("nodeDescription") }
		val color = extractString { metadata?.get("themeColor") }

		val maintainer = extractObject { metadata?.get("maintainer") }

		val contact = extractString { maintainer?.get("email") }

		val software = extractObject { resolvedNodeinfo["software"] }
		val softwareName = extractString { software?.get("name") }
		val version = extractString { software?.get("version") }


		if (existing == null)
			return register(
				host = host,
				name = name,
				description = description,
				color = color,
				icon = null, // todo: implement icon grabbing
				software = softwareName,
				version = version,
				contact = contact,
				updatedAt = Clock.System.now().toLocalDateTime()
			)

		return update(
			instance = existing,
			host = host,
			name = name,
			description = description,
			color = null,
			icon = null,
			software = softwareName,
			version = version,
			contact = contact,
			updatedAt = Clock.System.now().toLocalDateTime()
		)
	}

	/**
	 * Updates an existing instance
	 *
	 * @param instance Existing instance
	 *
	 * @param host Host of instance
	 * @param name Name of instance
	 * @param description Description of instance
	 * @param color Color of instance
	 * @param icon Icon of instance
	 * @param software Software of instance
	 * @param version Version of instance
	 * @param contact Contact information for instance
	 * @param updatedAt When instance was last updated
	 *
	 * @return Updated instance
	 * */
	@JvmStatic
	fun update(
		instance: InstanceEntity,

		host: String,
		name: String? = null,
		description: String? = null,
		color: String? = null,
		icon: String? = null,
		software: String? = null,
		version: String? = null,
		contact: String? = null,
		updatedAt: LocalDateTime
	): InstanceEntity {
		transaction {
			InstanceEntity.findByIdAndUpdate(instance.id.toString()) {
				it.host = host

				it.name = name
				it.description = description
				if (color != null)
					it.color = color
				it.icon = icon

				it.software = software
				it.version = version
				it.contact = contact

				it.updatedAt = updatedAt
			}
		}

		val instance = getById(instance.id.toString())!!
		InstanceEditEvent(instance).call()

		return instance
	}

	/**
	 * Registers a new instance entity
	 *
	 * @param host Host of instance
	 * @param name Name of instance
	 * @param description Description of instance
	 * @param color Color of instance
	 * @param icon Icon of instance
	 * @param software Software of instance
	 * @param version Version of instance
	 * @param contact Contact information for instance
	 * @param updatedAt When instance was last updated
	 *
	 * @return Registered instance
	 * */
	@JvmStatic
	fun register(
		host: String,
		name: String? = null,
		description: String? = null,
		color: String? = null,
		icon: String? = null,
		software: String? = null,
		version: String? = null,
		contact: String? = null,
		updatedAt: LocalDateTime
	): InstanceEntity {
		val id = IdentifierService.generate()
		transaction {
			InstanceEntity.new(id) {
				this.host = host

				this.name = name
				this.description = description
				if (color != null)
					this.color = color.removePrefix("#")
				this.icon = icon

				this.software = software
				this.version = version
				this.contact = contact

				this.updatedAt = updatedAt
			}
		}

		val instance = getById(id)!!
		InstanceDiscoverEvent(instance).call()

		return instance
	}
}
