# Pastelería Mobile

Aplicación Android para administrar la operación diaria de una pastelería: clientes, catálogo de rellenos, pedidos y entregas.

## Estado del proyecto

El proyecto está en desarrollo. La aplicación gestiona la operación y la cuenta de administrador en el propio dispositivo. Los datos se almacenan localmente.

## Funcionalidades

- **Cuenta de administrador:** configura una cuenta local al abrir la aplicación por primera vez. Puedes recordar la sesión, cambiar la contraseña y recuperar el acceso con el código de recuperación generado por la app. Guarda el código en un lugar seguro.
- **Recordatorios de entrega:** Android puede mostrar un aviso con los pedidos programados para el día siguiente. En Android 13 o superior, concede el permiso de notificaciones para recibirlo.

- **Panel principal:** muestra cuántos pedidos tienen entrega hoy y accesos a las secciones principales.
- **Clientes:** registro, consulta, búsqueda por nombre o teléfono, edición y eliminación. No se permite eliminar clientes con pedidos asociados.
- **Rellenos:** registro, consulta, búsqueda por nombre o descripción, edición y eliminación. No se permite eliminar rellenos asociados a pedidos.
- **Pedidos:** alta, consulta, búsqueda por cliente, folio o relleno, edición y eliminación. Un pedido guarda cliente, número de personas, uno o más rellenos, fecha y hora de entrega, dirección y costo.
- **Agenda:** consulta pedidos por fecha, cambia entre días, muestra el número de entregas y el total del día, y permite ver o editar cada pedido.
- **Ajustes:** guarda el nombre, teléfono y dirección del negocio, permite activar el modo oscuro y restablecer las preferencias.

Los formularios validan los campos obligatorios, que el número de personas sea mayor que cero, que el pedido tenga al menos un relleno y que el costo sea válido y mayor que cero.

## Tecnologías

- Kotlin y Android.
- Jetpack Compose y Material 3 para la interfaz.
- Navigation Compose para la navegación.
- ViewModel, StateFlow y corrutinas para el estado de pantalla y las operaciones asíncronas.
- Room sobre SQLite para clientes, rellenos y pedidos.
- SharedPreferences para las preferencias del negocio y el tema.
- Preferences DataStore y Android Keystore para guardar cifrada la sesión cuando se activa «Recordar sesión».
- AlarmManager y notificaciones de Android para los recordatorios de entrega.
- Gradle con Kotlin DSL y KSP para generar el código de Room.

## Arquitectura y almacenamiento

Las pantallas Compose se comunican con sus ViewModels. Estos usan el repositorio RoomPasteleriaRepository, que concentra las operaciones y validaciones de datos; Room expone los cambios mediante Flow.

La base local se llama pasteleria.db. Contiene clientes, rellenos, pedidos y la relación de varios a varios entre pedidos y rellenos. Las claves foráneas impiden borrar clientes o rellenos que todavía están vinculados a pedidos; al eliminar un pedido se eliminan sus relaciones con los rellenos.

Las preferencias del negocio se guardan en SharedPreferences. Room guarda las credenciales derivadas de la cuenta local. La migración de Room de la versión 1 a la 2 incorpora la cuenta y conserva los datos del negocio.

## Requisitos

- Android Studio y Android SDK Platform 37 para compilar.
- Gradle Wrapper 9.5, Android Gradle Plugin 9.3.3 y JDK 25 para el proceso de Gradle.
- Android 7.0 (API 24) o posterior para instalar la aplicación.

El identificador de la aplicación es com.example.pasteleria y su versión declarada es 1.0. La configuración de compilación usa compatibilidad de código Java 11. El wrapper de Gradle y la configuración del JDK del proceso están incluidos en el repositorio.

## Compilar e instalar

Clona el repositorio y abre la carpeta en Android Studio para sincronizar Gradle y ejecutar la configuración app.

En Windows:

~~~powershell
git clone https://github.com/dec2007-xdxd/Pasteleria-Mobile.git
cd Pasteleria-Mobile
.\gradlew.bat assembleDebug
~~~

En macOS o Linux:

~~~bash
git clone https://github.com/dec2007-xdxd/Pasteleria-Mobile.git
cd Pasteleria-Mobile
./gradlew assembleDebug
~~~

El APK de depuración se genera en app/build/outputs/apk/debug/app-debug.apk. Con un emulador o dispositivo Android conectado también se puede instalar con .\gradlew.bat installDebug en Windows o ./gradlew installDebug en macOS/Linux.

## Pruebas

El repositorio incluye pruebas de persistencia y operaciones CRUD de Room, migración de la base de datos, autenticación, recuperación y cambio de contraseña, además de pruebas unitarias de la derivación de credenciales.

~~~powershell
.\gradlew.bat test
.\gradlew.bat connectedAndroidTest
~~~

En macOS o Linux, sustituye .\gradlew.bat por ./gradlew. connectedAndroidTest requiere un emulador iniciado o un dispositivo conectado.

## Estructura

~~~text
app/src/main/java/com/example/pasteleria/
├── data/
│   ├── auth/         # Criptografía y almacenamiento de sesión
│   ├── local/        # Room, entidades, DAO y preferencias
│   ├── mapper/       # Conversión entre entidades y modelos
│   ├── model/        # Modelos del dominio
│   └── repository/   # Acceso y validación de datos
├── notificaciones/  # Programación y envío de recordatorios
└── ui/
    ├── auth/         # Configuración de cuenta, acceso y recuperación
    ├── components/   # Componentes reutilizables de Compose
    ├── screen/
    │   ├── container/ # Navegación, contenedor y ViewModel compartido
    │   ├── main/      # Panel principal
    │   └── pages/     # Clientes, pedidos, rellenos, agenda y ajustes
    └── theme/        # Colores, tipografía y tema
~~~

## Contribuir

Para proponer un cambio, crea una rama desde main, describe el cambio y abre un pull request. Incluye pasos para reproducir cualquier corrección y ejecuta las pruebas disponibles cuando sea posible.

## Licencia

Este repositorio no contiene actualmente un archivo LICENSE; la licencia está pendiente de definirse.
