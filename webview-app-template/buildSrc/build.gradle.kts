plugins { `kotlin-dsl` }
repositories { google(); mavenCentral(); gradlePluginPortal() }
dependencies { implementation("org.json:json:20240303"); testImplementation("junit:junit:4.13.2") }
tasks.test { useJUnit() }
