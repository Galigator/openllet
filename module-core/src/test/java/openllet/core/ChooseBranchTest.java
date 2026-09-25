package openllet.core;

import static java.util.Collections.singleton;
import static openllet.core.utils.TermFactory.min;
import static openllet.core.utils.TermFactory.or;
import static openllet.core.utils.TermFactory.term;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import openllet.aterm.ATermAppl;

public class ChooseBranchTest
{
	@Test
	public void qualifiedCardinalityWithDisjunctiveFiller()
	{
		// Regression for #57: choosing C or not(C) must not reuse the
		// statistics for the alternatives inside the disjunction C itself.
		final boolean previousSorting = OpenlletOptions.USE_DISJUNCT_SORTING;
		OpenlletOptions.USE_DISJUNCT_SORTING = true;
		try
		{
			final KnowledgeBase kb = new KnowledgeBaseImpl();
			final ATermAppl one = term("http://test.org#one");
			final ATermAppl two = term("http://test.org#two");
			final ATermAppl three = term("http://test.org#three");
			final ATermAppl four = term("http://test.org#four");
			final ATermAppl parent = term("http://test.org#class");
			final ATermAppl child = term("http://test.org#subclass");
			final ATermAppl rel = term("http://test.org#rel");
			final ATermAppl first = term("http://test.org#first");
			final ATermAppl second = term("http://test.org#second");
			final ATermAppl member = term("http://test.org#member");

			for (final ATermAppl c : new ATermAppl[] { one, two, three, four, parent, child })
				kb.addClass(c);
			kb.addObjectProperty(rel);
			kb.addEquivalentClass(child, min(rel, 2, or(four, three, two, one)));
			kb.addSubClass(child, parent);
			kb.addIndividual(first);
			kb.addIndividual(second);
			kb.addIndividual(member);
			kb.addType(first, one);
			kb.addType(second, two);
			kb.addType(member, parent);
			kb.addPropertyValue(rel, member, first);
			kb.addPropertyValue(rel, member, second);
			kb.addDifferent(first, second);
			kb.addDifferent(first, member);
			kb.addDifferent(second, member);

			assertTrue(kb.isConsistent());
			assertEquals(singleton(member), kb.getInstances(child));
		}
		finally
		{
			OpenlletOptions.USE_DISJUNCT_SORTING = previousSorting;
		}
	}
}
