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
	id("org.springframework.boot") version "4.0.6"
	id("io.spring.dependency-management") version "1.1.7"
	id("org.flywaydb.flyway") version "11.14.1"
}

group = "com.ec"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

flyway {
	url = "jdbc:postgresql://localhost:5432/myapp"
	user = "appuser"
	password = "123456"
	driver = "org.postgresql.Driver"
	locations = arrayOf("classpath:db/migration")
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-amqp")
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
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.2")
	compileOnly("org.projectlombok:lombok")
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	implementation("org.postgresql:postgresql")
	// Ensure H2 driver available for development/accidental H2 URL picks
	runtimeOnly("com.h2database:h2:2.2.220")
	annotationProcessor("org.projectlombok:lombok")
	annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
	testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
	testImplementation("org.springframework.boot:spring-boot-starter-amqp-test")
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
	// H2 for fast in-memory unit tests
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

// E2E test source set for live HTTP end-to-end tests
sourceSets.create("e2eTest") {
	java.srcDir("src/e2eTest/java")
	resources.srcDir("src/e2eTest/resources")
}

configurations {
	named("e2eTestImplementation") { extendsFrom(configurations.named("testImplementation").get()) }
	named("e2eTestRuntimeOnly") { extendsFrom(configurations.named("testRuntimeOnly").get()) }
}

dependencies {
    "e2eTestImplementation"("io.rest-assured:rest-assured:5.4.0")
    "e2eTestImplementation"("io.rest-assured:json-path:5.4.0")
    "e2eTestImplementation"("io.rest-assured:json-schema-validator:5.1.1")
}

// Register the e2eTest task
val e2eTest by tasks.registering(Test::class) {
	description = "Runs end-to-end API tests against a running backend instance (use BASE_URL env var)."
	group = "verification"
	testClassesDirs = sourceSets["e2eTest"].output.classesDirs
	classpath = sourceSets["e2eTest"].runtimeClasspath
	useJUnitPlatform()
	// Allow overriding base URL via -PbaseUrl or BASE_URL env var
	systemProperty("baseUrl", (project.findProperty("baseUrl") as String?) ?: System.getenv("BASE_URL") ?: "http://localhost:8081")
	// Always run (do not cache) to ensure live checks happen
	outputs.upToDateWhen { false }
}

tasks.withType<Test> {
	useJUnitPlatform()
}

// Ensure bootRun uses explicit Postgres DB when running from Gradle
tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
	// protect against test resources or env vars leaking an H2 URL into runtime
	systemProperty("spring.datasource.url", "jdbc:postgresql://localhost:5432/myapp")
	// ensure correct credentials when running locally via Gradle
	systemProperty("spring.datasource.username", "appuser")
	systemProperty("spring.datasource.password", "123456")
	// avoid colliding with other local processes on 8080
	systemProperty("server.port", "8081")
}
