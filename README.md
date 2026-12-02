# Materias App

Aplicación para llevar de manera mucho más visual el plan de estudios de una carrera como un **grafo dirigido de materias y correlativas**, con el estado de cada materia (aprobada, cursada, en curso, habilitada o bloqueada) mediante colores.

> **Estado del proyecto: en desarrollo.** Por ahora existe la estructura de datos del backend (el grafo y el modelo de materia). Todavía no hay interfaz, API ni forma de usar la aplicación.

## Idea

Cada materia es un vértice y cada correlatividad es un arco: `A → B` significa que cursar o aprobar `A` desbloquea `B`. El grafo no admite ciclos, lazos ni correlatividades duplicadas, de modo que siempre representa un plan de estudios que se puede cursar.

## Requisitos

- Java 25
- Maven

## Compilar y probar

```bash
mvn compile   # compila el proyecto
mvn test      # corre los tests
```

Todavía no hay nada para ejecutar: `Main` está vacío.

## Estructura

```
src/main/java/materiasapp/
├── materia/            Modelo del dominio: Materia y Estado
└── grafo/
    ├── (interfaces)    Contrato del grafo: GraphD, Vertex, Edge
    ├── excepciones/    InvalidVertexException, InvalidEdgeException
    └── impl/           Implementación: GrafoD, Vertice, Arco
```

## Decisiones de diseño

El grafo usa listas de adyacencia sobre `LinkedHashSet`, y cada arco guarda la condición (`CURSADA` o `APROBADA`) que debe cumplir la materia de origen para desbloquear la de destino. Las reglas del grafo se validan al insertar. El detalle de cada decisión y su motivo está en [docs/Decisiones.md](docs/Decisiones.md).

## Próximos pasos

- Tests automáticos con JUnit.
- Índice por código de materia, con rechazo de códigos duplicados.
- Cálculo de materias habilitadas y bloqueadas.
- Persistencia de los estados.
- API y frontend para visualizar el grafo y cambiar el estado de las materias.
