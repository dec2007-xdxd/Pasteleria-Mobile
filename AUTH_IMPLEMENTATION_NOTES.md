# Autenticación local de Pastelería Mobile

## Alcance

Se agregó una cuenta de administración por instalación, sin cuentas remotas ni permiso de red. El acceso protege el contenedor completo de la app; la barra inferior y las rutas administrativas solo aparecen después de autenticar.

## Decisiones técnicas

- **Contraseñas y código de recuperación:** PBKDF2 con HMAC-SHA-256, 600,000 iteraciones y salt aleatorio independiente. El número de iteraciones queda en Room junto con cada hash. La derivación se ejecuta en `Dispatchers.IO`; las comparaciones usan `MessageDigest.isEqual`.
- **Código de recuperación:** se generan 160 bits con `SecureRandom`. Room solo conserva su hash. Mientras el administrador todavía no confirma que guardó el código, se conserva una copia cifrada con AES-GCM y una clave de Android Keystore. Así, cerrar la app durante esa pantalla no pierde el único código disponible.
- **Recordar sesión:** se genera un token aleatorio. Room almacena su SHA-256 y DataStore conserva el token cifrado con AES-GCM, usando Android Keystore. Sin la casilla activada, el token vive en la memoria del proceso y se valida contra su hash en Room.
- **Bloqueo de intentos:** cinco intentos incorrectos bloquean el acceso o la recuperación durante un minuto. Los contadores viven en Room y sobreviven al cierre de la app.
- **Recuperación y cambio de contraseña:** los nuevos hashes, el nuevo código y la invalidación de sesiones se actualizan juntos en Room. La cuenta queda pendiente de confirmar el código nuevo, que puede volver a mostrarse tras reiniciar la app.
- **Tema visual:** las pantallas usan `MaterialTheme.colorScheme`. `MainActivity` sigue leyendo `modoOscuro` de `PreferenciasManager`; cerrar sesión o recuperar la cuenta no altera esa preferencia ni agrega un selector. Las pantallas de autenticación no agregan el ícono de corazón.
- **Migración:** `MIGRATION_1_2` crea únicamente la tabla `admin_account`. No borra ni reconstruye clientes, rellenos, pedidos o relaciones.

El factor PBKDF2 corresponde a la recomendación publicada por OWASP para PBKDF2-HMAC-SHA256. DataStore se incorporó con la dependencia estable `androidx.datastore:datastore-preferences:1.2.1` documentada por Android.

## Archivos creados

- `data/local/entity/AdminAccountEntity.kt`: credenciales derivadas, salts, parámetros PBKDF2, estado de configuración, límites y hash de sesión.
- `data/local/dao/AdminAccountDao.kt`: consultas y escrituras para la cuenta, límites e invalidaciones.
- `data/local/database/AuthMigration.kt`: migración no destructiva de Room 1 a 2.
- `data/auth/AuthCrypto.kt`: PBKDF2-HMAC-SHA256, salts, códigos y tokens aleatorios, comparación de hashes.
- `data/auth/KeystoreVault.kt`: cifrado AES-GCM con Android Keystore.
- `data/auth/AuthSessionStore.kt`: token persistente cifrado en Preferences DataStore.
- `data/repository/AuthRepository.kt`: configuración, autenticación, recuperación y cambio de contraseña.
- `ui/auth/AuthViewModel.kt`: estado del flujo y operaciones fuera del hilo principal.
- `ui/auth/AuthScreens.kt`: configuración, login, código, recuperación y nueva contraseña.
- `ui/screen/pages/ajustes/SeguridadScreen.kt`: formulario para cambiar la contraseña.
- `app/src/test/java/com/example/pasteleria/AuthCryptoTest.kt`: pruebas unitarias de hash, salts y normalización del código.
- `app/src/androidTest/java/com/example/pasteleria/AuthMigrationTest.kt`: prueba de migración que conserva clientes, pedidos, rellenos y sus relaciones.

