package site.remlit.aster.registry

import io.ktor.server.routing.*
import org.jetbrains.annotations.ApiStatus
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import site.remlit.aster.route.DocumentationRoutes
import site.remlit.aster.route.FrontendRoutes
import site.remlit.aster.route.StreamingRoutes
import site.remlit.aster.route.UploadRoutes
import site.remlit.aster.route.admin.*
import site.remlit.aster.route.ap.*
import site.remlit.aster.route.api.*

/**
 * Registry for keeping track of built-in and plugin routes.
 *
 * @since 2025.10.1.0-SNAPSHOT
 */
object RouteRegistry {
	private val logger: Logger = LoggerFactory.getLogger(RouteRegistry::class.java)

	/**
	 * List of registered extension functions for routes.
	 */
	@JvmStatic
	val routes: MutableList<Routing.() -> Unit> = emptyList<Routing.() -> Unit>().toMutableList()

	/**
	 * Register a route to be loaded by the server
	 *
	 * @param route Lambda containing route
	 */
	@JvmStatic
	fun registerRoute(
		route: Routing.() -> Unit
	) {
		logger.debug("Registering route ${route::class.simpleName}")
		routes.add(route)
	}

	/**
	 * Internal method to install routes to the Ktor router
	 *
	 * @param routing Routing instance provided by Ktor
	 * */
	@ApiStatus.Internal
	fun installRoutes(routing: Routing) =
		routes.forEach { route ->
			routing.apply(route)
		}

	/**
	 * Registers Aster's built-in routes.
	 * */
	@ApiStatus.Internal
	fun registerInternal() {
		AdminDebugRoutes.register()
		AdminIndexRoutes.register()
		AdminInstanceRoutes.register()
		AdminInviteRoutes.register()
		AdminPluginRoutes.register()
		AdminPolicyRoutes.register()
		AdminQueueRoutes.register()
		AdminReportRoutes.register()
		AdminUserRoutes.register()

		ApActivityRoutes.register()
		ApNoteRoutes.register()
		ApUserRoutes.register()
		HostMetaRoutes.register()
		InboxRoutes.register()
		NodeInfoRoutes.register()
		OutboxRoutes.register()
		WebfingerRoutes.register()

		DriveRoutes.register()
		EmojiRoutes.register()
		FollowRequestRoutes.register()
		InviteRoutes.register()
		LoginRoutes.register()
		MetaRoutes.register()
		NoteRoutes.register()
		NotificationRoutes.register()
		PluginRoutes.register()
		PasswordResetRoutes.register()
		PolicyRoutes.register()
		RegisterRoutes.register()
		ReportRoutes.register()
		SearchRoutes.register()
		TimelineRoutes.register()
		UserRoutes.register()

		FrontendRoutes.register()
		UploadRoutes.register()

		DocumentationRoutes.register()
	}

	/**
	 * Internal method to clear the registered routes
	 * */
	@ApiStatus.Internal
	fun clearRoutes() {
		routes.clear()
	}
}
