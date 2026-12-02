package com.sdds.plugin.themebuilder

import com.android.build.gradle.AppExtension
import com.android.build.gradle.AppPlugin
import com.android.build.gradle.BaseExtension
import com.android.build.gradle.LibraryExtension
import com.android.build.gradle.LibraryPlugin
import com.android.build.gradle.internal.tasks.factory.dependsOn
import com.sdds.plugin.themebuilder.internal.ThemeBuilderTarget
import com.sdds.plugin.themebuilder.internal.ThemeBuilderTarget.Companion.isComposeOrAll
import com.sdds.plugin.themebuilder.internal.ThemeBuilderTarget.Companion.isViewSystemOrAll
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.artifacts.Configuration
import org.gradle.api.attributes.Attribute
import org.gradle.api.file.Directory
import org.gradle.api.file.RegularFile
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.findByType
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register
import java.io.File

/**
 * Плагин для генерации тем и токенов ДС
 * @author Малышев Александр on 09.02.2024
 */
internal class ThemeBuilderPlugin {

    internal fun configure(
        project: Project,
        themeExtension: () -> ThemeBuilderExtension?,
        componentsExtension: () -> ThemeBuilderExtension?,
    ) {
        val componentsZip = project.layout.buildDirectory.file("$COMPONENTS_PATH/components.zip")
        val paletteJson = project.layout.buildDirectory.file("$THEME_PATH/$PALETTE_JSON_NAME")
        project.configureSourceSets()

        val readUikitComposeApiMetaTask = project.registerUikitComposeApiMetaTask()
        val readUikitApiMetaTask = project.registerUikitApiMetaTask()

        project.afterEvaluate {
            val theme = themeExtension()
            val components = componentsExtension()
            val cleanExtension = theme ?: components
            if (cleanExtension != null) {
                project.registerClean(cleanExtension)
                project.registerCompareGeneratedTheme(cleanExtension)
            }

            if (theme != null) {
                val themeSources = ThemeSourceResolver(project.projectDir)
                    .resolve(theme.getThemeSourcesOrNull())
                val paletteFile = themeSources.paletteFile ?: paletteJson.get().asFile
                val fetchPaletteTask = if (themeSources.paletteFile == null) {
                    registerPaletteFetcher(
                        taskName = "fetchPalette",
                        paletteUrl = theme.paletteUrl,
                        paletteOutput = paletteJson,
                    )
                } else {
                    null
                }

                val unzipTasks = mutableListOf<TaskProvider<Copy>>()
                themeSources.sources.forEach { source ->
                    if (source is ThemeBuilderSource.LocalDirectory) {
                        return@forEach
                    }
                    val tenantId = source.tenant
                    val tenantIdForPath = if (tenantId.isEmpty()) "default" else tenantId.lowercase()
                    val themeZip = project.layout.buildDirectory.file("$THEME_PATH/$tenantIdForPath/theme.zip")

                    val unzipThemeTask = registerFetchAndUnzipTheme(
                        source = source,
                        themeOutputZip = themeZip,
                        themeId = tenantId,
                        fetchPaletteTask = fetchPaletteTask,
                    )
                    unzipTasks.add(unzipThemeTask)
                }

                registerThemeBuilder(
                    extension = theme,
                    unzipThemeTasks = unzipTasks,
                    dependOnPreBuild = theme.autoGenerate,
                    themeSources = themeSources,
                    paletteFile = paletteFile,
                )
            }

            if (components != null) {
                val compileClasspath = listOf(
                    "debugCompileClasspath",
                    "releaseCompileClasspath",
                    "compileClasspath",
                ).firstNotNullOfOrNull { project.configurations.findByName(it) }
                if (compileClasspath != null) {
                    readUikitComposeApiMetaTask.configureUikitComposeApiMetaTask(compileClasspath)
                    readUikitApiMetaTask.configureUikitApiMetaTask(compileClasspath)
                }
                val componentsInput = registerFetchAndUnzipComponents(components, componentsZip)
                componentsInput?.let {
                    registerComponentsBuilder(
                        extension = components,
                        componentsInput = it,
                        readUikitComposeApiMetaTask = readUikitComposeApiMetaTask,
                        readUikitApiMetaTask = readUikitApiMetaTask,
                    )
                }
            }
        }
    }

