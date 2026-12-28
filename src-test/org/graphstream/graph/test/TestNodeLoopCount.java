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

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.Test;

/**
 * Loops are counted once by {@link Node#getDegree()} and
 * {@link Node#getLoopCount()} gives the correction needed to obtain the degree
 * as defined in graph theory (see issue #379).
 */
public class TestNodeLoopCount {

	private static List<Supplier<Graph>> graphs() {
		return Arrays.asList(() -> auto(new SingleGraph("s")), () -> auto(new MultiGraph("m")),
				() -> auto(new DefaultGraph("d")));
	}

	private static Graph auto(Graph g) {
		g.setAutoCreate(true);
		g.setStrict(false);
		return g;
	}

	@Test
	public void noLoop() {
		for (Supplier<Graph> s : graphs()) {
			Graph g = s.get();
			g.addEdge("AB", "A", "B");
			assertEquals(0, g.getNode("A").getLoopCount());
			assertEquals(1, g.getNode("A").getDegree());
		}
	}

	@Test
	public void undirectedLoop() {
		for (Supplier<Graph> s : graphs()) {
			Graph g = s.get();
			g.addEdge("AA", "A", "A");
			g.addEdge("AB", "A", "B");
			Node a = g.getNode("A");
			assertEquals(1, a.getLoopCount());
			assertEquals(2, a.getDegree());
			assertEquals(a.edges().count(), a.getDegree());
			assertEquals(3, a.getDegree() + a.getLoopCount());
			assertEquals(0, g.getNode("B").getLoopCount());
		}
	}

	@Test
	public void directedLoop() {
		for (Supplier<Graph> s : graphs()) {
			Graph g = s.get();
			g.addEdge("AA", "A", "A", true);
			g.addEdge("AB", "A", "B", true);
			Node a = g.getNode("A");
			assertEquals(1, a.getLoopCount());
			assertEquals(1, a.getInDegree());
			assertEquals(2, a.getOutDegree());
			assertEquals(a.getInDegree() + a.getOutDegree(), a.getDegree() + a.getLoopCount());
		}
	}

	@Test
	public void severalLoopsInMultiGraph() {
		Graph g = auto(new MultiGraph("m"));
		g.addEdge("AA1", "A", "A");
		g.addEdge("AA2", "A", "A", true);
		Node a = g.getNode("A");
		assertEquals(2, a.getLoopCount());
		assertEquals(2, a.getDegree());
		assertEquals(4, a.getDegree() + a.getLoopCount());
	}

	@Test
	public void loopRemoved() {
		for (Supplier<Graph> s : graphs()) {
			Graph g = s.get();
			g.addEdge("AA", "A", "A");
			g.removeEdge("AA");
			assertEquals(0, g.getNode("A").getLoopCount());
		}
	}

	@Test
	public void handshakeLemma() {
		for (Supplier<Graph> s : graphs()) {
			Graph g = s.get();
			g.addEdge("AA", "A", "A");
			g.addEdge("BB", "B", "B", true);
			g.addEdge("AB", "A", "B");
			g.addEdge("BC", "B", "C", true);
			g.addEdge("CD", "C", "D");
			long sum = g.nodes().mapToLong(n -> n.getDegree() + n.getLoopCount()).sum();
			assertEquals(2L * g.getEdgeCount(), sum);
		}
	}
}
