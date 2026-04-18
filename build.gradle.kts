import java.util.Properties

plugins {
    id("java")
    id("org.springframework.boot") version "3.4.4"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.liquibase.gradle") version "3.1.0"
    id("jacoco")
}

group = "ru.kpfu.itis.sorokin"
version = "1.0-SNAPSHOT"

val jakartaVersion: String by project
val postgresVersion: String by project
val springSecurityVersion: String by project

repositories {
    mavenCentral()
}

buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath("org.liquibase:liquibase-core:4.31.1")
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.postgresql:postgresql:$postgresVersion")
    implementation("org.springframework.security:spring-security-taglibs:${springSecurityVersion}")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-freemarker")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("org.springframework.boot:spring-boot-starter-aop")
//    implementation("javax.mail:javax.mail-api:1.6.2")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("org.liquibase:liquibase-core:4.31.1")
    liquibaseRuntime("org.liquibase:liquibase-core:4.31.1")
    liquibaseRuntime("org.liquibase:liquibase-groovy-dsl:4.0.1")
    liquibaseRuntime("org.postgresql:postgresql:$postgresVersion")
    liquibaseRuntime("org.apache.commons:commons-lang3:3.14.0")
    liquibaseRuntime("info.picocli:picocli:4.6.3")


    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.security:spring-security-test")
    testRuntimeOnly("net.bytebuddy:byte-buddy:1.17.8")
    testRuntimeOnly("net.bytebuddy:byte-buddy-agent:1.17.8")
}

val props = Properties()
props.load(file("src/main/resources/db/liquibase.properties").inputStream())

liquibase {
    activities.register("main") {
        arguments = mapOf(
            "changelogFile" to props.getProperty("change-log-file"),
            "url" to props.getProperty("url"),
            "username" to props.getProperty("username"),
            "password" to props.getProperty("password"),
            "driver" to props.getProperty("driver-class-name")
        )
    }
}



val jacocoExcludes = listOf(
    "**/ru/kpfu/itis/sorokin/dto/**",
    "**/ru/kpfu/itis/sorokin/model/**",
    "**/ru/kpfu/itis/sorokin/config/**"
)

tasks.withType<Test> {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(false)
        csv.required.set(false)
        html.outputLocation.set(layout.buildDirectory.dir("jacocoHtml"))
    }

    classDirectories.setFrom(files(classDirectories.files.map {
        fileTree(it).matching {
            exclude(jacocoExcludes)
        }
    }))
}

jacoco {
    toolVersion = "0.8.14"
    reportsDirectory.set(layout.buildDirectory.dir("jacoco"))
}

tasks.jacocoTestCoverageVerification {
    violationRules {
        rule {
            limit {
                minimum = BigDecimal.valueOf(0.1)
            }
        }
    }

    classDirectories.setFrom(files(classDirectories.files.map {
        fileTree(it).matching {
            exclude(jacocoExcludes)
        }
    }))
}