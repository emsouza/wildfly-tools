/*******************************************************************************
 * Copyright (c) 2026 Red Hat, Inc. and others.
 * This program is made available under the terms of the
 * Eclipse Public License 2.0 which accompanies this distribution,
 * and is available at https://www.eclipse.org/legal/epl-2.0/
 ******************************************************************************/
package org.jboss.tools.wildfly.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.eclipse.core.runtime.IPath;
import org.jboss.ide.eclipse.as.core.util.RemotePath;
import org.junit.Test;

public class RemotePathTest {

	private static final char UNIX = '/';
	private static final char WINDOWS = '\\';

	private IPath unixPath() {
		return new RemotePath("/jboss/standalone", UNIX);
	}

	@Test
	public void reportsSegments() {
		IPath path = unixPath();
		assertEquals(2, path.segmentCount());
		assertEquals("jboss", path.segment(0));
		assertEquals("standalone", path.lastSegment());
		assertTrue(path.isAbsolute());
		assertEquals("/jboss/standalone", path.toString());
	}

	@Test
	public void appendsSegment() {
		assertEquals("/jboss/standalone/deployments", unixPath().append("deployments").toString());
	}

	@Test
	public void removesLastSegments() {
		assertEquals("/jboss", unixPath().removeLastSegments(1).toString());
		assertEquals(0, unixPath().removeLastSegments(2).segmentCount());
		assertTrue(unixPath().removeLastSegments(2).isRoot());
	}

	@Test
	public void makesRelativeToBase() {
		IPath base = new RemotePath("/jboss", UNIX);
		assertEquals("standalone", unixPath().makeRelativeTo(base).toString());
	}

	@Test
	public void findsCommonPrefix() {
		IPath base = new RemotePath("/jboss", UNIX);
		assertTrue(base.isPrefixOf(unixPath()));
		assertFalse(unixPath().isPrefixOf(base));
		assertEquals(1, base.matchingFirstSegments(unixPath()));
	}

	@Test
	public void handlesEmptyAndRoot() {
		assertTrue(new RemotePath("", UNIX).isEmpty());
		assertTrue(new RemotePath("/", UNIX).isRoot());
	}

	@Test
	public void handlesFileExtensions() {
		IPath path = new RemotePath("/jboss/module", UNIX).addFileExtension("jar");
		assertEquals("/jboss/module.jar", path.toString());
		assertEquals("jar", path.getFileExtension());
	}

	@Test
	public void usesTargetSeparatorForOsString() {
		IPath path = new RemotePath("C:\\jboss\\standalone", WINDOWS);
		assertTrue(((RemotePath) path).isTargetSystemWindows());
		assertEquals("C:", path.getDevice());
		assertEquals("C:/jboss/standalone", path.toString());
		assertEquals("C:\\jboss\\standalone", path.toOSString());
		assertEquals("C:\\jboss\\standalone\\deployments", path.append("deployments").toOSString());
	}

	@Test
	public void validatesSegmentsForTargetSystem() {
		RemotePath path = new RemotePath("C:\\jboss", WINDOWS);
		assertFalse(path.isValidSegment("bad:name"));
		assertTrue(path.isValidSegment("good-name"));
	}

	@Test
	public void implementsEqualsAndHashCode() {
		assertEquals(unixPath(), new RemotePath("/jboss/standalone", UNIX));
		assertEquals(unixPath().hashCode(), new RemotePath("/jboss/standalone", UNIX).hashCode());
		assertFalse(unixPath().equals(new RemotePath("/jboss", UNIX)));
	}
}
