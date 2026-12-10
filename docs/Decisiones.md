# Decisiones de diseño: Backend

Registro de las decisiones tomadas en el backend de **Materias App** y de por qué se tomaron. Para cada una se indica **qué** se decidió, **por qué** y, cuando corresponde, **qué se descartó**.

Las limitaciones conocidas y los pendientes están al final.

---

## 1. Proyecto y estructura

### 1.1 Estructura estándar de Gradle

- **Qué:** `src/main/java` para el código, `src/test/java` para los tests, y `build.gradle.kts` y `settings.gradle.kts` en la raíz.
- **Por qué:** es la convención que Gradle espera por defecto (la misma que usa Maven), así que no hace falta configurar dónde está cada cosa. Los IDE y cualquiera que clone el repo la reconocen.

### 1.2 Java 25 y UTF-8

- **Qué:** `options.release` en 25 y `options.encoding` en UTF-8, configurados sobre las tareas de compilación en el `build.gradle.kts`.
- **Por qué:** se usan características modernas del lenguaje (por ejemplo `switch` con flecha). UTF-8 evita problemas con tildes y eñes en comentarios y mensajes.

### 1.3 Paquetes por responsabilidad
- **Qué:**
  - `modelo.materia`: datos del dominio (`Materia`, `Estado`).
  - `modelo.graph`: estructura de datos (`Graph`, `Vertex`, `Edge`).
  - `modelo.graph.exceptions`: excepciones del grafo (`InvalidVertexException`, `InvalidEdgeException`, `VertexNotFoundException`, `EdgeNotFoundException`).
  - `aplicacion`: lo que el usuario puede hacer con su plan (`PlanDeEstudio`).
- **Por qué:** cada paquete responde a una pregunta distinta (qué es una materia, cómo se guardan sus correlativas, qué se puede hacer con el plan), y cada capa solo conoce a las de abajo: `aplicacion` usa `modelo`, y `modelo` no sabe que `aplicacion` existe. Así se puede cambiar o probar una capa sin tocar las otras.
- **Descartado:** un paquete raíz con el nombre de la app. Solo importa para evitar choques de nombres si el código se publica como biblioteca.

### 1.4 Tests automáticos con JUnit
- **Qué:** los tests usan JUnit 6 y viven en `src/test/java`, con la misma estructura de paquetes que el código. Hay un archivo por clase con lógica (`MateriaTest`, `EdgeTest`, `VertexTest`, `GraphTest` y `PlanDeEstudioTest`) y se corren con `mvn test`. Cada test comprueba un comportamiento y su nombre dice qué regla es.
- **Por qué en el mismo paquete:** los métodos de acceso de paquete de `Vertex` y `Edge` solo se pueden probar desde su propio paquete. Los tests están en otra carpeta pero en el mismo paquete, y la JVM los trata como parte de él.
- **Qué no se prueba:** los *getters* y los *setters* que solo asignan, ni las clases sin lógica (`Estado` y las excepciones).
- **Por qué:** las reglas del grafo y del plan se validan al insertar o modificar, y el riesgo está en romperlas sin darse cuenta al seguir cambiando el código. Un test por regla señala cuál se rompió.
- **Descartado:** probar a mano. No avisa cuando un cambio rompe algo que antes andaba.

### 1.5 Gradle como herramienta de build

- **Qué:** el proyecto se construye con Gradle, con los scripts en Kotlin DSL (`build.gradle.kts` y `settings.gradle.kts`). El *wrapper* (`gradlew`, `gradlew.bat` y `gradle/wrapper/`) está commiteado y fija la versión 9.9.3. JUnit se declara con su BOM (`junit-bom`, versión 6.0.3).
- **Por qué:** se prevé incorporar código en Kotlin, y Gradle es la herramienta de build estándar de ese ecosistema: su documentación, sus plugins y las herramientas que lo rodean (incluido Android) lo asumen. Migrar ahora, con el build todavía mínimo (sin plugins ni configuración propia), cuesta menos que hacerlo más adelante.
- **Por qué el wrapper:** quien clone el repo compila con la misma versión de Gradle sin instalarla. Lo único que necesita es el JDK 25.
- **Descartado:** quedarse con Maven y sumar Kotlin con su plugin oficial. Es viable, pero deja al proyecto fuera de la herramienta que usa el resto del ecosistema Kotlin, y si el proyecto creciera hacia Android habría que migrar igual, con un build más grande.
- **Costos:**
  * El primer build descarga Gradle y las dependencias. Después quedan en caché.
  * Java 25 exige Gradle 9.1 o superior, así que la versión del wrapper no puede bajar de ahí.
  * Usar `.kts` no vuelve Kotlin al código: el proyecto sigue siendo Java.
