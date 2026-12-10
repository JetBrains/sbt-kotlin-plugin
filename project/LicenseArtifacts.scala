import java.nio.file.Files

import sbt.Keys.*
import sbt.{Compile, Def, File, Logger, taskKey, url}
import sbt.io.{IO, Using}
import sbt.io.syntax.fileToRichFile

import scala.jdk.CollectionConverters.*

/**
 * Packages the repository's complete MIT notice with the binary and source
 * plugin JARs and verifies their final contents.
 *
 * Both binary and source JARs receive the root `LICENSE` at
 * `META-INF/LICENSE`, and the POM declares the standard MIT metadata. The
 * verification task opens the generated artifacts and compares that entry
 * byte-for-byte with the source file, protecting the attribution notices as
 * well as the licence text.
 *
 * Delivery tracking: https://youtrack.jetbrains.com/issue/SCL-26549
 * Legal review: https://youtrack.jetbrains.com/issue/Legal-24407
 */
object LicenseArtifacts {

  private val LicenseEntry = "META-INF/LICENSE"

  lazy val settings: Seq[Def.Setting[?]] = packagingSettings ++ verificationSettings

  private lazy val packagingSettings: Seq[Def.Setting[?]] = Seq(
    licenses += ("MIT", url("https://opensource.org/license/mit/")),
    Compile / packageBin / mappings += (baseDirectory.value / "LICENSE") -> LicenseEntry,
    Compile / packageSrc / mappings += (baseDirectory.value / "LICENSE") -> LicenseEntry,
  )

  private def readUniqueJarEntry(artifact: File, entryName: String): Array[Byte] =
    Using.jarFile(false)(artifact) { jar =>
      val licenseEntries = jar.entries.asScala.filter(_.getName == entryName).toSeq
      require(licenseEntries.size == 1, s"Expected exactly one $entryName entry in $artifact, found ${licenseEntries.size}")
      val entryStream = jar.getInputStream(licenseEntries.head)
      try IO.readBytes(entryStream)
      finally entryStream.close()
    }

  //
  // Verification
  //

  val verifyLicenseArtifacts = taskKey[Unit]("Verifies the LICENSE embedded in the binary and source JARs")

  private lazy val verificationSettings: Seq[Def.Setting[?]] = Seq(
    verifyLicenseArtifacts := {
      val expectedLicense = Files.readAllBytes((baseDirectory.value / "LICENSE").toPath)
      verifyLicenseArtifact((Compile / packageBin).value, expectedLicense, streams.value.log)
      verifyLicenseArtifact((Compile / packageSrc).value, expectedLicense, streams.value.log)
    },
  )

  private def verifyLicenseArtifact(artifact: File, expectedLicense: Array[Byte], log: Logger): Unit = {
    val actualLicense = readUniqueJarEntry(artifact, LicenseEntry)
    require(
      java.util.Arrays.equals(expectedLicense, actualLicense),
      s"$LicenseEntry in $artifact does not match the repository LICENSE"
    )
    log.info(s"Verified $LicenseEntry in $artifact")
  }
}
