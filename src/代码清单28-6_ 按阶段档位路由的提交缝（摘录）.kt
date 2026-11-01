fun receiptsPhaseActSeam(
    store: SessionStore,
    tokens: TokenHolder,
    phase: ReportPhase,
    operator: String,
): suspend (FlowAction, List<String>, String?) -> List<FlowActionResult> {
  return { action, ids, reason ->
    try {
      val resp =
          receiptsApi(store, tokens)
              .receiptsActFlow(
                  phase = phase,
                  request =
                      FlowActionRequest(
                          ids = ids,
                          action = action,
                          `operator` = operator,
                          reason = reason,
                      ),
              )
      requireOk(resp)
      resp.body()
    } catch (e: AuthError) {
      throw e
    } catch (e: Exception) {
      throw AuthError.Unreachable(e)
    }
  }
}

/** 阶段档位 → 端点路由（swift switch phase 同位，收口一处便于测试与档位增补）。 */
private suspend fun ReceiptsApi.receiptsActFlow(
    phase: ReportPhase,
    request: FlowActionRequest,
): HttpResponse<List<FlowActionResult>> =
    when (phase) {
      ReportPhase.Review -> receiptsActFlowReview(request)
      ReportPhase.Approval -> receiptsActFlowApprove(request)
      ReportPhase.Issuance -> receiptsActFlowIssuance(request)
      ReportPhase.Archived -> receiptsActFlowArchived(request)
    }