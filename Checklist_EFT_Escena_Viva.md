# Checklist EFT – Escena Viva

**Programación Orientada a Objetos (DSY1102) – Evaluación Final Transversal**
Mantenedor JavaFX con base de datos para el caso Taller de escenografía Escena Viva.

> Marca cada punto cambiando `[ ]` por `[x]` cuando esté hecho. Si lo suben al repositorio, GitHub muestra las casillas y el avance de cada sección.

## Datos de la pareja

| Dato | Completar |
| --- | --- |
| Integrantes |  |
| Sección |  |
| Variante asignada | Regla R__ · Interfaz I__ |
| URL del repositorio |  |

---

## 1. Repositorio y proyecto

- [ ] Repositorio creado según las instrucciones de la EFT
- [ ] Docente invitado como colaborador
- [ ] URL del repositorio informada al docente
- [ ] Proyecto base subido (Maven + JavaFX + conector de la BD)
- [ ] `db.properties` en `.gitignore` y `db.properties.example` sin clave subido
- [ ] Estructura de paquetes creada (`modelo`, `dao`, `servicio`, `controlador`, `util`)
- [ ] Ambos integrantes tienen commits desde sus propias cuentas

## 2. Modelo (condiciones C1–C6)

### CompaniaTeatral (clase tradicional)
- [ ] Atributo `codigo` (ficticio)
- [ ] Atributo `nombre` (se usa para la búsqueda)

### IValorizable (interfaz) – C3
- [ ] Interfaz con el método `calcularValor()`

### EncargoEscenografia (clase abstracta) – C1
- [ ] Implementa `IValorizable`
- [ ] `codigo` (formato `ESC-0000`, no editable)
- [ ] `descripcion`
- [ ] `fechaRegistro` (`LocalDate`, se asigna con `LocalDate.now()`)
- [ ] `estado : Estado` (parte en `REGISTRADO`)
- [ ] `compania : CompaniaTeatral` – C4
- [ ] `calcularValor()` queda sin implementar (abstracto)

### Subclases – C1 y C2
- [ ] `Panel`: `ancho`, `alto` (0,5 a 5 m) y `material` (cartón, madera o espuma)
- [ ] `Panel` implementa su propio `calcularValor()`
- [ ] `Utileria`: `objetos` (1 a 20) y `detalle` (simple, medio o complejo)
- [ ] `Utileria` implementa su propio `calcularValor()`

### Estado (enum) – C6
- [ ] Valores en orden: `REGISTRADO`, `EN_PROCESO`, `LISTO`, `CERRADO`
- [ ] Texto legible con `toString()` ("En proceso")
- [ ] Método `siguiente()` (solo si les toca R1)

## 3. Regla de cálculo – C2

| Tipo | Base | Opción | Recargo |
| --- | --- | --- | --- |
| Panel | $2.000 por m² (ancho × alto) | Cartón | $0 |
| Panel | | Madera | $5.000 |
| Panel | | Espuma | $3.000 |
| Utilería | $3.000 por objeto | Simple | $0 |
| Utilería | | Medio | $5.000 |
| Utilería | | Complejo | $10.000 |

- [ ] Panel 2 × 3 m de madera = **$17.000** (6 × $2.000 + $5.000)
- [ ] Utilería de 4 objetos con detalle complejo = **$22.000** (4 × $3.000 + $10.000)

## 4. Validaciones – C5 y C7

- [ ] Código con formato `ESC-` + cuatro dígitos
- [ ] Código no se repite
- [ ] Código no se puede modificar después de registrado
- [ ] Ancho y alto entre 0,5 y 5 metros
- [ ] Objetos entre 1 y 20
- [ ] Material, detalle y estado se eligen de una lista cerrada
- [ ] Ningún campo obligatorio queda vacío
- [ ] Cada dato inválido muestra un mensaje que dice qué corregir
- [ ] Solo datos ficticios, sin servicios externos (C8)

## 5. Base de datos y DAO – RF8

