plugins {
    id("java")
    application
}

group = "uk.ac.kent"
version = "1.0.0-dev"

repositories {
    mavenCentral()
}
application {
    mainClass.set("uk.ac.kent.application.Application")
}

//Run the backend only
tasks.register<JavaExec>("runBackend") {
    group = "application"
    description = "Run the backend application separately"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("uk.ac.kent.backend.BackendApplication")
}
dependencies {
    implementation(project(":Imogene-Gen"))
    implementation(project(":Imogene-GA"))
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}