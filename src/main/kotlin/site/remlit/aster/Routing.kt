package site.remlit.aster

import io.ktor.server.application.Application
import io.ktor.server.routing.*
import site.remlit.aster.registry.RouteRegistry

internal fun Application.configureRouting() {
	RouteRegistry.registerInternal()

	routing {
		RouteRegistry.installRoutes(this)
	}
}
