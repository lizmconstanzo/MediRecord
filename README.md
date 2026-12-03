# MediRecord

Aplicación web en Java para gestionar medicamentos, tratamientos (horarios) e historial de tomas.

## Stack y versiones
- **Java:** JDK 25 (configurado en `pom.xml`)
- **Servidor de aplicaciones:** Apache Tomcat 11 (Jakarta EE — usar siempre `jakarta.servlet.*` y `jakarta.servlet.http.*`, nunca `javax.servlet.*`)
- **Base de datos:** MySQL 8.0+
- **Gestión de dependencias y build:** Apache Maven (`<packaging>war</packaging>`) con `mysql-connector-j`, `jakarta.servlet-api` (`provided`), JSTL y `jbcrypt`

## Arquitectura y estructura del proyecto
- `src/main/java/com/medirecord/model`: entidades `Usuario`, `Medicamento`, `Tratamiento` e `HistorialToma`
- `src/main/java/com/medirecord/dao`: acceso a datos mediante JDBC y `PreparedStatement` (iniciando con `MedicamentoDAO`)
- `src/main/java/com/medirecord/service`: lógica de negocio y validaciones
- `src/main/java/com/medirecord/controller`: Servlets (`@WebServlet`)
- `src/main/java/com/medirecord/util`: utilidades y conexión a base de datos (`ConexionDB`)
- `src/main/resources`: archivos de configuración (`db.properties` ignorado en Git; usar `db.properties.example` como plantilla)
- `src/main/webapp`: vistas JSP, recursos estáticos (`css/estilos.css`) y `WEB-INF/web.xml`
- `sql/schema.sql`: script de creación de la base de datos `medirecord`, las 4 tablas, claves foráneas y datos de prueba

## Configuración de MySQL y base de datos
1. Inicia el servicio de **MySQL 8.0+**.
2. Conéctate como `root` (en MySQL Workbench o consola) y ejecuta `sql/schema.sql` para crear la base de datos `medirecord`, las tablas `usuarios`, `medicamentos`, `tratamientos` e `historial_tomas`, sus relaciones y los registros iniciales.
3. Asegúrate de que el usuario `medirecord_app` tenga permisos sobre `medirecord.*` (evitando usar `root` desde la aplicación).
4. Copia `src/main/resources/db.properties.example` a `src/main/resources/db.properties` y completa los datos de conexión locales (`db.properties` no debe subirse al repositorio).

## Cómo compilar y arrancar
1. Abre **MediRecord** como proyecto Maven en tu IDE (por ejemplo Eclipse).
2. Ejecuta **Maven > Update Project...** (`Alt + F5`) para descargar dependencias y comprueba que no haya errores en la pestaña **Problems**.
3. Verifica la conexión a la base de datos con `ConexionDB` antes de levantar el servidor.
4. Agrega el proyecto a **Apache Tomcat 11** y arranca el servidor.

## Flujo de trabajo del equipo (Fase 1 en adelante)
- Mantener la rama principal estable; trabajar las funcionalidades en ramas dedicadas (`feature/...`) y hacer commits pequeños y descriptivos.
- Verificar que el proyecto compile sin errores y que no se incluyan credenciales reales antes de integrar cambios.

## Convenciones del proyecto
- **Jakarta EE / Tomcat 11:** Usar siempre `jakarta.servlet.*` y `jakarta.servlet.http.*` (nunca `javax.servlet.*`).
- **Coherencia modelo - SQL - DAO:** Respetar los nombres de campos y columnas ya definidos en las clases del modelo, `MedicamentoDAO` y `sql/schema.sql`.
- **Seguridad y buenas prácticas:** No subir `db.properties` ni contraseñas reales; usar `PreparedStatement` en consultas SQL y no mezclar acceso a datos dentro de los JSP.