    private fun Project.registerComponentsBuilder(
        extension: ThemeBuilderExtension,
        componentsInput: ComponentsInput,
        readUikitComposeApiMetaTask: TaskProvider<UikitComposeApiMetaTask>,
        readUikitApiMetaTask: TaskProvider<UikitApiMetaTask>,
    ) {
        fun register(taskName: String, target: ThemeBuilderTarget?) = registerGenerateComponentsTask(
            taskName = taskName,
            target = target,
            extension = extension,
            componentsInput = componentsInput,
            readUikitComposeApiMetaTask = readUikitComposeApiMetaTask,
            readUikitApiMetaTask = readUikitApiMetaTask,
        )

        val generateComponents = register("generateComponents", extension.target)
        if (extension.autoGenerate) {
            tasks.matching { task -> task.name == "preBuild" }.configureEach {
                dependsOn(generateComponents)
            }
        }

        // Пер-платформенные таски — см. комментарий в registerThemeBuilder: сиблинги для внешнего
        // вызывающего, не участвуют в preBuild.
        val target = extension.target
        if (target?.isComposeOrAll == true) {
            register("generateComposeComponents", ThemeBuilderTarget.COMPOSE)
        }
        if (target?.isViewSystemOrAll == true) {
            register("generateViewComponents", ThemeBuilderTarget.VIEW_SYSTEM)
        }
    }

    private fun Project.registerUikitComposeApiMetaTask() = tasks.register(
        "readUikitComposeApiMeta",
        UikitComposeApiMetaTask::class.java,
    ) {
        group = TASK_GROUP
        outputFile.set(layout.buildDirectory.file("$COMPONENTS_PATH/uikit-compose-api-meta.json"))
    }

    private fun TaskProvider<UikitComposeApiMetaTask>.configureUikitComposeApiMetaTask(
        compileClasspath: Configuration,
    ) {
        configure {
            metaClasspath.from(
                compileClasspath.artifactFiles("jar"),
                compileClasspath.artifactFiles("android-java-res"),
            )
        }
    }

    private fun Project.registerUikitApiMetaTask() = tasks.register(
        "readUikitApiMeta",
        UikitApiMetaTask::class.java,
    ) {
        group = TASK_GROUP
        outputFile.set(layout.buildDirectory.file("$COMPONENTS_PATH/uikit-api-meta.json"))
    }

    private fun TaskProvider<UikitApiMetaTask>.configureUikitApiMetaTask(compileClasspath: Configuration) {
        configure {
            metaClasspath.from(
                compileClasspath.artifactFiles("jar"),
                compileClasspath.artifactFiles("android-java-res"),
            )
        }
    }

    private fun Configuration.artifactFiles(artifactType: String) = incoming.artifactView {
        attributes {
            attribute(
                Attribute.of("artifactType", String::class.java),
                artifactType,
            )
        }
        isLenient = true
    }.files

    private fun Project.registerClean(extension: ThemeBuilderExtension): TaskProvider<CleanThemeTask> {
        return project.tasks.register<CleanThemeTask>("cleanTheme") {
            group = TASK_GROUP
            outputDirPath.set(extension.outputLocation.getSourcePath(extension.multiplatform))
            outputResDirPath.set(extension.outputLocation.getResourcePath(extension.multiplatform))
            packageName.set(extension.ktPackage ?: DEFAULT_KT_PACKAGE)
        }
    }

    private fun Project.registerCompareGeneratedTheme(
        extension: ThemeBuilderExtension,
    ): TaskProvider<CompareGeneratedThemeTask> {
        return project.tasks.register<CompareGeneratedThemeTask>("compareGeneratedTheme") {
            group = TASK_GROUP
            description = "Сравнивает сгенерированные ресурсы темы с эталонным снимком (--baseline=<каталог>)"
            outputResDirPath.set(extension.outputLocation.getResourcePath())
            projectDir.set(project.layout.projectDirectory)
            baselineDir.convention("")
            reportLimit.convention(50)
        }
    }

