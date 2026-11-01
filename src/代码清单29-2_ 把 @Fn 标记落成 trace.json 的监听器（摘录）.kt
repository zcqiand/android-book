class HarnessTraceListener : TestExecutionListener {

  private val rows = mutableListOf<Array<String>>() // [test, fns_csv, inert_bool]
  private var enabled = false
  private lateinit var projectRoot: Path

  override fun testPlanExecutionStarted(plan: TestPlan) {
    val flag = System.getProperty(TRACE_FLAG) ?: System.getenv(TRACE_FLAG)
    enabled = "true".equals(flag, ignoreCase = true)
    projectRoot = Paths.get("").toAbsolutePath().normalize()
  }

  override fun executionFinished(ident: TestIdentifier, result: TestExecutionResult) {
    if (!enabled || !ident.isTest) return
    rows.add(toRow(ident, inert = false))
  }

  override fun executionSkipped(ident: TestIdentifier, reason: String) {
    if (!enabled || !ident.isTest) return
    rows.add(toRow(ident, inert = true))
  }

  override fun testPlanExecutionFinished(plan: TestPlan) {
    if (!enabled) return
    val out = projectRoot.resolve(TRACE_FILE)
    Files.createDirectories(out.parent)
    Files.write(out, render().toByteArray(StandardCharsets.UTF_8))
  }

  private fun toRow(ident: TestIdentifier, inert: Boolean): Array<String> =
      arrayOf(locatePath(ident), if (inert) "" else joinFns(ident), inert.toString())

  companion object {
    private const val TRACE_FLAG = "harness.trace"
    private const val TRACE_FILE = ".state/trace.json"
  }
}