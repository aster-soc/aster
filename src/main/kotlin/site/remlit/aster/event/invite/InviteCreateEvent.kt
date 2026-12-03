package site.remlit.aster.event.invite

import site.remlit.aster.common.model.Invite
import site.remlit.aster.db.entity.InviteEntity

/**
 * Event for when an invite is created
 *
 * @param invite Created invite
 *
 * @since 2026.5.1-SNAPSHOT
 * */
class InviteCreateEvent(invite: InviteEntity) : InviteEvent(invite)
