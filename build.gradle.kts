plugins {
    // Active le langage Java
    java

    // Permet de créer une application Spring Boot
    id("org.springframework.boot") version "4.2.0"

    // Gère les versions des dépendances Spring
    id("io.spring.dependency-management") version "1.1.7"
}

// Identité de notre projet
group = "com.AppliBanque"
version = "0.0.1-SNAPSHOT"

// Utilise Java 25
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

// Indique où télécharger les bibliothèques
repositories {
    mavenCentral()
}

dependencies {

    // ========================================
    // 1. SPRING BOOT ET API REST
    // ========================================

    implementation("org.springframework.boot:spring-boot-starter")

    implementation("org.springframework.boot:spring-boot-starter-web")

    implementation("org.springframework.boot:spring-boot-starter-logging")

    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Documentation Swagger / OpenAPI
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1")

    // Génération des identifiants uniques ULID
    implementation("com.github.f4b6a3:ulid-creator:5.2.3")


    // ========================================
    // 2. PERSISTANCE ET BASE DE DONNÉES
    // ========================================

    // Spring JDBC
    implementation("org.springframework.boot:spring-boot-starter-jdbc")

    // Driver PostgreSQL
    runtimeOnly("org.postgresql:postgresql")

    // Gestion des migrations de la base de données
    implementation("org.springframework.boot:spring-boot-starter-liquibase")

    // Spring Data JPA
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")


    // ========================================
    // 3. INTERFACE WEB - TP5
    // ========================================

    // Moteur de templates Thymeleaf
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")


    // ========================================
    // 4. AUTHENTIFICATION ET SÉCURITÉ - TP6
    // ========================================

    // Spring Security
    implementation("org.springframework.boot:spring-boot-starter-security")

    // Version commune des bibliothèques JWT
    val jwtVersion = "0.12.6"

    // API de création et de validation des JWT
    implementation("io.jsonwebtoken:jjwt-api:$jwtVersion")

    // Implémentation de JWT
    runtimeOnly("io.jsonwebtoken:jjwt-impl:$jwtVersion")

    // Sérialisation et désérialisation JSON
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:$jwtVersion")


    // ========================================
    // 5. TESTS AUTOMATISÉS
    // ========================================

    testImplementation("org.springframework.boot:spring-boot-starter-test")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")

    // Tests d'authentification et d'autorisation
    testImplementation("org.springframework.security:spring-security-test")

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Permet d'exécuter les tests JUnit 5
tasks.withType<Test> {
    useJUnitPlatform()
}