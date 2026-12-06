# Pruebas de borde, seguridad y compatibilidad (Fase 7)

Estado: **PENDIENTE DE EJECUTAR**. La columna "Resultado real" y "Estado" se llenan al probar en Tomcat 11 con MySQL.

## Preparación
1. MySQL encendido y `sql/schema.sql` ejecutado. Usuario demo: `demo@medirecord.local` / `Demo1234!`.
2. Crear un segundo usuario desde `/registro.jsp` (se llamará **Usuario B**) y darle un medicamento y un tratamiento.
3. Usar las URL con servlet (`/MediRecord/medicamentos`, `/MediRecord/tratamientos`, `/MediRecord/tomas`), no los `.jsp` directos.

Estado: OK / FALLA / N/A.

## A. Validación de formularios

| # | Caso | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|---|
| A1 | Nombre vacío | Medicamentos: guardar sin nombre | Mensaje de error, no se guarda, sin pantalla de error | | |
| A2 | Solo espacios | Nombre = `   ` | Igual que A1 | | |
| A3 | Stock negativo | Stock = `-5` | Rechazado con mensaje | | |
| A4 | Stock no numérico | Stock = `abc` | Rechazado o tratado, sin 500 | | |
| A5 | Fecha inválida | Vencimiento `31/02/2026` (escribir a mano o alterar el campo desde F12) | Mensaje de error, sin 500 | | |
| A6 | Fecha de fin anterior a la de inicio | Tratamiento con fin < inicio | Rechazado con mensaje | | |
| A7 | Frecuencia 0 o negativa | Tratamiento con frecuencia `0` | Rechazado con mensaje | | |
| A8 | Texto muy largo | Nombre de 500 caracteres (columna de 120) | Mensaje de error, sin 500 | | |
| A9 | Registro con correo repetido | Registrar `demo@medirecord.local` | Mensaje "ya existe", sin 500 | | |
| A10 | Login con datos vacíos | Enviar vacío | "Completa todos los campos." | | |
| A11 | Login incorrecto | Contraseña errónea | Mensaje genérico, sin revelar si el correo existe | | |

## B. XSS

| # | Caso | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|---|
| B1 | Script en nombre | Nombre = `<script>alert(1)</script>` | Se ve como texto; no aparece alerta | | |
| B2 | Rompe atributo | Dosis = `" onmouseover="alert(1)` | Se ve como texto; al editar, el campo muestra el texto tal cual | | |
| B3 | XSS en registro | Nombre = `<img src=x onerror=alert(1)>` | Se ve como texto en login/registro (campo que se repite al fallar) | | |
| B4 | XSS por URL | `/MediRecord/tomas?vista=historial&desde="><script>alert(1)</script>` | Sin alerta; el campo de fecha lo muestra escapado o vacío | | |

## C. Sesión y acceso

| # | Caso | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|---|
| C1 | Sin sesión, servlet | Navegador nuevo o privado: `/MediRecord/medicamentos` | Redirige a `login.jsp` | | |
| C2 | Sin sesión, tratamientos | `/MediRecord/tratamientos` | Redirige a `login.jsp` | | |
| C3 | Sin sesión, tomas | `/MediRecord/tomas` | Redirige a `login.jsp` | | |
| C4 | Sin sesión, JSP directo | `/MediRecord/hoy.jsp`, `/historial.jsp`, `/tratamientos.jsp` | **Hallazgo H2**: probablemente se abre (vacío o con error). Anotar qué pasa | | |
| C5 | Cerrar sesión | Logout y volver con el botón Atrás | No muestra datos nuevos; al recargar pide login | | |
| C6 | Cookie HttpOnly | F12 > Application > Cookies: `JSESSIONID` | Marcada HttpOnly | | |

## D. Datos de otro usuario (cambiar el id en la URL o en el formulario)

| # | Caso | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|---|
| D1 | Editar medicamento ajeno | Con Usuario demo: `/medicamentos?id=<id del medicamento de B>` | No se carga el medicamento de B | | |
| D2 | Borrar medicamento ajeno | Alterar el `id` oculto del formulario de borrar (F12) | No se borra; mensaje de error | | |
| D3 | Editar tratamiento ajeno | Abrir el editar de un tratamiento de B por id | No se carga | | |
| D4 | Activar/pausar tratamiento ajeno | Alterar `id` en el formulario toggle | Sin efecto | | |
| D5 | Marcar toma ajena | Alterar `id` en el formulario de `/tomas` | No se marca; mensaje de error | | |
| D6 | Id inexistente o texto | `/medicamentos?id=99999` y `?id=abc` | Sin 500; vuelve a la lista | | |

## E. Páginas de error

| # | Caso | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|---|
| E1 | 404 | `/MediRecord/noexiste` | Pantalla "Página no encontrada" de `error.jsp`, sin versión de Tomcat ni trazas | | |
| E2 | Error 500 | Detener MySQL y abrir `/medicamentos` ya con sesión (o forzar un error) | Pantalla "Ocurrió un problema", sin traza; el detalle queda en el log | | |
| E3 | Sin trazas | En E1 y E2, revisar la página y su código fuente (Ctrl+U) | No aparece `Exception`, `at com.medirecord...` ni rutas | | |

## F. Responsividad y navegadores

| # | Caso | Pasos | Resultado esperado | Resultado real | Estado |
|---|---|---|---|---|---|
| F1 | Móvil 375 px | F12 > modo dispositivo, 375x667, recorrer login, medicamentos, tratamientos, hoy, historial | Sin scroll horizontal; botones tocables; tablas con scroll propio | | |
| F2 | Tablet 768 px | Igual | Se ve ordenado | | |
| F3 | Otro navegador | Flujo completo en Firefox o Edge | Igual que en Chrome | | |

## G. Flujo completo de inicio a fin
1. Registrar usuario > login.
2. Crear medicamento con stock.
3. Crear tratamiento ligado a ese medicamento.
4. En Hoy, marcar una toma como tomada: el stock debe bajar.
5. En Historial, filtrar por estado y fechas.
6. Cerrar sesión.

| Paso | Resultado real | Estado |
|---|---|---|
| 1 a 6 | | |

## Errores encontrados (llenar al probar)

| Caso | Descripción | Dueño del código | Avisado el |
|---|---|---|---|
| | | | |
