package com.pki.repository

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

/**
 * Čuva listu objekata u jednom JSON fajlu.
 * Cela lista je u memoriji, a svaka izmena se odmah upisuje u fajl.
 */
class JsonFileStore<T>(
    private val file: Path,
    private val serializer: KSerializer<List<T>>,
    defaults: () -> List<T> = { emptyList() },
) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private var items: List<T>

    init {
        if (file.exists()) {
            items = json.decodeFromString(serializer, file.readText())
        } else {
            items = defaults()
            save(items)
        }
    }

    suspend fun getAll(): List<T> = mutex.withLock { items }

    /**
     * Izmena podataka. [block] dobija trenutnu listu i vraća par (nova lista, rezultat).
     * Ako [block] baci izuzetak, ništa se ne snima.
     */
    suspend fun <R> modify(block: (List<T>) -> Pair<List<T>, R>): R = mutex.withLock {
        val (newItems, result) = block(items)
        save(newItems)
        items = newItems
        result
    }

    private fun save(list: List<T>) {
        file.parent?.createDirectories()
        val tmp = file.resolveSibling(file.fileName.toString() + ".tmp")
        tmp.writeText(json.encodeToString(serializer, list))
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }
}