    private fun Project.registerFetchAndUnzipComponents(
        extension: ThemeBuilderExtension,
        outputZip: Provider<RegularFile>,
    ): ComponentsInput? {
        val source = extension.componentSource
            ?: run {
                logger.warn("componentSource not specified")
                return null
            }
        return when (source) {
            is ThemeBuilderSource.LocalDirectory -> ComponentsInput(
                componentsDir = project.layout.dir(project.provider { source.directory }),
                dependsOnTask = null,
            )
            is ThemeBuilderSource.NameAndVersion, is ThemeBuilderSource.Url -> {
                val fetchComponentsTask = registerFileFetcher(
                    taskName = "fetchComponents",
                    url = getComponentsUrl(source),
                    output = outputZip,
                )
                val unzipTask = registerUnzip(
                    taskName = "unpackComponentFiles",
                    zipFile = outputZip,
                    outputPath = COMPONENTS_PATH,
                    dependsOnTask = fetchComponentsTask,
                )
                ComponentsInput(componentsDir = getComponentsDir(), dependsOnTask = unzipTask)
            }
        }
    }

    /**
     * Директория с конфигами компонентов и таска, которую нужно дождаться перед генерацией — `null` для
     * локального `.sdds/components`, где fetch/unzip не регистрируются.
     */
    private data class ComponentsInput(
        val componentsDir: Provider<Directory>,
        val dependsOnTask: Any?,
    )

    private fun Project.registerFetchAndUnzipTheme(
        themeOutputZip: Provider<RegularFile>,
        source: ThemeBuilderSource,
        themeId: String,
        fetchPaletteTask: TaskProvider<FetchFileTask>?,
    ): TaskProvider<Copy> {
        val themeIdPathToken = if (themeId.isEmpty()) "default" else themeId.lowercase()

        val fetchThemeTask = registerFileFetcher(
            taskName = "fetchTheme$themeId",
            url = getThemeUrl(source),
            output = themeOutputZip,
            dependsOnTask = fetchPaletteTask,
        )
        val unzipTask = registerUnzip(
            taskName = "unpackThemeFiles$themeId",
            zipFile = themeOutputZip,
            outputPath = "$THEME_PATH$themeIdPathToken",
            dependsOnTask = fetchThemeTask,
        )
        return unzipTask
    }

    @Suppress("LongParameterList")
    private fun Project.registerGenerateComponentsTask(
        taskName: String,
        target: ThemeBuilderTarget?,
        extension: ThemeBuilderExtension,
        componentsInput: ComponentsInput,
        readUikitComposeApiMetaTask: TaskProvider<UikitComposeApiMetaTask>,
        readUikitApiMetaTask: TaskProvider<UikitApiMetaTask>,
    ): TaskProvider<GenerateComponentsTask> {
        val task = project.tasks.register<GenerateComponentsTask>(taskName) {
            group = TASK_GROUP
            componentsDir.set(componentsInput.componentsDir)
            outputDirPath.set(extension.outputLocation.getSourcePath(extension.multiplatform))
            outputResDirPath.set(extension.outputLocation.getResourcePath(extension.multiplatform))
            packageName.set(extension.ktPackage ?: DEFAULT_KT_PACKAGE)
            val projectDirProperty = objects.directoryProperty()
                .apply { set(layout.projectDirectory) }
            projectDir.set(projectDirProperty)
            dimensionsConfig.set(extension.dimensionsConfig)
            resourcesPrefixConfig.set(getResourcePrefixConfig(extension))
            themeName.set(extension.componentSource?.themeName)
            namespace.set(getProjectNameSpace())
            this.target.set(target)
            componentsMetaStyleClass.set(extension.componentsMetaStyleClass)
            multiplatform.set(extension.multiplatform)
            uikitComposeApiMetaFile.set(readUikitComposeApiMetaTask.flatMap { it.outputFile })
            uikitApiMetaFile.set(readUikitApiMetaTask.flatMap { it.outputFile })
        }
        task.dependsOn(readUikitComposeApiMetaTask, readUikitApiMetaTask)
        componentsInput.dependsOnTask?.let { dependency -> task.configure { dependsOn(dependency) } }
        finalizeWithSpotless(task)
        return task
    }

