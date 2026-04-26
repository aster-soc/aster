package site.remlit.aster

import io.ktor.server.application.*
import io.ktor.server.application.Application
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.routing.*
import org.jetbrains.annotations.ApiStatus
import site.remlit.aster.registry.RouteRegistry
import kotlin.time.Duration.Companion.seconds

@ApiStatus.Internal
internal fun Application.configureRouting() {
	RouteRegistry.registerInternal()

	install(RateLimit) {
		global {
			rateLimiter(limit = 500, refillPeriod = 5.seconds)
		}
	}

	routing {
		RouteRegistry.installRoutes(this)
	}
}