- **No tocar sin entender:**
  * `useJUnitPlatform()`: sin esa línea Gradle no detecta los tests de JUnit Jupiter, no corre ninguno y el build termina en verde igual.
  * `junit-platform-launcher` como `testRuntimeOnly`: Gradle 9 pide declararlo explícitamente, mientras que Maven lo resolvía solo.
  * `mavenCentral()`: Gradle no asume ningún repositorio, hay que indicarle de dónde bajar las dependencias.
- **Validación:** tras la migración, `./gradlew test` corrió los mismos 154 tests que `mvn test`, todos en verde.

## 2. Modelo del dominio

### 2.1 `Materia`
- **Código:** `String`, porque lo ingresa el usuario y depende de la universidad (puede tener letras). Se normaliza quitando todos los espacios y pasando a mayúsculas (`Locale.ROOT`), para reducir errores de carga y permitir una búsqueda que no dependa de cómo escribe el usuario.
- **Nombre:** se normaliza quitando los espacios de los extremos, dejando un solo espacio entre palabras y pasando a mayúsculas. Las tildes se conservan. Se eligen las mayúsculas porque `ANÁLISIS MATEMÁTICO I` se lee mejor que `análisis matemático i`: con minúsculas, la I final se confunde con una letra suelta y no se entiende tan fácil como un número romano.
- **`anio` y `cuatrimestre`:** `Integer` que pueden ser nulos, con rango validado. Por genericidad: ciertas carreras o universidades pueden tener materias sin ese dato. Cuando tienen valor, `anio` debe estar entre 1 y 10 y `cuatrimestre` debe ser mayor o igual a 1, sin tope superior. El tope del año es generoso a propósito, para cubrir planes de distinta duración sin atar el modelo a una carrera, y el cuatrimestre no lo tiene para admitir planes con otros períodos. Las optativas sí tienen cuatrimestre (el último año y cuatrimestre), así que identificarlas requerirá otro mecanismo.
- **Los prerrequisitos NO son un atributo de `Materia`.** Viven solo en los arcos del grafo, para tener una única fuente de verdad (véase 3.2).

### 2.2 Qué cambia en una `Materia` y qué no
- **Qué:** `codigo`, `nombre`, `anio` y `cuatrimestre` son `final`. Solo el estado tiene *setter* (`setEstado`).
- **Por qué:** el código y el nombre son lo que identifica a la materia, y el grafo los usa como índice (véase 4.3). Si cambiaran por fuera del grafo, el índice quedaría desactualizado sin ningún aviso. Para corregirlos se crea otra materia con los datos nuevos y se la reemplaza en el grafo (`replace`), que mantiene los índices al día.
- **Por qué el estado sí:** es el avance del usuario y no indexa nada. Reemplazar la materia para cambiarlo revalidaría los datos y rehacería los índices por algo que no los toca, y la cascada de estados (véase 5.3) lo hace muchas veces por cada cambio.
- **Por qué no también el año y el cuatrimestre:** solo los cambia `modificarMateria`, que ya reemplaza la materia para poder cambiar el código y el nombre. Con *setters* habría dos caminos para modificar lo mismo.
- **Descartado:**
  - *Materia totalmente inmutable* (cambiar el estado reemplazándola): cada paso de la cascada habría sido un reemplazo completo.
  - *Todos los campos con setter:* reabre el problema del índice desactualizado.

