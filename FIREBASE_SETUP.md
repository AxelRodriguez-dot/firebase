# CRUD en Firebase (Realtime Database) — configuración

## 1. Crear el proyecto en Firebase
1. Entra a https://console.firebase.google.com y da clic en "Crear proyecto".
2. Ponle un nombre (Google Analytics es opcional; puedes desactivarlo).

## 2. Crear la Realtime Database (ANTES de descargar google-services.json)
1. Menú izquierdo: Compilación > Realtime Database > Crear base de datos.
2. Ubicación: la que quieras (por ejemplo, Estados Unidos us-central1).
3. Modo: "Comenzar en modo de prueba".
4. En la pestaña "Reglas" pega esto y da clic en Publicar (para la práctica; no lo uses en producción):

```json
{
  "rules": {
    "Persona": {
      ".read": true,
      ".write": true
    }
  }
}
```

## 3. Registrar la app Android
1. Configuración del proyecto (engrane) > General > "Agregar app" > Android.
2. Nombre del paquete: `com.example.firebase` (debe coincidir con `applicationId` en app/build.gradle.kts).
3. Descarga `google-services.json` y cópialo en la carpeta `app/` del proyecto
   (queda en `Firebase/app/google-services.json`, al lado de `build.gradle.kts` del módulo app).
4. Los pasos de "Agregar SDK" del asistente ya están hechos en este proyecto; solo da Siguiente.

Si creaste la base de datos después de descargar el json, descárgalo otra vez:
el archivo debe traer la línea `"firebase_url"`.

## 4. Correr la app
1. En Android Studio: File > Sync Project with Gradle Files.
2. Corre la app en un emulador con Google Play o en tu celular (con internet).
3. Agrega una persona y revisa en la consola (Realtime Database > Datos) que aparezca el nodo `Persona`.

## Qué hace cada parte del código
- Configurar Firebase: plugin `google-services` + `firebase-database` (gradle/libs.versions.toml, build.gradle.kts).
- Interface: `MainActivity.kt` (`CrudScreen`, formulario + lista en Compose).
- Insertar datos: `PersonaViewModel.insertar()` → `push().key` + `setValue()`.
- Listas: `PersonaViewModel` con `addValueEventListener` (tiempo real) → `LazyColumn`.
- Actualizar: tocar una persona de la lista, editar, "Actualizar" → `setValue()` sobre su uid.
- Eliminar: tocar una persona, "Eliminar", confirmar → `removeValue()`.

## Errores comunes
- "Permission denied": las reglas no permiten leer/escribir; revisa el paso 2.4.
- La lista nunca carga y no hay error: falta `firebase_url` en google-services.json, o el
  emulador no tiene internet.
- "File google-services.json is missing": no está en la carpeta `app/`.
