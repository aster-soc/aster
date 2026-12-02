package site.remlit.aster.model.mastodon

/**
 * Renderable API model that can be derived from
 * anything.
 *
 * @param T Rendered type
 * @param E Type used to render
 * @Param C Optional additional context type
 *
 * @since 2026.12.1.0-SNAPSHOT
 * */
abstract class Renderable<T : Any, E : Any, C> {
	/**
	 * Renders an object into what it's API
	 * equivalent.
	 *
	 * @param obj Object to render
	 *
	 * @return Rendered object
	 * @since 2026.12.1.0-SNAPSHOT
	 * */
	abstract fun render(obj: E, ctx: C?): T

	/**
	 * Iterates over a list of objects and maps them
	 * to their rendered equivalent.
	 *
	 * @param list List of objects to render
	 *
	 * @return List of rendered objects
	 * @since 2026.12.1.0-SNAPSHOT
	 * */
	open fun renderAll(list: List<E>, ctx: C?): List<T> =
		list.map { render(it, ctx) }
}
