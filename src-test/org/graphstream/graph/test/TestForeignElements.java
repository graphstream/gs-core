/*
 * This file is part of GraphStream <http://graphstream-project.org>.
 * 
 * GraphStream is a library whose purpose is to handle static or dynamic
 * graph, create them from scratch, file or any source and display them.
 * 
 * This program is free software distributed under the terms of two licenses, the
 * CeCILL-C license that fits European law, and the GNU Lesser General Public
 * License. You can  use, modify and/ or redistribute the software under the terms
 * of the CeCILL-C license as circulated by CEA, CNRS and INRIA at the following
 * URL <http://www.cecill.info> or under the terms of the GNU LGPL as published by
 * the Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 * PARTICULAR PURPOSE.  See the GNU Lesser General Public License for more details.
 * 
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * 
 * The fact that you are presently reading this means that you have had
 * knowledge of the CeCILL-C and LGPL licenses and that you accept their terms.
 */
package org.graphstream.graph.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Function;

import org.graphstream.graph.Edge;
import org.graphstream.graph.ElementNotFoundException;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.AdjacencyListGraph;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * Nodes and edges that were removed from the graph, or that belong to another
 * graph, must not be used to modify it (issues #109 and #245).
 */
@RunWith(Parameterized.class)
public class TestForeignElements {

	@Parameters(name = "{0}")
	public static Collection<Object[]> graphs() {
		return Arrays.asList(new Object[][] {
				{ "SingleGraph", (Function<String, Graph>) SingleGraph::new },
				{ "MultiGraph", (Function<String, Graph>) MultiGraph::new },
				{ "AdjacencyListGraph", (Function<String, Graph>) AdjacencyListGraph::new },
				{ "DefaultGraph", (Function<String, Graph>) DefaultGraph::new } });
	}

	private final Function<String, Graph> factory;

	public TestForeignElements(String name, Function<String, Graph> factory) {
		this.factory = factory;
	}

	private Graph graph(String id, boolean strict) {
		Graph g = factory.apply(id);
		g.setStrict(strict);
		g.setAutoCreate(false);
		return g;
	}

	// #245: edge between removed nodes, given by reference

	@Test(expected = ElementNotFoundException.class)
	public void addEdgeBetweenRemovedNodes() {
		Graph g = graph("g", true);
		Node one = g.removeNode(g.addNode("One"));
		Node two = g.removeNode(g.addNode("Two"));
		g.addEdge("Edge_1", one, two);
	}

	@Test(expected = ElementNotFoundException.class)
	public void addEdgeFromOneRemovedNode() {
		Graph g = graph("g", true);
		Node one = g.addNode("One");
		Node two = g.removeNode(g.addNode("Two"));
		g.addEdge("Edge_1", one, two);
	}

	/** As for nodes of another graph, this is rejected even without strict checking. */
	@Test
	public void addEdgeBetweenRemovedNodesNotStrict() {
		Graph g = graph("g", false);
		Node one = g.removeNode(g.addNode("One"));
		Node two = g.removeNode(g.addNode("Two"));
		try {
			g.addEdge("Edge_1", one, two);
			fail("ElementNotFoundException expected");
		} catch (ElementNotFoundException expected) {
		}
		assertEquals(0, g.getEdgeCount());
		assertEquals(0, g.getNodeCount());
	}

	// #245: edge between removed nodes, given by index. The index of a removed
	// node is not valid any more: IndexOutOfBoundsException, as documented in
	// Graph.addEdge(String, int, int) (it was a NullPointerException).

	@Test(expected = IndexOutOfBoundsException.class)
	public void addEdgeBetweenRemovedNodesByIndex() {
		Graph g = graph("g", true);
		Node one = g.removeNode(g.addNode("One"));
		Node two = g.removeNode(g.addNode("Two"));
		g.addEdge("Edge_1", one.getIndex(), two.getIndex());
	}

	// #109: removing a node or an edge of another graph

	@Test
	public void removeNodeOfAnotherGraph() {
		Graph g1 = graph("g1", true);
		g1.addNode("first node first graph");
		Graph g2 = graph("g2", true);
		Node foreign = g2.addNode("does not exist");
		try {
			g1.removeNode(foreign);
			fail("ElementNotFoundException expected");
		} catch (ElementNotFoundException expected) {
		}
		assertEquals(1, g1.getNodeCount());
		assertEquals(1, g2.getNodeCount());
	}

	@Test
	public void removeEdgeOfAnotherGraph() {
		Graph g1 = graph("g1", true);
		Node n1 = g1.addNode("n1");
		g1.addEdge("first edge", n1, n1);
		Graph g2 = graph("g2", true);
		Node n2 = g2.addNode("n2");
		Edge foreign = g2.addEdge("second edge", n2, n2);
		try {
			g1.removeEdge(foreign);
			fail("ElementNotFoundException expected");
		} catch (ElementNotFoundException expected) {
		}
		assertEquals(1, g1.getEdgeCount());
		assertEquals(1, g2.getEdgeCount());
	}

	// Removing twice the same element must not remove another one

	@Test
	public void removeRemovedNodeAgain() {
		Graph g = graph("g", true);
		Node a = g.addNode("A");
		g.addNode("B");
		g.removeNode(a);
		try {
			g.removeNode(a);
			fail("ElementNotFoundException expected");
		} catch (ElementNotFoundException expected) {
		}
		assertEquals(1, g.getNodeCount());
		assertNotNull(g.getNode("B"));
	}

	@Test
	public void removeRemovedEdgeAgain() {
		Graph g = graph("g", true);
		g.addNode("A");
		g.addNode("B");
		g.addNode("C");
		Edge ab = g.addEdge("AB", "A", "B");
		g.addEdge("BC", "B", "C");
		g.removeEdge(ab);
		try {
			g.removeEdge(ab);
			fail("ElementNotFoundException expected");
		} catch (ElementNotFoundException expected) {
		}
		assertEquals(1, g.getEdgeCount());
		assertNotNull(g.getEdge("BC"));
		assertEquals(1, g.getNode("B").getDegree());
	}
}
