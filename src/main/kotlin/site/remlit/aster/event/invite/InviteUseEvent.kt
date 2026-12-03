package site.remlit.aster.event.invite

import site.remlit.aster.common.model.Invite
import site.remlit.aster.db.entity.InviteEntity

/**
 * Event for when an invite is used
 *
 * @param invite Used invite
 *
 * @since 2026.5.1-SNAPSHOT
 * */
class InviteUseEvent(invite: InviteEntity) : InviteEvent(invite)
