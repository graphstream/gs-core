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

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.graphicGraph.GraphicNode;
import org.graphstream.ui.graphicGraph.stylesheet.StyleConstants;
import org.junit.After;
import org.junit.Test;

/**
 * The maximum length of labels can be changed (issue #376).
 */
public class TestLabelLength {

	private static String text(int length) {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < length; i++)
			b.append((char) ('a' + i % 26));
		return b.toString();
	}

	private static String labelOf(String text) {
		GraphicGraph g = new GraphicGraph("g");
		g.addNode("A").setAttribute("ui.label", text);
		return ((GraphicNode) g.getNode("A")).label;
	}

	@After
	public void restoreDefault() {
		StyleConstants.setMaxLabelLength(StyleConstants.DEFAULT_MAX_LABEL_LENGTH);
	}

	@Test
	public void defaultLimitIsUnchanged() {
		assertEquals(128, StyleConstants.getMaxLabelLength());
		assertEquals(text(128), labelOf(text(128)));
		assertEquals(text(128) + "...", labelOf(text(200)));
	}

	@Test
	public void noLimit() {
		StyleConstants.setMaxLabelLength(0);
		assertEquals(text(1000), labelOf(text(1000)));
	}

	@Test
	public void otherLimit() {
		StyleConstants.setMaxLabelLength(10);
		assertEquals(text(10) + "...", labelOf(text(11)));
		assertEquals(text(10), labelOf(text(10)));
	}

	/** Prints the limit read from the system property. */
	public static void main(String[] args) {
		System.out.println(StyleConstants.getMaxLabelLength());
	}

	@Test
	public void systemProperty() throws Exception {
		assertEquals("500", runChild("500"));
		assertEquals("-1", runChild("-1"));
		assertEquals("128", runChild("not a number"));
	}

	private static String runChild(String value) throws Exception {
		String java = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
		Process p = new ProcessBuilder(java, "-D" + StyleConstants.MAX_LABEL_LENGTH_PROPERTY + "=" + value, "-cp",
				System.getProperty("java.class.path"), TestLabelLength.class.getName()).redirectErrorStream(true)
						.start();
		try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
			String line = r.readLine();
			p.waitFor();
			return line;
		}
	}
}
