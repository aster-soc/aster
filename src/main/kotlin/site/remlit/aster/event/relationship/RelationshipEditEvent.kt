package site.remlit.aster.event.relationship

import site.remlit.aster.db.entity.RelationshipEntity

/**
 * Event fired when a relationship is edited
 *
 * @since 2026.1.3.0-SNAPSHOT
 * */
class RelationshipEditEvent(relationship: RelationshipEntity) : RelationshipEvent(relationship)
