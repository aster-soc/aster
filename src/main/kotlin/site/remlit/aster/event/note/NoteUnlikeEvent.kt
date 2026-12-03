package site.remlit.aster.event.note

import site.remlit.aster.common.model.Note
import site.remlit.aster.common.model.User
import site.remlit.aster.db.entity.NoteEntity
import site.remlit.aster.db.entity.UserEntity

/**
 * Event for when a note is unliked by a user
 *
 * @param note Note liked
 * @param user User who liked the note
 *
 * @since 2025.9.1.1-SNAPSHOT
 * */
class NoteUnlikeEvent(note: NoteEntity, user: UserEntity) : NoteInteractionEvent(note, user)