- `app/src/androidTest/java/com/example/pasteleria/AuthRepositoryTest.kt`: prueba de la cuenta única, interrupción con código pendiente, recuperación, cambio de contraseña e invalidación de tokens.

## Archivos modificados

- `PasteleriaDatabase.kt`: versión 2, nueva entidad/DAO y migración 1 a 2.
- `ScreenContainer.kt` y `NavGraph.kt`: barrera de autenticación, rutas protegidas y acceso a Seguridad.
- `AjustesScreen.kt`: sección Seguridad y confirmación de cierre de sesión.
- `app/build.gradle.kts` y `gradle/libs.versions.toml`: DataStore Preferences 1.2.1.

- Las reglas `backup_rules.xml` y `data_extraction_rules.xml` excluyen la base de Room y el token de las copias automáticas y transferencias entre dispositivos. Room comparte el archivo con los datos del negocio, así que esta exclusión también alcanza esos datos. La persistencia local se conserva.

## Verificación en Android Studio

- Sincronización de Gradle y compilación de depuración correctas en el repositorio local. Se ejecutaron `:app:assembleDebug`, `:app:testDebugUnitTest` y `:app:connectedDebugAndroidTest` desde el panel de Gradle de Android Studio.
- Pruebas unitarias, 3 de 3. Las pruebas de autenticación comprobaron la derivación, sales independientes y normalización del código.
- Pruebas instrumentadas en Medium Phone con Android 17, 4 de 4. Incluyeron la migración 1 → 2 con registros relacionados, el CRUD existente con reapertura de Room y la prueba de cuenta única, código pendiente, recuperación, invalidación de tokens, cambio de contraseña y bloqueo temporal.
- En el emulador se comprobó que el arranque muestra la configuración inicial, oculta la navegación administrativa y valida el formulario vacío.
- La última verificación repitió las tres tareas con `--offline` y obtuvo 3 pruebas unitarias y 4 instrumentadas sin fallos. Medium Phone (2) permaneció en modo avión durante la suite instrumentada. El APK entregado salió de `assembleDebug` en esta ejecución.

### Pruebas manuales con una cuenta ficticia

- En Medium Phone (2) se completó la configuración inicial. Al detener el proceso antes de confirmar el código y volver a ejecutar la app, apareció el mismo código pendiente. La confirmación llevó al inicio de sesión.
- Se comprobó que el icono muestra y vuelve a ocultar la contraseña, y que los grupos del código se muestran completos en dos líneas.
- Con modo avión activo y Wi-Fi y datos móviles apagados, la contraseña correcta abrió el panel y la incorrecta mostró el mensaje de error.
- Al detener y volver a ejecutar la app sin «Recordar mi sesión», apareció el login. Con la casilla activada se restauró el acceso después de detener el proceso y después de reiniciar Android. El modo oscuro se conservó.

- Se probó «Restablecer preferencias» con la cuenta ficticia. Al cerrar la sesión, la app regresó al login con el tema seleccionado. Atrás salió al lanzador y al reabrir se siguieron solicitando credenciales.
- En modo avión y con tema oscuro, un código válido abrió el formulario de nueva contraseña. La rotación del código, el rechazo del anterior y la invalidación de tokens se comprobaron con la prueba instrumentada.

- Se registró un cliente ficticio en modo avión. La interfaz pidió confirmación antes de eliminarlo y «Cancelar» conservó el registro. La eliminación efectiva de clientes, rellenos y pedidos se comprobó con la prueba instrumentada de CRUD.
- En una sesión sin recordar, minimizar la app y reanudarla devolvió a la misma pantalla de Clientes con la sesión activa.

## Alcance de la protección

La autenticación protege el acceso local de la aplicación. Quien pierda la contraseña y el código de recuperación carece de una vía de recuperación remota. Un dispositivo rooteado o modificado queda fuera de las garantías de este mecanismo.
