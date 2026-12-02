package materiasapp.grafo;

import materiasapp.materia.Materia;
import materiasapp.grafo.excepciones.InvalidEdgeException;
import materiasapp.grafo.excepciones.InvalidVertexException;
import materiasapp.materia.Estado;

public interface GraphD {
	
	/**
	 * Devuelve una colección iterable de vértices.
	 * @return Una colección iterable de vértices.
	 */
	public Iterable<Vertex> vertices();
	
	/**
	 * Devuelve una colección iterable de arcos.
	 * @return Una colección iterable de arcos.
	 */
	public Iterable<Edge> edges();
	
	/**
	 * Devuelve una colección iterable de arcos que llegan a v.
	 * @param v Un vértice.
	 * @return Una colección iterable de arcos que llegan a v.
	 * @throws InvalidVertexException si el vértice es inválido.
	 */
	public Iterable<Edge> incidentEdges(Vertex v);
	
	/**
	 * Devuelve una colección iterable de arcos que nacen de v.
	 * @param v Un vértice.
	 * @return Una colección iterable de arcos que nacen de v.
	 * @throws InvalidVertexException si el vértice es inválido.
	 */
	public Iterable<Edge> succesorEdges(Vertex v);
	
	/**
	 * Devuelve el vértice opuesto a un Arco e y un vértice v.
	 * @param v Un vértice.
	 * @param e Un arco.
	 * @return El vértice opuesto a un Arco e y un vértice v.
	 * @throws InvalidVertexException si el vértice es inválido.
	 * @throws InvalidEdgeException si el arco es inválido o v no es uno de sus extremos.
	 */
	public Vertex opposite(Vertex v, Edge e);
	
	/**
	 * Devuelve un Arreglo de 2 elementos con los vértices extremos de un Arco e. 
	 * Con origen en la posición 0 y destino en la posición 1.
	 * @param  e Un arco.
	 * @return Un Arreglo de 2 elementos con los extremos de un Arco e.
	 * @throws InvalidEdgeException si el arco es inválido.
	 */
	public Vertex [] endVertices(Edge e);
	
	/**
	 * Devuelve verdadero si el vértice w es adyacente al vértice v.
	 * @param v Un vértice.
	 * @param w Un vértice.
	 * @return verdadero si el vértice w es adyacente al vértice v, falso en caso contrario.
	 * @throws InvalidVertexException si uno de los vértices es inválido.
	 */
	public boolean areAdjacent(Vertex v,Vertex w);
	
	/**
	 * Reemplaza la materia de un vértice, conservando sus arcos.
	 * Pensado para corregir una materia mal cargada; no para sustituirla por otra distinta,
 	 * ya que heredaría las correlatividades de la anterior.
	 * @param v Un vértice.
	 * @param x Una Materia.
	 * @return La materia anterior del vértice v.
	 * @throws InvalidVertexException si el vértice es inválido.
	 * @throws IllegalArgumentException si la materia es nula o su código ya pertenece a otro vértice.
	 */
	public Materia replace(Vertex v, Materia x);
	
	/**
	 * Reemplaza el estado de un arco.
	 * @param e Un arco.
	 * @param x el nuevo estado.
	 * @return El estado anterior del arco e.
	 * @throws InvalidEdgeException si el arco es inválido.
	 * @throws IllegalArgumentException si el estado es nulo o no es CURSADA/APROBADA.
	 */
	public Estado replace(Edge e, Estado x);
	
	/**
	 * Inserta un nuevo vértice con una materia x.
	 * @param x materia del nuevo vértice.
	 * @return Un nuevo vértice insertado.
	 * @throws IllegalArgumentException si la materia es nula o si ya existe otra materia con el mismo código.
	 */
	public Vertex insertVertex(Materia x);
	
	/**
	 * Inserta un nuevo arco con estado e, desde un vértice v a un vértice w.
	 * @param v Un vértice.
	 * @param w Un vértice.
	 * @param e estado del nuevo arco.
	 * @return Un nuevo arco insertado desde un vértice v a un vértice w.
	 * @throws InvalidVertexException si uno de los vértices es inválido.
	 * @throws IllegalArgumentException si el estado es null o no APROBADA/CURSADA, si ya existe un arco v -> w, o si el arco crearía un lazo/bucle.
	 */
	public Edge insertEdge(Vertex v, Vertex w, Estado e);
	
	/**
	 * Remueve un vértice v y retorna la materia almacenada en él.
	 * @param v Un vértice.
	 * @return la materia original.
	 * @throws InvalidVertexException si el vértice es inválido.
	 */
	public Materia removeVertex(Vertex v);
	
	/**
	 * Remueve un arco e y retorna su estado.
	 * @param e Un arco.
 	 * @return estado de e.
	 * @throws InvalidEdgeException si el arco es inválido.
	 */
	public Estado removeEdge(Edge e);
}
