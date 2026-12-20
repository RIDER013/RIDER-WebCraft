import org.json.JSONObject
import java.io.File

plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
val configFile = rootProject.file("app-config.json")
val config = ConfigTools.validate(configFile.readText())
val appName = config.getString("appName")
val packageId = config.getString("applicationId")
val versionNameValue = config.getString("versionName")
val versionCodeValue = config.getInt("versionCode")
val color = config.getString("themeColor")
val features = config.optJSONObject("features") ?: JSONObject()
val permissions = config.optJSONObject("permissions") ?: JSONObject()
val ads = config.optJSONObject("ads") ?: JSONObject()

android {
    namespace = "com.template.webview"
    compileSdk = 35
    defaultConfig { applicationId = packageId; minSdk = 24; targetSdk = 35; versionCode = versionCodeValue; versionName = versionNameValue }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    sourceSets["main"].assets.srcDir(rootProject.file("app-config-assets"))
    applicationVariants.all { resValue("string", "app_name", appName); resValue("color", "theme_color", color) }
}
tasks.register("copyAppConfig") {
    doLast { val out = rootProject.file("app-config-assets"); out.mkdirs(); configFile.copyTo(File(out, "app-config.json"), overwrite = true) }
}
tasks.named("preBuild").configure { dependsOn("copyAppConfig") }
tasks.register("validateGeneratedManifest") {
    doLast {
        val manifest = file("src/main/AndroidManifest.xml")
        var xml = manifest.readText()
        val optional = buildString {
            if (permissions.optBoolean("camera")) append("<uses-permission android:name=\"android.permission.CAMERA\"/><uses-feature android:name=\"android.hardware.camera\" android:required=\"false\"/>")
            if (permissions.optBoolean("microphone")) append("<uses-permission android:name=\"android.permission.RECORD_AUDIO\"/>")
            if (permissions.optBoolean("location")) append("<uses-permission android:name=\"android.permission.ACCESS_FINE_LOCATION\"/>")
        }
        xml = xml.replace("<!-- OPTIONAL_PERMISSIONS -->", optional)
        if (ads.optBoolean("enabled")) xml = xml.replace("</application>", "<meta-data android:name=\"com.google.android.gms.ads.APPLICATION_ID\" android:value=\"__ADMOB_ID__\"/></application>").replace("__ADMOB_ID__", config.optString("adMobAppId", "ca-app-pub-3940256099942544~3347511713"))
        javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
        manifest.writeText(xml)
    }
}
tasks.named("preBuild").configure { dependsOn("validateGeneratedManifest") }
dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    if (ads.optBoolean("enabled")) implementation("com.google.android.gms:play-services-ads:23.6.0")
    testImplementation("junit:junit:4.13.2")
}
