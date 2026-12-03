package site.remlit.aster.event.instance

import site.remlit.aster.common.model.Instance
import site.remlit.aster.db.entity.InstanceEntity

/**
 * Event fired when an instance is discovered
 *
 * @since 2025.12.2.2-SNAPSHOT
 * */
class InstanceDiscoverEvent(instance: InstanceEntity) : InstanceEvent(instance)
