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

package de.allerton.ltdiff.util;

/**
 * This interface is defines the methods required for ordering objects.
 * It defines basic comparison routines.  It is used for sorting one
 * dimensional data such as arrays or Vectors.
 * @see QuickSort
 * @author jjh
 */
public interface Comparator
{
  /**
   * Returns true, if the internal representation of object x equals
   * that of object y.
   * @param x Some data.
   * @param y Some other data.
   * @return true, if x equals y.
   */
  public boolean isEqual(Object x, Object y);

  /**
   * Returns true, if the internal representation of this object is
   * 'less' (in some user-defined context) than that of object y.
   * @param x Some data.
   * @param y Some other data.
   * @return true, if x is 'less' y.
   */
  public boolean isLess(Object x, Object y);

  /**
   * Returns true, if the internal representation of this object is
   * 'greater' (in some user-defined context) than that of object y.
   * @param x Some data.
   * @param y Some other data.
   * @return true, if x is 'greater' than y.
   */
  public boolean isGreater(Object x, Object y);
}
