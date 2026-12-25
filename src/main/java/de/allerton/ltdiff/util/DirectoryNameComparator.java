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

import java.io.File;

public class DirectoryNameComparator implements Comparator
{
  private String getName(Object thing)
  {
    return ((File)thing).getName();
  }

  private boolean isDirectory(Object thing)
  {
    return ((File)thing).isDirectory();
  }

  /**
   * @param x Some data.
   * @param y Some other data.
   * @return True, if the internal representation of object x equals
   *    that of object y.
   */
  public boolean isEqual(Object x, Object y)
  {
    if (isDirectory(x))
      if (isDirectory(y))
        return getName(x).compareTo(getName(y)) == 0;
      else
        return false;
    else
      if (isDirectory(y))
        return false;
      else
        return getName(x).compareTo(getName(y)) == 0;
  }

  /**
   * @param x Some data.
   * @param y Some other data.
   * @return True, if the internal representation of object x is
   *    'less' (in some user-specific context) than that of object y.
   */
  public boolean isLess(Object x, Object y)
  {
    if (isDirectory(x))
      if (isDirectory(y))
        return getName(x).compareTo(getName(y)) < 0;
      else
        return true;
    else
      if (isDirectory(y))
        return false;
      else
        return getName(x).compareTo(getName(y)) < 0;
  }

  /**
   * @param x Some data.
   * @param y Some other data.
   * @return True, if the internal representation of this object is
   *    'greater' (in some user-specific context) than that of object y.
   */
  public boolean isGreater(Object x, Object y)
  {
    if (isDirectory(x))
      if (isDirectory(y))
        return getName(x).compareTo(getName(y)) > 0;
      else
        return false;
    else
      if (isDirectory(y))
        return true;
      else
        return getName(x).compareTo(getName(y)) > 0;
  }
}
