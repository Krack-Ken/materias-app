# Decisiones de diseño: Backend

Registro de las decisiones tomadas en el backend de **Materias App** y de por qué se tomaron. Para cada una se indica **qué** se decidió, **por qué** y, cuando corresponde, **qué se descartó**.

Las decisiones abiertas y los pendientes están al final.

---

## 1. Proyecto y estructura

### 1.1 Estructura Maven estándar
- **Qué:** `src/main/java` para el código, `src/test/java` para tests, `pom.xml` en la raíz, paquete base `materiasapp`.
- **Por qué:** es la convención que esperan Maven, los IDE y cualquiera que clone el repo; no hace falta configurar nada extra.

### 1.2 Java 25 y UTF-8
- **Qué:** `maven.compiler.release` en 25 y codificación UTF-8 en el `pom.xml`.
- **Por qué:** se usan características modernas del lenguaje (por ejemplo `switch` con flecha). UTF-8 evita problemas con tildes y eñes en comentarios y mensajes.

### 1.3 Paquetes por responsabilidad
- **Qué:**
  - `materiasapp.materia`: datos del dominio (`Materia`, `Estado`).
  - `materiasapp.grafo`: contrato de la estructura de datos (`GraphD`, `Vertex`, `Edge`).
  - `materiasapp.grafo.excepciones`: excepciones del grafo (`InvalidVertexException`, `InvalidEdgeException`).
  - `materiasapp.grafo.impl`: implementación (`GrafoD`, `Vertice`, `Arco`).
- **Por qué:** cada paquete responde a una pregunta distinta (qué es una materia, qué puede hacer un grafo, cómo está hecho). La implementación queda separada del contrato.
- **Historial:** las excepciones estaban junto a las interfaces, por ser parte de su contrato. Se movieron a un paquete propio para agrupar por tipo de clase y dejar en `grafo` solo las interfaces.

### 1.4 Tests automáticos con JUnit
- **Qué:** los tests usan JUnit 6 y viven en `src/test/java`, con la misma estructura de paquetes que el código (`MateriaTest` y `GrafoDTest`). Se corren con `mvn test`. Hay un test por comportamiento, y cada uno lleva un nombre que dice qué regla comprueba.
- **Qué cubren:** la normalización y las validaciones de `Materia` (incluidos los rangos de año y cuatrimestre), las reglas de `insertEdge` (duplicados, lazos y ciclos rechazados, arco redundante aceptado), el índice código → vértice, y `removeVertex` y `replace`. Los *getters* y los *setters* que solo asignan no tienen test propio.
- **Por qué:** las reglas del grafo se validan al insertar, y el riesgo está en romperlas sin darse cuenta al seguir cambiando el código. Un test por regla señala cuál se rompió.
- **Descartado:** probar a mano. No avisa cuando un cambio rompe algo que antes andaba.
---

## 2. Modelo del dominio

### 2.1 `Materia`
- **Código como `String`, no final y normalizado.**
  - *Por qué `String`:* lo ingresa el usuario y depende de la universidad (puede tener letras).
  - *Por qué no final:* para poder corregirlo si se cargó mal.
  - *Normalización:* al asignarlo se quitan todos los espacios y se pasa a mayúsculas (`Locale.ROOT`), para reducir errores de carga y permitir un buscador que no dependa de cómo escribe el usuario.
- **Nombre normalizado a minúsculas (con `trim`).** A propósito: facilita buscar y comparar. 
- **`anio` y `cuatrimestre` como `Integer` (pueden ser nulos), con rango validado.** Por genericidad: ciertas carreras o universidades pueden tener materias sin ese dato. Cuando tienen valor, `anio` debe estar entre 1 y 10 y `cuatrimestre` entre 1 y N. Los topes son generosos a propósito, para cubrir planes de distinta duración o con otros períodos sin atar el modelo a una carrera. Se validan en los *setters*, y el constructor los usa (véase 5.1). Las optativas sí tienen cuatrimestre (el último año y cuatrimestre), así que identificarlas requerirá otro mecanismo.
- **Los prerrequisitos NO son un atributo de `Materia`.** Viven solo en las aristas del grafo, para tener una única fuente de verdad (véase 3.2).

### 2.2 `Estado`
- **Qué:** enum con `BLOQUEADA`, `HABILITADA`, `EN_CURSO`, `CURSADA` y `APROBADA`.
- **Por qué un enum:** el conjunto de valores es cerrado y el compilador evita valores inventados.

---

## 3. Estructura de datos: el grafo