    /**
     * Форматирует сгенерированный код через `spotlessApply`, если он зарегистрирован в модуле.
     *
     * `finalizedBy` запускает `spotlessApply` автоматически после генерации; отдельный `mustRunAfter`
     * на всех `spotless*`-тасках нужен, потому что сам `finalizedBy` не устраивает Gradle как
     * объявленная зависимость для его же проверки "implicit dependency" — `spotlessKotlin` читает
     * `src/main/kotlin` целиком, включая только что сгенерированные файлы, и без `mustRunAfter`,
     * заявленного со стороны spotless-таски, Gradle считает порядок недетерминированным и падает.
     */
    private fun Project.finalizeWithSpotless(generateTask: TaskProvider<out Task>) {
        generateTask.configure { finalizedBy(tasks.matching { it.name == "spotlessApply" }) }
        tasks.matching { it.name.startsWith("spotless") }.configureEach { mustRunAfter(generateTask) }
    }

    private fun Project.registerThemeBuilder(
        extension: ThemeBuilderExtension,
        unzipThemeTasks: List<Any>,
        dependOnPreBuild: Boolean,
        themeSources: ThemeBuilderSources,
        paletteFile: File,
    ) {
        val themeFiles = getThemeFiles(themeSources)

        fun register(taskName: String, target: ThemeBuilderTarget?) = registerThemeGenerator(
            taskName = taskName,
            target = target,
            extension = extension,
            paletteFile = paletteFile,
            metaFile = themeFiles.metaFile,
            tenants = themeFiles.tenants,
            colorFiles = themeFiles.colorFiles,
            typographyFiles = themeFiles.typographyFiles,
            fontFiles = themeFiles.fontFiles,
            shadowFiles = themeFiles.shadowFiles,
            spacingFiles = themeFiles.spacingFiles,
            gradientFiles = themeFiles.gradientFiles,
            shapeFiles = themeFiles.shapeFiles,
            unzipTasks = unzipThemeTasks,
            themeName = themeSources.baseAlias,
        )

        val generateThemeTask = register("generateTheme", extension.target)
        if (dependOnPreBuild) {
            tasks.named("preBuild").dependsOn(generateThemeTask)
        }

        // Пер-платформенные таски — для внешнего вызывающего (CLI platform-delegate), который просит
        // конкретную платформу и должен получить понятную ошибку "task not found", если модуль её не
        // конфигурировал, а не молчаливую генерацию не той платформы. Не участвуют в preBuild.
        val target = extension.target
        if (target?.isComposeOrAll == true) {
            register("generateComposeTheme", ThemeBuilderTarget.COMPOSE)
        }
        if (target?.isViewSystemOrAll == true) {
            register("generateViewTheme", ThemeBuilderTarget.VIEW_SYSTEM)
        }
    }

    private fun Project.configureSourceSets() {
        plugins.all {
            when (this) {
                is AppPlugin -> project.extensions.getByType(AppExtension::class)
                    .configureSourceSets()

                is LibraryPlugin -> project.extensions.getByType(LibraryExtension::class)
                    .configureSourceSets()
            }
        }
    }

    private fun getThemeUrl(source: ThemeBuilderSource): String {
        return getSourceUrl(source, BASE_THEME_URL)
    }

    private fun getComponentsUrl(source: ThemeBuilderSource): String {
        return getSourceUrl(source, BASE_COMPONENT_CONFIG_URL)
    }

    private fun getSourceUrl(source: ThemeBuilderSource, baseUrl: String): String {
        return when (source) {
            is ThemeBuilderSource.NameAndVersion -> {
                if (source.remoteName.isEmpty() || source.version.isEmpty()) {
                    throw GradleException(
                        "Theme name and version should not be empty: " +
                            "name=${source.remoteName} version=${source.version}",
                    )
                }
                "$baseUrl${source.remoteName}/${source.version}.zip"
            }

            is ThemeBuilderSource.Url -> {
                if (source.url.isEmpty()) {
                    throw GradleException("Source url should not be empty: url=${source.url}")
                }
                source.url
            }

            is ThemeBuilderSource.LocalDirectory -> throwLocalSourceUrl(source)
        }
    }

