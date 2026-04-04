import java.util.Properties

plugins {
    id("java")
    id("org.springframework.boot") version "3.4.4"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.liquibase.gradle") version "3.1.0"
}

group = "ru.kpfu.itis.sorokin"
version = "1.0-SNAPSHOT"

//val springVersion: String by project
//val springDataVersion: String by project
//val hibernateVersion: String by project
val jakartaVersion: String by project
val postgresVersion: String by project
//val freemarkerVersion: String by project
//val hikariVersion: String by project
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
//    implementation("javax.mail:javax.mail-api:1.6.2")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("org.liquibase:liquibase-core:4.31.1")
    liquibaseRuntime("org.liquibase:liquibase-core:4.31.1")
    liquibaseRuntime("org.liquibase:liquibase-groovy-dsl:4.0.1")
    liquibaseRuntime("org.postgresql:postgresql:$postgresVersion")
    liquibaseRuntime("org.apache.commons:commons-lang3:3.14.0")
    liquibaseRuntime("info.picocli:picocli:4.6.3")
}

//application {
//    mainClass = "ru.kpfu.itis.sorokin.Main"
//}

tasks.test {
    useJUnitPlatform()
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