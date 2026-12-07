package com.miguelmialdea.data.remote.mapper

import com.miguelmialdea.domain.error.DomainError
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import retrofit2.HttpException
import retrofit2.Response

class ErrorMapperTest {
    private fun httpException(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody()))

    @Test
    fun `io exception maps to Network`() {
        assertTrue(IOException("no internet").toDomainError() is DomainError.Network)
    }

    @Test
    fun `timeout maps to Network`() {
        assertTrue(SocketTimeoutException().toDomainError() is DomainError.Network)
    }

    @Test
    fun `http exception maps to Server with its code`() {
        val error = httpException(503).toDomainError()

        assertEquals(503, (error as DomainError.Server).code)
    }

    @Test
    fun `serialization exception maps to Unknown`() {
        assertTrue(SerializationException("bad json").toDomainError() is DomainError.Unknown)
    }

    @Test
    fun `domain error is returned unchanged`() {
        val notFound = DomainError.NotFound()

        assertSame(notFound, notFound.toDomainError())
    }
}
