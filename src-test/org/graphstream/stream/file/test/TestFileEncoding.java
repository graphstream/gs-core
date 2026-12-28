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

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.stream.file.FileSink;
import org.graphstream.stream.file.FileSinkDGS;
import org.graphstream.stream.file.FileSinkDOT;
import org.graphstream.stream.file.FileSinkGEXF;
import org.graphstream.stream.file.FileSinkGEXF2;
import org.graphstream.stream.file.FileSinkGML;
import org.graphstream.stream.file.FileSinkGraphML;
import org.graphstream.stream.file.FileSource;
import org.graphstream.stream.file.FileSourceDGS;
import org.graphstream.stream.file.FileSourceDOT;
import org.graphstream.stream.file.FileSourceEdge;
import org.graphstream.stream.file.FileSourceGML;
import org.graphstream.stream.file.FileSourceGraphML;
import org.junit.Test;

/**
 * Files are always read and written in UTF-8, whatever the default charset of
 * the JVM. The checks run in a child JVM started with
 * {@code -Dfile.encoding=ISO-8859-1}, so that they do not depend on the
 * platform the tests run on.
 */
public class TestFileEncoding {

	/** Non-ASCII, including a character outside ISO-8859-1. */
	static final String ID = "café_漢";
	/** Latin-1 only: the JavaCC parsers of 2.0 do not read chars above 0xFF. */
	static final String LATIN = "café";

	@Test(timeout = 60000)
	public void testUtf8WithNonUtf8DefaultCharset() throws Exception {
		String java = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
		ProcessBuilder pb = new ProcessBuilder(java, "-Dfile.encoding=ISO-8859-1", "-cp",
				System.getProperty("java.class.path"), Child.class.getName());
		pb.redirectErrorStream(true);
		Process p = pb.start();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (InputStream in = p.getInputStream()) {
			in.transferTo(out);
		}
		p.waitFor(50, TimeUnit.SECONDS);
		String log = out.toString(StandardCharsets.UTF_8);
		assertEquals("child JVM output:\n" + log, 0, p.exitValue());
	}

	public static class Child {
		static final List<String> failures = new ArrayList<>();

		public static void main(String[] args) throws Exception {
			if (!"ISO-8859-1".equals(java.nio.charset.Charset.defaultCharset().name()))
				fail("default charset is " + java.nio.charset.Charset.defaultCharset());

			File dir = Files.createTempDirectory("gs-encoding").toFile();

			// Sources: UTF-8 files must be decoded as UTF-8.
			read(new FileSourceDGS(), dir, "g.dgs", "DGS004\nnull 0 0\nan \"" + ID + "\"\n", ID);
			read(new FileSourceEdge(), dir, "g.edge", ID + " b\n", ID);
			read(new FileSourceGraphML(), dir, "g.graphml",
					"<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<graphml><graph edgedefault=\"undirected\">"
							+ "<node id=\"" + ID + "\"/></graph></graphml>\n",
					ID);
			read(new FileSourceDOT(), dir, "g.dot", "graph { \"" + LATIN + "\"; }\n", LATIN);
			read(new FileSourceGML(), dir, "g.gml", "graph [ node [ id \"" + LATIN + "\" ] ]\n", LATIN);

			// Sinks: written files must be UTF-8, to a file name and to a stream.
			write(new FileSinkDGS(), dir, "o.dgs");
			write(new FileSinkDOT(), dir, "o.dot");
			write(new FileSinkGML(), dir, "o.gml");
			write(new FileSinkGraphML(), dir, "o.graphml");
			write(new FileSinkGEXF(), dir, "o.gexf");
			write(new FileSinkGEXF2(), dir, "o2.gexf");

			for (String f : failures)
				System.out.println("FAIL " + f);
			System.exit(failures.isEmpty() ? 0 : 1);
		}

		static void read(FileSource src, File dir, String name, String content, String expectedId) {
			try {
				File f = new File(dir, name);
				Files.write(f.toPath(), content.getBytes(StandardCharsets.UTF_8));
				Graph g = new DefaultGraph("g");
				src.addSink(g);
				src.readAll(f.getPath());
				if (g.getNode(expectedId) == null)
					fail(src.getClass().getSimpleName() + ": node " + expectedId + " not found, got "
							+ g.nodes().map(n -> n.getId()).reduce((a, b) -> a + ", " + b).orElse("none"));
			} catch (Exception e) {
				fail(src.getClass().getSimpleName() + ": " + e);
			}
		}

		static void write(FileSink sink, File dir, String name) {
			try {
				Graph g = new DefaultGraph("g");
				g.addNode(ID);

				File f = new File(dir, name);
				sink.writeAll(g, f.getPath());
				check(sink, "file", Files.readAllBytes(f.toPath()));

				ByteArrayOutputStream bytes = new ByteArrayOutputStream();
				sink.writeAll(g, bytes);
				check(sink, "stream", bytes.toByteArray());
			} catch (Exception e) {
				fail(sink.getClass().getSimpleName() + ": " + e);
			}
		}

		static void check(FileSink sink, String target, byte[] bytes) {
			if (!new String(bytes, StandardCharsets.UTF_8).contains(ID))
				fail(sink.getClass().getSimpleName() + " (" + target + "): " + ID + " not written in UTF-8");
		}

		static void fail(String msg) {
			failures.add(msg);
		}
	}
}
