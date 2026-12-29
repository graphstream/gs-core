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
package org.graphstream.ui.spriteManager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.stream.Collectors;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.Test;

/**
 * {@link Sprite#attributeKeys()} and {@link Sprite#getAttributeMap()} list the
 * attributes of the sprite (issue #333).
 */
public class TestSpriteAttributes {

	@Test
	public void attributeKeys() {
		Graph g = new SingleGraph("g");
		SpriteManager sm = new SpriteManager(g);
		Sprite s = sm.addSprite("s");
		Sprite other = sm.addSprite("other");

		assertEquals(0, s.attributeKeys().count());

		s.setAttribute("ui.label", "hello");
		s.setAttribute("ui.class", "big");
		other.setAttribute("ui.label", "not mine");
		g.setAttribute("ui.title", "graph");

		assertEquals(new HashSet<>(Arrays.asList("ui.label", "ui.class")),
				s.attributeKeys().collect(Collectors.toSet()));
		assertEquals(s.getAttributeCount(), s.attributeKeys().count());
	}

	@Test
	public void attributeKeysCanBeUsedToChangeAttributes() {
		Graph g = new SingleGraph("g");
		Sprite s = new SpriteManager(g).addSprite("s");
		s.setAttribute("a", 1);
		s.setAttribute("b", 2);

		s.attributeKeys().forEach(key -> s.removeAttribute(key));

		assertEquals(0, s.getAttributeCount());
	}

	@Test
	public void attributeMap() {
		Graph g = new SingleGraph("g");
		SpriteManager sm = new SpriteManager(g);
		Sprite s = sm.addSprite("s");
		sm.addSprite("other").setAttribute("x", 0);

		s.setAttribute("ui.label", "hello");
		s.setAttribute("weight", 3);

		Map<String, Object> expected = new HashMap<>();
		expected.put("ui.label", "hello");
		expected.put("weight", 3);

		assertEquals(expected, s.getAttributeMap());
	}

	@Test
	public void attributesOfARemovedSpriteAreGone() {
		Graph g = new SingleGraph("g");
		SpriteManager sm = new SpriteManager(g);
		Sprite s = sm.addSprite("s");
		s.setAttribute("ui.label", "hello");
		sm.removeSprite("s");

		Sprite again = sm.addSprite("s");
		assertTrue(again.getAttributeMap().isEmpty());
	}
}
