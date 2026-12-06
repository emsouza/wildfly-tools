/*******************************************************************************
 * Copyright (c) 2026 Red Hat, Inc. and others.
 * This program is made available under the terms of the
 * Eclipse Public License 2.0 which accompanies this distribution,
 * and is available at https://www.eclipse.org/legal/epl-2.0/
 ******************************************************************************/
package org.jboss.tools.archives.scanner.test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.jboss.tools.archives.scanner.internal.SelectorUtils;
import org.junit.Test;

public class SelectorUtilsTest {

	@Test
	public void starMatchesEverything() {
		assertTrue(SelectorUtils.match("*", "anything", true));
		assertTrue(SelectorUtils.match("*", "", true));
	}

	@Test
	public void emptyPatternMatchesOnlyEmptyString() {
		assertTrue(SelectorUtils.match("", "", true));
		assertFalse(SelectorUtils.match("", "x", true));
	}

	@Test
	public void extensionPattern() {
		assertTrue(SelectorUtils.match("*.java", "Foo.java", true));
		assertFalse(SelectorUtils.match("*.java", "Foo.java.bak", true));
	}

	@Test
	public void questionMarkMatchesOneCharacter() {
		assertTrue(SelectorUtils.match("Foo?.java", "Foo1.java", true));
		assertFalse(SelectorUtils.match("Foo?.java", "Foo12.java", true));
	}

	@Test
	public void starMatchesTextInTheMiddle() {
		assertTrue(SelectorUtils.match("foo*bar", "foo123bar", true));
		assertFalse(SelectorUtils.match("foo*bar", "foo123baz", true));
	}

	@Test
	public void respectsCaseSensitivity() {
		assertFalse(SelectorUtils.match("*.JAVA", "foo.java", true));
		assertTrue(SelectorUtils.match("*.JAVA", "foo.java", false));
	}

	@Test
	public void matchesLiteralNames() {
		assertTrue(SelectorUtils.match("deployments", "deployments", true));
		assertFalse(SelectorUtils.match("deployments", "deployment", true));
	}
}
