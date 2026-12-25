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
 * This interface is used as a placeholder for any ordered data type. It is
 * used in complex datastructures that are based on ordered data, e.g.
 * a sorted list or a sorted AVL tree.<BR>
 * The concrete data type has to provide an ordered relation via the
 * equals(), isLessThan() and isGreaterThan() methods.
 * @author jjh
 */
public interface OrderedData extends Cloneable, java.io.Serializable
{
  /**
   * @param orderedData The OrderedData object to compare this object with.
   * @return true, if the internal representation of this object equals
   *    that of the specified OrderedData object.
   */
  public abstract boolean isEqual(Object orderedData);

  /**
   * @param orderedData The OrderedData object to compare this object with.
   * @return true, if the internal representation of this object is
   *    'less' (in some user-specific context) than that of the specified
   *    OrderedData object.
   */
  public abstract boolean isLess(Object orderedData);

  /**
   * @param orderedData The OrderedData object to compare this object with.
   * @return true, if the internal representation of this object is
   *    'greater' (in some user-specific context) than that of the specified
   *    OrderedData object.
   */
  public abstract boolean isGreater(Object orderedData);
}
