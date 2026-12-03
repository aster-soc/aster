package site.remlit.aster.route

import io.ktor.http.*
import io.ktor.openapi.*
import io.ktor.server.plugins.swagger.*
import io.ktor.server.routing.*
import io.ktor.server.routing.openapi.*
import site.remlit.aster.model.PackageInformation
import site.remlit.aster.registry.RouteRegistry

object DocumentationRoutes {
	fun register() = RouteRegistry.registerRoute {
		swaggerUI("/swagger") {
			info = OpenApiInfo(PackageInformation.name, PackageInformation.version)
			source = OpenApiDocSource.Routing(ContentType.Application.Json) {
				routingRoot.descendants()
			}
		}
	}
}
