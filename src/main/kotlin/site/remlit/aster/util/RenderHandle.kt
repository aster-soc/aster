package site.remlit.aster.util

import site.remlit.aster.common.model.SmallUser
import site.remlit.aster.common.model.User

/**
 * Renders a handle of a user (e.g. @user@example.com, or if local @user)
 *
 * @param user User to render handle of
 *
 * @return Rendered handle
 * */
fun renderHandle(user: User?): String = if (user == null) "" else
	"@${user.username}${if (user.host != null) "@${user.host}" else ""}"

/**
 * Renders a handle of a user (e.g. @user@example.com, or if local @user)
 *
 * @param user User to render handle of
 *
 * @return Rendered handle
 * */
fun renderHandle(user: SmallUser?): String = if (user == null) "" else
	"@${user.username}${if (user.host != null) "@${user.host}" else ""}"
