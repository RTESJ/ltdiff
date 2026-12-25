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

/**
 * Counts the work of renamings: the definitions that take part and the
 * comparisons collected as evidence.  Whoever wants the counts makes one
 * and passes it to Language.findRenaming, which hands it to the
 * Renaming; DifferencerEngine keeps one for all its files.  It is not
 * synchronized: one is meant for the renamings of one thread.
 */
public final class RenamingStatistics
{
  private long _definitions;
  private long _comparisons;

  /** Count a definition that takes part in a renaming. */
  public void countDefinition() { _definitions++; }

  /** Count a comparison collected as evidence. */
  public void countComparison() { _comparisons++; }

  /** How many definitions took part in renamings. */
  public long getDefinitions() { return _definitions; }

  /** How many comparisons were collected. */
  public long getComparisons() { return _comparisons; }
}
