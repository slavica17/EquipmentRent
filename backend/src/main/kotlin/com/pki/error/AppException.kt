package com.pki.errors

import io.ktor.http.HttpStatusCode

open class AppException(val status: HttpStatusCode, message: String) : RuntimeException(message)

class ValidationException(message: String) : AppException(HttpStatusCode.BadRequest, message)
class UnauthorizedException(message: String) : AppException(HttpStatusCode.Unauthorized, message)
class ForbiddenException(message: String) : AppException(HttpStatusCode.Forbidden, message)
class NotFoundException(message: String) : AppException(HttpStatusCode.NotFound, message)
class ConflictException(message: String) : AppException(HttpStatusCode.Conflict, message)