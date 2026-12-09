package com.example.proyectolibrevictor

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class ComunidadRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    companion object {
        private const val CLOUD_NAME = "ahcakdsp"
        private const val UPLOAD_PRESET = "ahcakdsp"
    }

    private val ioExecutor = Executors.newSingleThreadExecutor()

    fun uidActual(): String? = auth.currentUser?.uid

    fun crearPerfilInicial(
        uid: String,
        nombre: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val datos = hashMapOf(
            "nombre" to nombre,
            "descripcion" to "",
            "fotoUrl" to "",
            "fechaRegistro" to FieldValue.serverTimestamp()
        )

        db.collection("usuarios")
            .document(uid)
            .set(datos)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e ->
                onResult(false, e.localizedMessage ?: "Error al guardar el perfil")
            }
    }

    fun obtenerPerfil(
        uid: String,
        onResult: (UsuarioPerfil?, String?) -> Unit
    ) {
        db.collection("usuarios")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    onResult(null, "Perfil no encontrado")
                    return@addOnSuccessListener
                }
                val perfil = UsuarioPerfil(
                    uid = doc.id,
                    nombre = doc.getString("nombre").orEmpty(),
                    descripcion = doc.getString("descripcion").orEmpty(),
                    fotoUrl = doc.getString("fotoUrl").orEmpty()
                )
                onResult(perfil, null)
            }
            .addOnFailureListener { e ->
                onResult(null, e.localizedMessage ?: "No se pudo cargar el perfil")
            }
    }

    fun actualizarPerfilPropio(
        nombre: String,
        descripcion: String,
        fotoUrl: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val uid = uidActual()
        if (uid == null) {
            onResult(false, "Sesión no iniciada")
            return
        }

        val updates = mapOf<String, Any>(
            "nombre" to nombre,
            "descripcion" to descripcion,
            "fotoUrl" to fotoUrl
        )

        db.collection("usuarios")
            .document(uid)
            .update(updates)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e ->
                onResult(false, e.localizedMessage ?: "Error al actualizar el perfil")
            }
    }

    fun listarUsuarios(onResult: (List<UsuarioPerfil>, String?) -> Unit) {
        db.collection("usuarios")
            .get()
            .addOnSuccessListener { snapshot ->
                val lista = snapshot.documents.map { doc ->
                    UsuarioPerfil(
                        uid = doc.id,
                        nombre = doc.getString("nombre").orEmpty(),
                        descripcion = doc.getString("descripcion").orEmpty(),
                        fotoUrl = doc.getString("fotoUrl").orEmpty()
                    )
                }
                onResult(lista, null)
            }
            .addOnFailureListener { e ->
                onResult(emptyList(), e.localizedMessage ?: "No se pudieron cargar los usuarios")
            }
    }

    fun crearPublicacion(
        texto: String,
        imagenUrl: String = "",
        juegoTitulo: String = "",
        juegoPlataforma: String = "",
        onResult: (Boolean, String?) -> Unit
    ) {
        val uid = uidActual()
        if (uid == null) {
            onResult(false, "Sesión no iniciada")
            return
        }

        obtenerPerfil(uid) { perfil, _ ->
            val nombreAutor = perfil?.nombre?.ifBlank { "Usuario" } ?: "Usuario"
            val datos = hashMapOf(
                "autorUid" to uid,
                "autorNombre" to nombreAutor,
                "texto" to texto,
                "imagenUrl" to imagenUrl,
                "juegoTitulo" to juegoTitulo,
                "juegoPlataforma" to juegoPlataforma,
                "fecha" to FieldValue.serverTimestamp()
            )

            db.collection("posts")
                .add(datos)
                .addOnSuccessListener { onResult(true, null) }
                .addOnFailureListener { e ->
                    onResult(false, e.localizedMessage ?: "No se pudo publicar")
                }
        }
    }

    fun escucharFeed(
        limite: Long = 50,
        onUpdate: (List<Publicacion>, String?) -> Unit
    ): ListenerRegistration {
        return db.collection("posts")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .limit(limite)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onUpdate(emptyList(), error.localizedMessage ?: "Error en el feed")
                    return@addSnapshotListener
                }

                val lista = snapshot?.documents?.map { doc ->
                    Publicacion(
                        id = doc.id,
                        autorUid = doc.getString("autorUid").orEmpty(),
                        autorNombre = doc.getString("autorNombre").orEmpty(),
                        texto = doc.getString("texto").orEmpty(),
                        imagenUrl = doc.getString("imagenUrl").orEmpty(),
                        juegoTitulo = doc.getString("juegoTitulo").orEmpty(),
                        juegoPlataforma = doc.getString("juegoPlataforma").orEmpty(),
                        fecha = doc.getTimestamp("fecha")
                    )
                }.orEmpty()

                onUpdate(lista, null)
            }
    }

    fun borrarPublicacion(
        postId: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (postId.isBlank()) {
            onResult(false, "Publicación no válida")
            return
        }

        db.collection("posts")
            .document(postId)
            .delete()
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e ->
                onResult(false, e.localizedMessage ?: "No se pudo borrar")
            }
    }

    fun subirImagenCloudinary(
        context: Context,
        uri: Uri,
        onResult: (String?, String?) -> Unit
    ) {
        val appContext = context.applicationContext
        val mainHandler = Handler(Looper.getMainLooper())

        ioExecutor.execute {
            try {
                val bytes = appContext.contentResolver.openInputStream(uri)?.use { input ->
                    val buffer = ByteArray(8192)
                    val out = ByteArrayOutputStream()
                    var leido: Int
                    while (input.read(buffer).also { leido = it } != -1) {
                        out.write(buffer, 0, leido)
                    }
                    out.toByteArray()
                }

                if (bytes == null || bytes.isEmpty()) {
                    mainHandler.post { onResult(null, "No se pudo leer la imagen seleccionada") }
                    return@execute
                }

                val boundary = "----CloudinaryBoundary${System.currentTimeMillis()}"
                val lineEnd = "\r\n"
                val twoHyphens = "--"

                val endpoint = URL("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload")
                val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doInput = true
                    doOutput = true
                    useCaches = false
                    connectTimeout = 20000
                    readTimeout = 20000
                    setRequestProperty("Connection", "Keep-Alive")
                    setRequestProperty("Content-Type", "multipart/form-data;boundary=$boundary")
                }

                DataOutputStream(conn.outputStream).use { dos ->
                    dos.writeBytes(twoHyphens + boundary + lineEnd)
                    dos.writeBytes("Content-Disposition: form-data; name=\"upload_preset\"$lineEnd$lineEnd")
                    dos.writeBytes(UPLOAD_PRESET + lineEnd)

                    dos.writeBytes(twoHyphens + boundary + lineEnd)
                    dos.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"imagen.jpg\"$lineEnd")
                    dos.writeBytes("Content-Type: image/jpeg$lineEnd$lineEnd")
                    dos.write(bytes)
                    dos.writeBytes(lineEnd)

                    dos.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd)
                    dos.flush()
                }

                val code = conn.responseCode
                val respuestaStream = if (code in 200..299) conn.inputStream else conn.errorStream
                val respuestaTexto = respuestaStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                conn.disconnect()

                if (code !in 200..299) {
                    val msgError = try {
                        JSONObject(respuestaTexto).optJSONObject("error")?.optString("message")
                    } catch (_: Exception) {
                        null
                    }
                    mainHandler.post {
                        onResult(null, msgError ?: "Error al subir imagen ($code)")
                    }
                    return@execute
                }

                val json = JSONObject(respuestaTexto)
                val secureUrl = json.optString("secure_url").ifBlank { json.optString("url") }

                mainHandler.post {
                    if (secureUrl.isNotBlank()) {
                        onResult(secureUrl, null)
                    } else {
                        onResult(null, "Cloudinary no devolvió una URL válida")
                    }
                }
            } catch (e: Exception) {
                mainHandler.post {
                    onResult(null, e.localizedMessage ?: "Error de red al subir la imagen")
                }
            }
        }
    }

    fun idConversacionEntre(uid1: String, uid2: String): String {
        val menor = minOf(uid1, uid2)
        val mayor = maxOf(uid1, uid2)
        return "${menor}_${mayor}"
    }

    fun escucharConversaciones(
        onUpdate: (List<Conversacion>, String?) -> Unit
    ): ListenerRegistration? {
        val uid = uidActual()
        if (uid == null) {
            onUpdate(emptyList(), "Sesión no iniciada")
            return null
        }

        return db.collection("conversaciones")
            .whereArrayContains("participantes", uid)
            .orderBy("fechaUltimoMensaje", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onUpdate(emptyList(), error.localizedMessage ?: "Error al cargar conversaciones")
                    return@addSnapshotListener
                }

                val docs = snapshot?.documents.orEmpty()
                if (docs.isEmpty()) {
                    onUpdate(emptyList(), null)
                    return@addSnapshotListener
                }

                val resultadoMutable = MutableList<Conversacion?>(docs.size) { null }
                var completados = 0

                docs.forEachIndexed { index, doc ->
                    val participantes = (doc.get("participantes") as? List<*>)
                        ?.mapNotNull { it as? String }
                        .orEmpty()
                    val otroUid = participantes.firstOrNull { it != uid }.orEmpty()

                    val base = Conversacion(
                        id = doc.id,
                        participantes = participantes,
                        ultimoMensaje = doc.getString("ultimoMensaje").orEmpty(),
                        fechaUltimoMensaje = doc.getTimestamp("fechaUltimoMensaje"),
                        otroUsuarioUid = otroUid,
                        otroUsuarioNombre = if (otroUid.isNotBlank()) "Usuario" else "Chat"
                    )

                    if (otroUid.isBlank()) {
                        resultadoMutable[index] = base
                        completados++
                        if (completados == docs.size) {
                            onUpdate(resultadoMutable.filterNotNull(), null)
                        }
                    } else {
                        obtenerPerfil(otroUid) { perfil, _ ->
                            resultadoMutable[index] = base.copy(
                                otroUsuarioNombre = perfil?.nombre?.ifBlank { "Usuario" } ?: "Usuario",
                                otroUsuarioFotoUrl = perfil?.fotoUrl.orEmpty()
                            )
                            completados++
                            if (completados == docs.size) {
                                onUpdate(resultadoMutable.filterNotNull(), null)
                            }
                        }
                    }
                }
            }
    }

    fun escucharMensajes(
        conversacionId: String,
        limite: Long = 100,
        onUpdate: (List<Mensaje>, String?) -> Unit
    ): ListenerRegistration {
        return db.collection("conversaciones")
            .document(conversacionId)
            .collection("mensajes")
            .orderBy("fecha", Query.Direction.ASCENDING)
            .limitToLast(limite)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onUpdate(emptyList(), error.localizedMessage ?: "Error al cargar mensajes")
                    return@addSnapshotListener
                }

                val lista = snapshot?.documents?.map { doc ->
                    Mensaje(
                        id = doc.id,
                        remitenteUid = doc.getString("remitenteUid").orEmpty(),
                        texto = doc.getString("texto").orEmpty(),
                        fecha = doc.getTimestamp("fecha")
                    )
                }.orEmpty()

                onUpdate(lista, null)
            }
    }

    fun enviarMensaje(
        otroUid: String,
        texto: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val uid = uidActual()
        if (uid == null) {
            onResult(false, "Sesión no iniciada")
            return
        }
        if (otroUid.isBlank() || uid == otroUid) {
            onResult(false, "Destinatario no válido")
            return
        }

        val convId = idConversacionEntre(uid, otroUid)
        val convRef = db.collection("conversaciones").document(convId)
        val msgRef = convRef.collection("mensajes").document()

        val datosConversacion = hashMapOf(
            "participantes" to listOf(uid, otroUid),
            "ultimoMensaje" to texto,
            "fechaUltimoMensaje" to FieldValue.serverTimestamp()
        )

        val datosMensaje = hashMapOf(
            "remitenteUid" to uid,
            "texto" to texto,
            "fecha" to FieldValue.serverTimestamp()
        )

        db.runBatch { batch ->
            batch.set(convRef, datosConversacion, SetOptions.merge())
            batch.set(msgRef, datosMensaje)
        }.addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e ->
                onResult(false, e.localizedMessage ?: "No se pudo enviar el mensaje")
            }
    }
}