## Solución de problemas frecuentes
- **Errores al reejecutar `sql/schema.sql`:** Si alguna tabla ya existía con columnas anteriores, revisa su estructura con `DESCRIBE nombre_tabla;` antes de volver a insertar datos de prueba.
- **Errores de XML o dependencias en Eclipse:** Ejecuta **Maven > Update Project...** (`Alt + F5`), revisa la pestaña **Problems** y verifica que el proyecto use codificación `UTF-8`.

## Entrega y demo (por completar en Fase 8)
- **Capturas de pantalla:** *(Agregar capturas de cada vista cuando estén listas).*
# MediRecord

Aplicación web en Java para gestionar medicamentos, tratamientos (horarios) e historial de tomas.

## Stack y versiones
- **Java:** JDK 25 (configurado en `pom.xml`)
- **Servidor de aplicaciones:** Apache Tomcat 11 (Jakarta EE — usar siempre `jakarta.servlet.*` y `jakarta.servlet.http.*`, nunca `javax.servlet.*`)
- **Base de datos:** MySQL 8.0+
- **Gestión de dependencias y build:** Apache Maven (`<packaging>war</packaging>`) con `mysql-connector-j`, `jakarta.servlet-api` (`provided`), JSTL y `jbcrypt`

## Arquitectura y estructura del proyecto
- `src/main/java/com/medirecord/model`: clases abstractas `Entidad` y `EntidadDeUsuario`; entidades `Usuario`, `Medicamento`, `Tratamiento`, `HistorialToma` y el enum `EstadoToma`
- `src/main/java/com/medirecord/dao`: acceso a datos mediante JDBC y `PreparedStatement`; clase abstracta `BaseDAO<T>` y DAO concretos
- `src/main/java/com/medirecord/service`: lógica de negocio y validaciones; clase abstracta `BaseService<T>`
- `src/main/java/com/medirecord/controller`: clase abstracta `BaseServlet` y Servlets (`@WebServlet`)
- `src/main/java/com/medirecord/util`: utilidades y conexión a base de datos (`ConexionDB`)
- `src/main/resources`: archivos de configuración (`db.properties` ignorado en Git; usar `db.properties.example` como plantilla)
- `src/main/webapp`: vistas JSP, y `WEB-INF/web.xml`
- `sql/schema.sql`: script de creación de la base de datos `medirecord`, las 4 tablas, claves foráneas y datos de prueba

## Diseño orientado a objetos

El proyecto usa **clases abstractas** en cada capa para evitar código repetido y obligar a las subclases a implementar lo que les es propio:

```mermaid
classDiagram
    class Entidad {
        <<abstract>>
        -int id
        +esNueva() boolean
        +validar()* String
    }
    class EntidadDeUsuario {
        <<abstract>>
        -int usuarioId
        +perteneceA(int) boolean
    }
    Entidad <|-- EntidadDeUsuario
    Entidad <|-- Usuario
    Entidad <|-- HistorialToma
    EntidadDeUsuario <|-- Medicamento
    EntidadDeUsuario <|-- Tratamiento

    class BaseDAO~T~ {
        <<abstract>>
        #mapear(ResultSet)* T
        #buscarUno() T
        #listar() List~T~
        #ejecutar() boolean
    }
    BaseDAO <|-- UsuarioDAO
    BaseDAO <|-- MedicamentoDAO

    class BaseService~T~ {
        <<abstract>>
        #guardar(T, boolean) String
        #validarNegocio(T, boolean)* String
        #persistir(T, boolean)* boolean
    }
    BaseService <|-- UsuarioService
    BaseService <|-- MedicamentoService

    class BaseServlet {
        <<abstract>>
        #requiereSesion() boolean
        #service(req, resp)
    }
    BaseServlet <|-- LoginServlet
    BaseServlet <|-- RegistroServlet
    BaseServlet <|-- LogoutServlet
    BaseServlet <|-- MedicamentoServlet
```

