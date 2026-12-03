package site.remlit.aster.event.invite

import site.remlit.aster.common.model.Invite
import site.remlit.aster.db.entity.InviteEntity
import site.remlit.effekt.Event

/**
 * Event related to an invite
 *
 * @param invite Invite entity
 *
 * @since 2026.5.1-SNAPSHOT
 * */
open class InviteEvent(val invite: InviteEntity) : Event
