import org.json.JSONObject
import java.net.URI

object ConfigTools {
    fun validate(json: String): JSONObject {
        val c = JSONObject(json)
        require(c.optString("appName").isNotBlank()) { "appName must not be empty" }
        val id = c.optString("applicationId")
        require(id.matches(Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+"))) { "applicationId must be a valid dotted Android package ID" }
        val uri = try { URI(c.optString("websiteUrl")) } catch (_: Exception) { null }
        require(uri != null && uri.scheme.equals("https", true) && !uri.host.isNullOrBlank() && uri.rawUserInfo == null) { "websiteUrl must be a valid HTTPS URL without credentials" }
        require(c.optString("themeColor").matches(Regex("#[0-9A-Fa-f]{6}"))) { "themeColor must use #RRGGBB" }
        require(c.optInt("versionCode", 0) >= 1) { "versionCode must be an integer >= 1" }
        val hosts = c.optJSONArray("allowedHosts")
        if (hosts != null) for (i in 0 until hosts.length()) {
            val h = hosts.getString(i)
            require(h.isNotBlank() && !h.contains("://") && !h.contains("/") && !h.contains(":")) { "allowedHosts entries must be hostnames without scheme, port or path: $h" }
        }
        return c
    }
}
