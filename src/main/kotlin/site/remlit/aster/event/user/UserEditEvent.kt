package site.remlit.aster.event.user

import site.remlit.aster.common.model.User
import site.remlit.aster.db.entity.UserEntity

/**
 * Event for when a user is edited
 *
 * @since 2025.9.1.0-SNAPSHOT
 * */
class UserEditEvent(user: UserEntity) : UserEvent(user)
