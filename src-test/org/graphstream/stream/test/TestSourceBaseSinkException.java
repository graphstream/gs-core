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
package org.graphstream.stream.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.stream.PipeBase;
import org.graphstream.stream.SinkAdapter;
import org.junit.Test;

/**
 * A source must keep sending events after one of its sinks threw an exception.
 */
public class TestSourceBaseSinkException {

	/** Throws when the node "bad" is added. */
	static class FailingSink extends SinkAdapter {
		@Override
		public void nodeAdded(String sourceId, long timeId, String nodeId) {
			if ("bad".equals(nodeId))
				throw new IllegalStateException("sink failure");
		}
	}

	/** Records the ids of the added nodes. */
	static class RecordingSink extends SinkAdapter {
		final List<String> nodes = new ArrayList<>();

		@Override
		public void nodeAdded(String sourceId, long timeId, String nodeId) {
			nodes.add(nodeId);
		}
	}

	@Test
	public void testPipeKeepsSendingAfterSinkException() {
		PipeBase pipe = new PipeBase();
		RecordingSink recorder = new RecordingSink();
		pipe.addSink(new FailingSink());
		pipe.addSink(recorder);

		pipe.nodeAdded("src", 0, "a");

		try {
			pipe.nodeAdded("src", 1, "bad");
			fail("the sink exception should be propagated");
		} catch (IllegalStateException e) {
			// expected
		}

		pipe.nodeAdded("src", 2, "c");

		// "bad" never reached the recorder: the failing sink comes first.
		assertEquals(Arrays.asList("a", "c"), recorder.nodes);
	}

	@Test
	public void testGraphKeepsSendingAfterSinkException() {
		Graph graph = new MultiGraph("g");
		RecordingSink recorder = new RecordingSink();
		graph.addSink(new FailingSink());
		graph.addSink(recorder);

		graph.addNode("a");

		try {
			graph.addNode("bad");
			fail("the sink exception should be propagated");
		} catch (IllegalStateException e) {
			// expected
		}

		graph.addNode("c");

		assertEquals(Arrays.asList("a", "c"), recorder.nodes);
		assertEquals(3, graph.getNodeCount());
	}
}
