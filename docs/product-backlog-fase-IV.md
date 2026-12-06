# AlquilaUDB — Product Backlog consolidado (Fases I–IV)

**Universidad Don Bosco | DWF901 | Equipo 9**
**Responsable único:** Carlos Víctor Zaun Gómez
**Corte de seguimiento:** 5 de diciembre de 2026
**Proyecto:** [Repositorio GitHub](https://github.com/VictorZ23/AlquilaUDB)
**Tablero de trabajo:** [AlquilaUDB en Trello](https://trello.com/b/RFd2vHDY/%F0%9F%9A%80-alquilaudb-proyecto-dwf901) *(privado: las tarjetas se enlazan para trazabilidad, pero pueden exigir autorización).*
**Versión de código y documentación verificada:** [`57ae562`](https://github.com/VictorZ23/AlquilaUDB/commit/57ae562)

## 1. Objetivo del producto

Aplicación web integrada para consultar y administrar viviendas destinadas a estudiantes universitarios, con módulos JSP/JDBC (Fase I), JSF/JPA (Fase II), servicios REST y cliente JavaScript (Fase III), y servicios Spring, control de acceso, validaciones y regresión de calidad (Fase IV).

Este documento consolida el **Product Backlog del proyecto completo** a partir del tablero de Trello. Los estados corresponden a sus tarjetas, no a una calificación del docente. Se mantiene explícito lo todavía no acreditado.

## 2. Resumen del estado

| Agrupación | Tarjetas | Completadas | Abiertas |
|---|---:|---:|---:|
| Fase I — JSP, Servlets y JDBC | 3 | 3 | 0 |
| Fase II — JSF, CDI, JPA e Hibernate | 3 | 3 | 0 |
| Fase III — API REST y JavaScript | 5 | 5 | 0 |
| Fase IV — Spring, seguridad, calidad y despliegue | 6 | 4 | 2 |
| Cierre histórico de Fase III | 2 | 0 | 2 |
| **Total** | **19** | **15** | **4** |

## 3. Elementos del Product Backlog

El orden está agrupado por incremento y no representa una nueva priorización ni una estimación de puntos de historia.

| Código | Elemento y criterio de aceptación resumido | Estado en Trello | Trazabilidad |
|---|---|---|---|
| F1-01 | Configurar Maven, Java 11, Tomcat 9 y MySQL; disponer del script de base de datos y proyecto WAR. | Completado | [Tarjeta](https://trello.com/c/qlyt6Wly) |
| F1-02 | Implementar MVC con JSP/JSTL, `ViviendaServlet`, JDBC y DAO. | Completado | [Tarjeta](https://trello.com/c/3Zj2THxk) |
| F1-03 | CRUD de viviendas con validaciones, persistencia y respaldo Git. | Completado | [Tarjeta](https://trello.com/c/fyprZq1s) |
| F2-01 | Integrar JSF, CDI, entidades JPA/Hibernate y unidad de persistencia. | Completado | [Tarjeta](https://trello.com/c/d6lw2HR4) |
| F2-02 | Listado y CRUD JSF con AJAX, búsquedas y validaciones. | Completado | [Tarjeta](https://trello.com/c/GnB1QwhL) |
| F2-03 | Reseñas relacionadas, integridad y documentación de fase. | Completado | [Tarjeta](https://trello.com/c/Bz4kT0Mf) |
| F3-01 | Configurar Jersey/JAX-RS, recursos de estado y contrato de la API. | Completado | [Tarjeta](https://trello.com/c/toxzERAD) |
| F3-02 | Endpoints de viviendas y reseñas con métodos HTTP y errores adecuados. | Completado | [Tarjeta](https://trello.com/c/e8Ev8rJ9) |
| F3-03 | Validaciones, seguridad y manejadores de errores JSON. *La API Key de Fase III fue reemplazada por autenticación por roles en Fase IV.* | Completado (histórico) | [Tarjeta](https://trello.com/c/BPMH9ErO) |
| F3-04 | Cliente JavaScript para viviendas, detalles y reseñas consumiendo REST. | Completado | [Tarjeta](https://trello.com/c/HGspzFEr) |
| F3-05 | Búsqueda combinada en cliente REST por título/zona, tipo y disponibilidad; limpiar filtros. | Completado; validado en regresión | [Tarjeta](https://trello.com/c/Jr1hB7jw) |
| F4-01 | Revisar y estabilizar el proyecto integrado antes de liberación. | Completado | [Tarjeta](https://trello.com/c/i0gNwPex) |
| F4-02 | Integrar Spring compatible con Java 11/Tomcat 9; usar servicios e inyección de dependencias. | Completado | [Tarjeta](https://trello.com/c/dbsUOK0H) |
| F4-03 | Autenticación ADMIN/VISITANTE, autorización y protección de operaciones administrativas. | Completado | [Tarjeta](https://trello.com/c/m150885y) |
| F4-04 | Matriz de pruebas, regresión JSP/JSF/REST, automatización y registro de defectos. | Completado | [Tarjeta](https://trello.com/c/U1SKUxKa) |
| F4-05 | Desplegar y comprobar configuración reproducible y acceso externo seguro. | Abierto: demostración HTTPS temporal verificada; alojamiento permanente no acreditado. | [Tarjeta](https://trello.com/c/192pZD9p) |
| F4-06 | Entregar README, arquitectura, manuales, API, Release Notes, PDF de evidencias y defensa. | Abierto: documentación publicada; video y entrega formal del Sprint IV pendientes. | [Tarjeta](https://trello.com/c/YijPAp5d) |
| C-III-01 | Revisar README, pruebas, backlog y repositorio al cerrar Fase III. | Abierto en el tablero (seguimiento histórico). | [Tarjeta](https://trello.com/c/tMcSBtSF) |
| C-III-02 | PDF de evidencias y presentación del Sprint III. | Abierto en el tablero (seguimiento histórico; no implica que no exista un informe). | [Tarjeta](https://trello.com/c/V5z2ndop) |

## 4. Evidencia de aceptación de Fase IV

| Área | Evidencia disponible | Resultado observado |
|---|---|---|
| Compilación y tests | NetBeans/Maven Clean and Build | 39 JUnit, 0 fallos, 0 errores; WAR y `BUILD SUCCESS` |
| API REST | Verificador local | 8 comprobaciones satisfactorias; viviendas incluyen `disponible` booleano |
| Filtros del cliente REST | Pruebas F01–F07 en Firefox | 7 casos aprobados, incluidas combinaciones, sin resultados y limpiar filtros |
| Regresión JSP/JSF | Pruebas JSP01–02 y JSF01–04 | 6 casos reportados satisfactorios; ambas rutas HTTP 200 |
| Seguridad REST | Peticiones negativas con `curl` | Anónimo HTTP 401; VISITANTE HTTP 403; ADMIN con JSON inválido HTTP 400 |
| Acceso externo de demostración | ngrok HTTPS + Google OAuth + teléfono LTE | Catálogo visible en Samsung Browser y búsquedas/detalles confirmados; acceso temporal |
| Control de versiones | GitHub, ramas `main` y `fase-iv-spring` | Ambas sincronizadas en `57ae562` al corte |

**Archivos de respaldo:** [matriz de pruebas](https://github.com/VictorZ23/AlquilaUDB/blob/main/docs/matriz-pruebas-fase-IV.md), [registro de defectos](https://github.com/VictorZ23/AlquilaUDB/blob/main/docs/registro-defectos-fase-IV.md), [informe final de evidencias](https://github.com/VictorZ23/AlquilaUDB/blob/main/docs/AlquilaUDB_Fase_IV_Informe_Final_Evidencias.pdf), [guion de defensa](https://github.com/VictorZ23/AlquilaUDB/blob/main/docs/AlquilaUDB_Fase_IV_Guion_Defensa_Equipo9.md).

## 5. Riesgos y trabajo que permanece abierto

- El acceso remoto mediante ngrok gratuito funcionó para una demostración controlada, pero no demuestra disponibilidad permanente ni un despliegue de producción.
- Antes de otra demostración debe mantenerse protegida la aplicación, retirar las credenciales expuestas en capturas y verificar que las claves del túnel se hayan rotado. La regla de denegación a una **cuenta Google distinta** no se probó individualmente.
- La presentación del Sprint IV y la subida del **PDF de entrega al aula digital** deben realizarse según las últimas indicaciones del docente; el video y el enlace de reproducción todavía no se han acreditado.
- Las dos tarjetas de cierre de Fase III permanecen abiertas en Trello como seguimiento histórico y no se consideran evidencia de fallos de funcionalidad actual.

## 6. Requisitos específicos de la entrega de Fase IV

Según la indicación docente recibida el 5 de diciembre de 2026, el integrante del equipo 9 entregará un **PDF** que identifique al estudiante con su **número de carné** e incluya:

1. Enlace al **video** de presentación de la versión final, con la demostración de la aplicación.
2. Enlace al [**repositorio GitHub**](https://github.com/VictorZ23/AlquilaUDB).
3. Enlace al **Product Backlog público**, que podrá ser este documento una vez publicado en el repositorio: `https://github.com/VictorZ23/AlquilaUDB/blob/main/docs/product-backlog-fase-IV.md`.

**Fecha límite comunicada:** domingo **6 de diciembre de 2026, 23:59** (hora local). El presente archivo no sustituye ese PDF con enlaces ni el video.

---

*Documento de consolidación elaborado a partir de las 19 tarjetas del tablero de AlquilaUDB y de la evidencia de pruebas compartida. Los estados reflejan el seguimiento al corte indicado; las tareas pendientes no se presentan como finalizadas.*
