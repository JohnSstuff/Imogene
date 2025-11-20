rootProject.name = "Imogene"
include("app")
include("Imogene-GA")
include("Imogene-Gen")
include("Imogene-Gen-Service")
include("Imogene-GA-Service")
include("Imogene-Backend")
include("imogene-eurekaserver")
include("imogene-gateway")
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention").version("1.0.0")
}