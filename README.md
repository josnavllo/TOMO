# Tomo 📚

**Tomo** es una aplicación móvil nativa para Android diseñada para amantes de la lectura. Permite realizar un seguimiento detallado de tus lecturas, calificar tus libros favoritos, escribir reseñas y seguir a tus autores preferidos con información y estadísticas en tiempo real.

Inspirada en plataformas como Goodreads y The StoryGraph, Tomo ofrece una experiencia moderna, fluida y visualmente atractiva adaptada al público hispanohablante.

---

## 🚀 Características Principales

- **Búsqueda e Información de Libros:** Integración directa con la API de Google Books para buscar y obtener detalles de millones de títulos de forma instantánea.
- **Seguimiento de Lecturas y Listas:** Organiza tus libros en colecciones personalizadas (Leídos, Leyendo, Pendientes) almacenadas localmente y sincronizadas en la nube.
- **Social y Reseñas:** 
  - Califica libros con un sistema de puntuación por estrellas (escala de 0 a 5).
  - Escribe reseñas completas y comparte tu progreso.
  - Sigue a tus amigos y visualiza su actividad reciente en un feed cronológico.
- **Perfiles de Autores Enriquecidos:** 
  - Páginas dedicadas a autores con información biográfica obtenida dinámicamente desde Wikipedia.
  - Métricas en tiempo real: número de lectores (seguidores), puntuación media real basada en reseñas escritas de los usuarios y número de reseñas de texto.
- **Notificaciones e Interacción:** Sistema de alertas internas para mantenerte al día con likes, nuevos seguidores y actividad relevante en tu red de lectura.
- **Modo Claro / Oscuro y Temas Personalizados:** Interfaz optimizada con una paleta de colores cálida (`BackgroundCream` y tonos tierra) respetando el diseño moderno de Material Design 3.

---

## 🛠️ Stack Tecnológico

Tomo ha sido desarrollado utilizando las tecnologías nativas más modernas del ecosistema Android:

* **Lenguaje:** [Kotlin](https://kotlinlang.org/) (100% nativo).
* **Interfaz de Usuario:** [Jetpack Compose](https://developer.android.com/jetpack/compose) utilizando componentes de **Material Design 3**.
* **Arquitectura:** MVVM (Model-View-ViewModel) estructurada siguiendo las guías oficiales de Clean Architecture.
* **Inyección de Dependencias:** [Hilt](https://developer.android.com/training/dependency-injection/hilt-android) para una gestión modular y desacoplada.
* **Base de Datos Local:** [Room](https://developer.android.com/training/data-storage/room) para persistencia sin conexión (offline first).
* **Backend y Base de Datos Cloud:** [Firebase Firestore](https://firebase.google.com/docs/firestore) para sincronización multiusuario en tiempo real.
* **Red y APIs:** [Retrofit](https://square.github.io/retrofit/) para el consumo de la API de Google Books y Wikipedia REST API.
* **Carga de Imágenes:** [Coil](https://coil-kt.github.io/coil/) para la carga eficiente y asíncrona de portadas y avatares.

---

## ⚙️ Configuración del Proyecto

Si deseas clonar el proyecto y compilarlo en tu máquina local, sigue estos pasos:

### Prerrequisitos
- Android Studio Jellyfish / Koala (o superior).
- Gradle compatible con la versión del proyecto.
- Una cuenta de Firebase activa.

### Instrucciones

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/tu-usuario/tomo-app.git
   cd tomo-app
   ```

2. **Configurar Firebase:**
   - Ve a la consola de [Firebase](https://console.firebase.google.com/) y crea un proyecto.
   - Añade una aplicación Android a tu proyecto utilizando el ID de paquete del código (`com.example.tomo` o similar).
   - Descarga el archivo `google-services.json` y colócalo en el directorio `/app` de tu proyecto local.
   - Asegúrate de habilitar **Firestore Database** e **Authentication** (Email/Password).

3. **Compilar y Ejecutar:**
   - Abre el proyecto en Android Studio.
   - Sincroniza Gradle (`Sync Project with Gradle Files`).
   - Ejecuta en un dispositivo físico o emulador usando el botón de arranque o desde la terminal:
     ```bash
     ./gradlew assembleDebug
     ```

---

## 📈 Próximas Mejoras (Backlog)

- [ ] Sincronización multiplataforma de imágenes de perfil (avatares) utilizando un servicio de almacenamiento gratuito/híbrido (como Cloudinary).
- [ ] Paginación en feeds y listas de libros para optimizar el consumo de datos de Firestore.
- [ ] Enlaces de compra referidos (Amazon / Casa del Libro) para monetización de la plataforma.
- [ ] Auditoría de seguridad y reglas estrictas en Firestore.
