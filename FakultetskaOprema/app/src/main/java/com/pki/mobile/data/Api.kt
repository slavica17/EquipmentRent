package com.pki.mobile.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

class ApiException(message: String, val code: Int = 0) : Exception(message)

object Api {
    // 10.0.2.2 je tvoj računar, gledano iz emulatora
    const val BASE_URL = "http://127.0.0.1:8080"

    var token: String? = null

    suspend fun login(username: String, password: String) {
        val body = JSONObject()
            .put("username", username)
            .put("password", password)
            .put("client", "MOBILE")
        val response = JSONObject(request("POST", "/api/auth/login", body))
        token = response.getString("token")
    }

    suspend fun register(
        firstName: String, lastName: String, email: String,
        phone: String, username: String, password: String,
    ) {
        val body = JSONObject()
            .put("firstName", firstName).put("lastName", lastName).put("email", email)
            .put("phone", phone).put("username", username).put("password", password)
        request("POST", "/api/auth/register", body)
    }

    suspend fun equipment(): List<Equipment> {
        val array = JSONArray(request("GET", "/api/equipment"))
        return (0 until array.length()).map { equipmentOf(array.getJSONObject(it)) }
    }

    suspend fun equipment(id: Int): Equipment =
        equipmentOf(JSONObject(request("GET", "/api/equipment/$id")))

    private fun equipmentOf(o: JSONObject) = Equipment(
        o.getInt("id"), o.getString("name"), o.getString("type"), o.getString("description"),
        o.getDouble("pricePerHour"), o.getString("photoUrl"), o.getString("status"),
    )

    private suspend fun request(method: String, path: String, body: JSONObject? = null): String =
        withContext(Dispatchers.IO) {
            try {
                val connection = URL(BASE_URL + path).openConnection() as HttpURLConnection
                connection.requestMethod = method
                connection.connectTimeout = 8000
                connection.readTimeout = 15000
                token?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
                if (body != null) {
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    connection.outputStream.use { it.write(body.toString().toByteArray()) }
                }
                val code = connection.responseCode
                val stream = if (code < 400) connection.inputStream else connection.errorStream
                val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code >= 400) {
                    val message = runCatching { JSONObject(text).getString("message") }.getOrNull()
                    throw ApiException(message ?: "Došlo je do greške ($code).", code)
                }
                text
            } catch (e: IOException) {
                android.util.Log.e("PKI", "Greska: $BASE_URL$path", e)
                throw ApiException("Nema veze sa serverom.")
            }
        }

    suspend fun busy(equipmentId: Int): List<BusySlot> {
        val array = JSONArray(request("GET", "/api/reservations/busy?equipmentId=$equipmentId"))
        return (0 until array.length()).map {
            val o = array.getJSONObject(it)
            BusySlot(Instant.parse(o.getString("startAt")), Instant.parse(o.getString("endAt")))
        }
    }

    suspend fun reserve(equipmentId: Int, start: Instant, end: Instant) {
        val body = JSONObject().put("equipmentId", equipmentId)
            .put("startAt", start.toString()).put("endAt", end.toString())
        request("POST", "/api/reservations", body)
    }

    suspend fun myReservations(): List<Reservation> {
        val array = JSONArray(request("GET", "/api/reservations/mine"))
        return (0 until array.length()).map { reservationOf(array.getJSONObject(it)) }
    }

    private fun reservationOf(o: JSONObject): Reservation {
        val photos = o.optJSONArray("returnPhotoUrls") ?: JSONArray()
        return Reservation(
            id = o.getInt("id"),
            equipmentId = o.getInt("equipmentId"),
            equipmentName = o.getString("equipmentName"),
            equipmentPhotoUrl = o.getString("equipmentPhotoUrl"),
            startAt = Instant.parse(o.getString("startAt")),
            endAt = Instant.parse(o.getString("endAt")),
            pricePerHour = o.getDouble("pricePerHour"),
            status = ReservationState.valueOf(o.getString("status")),
            pickedUpAt = if (o.isNull("pickedUpAt")) null else Instant.parse(o.getString("pickedUpAt")),
            returnedAt = if (o.isNull("returnedAt")) null else Instant.parse(o.getString("returnedAt")),
            returnPhotoUrls = (0 until photos.length()).map { photos.getString(it) },
            totalPrice = if (o.isNull("totalPrice")) null else o.getDouble("totalPrice"),
        )
    }

    suspend fun reservation(id: Int): Reservation =
        myReservations().firstOrNull { it.id == id } ?: throw ApiException("Rezervacija ne postoji.", 404)

    suspend fun pickUp(id: Int) {
        request("POST", "/api/reservations/$id/pickup")
    }

    // folder je "returns" ili "issues", vraća putanju slike na serveru
    suspend fun uploadPhoto(folder: String, jpeg: ByteArray): String = withContext(Dispatchers.IO) {
        try {
            val boundary = "----pki${System.currentTimeMillis()}"
            val head = "--$boundary\r\n" +
                    "Content-Disposition: form-data; name=\"photo\"; filename=\"photo.jpg\"\r\n" +
                    "Content-Type: image/jpeg\r\n\r\n"
            val connection = URL("$BASE_URL/api/photos/$folder").openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            connection.outputStream.use {
                it.write(head.toByteArray())
                it.write(jpeg)
                it.write("\r\n--$boundary--\r\n".toByteArray())
            }
            if (connection.responseCode >= 400) throw ApiException("Slanje fotografije nije uspelo.")
            val text = connection.inputStream.bufferedReader().use { it.readText() }
            JSONObject(text).getString("path")
        } catch (e: IOException) {
            throw ApiException("Nema veze sa serverom.")
        }
    }

    suspend fun giveBack(id: Int, photos: List<String>): Reservation {
        val body = JSONObject().put("photos", JSONArray(photos))
        return reservationOf(JSONObject(request("POST", "/api/reservations/$id/return", body)))
    }

    suspend fun reportIssue(reservationId: Int, description: String, photo: String) {
        val body = JSONObject().put("reservationId", reservationId)
            .put("description", description).put("photo", photo)
        request("POST", "/api/issues", body)
    }

    suspend fun notifications(): List<AppNotification> {
        val array = org.json.JSONArray(request("GET", "/api/notifications"))
        return (0 until array.length()).map {
            val o = array.getJSONObject(it)
            AppNotification(
                o.getInt("id"),
                o.getString("message"),
                java.time.Instant.parse(o.getString("createdAt")),
                o.getBoolean("read"),
            )
        }
    }

    suspend fun markRead(id: Int) {
        request("POST", "/api/notifications/$id/read")
    }

    private fun userOf(o: JSONObject) = User(
        o.getString("username"),
        o.getString("firstName"),
        o.getString("lastName"),
        o.getString("phone"),
        o.getString("email"),
    )

    suspend fun me(): User = userOf(JSONObject(request("GET", "/api/me")))

    suspend fun updateProfile(firstName: String, lastName: String, phone: String, email: String): User {
        val body = JSONObject()
            .put("firstName", firstName)
            .put("lastName", lastName)
            .put("phone", phone)
            .put("email", email)
        return userOf(JSONObject(request("PUT", "/api/me/profile", body)))
    }

    suspend fun changePassword(current: String, new: String, confirm: String) {
        val body = JSONObject()
            .put("currentPassword", current)
            .put("newPassword", new)
            .put("confirmPassword", confirm)
        request("POST", "/api/me/password", body)
    }

}