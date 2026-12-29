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
package org.graphstream.ui.view.camera.test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.graphstream.ui.geom.Point3;
import org.graphstream.ui.graphicGraph.GraphicEdge;
import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.view.camera.DefaultCamera2D;
import org.junit.Before;
import org.junit.Test;

/**
 * An edge whose two nodes are out of the view must still be drawn if it
 * crosses the view, for example when zooming in (issue #216).
 */
public class TestEdgeVisibility {

	/**
	 * 1 graph unit = 100 pixels. Like the backends of the viewers, transform(Point3)
	 * changes the given point.
	 */
	static class InPlaceScaleBackend extends TestEdgePicking.ScaleBackend {
		@Override
		public Point3 transform(Point3 p) {
			p.set(p.x * 100, p.y * 100, p.z * 100);
			return p;
		}

		@Override
		public Point3 inverseTransform(Point3 p) {
			p.set(p.x / 100, p.y / 100, p.z / 100);
			return p;
		}
	}

	private GraphicGraph graph;
	private DefaultCamera2D camera;

	@Before
	public void setUp() {
		graph = new GraphicGraph("g");
		camera = new DefaultCamera2D(graph);
		// 1 graph unit = 100 pixels; the view shows [0, 8] x [0, 6].
		camera.setBackend(new InPlaceScaleBackend());
		camera.setViewport(0, 0, 800, 600);
		camera.setAutoFitView(false);
	}

	private boolean visible(String id, double x0, double y0, double x1, double y1) {
		graph.addNode(id + "0").setAttribute("xy", x0, y0);
		graph.addNode(id + "1").setAttribute("xy", x1, y1);
		graph.addEdge(id, id + "0", id + "1");
		camera.checkVisibility(graph);
		return camera.isVisible((GraphicEdge) graph.getEdge(id));
	}

	@Test
	public void edgeWithOneNodeInTheView() {
		assertTrue(visible("e", 4, 3, 20, 3));
	}

	@Test
	public void edgeCrossingTheViewHorizontally() {
		assertTrue(visible("e", -2, 3, 10, 3));
	}

	@Test
	public void edgeCrossingTheViewDiagonally() {
		assertTrue(visible("e", -1, -1, 9, 7));
	}

	@Test
	public void edgeCrossingACornerOfTheView() {
		// from (-1, 5) to (1, 6.5): enters the view near its corner (0, 6)
		assertTrue(visible("e", -1, 5, 1, 6.5));
	}

	@Test
	public void edgeOutsideTheView() {
		assertFalse(visible("e", -3, -1, -1, 10));
		assertFalse(visible("f", 10, -2, 12, 8));
	}

	@Test
	public void edgePassingNextToACorner() {
		// from (-2, 5) to (2, 9): passes 1 unit above the corner (0, 6)
		assertFalse(visible("e", -2, 5, 2, 9));
	}

	@Test
	public void edgeWithHiddenNodesStaysHidden() {
		graph.addNode("a").setAttribute("xy", -2, 3);
		graph.addNode("b").setAttribute("xy", 10, 3);
		graph.addEdge("ab", "a", "b");
		graph.getNode("a").setAttribute("ui.hide");
		graph.getNode("b").setAttribute("ui.hide");
		camera.checkVisibility(graph);
		assertFalse(camera.isVisible((GraphicEdge) graph.getEdge("ab")));
	}
}
