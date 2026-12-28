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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.stream.file.FileSinkSVG;
import org.graphstream.stream.file.FileSinkUnstyledSVG;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * SVG export (issue #378).
 */
public class TestFileSinkSVG {

	/** A 2x1 rectangle A(0,0) B(2,0) C(2,1) D(0,1), CD directed. */
	private static Graph rectangle() {
		Graph g = new SingleGraph("g");
		String[] ids = { "A", "B", "C", "D" };
		double[][] xy = { { 0, 0 }, { 2, 0 }, { 2, 1 }, { 0, 1 } };
		for (int i = 0; i < 4; i++) {
			Node n = g.addNode(ids[i]);
			n.setAttribute("xy", xy[i][0], xy[i][1]);
			n.setAttribute("ui.label", "label-" + ids[i]);
		}
		g.addEdge("AB", "A", "B").setAttribute("ui.label", "edge-AB");
		g.addEdge("BC", "B", "C");
		g.addEdge("CD", "C", "D", true);
		g.addEdge("DA", "D", "A");
		return g;
	}

	private static String styled(Graph g) throws Exception {
		StringWriter w = new StringWriter();
		new FileSinkSVG().writeAll(g, w);
		return w.toString();
	}

	private static Document parse(String svg) throws Exception {
		DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
		f.setNamespaceAware(true);
		return f.newDocumentBuilder().parse(new ByteArrayInputStream(svg.getBytes(StandardCharsets.UTF_8)));
	}

	/** Center of each node, from the translate() of its path. */
	private static Map<String, double[]> nodeCenters(Document doc) {
		Map<String, double[]> centers = new HashMap<>();
		Pattern translate = Pattern.compile("translate\\(([-0-9.eE]+),([-0-9.eE]+)\\)");
		NodeList paths = doc.getElementsByTagNameNS("*", "path");
		for (int i = 0; i < paths.getLength(); i++) {
			Element p = (Element) paths.item(i);
			Element group = (Element) p.getParentNode();
			if (group.getAttribute("id").startsWith("node-")) {
				Matcher m = translate.matcher(p.getAttribute("transform"));
				assertTrue(m.find());
				centers.put(group.getAttribute("id").substring(5),
						new double[] { Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2)) });
			}
		}
		return centers;
	}

	/** In SVG y goes down: a node with a greater y in the graph is drawn higher. */
	@Test
	public void testYAxisPointsUp() throws Exception {
		Map<String, double[]> c = nodeCenters(parse(styled(rectangle())));
		assertTrue("B right of A", c.get("B")[0] > c.get("A")[0]);
		assertTrue("D above A", c.get("D")[1] < c.get("A")[1]);
		assertTrue("C above B", c.get("C")[1] < c.get("B")[1]);
	}

	/** The same scale is used on both axes. */
	@Test
	public void testAspectRatioIsKept() throws Exception {
		Map<String, double[]> c = nodeCenters(parse(styled(rectangle())));
		double width = c.get("B")[0] - c.get("A")[0];
		double height = c.get("A")[1] - c.get("D")[1];
		assertEquals(2.0, width / height, 1e-6);
	}

	/** Negative coordinates and a single node stay inside the 1000x1000 view box. */
	@Test
	public void testNegativeCoordinatesAndSingleNode() throws Exception {
		Graph g = new SingleGraph("g");
		g.addNode("P").setAttribute("xy", -3, -1);
		g.addNode("Q").setAttribute("xy", -1, -2);
		for (double[] p : nodeCenters(parse(styled(g))).values()) {
			assertTrue(p[0] >= 0 && p[0] <= 1000);
			assertTrue(p[1] >= 0 && p[1] <= 1000);
		}

		Graph single = new SingleGraph("single");
		single.addNode("S").setAttribute("xy", 5, 5);
		String svg = styled(single);
		assertFalse(svg.contains("NaN"));
		assertFalse(svg.contains("Infinity"));
		double[] s = nodeCenters(parse(svg)).get("S");
		assertEquals(500, s[0], 1e-6);
		assertEquals(500, s[1], 1e-6);
	}

	/** ui.label is exported; an edge label is placed at the middle of the edge. */
	@Test
	public void testLabels() throws Exception {
		Document doc = parse(styled(rectangle()));
		Map<String, double[]> c = nodeCenters(doc);
		Map<String, Element> texts = new HashMap<>();
		NodeList list = doc.getElementsByTagNameNS("*", "text");
		for (int i = 0; i < list.getLength(); i++)
			texts.put(list.item(i).getTextContent().trim(), (Element) list.item(i));

		for (String id : new String[] { "A", "B", "C", "D" })
			assertTrue("label of " + id, texts.containsKey("label-" + id));

		Element ab = texts.get("edge-AB");
		assertTrue("edge label", ab != null);
		double x = Double.parseDouble(ab.getAttribute("x"));
		assertEquals((c.get("A")[0] + c.get("B")[0]) / 2, x, 1e-6);
	}

	/** No debug output on the standard output. */
	@Test
	public void testNothingPrinted() throws Exception {
		PrintStream stdout = System.out;
		ByteArrayOutputStream captured = new ByteArrayOutputStream();
		System.setOut(new PrintStream(captured, true, "UTF-8"));
		try {
			Graph g = rectangle();
			g.setAttribute("ui.stylesheet", "edge { arrow-shape: arrow; } edge.c { shape: cubic-curve; }");
			g.getEdge("BC").setAttribute("ui.class", "c");
			styled(g);
		} finally {
			System.setOut(stdout);
		}
		assertEquals("", captured.toString("UTF-8"));
	}

	/**
	 * The unstyled SVG is a complete, valid SVG document, whatever the default
	 * locale (decimal commas made it invalid).
	 */
	@Test
	public void testUnstyledIsValidSVG() throws Exception {
		Locale locale = Locale.getDefault();
		Locale.setDefault(Locale.FRANCE);
		String svg;
		try {
			StringWriter w = new StringWriter();
			new FileSinkUnstyledSVG().writeAll(rectangle(), w);
			svg = w.toString();
		} finally {
			Locale.setDefault(locale);
		}

		Document doc = parse(svg);
		Element root = doc.getDocumentElement();
		assertEquals("svg", root.getLocalName());
		assertEquals("http://www.w3.org/2000/svg", root.getNamespaceURI());
		assertEquals(4, doc.getElementsByTagNameNS("http://www.w3.org/2000/svg", "circle").getLength());
		assertEquals(4, doc.getElementsByTagNameNS("http://www.w3.org/2000/svg", "line").getLength());
		assertFalse("decimal comma", svg.matches("(?s).*\"-?[0-9]+,[0-9]+\".*"));
	}

	private static String unstyled(Graph g) throws Exception {
		StringWriter w = new StringWriter();
		new FileSinkUnstyledSVG().writeAll(g, w);
		return w.toString();
	}

	/** Center of each node of an unstyled SVG, from its circle. */
	private static Map<String, double[]> circleCenters(Document doc) {
		Map<String, double[]> centers = new HashMap<>();
		NodeList circles = doc.getElementsByTagNameNS("*", "circle");
		for (int i = 0; i < circles.getLength(); i++) {
			Element c = (Element) circles.item(i);
			centers.put(((Element) c.getParentNode()).getAttribute("id"), new double[] {
					Double.parseDouble(c.getAttribute("cx")), Double.parseDouble(c.getAttribute("cy")) });
		}
		return centers;
	}

	/**
	 * The unstyled SVG is scaled into its 1000x1000 view box, with the same scale
	 * on both axes and the y axis pointing up.
	 */
	@Test
	public void testUnstyledIsScaled() throws Exception {
		Document doc = parse(unstyled(rectangle()));
		assertEquals("0 0 1000 1000", doc.getDocumentElement().getAttribute("viewBox"));

		Map<String, double[]> c = circleCenters(doc);
		for (double[] p : c.values()) {
			assertTrue(p[0] >= 0 && p[0] <= 1000);
			assertTrue(p[1] >= 0 && p[1] <= 1000);
		}

		double width = c.get("B")[0] - c.get("A")[0];
		double height = c.get("A")[1] - c.get("D")[1];
		assertTrue("graph scaled up, width " + width, width > 500);
		assertEquals(2.0, width / height, 1e-6);
		assertTrue("D above A", c.get("D")[1] < c.get("A")[1]);
	}

	/** A single node is drawn at the center of the view box. */
	@Test
	public void testUnstyledSingleNode() throws Exception {
		Graph single = new SingleGraph("single");
		single.addNode("S").setAttribute("xy", 5, 5);
		String svg = unstyled(single);
		assertFalse(svg.contains("NaN"));
		assertFalse(svg.contains("Infinity"));
		double[] s = circleCenters(parse(svg)).get("S");
		assertEquals(500, s[0], 1e-6);
		assertEquals(500, s[1], 1e-6);
	}

	/**
	 * When the sink listens to a dynamic graph, edges are drawn with the final
	 * node positions, and removed edges are not drawn.
	 */
	@Test
	public void testUnstyledDynamicGraph() throws Exception {
		Graph g = new SingleGraph("g");
		FileSinkUnstyledSVG sink = new FileSinkUnstyledSVG();
		StringWriter w = new StringWriter();
		sink.begin(w);
		g.addSink(sink);

		g.addNode("A");
		g.addNode("B");
		g.addNode("C");
		g.addEdge("AB", "A", "B");
		g.addEdge("BC", "B", "C");
		g.getNode("A").setAttribute("xy", 0, 0);
		g.getNode("B").setAttribute("xy", 3, 1);
		g.getNode("C").setAttribute("xy", 1, 2);
		g.removeEdge("BC");

		sink.end();

		Document doc = parse(w.toString());
		Map<String, double[]> c = circleCenters(doc);
		NodeList lines = doc.getElementsByTagNameNS("*", "line");
		assertEquals(1, lines.getLength());
		Element ab = (Element) lines.item(0);
		assertEquals(c.get("A")[0], Double.parseDouble(ab.getAttribute("x1")), 1e-3);
		assertEquals(c.get("A")[1], Double.parseDouble(ab.getAttribute("y1")), 1e-3);
		assertEquals(c.get("B")[0], Double.parseDouble(ab.getAttribute("x2")), 1e-3);
		assertEquals(c.get("B")[1], Double.parseDouble(ab.getAttribute("y2")), 1e-3);
	}
}
