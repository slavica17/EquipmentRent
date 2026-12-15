package com.pki.routes

import com.pki.errors.ValidationException
import com.pki.services.PhotoService
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UploadedFile(val bytes: ByteArray, val contentType: String?)

/** Čita fajl iz multipart zahteva (polje "photo"). */
suspend fun ApplicationCall.receivePhoto(fieldName: String = "photo"): UploadedFile {
    var uploaded: UploadedFile? = null

    receiveMultipart().forEachPart { part ->
        if (part is PartData.FileItem && part.name == fieldName && uploaded == null) {
            val bytes = withContext(Dispatchers.IO) {
                // čitamo najviše MAX_BYTES + 1, da bi servis prepoznao prevelik fajl
                part.provider().toInputStream().use { it.readNBytes(PhotoService.MAX_BYTES + 1) }
            }
            uploaded = UploadedFile(bytes, part.contentType?.withoutParameters()?.toString())
        }
        part.dispose()
    }

    return uploaded ?: throw ValidationException("Fotografija nije priložena.")
}