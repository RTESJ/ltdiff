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

package de.allerton.analysis.renaming;

import de.allerton.analysis.parser.Definition;

/**
 * Rule engine fact: a base definition whose counterpart in the variant is
 * still to be decided.  Replaces the Jess {@code definition} template.
 *
 * <p>{@code renamed} plays the role of the Jess slot default
 * {@code unknown}: it becomes true once a rule has picked a counterpart, even
 * if that counterpart is null.  Rules must set it explicitly in their
 * {@code modify} block, since Drools only re-evaluates the properties whose
 * setters are called there.
 */
public class DefinitionFact
{
  private final Definition name;
  private final String type;
  private final boolean hasBlock;
  private boolean renamed;
  private Definition renamedTo;
  private int similarity;

  /**
   * @param name the base definition.
   * @param type a language-specific kind (e.g. "method"), or null if the
   *        language's rules do not use one.
   * @param hasBlock whether the definition owns a block in the base.
   */
  public DefinitionFact(Definition name, String type, boolean hasBlock)
  {
    this.name = name;
    this.type = type;
    this.hasBlock = hasBlock;
  }

  public Definition getName() { return name; }
  public String getType() { return type; }
  public boolean isHasBlock() { return hasBlock; }

  public boolean isRenamed() { return renamed; }
  public void setRenamed(boolean renamed) { this.renamed = renamed; }

  public Definition getRenamedTo() { return renamedTo; }
  public void setRenamedTo(Definition renamedTo) { this.renamedTo = renamedTo; }

  public int getSimilarity() { return similarity; }
  public void setSimilarity(int similarity) { this.similarity = similarity; }

  @Override
  public String toString()
  {
    return "Definition " + name + (type == null ? "" : " (" + type + ")") +
      (renamed ? " -> " + renamedTo + "  sim: " + similarity : "");
  }
}
