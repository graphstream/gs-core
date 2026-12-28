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

/**
 * @since 2009-05-11
 * 
 * @author Yoann Pigné <yoann.pigne@graphstream-project.org>
 * @author Antoine Dutot <antoine.dutot@graphstream-project.org>
 * @author Guilhelm Savin <guilhelm.savin@graphstream-project.org>
 * @author kitskub <kitskub@gmail.com>
 * @author Hicham Brahimi <hicham.brahimi@graphstream-project.org>
 */
package org.graphstream.stream.file;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import org.graphstream.ui.geom.Point3;
import org.graphstream.ui.graphicGraph.stylesheet.Rule;
import org.graphstream.ui.graphicGraph.stylesheet.StyleSheet;

/**
 * Transforms a graph into a SVG description.
 * 
 * <p>
 * Do not confuse this with the SVG export capabilities of the graph viewer. The
 * SVG export of the viewer provides the most exact copy of what you see on
 * screen. This class is made to export only nodes and edges without styling to
 * SVG.
 * </p>
 * 
 * 
 * <p>
 * Although there is no styling, each node and edge is put in a SVG group with
 * the identifier of the corresponding element in the graph. A minimal CSS style
 * sheet is included in the generated file and it is easy to add another.
 * </p>
 */
public class FileSinkUnstyledSVG extends FileSinkBase {
	// Attribute

	/**
	 * The output.
	 */
	protected PrintWriter out;

	/**
	 * What element ?.
	 */
	protected enum What {
		NODE, EDGE, OTHER
	};

	/**
	 * The positions of each node.
	 */
	protected HashMap<String, Point3> nodePos = new HashMap<String, Point3>();

	/**
	 * The edges, as {source, target} node identifiers, in insertion order. They
	 * are drawn at the end of the output, with the final node positions.
	 */
	protected LinkedHashMap<String, String[]> edges = new LinkedHashMap<String, String[]>();

	/** Size of the square view box the graph is scaled into. */
	protected static final double VIEW_BOX_SIZE = 1000;

	/** Space left around the graph in the view box. */
	protected static final double PADDING = 20;

	/** Transformation from graph units to the view box (see computeScale()). */
	protected double scale = 1, offsetX, offsetY, minX, maxY;

	// Construction

	public FileSinkUnstyledSVG() {
		// NOP.
	}

	// Command

	// Command

	@Override
	protected void outputHeader() throws IOException {
		out = (PrintWriter) output;
		nodePos.clear();
		edges.clear();
	}

	/**
	 * The whole document is written at the end: the scale depends on the final
	 * positions of all the nodes.
	 */
	@Override
	protected void outputEndOfFile() throws IOException {
		computeScale();

		out.printf(Locale.ROOT, "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>%n");
		out.printf(Locale.ROOT, "<svg" + " xmlns=\"http://www.w3.org/2000/svg\"" + " xmlns:svg=\"http://www.w3.org/2000/svg\""
				+ " width=\"100%%\"" + " height=\"100%%\"" + " viewBox=\"0 0 %s %s\"" + ">%n",
				(int) VIEW_BOX_SIZE, (int) VIEW_BOX_SIZE);

		// Default style: without it lines have no stroke and are invisible.
		outputStyle(null);
		outputEdges();
		outputNodes();
		out.printf(Locale.ROOT, "</svg>%n");
	}

	public void edgeAttributeAdded(String graphId, long timeId, String edgeId, String attribute, Object value) {
		// NOP
	}

	public void edgeAttributeChanged(String graphId, long timeId, String edgeId, String attribute, Object oldValue,
			Object newValue) {
		// NOP
	}

	public void edgeAttributeRemoved(String graphId, long timeId, String edgeId, String attribute) {
		// NOP
	}

	public void graphAttributeAdded(String graphId, long timeId, String attribute, Object value) {
		// NOP
	}

	public void graphAttributeChanged(String graphId, long timeId, String attribute, Object oldValue, Object newValue) {
		// NOP
	}

	public void graphAttributeRemoved(String graphId, long timeId, String attribute) {
		// NOP
	}

	public void nodeAttributeAdded(String graphId, long timeId, String nodeId, String attribute, Object value) {
		setNodePos(nodeId, attribute, value);
	}

	public void nodeAttributeChanged(String graphId, long timeId, String nodeId, String attribute, Object oldValue,
			Object newValue) {
		setNodePos(nodeId, attribute, newValue);
	}

	public void nodeAttributeRemoved(String graphId, long timeId, String nodeId, String attribute) {
		// NOP
	}

	public void edgeAdded(String graphId, long timeId, String edgeId, String fromNodeId, String toNodeId,
			boolean directed) {
		edges.put(edgeId, new String[] { fromNodeId, toNodeId });
	}

	public void edgeRemoved(String graphId, long timeId, String edgeId) {
		edges.remove(edgeId);
	}

	public void graphCleared(String graphId, long timeId) {
		nodePos.clear();
		edges.clear();
	}

	public void nodeAdded(String graphId, long timeId, String nodeId) {
		nodePos.put(nodeId, new Point3());
	}

	public void nodeRemoved(String graphId, long timeId, String nodeId) {
		nodePos.remove(nodeId);
	}

	public void stepBegins(String graphId, long timeId, double time) {
		// NOP
	}

	// Utility

