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
package org.graphstream.stream.file.test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.LinkedList;

import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.stream.file.FileSinkDGS;
import org.graphstream.stream.file.FileSourceDGS;
import org.junit.Test;

/**
 * Collections in attributes are written as DGS arrays and read back as arrays
 * (issue #215). They were written with their toString() and read back as a
 * String.
 */
public class TestDGSCollections {

	private static Node read(String dgs) throws IOException {
		Graph read = new SingleGraph("read");
		FileSourceDGS source = new FileSourceDGS();
		source.addSink(read);
		source.readAll(new StringReader(dgs));
		return read.getNode("n");
	}

	private static void fill(Graph g) {
		Node n = g.addNode("n");
		n.setAttribute("one", new LinkedList<>(Arrays.asList("x")));
		n.setAttribute("list", new ArrayList<>(Arrays.asList("x", "y")));
		n.setAttribute("set", new LinkedHashSet<>(Arrays.asList(1, 2, 3)));
		n.setAttribute("nested", (Object) new Object[] { Arrays.asList("a", "b"), "c" });
		n.setAttribute("empty", new ArrayList<String>());
	}

	private static void check(Node n) {
		assertArrayEquals(new Object[] { "x" }, (Object[]) n.getAttribute("one"));
		assertArrayEquals(new Object[] { "x", "y" }, (Object[]) n.getAttribute("list"));

		Object[] set = (Object[]) n.getAttribute("set");
		assertEquals(3, set.length);
		assertEquals(1, ((Number) set[0]).intValue());
		assertEquals(3, ((Number) set[2]).intValue());

		Object[] nested = (Object[]) n.getAttribute("nested");
		assertArrayEquals(new Object[] { "a", "b" }, (Object[]) nested[0]);
		assertEquals("c", nested[1]);

		assertTrue(n.getAttribute("empty") instanceof Object[]);
	}

	@Test
	public void writeAll() throws IOException {
		Graph g = new SingleGraph("g");
		fill(g);
		StringWriter w = new StringWriter();
		new FileSinkDGS().writeAll(g, w);
		check(read(w.toString()));
	}

	@Test
	public void events() throws IOException {
		Graph g = new SingleGraph("g");
		StringWriter w = new StringWriter();
		FileSinkDGS sink = new FileSinkDGS();
		sink.begin(w);
		g.addSink(sink);
		fill(g);
		sink.end();
		check(read(w.toString()));
	}
}
