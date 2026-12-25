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

package de.allerton.analysis.renaming.java;

import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.java.symtab.HasImports;
import de.allerton.analysis.parser.java.symtab.LabelDef;
import de.allerton.analysis.parser.java.symtab.MethodDef;
import de.allerton.analysis.parser.java.symtab.VariableDef;
import de.allerton.analysis.renaming.DefinitionFact;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.suffix.Difference;

/** Java renaming detection; the rules are in rename-java.drl. */
public class Renaming extends de.allerton.analysis.renaming.Renaming
{
  /** We have Method blocks and Class/Interface blocks in Java. */
  public int numberOfBlockTypes() { return 2; }

  public Renaming(Difference diff, ParserResult base_parse,
                  ParserResult variant_parse,
                  RenamingStatistics statistics)
  {
    super(diff, base_parse, variant_parse, statistics);
    mapping.setLanguage("java");
  }

  public java.net.URL getRuleFile()
  {
    return Renaming.class.getResource("rename-java.drl");
  }

  /** Only variables, methods, classes and labels take part. */
  protected DefinitionFact
    createDefinitionFact(de.allerton.analysis.parser.Definition def)
  {
    String type = getType(def);
    if (type == null) return null;
    getStatistics().countDefinition();
    return new DefinitionFact(def, type, false);
  }

  /** The rule type of a definition, or null if the rules ignore it. */
  private String getType(Object o)
  {
    if (isVariable(o)) return "variable";
    if (isMethod(o)) return "method";
    if (isClass(o)) return "class";
    if (isLabel(o)) return "label";
    return null;
  }

  /// language dependent types:
  public boolean isClass(Object o)
  {
    return (o instanceof HasImports);
  }

  public boolean isVariable(Object o)
  {
    return (o instanceof VariableDef);
  }

  public boolean isMethod(Object o)
  {
    return (o instanceof MethodDef);
  }

  public boolean isLabel(Object o)
  {
    return (o instanceof LabelDef);
  }
}