	protected void setNodePos(String nodeId, String attribute, Object value) {
		Point3 p = nodePos.get(nodeId);

		double x, y, z;
		if (p == null) {
			x = Math.random();
			y = Math.random();
			z = 0;
		} else {
			x = p.x;
			y = p.y;
			z = p.z;
		}

		if (attribute.equals("x")) {
			if (value instanceof Number)
				x = ((Number) value).floatValue();
		} else if (attribute.equals("y")) {
			if (value instanceof Number)
				y = ((Number) value).floatValue();
		} else if (attribute.equals("z")) {
			if (value instanceof Number)
				z = ((Number) value).floatValue();
		}

		else if (attribute.equals("xy")) {
			if (value instanceof Object[]) {
				Object xy[] = ((Object[]) value);

				if (xy.length > 1) {
					x = ((Number) xy[0]).floatValue();
					y = ((Number) xy[1]).floatValue();
				}
			}
		} else if (attribute.equals("xyz")) {
			if (value instanceof Object[]) {
				Object xyz[] = ((Object[]) value);

				if (xyz.length > 1) {
					x = ((Number) xyz[0]).floatValue();
					y = ((Number) xyz[1]).floatValue();
				}

				if (xyz.length > 2) {
					z = ((Number) xyz[2]).floatValue();
				}
			}
		}
		nodePos.put(nodeId, new Point3(x, y, z));
	}

	protected void outputStyle(String styleSheet) {
		String style = null;

		if (styleSheet != null) {
			StyleSheet ssheet = new StyleSheet();

			try {
				if (styleSheet.startsWith("url(")) {
					styleSheet = styleSheet.substring(5);

					int pos = styleSheet.lastIndexOf(')');

					styleSheet = styleSheet.substring(0, pos);

					ssheet.parseFromFile(styleSheet);
				} else {
					ssheet.parseFromString(styleSheet);
				}

				style = styleSheetToSVG(ssheet);
			} catch (IOException e) {
				e.printStackTrace();
				ssheet = null;
			}
		}

		if (style == null)
			style = "circle { fill: grey; stroke: none; } line { stroke-width: 1; stroke: black; }";

		out.printf(Locale.ROOT, "<defs><style type=\"text/css\"><![CDATA[%n");
		out.printf(Locale.ROOT, "    %s%n", style);
		out.printf(Locale.ROOT, "]]></style></defs>%n");
	}

	/**
	 * Compute the transformation from graph units to the view box: the same
	 * scale on both axes, so that the drawing keeps the aspect ratio of the
	 * graph, centered in the view box, with the y axis pointing up as in the
	 * graph.
	 */
	protected void computeScale() {
		double x0 = Double.POSITIVE_INFINITY, y0 = Double.POSITIVE_INFINITY;
		double x1 = Double.NEGATIVE_INFINITY, y1 = Double.NEGATIVE_INFINITY;

		for (Point3 p : nodePos.values()) {
			x0 = Math.min(x0, p.x);
			y0 = Math.min(y0, p.y);
			x1 = Math.max(x1, p.x);
			y1 = Math.max(y1, p.y);
		}

		if (x0 > x1) { // no node
			x0 = y0 = 0;
			x1 = y1 = 1;
		}

		// A graph reduced to a point or a line has no extent on one axis (or both).
		double size = VIEW_BOX_SIZE - 2 * PADDING;
		double sx = x1 > x0 ? size / (x1 - x0) : Double.POSITIVE_INFINITY;
		double sy = y1 > y0 ? size / (y1 - y0) : Double.POSITIVE_INFINITY;

		scale = Math.min(sx, sy);
		if (Double.isInfinite(scale))
			scale = 1;

		minX = x0;
		maxY = y1;
		offsetX = PADDING + (size - (x1 - x0) * scale) / 2;
		offsetY = PADDING + (size - (y1 - y0) * scale) / 2;
	}

	/** X coordinate in the view box of a graph point. */
	protected double convertX(Point3 p) {
		return offsetX + (p.x - minX) * scale;
	}

	/** Y coordinate in the view box of a graph point: in SVG y goes down. */
	protected double convertY(Point3 p) {
		return offsetY + (maxY - p.y) * scale;
	}

	protected void outputEdges() {
		for (Map.Entry<String, String[]> e : edges.entrySet()) {
			Point3 p0 = nodePos.get(e.getValue()[0]);
			Point3 p1 = nodePos.get(e.getValue()[1]);

			if (p0 != null && p1 != null) {
				out.printf(Locale.ROOT, "  <g id=\"%s\">%n", e.getKey());
				out.printf(Locale.ROOT, "    <line x1=\"%f\" y1=\"%f\" x2=\"%f\" y2=\"%f\"/>%n", convertX(p0),
						convertY(p0), convertX(p1), convertY(p1));
				out.printf(Locale.ROOT, "  </g>%n");
			}
		}
	}

	protected void outputNodes() {
		Iterator<? extends String> keys = nodePos.keySet().iterator();

		while (keys.hasNext()) {
			String key = keys.next();
			Point3 pos = nodePos.get(key);

			out.printf(Locale.ROOT, "  <g id=\"%s\">%n", key);
			out.printf(Locale.ROOT, "    <circle cx=\"%f\" cy=\"%f\" r=\"4\"/>%n", convertX(pos), convertY(pos));
			out.printf(Locale.ROOT, "  </g>%n");
		}
	}

	protected String styleSheetToSVG(StyleSheet sheet) {
		StringBuilder out = new StringBuilder();

		addRule(out, sheet.getDefaultGraphRule());

		return out.toString();
	}

	protected void addRule(StringBuilder out, Rule rule) {
		// Style style = rule.getStyle();

		// TODO
	}
}