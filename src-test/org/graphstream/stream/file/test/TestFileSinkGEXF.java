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

import java.io.IOException;

import org.graphstream.stream.file.FileSinkGEXF;
import org.graphstream.stream.file.FileSourceGEXF;
import org.junit.Before;
import org.junit.Test;

public class TestFileSinkGEXF extends TestFileSinkBase {
	@Override
	protected String graphFileExtension() {
		return ".gexf";
	}

	@Before
	@Override
	public void setup() {
		input = new FileSourceGEXF();
		output = new FileSinkGEXF();
		formatHandlesAttributes = false; // FileSinkGEXF only writes node and edge attributes.
		formatHandleDynamics = false; // FileSourceGEXF reads the whole graph at once.
	}

	@Test
	public void test_DirectedTriangle_ByEvent() throws IOException {
		output.begin(theFile.getAbsolutePath());
		outGraph.addSink(output);
		createDirectedTriangle();
		output.end();

		input.addSink(inGraph);
		input.readAll(theFile.getAbsolutePath());
		testDirectedTriangle();
	}
}
