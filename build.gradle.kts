
plugins {
    java
    application
}

group = "uk.ac.kent"
version = "1.0.0-dev"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
//Run the main application
application {
    mainClass.set("com.application.Application")
}

//Run the backend only
tasks.register<JavaExec>("runBackend") {
    group = "application"
    description = "Run the backend application separately"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.backend.BackendApplication")
}

tasks.test {
    useJUnitPlatform()
}