| Concepto POO | Dónde se aplica |
|---|---|
| **Abstracción** | `Entidad`, `EntidadDeUsuario`, `BaseDAO`, `BaseService` y `BaseServlet` no se pueden instanciar; definen el contrato común. |
| **Herencia** | `Medicamento`/`Tratamiento` heredan de `EntidadDeUsuario`; todas las entidades de `Entidad`; cada DAO, servicio y servlet de su base. |
| **Polimorfismo** | `Entidad.validar()` es abstracto y cada entidad lo implementa distinto; `BaseDAO.mapear()`, `BaseService.persistir()` y `BaseServlet.requiereSesion()` también se sobrescriben. |
| **Encapsulación** | Atributos privados con getters/setters; reglas de dominio dentro de la entidad (`estaVencido()`, `estaVigente()`, `marcarTomada()`). |
| **Template Method** | `BaseDAO` (esqueleto JDBC), `BaseService.guardar()` (validar → persistir) y `BaseServlet.service()` (UTF-8 + control de sesión). |
| **Inyección de dependencias** | `MedicamentoService(MedicamentoDAO)` y `UsuarioService(UsuarioDAO)` permiten sustituir el DAO. |

## Configuración de MySQL y base de datos
1. Inicia el servicio de **MySQL 8.0+**.
2. Conéctate como `root` (en MySQL Workbench o consola) y ejecuta `sql/schema.sql` para crear la base de datos `medirecord`, las tablas `usuarios`, `medicamentos`, `tratamientos` e `historial_tomas`, sus relaciones y los registros iniciales.
3. Asegúrate de que el usuario `medirecord_app` tenga permisos sobre `medirecord.*` (evitando usar `root` desde la aplicación).
4. Usuario de prueba incluido en `schema.sql`: `demo@medirecord.local` / `Demo1234!`.
5. Copia `src/main/resources/db.properties.example` a `src/main/resources/db.properties` y completa los datos de conexión locales (`db.properties` no debe subirse al repositorio).

## Cómo compilar y arrancar
1. Abre **MediRecord** como proyecto Maven en tu IDE (por ejemplo Eclipse).
2. Ejecuta **Maven > Update Project...** (`Alt + F5`) para descargar dependencias y comprueba que no haya errores en la pestaña **Problems**.
3. Verifica la conexión a la base de datos con `ConexionDB` antes de levantar el servidor.
4. Agrega el proyecto a **Apache Tomcat 11** y arranca el servidor.

## Flujo de trabajo del equipo (Fase 1 en adelante)
- Mantener la rama principal estable; trabajar las funcionalidades en ramas dedicadas (`feature/...`) y hacer commits pequeños y descriptivos.
- Verificar que el proyecto compile sin errores y que no se incluyan credenciales reales antes de integrar cambios.

## Convenciones del proyecto
- **Jakarta EE / Tomcat 11:** Usar siempre `jakarta.servlet.*` y `jakarta.servlet.http.*` (nunca `javax.servlet.*`).
- **Coherencia modelo - SQL - DAO:** Respetar los nombres de campos y columnas ya definidos en las clases del modelo, `MedicamentoDAO` y `sql/schema.sql`.
- **Seguridad y buenas prácticas:** No subir `db.properties` ni contraseñas reales; usar `PreparedStatement` en consultas SQL y no mezclar acceso a datos dentro de los JSP.

## Solución de problemas frecuentes
- **Errores al reejecutar `sql/schema.sql`:** Si alguna tabla ya existía con columnas anteriores, revisa su estructura con `DESCRIBE nombre_tabla;` antes de volver a insertar datos de prueba.
- **Errores de XML o dependencias en Eclipse:** Ejecuta **Maven > Update Project...** (`Alt + F5`), revisa la pestaña **Problems** y verifica que el proyecto use codificación `UTF-8`.

## Entrega y demo (por completar en Fase 8)
- **Capturas de pantalla:** *(Agregar capturas de cada vista cuando estén listas).*
- **Recorrido de demo:** Registrar usuario, crear medicamento, configurar tratamiento, registrar toma y revisar historial.