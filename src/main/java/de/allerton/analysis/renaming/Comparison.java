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

import java.util.Objects;

import de.allerton.analysis.parser.Definition;

/**
 * Rule engine fact: evidence that the base definition {@code name} may have
 * become the variant definition {@code similarTo}.  Replaces the Jess
 * {@code comparison} template.  Instances are immutable and compare by value,
 * so that {@link Renaming} can drop duplicates the way Jess did.
 */
public final class Comparison
{
  /** The definition atoms line up in base and variant. */
  public static final String DEFINITION = "definition";
  /** References to the definition map to references of the other. */
  public static final String REFERENCES = "references";
  /** The definition's block maps to the other's block. */
  public static final String BLOCK = "block";

  private final String type;
  private final Definition name;
  private final Definition similarTo;
  private final int similarity;
  private final int relevance;

  public Comparison(String type, Definition name, Definition similarTo,
                    int similarity, int relevance)
  {
    this.type = type;
    this.name = name;
    this.similarTo = similarTo;
    this.similarity = similarity;
    this.relevance = relevance;
  }

  public String getType() { return type; }
  public Definition getName() { return name; }
  public Definition getSimilarTo() { return similarTo; }
  public int getSimilarity() { return similarity; }
  public int getRelevance() { return relevance; }

  @Override
  public boolean equals(Object other)
  {
    if (this == other) return true;
    if (!(other instanceof Comparison)) return false;
    Comparison that = (Comparison)other;
    return similarity == that.similarity && relevance == that.relevance &&
      type.equals(that.type) && Objects.equals(name, that.name) &&
      Objects.equals(similarTo, that.similarTo);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(type, name, similarTo, similarity, relevance);
  }

  @Override
  public String toString()
  {
    return "Comparison " + type + ": " + name + " -> " + similarTo +
      "  sim: " + similarity + "  rel: " + relevance;
  }
}
