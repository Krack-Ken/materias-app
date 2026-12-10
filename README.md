# Materias App

Aplicación para llevar de manera mucho más visual el plan de estudios de una carrera como un **grafo dirigido de materias y correlativas**, con el estado de cada materia (aprobada, cursada, en curso, habilitada o bloqueada) mediante colores.

> **Estado del proyecto: en desarrollo.** El núcleo ya funciona: se puede armar un plan de estudios con sus materias y correlativas, marcar el avance, y los estados se mantienen coherentes. Todavía no hay interfaz ni forma de guardar el plan en un archivo.

## Idea

Cada materia es un vértice y cada correlatividad es un arco: `A → B` significa que cursar o aprobar `A` desbloquea `B`. El grafo no admite ciclos, lazos ni correlatividades duplicadas, de modo que siempre representa un plan de estudios que se puede cursar.

El usuario marca las materias que aprobó, cursó o está cursando, y el programa calcula cuáles quedan habilitadas y cuáles bloqueadas. Si un cambio deja inválidas a otras materias (por ejemplo, al bajar el estado de una correlativa), se recalculan en cascada las que dependen de ella.

## Requisitos

- Java 25

## Compilar y probar

```
./gradlew compileJava   # compila el proyecto
./gradlew test          # corre los tests
```

En Windows se usa `gradlew.bat` en lugar de `./gradlew`.

Todavía no hay nada para ejecutar: `Main` está vacío.

## Estructura

```
.
├── build.gradle.kts        Configuración del build
├── settings.gradle.kts     Nombre del proyecto
├── gradlew, gradlew.bat    Wrapper de Gradle (Linux/macOS y Windows)
├── gradle/wrapper/         Archivos del wrapper: fijan la versión de Gradle
├── docs/                   Decisiones de diseño (Decisiones.md)
├── src/main/java/
│   ├── modelo/
│   │   ├── materia/        Materia y Estado
│   │   └── graph/          Graph, Vertex y Edge
│   │       └── exceptions/ Excepciones del grafo
│   └── aplicacion/         PlanDeEstudio: todo lo que el usuario puede hacer con su plan
└── src/test/java/          Tests con JUnit, con la misma estructura de paquetes
```

## Decisiones de diseño

El grafo usa listas de adyacencia, con índices por código y por nombre para que no haya materias repetidas, y cada arco guarda la condición (`CURSADA` o `APROBADA`) que debe cumplir la materia de origen para desbloquear la de destino. Las reglas se validan al insertar, y `PlanDeEstudio` es la única puerta de entrada al plan. El detalle de cada decisión y su motivo está en [docs/Decisiones.md](docs/Decisiones.md).

## Próximos pasos

- Guardar y cargar el plan en un archivo JSON, con sincronización opcional con el Drive del usuario.
- Deshacer y rehacer cambios.
- Buscar el camino óptimo para desbloquear una materia a partir de las aprobadas y cursadas.
- Interfaz gráfica de escritorio para visualizar el grafo y cambiar el estado de las materias.