### 3.1 Grafo dirigido con listas de adyacencia
- **Qué:** cada vértice guarda dos conjuntos: los arcos que salen de él y los que llegan a él.
- ***Por qué:** un plan de estudios es un grafo ralo: cada materia tiene relativamente pocas correlativas, por ende, la cantidad de arcos crece aproximadamente al ritmo de la cantidad de materias, muy por debajo del máximo posible (V²). Con listas de adyacencia, cada vértice guarda solo sus propios arcos y los recorridos cuestan O(V+E).
- **Descartado:** matriz de adyacencia (ocuparía V² posiciones casi vacías).

### 3.2 Solo correlativas directas, guardadas en los arcos
- **Qué:** se guardan solo las correlatividades directas (el arco A → B significa "cursar o aprobar A desbloquea B"); no se dibujan las implícitas (es decir, tenemos A -> B, y B -> C, no se dibuja A -> C).
- **Por qué en arcos y no en `Materia`:** tener los prerrequisitos en dos lugares (la materia y el grafo) obligaría a mantenerlos sincronizados, con riesgo de contradicciones.

### 3.3 `LinkedHashSet` en lugar de PositionList
- **Qué:** vértices, arcos y los conjuntos de cada vértice son `LinkedHashSet`.
- **Por qué:** buscar, agregar y eliminar un elemento puntual cuesta O(1) en promedio, sin guardar la posición de cada objeto, y conserva el orden de inserción. Con una lista con posiciones había que mantener esos índices a mano, con más código y más riesgo de error.
- **Condición:** `Vertice` y `Arco` **no deben sobrescribir `equals` ni `hashCode`**; el conjunto identifica a cada objeto por su identidad.

### 3.4 Sin genéricos: vértices de `Materia` y arcos de `Estado`
- **Qué:** `GraphD`, `Vertex`, `Edge` así como sus implementaciones son no genéricos
- **Por qué:** un vértice solo almacena un tipo de dato (`Materia`) y el arco también (`Estado`, véase 3.5), así que no hay variación que justifique parametrizar. Se aplicó el criterio *YAGNI*.
- **Descartado (momentaneamente):** usar clases genéricas (`GrafoD<V, E>`, `Vertice<V>`, `Arco<E>`). Se descartó momentáneamente por la complejidad innecesaria de casteos que agregaba para un "beneficio" que todavía no se usaría
- **Costo:** si en un futuro el arco debe guardar otra cosa (por ejemplo, separar "desbloquea para cursar" de "desbloquea para rendir final"), se deberá evaluar el reformular las firmas.


### 3.5 El arco guarda la condición de desbloqueo
- **Qué:** cada arco A → B guarda un `Estado` que indica qué debe cumplir A (`CURSADA` o `APROBADA`) para desbloquear B.
- **Por qué en el arco:** es información de la relación entre dos materias, no de una sola. Una misma materia puede pedir "cursada" para una correlativa y "aprobada" para otra.
- **Por qué `Estado` y no un enum aparte (`Condicion`):** habría sido un subconjunto casi idéntico de `Estado`. El costo es que el tipo no impide valores absurdos, así que se validan a mano (véase 5.2).

### 3.6 Se mantienen las interfaces `GraphD`, `Vertex` y `Edge`
- **Qué:** aunque haya una sola implementación, se conservan.
- **Por qué `Vertex` y `Edge`:** son la vista pública y opaca. Quien usa el grafo recibe un `Vertex` que solo permite `element()`, y no puede tocar los conjuntos internos de `Vertice` y romper la consistencia. Internamente, el grafo convierte esos handles a sus clases concretas (`checkVertex`, `checkEdge`).
- **Por qué `GraphD`:** da un lugar para el Javadoc del contrato, separado del código.

### 3.7 Los `check` verifican pertenencia al grafo
- **Qué:** `checkVertex` y `checkEdge` rechazan `null`, objetos que no son `Vertice` o `Arco`, y objetos que no pertenecen a este grafo (por ejemplo, de otro `GrafoD` o ya eliminados).
- **Por qué:** con `LinkedHashSet`, `contains` cuesta O(1), así que verificar pertenencia no encarece los métodos y blinda el código.
- **Consecuencia:** los casteos internos a `Vertice` y `Arco` son seguros y no se vuelven a verificar.

---

## 4. Reglas del grafo de correlativas

Todas se aplican en `GrafoD.insertEdge`, antes de crear o insertar nada.

### 4.1 No hay arcos duplicados
- **Qué:** no puede haber dos arcos A → B.
- **Por qué:** A condiciona a B de una sola manera. Se detecta con `areAdjacent`.

