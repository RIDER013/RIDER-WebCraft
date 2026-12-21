import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows

class ConfigToolsTest {
    private val valid = """{"appName":"Demo","applicationId":"com.example.demo","versionName":"1","versionCode":1,"websiteUrl":"https://example.org","themeColor":"#AABBCC","allowedHosts":[]}"""
    @Test fun acceptsValidConfig() { assertEquals("Demo", ConfigTools.validate(valid).getString("appName")) }
    @Test fun rejectsHttp() { assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("https://","http://")) } }
    @Test fun rejectsCredentials() { assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("https://example.org","https://user:pass@example.org")) } }
    @Test fun rejectsBadPackage() { assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("com.example.demo","bad")) } }
    @Test fun rejectsBadColor() { assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("#AABBCC","#ABC")) } }
    @Test fun rejectsVersionZero() { assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("\"versionCode\":1","\"versionCode\":0")) } }
    @Test fun rejectsHostWithScheme() { assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("\"allowedHosts\":[]","\"allowedHosts\":[\"https://bad.test\"]")) } }
    @Test fun acceptsValidSplashBackgroundColor() {
        val json = valid.dropLast(1) + ",\"splash\":{\"backgroundColor\":\"#112233\"}}"
        assertEquals("#112233", ConfigTools.validate(json).getJSONObject("splash").getString("backgroundColor"))
    }
    @Test fun rejectsInvalidSplashBackgroundColor() {
        val json = valid.dropLast(1) + ",\"splash\":{\"backgroundColor\":\"red\"}}"
        assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(json) }
    }
}