    private fun throwLocalSourceUrl(source: ThemeBuilderSource.LocalDirectory): String {
        throw GradleException("Local theme source should not be used as remote url: ${source.directory.path}")
    }

    private fun Project.getThemeFiles(themeSources: ThemeBuilderSources): ThemeFiles {
        val tenants = mutableListOf<String>()
        val colorFiles = mutableListOf<File>()
        val gradientFiles = mutableListOf<File>()
        val typographyFiles = mutableListOf<File>()
        val fontFiles = mutableListOf<File>()
        val shapeFiles = mutableListOf<File>()
        val shadowFiles = mutableListOf<File>()
        val spacingFiles = mutableListOf<File>()
        var metaFile: File? = null

        themeSources.sources.forEach { source ->
            tenants.add(source.tenant)
            val sourceFiles = getThemeFiles(source)
            if (metaFile == null) {
                metaFile = sourceFiles.metaFile
            }
            colorFiles.add(sourceFiles.colorFile)
            gradientFiles.add(sourceFiles.gradientFile)
            typographyFiles.add(sourceFiles.typographyFile)
            fontFiles.add(sourceFiles.fontFile)
            shapeFiles.add(sourceFiles.shapeFile)
            shadowFiles.add(sourceFiles.shadowFile)
            spacingFiles.add(sourceFiles.spacingFile)
        }

        return ThemeFiles(
            metaFile = requireNotNull(metaFile),
            tenants = tenants,
            colorFiles = colorFiles,
            typographyFiles = typographyFiles,
            fontFiles = fontFiles,
            shadowFiles = shadowFiles,
            spacingFiles = spacingFiles,
            gradientFiles = gradientFiles,
            shapeFiles = shapeFiles,
        )
    }

    private fun Project.getThemeFiles(source: ThemeBuilderSource): ThemeSourceFiles {
        return when (source) {
            is ThemeBuilderSource.LocalDirectory -> ThemeSourceFiles.fromDirectory(source.directory)
            is ThemeBuilderSource.NameAndVersion,
            is ThemeBuilderSource.Url,
            -> {
                val themeIdPathToken = if (source.tenant.isEmpty()) "default" else source.tenant.lowercase()
                ThemeSourceFiles.fromDirectory(file("build/$THEME_PATH$themeIdPathToken"))
            }
        }
    }

    private fun Project.getComponentConfigFile(fileName: String): Provider<RegularFile> {
        return layout.buildDirectory.file("$COMPONENTS_PATH/$fileName")
    }

    private fun Project.getComponentsDir(): Provider<Directory> {
        return layout.buildDirectory.dir(COMPONENTS_PATH)
    }

    private fun Project.registerUnzip(
        taskName: String,
        zipFile: Provider<RegularFile>,
        outputPath: String,
        dependsOnTask: Any,
    ): TaskProvider<Copy> {
        return project.tasks.register<Copy>(taskName) {
            group = TASK_GROUP
            from(zipTree(zipFile.get().asFile))
            into(layout.buildDirectory.dir(outputPath))
            dependsOn(dependsOnTask)
        }
    }

    private fun Project.registerFileFetcher(
        taskName: String,
        url: String,
        output: Provider<RegularFile>,
        dependsOnTask: Any? = null,
    ): TaskProvider<FetchFileTask> {
        return project.tasks.register<FetchFileTask>(taskName) {
            group = TASK_GROUP
            this.url.set(url)
            file.set(output)
            failMessage.set("Can't fetch file")
            dependsOnTask?.let { dependsOn(it) }
        }
    }

    private fun Project.registerPaletteFetcher(
        taskName: String,
        paletteUrl: String,
        paletteOutput: Provider<RegularFile>,
    ): TaskProvider<FetchFileTask> {
        return project.tasks.register<FetchFileTask>(taskName) {
            group = TASK_GROUP
            url.set(paletteUrl)
            file.set(paletteOutput)
            failMessage.set("Can't fetch palette")
        }
    }

