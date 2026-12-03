package site.remlit.aster.event.note

import site.remlit.aster.common.model.Note
import site.remlit.aster.common.model.User
import site.remlit.aster.db.entity.NoteEntity
import site.remlit.aster.db.entity.UserEntity

/**
 * Event for when a note is repeated by a user
 *
 * @param repeat Repeat note
 * @param note Note repeated
 * @param user Author of repeat note
 *
 * @since 2025.11.2.0-SNAPSHOT
 * */
class NoteRepeatEvent(val repeat: NoteEntity, note: NoteEntity, user: UserEntity) : NoteInteractionEvent(note, user)
