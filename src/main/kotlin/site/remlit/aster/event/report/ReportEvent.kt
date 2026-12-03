package site.remlit.aster.event.report

import site.remlit.aster.common.model.Report
import site.remlit.aster.db.entity.ReportEntity
import site.remlit.effekt.Event

/**
 * Event relating to reports
 *
 * @since 2025.11.4.0-SNAPSHOT
 * */
open class ReportEvent(val report: ReportEntity) : Event
