plugins {
    `java-library`
    id("io.spring.dependency-management")
}
java { toolchain { languageVersion = JavaLanguageVersion.of(21) } }
dependencyManagement { imports { mavenBom("org.springframework.boot:spring-boot-dependencies:3.3.4") } }
dependencies {
    api("org.springframework.boot:spring-boot-starter-web")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
tasks.withType<Test> { useJUnitPlatform() }
