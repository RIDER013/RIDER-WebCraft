import org.json.JSONObject
import java.io.File
import java.awt.Color
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import java.util.Properties

plugins { id("com.android.application") }
val configFile = rootProject.file("app-config.json")
val config = ConfigTools.validate(configFile.readText())
val appName = config.getString("appName")
val packageId = config.getString("applicationId")
val versionNameValue = config.getString("versionName")
val versionCodeValue = config.getInt("versionCode")
val color = config.getString("themeColor")
val splashColor = config.optJSONObject("splash")?.optString("backgroundColor", color) ?: color
val permissions = config.optJSONObject("permissions") ?: JSONObject()
val ads = config.optJSONObject("ads") ?: JSONObject()

android {
    namespace = "com.template.webview"
    compileSdk = 35
    buildFeatures { resValues = true }
    defaultConfig { applicationId = packageId; minSdk = 24; targetSdk = 35; versionCode = versionCodeValue; versionName = versionNameValue; resValue("string", "app_name", ConfigTools.escapeAndroidString(appName)); resValue("color", "theme_color", color); resValue("color", "splash_background", splashColor) }
    signingConfigs {
        create("release") {
            val props = Properties()
            val propsFile = rootProject.file("keystore.properties")
            if (propsFile.exists()) propsFile.inputStream().use { props.load(it) }
            val keystorePath = System.getenv("ANDROID_KEYSTORE_PATH") ?: props.getProperty("storeFile")
            storeFile = keystorePath?.let { file(it) }
            storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD") ?: props.getProperty("storePassword")
            keyAlias = System.getenv("ANDROID_KEY_ALIAS") ?: props.getProperty("keyAlias")
            keyPassword = System.getenv("ANDROID_KEY_PASSWORD") ?: props.getProperty("keyPassword")
        }
    }
    buildTypes { release { isMinifyEnabled = false; signingConfig = signingConfigs.getByName("release") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    sourceSets["main"].assets.directories.add(rootProject.file("app-config-assets").absolutePath)
    sourceSets["main"].manifest.srcFile(layout.buildDirectory.file("generated/templateManifest/AndroidManifest.xml"))
}
tasks.register("copyAppConfig") {
    doLast { val out = rootProject.file("app-config-assets"); out.mkdirs(); configFile.copyTo(File(out, "app-config.json"), overwrite = true) }
}
tasks.register("validateGeneratedManifest") {
    val sourceManifest = file("src/main/AndroidManifest.xml")
    val outputManifest = layout.buildDirectory.file("generated/templateManifest/AndroidManifest.xml")
    inputs.file(sourceManifest); outputs.file(outputManifest)
    doLast {
        var xml = sourceManifest.readText()
        val optional = buildString {
            if (permissions.optBoolean("camera")) append("<uses-permission android:name=\"android.permission.CAMERA\"/><uses-feature android:name=\"android.hardware.camera\" android:required=\"false\"/>")
            if (permissions.optBoolean("microphone")) append("<uses-permission android:name=\"android.permission.RECORD_AUDIO\"/><uses-feature android:name=\"android.hardware.microphone\" android:required=\"false\"/>")
            if (permissions.optBoolean("location")) append("<uses-permission android:name=\"android.permission.ACCESS_FINE_LOCATION\"/><uses-feature android:name=\"android.hardware.location\" android:required=\"false\"/>")
        }
        xml = xml.replace("<!-- OPTIONAL_PERMISSIONS -->", optional)
        if (ads.optBoolean("enabled")) {
            val id = config.optString("adMobAppId", "ca-app-pub-3940256099942544~3347511713")
            xml = xml.replace("</application>", "<meta-data android:name=\"com.google.android.gms.ads.APPLICATION_ID\" android:value=\"$id\"/></application>")
        }
        if (permissions.optBoolean("camera") && (config.optJSONObject("features")?.optBoolean("fileUpload", true) != false)) {
            val provider = """<provider android:name="androidx.core.content.FileProvider" android:authorities="$packageId.fileprovider" android:exported="false" android:grantUriPermissions="true"><meta-data android:name="android.support.FILE_PROVIDER_PATHS" android:resource="@xml/webview_file_paths"/></provider>"""
            xml = xml.replace("</application>", "$provider</application>")
        }
        javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
        val out = outputManifest.get().asFile; out.parentFile.mkdirs(); out.writeText(xml)
    }
}
tasks.named("preBuild").configure { dependsOn("copyAppConfig", "validateGeneratedManifest", "generateIcons") }
tasks.register("generateIcons") {
    val source = rootProject.file("branding/icon.png")
    outputs.dir(file("src/main/res"))
    doLast {
        val image = if (source.exists()) ImageIO.read(source) else null
        if (source.exists() && image == null) error("branding/icon.png must be a valid PNG image")
        if (image != null && (image.width != image.height || image.width < 512)) error("branding/icon.png must be square and at least 512x512")
        val base = image ?: BufferedImage(512,512,BufferedImage.TYPE_INT_ARGB).apply {
            val g=createGraphics(); g.color=Color.decode(color); g.fillRect(0,0,512,512)
            g.color=Color.WHITE; g.fillRoundRect(96,96,320,320,64,64); g.color=Color.decode(color)
            g.fillRect(150,170,212,24); g.fillRect(150,244,212,24); g.fillRect(150,318,212,24); g.dispose()
        }
        val densities = mapOf("mdpi" to 48, "hdpi" to 72, "xhdpi" to 96, "xxhdpi" to 144, "xxxhdpi" to 192)
        densities.forEach { (density,size) ->
            val dir=file("src/main/res/mipmap-$density"); dir.mkdirs()
            val scaled=BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB); val g=scaled.createGraphics()
            g.drawImage(base,0,0,size,size,null); g.dispose(); ImageIO.write(scaled,"png",File(dir,"ic_launcher.png"))
            ImageIO.write(scaled,"png",File(dir,"ic_launcher_round.png"))
        }
        val foregroundDir=file("src/main/res/drawable-nodpi"); foregroundDir.mkdirs(); ImageIO.write(base,"png",File(foregroundDir,"ic_launcher_foreground.png"))
        val any=file("src/main/res/mipmap-anydpi-v26"); any.mkdirs()
        File(any,"ic_launcher.xml").writeText("<adaptive-icon xmlns:android=\"http://schemas.android.com/apk/res/android\"><background android:drawable=\"@color/theme_color\"/><foreground android:drawable=\"@drawable/ic_launcher_foreground\"/></adaptive-icon>")
        File(any,"ic_launcher_round.xml").writeText("<adaptive-icon xmlns:android=\"http://schemas.android.com/apk/res/android\"><background android:drawable=\"@color/theme_color\"/><foreground android:drawable=\"@drawable/ic_launcher_foreground\"/></adaptive-icon>")
        val showLogo = config.optJSONObject("splash")?.optBoolean("showLogo", true) ?: true
        val splashIcon = if (showLogo) "@mipmap/ic_launcher" else "@drawable/splash_empty"
        val values = file("src/main/res/values"); values.mkdirs()
        File(values, "template_splash.xml").writeText("<resources><style name=\"Theme.App.Starting\" parent=\"Theme.SplashScreen\"><item name=\"windowSplashScreenBackground\">@color/splash_background</item><item name=\"windowSplashScreenAnimatedIcon\">$splashIcon</item><item name=\"postSplashScreenTheme\">@style/AppTheme</item></style></resources>")
        listOf(File(any, "ic_launcher.xml"), File(any, "ic_launcher_round.xml"), File(values, "template_splash.xml")).forEach {
            javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(it)
        }
    }
}
dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("com.google.android.gms:play-services-ads:23.6.0")
    testImplementation("junit:junit:4.13.2")
}
