import sbt.{Def, Logger, taskKey}
import sbt.Keys.streams

/**
 * Verifies requirements that apply to the assembled plugin distribution.
 *
 * The plugin runs inside the sbt process, so both contributors and consumers
 * must run sbt on JDK 17 or later. This does not constrain the JVM target of
 * projects compiled through the plugin.
 *
 * Delivery tracking: https://youtrack.jetbrains.com/issue/SCL-26549
 */
object Verification {

  private val MinimumJdkFeatureVersion = 17
  private val verifyJdkRuntime = taskKey[Unit]("Verifies the JDK runtime requirement")

  val verifyPostAssembly = taskKey[Unit]("Verifies the assembled plugin's runtime and artifact requirements")

  val settings: Seq[Def.Setting[?]] = Seq(
    verifyJdkRuntime := {
      verifyJdkRequirement(streams.value.log)
    },
    verifyPostAssembly := (LicenseArtifacts.verifyLicenseArtifacts dependsOn verifyJdkRuntime).value,
  )

  private def verifyJdkRequirement(log: Logger): Unit = {
    val featureVersion = runtimeJdkFeatureVersion
    require(
      featureVersion >= MinimumJdkFeatureVersion,
      s"JDK $MinimumJdkFeatureVersion or later is required to run sbt-kotlin-plugin, found JDK $featureVersion"
    )
    log.info(s"Verified JDK $featureVersion runtime requirement")
  }

  private def runtimeJdkFeatureVersion: Int =
    sys.props("java.specification.version").stripPrefix("1.").takeWhile(_.isDigit).toInt
}
