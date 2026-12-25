/*----------------------------------------------------------------------*
 *                                                                      *
 * Copyright Dr. James J. Hunt 1997--2027                               *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 * This file is part of the de.allerton.ltdiff package, derived from    *
 * the author's Doctoral Thesis.                                        *
 *                                                                      *
 * LTDiff is free software. You may redistribute it, modify it under    *
 * the terms of the GNU General Public License as published by the      *
 * Free Software Foundation, either version 3 of the License.           *
 *                                                                      *
 * LTDiff is distributed in the hope that it will be useful, but        *
 * WITHOUT ANY WARRANTY; without even the implied warranty of           *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU     *
 * General Public License for more details.                             *
 *                                                                      *
 * You should have received a copy of the GNU General Public License    *
 * along with Foobar. If not, see <https://www.gnu.org/licenses/>.      *
 *                                                                      *
 *----------------------------------------------------------------------*/

package de.allerton.analysis.renaming.scheme;

import de.allerton.analysis.parser.Definition;
import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.scheme.symtab.Variable;
import de.allerton.analysis.renaming.DefinitionFact;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.suffix.Difference;

/** Scheme renaming detection; the rules are in rename-scheme.drl. */
public class Renaming extends de.allerton.analysis.renaming.Renaming
{
  /** Only one type in Scheme.... */
  public int numberOfBlockTypes() { return 1; }

  public Renaming(Difference diff, ParserResult base_parse,
                  ParserResult variant_parse, RenamingStatistics statistics)
  {
    super(diff, base_parse, variant_parse, statistics);
    mapping.setLanguage("scheme");
  }

  public java.net.URL getRuleFile()
  {
    return Renaming.class.getResource("rename-scheme.drl");
  }

  /** Every definition takes part; the rules only care whether it has a
   ** block. */
  protected DefinitionFact createDefinitionFact(Definition def)
  {
    getStatistics().countDefinition();
    return new DefinitionFact(def, null, hasBlock(def));
  }

  public boolean hasBlock(Object o)
  {
    return baseTable.findBlock(((Variable)o).getAtom()) != null;
  }
}
