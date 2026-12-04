# Crocanti Chicken · App ADMIN

Aplicación Android para el personal de Crocanti Chicken: cocina, pedidos,
repartidores, caja, crédito, producción y analítica.

Forma parte del sistema **Crocanti Chicken** junto con CLIENTE, REPARTIDOR,
el backend REST con Neon PostgreSQL y el CRM web.

## Arquitectura

Patrón **MVVM + Offline-First** con Kotlin y Jetpack Compose:

```text
Compose Screen
     │
     ▼
ViewModel (StateFlow / mutableStateOf)
     │
     ▼
Repository ──────────────► Retrofit + JWT ──────► API REST
     │                                              │
     ▼                                              ▼
Room (productos, promociones, cola)            Neon PostgreSQL
     │
     ▼
SyncWorker (WorkManager) ──► POST /api/sync
```

Capas:

- `ui/screens` → pantallas Compose y navegación por rol.
- `viewmodel` → estado de UI y acciones.
- `data/repository` → reglas y sincronización.
- `data/local` → Room: productos, promociones, usuarios y operaciones pendientes.
- `data/remote` → Retrofit, DTOs e interceptor JWT.
- `data/mapper` → DTO ↔ entidad ↔ modelo.
- `util` → reglas puras: estados, cocina, agrupación de salidas, claves.
- `worker` → sincronización periódica y recordatorios de crédito.
- `session` → DataStore para la sesión.

### Roles

| Rol | Acceso |
| --- | --- |
| `dueño` / `administrador` | Todo: catálogo, pedidos, cocina, repartidores, caja, crédito, producción y analítica |
| `cajero` | Pedidos, comandas, asignación de repartidores, caja y pagos |
| `cocina` / `cocinero` | Tablero de comandas y producción sugerida |

Los permisos se validan en el backend; la UI solo los refleja.

## Funcionalidades

- CRUD de productos y promociones con validación de precio y descuento.
- Catálogo con productos visibles/ocultos y sincronización offline.
- Cola de pedidos con cambio de estado y agrupación de salidas de hasta 3 pedidos.
- Tablero de cocina por columnas, con alerta después de 20 minutos.
- Asignación de repartidores disponibles y control de carga.
- Cierre de caja con QR, efectivo y conciliación bancaria.
- Crédito del negocio: simulación de cuota, solicitudes y cronograma.
- Producción sugerida ML-01 por franja, con preparado y merma.
- Analítica del día: ventas, ticket, productos y tiempos.
- Sincronización con estados `PENDIENTE`, `ENVIANDO`, `SINCRONIZADO` y `ERROR`.

### Producción sin conexión

La pantalla `ProduccionScreen` funciona sin red:

1. La última respuesta de `GET /api/produccion/sugerida` se guarda en Room
   (`produccion_cache`).
2. Si no hay conexión, se muestra esa copia y un aviso de modo offline.
3. Al guardar `preparado` y `merma`, la operación se encola en
   `produccion_pendientes` y se actualiza la caché local.
4. Al volver la red, la cola se reintenta contra
   `POST /api/produccion/preparado`.
5. Los roles `dueño` y `cocina` pueden entrar a producción.

## Requisitos

- Android Studio reciente.
- JDK 17 o 21.
- Android SDK 37.
- Backend Crocanti por HTTPS (Render) o local.

## Cómo ejecutar

```powershell
git clone https://github.com/46855344-ux/S8_ADMIN.git
cd S8_ADMIN
```

Crea `local.properties` con tu SDK:

```properties
sdk.dir=C:\\Users\\TU_USUARIO\\AppData\\Local\\Android\\Sdk
```

Compila contra Render:

```powershell
.\gradlew.bat :app:assembleDebug
```

O contra el backend local:

```powershell
.\gradlew.bat :app:assembleDebug -PbaseUrl=http://127.0.0.1:3000/
adb reverse tcp:3000 tcp:3000
```

Instala el APK:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

### Pruebas

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Cubren estados de pedido, tiempos de cocina, agrupación de salidas, mapeo y claves.

## Capturas

Icono de la app:

<img src="docs/capturas/icono.png" alt="Icono ADMIN" width="120">

Splash de la aplicación en Android:

![Splash ADMIN](docs/capturas/splash.png)

## Estructura del proyecto

```text
app/src/main/java/com/example/crocanti_chiken_s5/
├── data/
│   ├── local/          # Room, DAOs, entidades, sesión
│   ├── remote/         # RetrofitAdmin, DTOs, TokenStore
│   ├── mapper/
│   └── repository/
├── di/
├── model/
├── ui/                 # screens, components, navigation, theme
├── util/
├── viewmodel/
└── worker/
```

## Seguridad

- No se versionan `.env`, `local.properties`, keystores ni claves.
- El JWT se envía en la cabecera `Authorization`.
- La sesión se guarda en DataStore.
- Los endpoints de escritura requieren rol de dueño o cajero según corresponda.

## Repositorios relacionados

- [CLIENTE](https://github.com/46855344-ux/WallpaCrocante_Cliente)
- [REPARTIDOR](https://github.com/46855344-ux/REPARTIDOR_APP)
- [Backend + CRM](https://github.com/46855344-ux/crocanti_ML_ETA_PBI)
