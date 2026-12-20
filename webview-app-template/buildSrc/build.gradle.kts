plugins { `kotlin-dsl` }
repositories { google(); mavenCentral(); gradlePluginPortal() }
dependencies { implementation("org.json:json:20240303"); testImplementation(kotlin("test")) }
tasks.test { useJUnitPlatform() }
