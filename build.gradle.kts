plugins {
	java
	jacoco
	id("org.springframework.boot") version "4.2.0"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.netflixclone"
version = "0.1.0-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

extra["springModulithVersion"] = "2.2.0"
val springdocVersion = "3.2.1"

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-flyway")
	implementation("org.springframework.boot:spring-boot-starter-mail")
	implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("org.springframework.security:spring-security-crypto")
	implementation("org.springframework.security:spring-security-oauth2-jose")
	implementation("org.flywaydb:flyway-database-postgresql")
	implementation("org.springframework.modulith:spring-modulith-starter-core")
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$springdocVersion")
	runtimeOnly("org.postgresql:postgresql")
	runtimeOnly("org.springframework.modulith:spring-modulith-actuator")
	runtimeOnly("org.springframework.modulith:spring-modulith-runtime")

	testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
	testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
	testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
	testImplementation("org.springframework.boot:spring-boot-starter-security-test")
	testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testImplementation("org.springframework.boot:spring-boot-testcontainers")
	testImplementation("org.springframework.modulith:spring-modulith-starter-test")
	testImplementation("com.tngtech.archunit:archunit-junit5:1.5.1")
	testImplementation("org.testcontainers:testcontainers-junit-jupiter")
	testImplementation("org.testcontainers:testcontainers-postgresql")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyManagement {
	imports {
		mavenBom("org.springframework.modulith:spring-modulith-bom:${property("springModulithVersion")}")
	}
}

// Yerel test hesabı yalnızca `local` profilinde oluşur. Paketlenen jar ve testler bu profili açmaz.
// Ortam değişkeni veya komut satırı bir profil verdiyse o geçerlidir, `local` eklenmez.
tasks.bootRun {
	val givenProfile = providers.systemProperty("spring.profiles.active")
		.orElse(providers.environmentVariable("SPRING_PROFILES_ACTIVE"))
	systemProperty("spring.profiles.active", givenProfile.getOrElse("local"))
}

// Hızlı TDD döngüsü: `./gradlew test` yalnızca Docker gerektirmeyen testleri çalıştırır.
// Testcontainers ile gerçek bağımlılık başlatan testler @Tag("integration") taşır
// ve `./gradlew integrationTest` ile çalışır. `./gradlew check` ikisini birden çalıştırır.
tasks.test {
	useJUnitPlatform {
		excludeTags("integration")
	}
}

val integrationTest = tasks.register<Test>("integrationTest") {
	description = "Docker gerektiren testleri (Testcontainers) çalıştırır."
	group = "verification"
	testClassesDirs = sourceSets.test.get().output.classesDirs
	classpath = sourceSets.test.get().runtimeClasspath
	useJUnitPlatform {
		includeTags("integration")
		excludeTags("exercise")
	}
	shouldRunAfter(tasks.test)
	// CatalogImagesTest and CatalogPreviewsTest compare the manifests with the database.
	inputs.files("scripts/catalog-images/manifest.json", "scripts/catalog-images/previews.json")
	// Each fork starts its own PostgreSQL container and application contexts.
	maxParallelForks = 2
}

// Bilinen ve henüz çözülmemiş yarış durumlarının testleri; çözülene kadar kırmızıdır, bu yüzden `check` çalıştırmaz.
// Çözülen testten @Tag("exercise") silinir ve test `check` içine girer. Bkz. docs/learning.
tasks.register<Test>("exercises") {
	description = "Çözülmeyi bekleyen yarış durumu alıştırmalarını çalıştırır."
	group = "verification"
	testClassesDirs = sourceSets.test.get().output.classesDirs
	classpath = sourceSets.test.get().runtimeClasspath
	useJUnitPlatform {
		includeTags("exercise")
	}
}

tasks.check {
	dependsOn(integrationTest)
}

tasks.jacocoTestReport {
	executionData.setFrom(fileTree(layout.buildDirectory).include("jacoco/*.exec"))
	reports {
		xml.required = true
		html.required = true
	}
}
