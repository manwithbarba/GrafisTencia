# 🧬 TaxoGrafo

**TaxoGrafo** es un módulo de visualización filogenética avanzado (nativo en Android con Jetpack Compose) diseñado para renderizar de manera interactiva, fluida y estructurada el catálogo biológico completo de la red **ePATHogen** (Agencia de Salud Pública de Canadá).

Este módulo fue diseñado originalmente como parte de la suit de herramientas de **GrafisTencia**, proporcionando a epidemiólogos, investigadores e infectólogos un mapa interactivo de más de 8,000 entidades biológicas (Virus, Bacterias, Hongos, Parásitos, Priones y Toxinas) coloreado según su **Riesgo Humano y Animal**.

---

## ✨ Características Principales

* **100% Offline y Ultra-Rápido:** Carga instantánea de un catálogo de 2.6 MB (8.000+ patógenos) directamente desde la memoria interna, sin solicitudes API externas ni lag.
* **Motor Gráfico Propio (Canvas):** Renderiza la taxonomía utilizando matemáticas directas en `CollapsibleTreeCanvas`, soportando Gestos nativos de Zoom (*Pinch-to-zoom*) y Pan (*Arrastrar*).
* **Gestión de Nodos Inteligentes (Poda Visual):** Al tocar un taxón, sus hijos colapsan o se expanden dinámicamente, reacomodando las ramas en tiempo real para no saturar la pantalla.
* **Semáforo Epidemiológico:** Los nodos están coloreados por el **Risk Group** de ePATHogen:
  * 🔴 **Rojo Oscuro:** Nivel 4 (Riesgo letal extremo).
  * 🟥 **Rojo:** Nivel 3 (Alto riesgo hospitalario).
  * 🟧 **Naranja:** Nivel 2 (Riesgo moderado / Contactos controlados).
  * 🟩 **Verde:** Nivel 1 (Inofensivos).
* **Índices Alfabéticos Optimizados:** 🟣 Los super-reinos densos (ej. Bacterias) están seccionados por "Índices Alfabéticos" (A, B, C...) teñidos de púrpura para evitar el colapso visual por exceso de hermanos directos.

---

## 🚀 Guía de Ejecución Rápida

Para correr el módulo TaxoGrafo de manera nativa en tu dispositivo Android o Emulador:

1. **Abre el Proyecto Global** (`GrafisTencia`) con **Android Studio** (Flamingo, Giraffe o superior).
2. **Sincroniza Gradle:** Asegúrate de que el elefante rojo acepte los cambios y descargue las dependencias (Jetpack Compose 1.4+, Kotlin Serialization).
    * *Nota:* Verifica que el archivo `settings.gradle.kts` global incluya `include(":taxoGrafo")`.
3. **Selecciona el Módulo Correcto:** En el menú desplegable superior izquierdo de Android Studio (al lado del botón de *Run* ▶️), cambia el módulo de `app` (si estuviera) a **`taxoGrafo`**.
4. **Ejecuta:** Conecta un teléfono Android (vía depuración USB o ADB WiFi) o arranca un Emulador y presiona **Run** (Shift + F10).
5. **Interacciona:**
    * La app iniciará con un solo nodo en pantalla: **"Patógenos de Interés Humano"**.
    * Toca los **Círculos Azules/Amarillos** para ramificar el árbol por Dominio, Índice, Género y finalmente la Especie (coloreada por peligro clínico).
    * Usa **dos dedos** para alejar (*zoom out*) o acercar el árbol. Arrastra un dedo para moverte por el lienzo.

---

## 🛠️ Arquitectura de Datos y ETL (Actualizar la Base)

El proyecto viene con el `taxonomia_patogenos.json` compilado al 100% en la carpeta `assets/`, pero **posee su propio motor ETL en Python** en caso de que, en un futuro, necesites descargar una base actualizada de Canadá.

### Flujo de Actualización (Opcional)

Si descargas un nuevo archivo `.customization` desde [ePATHogen](https://epathogen.phac-aspc.gc.ca/):

1. Descarga e instala Python 3.9+ en tu PC.
2. Abre el código local `taxoGrafo/etl_epathogen.py`.
3. Modifica la ruta de la variable `input_file` en la línea `4` para que apunte al nuevo `.customization` que descargaste localmente.
4. Ejecuta por consola: `python etl_epathogen.py`
5. El script reconstruirá el índice de la 'A' a la 'Z', mezclará Riesgos (Humano/Animal), y reescribirá instantáneamente el `taxonomia_patogenos.json` final, listo para compilar en Android Studio en ligeros ~2.6 MB de texto puro.

---

## 🚧 Próximos Eventuales Pasos

* [ ] Integración de la búsqueda (Search Bar) por SNOMED CT conectando con el módulo madre `GrafisTencia`.
* [ ] Interpolación Matemática en Canvas para que el colapso de las ramas tenga una *Animación Bezier Suspendida* en lugar de redibujo instantáneo.

---
*Hecho por Antigravity para GrafisTencia AI Suite. 2026.*