### 2.3 `Estado`
- **Qué:** enum con `BLOQUEADA`, `HABILITADA`, `EN_CURSO`, `CURSADA` y `APROBADA`.
- **Por qué un enum:** el conjunto de valores es cerrado y el compilador evita valores inventados.
- **El orden de los valores es la jerarquía del avance** (de menos a más). El cálculo de correlativas lo usa con `compareTo`, así que reordenarlo cambia el comportamiento.
- **Quién elige cada uno:** `APROBADA`, `CURSADA` y `EN_CURSO` los elige el usuario. `BLOQUEADA` y `HABILITADA` los calcula el programa.

---

## 3. Estructura de datos: el grafo

### 3.1 Grafo dirigido con listas de adyacencia
- **Qué:** cada vértice guarda dos conjuntos: los arcos que salen de él y los que llegan a él.
- **Por qué:** un plan de estudios es un grafo ralo: cada materia tiene relativamente pocas correlativas, por ende, la cantidad de arcos crece aproximadamente al ritmo de la cantidad de materias, muy por debajo del máximo posible (V²). Con listas de adyacencia, cada vértice guarda solo sus propios arcos y los recorridos cuestan O(V+E).
- **Descartado:** matriz de adyacencia (ocuparía V² posiciones casi vacías).

### 3.2 Solo correlativas directas, guardadas en los arcos
- **Qué:** el grafo guarda solo las correlatividades directas (el arco A → B significa "cursar o aprobar A desbloquea B"). Las indirectas no se guardan: se deducen recorriendo el grafo (si A → B y B → C, A es requisito indirecto de C).
- **Por qué en arcos y no en `Materia`:** tener los prerrequisitos en dos lugares (la materia y el grafo) obligaría a mantenerlos sincronizados, con riesgo de contradicciones.
- **Una correlatividad redundante no se rechaza:** A → C con A → B y B → C ya cargados no forma un ciclo, y su condición puede exigir más que el camino por B.

### 3.3 Conjuntos y mapas en lugar de listas con posiciones
- **Qué:** `Graph` guarda un conjunto de arcos y dos `HashMap` (código → vértice y nombre normalizado → vértice). Cada vértice guarda dos `LinkedHashSet` de arcos.
- **Por qué:** buscar, agregar y eliminar un elemento puntual cuesta O(1) en promedio, sin guardar la posición de cada objeto. Con una lista con posiciones había que mantener esos índices a mano, con más código y más riesgo de error.
- **El orden de inserción de los vértices no importa:** ningún algoritmo depende de él, y quien quiera mostrarlos ordenados los ordena al presentarlos.
- **Condición:** `Vertex` y `Edge` **no deben sobrescribir `equals` ni `hashCode`**: los conjuntos y mapas identifican a cada objeto por su identidad, y un hash que dependiera de datos mutables haría que un objeto ya guardado dejara de encontrarse.

### 3.4 Sin genéricos: vértices de `Materia` y arcos de `Estado`
- **Qué:** `Graph`, `Vertex` y `Edge` no son genéricos.
- **Por qué:** un vértice solo almacena un tipo de dato (`Materia`) y el arco también (`Estado`, véase 3.5), así que no hay variación que justifique parametrizar. Se aplicó el criterio *YAGNI*.
- **Descartado (momentáneamente):** usar clases genéricas (`Graph<V, E>`, `Vertex<V>`, `Edge<E>`). Se descartó por la complejidad innecesaria de casteos que agregaba para un "beneficio" que todavía no se usa.
- **Costo:** si en un futuro el arco debe guardar otra cosa (por ejemplo, separar "desbloquea para cursar" de "desbloquea para rendir final"), se deberá evaluar si hace falta reformular las firmas.

### 3.5 El arco guarda la condición de desbloqueo
- **Qué:** cada arco A → B guarda un `Estado` que indica qué debe cumplir A (`CURSADA` o `APROBADA`) para desbloquear B.
- **Por qué en el arco:** es información de la relación entre dos materias, no de una sola. Una misma materia puede pedir "cursada" para una correlativa y "aprobada" para otra.
- **Por qué `Estado` y no un enum aparte (`Condicion`):** habría sido un subconjunto casi idéntico de `Estado`. El costo es que el tipo no impide valores absurdos, así que `Edge` los rechaza a mano (véase 6.1).

