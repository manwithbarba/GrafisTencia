# GrafisTencia 🧬📊

**Visualizing the Semantic Web of Antimicrobial Resistance**

Aplicación nativa Android para médicos infectólogos. Transforma tablas estáticas de resistencia en un **Grafo de Conocimiento Dinámico** basado en SNOMED CT.

## ✨ Funcionalidades MVP

- **Knowledge Graph Explorer**: Visualización interactiva force-directed de patógenos, mecanismos y antibióticos
- **Impacto de Resistencia**: Al tocar un mecanismo, el grafo resalta antibióticos hidrolizados (🔴) y alternativas viables (🟢)
- **Perfil de Resistencia**: Al tocar un patógeno, se muestra el panorama terapéutico completo
- **Búsqueda Semántica**: Buscador con mapeo a SNOMED CT
- **Sinergias Sugeridas**: Identificación de combinaciones (ej. CZA + ATM para MBL)
- **Offline-First**: Base de conocimientos local en JSON
- **Material 3 + Dark Mode**: Diseño adaptativo para guardias nocturnas

## 🏗️ Arquitectura

Clean Architecture con tres capas:

```
UI (Jetpack Compose) → Domain (Use Cases) → Data (JSON/Repository)
```

- **Domain**: Entidades puras, Use Cases, interfaz de repositorio
- **Data**: LocalDataSource (JSON), DTOs, DtoMapper, GraphRepositoryImpl
- **UI**: ForceDirectedEngine, GraphCanvas (Canvas), Material 3 Theme

## 🛠️ Stack

| Tecnología | Versión |
|---|---|
| Kotlin | 2.0.21 |
| Jetpack Compose | BOM 2024.12.01 |
| Hilt (DI) | 2.56 |
| KSP | 2.0.21-1.0.28 |
| kotlinx.serialization | 1.7.3 |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 35 |

## 🚀 Instalación

1. Clona el repositorio
2. Abre en **Android Studio Ladybug** o superior
3. Espera a que Gradle sync complete
4. Ejecuta en dispositivo/emulador con API 26+

## 📁 Estructura

```
app/src/main/
├── assets/resistome_data.json          # Knowledge Base
├── java/com/grafistencia/
│   ├── domain/
│   │   ├── model/          # Entidades (Pathogen, Mechanism, Antibiotic...)
│   │   ├── repository/     # GraphRepository (interfaz)
│   │   └── usecase/        # GetImpactedAntibiotics, GetResistanceProfile...
│   ├── data/
│   │   ├── dto/            # DTOs serializables
│   │   ├── datasource/     # LocalDataSource (JSON parser)
│   │   ├── mapper/         # DTO → Domain mapping
│   │   ├── repository/     # GraphRepositoryImpl
│   │   └── di/             # Hilt DataModule
│   └── ui/
│       ├── graph/engine/   # ForceDirectedEngine (physics)
│       ├── graph/model/    # GraphNode, GraphEdge
│       ├── graph/components/ # GraphCanvas (Canvas composable)
│       ├── screen/         # GraphScreen, GraphViewModel
│       ├── components/     # SearchBar, NodeDetailSheet, SynergyPanel...
│       └── theme/          # Material 3 Color, Type, Theme
└── res/values/             # strings.xml, themes.xml
```

## 📊 Knowledge Base

| Entidad | Cantidad | Ejemplos |
|---|---|---|
| Patógenos | 12 | K. pneumoniae, P. aeruginosa, MRSA |
| Mecanismos | 12 | KPC, NDM, VIM, OXA-48, mecA, VanA |
| Antibióticos | 23 | Meropenem, CZA, Aztreonam, Colistina |
| Relaciones | 104 | HYDROLYZES, RETAINS_ACTIVITY, SYNERGY |
| Sinergias | 5 | CZA+ATM, Cefiderocol, COL+MEM |

## ⚠️ Disclaimer

GrafisTencia es una **herramienta de apoyo** a la decisión clínica. Siempre debe prevalecer el juicio del profesional médico y las guías institucionales vigentes.

## 📄 Licencia

Todos los derechos reservados.
