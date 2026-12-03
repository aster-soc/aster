package site.remlit.aster.service

import site.remlit.aster.model.Service

/**
 * Service for searching.
 *
 * @since 2025.11.4.0-SNAPSHOT
 * */
object SearchService : Service {
	/**
	 * Query to search for notes and users
	 *
	 * @param query String query
	 *
	 * @return Search results
	 * */
	@JvmStatic
	fun search(query: String): Nothing = TODO()
}
