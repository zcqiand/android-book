# Android de los fundamentos a la práctica con proyectos - Listados de código

[English](README.md) | [日本語](README.ja.md) | [简体中文](README.zh-CN.md) | [繁體中文](README.zh-TW.md) | [Deutsch](README.de.md) | Español

## Sobre este libro

«Android de los fundamentos a la práctica con proyectos» es un libro didáctico de desarrollo Android escrito sobre la base estable actual y orientado a la práctica de ingeniería: se basa en Kotlin 2.4.21 + Jetpack Compose 1.12 (BOM 2026.09) + Material 3 1.4 + target API 36 (la línea obligatoria vigente en Google Play desde el 2026-08-31) y llena de forma directa el vacío de versiones de unos 4-6 años y la brecha de paradigma en el contenido Android en chino. El libro es Compose-first desde la primera línea de código: evita la carga histórica de las vistas XML y enseña Android moderno directamente. Su modelo mental central es «todo es una función componible + UI declarativa + UI=f(state) + el estado tiene una única vía de escritura». Parte de clases preparatorias de Kotlin y recorre la línea principal de ingeniería —arquitectura de estado, navegación, capa de red y datos, pruebas y publicación— hasta cerrar con la práctica de proyectos empresariales sobre dos repositorios de ejemplo reales con etiquetas congeladas. Las versiones indicadas en el texto se basan en mediciones reales del proyecto congelado de los repositorios de ejemplo que lo acompañan, y los números de versión se gestionan de forma centralizada en el catálogo de versiones gradle/libs.versions.toml.

El libro tiene 35 capítulos en cuatro volúmenes: volumen 1, Fundamentos: construye el modelo mental de Compose (configuración del entorno, base de Kotlin, modelo de componentes, sistema de layouts, Material 3 y renderizado de listas); volumen 2, Avanzado: estado, efectos secundarios y navegación (remember/State, elevación de estado y ViewModel, la familia LaunchedEffect, Navigation Compose, corrutinas y Flow, animación); volumen 3, Capacidades integrales: red, datos, inyección y garantía de calidad (Retrofit, Room, Hilt, arquitectura offline-first, pruebas en tres niveles y controles de calidad en CI, migración de Views, firma, publicación y subida a la tienda); volumen 4, Práctica de proyectos: desde la integración con el backend hasta dos proyectos reales ejecutables (integración por contrato, entrega de los dos clientes Android del sistema de gestión de laboratorio y de la plataforma de identidad SaaS multiinquilino y multiaplicación, con un adelanto de KMP multiplataforma). Puede empezar a leer desde cero o con algo de experiencia en programación en cualquier lenguaje; los ingenieros en activo que migran desde el sistema de vistas XML pueden entrar por la ruta de migración e interoperabilidad del capítulo 23, y quienes quieran centrarse en el lenguaje entrarán directamente en proyectos reales por la base de Kotlin de los capítulos 2 y 3.

## Características del libro

**Primero, línea de versión fijada y código ejecutable.** Todos los ejemplos del libro se escribieron y probaron sobre la base tecnológica 2026 de Kotlin 2.4.21 + Compose BOM 2026.09.00 + Material 3 1.4 + target API 36; los números de versión se registran solo en dos lugares, el catálogo de versiones y el Gradle wrapper; las características generacionales como Compose 1.12 y Material 3 se incorporan por completo al texto: el código aprendido funciona sobre la línea de base actual y no es material didáctico histórico.

**Segundo, dos repositorios de ejemplo reales recorren todo el libro y el punto final no es una pequeña herramienta de demostración.** Los casos prácticos del volumen 4 se apoyan en dos repositorios de nivel empresarial con etiquetas congeladas: la versión Android del sistema de gestión de laboratorio (integración por contrato, proxy de inicio de sesión, CRUD de órdenes de recepción de muestras, máquina de estados del flujo) y la versión Android de la plataforma de identidad SaaS multiinquilino y multiaplicación (multiinquilino, protocolo de código de autorización SSO, cadena de autorización RBAC, aceptación de integración y publicación en producción). Basta clonar, cambiar a la etiqueta correspondiente y seguir el libro capítulo a capítulo, sin claves API de terceros.

**Tercero, orientación a decisiones: cada elección tiene fundamento.** Compose frente a XML, StateFlow frente a LiveData, Hilt frente a la inyección manual de dependencias, Retrofit frente a Ktor, el balance de KMP: cada elección tecnológica incluye escenarios de aplicación, motivos y análisis de compensaciones; «qué solución elegir en qué escenario» es el juicio que el libro entrena de forma repetida, no un manual de API.

