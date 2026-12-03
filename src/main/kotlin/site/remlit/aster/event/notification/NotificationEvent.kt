package site.remlit.aster.event.notification

import site.remlit.aster.db.entity.NotificationEntity
import site.remlit.effekt.Event

/**
 * Event related to a notification
 *
 * @since 2025.12.2.2-SNAPSHOT
 * */
open class NotificationEvent(val notification: NotificationEntity) : Event
