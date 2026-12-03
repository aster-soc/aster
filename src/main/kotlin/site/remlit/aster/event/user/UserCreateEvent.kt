package site.remlit.aster.event.user

import site.remlit.aster.common.model.User
import site.remlit.aster.db.entity.UserEntity

/**
 * Event for when a user is created
 *
 * @since 2025.9.1.0-SNAPSHOT
 * */
class UserCreateEvent(user: UserEntity) : UserEvent(user)