### 3.6 Sin interfaces
- **Qué:** `Graph`, `Vertex` y `Edge` son clases. No hay interfaces para ellas.
- **Por qué:** había una sola implementación, así que las interfaces no aportaban polimorfismo y obligaban a mantener dos archivos sincronizados y a castear en cada verificación.
- **Cómo se protege la estructura interna:** el constructor, los setters y los métodos que devuelven los arcos de `Vertex` y `Edge` son de paquete, es decir, solo las clases del mismo paquete (en la práctica, `Graph`) pueden crear o modificar vértices y arcos. Desde afuera solo se puede leer: `element()`, `getVerticeO()` y `getVerticeD()`.
- **Descartado:** mantener `GraphD`, `Vertex` y `Edge` como interfaces, con `Vertice` y `Arco` como implementaciones.

### 3.7 Los `check` verifican pertenencia al grafo
- **Qué:** `checkVertex` rechaza `null` y vértices que no pertenecen a este grafo (de otro `Graph` o ya eliminados). `checkEdge` hace lo mismo con los arcos.
- **Por qué:** con los índices, la pertenencia se comprueba en O(1) (un vértice pertenece si el índice de códigos devuelve ese mismo objeto), así que verificarla no encarece los métodos y blinda el código. Con una lista con posiciones habría sido O(n) en cada llamada.
- **Consecuencia:** al ser clases concretas, no hace falta chequear el tipo ni castear.

### 3.8 Búsquedas: `findVertex` y `findEdge`
- **`findVertex`:** busca por código y lanza `VertexNotFoundException` si no existe. Normaliza el código buscado con la misma regla que `Materia` (sin espacios y en mayúsculas), así que no importa cómo lo escriba el usuario. La normalización está repetida a propósito: agregar un método a `Materia` por dos líneas no valía la pena, y los tests comprueban que las dos coincidan.
- **`findEdge`:** busca el arco de `v` a `w` y devuelve `null` si no existe. Es una respuesta posible a "¿hay una correlatividad entre estas dos materias?", no un error. Además `areAdjacent` se apoya en él y se llama en cada `insertEdge`, donde lo normal es que el arco no exista: con una excepción, el caso común pasaría por una excepción lanzada y atrapada. La capa de aplicación lanza `EdgeNotFoundException` cuando necesita que exista.
- **Descartado:** que `findEdge` lance una excepción, y devolver un `Optional`.

---

## 4. Reglas del grafo de correlativas

Las de arcos se aplican en `Graph.insertEdge`, antes de crear o insertar nada.

### 4.1 No hay arcos duplicados
- **Qué:** no puede haber dos arcos A → B.
- **Por qué:** A condiciona a B de una sola manera. Se detecta con `areAdjacent`.

### 4.2 No hay lazos ni ciclos
- **Qué:** una materia no puede depender de sí misma, ni directa ni indirectamente (A → B → C → A).
- **Por qué:** un ciclo haría imposible cursar las materias involucradas.
- **Cómo:** antes de insertar `origen → destino`, se pregunta si ya existe un camino de `destino` a `origen` (`hayCamino`, recorrido en profundidad con un conjunto de visitados). Si existe, el arco nuevo cerraría un ciclo. El lazo es el caso más chico (un vértice se alcanza a sí mismo), así que la misma comprobación lo cubre.
- **Por qué en el grafo y no en una capa superior:** garantiza que ningún arco inválido entre, sin importar quién llame.

