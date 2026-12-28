package org.graphstream.graph.test;

import static org.junit.Assert.assertEquals;

import org.graphstream.graph.Graph;
import org.graphstream.graph.Path;
import org.graphstream.graph.implementations.DefaultGraph;
import org.junit.Test;

public class PathTest {

	@Test(expected = IllegalArgumentException.class)
	public void add_nodeHeadMustBeInEdge() {
		Graph graph = createSimpleGraph();
		Path path = new Path();

		path.setRoot(graph.getNode("a"));

		// this has to fail as there is no edge between nodes "a" and "c"
		path.add(graph.getEdge("cd"));
	}

	@Test(expected = IllegalArgumentException.class)
	public void add_whenAddingEdgeRootMustBeSet() {
		Graph graph = createSimpleGraph();
		Path path = new Path();

		// this has to fail as root of the path is not set
		path.add(graph.getEdge("ab"));
	}

	/** Weights can be any Number, not only Double (issue #373). */
	@Test
	public void getPathWeight_anyNumberType() {
		Graph graph = createSimpleGraph();
		graph.getEdge("ab").setAttribute("weight", 1.5f);
		graph.getEdge("bc").setAttribute("weight", 2);
		graph.getEdge("cd").setAttribute("weight", 3L);

		Path path = new Path();
		path.setRoot(graph.getNode("a"));
		path.add(graph.getEdge("ab"));
		path.add(graph.getEdge("bc"));
		path.add(graph.getEdge("cd"));

		assertEquals(6.5, path.getPathWeight("weight"), 1e-9);
	}

	@Test
	public void getPathWeight_doubles() {
		Graph graph = createSimpleGraph();
		graph.getEdge("ab").setAttribute("weight", 0.25);
		graph.getEdge("bc").setAttribute("weight", 0.5);

		Path path = new Path();
		path.setRoot(graph.getNode("a"));
		path.add(graph.getEdge("ab"));
		path.add(graph.getEdge("bc"));

		assertEquals(0.75, path.getPathWeight("weight"), 1e-9);
	}

	private Graph createSimpleGraph() {
		Graph graph = new DefaultGraph("test");
		graph.setStrict(false);
		graph.setAutoCreate(true);

		graph.addEdge("ab", "a", "b");
		graph.addEdge("bc", "b", "c");
		graph.addEdge("cd", "c", "d");

		return graph;
	}
}