# Auditoría de calidad y seguridad (Fase 7)

- Rama: `feature/calidad-seguridad`
- Base auditada: `origin/main` en el commit `f337840` (Merge PR #3, tratamientos)
- Método: búsquedas de texto sobre `src/` (en Eclipse: **Search > File...**, con *Regular expression*) y lectura del código.
- Alcance: lo integrado en `main` hasta esa fecha. La Fase 5 está incompleta y la Fase 6 no está integrada, así que hay que repetir la auditoría cuando entren.
- Regla del equipo: los hallazgos en código de otras personas **se avisan al responsable, no se editan aquí**.

## 1. Resumen

| # | Criterio del checklist | Resultado | Evidencia |
|---|---|---|---|
| 1 | Sin `System.out` / `printStackTrace` | CUMPLE | Búsqueda `System\.(out\|err)\|printStackTrace` en `*.java`: 0 resultados |
| 2 | Logging con `java.util.logging` | PARCIAL | `Logger` en `BaseDAO` y `TratamientoServlet`; ver hallazgos H4 y H5 |
| 3 | Solo `jakarta.servlet.*` | CUMPLE | Búsqueda `javax\.` en todo `src/`: 0 resultados |
| 4 | DAO con `PreparedStatement` | CUMPLE | Búsqueda `createStatement` y `Statement ` sin `Prepared`: 0 resultados |
| 5 | DAO con try-with-resources | CUMPLE | Ver sección 2 |
| 6 | JSP sin scriptlets | NO CUMPLE | `medicamentos.jsp` líneas 3 a 5 (H1) |
| 7 | JSP con JSTL y `<c:out>` | CUMPLE con observaciones | Ver sección 3 |
| 8 | Página de error sin trazas | CUMPLE (nuevo) | `error.jsp` + `<error-page>` en `web.xml` (este PR) |
| 9 | Aislamiento de datos por usuario | CUMPLE en DAO | Ver sección 4 |

## 2. DAO: PreparedStatement y try-with-resources

| Archivo | Resultado | Nota |
|---|---|---|
| `BaseDAO` | OK | `buscarUno`, `listar` y `ejecutarSql` abren `Connection` y `PreparedStatement` en try-with-resources; `ResultSet` también |
| `UsuarioDAO` | OK | Usa los métodos de `BaseDAO` |
| `MedicamentoDAO` | OK | Usa `BaseDAO`; consultas con `?` |
| `TratamientoDAO` | OK | Consultas con `?`; el insert abre `Connection` y `PreparedStatement` en try-with-resources |
| `HistorialTomasDAO` | OK | Transacción con `Connection` en try-with-resources y cada `PreparedStatement` en su propio try-with-resources. El SQL se arma con `StringBuilder`, pero solo concatena fragmentos fijos (`AND ... = ?`); los valores van por `setObject`. No hay entrada del usuario dentro del texto SQL |

Nota: `Statement.RETURN_GENERATED_KEYS` aparece en dos DAO; es una constante, no un `Statement`.

## 3. JSP: JSTL, escape y scriptlets

- Todos los JSP usan `jakarta.tags.core` (y `jakarta.tags.fmt` donde hay fechas).
- Los textos que vienen del usuario (nombre, dosis, presentación, mensajes, `param.correo`, `param.nombre`) se muestran con `<c:out>`.
- Los `${...}` sin `<c:out>` encontrados son: booleanos y comparaciones (`selected`, `checked`, `activo`), ids numéricos (`${m.id}`, `${t.id}`), fechas y horas tipadas (`LocalDate`, `LocalTime`) y `contextPath`. No son texto libre. **Riesgo bajo**, se anota como observación, no como fallo.

## 4. Aislamiento por usuario (acceso a datos de otro usuario)

Todas las consultas de lectura, edición, borrado y cambio de estado incluyen `usuario_id = ?` (directo, o vía `JOIN tratamientos`): `MedicamentoDAO` (`buscarPorId`, `actualizar`, `eliminar`), `TratamientoDAO` (`buscarPorId`, `actualizar`, `cambiarEstadoActivo`, `eliminar`) y `HistorialTomasDAO` (`listarPorUsuario`, `marcarComoTomadaTransaccional`, `actualizarEstado`). Cambiar `?id=` por el de otro usuario no debería devolver ni modificar sus datos. **Hay que confirmarlo en la prueba 6 de `docs/pruebas.md`.**

## 5. Hallazgos por avisar a sus responsables

| ID | Severidad | Dónde | Qué pasa | Sugerencia | Avisar a |
|---|---|---|---|---|---|
| H1 | Media | `medicamentos.jsp` líneas 3 a 5 | Tres `<c:set value="<%= ... %>">` con expresiones Java (`LocalDate.now()`, `DateTimeFormatter`). Incumplen "sin scriptlets" | Que `MedicamentoServlet` ponga `hoy` y `limite` como atributos de la petición, y que el JSP formatee con `<fmt:...>` o reciba el texto ya formateado | Quien hizo medicamentos / frontend |
| H2 | Media | `AuthFilter` | Solo protege `/medicamentos`. Los JSP en la raíz (`hoy.jsp`, `historial.jsp`, `tratamientos.jsp`, `form-tratamiento.jsp`, `medicamentos.jsp`) se pueden abrir directo por URL sin pasar por el servlet ni por la sesión. No muestran datos de otros (vienen vacíos), pero se ven rotos y pueden dar error 500 | Ampliar el filtro a `*.jsp` (excepto `login.jsp`, `registro.jsp`, `index.jsp`, `error.jsp`) o mover las vistas a `WEB-INF/` | Integrante 2 (Fase 3) |
| H3 | Baja | `TomaServlet.resolverUsuarioId` (línea ~137) | Si no hay sesión, devuelve `1` (usuario demo). Hoy es código inalcanzable porque `BaseServlet.service` ya exige sesión, pero es una puerta falsa si alguien cambia `requiereSesion()` | Usar `obtenerUsuarioId(req)` de `BaseServlet` | Liz (Fase 5) |
| H4 | Baja | `TomaServlet` (líneas ~67 y ~95) | Convierte `SQLException` en `ServletException` sin registrarla en el `Logger` propio | Agregar un `Logger` y `LOG.log(Level.SEVERE, ..., e)` antes de lanzar | Liz (Fase 5) |
| H5 | Baja | `HistorialTomasDAO` (línea ~209) | `catch (SQLException ex) { // ignorar }` vacío al restaurar autocommit | Registrar con `Level.FINE` o `WARNING` | Liz (Fase 5) |
| H6 | Baja | `.gitignore` | Contiene marcas de conflicto de merge sin resolver (`<<<<<<< HEAD`, `=======`, `>>>>>>> refs/heads/feature/login`) y reglas duplicadas. Las reglas importantes siguen funcionando, pero el archivo está sucio | Resolver el conflicto y dejar una sola versión | Quien resolvió ese merge |
| H7 | Info | `web.xml` | Estaba declarado como versión 6.0. Tomcat 11 lo acepta (soporta Servlet 6.1), no hay que cambiarlo | Ninguna | |

## 6. Cambios hechos en esta rama

- `src/main/webapp/error.jsp`: página de error genérica (404 y otros), sin mostrar trazas ni mensajes de excepción.
- `src/main/webapp/WEB-INF/web.xml`: `<error-page>` para `Throwable`, 404 y 500; cookie de sesión `HttpOnly`, modo de seguimiento solo por cookie y expiración de 30 minutos.
- `docs/auditoria.md` y `docs/pruebas.md`.

## 7. Pendiente

- Repetir las búsquedas cuando entren las Fases 5 y 6.
- Confirmar con `mvn clean package` en Eclipse/Maven que sigue compilando (no se pudo compilar con JDK 25 en el entorno donde se preparó esto).
- Ejecutar `docs/pruebas.md` en Tomcat 11 con datos en MySQL.
