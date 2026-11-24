import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    var token = "initial"
    val client = HttpClient(MockEngine) {
        engine {
            addHandler { request ->
                respond(request.headers["Cookie"] ?: "none")
            }
        }
        defaultRequest {
            header("Cookie", "token=$token")
        }
    }
    println(client.get("/").bodyAsText())
    token = "changed"
    println(client.get("/").bodyAsText())
}