    @Suppress("SpreadOperator", "LongParameterList")
    private fun Project.registerThemeGenerator(
        taskName: String,
        target: ThemeBuilderTarget?,
        extension: ThemeBuilderExtension,
        paletteFile: File,
        metaFile: File,
        unzipTasks: List<Any>,
        tenants: List<String>,
        colorFiles: List<File>,
        typographyFiles: List<File>,
        fontFiles: List<File>,
        shadowFiles: List<File>,
        spacingFiles: List<File>,
        gradientFiles: List<File>,
        shapeFiles: List<File>,
        themeName: String,
    ): TaskProvider<GenerateThemeTask> {
        return project.tasks.register<GenerateThemeTask>(taskName) {
            group = TASK_GROUP
            this.paletteFile.fileValue(paletteFile)
            this.metaFile.fileValue(metaFile)
            this.themeTenants.set(tenants)
            this.themeName.set(themeName)
            this.colorFiles.setFrom(colorFiles)
            this.typographyFiles.setFrom(typographyFiles)
            this.fontFiles.setFrom(fontFiles)
            this.shadowFiles.setFrom(shadowFiles)
            this.spacingFiles.setFrom(spacingFiles)
            this.gradientFiles.setFrom(gradientFiles)
            this.shapeFiles.setFrom(shapeFiles)

            packageName.set(extension.ktPackage ?: DEFAULT_KT_PACKAGE)
            this.target.set(target)
            resourcesPrefixConfig.set(getResourcePrefixConfig(extension))
            viewThemeParents.set(extension.viewThemeParents)
            viewShapeAppearanceConfig.set(extension.viewShapeAppearanceConfig)
            generatorMode.set(extension.mode)
            val projectDirProperty = objects.directoryProperty()
                .apply { set(layout.projectDirectory) }
            projectDir.set(projectDirProperty)
            outputDirPath.set(extension.outputLocation.getSourcePath(extension.multiplatform))
            outputResDirPath.set(extension.outputLocation.getResourcePath(extension.multiplatform))
            namespace.set(getProjectNameSpace())
            dimensionsConfig.set(extension.dimensionsConfig)
            defaultThemeTypography.set(extension.defaultThemeTypography)
            ignoreDisabledTokens.set(extension.ignoreDisabledTokens)
            useDefaultFonts.set(extension.useDefaultFonts)
            multiplatform.set(extension.multiplatform)
            dependsOn(*unzipTasks.toTypedArray())
        }.also { finalizeWithSpotless(it) }
    }

    private fun Project.getResourcePrefixConfig(extension: ThemeBuilderExtension): ResourcePrefixConfig {
        return extension.resourcesPrefix?.let {
            ResourcePrefixConfig(
                resourcePrefix = it,
                shouldGenerateResPrefixStyle = true,
            )
        } ?: ResourcePrefixConfig(
            resourcePrefix = project.getDefaultResourcePrefix(),
            shouldGenerateResPrefixStyle = false,
        )
    }

    private fun BaseExtension.configureSourceSets() {
        this.sourceSets.maybeCreate("main").res.apply {
            srcDir(OutputLocation.BUILD.getResourcePath())
            srcDir(OutputLocation.SRC.getResourcePath())
        }
        this.sourceSets.maybeCreate("main").kotlin.apply {
            srcDir(OutputLocation.BUILD.getSourcePath())
            srcDir(OutputLocation.SRC.getSourcePath())
        }
    }

    private fun Project.getDefaultResourcePrefix(): String {
        return getBaseExtension()?.resourcePrefix.orEmpty()
    }

    private fun Project.getProjectNameSpace(): String {
        return getBaseExtension()?.namespace.orEmpty()
    }

    private fun Project.getBaseExtension() = extensions.findByType<AppExtension>()
        ?: extensions.findByType<LibraryExtension>()

