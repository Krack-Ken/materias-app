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
	 * Devuelve una colección iterable de arcos incidentes a un vértice Materia.
	 * @param v Un vértice.
	 * @return Una colección iterable de arcos incidentes a un vértice Materia.
	 * @throws InvalidVertexException si el vértice es invalido.
	 */
	public Iterable<Edge> incidentEdges(Vertex v);
	
	/**
	 * Devuelve una colección iterable de arcos adyacentes a un vértice Materia.
	 * @param v Un vértice
	 * @return Una colección iterable de arcos adyacentes a un vértice Materia.
	 * @throws InvalidVertexException si el vértice es invalido.
	 */
	public Iterable<Edge> succesorEdges(Vertex v);
	
	/**
	 * Devuelve el vértice opuesto a un Arco E y un vértice Materia.
	 * @param v Un vértice
	 * @param e Un arco
	 * @return El vértice opuesto a un Arco E y un vértice Materia.
	 * @throws InvalidVertexException si el vértice es invalido.
	 * @throws InvalidEdgeException si el arco es invalido.
	 */
	public Vertex opposite(Vertex v, Edge e);
	
	/**
	 * Devuelve un Arreglo de 2 elementos con lo vértices extremos de un Arco e.
	 * @param  e Un arco
	 * @return Un Arreglo de 2 elementos con los extremos de un Arco e.
	 * @throws InvalidEdgeException si el arco es invalido.
	 */
	public Vertex [] endVertices(Edge e);
	
	/**
	 * Devuelve verdadero si el vértice w es adyacente al vértice Materia.
	 * @param v Un vértice
	 * @param w Un vértice
	 * @return verdadero si el vértice w es adyacente al vértice v, falso en caso contrario.
	 * @throws InvalidVertexException si uno de los vértices es invalido.
	 */
	public boolean areAdjacent(Vertex v,Vertex w);
	
	/**
	 * Reemplaza el rótulo de v por un rótulo x.
	 * @param v Un vértice
	 * @param x Rótulo
	 * @return El rótulo anterior del vértice v al reemplazarlo por un rótulo x.
	 * @throws InvalidVertexException si el vértice es invalido.
	 */
	public Materia replace(Vertex v, Materia x);
	
	/**
	 * Reemplaza el rótulo de e por un rótulo x.
	 * @param e Un arco
	 * @param x Rótulo
	 * @return El rótulo anterior del arco e al reemplazarlo por un rótulo x.
	 * @throws InvalidEdgeException si el arco es invalido.
	 */
	public Estado replace(Edge e, Estado x);
	
	/**
	 * Inserta un nuevo vértice con rótulo x.
	 * @param x rótulo del nuevo vértice
	 * @return Un nuevo vértice insertado.
	 */
	public Vertex insertVertex(Materia x);
	
	/**
	 * Inserta un nuevo arco con rótulo e, desde un vértice v a un vértice w.
	 * @param v Un vértice
	 * @param w Un vértice
	 * @param e rótulo del nuevo arco.
	 * @return Un nuevo arco insertado desde un vértice v a un vértice W.
	 * @throws InvalidVertexException si uno de los vértices es invalido.
	 */
	public Edge insertEdge(Vertex v, Vertex w, Estado e);
	
	/**
	 * Remueve un vértice v y retorna su rótulo.
	 * @param v Un vértice
	 * @return rótulo de Materia.
	 * @throws InvalidVertexException si el vértice es invalido.
	 */
	public Materia removeVertex(Vertex v);
	
	/**
	 * Remueve un arco e y retorna su rótulo.
	 * @param e Un arco
 	 * @return rótulo de E.
	 * @throws InvalidEdgeException si el arco es invalido.
	 */
	public Estado removeEdge(Edge e);
}