### 4.3 Una materia por código y por nombre
- **Qué:** no puede haber dos materias con el mismo código ni con el mismo nombre. `insertVertex` y `replace` rechazan una materia cuyo código o nombre ya pertenece a otro vértice. Los nombres se comparan sin tildes y con los espacios colapsados, así que `ANÁLISIS 1` y `analisis   1` son el mismo (y, como efecto, `AÑO` y `ANO` también).
- **Cómo:** `Graph` mantiene un `HashMap` de código a vértice y otro de nombre normalizado a vértice, sincronizados en `insertVertex`, `removeVertex` y `replace`. En los dos métodos que agregan, las dos comprobaciones se hacen antes de tocar ningún mapa, para que un rechazo no deje un código ocupado por una materia que no entró.
- **Por qué un mapa para cada regla:** la unicidad se comprueba en O(1), la búsqueda se resuelve con un `get`, y las dos reglas se escriben igual. Los nombres también tienen que ser únicos porque la interfaz podrá buscar por nombre y esa búsqueda tiene que dar una sola materia.
- **Descartado:**
  - Recorrer los vértices para comprobar el nombre: es O(n) y deja una regla con índice y la otra sin él.
  - Basar `equals` y `hashCode` en el código: se puede corregir, y un hash que cambia hace que el conjunto deje de encontrar el objeto (véase 3.3).
- **`replace` conserva los arcos:** está pensado para corregir una materia mal cargada, no para sustituirla por otra distinta, que heredaría las correlatividades de la anterior.

---

## 5. Capa de aplicación

### 5.1 `PlanDeEstudio` es la única puerta de entrada
- **Qué:** `PlanDeEstudio` concentra todo lo que el usuario puede hacer con su plan (agregar, modificar y eliminar materias y correlatividades, cambiar el estado, consultar). El grafo es privado y nunca se entrega.
- **Por qué:** cualquier interfaz que se construya encima depende solo de esta clase y no del grafo, así que cambiar una no obliga a tocar la otra.
- **Trabaja con códigos de materia:** el código es la clave que el grafo garantiza única, y una interfaz puede mostrar nombres y enviar el código.
- **La protección de los datos se delega en parte en la interfaz** (véase 7).

### 5.2 Reglas de los estados
- **Quién elige qué:** el usuario solo puede dar `APROBADA`, `CURSADA` o `EN_CURSO`. `BLOQUEADA` y `HABILITADA` las calcula el programa, y una materia con correlativas pendientes solo puede estar `BLOQUEADA`.
- **Cuándo se cumple una correlativa:** cuando el estado de la materia de origen es igual o mayor que la condición del arco. Por eso `APROBADA` cumple una condición `CURSADA`, y `EN_CURSO` no cumple ninguna. Una materia sin correlativas cumple todas, así que nace `HABILITADA`.
- **Materia sin estado:** si se agrega sin estado, queda `HABILITADA`, y se recalcula a medida que se le agregan correlativas.
- **Quitar la marca:** `cambiarEstado` con un estado nulo deja la materia `HABILITADA` o `BLOQUEADA` según sus correlativas. Pedir el estado que la materia ya tiene no hace nada y no es un error.

### 5.3 Recálculo en cascada
- **Qué:** después de agregar o eliminar una correlatividad, modificar un requisito, eliminar una materia o cambiar un estado, se recalcula el estado de las materias afectadas. Si el estado de una cambia, se sigue con las que dependen de ella, y así hasta que nada cambie.
- **Reglas:** si no cumple sus correlativas, pasa a `BLOQUEADA` (lo que el usuario había marcado se pierde). Si las cumple y estaba `BLOQUEADA`, pasa a `HABILITADA`. En cualquier otro caso se conserva.
- **Por qué corta y termina:** corta apenas el estado de una materia no cambia, porque entonces las que dependen de ella no tienen motivo para cambiar, y termina siempre porque el grafo no admite ciclos.
- **Consecuencia:** una marca perdida no se recupera sola. Si se baja una correlativa y se la vuelve a aprobar, la materia que dependía de ella queda `HABILITADA`, no `APROBADA`: el programa no sabe si el usuario la había aprobado de verdad.
- **Descartado:** rechazar el cambio que deja inválida a otra materia, en lugar de bajarla.

