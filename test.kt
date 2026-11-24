import io.ktor.client.statement.HttpResponse
import io.ktor.http.setCookie

fun test(response: HttpResponse) {
    response.setCookie()
}
