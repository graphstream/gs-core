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
package org.graphstream.ui.graphicGraph.test;

import static org.junit.Assert.assertEquals;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.graphicGraph.GraphicNode;
import org.junit.Test;

/**
 * A change of "xy" or "xyz" moves the graphic node, even when the node already
 * has the other attribute (gs-ui-swing#20: once a node had been dragged with
 * the mouse, which sets "xyz", later changes of "xy" were ignored).
 */
public class TestGraphicNodePosition {

	private static void assertPosition(GraphicNode n, double x, double y, double z) {
		assertEquals("x", x, n.getX(), 1e-9);
		assertEquals("y", y, n.getY(), 1e-9);
		assertEquals("z", z, n.getZ(), 1e-9);
	}

	@Test
	public void testXyAfterMove() {
		GraphicGraph gg = new GraphicGraph("g");
		GraphicNode n = (GraphicNode) gg.addNode("u");
		n.setAttribute("xy", 1, 2);
		assertPosition(n, 1, 2, 0);

		n.move(0.5, 0.5, 0); // what the mouse manager does; sets "xyz"
		assertPosition(n, 0.5, 0.5, 0);

		n.setAttribute("xy", -1, -3);
		assertPosition(n, -1, -3, 0);
	}

	@Test
	public void testXyKeepsZ() {
		GraphicGraph gg = new GraphicGraph("g");
		GraphicNode n = (GraphicNode) gg.addNode("u");
		n.setAttribute("xyz", 1, 2, 3);
		n.setAttribute("xy", 4, 5);
		assertPosition(n, 4, 5, 3);

		n.setAttribute("xyz", 6, 7, 8);
		assertPosition(n, 6, 7, 8);
	}

	/** The scenario of the issue: a graph synchronized with its graphic graph. */
	@Test
	public void testGraphXyAfterDragInGraphicGraph() {
		Graph g = new MultiGraph("g");
		GraphicGraph gg = new GraphicGraph("gg");
		g.addSink(gg);
		gg.addSink(g); // what the viewer pipe does

		g.addNode("u").setAttribute("xy", 1, 2);
		GraphicNode n = (GraphicNode) gg.getNode("u");

		n.move(0.5, 0.5, 0); // dragged with the mouse
		assertPosition(n, 0.5, 0.5, 0);

		g.getNode("u").setAttribute("xy", 3, 4);
		assertPosition(n, 3, 4, 0);
	}
}