### 5.4 `modificarMateria` aplica los datos tal cual
- **Qué:** reemplaza todos los datos de la materia por los que recibe, y conserva su estado y sus correlativas. Código y nombre son obligatorios, y `null` en año o cuatrimestre significa "sin dato".
- **Por qué:** una pantalla de edición manda siempre todos los campos, y así lo que no cambia viaja igual.
- **Descartado:** interpretar `null` como "no modificar": con esa regla no se podría volver a dejar una materia sin año o sin cuatrimestre.

---

## 6. Validaciones y errores

### 6.1 Validar donde entra el dato
- **Qué:** la validación vive en un único lugar por regla, y el constructor la reutiliza (los métodos `check` privados de `Materia`, los *setters* de `Vertex` y `Edge`).
- **Por qué:** si la regla cambia, se toca un solo método, y no existe un camino que la esquive. Al no repetir la misma comprobación en varios lugares se evita que queden versiones distintas de la regla (incoherencias), y el código resulta más limpio.

### 6.2 Tres tipos de excepción según qué falla
- **`InvalidVertexException` / `InvalidEdgeException`:** el vértice o el arco que se recibió no sirve para este grafo (nulo, ajeno o eliminado).
- **`VertexNotFoundException` / `EdgeNotFoundException`:** una búsqueda no encontró nada (un código sin materia, o dos materias sin correlatividad entre ellas).
- **`IllegalArgumentException`:** un dato no cumple una regla (un estado inválido, un arco duplicado, un ciclo, un código o nombre repetido).
- **Por qué:** quien llama puede distinguir un error de uso del grafo, un dato que no existe y un dato que viola las reglas del dominio. Todas extienden `RuntimeException`, así que no obligan a declararlas ni a atraparlas.

### 6.3 Eliminar un vértice elimina sus arcos
- **Qué:** `removeVertex` elimina primero todos los arcos que salen y que llegan al vértice, y recién después el vértice, para que no queden arcos apuntando a un vértice que ya no existe.

---

## 7. Limitaciones conocidas

- **Los iterables del grafo se devuelven sin proteger.** `vertices()`, `edges()`, `incidentEdges` y `succesorEdges` devuelven las estructuras reales. Quien los use no debe modificarlos. El acceso de paquete impide modificar vértices y arcos desde afuera, pero no protege estos iterables. Se podría resolver devolviendo vistas de solo lectura (`Collections.unmodifiableSet`) si el grafo se expone a otros.
- **`PlanDeEstudio` entrega las `Materia` reales,** y `setEstado` es público: quien lo llame por fuera de `cambiarEstado` no dispara el recálculo. Se acepta porque se espera que la interfaz use solo `PlanDeEstudio`, que es quien tiene que proteger estos datos.
- **Los arcos solo guardan un `Estado`:** cambiar lo que guardan implica evaluar las firmas (véase 3.4).
- **La normalización del código está en dos lugares** (`Materia` y `Graph.findVertex`): si cambia una, hay que cambiar la otra.

## 8. Pendientes

- **Persistencia y sincronización:**
  1. Guardar el plan en un archivo JSON local. El formato es un contrato: lleva un campo de versión, y los estados se guardan por su nombre y no por su posición, para que reordenar el `enum` no rompa los archivos.
  2. Sincronizarlo, de forma opcional, con el Drive del usuario. El guardado es automático por defecto y también se puede subir y bajar a mano. Al combinar cambios se conserva la modificación más reciente de cada materia.
- **Deshacer y rehacer:** para cambios accidentales, por ejemplo un cambio de estado que dispara una cascada y hace perder marcas.
- **Funciones que razonan sobre el plan:** buscar el camino óptimo para desbloquear una materia a partir de las aprobadas y cursadas, y un buscador por nombre o código que no distinga tildes ni mayúsculas.
- **Prerrequisito inexistente:** `agregarCorrelatividad` lanza `VertexNotFoundException` si una de las dos materias no existe. La interfaz tendrá que ofrecer crear la materia que falta o cancelar.
- **Interfaz gráfica de escritorio:** mostrar el grafo con colores por estado, niveles de distancia, filtros y solo las correlativas directas, y permitir cambiar el estado desde él.