plugins {
    id("org.springframework.boot") version "4.1.1" apply false
}

// Общие настройки для всех трех сервисов
subprojects {
    apply(plugin = "java")
    apply(plugin = "checkstyle")
    apply(plugin = "jacoco")
    if (name != "shared") {
        apply(plugin = "org.springframework.boot")
    }

    group = "ru.hse"
    version = "1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }

    configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    dependencies {
        "implementation"(
            platform("org.springframework.boot:spring-boot-dependencies:4.1.1")
        )
        "implementation"("org.springframework.boot:spring-boot-starter-webmvc")

        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }

    tasks.withType<org.springframework.boot.gradle.tasks.bundling.BootJar>() {
        archiveFileName = "${project.name}.jar"
    }

    configure<JacocoPluginExtension> {
        toolVersion = "0.8.15"
    }

    tasks.named<Test>("test") {
        finalizedBy("jacocoTestReport")
    }

    tasks.named<JacocoReport>("jacocoTestReport") {
        dependsOn("test")
        reports {
            html.required = true
            xml.required = true
            csv.required = false
        }
    }

    tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
        dependsOn("test")
        violationRules {
            rule {
                limit {
                    minimum = "0.60".toBigDecimal()
                }
            }
        }
    }


    val sunChecks = configurations.detachedConfiguration(
        dependencies.create("com.puppycrawl.tools:checkstyle:14.1.0")
    ).apply {
        isTransitive = false
    }

    val checkstyleConfig = layout.buildDirectory.file("checkstyle/sun_checks.xml")

    configure<CheckstyleExtension> {
        toolVersion = "14.1.0"
        config = resources.text.fromFile(checkstyleConfig.get().asFile)
        isShowViolations = true
        isIgnoreFailures = false
        maxWarnings = 0
    }

    val prepareCheckstyleConfig = tasks.register("prepareCheckstyleConfig") {
        inputs.files(sunChecks)
        outputs.file(checkstyleConfig)
        doLast {
            val standardConfig = resources.text
                .fromArchiveEntry(sunChecks, "sun_checks.xml")
                .asString()
            val projectConfig = standardConfig
                .replace(
                    "<module name=\"HideUtilityClassConstructor\"/>",
                    """<module name="HideUtilityClassConstructor">
                        <property name="ignoreAnnotatedBy"
                                  value="SpringBootApplication"/>
                    </module>"""
                )
                // Комментарии пишем через //, поэтому Javadoc-правила выключены.
                .replace(
                    Regex("<module name=\"(Missing|Invalid)?Javadoc\\w*\"\\s*/>"),
                    ""
                )
                // Параметры конструктора называются так же, как поля.
                .replace(
                    "<module name=\"HiddenField\"/>",
                    """<module name="HiddenField">
                        <property name="ignoreConstructorParameter"
                                  value="true"/>
                    </module>"""
                )
                // Числа в тестах описывают ожидаемое поведение.
                .replace(
                    "<module name=\"Checker\">",
                    """<module name="Checker">
                        <module name="SuppressionSingleFilter">
                            <property name="checks" value="DesignForExtension"/>
                            <property name="files"
                                      value="[/\\](OrderService|PaymentService)\.java$"/>
                        </module> 
                        <module name="SuppressionSingleFilter">
                            <property name="checks" value="MagicNumber"/>
                            <property name="files" value="[/\\]src[/\\]test[/\\]"/>
                        </module>"""
                )
            checkstyleConfig.get().asFile.apply {
                parentFile.mkdirs()
                writeText(projectConfig)
            }
        }
    }

    tasks.withType<Checkstyle>().configureEach {
        dependsOn(prepareCheckstyleConfig)
        reports {
            html.required = true
            xml.required = false
        }
    }
}
