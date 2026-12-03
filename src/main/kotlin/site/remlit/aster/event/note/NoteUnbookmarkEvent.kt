package site.remlit.aster.event.note

import site.remlit.aster.common.model.Note
import site.remlit.aster.common.model.User
import site.remlit.aster.db.entity.NoteEntity
import site.remlit.aster.db.entity.UserEntity

/**
 * Event for when a note is unbookmarked by a user
 *
 * @param note Note unbookmarked
 * @param user User who unbookmarked the note
 *
 * @since 2025.11.4.0-SNAPSHOT
 * */
class NoteUnbookmarkEvent(note: NoteEntity, user: UserEntity) : NoteInteractionEvent(note, user)