**Cuarto, estructura de doble vía, válida para dos tipos de lectores.** El texto principal sigue una vía Compose-first desde cero, arranca con dos capítulos de base de Kotlin y no presupone experiencia en Android ni en Java, de modo que aprendizaje del lenguaje y desarrollo de aplicaciones se integran; los lectores en activo con proyectos de Views existentes realizan una transición gradual por la ruta de migración e interoperabilidad del capítulo 23 (inserción de ComposeView + envoltura inversa con AndroidView).

**Quinto, orientación a entregables por capítulo y criterios de autoevaluación claros.** El criterio para dar por terminado un capítulo es si usted ha construido por su cuenta el resultado ejecutable de ese capítulo; los capítulos de interfaz usan como control de autoevaluación uniforme «ejecutar una vez en cada uno de los dos perfiles de emulador, móvil de pantalla pequeña y tableta, sin desbordamiento de diseño», y esta aceptación se aplica capítulo a capítulo desde la parte de layouts.

**Sexto, cobertura profunda de ingeniería en todo el ecosistema.** Una cobertura integral: Kotlin→Compose→Material 3→corrutinas/Flow→Retrofit→Room→Hilt→pruebas→controles de CI→firma, publicación y subida a la tienda, más un adelanto de la dirección multiplataforma KMP/Compose Multiplatform; las cadenas completas de red, datos e inyección se recorren en el volumen 3, y el volumen 4 las lleva a la integración real entre frontend y backend.

## Repositorios de ejemplo

| Repositorio | Descripción |
| :--- | :--- |
| lab-management-system-android @ v0.1.0-20261031 | Cliente Android del sistema de gestión de laboratorio de ingeniería de la construcción; proyecto que recorre los capítulos 25-29: integración por contrato, proxy de inicio de sesión, CRUD de negocios de recepción de muestras, máquina de estados del flujo, pruebas y entrega |
| saas-identity-platform-android @ v0.1.0-20261031 | Cliente Android de la plataforma de identidad SaaS multiinquilino y multiaplicación; proyecto que recorre los capítulos 30-35: arquitectura SaaS y multiinquilino, protocolo de código de autorización SSO, cadena de autorización RBAC, gestión de miembros e integración de aplicaciones, aceptación de integración y publicación en producción |

> Los repositorios de ejemplo que lo acompañan son proyectos reales independientes y ejecutables, publicados cada uno con una etiqueta congelada y anclados a los capítulos del libro; clone y cambie a la etiqueta correspondiente para seguirlo capítulo a capítulo. Las direcciones de los repositorios se anuncian con los recursos complementarios del libro.

## Sobre los listados de código

Todos los listados de código del libro están recogidos en este directorio y corresponden a los bloques de título "代码清单 N-M" (Listado N-M) del manuscrito.

### Entorno de ejecución

```bash
# Instalación y autocomprobación de Android Studio (todo el libro se probó sobre Rabbit 2 (2026.2.2); el capítulo 4 incluye una sección dedicada a la configuración del entorno y una lista de verificación)
# JDK 17: incluido en Android Studio, no requiere instalación aparte (AGP 9.x exige JDK 17)
# Android SDK: API 36 (compileSdk/targetSdk son ambos 36, la línea obligatoria vigente de Google Play; el Gradle wrapper 9.8.2 se alinea automáticamente desde el proyecto)
# Espejos en China: tres espejos de Alibaba Cloud para google/central/gradle-plugin, configurados en el settings.gradle.kts del proyecto (sintaxis en el capítulo 4, listado 4-1)
# Proyecto nuevo: File → New → New Project, elija la plantilla Empty Activity (asegúrese de que sea la versión Compose) y deje el SDK mínimo en el valor predeterminado de la plantilla
# Dispositivos: cree un AVD para cada uno de dos perfiles de emulador (móvil de pantalla pequeña + tableta), el criterio de verificación uniforme del libro; un dispositivo físico se reconoce al activar las opciones de desarrollador + la depuración USB
# Volúmenes de casos (capítulos 25-35): clone los dos repositorios de ejemplo y cambie a la etiqueta congelada (las direcciones de los repositorios se anuncian con los recursos complementarios del libro)
git clone <dirección del repositorio lab-management-system-android>
cd lab-management-system-android && git checkout v0.1.0-20261031
git clone <dirección del repositorio saas-identity-platform-android>
cd saas-identity-platform-android && git checkout v0.1.0-20261031
# Abra el proyecto en Android Studio; el Gradle wrapper se sincroniza automáticamente. Para el modo de arranque y la descarga de dependencias, consulte la README dentro del repositorio
# La configuración de la dirección de API para la integración con el backend se explica capítulo a capítulo, a partir del capítulo 25 del volumen 4
```

### Estructura de directorios

```
src/
├── 代码清单1-* … 代码清单34-*   # Capítulos 1-34, 225 archivos de listado en total (nombrados 代码清单N-M_ 描述.扩展名)
└── extracted_code_manifest.json   # Índice de todos los listados (title/lang/chapter_file/line/extracted_file/source)
```
