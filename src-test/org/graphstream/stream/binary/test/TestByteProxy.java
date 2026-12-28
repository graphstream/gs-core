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
package org.graphstream.stream.binary.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.function.BooleanSupplier;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.stream.binary.ByteProxy;
import org.graphstream.stream.netstream.NetStreamUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Events go both ways between a {@link ByteProxy} server and a client (issue
 * #280: clients could only receive).
 */
public class TestByteProxy {

	private ByteProxy server;
	private ByteProxy client;
	private Graph serverGraph;

	@Before
	public void setUp() throws IOException {
		int port;
		try (ServerSocket s = new ServerSocket(0)) {
			port = s.getLocalPort();
		}
		InetAddress loopback = InetAddress.getLoopbackAddress();

		serverGraph = new MultiGraph("server", false, true);
		server = new ByteProxy(NetStreamUtils.getDefaultNetStreamFactory(), ByteProxy.Mode.SERVER, loopback, port);
		server.addSink(serverGraph);
		server.start();

		client = new ByteProxy(NetStreamUtils.getDefaultNetStreamFactory(), ByteProxy.Mode.CLIENT, loopback, port);
		client.start();
	}

	@After
	public void tearDown() throws InterruptedException {
		if (client != null)
			client.stop();
		if (server != null)
			server.stop();
	}

	@Test(timeout = 20000)
	public void testClientSendsToServer() throws InterruptedException {
		Graph clientGraph = new DefaultGraph("client");
		clientGraph.addSink(client);

		clientGraph.addNode("A").setAttribute("ui.label", "Mr or Ms A");
		clientGraph.addNode("B");
		clientGraph.addEdge("AB", "A", "B").setAttribute("weight", 2.5);

		waitFor(() -> {
			synchronized (serverGraph) {
				return serverGraph.getEdge("AB") != null && serverGraph.getEdge("AB").hasAttribute("weight");
			}
		});

		synchronized (serverGraph) {
			assertEquals(2, serverGraph.getNodeCount());
			assertNotNull(serverGraph.getNode("A"));
			assertEquals("Mr or Ms A", serverGraph.getNode("A").getAttribute("ui.label"));
			assertEquals(2.5, ((Number) serverGraph.getEdge("AB").getAttribute("weight")).doubleValue(), 0);
		}
	}

	@Test(timeout = 20000)
	public void testServerSendsToClient() throws InterruptedException {
		Graph clientGraph = new MultiGraph("client", false, true);
		client.addSink(clientGraph);

		// If the server has not accepted the connection yet, it replays the
		// whole graph to the client when it does.
		DefaultGraph source = new DefaultGraph("source");
		server.setReplayable(source);
		source.addSink(server);
		source.addNode("X");
		source.addNode("Y");
		source.addEdge("XY", "X", "Y");

		waitFor(() -> {
			synchronized (clientGraph) {
				return clientGraph.getEdge("XY") != null;
			}
		});
		synchronized (clientGraph) {
			assertEquals(2, clientGraph.getNodeCount());
		}
	}

	/** stop() used to wait forever for a worker blocked in select(). */
	@Test(timeout = 20000)
	public void testStopReturns() throws InterruptedException {
		client.stop();
		server.stop();
		client = null;
		server = null;
	}

	private static void waitFor(BooleanSupplier condition) throws InterruptedException {
		long end = System.currentTimeMillis() + 15000;
		while (!condition.getAsBoolean()) {
			assertTrue("event not received in time", System.currentTimeMillis() < end);
			Thread.sleep(20);
		}
	}
}
