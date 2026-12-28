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
package org.graphstream.ui.view.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.stream.ProxyPipe;
import org.graphstream.stream.Source;
import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.layout.springbox.implementations.SpringBox;
import org.graphstream.ui.view.GraphRenderer;
import org.graphstream.ui.view.Viewer;
import org.graphstream.ui.view.ViewerPipe;
import org.junit.Test;

/**
 * Enabling the automatic layout replays the graph to the layout only, not to
 * the other sinks of the graphic graph (#209: with a ViewerPipe connected back
 * to the user's graph, the replayed nodes were added again to this graph,
 * hence an IdAlreadyInUseException).
 */
public class TestViewerAutoLayout {

	/** A viewer without any view, the graph being in the same thread. */
	static class TestViewer extends Viewer {
		TestViewer(Graph source) {
			init(new GraphicGraph("gg"), null, source);
		}

		@Override
		public String getDefaultID() {
			return "test";
		}

		@Override
		public void init(GraphicGraph graph, ProxyPipe ppipe, Source source) {
			this.graph = graph;
			replayGraph((Graph) source);
			source.addSink(graph);
		}

		@Override
		public void close() {
			disableAutoLayout();
		}

		@Override
		public GraphRenderer<?, ?> newDefaultGraphRenderer() {
			return null;
		}

		/** What the viewer timer does: retrieve the positions computed by the layout. */
		void pumpLayout() {
			if (layoutPipeIn != null)
				layoutPipeIn.pump();
		}
	}

	private static Graph path() {
		Graph g = new SingleGraph("g");
		for (int i = 0; i < 5; i++)
			g.addNode("n" + i);
		for (int i = 0; i < 4; i++)
			g.addEdge("e" + i, "n" + i, "n" + (i + 1));
		return g;
	}

	/** Wait until the layout has given a position to every node of the graphic graph. */
	private static boolean allPositioned(TestViewer viewer) throws InterruptedException {
		long end = System.currentTimeMillis() + 10000;
		while (System.currentTimeMillis() < end) {
			viewer.pumpLayout();
			if (viewer.getGraphicGraph().nodes().allMatch(n -> n.hasAttribute("xyz")))
				return true;
			Thread.sleep(10);
		}
		return false;
	}

	/** A viewer pipe connected before the layout is enabled. */
	@Test(timeout = 20000)
	public void testViewerPipeBeforeEnableAutoLayout() throws Exception {
		Graph g = path();
		TestViewer viewer = new TestViewer(g);
		ViewerPipe pipe = viewer.newViewerPipe();
		pipe.addSink(g);

		try {
			viewer.enableAutoLayout(new SpringBox(false));
			pipe.pump();
			assertEquals(5, g.getNodeCount());
			assertEquals(4, g.getEdgeCount());

			// The layout did receive the graph.
			assertTrue("nodes positioned by the layout", allPositioned(viewer));
		} finally {
			viewer.close();
		}
	}

	/** The scenario of #209: disable then enable again the layout. */
	@Test(timeout = 20000)
	public void testToggleAutoLayoutWithViewerPipe() throws Exception {
		Graph g = path();
		TestViewer viewer = new TestViewer(g);

		try {
			viewer.enableAutoLayout(new SpringBox(false));
			ViewerPipe pipe = viewer.newViewerPipe();
			pipe.addSink(g);
			pipe.pump();

			viewer.disableAutoLayout();
			pipe.pump();

			viewer.getGraphicGraph().nodes().forEach(n -> n.removeAttribute("xyz"));
			pipe.pump();

			viewer.enableAutoLayout(new SpringBox(false));
			pipe.pump();
			assertEquals(5, g.getNodeCount());
			assertEquals(4, g.getEdgeCount());
			assertTrue("nodes positioned by the new layout", allPositioned(viewer));
		} finally {
			viewer.close();
		}
	}
}
