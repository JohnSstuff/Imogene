plugins {
    `java-library`
}

group = "uk.ac.kent"
version = "1.0.0-dev"

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":Imogene-Gen"))
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}