import java.util.Locale

plugins {
    java
    application
    id("org.springframework.boot") version "4.0.0"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.graalvm.buildtools.native") version "0.11.3" apply true
}
application {
    mainClass.set("uk.ac.kent.imogenegaservice.ImogeneGaServiceApplication")
}
val springCloudVersion by extra("2025.1.0")

group = "uk.ac.kent"
version = "0.0.1-SNAPSHOT"
description = "Imogene-GA-Service"



repositories {
    mavenCentral()
}


dependencies {
    implementation(project(":Imogene-Gen"))
    implementation(project(":Imogene-GA"))
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
    compileOnly("org.projectlombok:lombok")
    testCompileOnly("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    //developmentOnly("org.springframework.boot:spring-boot-devtools")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("com.github.ben-manes.caffeine:caffeine:3.2.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:$springCloudVersion")
    }
}
tasks.withType<Test> {
    useJUnitPlatform()
}
tasks.bootBuildImage {
    var projectname = project.name.lowercase(Locale.getDefault())
    var projectVersion = project.version.toString().lowercase()
    imageName = "${projectname}:${projectVersion}"

    environment.set(mapOf(
        "BP_NATIVE_IMAGE" to "true",
        "BP_SPRING_AOT_ENABLED" to "true",
        "BP_JVM_CDS_ENABLED" to "true"
    ))
}