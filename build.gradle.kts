
plugins {
    java
    id("org.graalvm.buildtools.native") version "0.11.3" apply false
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



