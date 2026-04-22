# VibeCheck 🌟
### Prototipo v0.4 — Android · Kotlin · Firebase · Google Maps

Aplicación Android que muestra en tiempo real qué lugares de tu ciudad
están "vivos" en este momento, basándose en las vibras que los usuarios
reportan al llegar a un sitio.

---

## 🚀 Cómo abrir el proyecto

1. Abre **Android Studio** (Hedgehog o superior)
2. `File → Open` → selecciona la carpeta `VibeCheck`
3. Espera a que Gradle sincronice
4. Sigue los pasos de configuración abajo antes de correr

---

## 🔑 Configuración de APIs (obligatoria para correr)

### 1. Firebase

1. Ve a [https://console.firebase.google.com](https://console.firebase.google.com)
2. Crea un proyecto nuevo (ej. `vibecheck-app`)
3. Agrega una app Android con package: **`com.vibecheck.app`**
4. Descarga el archivo **`google-services.json`**
5. **Reemplaza** `app/google-services.json` con el que descargaste
6. En Firebase Console habilita:
   - **Authentication** → Sign-in methods → Email/Password ✅ y Google ✅
   - **Firestore Database** → Crear base de datos en modo prueba
7. En `app/src/main/res/values/strings.xml` reemplaza:
   ```xml
   <string name="default_web_client_id">TU_WEB_CLIENT_ID.apps.googleusercontent.com</string>
   ```
   *(lo encuentras en Firebase Console → Authentication → Google → Web SDK configuration)*

### 2. Google Maps

1. Ve a [https://console.cloud.google.com](https://console.cloud.google.com)
2. Habilita la API: **Maps SDK for Android**
3. Crea una API Key (restricción: Android apps → tu SHA-1)
4. En `app/build.gradle` reemplaza:
   ```groovy
   manifestPlaceholders = [MAPS_API_KEY: "TU_GOOGLE_MAPS_API_KEY"]
   ```

### 3. SHA-1 para Google Sign-In

En Android Studio → Terminal:
```bash
./gradlew signingReport
```
Copia el SHA-1 de `debug` y agrégalo en:
- Firebase Console → Configuración del proyecto → Tus apps → Agregar huella digital

---

## 🗂 Estructura del proyecto

```
VibeCheck/
├── app/src/main/
│   ├── java/com/vibecheck/app/
│   │   ├── data/
│   │   │   ├── model/        ← Place, Vibe, VibeType
│   │   │   └── repository/   ← VibeRepository (Firebase)
│   │   └── ui/
│   │       ├── splash/       ← SplashActivity (popup inicial)
│   │       ├── auth/         ← AuthActivity (login/registro)
│   │       ├── map/          ← MainActivity + ViewModel + Google Maps
│   │       └── vibes/        ← VibeBottomSheet + PlacesAdapter
│   └── res/
│       ├── layout/           ← Todos los XMLs de pantallas
│       ├── values/           ← Colores, strings, temas
│       ├── drawable/         ← Fondos y shapes personalizados
│       ├── raw/              ← Estilo personalizado del mapa (beige)
│       └── anim/             ← Animación fade_in_up
└── google-services.json      ← ⚠️ Reemplazar con el tuyo
```

---

## 📱 Flujo de la app

```
SplashActivity  →  MainActivity (mapa)
                        ↓
                   [tap marcador / FAB]
                        ↓
              ¿Sesión activa? ──No──→ AuthActivity
                        ↓ Sí
                  VibeBottomSheet
                  (tipo + intensidad + mensaje)
                        ↓
                  Firebase Firestore
                  colección: "vibes"
```

---

## 🛠 Tecnologías

| Tech | Uso |
|------|-----|
| Kotlin | Lenguaje principal |
| Firebase Auth | Login email + Google |
| Firebase Firestore | Almacén de vibras en tiempo real |
| Google Maps SDK | Mapa interactivo con marcadores |
| ViewModel + LiveData | Arquitectura MVVM |
| Material Components 3 | UI: chips, bottom sheet, FAB |
| Coroutines | Operaciones asíncronas |

---

## 📋 Colecciones Firestore

### `vibes`
```
{
  placeId:   "p1",
  placeName: "Zona Gastro Angelópolis",
  vibeType:  "🔥 Ardiendo",
  intensity: 85,
  message:   "Lleno y delicioso!",
  userId:    "uid_firebase",
  userName:  "Ana",
  createdAt: Timestamp
}
```

### `places` (opcional — o usa los datos demo del repo)
```
{
  name:        "Zona Gastro Angelópolis",
  area:        "Angelópolis",
  emoji:       "🍜",
  latitude:    19.0231,
  longitude:   -98.2389,
  vibeScore:   94,
  currentVibe: "🔥 Ardiendo",
  activeUsers: 38
}
```

---

## ⚡ Funcionalidades del prototipo (v0.4)

- [x] Splash animado con chips de vibras
- [x] Login con email/contraseña
- [x] Registro de cuenta nueva
- [x] Login con Google
- [x] Mapa con estilo beige personalizado
- [x] Marcadores con color según score
- [x] Bottom sheet para registrar vibra
- [x] Selector de tipo + intensidad + mensaje
- [x] Guardar vibra en Firestore
- [x] RecyclerView horizontal de lugares activos
- [x] Datos demo si Firebase no está configurado

## 🔜 Pendiente (v1.0)

- [ ] Decaimiento automático del Vibe Score (Cloud Functions)
- [ ] Notificaciones cuando un lugar cercano se activa
- [ ] Perfil de usuario con historial de vibras
- [ ] Filtros por tipo de vibra en el mapa
- [ ] Clustering de marcadores
