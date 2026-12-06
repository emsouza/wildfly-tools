/*******************************************************************************
 * Copyright (c) 2026 Red Hat, Inc. and others.
 * This program is made available under the terms of the
 * Eclipse Public License 2.0 which accompanies this distribution,
 * and is available at https://www.eclipse.org/legal/epl-2.0/
 ******************************************************************************/
package org.jboss.tools.wildfly.test;

import static org.junit.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.jboss.tools.foundation.core.expressions.ExpressionResolutionException;
import org.jboss.tools.foundation.core.expressions.ExpressionResolver;
import org.junit.Test;

public class ExpressionResolverTest {

	private ExpressionResolver resolver() {
		Map<String, Object> values = new HashMap<String, Object>();
		values.put("foo", "bar");
		values.put("numWheels", Integer.valueOf(4));
		return new ExpressionResolver(values);
	}

	@Test
	public void resolvesSimpleVariable() throws Exception {
		assertEquals("bar", resolver().resolve("${foo}"));
	}

	@Test
	public void resolvesVariableInsideText() throws Exception {
		assertEquals("before-bar-after", resolver().resolve("before-${foo}-after"));
	}

	@Test
	public void resolvesSeveralVariables() throws Exception {
		assertEquals("barbar", resolver().resolve("${foo}${foo}"));
	}

	@Test
	public void resolvesDefaultForMissingVariable() throws Exception {
		assertEquals("fallback", resolver().resolve("${missing:fallback}"));
	}

	@Test
	public void resolvesLastVariableWithArgument() throws Exception {
		assertEquals("4", resolver().resolve("${missing,numWheels:car}"));
	}

	@Test(expected = ExpressionResolutionException.class)
	public void throwsForUnresolvedVariable() throws Exception {
		resolver().resolve("${missing}");
	}

	@Test
	public void resolveIgnoreErrorsKeepsOriginal() {
		assertEquals("${missing}", resolver().resolveIgnoreErrors("${missing}"));
	}

	@Test
	public void leavesPlainTextUntouched() throws Exception {
		assertEquals("plain text", resolver().resolve("plain text"));
	}

	@Test
	public void escapesDollar() throws Exception {
		assertEquals("$", resolver().resolve("$$"));
	}

	@Test
	public void leavesInvalidDollarSequenceUntouched() throws Exception {
		assertEquals("a$b", resolver().resolve("a$b"));
	}
}
