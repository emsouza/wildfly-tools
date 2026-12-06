/*******************************************************************************
 * Copyright (c) 2026 Red Hat, Inc. and others.
 * This program is made available under the terms of the
 * Eclipse Public License 2.0 which accompanies this distribution,
 * and is available at https://www.eclipse.org/legal/epl-2.0/
 ******************************************************************************/
package org.jboss.tools.wildfly.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.jboss.tools.foundation.core.xml.IMemento;
import org.jboss.tools.foundation.core.xml.XMLMemento;
import org.junit.Test;

public class XMLMementoTest {

	@Test
	public void roundTripsValuesAndChildren() throws Exception {
		XMLMemento root = XMLMemento.createWriteRoot("root");
		root.putString("name", "wildfly");
		root.putInteger("port", 9990);
		root.putBoolean("secure", true);
		root.putString("ratio", "1.5");

		IMemento first = root.createChild("server");
		first.putString("host", "localhost");
		IMemento second = root.createChild("server");
		second.putString("host", "backup");

		String xml = root.saveToString();
		assertTrue(xml.startsWith("<?xml"));
		assertTrue(xml.contains("<root"));

		XMLMemento read = XMLMemento.createReadRoot(
				new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
		assertNotNull(read);
		assertEquals("root", read.getNodeName());
		assertEquals("wildfly", read.getString("name"));
		assertEquals(Integer.valueOf(9990), read.getInteger("port"));
		assertEquals(Boolean.TRUE, read.getBoolean("secure"));
		assertEquals(Float.valueOf(1.5f), read.getFloat("ratio"));
		assertNull(read.getString("missing"));
		assertNull(read.getInteger("name"));
		assertNull(read.getBoolean("missing"));

		IMemento[] servers = read.getChildren("server");
		assertEquals(2, servers.length);
		assertEquals("localhost", servers[0].getString("host"));
		assertEquals("backup", servers[1].getString("host"));
		assertNotNull(read.getChild("server"));
		assertTrue(Arrays.asList(read.getChildNames()).contains("server"));
		assertTrue(read.getNames().contains("name"));
	}

	@Test
	public void removesChildren() {
		XMLMemento root = XMLMemento.createWriteRoot("root");
		IMemento child = root.createChild("child");
		assertEquals(1, root.getChildren("child").length);
		root.removeChild((XMLMemento) child);
		assertEquals(0, root.getChildren("child").length);
	}

	@Test
	public void returnsAllChildren() {
		XMLMemento root = XMLMemento.createWriteRoot("root");
		root.createChild("first");
		root.createChild("second");
		assertEquals(2, root.getChildren().length);
		assertFalse(Arrays.asList(root.getChildNames()).contains("missing"));
	}
}
