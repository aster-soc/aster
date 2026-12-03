package site.remlit.aster.event.note

import site.remlit.aster.common.model.Note
import site.remlit.aster.db.entity.NoteEntity

/**
 * Event for when a note is created
 *
 * @since 2025.9.1.0-SNAPSHOT
 * */
class NoteCreateEvent(note: NoteEntity) : NoteEvent(note)
