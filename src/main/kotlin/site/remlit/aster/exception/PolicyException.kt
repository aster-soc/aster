package site.remlit.aster.exception

/**
 * Exception thrown when an action occurs that violates a policy
 *
 * @param message Message explaining exception
 *
 * @since 2026.5.2-SNAPSHOT
 * */
// TODO: add policy parameter?
class PolicyException(message: String) : Exception(message)
