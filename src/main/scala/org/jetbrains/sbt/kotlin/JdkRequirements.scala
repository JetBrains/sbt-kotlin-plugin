package org.jetbrains.sbt.kotlin

private[kotlin] object JdkRequirements {
  private val MinimumFeatureVersion = 17

  def requireRuntimeJdk17(): Unit =
    requireRuntimeJdk(runtimeFeatureVersion(System.getProperty("java.specification.version")))

  private[kotlin] def requireRuntimeJdk(featureVersion: Int): Unit =
    require(
      featureVersion >= MinimumFeatureVersion,
      s"sbt-kotlin-plugin requires JDK $MinimumFeatureVersion or later, found JDK $featureVersion"
    )

  private[kotlin] def runtimeFeatureVersion(specificationVersion: String): Int =
    specificationVersion.stripPrefix("1.").takeWhile(_.isDigit).toInt
}
