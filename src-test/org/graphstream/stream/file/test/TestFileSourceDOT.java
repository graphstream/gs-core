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

/**
 * @since 2011-05-11
 * 
 * @author Guilhelm Savin <guilhelm.savin@graphstream-project.org>
 * @author Hicham Brahimi <hicham.brahimi@graphstream-project.org>
 */
package org.graphstream.stream.file.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.io.StringReader;

import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.stream.file.FileSourceDOT;
import org.junit.Before;
import org.junit.Test;

public class TestFileSourceDOT extends TestFileSourceBase {
	// Before

	@Before
	public void setUp() {
		graph = new MultiGraph("g1");
		input = new FileSourceDOT();
	}

	public static void main(String args[]) {
		TestFileSourceDOT fid = new TestFileSourceDOT();

		fid.setUp();
		fid.test_Access_ReadAll_URL();
	}

	// Test

	@Override
	public String anUndirectedTriangle() {
		return TEST1_TRIANGLE;
	}

	protected static String TEST1_TRIANGLE = "graph test1 {\n" + "    graph [ id=\"test1\" ];\n"
			+ "    A -- B [ id=AB ];\n" + "    B -- C [ id=BC ];\n" + "    C -- A [ id=CA ];\n" + "}\n";

	@Override
	public String aDirectedTriangle() {
		return TEST2_DIRECTED_TRIANGLE;
	}

	protected static String TEST2_DIRECTED_TRIANGLE = "graph test2 {\n" + "    graph [ id=\"test2\" ];\n"
			+ "    A -> B [ id=AB ];\n" + "    B -- C [ id=BC ];\n" + "    A -> C [ id=CA ];\n" + "}\n";

	@Override
	public String basicAttributes() {
		return TEST3_ATTRIBUTES;
	}

	protected static String TEST3_ATTRIBUTES = "graph test3 {\n" + "    graph [ id=\"test3\" ];\n"
			+ "    A [ a=1, b=truc, c=true ];\n" + "    B [ aa=\"1,2,3,4\", bb=\"foo\", cc=bar ];\n"
			+ "    C [ aaa=1.234 ];\n" + "" + "    A -- B [ id=AB ];\n" + "    B -- C [ id=BC ];\n"
			+ "    C -- A [ id=CA ];\n" + "}\n";

	/** Non-ASCII characters in quoted strings (issue #242). */
	@Test
	public void testUnicodeInStrings() throws IOException {
		input.addSink(graph);
		input.readAll(new StringReader("graph {\n"
				+ "\"0\" [\"name\"=\"L\",\"ObjValue\"=\"\u041f\u043e\u043a\u0430 \u043d\u0435\u0438\u0437\u0432\u0435\u0441\u0442\u043d\u043e\"];\n"
				+ "\"1\" [\"ObjValue\"=\"\u6f22\u5b57 \u00e9t\u00e9 \u2713\"];\n"
				+ "\"0\" -- \"1\" [\"type\"=\"\u0442\u0440\u0430\"];\n" + "}\n"));
		input.removeSink(graph);

		assertEquals("\u041f\u043e\u043a\u0430 \u043d\u0435\u0438\u0437\u0432\u0435\u0441\u0442\u043d\u043e",
				graph.getNode("0").getAttribute("ObjValue"));
		assertEquals("\u6f22\u5b57 \u00e9t\u00e9 \u2713", graph.getNode("1").getAttribute("ObjValue"));
		assertEquals(1, graph.getEdgeCount());
		assertEquals("\u0442\u0440\u0430", graph.getEdge(0).getAttribute("type"));
	}

	/** DOT allows any non-ASCII character in unquoted identifiers. */
	@Test
	public void testUnicodeInIdentifiers() throws IOException {
		input.addSink(graph);
		input.readAll(new StringReader("graph {\n"
				+ "\u0423\u0437\u0435\u043b1 -- caf\u00e9 [ \u0432\u0435\u0441=2 ];\n"
				+ "caf\u00e9 -- \u6771\u4eac;\n" + "}\n"));
		input.removeSink(graph);

		assertNotNull(graph.getNode("\u0423\u0437\u0435\u043b1"));
		assertNotNull(graph.getNode("caf\u00e9"));
		assertNotNull(graph.getNode("\u6771\u4eac"));
		assertEquals(2, graph.getEdgeCount());
		assertEquals(2.0, ((Number) graph.getEdge(0).getAttribute("\u0432\u0435\u0441")).doubleValue(), 0);
	}

