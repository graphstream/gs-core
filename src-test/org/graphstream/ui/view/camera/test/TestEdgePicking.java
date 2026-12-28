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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.EnumSet;

import org.graphstream.ui.geom.Point3;
import org.graphstream.ui.graphicGraph.GraphicElement;
import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.view.camera.Backend;
import org.graphstream.ui.view.camera.DefaultCamera2D;
import org.graphstream.ui.view.util.InteractiveElement;
import org.junit.Before;
import org.junit.Test;

/**
 * An edge can be picked anywhere along it, not only at its middle (issue #355,
 * graphstream/gs-ui-swing#21).
 */
public class TestEdgePicking {

	/** 1 graph unit = 100 pixels, no translation. */
	static class ScaleBackend implements Backend {
		public Point3 transform(double x, double y, double z) {
			return new Point3(x * 100, y * 100, z * 100);
		}

		public Point3 inverseTransform(double x, double y, double z) {
			return new Point3(x / 100, y / 100, z / 100);
		}

		public Point3 transform(Point3 p) {
			return transform(p.x, p.y, p.z);
		}

		public Point3 inverseTransform(Point3 p) {
			return inverseTransform(p.x, p.y, p.z);
		}

		public void pushTransform() {
		}

		public void beginTransform() {
		}

		public void setIdentity() {
		}

		public void translate(double tx, double ty, double tz) {
		}

		public void rotate(double angle, double ax, double ay, double az) {
		}

		public void scale(double sx, double sy, double sz) {
		}

		public void endTransform() {
		}

		public void popTransform() {
		}

		public void setAntialias(Boolean on) {
		}

		public void setQuality(Boolean on) {
		}
	}

	private GraphicGraph graph;
	private DefaultCamera2D camera;

	@Before
	public void setUp() {
		graph = new GraphicGraph("g");
		graph.addNode("A").setAttribute("xy", 0, 0);
		graph.addNode("B").setAttribute("xy", 4, 0);
		graph.addNode("C").setAttribute("xy", 4, 3);
		graph.addEdge("AB", "A", "B");
		graph.addEdge("BC", "B", "C");
		graph.addEdge("AC", "A", "C");
		camera = new DefaultCamera2D(graph);
		camera.setBackend(new ScaleBackend());
		camera.setViewport(0, 0, 800, 600);
	}

	private String edgeAt(double x, double y) {
		GraphicElement e = camera.findGraphicElementAt(graph, EnumSet.of(InteractiveElement.EDGE), x, y);
		return e == null ? null : e.getId();
	}

	@Test
	public void testMiddleStillWorks() {
		assertEquals("AB", edgeAt(200, 0));
		assertEquals("BC", edgeAt(400, 150));
	}

	@Test
	public void testAnywhereAlongTheEdge() {
		assertEquals("AB", edgeAt(80, 0));
		assertEquals("AB", edgeAt(330, 1));
		assertEquals("BC", edgeAt(401, 40));
		assertEquals("BC", edgeAt(399, 270));
		// AC goes from (0,0) to (400,300)
		assertEquals("AC", edgeAt(80, 60));
		assertEquals("AC", edgeAt(321, 239));
	}

	@Test
	public void testNotTooFarFromTheEdge() {
		assertNull(edgeAt(200, 20));
		assertNull(edgeAt(150, 60));
		// Beyond the end points
		assertNull(edgeAt(-30, 0));
		assertNull(edgeAt(450, 0));
	}

	/** A wide edge can be picked within its width. */
	@Test
	public void testWideEdge() {
		graph.getEdge("AB").setAttribute("ui.style", "size: 20px;");
		assertEquals("AB", edgeAt(100, 9));
		assertNull(edgeAt(100, 15));
	}
}
