package site.remlit.aster.event.note

import site.remlit.aster.common.model.Note
import site.remlit.aster.common.model.User
import site.remlit.aster.db.entity.NoteEntity
import site.remlit.aster.db.entity.UserEntity

/**
 * Event for when a note is bookmarked by a user
 *
 * @param note Note bookmarked
 * @param user User who bookmarked the note
 *
 * @since 2025.11.4.0-SNAPSHOT
 * */
class NoteBookmarkEvent(note: NoteEntity, user: UserEntity) : NoteInteractionEvent(note, user)
