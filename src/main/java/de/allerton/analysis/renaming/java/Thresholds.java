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

/**
 * Tuning constants for rename-java.drl (formerly the defglobals of
 * rename.clp).  DIV_BLOCK is a double so that relevance / DIV_BLOCK is a
 * floating point division, as Jess's "/" always was.
 */
public final class Thresholds
{
  public static final double DIV_BLOCK = 30;
  public static final int BOUND_DRB = 60;
  public static final int BOUND_DR = 70;
  public static final int BOUND_DB = 70;
  public static final int RELEVANCE_DB = 10;
  public static final int BOUND_RB = 70;
  public static final int BOUND_R = 66;
  public static final int BOUND_B = 85;
  public static final int RELEVANCE_B = 5;

  private Thresholds() { }
}