### 4.2 No hay lazos ni ciclos
- **Qué:** una materia no puede depender de sí misma, ni directa ni indirectamente (A → B → C → A).
- **Por qué:** un ciclo haría imposible cursar las materias involucradas.
- **Cómo:** antes de insertar `origen → destino`, se pregunta si ya existe un camino de `destino` a `origen` (`hayCamino`, recorrido en profundidad con un conjunto de visitados). Si existe, el arco nuevo cerraría un ciclo. El lazo es el caso más chico (un vértice se alcanza a sí mismo), así que la misma comprobación lo cubre.
- **Por qué en el grafo y no en una capa superior:** garantiza que ningún arco inválido entre, sin importar quién llame.

### 4.3 Una materia por código
- **Qué:** no puede haber dos materias con el mismo código en el grafo. `insertVertex` y `replace` rechazan una materia cuyo código ya pertenece a otro vértice. El código se normaliza al asignarse (sin espacios y en mayúsculas), así que `"mat 1"` y `"MAT1"` cuentan como el mismo.
- **Cómo:** `GrafoD` mantiene un `HashMap` de código a vértice, sincronizado en `insertVertex`, `removeVertex` y `replace`.
- **Por qué un `Map`:** el conjunto de vértices solo responde "¿está este vértice?"; para saber si existe un código o encontrar el vértice de un código hay que recorrerlo (O(n)). El `Map` lo resuelve en O(1), y se va a necesitar al importar arcos desde el JSON y al buscar por código.
- **Descartado:** basar `equals` y `hashCode` de `Vertice` en el código. El código se puede corregir, y un hash que cambia hace que el conjunto deje de encontrar el objeto (véase 3.3).
- **`replace` conserva los arcos:** está pensado para corregir una materia mal cargada, no para sustituirla por otra distinta, que heredaría las correlatividades de la anterior.

---

## 5. Validaciones y errores

### 5.1 Validar donde entra el dato
- **Qué:** la validación vive en el constructor y en los *setters* (el constructor llama a los setters), de modo que hay un único lugar por regla.
- **Por qué:** si la regla cambia, se toca un solo método, y no existe un camino que la esquive. Es decir, al no repetir la misma comprobación en varios lugares se evita que queden versiones distintas de la regla (incoherencias) a la vez que el código resulta más limpio.

### 5.2 Dos tipos de excepción según qué falla
- **Qué:** si el problema es el vértice o el arco que se recibió (nulo, de otro tipo o que no pertenece al grafo), se lanza `InvalidVertexException` o `InvalidEdgeException`. Si el problema es un dato que no cumple una regla (un estado inválido, un arco duplicado, un ciclo), se lanza `IllegalArgumentException`.
- **Por qué:** quien llama puede distinguir un error de uso del grafo de un dato que viola las reglas del dominio. Todas extienden `RuntimeException`, así que no obligan a declararlas ni a atraparlas.

### 5.3 Eliminar un vértice elimina sus arcos
- **Qué:** `removeVertex` elimina primero todos los arcos que salen y que llegan al vértice, y recién después el vértice, para que no queden arcos apuntando a un vértice que ya no existe.

## 6. Limitaciones conocidas

- **Los conjuntos internos se devuelven sin proteger.** `vertices()`, `edges()`, `incidentEdges` y `succesorEdges` devuelven los conjuntos reales. Quien los use no debe modificarlos. Se aceptó dado que se asume un uso correcto del mismo, y protegerlos solo agregaría código innecesario. Se podría resolver devolviendo vistas de solo lectura (`Collections.unmodifiableSet`) si el grafo se expone a otros.
- **`E` ya no existe en el grafo:** cambiar lo que guardan los arcos implica tocar las firmas (véase 3.4).

## 7. Decisiones abiertas y pendientes

- **Tests automáticos:** Ampliar a los métodos faltantes del GrafoD.
- **Persistencia y sincronización:** 
1) guardar el grafo en un JSON local, 
2) sincronizarlo opcionalmente con el Drive del usuario, 
3) app Android (posiblemente otro repositorio) que comparta el mismo JSON. El formato del JSON es el contrato entre las apps y lleva un campo de versión. La sincronización es opcional, con guardado automático por defecto y subir/bajar manual; al combinar cambios, se conserva la modificación más reciente de cada materia.
- **Prerrequisito inexistente:** al insertar una materia cuyo prerrequisito todavía no existe, lanzar un error y preguntar si añadir primero ese prerrequisito o abortar. Esto va en una capa superior al grafo.
- **Lógica por encima del grafo:** cálculo de estados habilitada/bloqueada, buscador por nombre o código (normalizando acentos y mayúsculas), y API para el frontend.
- **Frontend:** colores por estado, niveles de distancia, filtros, reducción transitiva, y permitir cambiar el estado desde el grafo.