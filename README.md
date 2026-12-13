# Escena Viva – Gestión de Encargos

Mantenedor JavaFX + MySQL para el caso **Taller de escenografía Escena Viva**
(EFT DSY1102 Programación Orientada a Objetos, DuocUC).

## Requisitos

| Herramienta | Versión |
| --- | --- |
| JDK | 21 |
| MySQL | 8.0.16 o superior, o MariaDB (la que trae XAMPP sirve) |
| Maven | No hace falta instalarlo: el proyecto trae `mvnw` |
| IDE (opcional) | IntelliJ IDEA |

JavaFX 21 y el conector `mysql-connector-j` los descarga Maven desde el `pom.xml`.

---

## ⚠️ Antes de abrir la app: levanta la base de datos

La app **no funciona sin la base de datos encendida**. Si MySQL está apagado o
la base `escena_viva` no existe, aparece una alerta de error
(*"No fue posible cargar los encargos desde la base de datos."*).

Esa alerta **no deja de aparecer**: se muestra cada vez que se carga una vista,
o sea al abrir la app, al volver a **Encargos**, al entrar a **Crear Encargo**
y al intentar guardar. Cerrarla no sirve de nada mientras la base siga apagada.

**Solución:** cierra la app, sigue los pasos 1 a 3 de abajo y vuelve a
abrirla. Si la base ya está encendida y la app sigue abierta, basta con hacer
clic en **Encargos** en el menú lateral para que vuelva a cargar los datos.

---

## 1. Encender MySQL

**Con XAMPP (macOS o Windows):**
1. Abre el panel de XAMPP (*XAMPP Control Panel* / *manager-osx*).
2. Inicia **MySQL Database** (en macOS: pestaña *Manage Servers* → *Start*).
3. Espera a que quede en verde / *Running*. Usa el puerto **3306**.

**Con MySQL instalado aparte:** inicia el servicio
(`brew services start mysql` en macOS, o desde *Servicios* en Windows).

## 2. Crear la base de datos

El script `sql/escena_viva.sql` crea la base `escena_viva`, sus tablas, el
trigger que bloquea el cambio de código y 6 encargos de prueba ficticios.

> El script parte con `DROP DATABASE IF EXISTS escena_viva`: si lo vuelves a
> ejecutar, **se borran los datos que hayas registrado** y quedan solo los de prueba.

**Opción A – phpMyAdmin (XAMPP):**
1. Entra a <http://localhost/phpmyadmin>.
2. Pestaña **Importar** → elige `sql/escena_viva.sql` → **Importar**.
3. Debe aparecer la base `escena_viva` con las tablas `compania` y `encargo`.

**Opción B – Terminal:**
```bash
mysql -u root -p < sql/escena_viva.sql
```
(En XAMPP para macOS el cliente está en `/Applications/XAMPP/bin/mysql`.)

## 3. Configurar la conexión

El archivo con la clave **no se sube a GitHub** (está en `.gitignore`), así que
cada integrante lo crea en su equipo:

1. Copia `src/main/resources/database.properties.example`
   como `src/main/resources/database.properties`.
2. Completa tus datos:
   ```properties
   db.url=jdbc:mysql://localhost:3306/escena_viva
   db.user=root
   db.password=
   ```
   En XAMPP el usuario `root` viene **sin clave**: deja `db.password=` vacío.

> Si falta `database.properties`, la app no muestra la alerta: falla al
> abrir con el error *"No se encontró database.properties"*.

## 4. Ejecutar la app

**Desde la terminal**, en la carpeta del proyecto:
```bash
./mvnw clean javafx:run          # macOS / Linux
mvnw.cmd clean javafx:run        # Windows
```

**Desde IntelliJ:** abre el proyecto, espera a que Maven descargue las
dependencias y ejecuta el panel *Maven* → `Plugins` → `javafx` → `javafx:run`.

Si todo está bien, se abre la ventana **Gestión de Escenografía - Escena Viva**
con los 6 encargos de prueba en la tabla.

---

## Problemas frecuentes

| Síntoma | Causa | Qué hacer |
| --- | --- | --- |
| La alerta de error de base de datos aparece una y otra vez | MySQL apagado o base `escena_viva` no creada | Pasos 1 y 2, luego reabrir la app o hacer clic en **Encargos** |
| *Access denied for user 'root'* | Clave incorrecta en `database.properties` | Revisa `db.user` y `db.password` (en XAMPP, vacía) |
| *Unknown database 'escena_viva'* | No se importó el script | Paso 2 |
| *Communications link failure* | MySQL no está escuchando en el puerto 3306 | Revisa que MySQL esté *Running* y el puerto en `db.url` |
| *No se encontró database.properties* | Falta el archivo de configuración | Paso 3 |
| La tabla aparece vacía, sin alerta | La base existe pero sin datos | Vuelve a importar el script (borra lo registrado) |

## Estructura

```
escena-viva/
├── sql/escena_viva.sql              Script de la base de datos (MySQL)
├── pom.xml                          Dependencias: JavaFX 21 y mysql-connector-j
└── src/main/
    ├── java/cl/duoc/escenaviva/
    │   ├── App.java                 Punto de entrada
    │   ├── config/ConexionBD.java   Lee database.properties y abre la conexión
    │   ├── model/                   EncargoEscenografia, EncargoPanel, EncargoUtileria,
    │   │                            CompaniaTeatral, Estado, IValorizable
    │   ├── dao/                     Interfaces DAO e implementaciones JDBC
    │   ├── repository/              Listas en memoria y validaciones de negocio
    │   ├── controller/              Controladores de las vistas y Navegador
    │   └── view/components/         Componentes visuales reutilizables
    └── resources/
        ├── database.properties.example
        └── cl/duoc/escenaviva/view/ Vistas FXML y styles/styles.css
```
