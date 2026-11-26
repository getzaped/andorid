import kotlinx.serialization.*
import kotlinx.serialization.json.*

@Serializable
data class IdToken(
    @SerialName("token") val token: String,
    @SerialName("accessToken") val accessToken: String? = null,
)

@Serializable
data class SocialLoginRequest(
    @SerialName("provider") val provider: String,
    @SerialName("idToken") val idToken: IdToken? = null,
    @SerialName("additionalData") val additionalData: Map<String, String>? = null,
)

fun main() {
    val format = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = true
        encodeDefaults = false
        @OptIn(ExperimentalSerializationApi::class)
        explicitNulls = false
    }
    
    val req = SocialLoginRequest(provider = "google", idToken = IdToken(token = "abc"))
    println(format.encodeToString(SocialLoginRequest.serializer(), req))
}
