buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath("org.flywaydb:flyway-database-postgresql:11.14.1")
    }
}

plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.flywaydb.flyway") version "11.14.1"
}

group = "com.ec"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(27)
    }
}

repositories {
    mavenCentral()
}

val flywayUrl = providers.environmentVariable("FLYWAY_URL")
    .orElse(providers.environmentVariable("SPRING_DATASOURCE_URL"))
    .orElse("jdbc:postgresql://localhost:5432/myapp")
val flywayUser = providers.environmentVariable("FLYWAY_USER")
    .orElse(providers.environmentVariable("SPRING_DATASOURCE_USERNAME"))
    .orElse("appuser")
val flywayPassword = providers.environmentVariable("FLYWAY_PASSWORD")
    .orElse(providers.environmentVariable("SPRING_DATASOURCE_PASSWORD"))
    .orElse(providers.environmentVariable("POSTGRES_PASSWORD"))
    .orElse("")

flyway {
    url = flywayUrl.get()
    user = flywayUser.get()
    password = flywayPassword.get()
    driver = "org.postgresql.Driver"
    locations = arrayOf("classpath:db/migration")
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-rabbitmq")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.springframework.boot:spring-boot-starter-elasticsearch")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-kafka")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("org.springframework.boot:spring-boot-starter-quartz")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-websocket")
    implementation("com.google.firebase:firebase-admin:9.1.1")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.0")
    compileOnly("org.projectlombok:lombok")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    implementation("org.postgresql:postgresql")
    runtimeOnly("com.h2database:h2:2.2.220")
    annotationProcessor("org.projectlombok:lombok")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
    testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
    testImplementation("org.springframework.boot:spring-boot-starter-rabbitmq-test")
    testImplementation("org.springframework.boot:spring-boot-starter-cache-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-redis-test")
    testImplementation("org.springframework.boot:spring-boot-starter-elasticsearch-test")
    testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
    testImplementation("org.springframework.boot:spring-boot-starter-kafka-test")
    testImplementation("org.springframework.boot:spring-boot-starter-quartz-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-websocket-test")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("com.h2database:h2:2.2.220")
    testImplementation("org.testcontainers:testcontainers-elasticsearch")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-kafka")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.testcontainers:testcontainers-rabbitmq")
    testCompileOnly("org.projectlombok:lombok")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testAnnotationProcessor("org.projectlombok:lombok")
}

// E2E test source set for live HTTP end-to-end tests.
sourceSets.create("e2eTest") {
    java.srcDir("src/e2eTest/java")
    resources.srcDir("src/e2eTest/resources")
}

configurations {
    named("e2eTestImplementation") {
        extendsFrom(configurations.named("testImplementation").get())
    }
    named("e2eTestRuntimeOnly") {
        extendsFrom(configurations.named("testRuntimeOnly").get())
    }
}

dependencies {
    "e2eTestImplementation"("io.rest-assured:rest-assured:5.4.0")
    "e2eTestImplementation"("io.rest-assured:json-path:5.4.0")
    "e2eTestImplementation"("io.rest-assured:json-schema-validator:5.1.1")
}

val e2eTest by tasks.registering(Test::class) {
    description = "Runs end-to-end API tests against a running backend instance (use BASE_URL env var)."
    group = "verification"
    testClassesDirs = sourceSets["e2eTest"].output.classesDirs
    classpath = sourceSets["e2eTest"].runtimeClasspath
    useJUnitPlatform()
    systemProperty(
        "baseUrl",
        (project.findProperty("baseUrl") as String?) ?: System.getenv("BASE_URL") ?: "http://localhost:8081"
    )
    outputs.upToDateWhen { false }
}

tasks.withType<Test> {
    useJUnitPlatform()
    environment(
        "JWT_SECRET",
        System.getenv("JWT_SECRET") ?: "test-only-jwt-signing-secret-not-for-deployment"
    )
}
