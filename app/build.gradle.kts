import org.json.JSONObject
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.File
import java.util.Properties
import javax.imageio.ImageIO
import com.template.webview.ConfigTools

plugins { id("com.android.application") }
val generatedIconsDir = layout.buildDirectory.dir("generated/res/launcherIcons").get().asFile
val configFile = rootProject.file("app-config.json")
val config = ConfigTools.validate(configFile.readText())
val appName = config.getString("appName")
val packageId = config.getString("applicationId")
val versionNameValue = config.getString("versionName")
val versionCodeValue = config.getInt("versionCode")
val themeColor = config.getString("themeColor")
val splashColor = config.optJSONObject("splash")?.optString("backgroundColor", themeColor) ?: themeColor
val permissions = config.optJSONObject("permissions") ?: JSONObject()
val ads = config.optJSONObject("ads") ?: JSONObject()
val adsEnabled = ads.optBoolean("enabled", false)

android {
    namespace = "com.template.webview"
    compileSdk = 35
    buildFeatures { resValues = true }
    defaultConfig {
        applicationId = packageId
        minSdk = 24
        targetSdk = 35
        versionCode = versionCodeValue
        versionName = versionNameValue
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        resValue("string", "app_name", ConfigTools.escapeAndroidString(appName))
        resValue("color", "theme_color", themeColor)
        resValue("color", "splash_background", splashColor)
    }
    sourceSets["main"].assets.srcDir(rootProject.file("app-config-assets"))
    sourceSets["main"].res.srcDir(generatedIconsDir)
    sourceSets["main"].manifest.srcFile(layout.buildDirectory.file("generated/templateManifest/AndroidManifest.xml").get().asFile)
    signingConfigs {
        create("release") {
            val props = Properties()
            val propsFile = rootProject.file("keystore.properties")
            if (propsFile.exists()) propsFile.inputStream().use { props.load(it) }
            val path = System.getenv("ANDROID_KEYSTORE_PATH") ?: props.getProperty("storeFile")
            storeFile = path?.let { file(it) }
            storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD") ?: props.getProperty("storePassword")
            keyAlias = System.getenv("ANDROID_KEY_ALIAS") ?: props.getProperty("keyAlias")
            keyPassword = System.getenv("ANDROID_KEY_PASSWORD") ?: props.getProperty("keyPassword")
        }
    }
    buildTypes { release { isMinifyEnabled = false; signingConfig = signingConfigs.getByName("release") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}

tasks.register("validateAppConfig") {
    inputs.file(configFile)
    doLast { ConfigTools.validate(configFile.readText()) }
}
tasks.register("copyAppConfig") {
    inputs.file(configFile)
    outputs.file(rootProject.file("app-config-assets/app-config.json"))
    doLast {
        val output = rootProject.file("app-config-assets")
        output.mkdirs()
        configFile.copyTo(File(output, "app-config.json"), overwrite = true)
    }
}
tasks.register("validateGeneratedManifest") {
    inputs.file(configFile)
    val source = file("src/main/AndroidManifest.xml")
    val generated = layout.buildDirectory.file("generated/templateManifest/AndroidManifest.xml").get().asFile
    inputs.file(source); outputs.file(generated)
    doLast {
        var xml = source.readText()
        xml = xml.replace(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android">""",
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android" xmlns:tools="http://schemas.android.com/tools">"""
        )
        val optionalPermissions = buildString {
            if (permissions.optBoolean("camera")) append("<uses-permission android:name=\"android.permission.CAMERA\"/><uses-feature android:name=\"android.hardware.camera\" android:required=\"false\"/>")
            if (permissions.optBoolean("microphone")) append("<uses-permission android:name=\"android.permission.RECORD_AUDIO\"/><uses-feature android:name=\"android.hardware.microphone\" android:required=\"false\"/>")
            if (permissions.optBoolean("location")) append("<uses-permission android:name=\"android.permission.ACCESS_FINE_LOCATION\"/><uses-feature android:name=\"android.hardware.location\" android:required=\"false\"/>")
        }
        xml = xml.replace("<!-- OPTIONAL_PERMISSIONS -->", optionalPermissions)
        if (adsEnabled) {
            val appId = config.optString("adMobAppId", "ca-app-pub-3940256099942544~3347511713")
            xml = xml.replace("</application>", "<meta-data android:name=\"com.google.android.gms.ads.APPLICATION_ID\" android:value=\"$appId\"/></application>")
        } else {
            // Prevent the Ads SDK from auto-initializing when this template has ads disabled.
            val disabledAdsProvider = """<provider android:name="com.google.android.gms.ads.MobileAdsInitProvider" tools:node="remove"/>"""
            xml = xml.replace("</application>", "$disabledAdsProvider</application>")
        }
        if (permissions.optBoolean("camera") && config.optJSONObject("features")?.optBoolean("fileUpload", true) != false) {
            val provider = """<provider android:name="androidx.core.content.FileProvider" android:authorities="$packageId.fileprovider" android:exported="false" android:grantUriPermissions="true"><meta-data android:name="android.support.FILE_PROVIDER_PATHS" android:resource="@xml/webview_file_paths"/></provider>"""
            xml = xml.replace("</application>", "$provider</application>")
        }
        generated.parentFile.mkdirs()
        generated.writeText(xml)
        javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(generated)
    }
}
tasks.register("generateIcons") {
    val iconSource = rootProject.file("branding/icon.png")
    inputs.file(configFile)
    inputs.file(iconSource).optional()
    val generatedResources = layout.buildDirectory.dir("generated/res/launcherIcons")
    outputs.dir(generatedResources)
    doLast {
        val resRoot = generatedResources.get().asFile
        if (resRoot.exists()) resRoot.deleteRecursively()
        resRoot.mkdirs()
        val supplied = if (iconSource.exists()) ImageIO.read(iconSource) else null
        if (iconSource.exists() && supplied == null) error("branding/icon.png must be a valid PNG image.")
        if (supplied != null && (supplied.width != supplied.height || supplied.width < 512)) error("branding/icon.png must be square and at least 512x512 pixels.")
        val base = supplied ?: BufferedImage(512,512,BufferedImage.TYPE_INT_ARGB).apply {
            val g=createGraphics()
            g.color=Color.WHITE; g.fillRoundRect(126,145,260,222,34,34)
            g.color=Color.decode(themeColor); g.fillRoundRect(132,151,248,54,26,26); g.fillRect(132,178,248,27)
            g.color=Color.WHITE; listOf(158,182,206).forEach { x -> g.fillOval(x,170,10,10) }
            g.color=Color.decode(themeColor); g.drawOval(194,225,124,124); g.drawArc(224,225,64,124,90,180); g.drawArc(224,225,64,124,270,180); g.fillRect(199,283,114,8)
            g.dispose()
        }
        mapOf("mdpi" to 48,"hdpi" to 72,"xhdpi" to 96,"xxhdpi" to 144,"xxxhdpi" to 192).forEach { (density,size) ->
            val dir=File(resRoot,"mipmap-$density").apply { mkdirs() }
            val scaled=BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB)
            val g=scaled.createGraphics(); g.color=Color.decode(themeColor); g.fillRect(0,0,size,size); g.drawImage(base,0,0,size,size,null); g.dispose()
            ImageIO.write(scaled,"png",File(dir,"ic_launcher.png"))
            ImageIO.write(scaled,"png",File(dir,"ic_launcher_round.png"))
        }
        val foreground=File(resRoot,"drawable-nodpi").apply { mkdirs() }
        ImageIO.write(base,"png",File(foreground,"ic_launcher_foreground.png"))
        val adaptiveDir=File(resRoot,"mipmap-anydpi-v26").apply { mkdirs() }
        val adaptiveXml="""<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android"><background android:drawable="@color/theme_color"/><foreground android:drawable="@drawable/ic_launcher_foreground"/></adaptive-icon>"""
        val adaptive=File(adaptiveDir,"ic_launcher.xml").apply { writeText(adaptiveXml) }
        val round=File(adaptiveDir,"ic_launcher_round.xml").apply { writeText(adaptiveXml) }
        val showLogo=config.optJSONObject("splash")?.optBoolean("showLogo",true) ?: true
        val splashIcon=if(showLogo) "@mipmap/ic_launcher" else "@drawable/splash_empty"
        val values=File(resRoot,"values").apply { mkdirs() }
        val splash=File(values,"template_splash.xml").apply {
            writeText("""<resources><style name="Theme.App.Starting" parent="Theme.SplashScreen"><item name="windowSplashScreenBackground">@color/splash_background</item><item name="windowSplashScreenAnimatedIcon">$splashIcon</item><item name="postSplashScreenTheme">@style/AppTheme</item></style></resources>""")
        }
        listOf(adaptive,round,splash).forEach { javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(it) }
    }
}
tasks.named("preBuild").configure { dependsOn("validateAppConfig","copyAppConfig","validateGeneratedManifest","generateIcons") }

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("com.google.android.gms:play-services-ads:23.6.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}
