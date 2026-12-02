package site.remlit.aster.model.mastodon

import org.jetbrains.exposed.v1.dao.Entity

/**
 * Renderable API model that can be derived from a
 * database entity.
 *
 * @param T Rendered type
 * @param E Entity type used to render
 *
 * @since 2026.12.1.0-SNAPSHOT
 * */
abstract class EntityRenderable<
		T : Any,
		E : Entity<String>,
		C
	> : Renderable<T, E, C>()
{
	/**
	 * Renders a database entity into what it's API
	 * equivalent.
	 *
	 * @param obj Entity to render
	 *
	 * @return Rendered object
	 * @since 2026.12.1.0-SNAPSHOT
	 * */
	abstract override fun render(obj: E, ctx: C?): T

	/**
	 * Iterates over a list of entities and maps them
	 * to their rendered equivalent.
	 *
	 * @param list List of entities to render
	 *
	 * @return List of rendered objects
	 * @since 2026.12.1.0-SNAPSHOT
	 * */
	override fun renderAll(list: List<E>, ctx: C?): List<T> =
		list.map { render(it, ctx) }
}
