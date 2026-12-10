package org.jetbrains.sbt.kotlin

import org.jetbrains.sbt.kotlin.Keys.*
import sbt.Keys.*
import sbt.plugins.JvmPlugin
import sbt.{Def, Keys as _, *}
import sbtcompat.PluginCompat.*
import xsbti.FileConverter

object KotlinPlugin extends AutoPlugin {
  JdkRequirements.requireRuntimeJdk17()

  override def trigger = noTrigger

  override def requires: Plugins = JvmPlugin

  override def projectConfigurations: Seq[Configuration] = KotlinInternal :: Nil

  private def kotlinScriptCompilerDeps(kotlinVer: String, provided: Boolean) = {
    if (KotlinVersion(kotlinVer) <= KotlinVersion("1.3.21")) {
      val kotlinScriptRuntime = "org.jetbrains.kotlin" % "kotlin-script-runtime" % kotlinVer
      val dependency = if (provided) kotlinScriptRuntime % Provided else kotlinScriptRuntime
      Seq(dependency)
    } else {
      val kotlinScriptingCompilerEmbeddable = "org.jetbrains.kotlin" % "kotlin-scripting-compiler-embeddable" % kotlinVer
      val dependency = if (provided) kotlinScriptingCompilerEmbeddable % Provided else kotlinScriptingCompilerEmbeddable
      Seq(
        kotlinScriptingCompilerEmbeddable % KotlinInternal.name,
        dependency
      )
    }
  }

  override def projectSettings: Seq[Def.Setting[?]] = Seq(
    autoScalaLibrary := false,
    crossPaths := false,
    libraryDependencies ++= Seq(
      "org.jetbrains.kotlin" % "kotlin-compiler-embeddable" % kotlinVersion.value % KotlinInternal.name
    ) ++ kotlinScriptCompilerDeps(kotlinVersion.value, kotlinRuntimeProvided.value),
    KotlinInternal / managedClasspath := Def.uncached {
      implicit val converter: FileConverter = fileConverter.value
      ClasspathsCompat.managedJars(KotlinInternal, classpathTypes.value, update.value)
    },
    kotlinVersion := "1.3.50",
    kotlincJvmTarget := "1.6",
    kotlinRuntimeProvided := false,
    kotlincOptions := Nil,
    kotlincPluginOptions := Nil,
    watchSources ++= Def.uncached {
      val kotlinSources = "*.kt" || "*.kts"
      (Compile / sourceDirectories).value.flatMap(d => (d ** kotlinSources).get()) ++
        (Test / sourceDirectories).value.flatMap(d => (d ** kotlinSources).get())
    }
  ) ++ inConfig(Compile)(kotlinCompileSettings) ++
    inConfig(Test)(kotlinCompileSettings)

  //noinspection ScalaWeakerAccess
  // public to allow kotlin compile in other configs beyond Compile and Test
  val kotlinCompileSettings = List(
    unmanagedSourceDirectories += kotlinSource.value,
    unmanagedSources / includeFilter := ("*.java" | "*.kt" | "*.kts"),
    kotlincOptions := kotlincOptions.value,
    kotlincJvmTarget := kotlincJvmTarget.value,
    kotlinModuleName := {
      val name = moduleName.value
      val config = configuration.value match {
        case Compile => "main"
        case Test => "test"
        case c => c.name
      }
      s"$name.$config"
    },
    kotlincPluginOptions := kotlincPluginOptions.value,
    compileIncremental := Def.uncached(CompileIncrementalCompat.compileIncrementalTaskImpl.value),
    kotlinSource := sourceDirectory.value / "kotlin"
  ) ++ RemoteCache.remoteCacheSettings
}
