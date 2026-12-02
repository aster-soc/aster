package site.remlit.aster.event.report

import site.remlit.aster.common.model.Report
import site.remlit.aster.db.entity.ReportEntity

/**
 * Event for when a report is deleted
 *
 * @since 2025.11.4.0-SNAPSHOT
 * */
class ReportDeleteEvent(report: ReportEntity) : ReportEvent(report)
