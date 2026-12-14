[![Version](https://index.scala-lang.org/jetbrains/sbt-kotlin-plugin/sbt-kotlin-plugin/latest.svg)](https://index.scala-lang.org/jetbrains/sbt-kotlin-plugin/sbt-kotlin-plugin)

# sbt-kotlin-plugin

Compile Kotlin source code using sbt.

The plugin is cross-published to:

| sbt Version             | Published          |
|:-----------------------:|:------------------:|
| 1.x (sbt 1.6+ required) | :white_check_mark: |
| 2                       | :white_check_mark: |

## Attribution

`sbt-kotlin-plugin` started off as a fork of [kotlin-plugin](https://github.com/pfn/kotlin-plugin) but has been
completely revamped with time and now shares almost no code with the original repository. We thank the original
authors and maintainers for their work.

## Requirements
`sbt-kotlin-plugin` requires sbt 1.6 or later. Earlier sbt versions are not supported and will
result in exceptions being thrown at runtime. This is because the plugin depends on specific
functionality first shipped with sbt 1.6.

The plugin runs inside the sbt process and requires JDK 17 or later. This applies both to
building this repository and to builds that use the plugin. It does not constrain the JVM target
of projects compiled through the plugin; configure `kotlincJvmTarget` for that target.

## Usage

* Insert into project/plugins.sbt:
```sbt
addSbtPlugin("org.jetbrains.scala" % "sbt-kotlin-plugin" % "<version>")
```
* Enable plugin for your project:
```sbt
lazy val myProject = project.in(file(".")).enablePlugins(KotlinPlugin)
```
* If necessary, add `kotlinLib("stdlib")`, it is not included by default.
  * Loading standard kotlin libraries and plugins: use `kotlinLib(NAME)` as
    above to load standard kotlin modules provided by JetBrains. For JetBrains
    kotlin compiler plugins, use `kotlinPlugin(NAME)` (e.g.
    `kotlinPlugin("android-extensions")`). The difference is that the latter
    marks the module as a `compile-internal` dependency and will be excluded
    from the final build product.
  * Any other libraries can be loaded using the normal `libraryDependencies`
    mechanism. Compiler plugins should be added as a normal `libraryDependency`
    but specified to be `% "compile-internal"`
* If a non-standard Classpath key needs to be added to the kotlin compile step,
  it can be added using the `kotlinClasspath(KEY)` function
  * For example, to compile with the android platform using `android-sdk-plugin`:
    `kotlinClasspath(Compile, bootClasspath in Android)`

## Options

* `kotlincPluginOptions`: specifies options to pass to kotlin compiler plugins.
  Use `val plugin = KotlinPluginOptions(PLUGINID)` and
  `plugin.option(KEY, VALUE)` to populate this setting
* `kotlinSource`: specifies kotlin source directory, defaults to
  `src/main/kotlin` and `src/test/kotlin`
* `kotlinVersion`: specifies versions of kotlin compiler and libraries to use,
   defaults to `1.3.50`
* `kotlincOptions`: options to pass to the kotlin compiler
* `kotlincJvmTarget`: specifies JVM target version for building, defaults to `1.6`
* `kotlinLib(LIB)`: load a standard kotlin library, for example
  `kotlinLib("stdlib")`; the library will utilize the version specified in
  `kotlinVersion`
  plugin

### Examples

* See the [test cases](src/sbt-test/kotlin) for this plugin

## Development

Run `verifyPostAssembly` for each sbt target to check the runtime JDK requirement
and the MIT licence in the binary and source JARs.
