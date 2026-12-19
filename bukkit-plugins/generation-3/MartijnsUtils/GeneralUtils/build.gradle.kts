repositories {
    mavenCentral()
}

plugins {
    id("java-library")
}

dependencies {
    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")
    testCompileOnly("org.projectlombok:lombok:1.18.48")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.48")
    // Dependencies
    compileOnly("org.jetbrains:annotations:26.1.0")
    compileOnly("org.json:json:20261213")
    compileOnly("org.yaml:snakeyaml:2.2")
}
