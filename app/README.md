# ProyectoLibreVictor

Aplicación Android desarrollada en Kotlin para **Programación Multimedia y Dispositivos Móviles** que amplía la aplicación de videojuegos y ofertas online de la **V2** hacia una comunidad social con perfiles, publicaciones en tiempo real y mensajería privada mediante **Firebase Authentication**, **Cloud Firestore** y **Cloudinary**[cite: 1, 2, 3, 5].

---

## Temática y conexión con la V2

La app gira en torno al catálogo de videojuegos, gestión de biblioteca/lista y consulta de ofertas online a través de la API de **CheapShark**[cite: 1, 2]. Sobre esa base de la V2 se añade la capa comunitaria para que los usuarios puedan:

- Gestionar su perfil con nombre, descripción y foto[cite: 1, 2].
- Ver otros perfiles de la comunidad e iniciar conversaciones privadas[cite: 1, 2].
- Publicar textos en un feed en tiempo real (ordenado de más reciente a más antiguo), con posibilidad de adjuntar una imagen subida a Cloudinary y vincular un juego de la app (`juegoTitulo` y `juegoPlataforma`)[cite: 1, 2, 6].
- Borrar sus propias publicaciones (con control tanto en la interfaz como en las reglas de seguridad de Firestore)[cite: 2, 7, 9].

---

## Pantallas de la aplicación

- **Login y Registro:** acceso o creación de cuenta con Firebase Authentication manteniendo la sesión activa[cite: 1, 2].
- **Principal (`MainActivity`):** punto de partida con acceso a las funciones de la V2 y a los módulos de comunidad (`Mi perfil`, `Usuarios`, `Feed Comunidad`, `Mensajes`)[cite: 1].
- **Feed (`FeedActivity` / `CrearPostActivity`):** listado en tiempo real de publicaciones de la comunidad y pantalla para redactar nuevos posts (con imagen opcional y juego adjunto opcional)[cite: 1, 7, 8].
- **Mi perfil (`MiPerfilActivity`):** consulta y edición del perfil propio (nombre, descripción y foto de perfil)[cite: 1, 2, 7].
- **Usuarios y Perfil de otro usuario (`UsuariosActivity` / `PerfilUsuarioActivity`):** exploración de miembros de la comunidad, consulta de perfil de otro usuario y acceso directo a su chat[cite: 1, 2, 7, 8].
- **Conversaciones y Chat (`ConversacionesActivity` / `ChatActivity`):** bandeja de chats con el último mensaje y sala de mensajería privada en tiempo real entre dos usuarios[cite: 1, 2, 8].

---

## Capturas de pantalla

Añade tus capturas en una carpeta del repositorio (por ejemplo `docs/screenshots/`) y enlázalas aquí:

- `![Pantalla Principal](docs/screenshots/principal.png)`
- `![Feed de la Comunidad](docs/screenshots/feed.png)`
- `![Crear Publicación](docs/screenshots/crear_post.png)`
- `![Mi Perfil](docs/screenshots/mi_perfil.png)`
- `![Chat en Tiempo Real](docs/screenshots/chat.png)`

---

## API y servicios externos utilizados

- **API de la V2 (Ofertas Online):** **CheapShark API** (consulta de ofertas y precios de videojuegos).
- **Firebase Authentication:** gestión de inicio de sesión, registro, cierre de sesión y persistencia de sesión[cite: 2].
- **Cloud Firestore:** almacenamiento de `usuarios`, `posts`, `conversaciones` y la subcolección `mensajes`, con escuchas en tiempo real (`addSnapshotListener`) y marcas de tiempo del servidor.
- **Cloudinary:** almacenamiento de imágenes mediante subida sin firmar (*unsigned upload preset*: `ahcakdsp`) y carga optimizada con **Glide** (sin incluir *API Secret* en el código)[cite: 3, 5, 6].

---

## Cómo ejecutar el proyecto

1. Clona el repositorio privado desde GitHub y ábrelo en **Android Studio**.
2. Comprueba que el archivo `app/google-services.json` está presente dentro del módulo `app/`[cite: 10].
3. Verifica en `ComunidadRepository.kt` que están configurados tu `Cloud name` y el `upload preset` (`ahcakdsp`) sin ningún *API Secret*[cite: 3, 6, 10].
4. Sincroniza Gradle (*Sync Project with Gradle Files*) y ejecuta la app en un emulador o dispositivo Android con conexión a Internet[cite: 6, 10].
5. Para probar la interacción en tiempo real entre dos cuentas (feed y chat), utiliza dos dispositivos/emuladores o alterna entre las cuentas de prueba indicadas en la documentación[cite: 7, 8, 10].

---

## Estructura de carpetas y capas

El proyecto sigue una arquitectura por capas separando interfaz, estado (`ViewModel`) y acceso a datos (`Repository`)[cite: 3, 4, 10]:

```text
ProyectoLibreVictor/
├── app/
│   ├── google-services.json
│   └── src/main/
│       ├── java/com/example/proyectolibrevictor/
│       │   ├── Interfaz (Activities y Adapters):
│       │   │   MainActivity, FeedActivity, CrearPostActivity,
│       │   │   MiPerfilActivity, UsuariosActivity, PerfilUsuarioActivity,
│       │   │   ConversacionesActivity, ChatActivity,
│       │   │   PostAdapter, ConversacionAdapter, MensajeAdapter, ...
│       │   ├── ViewModel:
│       │   │   FeedViewModel, PerfilViewModel, ChatViewModel, ...
│       │   ├── Repository:
│       │   │   ComunidadRepository, GameRepository
│       │   └── Modelos y fuentes de datos:
│       │       Publicacion, UsuarioPerfil, Conversacion, Mensaje, Game, ...
│       └── res/layout/
│           activity_main.xml, activity_feed.xml, activity_crear_post.xml,
│           activity_perfil_usuario.xml, activity_conversaciones.xml,
│           activity_chat.xml, item_post.xml, item_conversacion.xml,
│           item_mensaje.xml, ...
└── README.md