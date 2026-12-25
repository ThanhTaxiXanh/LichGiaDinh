plugins { kotlin("jvm") }

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":calendar-engine"))
    testImplementation("junit:junit:4.13.2")
}
