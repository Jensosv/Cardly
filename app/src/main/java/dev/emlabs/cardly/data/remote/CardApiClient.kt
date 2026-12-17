package dev.emlabs.cardly.data.remote

import dev.emlabs.cardly.data.remote.dto.RegisterCardRequestDto
import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.DomainError
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException
import java.io.IOException

class CardApiClient(
    private val httpClient: HttpClient
) {
    suspend fun registerCardNumber(
        token: String,
        request: RegisterCardRequestDto
    ): AppResult<Unit> {
        return try {
            val response = httpClient.post("cards/register") {
                contentType(ContentType.Application.Json)
                if (token.isNotBlank()) {
                    header(HEADER_AUTHORIZATION, "Bearer $token")
                }
                setBody(request)
            }

            if (response.status.isSuccess()) {
                AppResult.Success(Unit)
            } else {
                val errorBody = runCatching { response.bodyAsText() }.getOrNull()
                AppResult.Error(
                    DomainError.ServerError(
                        statusCode = response.status.value,
                        message = errorBody?.takeIf { it.isNotBlank() }
                    )
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: UnresolvedAddressException) {
            AppResult.Error(DomainError.NetworkUnavailable)
        } catch (_: IOException) {
            AppResult.Error(DomainError.NetworkUnavailable)
        } catch (e: Exception) {
            AppResult.Error(DomainError.Unknown(e.localizedMessage))
        }
    }

    companion object {
        private const val HEADER_AUTHORIZATION = "Authorization"
    }
}