- [ ] Script SQL con tabla `compania` y tabla de encargos
- [ ] Clave foránea de encargos hacia compañía (relación 1 a muchos)
- [ ] `ConexionBD` lee los datos desde `db.properties`
- [ ] `CompaniaJdbcDAO` con sus operaciones
- [ ] `EncargoDAO.agregar()`
- [ ] `EncargoDAO.listar()`
- [ ] `EncargoDAO.buscar(texto)`
- [ ] `EncargoDAO.actualizar()`
- [ ] `EncargoDAO.eliminar(codigo)`
- [ ] Todas las consultas usan `PreparedStatement`
- [ ] No se usan archivos (texto, JSON) para guardar datos

## 6. Requisitos funcionales (RF1–RF7)

- [ ] **RF1** Registrar un encargo desde un formulario en una vista secundaria
- [ ] **RF1** Asociarlo a una compañía existente o registrarla en ese momento
- [ ] **RF2** Tabla con código, tipo, compañía, estado y valor calculado
- [ ] **RF3** Búsqueda en tiempo real por código o nombre de compañía
- [ ] **RF4** Editar: el formulario se abre con los datos cargados
- [ ] **RF4** Editar: el código no es editable y la tabla se actualiza al guardar
- [ ] **RF5** Eliminar con confirmación previa
- [ ] **RF6** Al elegir el tipo, solo se habilitan sus datos propios
- [ ] **RF7** Todas las vistas usan `estilos.css`

## 7. Vistas JavaFX

### Vista principal (`Principal.fxml` + `PrincipalController`)
- [ ] Campo de búsqueda
- [ ] Tabla de encargos
- [ ] Botón Nuevo encargo
- [ ] Botón Editar
- [ ] Botón Eliminar

### Formulario (`Formulario.fxml` + `FormularioController`)
- [ ] Selector de tipo (Panel / Utilería)
- [ ] Datos comunes: código, descripción, compañía y estado
- [ ] Datos del tipo elegido
- [ ] Botones Guardar y Cancelar

## 8. Variante asignada

Marca solo la regla y el requisito de interfaz que les tocaron.

**Regla de negocio**
- [ ] **R1** Avance de estado: solo al siguiente; un encargo Cerrado no se edita ni elimina
- [ ] **R2** Límite por compañía: máximo 5 encargos
- [ ] **R3** Capacidad por tipo: máximo 8 Paneles y 8 Utilerías activos (sin contar Cerrados)
- [ ] **R4** Descuento: 10 % si la compañía tiene 3 o más encargos

**Requisito de interfaz**
- [ ] **I1** Tema con colores acordes al teatro
- [ ] **I2** Cada fila de la tabla con un estilo según su estado
- [ ] **I3** Filtro Todos / Panel / Utilería combinado con la búsqueda
- [ ] **I4** Indicadores de cantidad y suma del valor, actualizados tras cada operación

## 9. Pruebas

- [ ] Registrar un Panel y una Utilería, y ver ambos en la misma tabla
- [ ] Registrar un encargo con compañía nueva y otro con compañía existente
- [ ] Verificar los dos ejemplos de cálculo ($17.000 y $22.000)
- [ ] Intentar un código repetido y uno inválido (`ESC-12`)
- [ ] Ingresar ancho 6 m y 0 objetos, y ver el mensaje de error
- [ ] Buscar por código y por compañía (con y sin resultados)
- [ ] Editar un encargo y comprobar que el código está bloqueado
- [ ] Eliminar: cancelar una vez y luego confirmar
- [ ] Cerrar y reabrir la app: los datos siguen ahí
- [ ] Probar la variante en su caso límite

## 10. Antes de entregar

- [ ] El proyecto compila y ejecuta sin errores
- [ ] Nombres de clases, atributos y métodos coherentes con el caso
- [ ] Último commit subido por ambos integrantes
- [ ] Repasamos las reglas de uso de IA de la EFT
- [ ] Cada integrante puede explicar cualquier clase en la defensa
