package com.pki.repository

import com.pki.errors.NotFoundException
import com.pki.model.Role
import com.pki.model.User
import com.pki.security.PasswordHasher
import kotlinx.serialization.builtins.ListSerializer
import java.nio.file.Path
import kotlin.io.path.div

class UserRepository(dataDir: Path) {

    private val store = JsonFileStore(
        file = dataDir / "users.json",
        serializer = ListSerializer(User.serializer()),
        defaults = ::defaultUsers,
    )

    suspend fun findAll(): List<User> = store.getAll()

    suspend fun findById(id: Int): User? =
        store.getAll().find { it.id == id }

    suspend fun findByUsername(username: String): User? =
        store.getAll().find { it.username.equals(username, ignoreCase = true) }

    private fun defaultUsers() = listOf(
        User(
            id = 1,
            username = "admin",
            passwordHash = PasswordHasher.hash("admin123"),
            firstName = "Admin",
            lastName = "Sistema",
            phone = "060-000-000",
            email = "admin@fakultet.rs",
            role = Role.ADMIN,
        ),
        User(
            id = 2,
            username = "korisnik",
            passwordHash = PasswordHasher.hash("korisnik123"),
            firstName = "Petar",
            lastName = "Petrović",
            phone = "063-758-986",
            email = "pera@gmail.com",
            role = Role.USER,
        ),
    )

    /** Menja jednog korisnika. [transform] dobija staru verziju i vraća novu. */
    suspend fun update(id: Int, transform: (User) -> User): User = store.modify { list ->
        val old = list.find { it.id == id } ?: throw NotFoundException("Korisnik ne postoji.")
        val updated = transform(old)
        list.map { if (it.id == id) updated else it } to updated
    }


    /** Dodaje korisnika. [check] vidi celu listu i baca izuzetak ako treba odbiti upis. */
    suspend fun add(
        check: (List<User>) -> Unit,
        build: (newId: Int) -> User,
    ): User = store.modify { list ->
        check(list)
        val created = build((list.maxOfOrNull { it.id } ?: 0) + 1)
        (list + created) to created
    }
}