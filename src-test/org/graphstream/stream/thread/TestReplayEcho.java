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
package org.graphstream.stream.thread;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.stream.Replayable;
import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.junit.Test;

/**
 * When a graph is replayed into a pipe, the replayed events must not be
 * applied again to that graph if they come back to it, for example through a
 * viewer pipe created before the viewer has received the replay.
 */
public class TestReplayEcho {

	private static Graph userGraph() {
		Graph g = new SingleGraph("g");
		g.setAttribute("ui.title", "test");
		g.addNode("A").setAttribute("label", "a");
		g.addNode("B");
		g.addEdge("AB", "A", "B").setAttribute("weight", 1);
		return g;
	}

	/**
	 * Same chain as a viewer in GRAPH_IN_ANOTHER_THREAD mode: the user graph is
	 * replayed to a graphic graph through a thread proxy pipe, and a viewer pipe
	 * sends the events of the graphic graph back to the user graph.
	 */
	@Test
	public void replayComingBackIsIgnored() {
		Graph g = userGraph();
		GraphicGraph gg = new GraphicGraph("gg");

		ThreadProxyPipe toViewer = new ThreadProxyPipe();
		toViewer.init(g, true);
		toViewer.addSink(gg);

		// The viewer pipe exists before the graphic graph received the replay.
		ThreadProxyPipe fromViewer = new ThreadProxyPipe();
		fromViewer.init(gg, false);
		fromViewer.addSink(g);

		toViewer.pump();
		assertEquals(2, gg.getNodeCount());
		assertEquals(1, gg.getEdgeCount());

		fromViewer.pump(); // threw IdAlreadyInUseException

		assertEquals(2, g.getNodeCount());
		assertEquals(1, g.getEdgeCount());
		assertEquals("a", g.getNode("A").getAttribute("label"));
	}

	/** Events that really come from the viewer still reach the user graph. */
	@Test
	public void viewerEventsStillReachTheGraph() {
		Graph g = userGraph();
		GraphicGraph gg = new GraphicGraph("gg");

		ThreadProxyPipe toViewer = new ThreadProxyPipe();
		toViewer.init(g, true);
		toViewer.addSink(gg);

		ThreadProxyPipe fromViewer = new ThreadProxyPipe();
		fromViewer.init(gg, false);
		fromViewer.addSink(g);

		toViewer.pump();
		fromViewer.pump();

		gg.getNode("A").setAttribute("ui.clicked");
		gg.addNode("C");
		fromViewer.pump();

		assertEquals(true, g.getNode("A").hasAttribute("ui.clicked"));
		assertEquals(3, g.getNodeCount());
	}

	/** A replay of a graph into another graph is still applied there. */
	@Test
	public void replayIntoAnotherGraph() {
		Graph g = userGraph();
		Graph copy = new MultiGraph("copy");

		Replayable.Controller rc = ((Replayable) g).getReplayController();
		rc.addSink(copy);
		rc.replay();

		assertEquals(2, copy.getNodeCount());
		assertEquals(1, copy.getEdgeCount());
		assertEquals("test", copy.getAttribute("ui.title"));
		assertFalse(copy.getNode("B").hasAttribute("label"));
	}
}