    private fun OutputLocation.getSourcePath(multiplatform: Boolean = false): String =
        when (this) {
            OutputLocation.BUILD -> BUILD_OUTPUT_PATH
            OutputLocation.SRC -> if (multiplatform) CMP_OUTPUT_PATH else SRC_OUTPUT_PATH
        }

    private fun OutputLocation.getResourcePath(multiplatform: Boolean = false): String =
        when (this) {
            OutputLocation.BUILD -> BUILD_OUTPUT_RESOURCE_PATH
            OutputLocation.SRC -> if (multiplatform) CMP_OUTPUT_RESOURCE_PATH else SRC_OUTPUT_RESOURCE_PATH
        }

    private enum class TokenValueFile(val fileName: String) {
        COLORS("android_color.json"),
        TYPOGRAPHY("android_typography.json"),
        FONTS("android_fontFamily.json"),
        SHADOWS("android_shadow.json"),
        SPACING("android_spacing.json"),
        GRADIENTS("android_gradient.json"),
        SHAPES("android_shape.json"),
    }

    private data class ThemeFiles(
        val metaFile: File,
        val tenants: List<String>,
        val colorFiles: List<File>,
        val typographyFiles: List<File>,
        val fontFiles: List<File>,
        val shadowFiles: List<File>,
        val spacingFiles: List<File>,
        val gradientFiles: List<File>,
        val shapeFiles: List<File>,
    )

    private data class ThemeSourceFiles(
        val metaFile: File,
        val colorFile: File,
        val typographyFile: File,
        val fontFile: File,
        val shadowFile: File,
        val spacingFile: File,
        val gradientFile: File,
        val shapeFile: File,
    ) {
        companion object {
            fun fromDirectory(directory: File): ThemeSourceFiles =
                ThemeSourceFiles(
                    metaFile = directory.resolve(META_JSON_NAME),
                    colorFile = directory.resolveAndroidFile(TokenValueFile.COLORS),
                    typographyFile = directory.resolveAndroidFile(TokenValueFile.TYPOGRAPHY),
                    fontFile = directory.resolveAndroidFile(TokenValueFile.FONTS),
                    shadowFile = directory.resolveAndroidFile(TokenValueFile.SHADOWS),
                    spacingFile = directory.resolveAndroidFile(TokenValueFile.SPACING),
                    gradientFile = directory.resolveAndroidFile(TokenValueFile.GRADIENTS),
                    shapeFile = directory.resolveAndroidFile(TokenValueFile.SHAPES),
                )

            private fun File.resolveAndroidFile(fileType: TokenValueFile): File =
                resolve("android/${fileType.fileName}")
        }
    }

    private companion object {
        const val TASK_GROUP = "theme-builder"
        const val DEFAULT_KT_PACKAGE = "com.ds.builder"
        const val BUILD_OUTPUT_RESOURCE_PATH = "build/generated/theme-builder-res"
        const val BUILD_OUTPUT_PATH = "build/generated/theme-builder"
        const val SRC_OUTPUT_RESOURCE_PATH = "src/main/theme-builder-res"
        const val SRC_OUTPUT_PATH = "src/main/kotlin"

        // Мультиплатформенный (CMP) режим: код и ресурсы кладутся в commonMain,
        // откуда KMP и compose-resources подхватывают их конвенционально
        // (src/commonMain/kotlin и src/commonMain/composeResources сканируются по умолчанию).
        const val CMP_OUTPUT_RESOURCE_PATH = "src/commonMain/composeResources"
        const val CMP_OUTPUT_PATH = "src/commonMain/kotlin"

        const val THEME_PATH = "theme-builder/theme"
        const val COMPONENTS_PATH = "theme-builder/components"
        const val META_JSON_NAME = "meta.json"
        const val PALETTE_JSON_NAME = "palette.json"

        const val BASE_THEME_URL =
            "https://github.com/salute-developers/theme-converter/raw/main/themes/"

        const val BASE_COMPONENT_CONFIG_URL =
            "file://localhost/Users/22584197/work/theme-converter/components/"
//            "https://github.com/salute-developers/theme-converter/raw/main/components/"
    }
}
