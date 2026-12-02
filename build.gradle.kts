plugins {
    java
    war // equivale a <packaging>war</packaging>
}

group = "com.github.gabriel"
version = "1.0-SNAPSHOT"

val tomcatVersion = "10.1.20" // equivale a <tomcat.version>

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8" // project.build.sourceEncoding
}

repositories {
    mavenCentral()
}

dependencies {
    // Jakarta Servlet API 6.0 (scope provided)
    providedCompile("jakarta.servlet:jakarta.servlet-api:6.0.0")

    // Jakarta Standard Tag Library (API 3.0) + implementação para Tomcat 10+
    implementation("jakarta.servlet.jsp.jstl:jakarta.servlet.jsp.jstl-api:3.0.0")
    implementation("org.glassfish.web:jakarta.servlet.jsp.jstl:3.0.1")

    // Tomcat embutido (Core e motor JSP Jasper)
    implementation("org.apache.tomcat.embed:tomcat-embed-core:$tomcatVersion")
    implementation("org.apache.tomcat.embed:tomcat-embed-jasper:$tomcatVersion")

    // Driver JDBC do MySQL (compatível com MySQL 8.0 LTS)
    implementation("com.mysql:mysql-connector-j:8.3.0")

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
