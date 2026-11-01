package io.xr.harness

import io.xr.lab.shared.models.FlowAction
import io.xr.lab.shared.models.FlowStatus

enum class ReportPhase {
  Review,
  Approval,
  Issuance,
  Archived,
}

val ReportPhase.flowStatus: FlowStatus
  get() =
      when (this) {
        ReportPhase.Review -> FlowStatus.review
        ReportPhase.Approval -> FlowStatus.approval
        ReportPhase.Issuance -> FlowStatus.issuance
        ReportPhase.Archived -> FlowStatus.archived
      }

/** 阶段页标题。 */
val ReportPhase.phaseTitle: String
  get() =
      when (this) {
        ReportPhase.Review -> "报告审核"
        ReportPhase.Approval -> "报告批准"
        ReportPhase.Issuance -> "报告发放"
        ReportPhase.Archived -> "报告归档"
      }

/** 操作按钮文案（submit 语义；家族 submitLabel 同款）。 */
val ReportPhase.submitLabel: String
  get() =
      when (this) {
        ReportPhase.Review -> "审核通过"
        ReportPhase.Approval -> "批准"
        ReportPhase.Issuance -> "发放"
        ReportPhase.Archived -> "归档完成"
      }