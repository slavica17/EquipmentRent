package com.pki.services

import com.pki.errors.ValidationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.file.Path
import java.util.UUID
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.writeBytes

class PhotoService(uploadsDir: Path) {

    companion object {
        const val MAX_BYTES = 5 * 1024 * 1024 // 5 MB
        private val ALLOWED_FOLDERS = setOf("equipment", "returns", "issues")
        private val EXTENSIONS = mapOf(
            "image/jpeg" to "jpg",
            "image/png" to "png",
            "image/webp" to "webp",
        )
    }

    private val root: Path = uploadsDir.toAbsolutePath().normalize()
    private val pathPattern = Regex("^[a-z]+/[A-Za-z0-9._-]+$")

    init {
        root.createDirectories()
    }

    /** Čuva sliku u zadati podfolder i vraća relativnu putanju (npr. "equipment/ab12.jpg"). */
    suspend fun save(folder: String, bytes: ByteArray, contentType: String?): String {
        require(folder in ALLOWED_FOLDERS) { "Nepoznat folder: $folder" }
        if (bytes.isEmpty()) throw ValidationException("Fotografija nije priložena.")
        if (bytes.size > MAX_BYTES) throw ValidationException("Fotografija je prevelika (najviše 5 MB).")
        val extension = EXTENSIONS[contentType]
            ?: throw ValidationException("Dozvoljeni formati fotografije su JPG, PNG i WEBP.")

        val relativePath = "$folder/${UUID.randomUUID()}.$extension"
        withContext(Dispatchers.IO) {
            val target = root.resolve(relativePath)
            target.parent.createDirectories()
            target.writeBytes(bytes)
        }
        return relativePath
    }

    /** Da li slika sa tom putanjom stvarno postoji u uploads folderu. */
    fun exists(path: String): Boolean {
        if (!pathPattern.matches(path) || ".." in path) return false
        val file = root.resolve(path).normalize()
        return file.startsWith(root) && file.exists()
    }
}