	/** Ports are allowed in edge statements, as in node statements (#327). */
	@Test
	public void testPortsInEdgeStatements() throws IOException {
		input.addSink(graph);
		input.readAll(new StringReader("digraph g {\n" //
				+ "1:s [label=\"1\", x=0, y=5];\n" // port in a node statement
				+ "2 [label=\"2\", x=0, y=4];\n" //
				+ "1:s -> 2:n;\n" // compass points
				+ "2:p1 -> 3:p2 [weight=3];\n" // named ports
				+ "3 -> 4:e -> 5;\n" // chain
				+ "}\n"));
		input.removeSink(graph);

		assertEquals(5, graph.getNodeCount());
		assertEquals(4, graph.getEdgeCount());
		assertNotNull(graph.getEdge("(1;2)"));
		assertNotNull(graph.getEdge("(2;3)"));
		assertNotNull(graph.getEdge("(3;4)"));
		assertNotNull(graph.getEdge("(4;5)"));
		assertEquals(3.0, ((Number) graph.getEdge("(2;3)").getAttribute("weight")).doubleValue(), 0);
		assertEquals("1", graph.getNode("1").getAttribute("label"));
	}

	/**
	 * An edge that appears twice gets a new id, and the rest of the file is still
	 * read. The second edge raised IdAlreadyInUseException in the graph, and all
	 * the following events were lost.
	 */
	@Test
	public void testDuplicateEdges() throws IOException {
		input.addSink(graph);
		input.readAll(new StringReader("digraph g {\n" //
				+ "a -> b;\n" //
				+ "a -> b [weight=2];\n" //
				+ "b -> c;\n" //
				+ "a -> b [weight=3];\n" //
				+ "}\n"));
		input.removeSink(graph);

		assertEquals(3, graph.getNodeCount());
		assertEquals(4, graph.getEdgeCount());
		assertNotNull(graph.getEdge("(a;b)"));
		assertNotNull(graph.getEdge("(b;c)"));
		assertEquals(2.0, ((Number) graph.getEdge("(a;b)'").getAttribute("weight")).doubleValue(), 0);
		assertEquals(3.0, ((Number) graph.getEdge("(a;b)''").getAttribute("weight")).doubleValue(), 0);
	}

	/**
	 * A port can have a compass point (node:port:compass). Compass points were
	 * lexed as words and rejected after a port name.
	 */
	@Test
	public void testPortWithCompassPoint() throws IOException {
		input.addSink(graph);
		input.readAll(new StringReader("digraph g {\n" //
				+ "1:p:sw [label=\"one\"];\n" // node statement
				+ "1:p:sw -> 2:q:n;\n" // edge statement
				+ "2:_ -> 3:ne;\n" // compass point alone
				+ "s -> e;\n" // nodes named like compass points
				+ "}\n"));
		input.removeSink(graph);

		assertEquals(5, graph.getNodeCount());
		assertEquals(3, graph.getEdgeCount());
		assertEquals("one", graph.getNode("1").getAttribute("label"));
		assertNotNull(graph.getEdge("(1;2)"));
		assertNotNull(graph.getEdge("(2;3)"));
		assertNotNull(graph.getEdge("(s;e)"));
	}

	/** A word that is not a compass point is rejected after a port name. */
	@Test(expected = IOException.class)
	public void testInvalidCompassPoint() throws IOException {
		input.addSink(graph);
		input.readAll(new StringReader("digraph g { 1:p:north -> 2; }"));
	}

	@Override
	public String anUndirectedTriangleFileName() {
		return "src-test/org/graphstream/stream/file/test/data/undirectedTriangle.dot";
	}

	@Override
	public String anUndirectedTriangleHttpURL() {
		return "http://graphstream-project.org/media/data/undirectedTriangle.dot";
	}
}