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

package de.allerton.ltdiff.compare;

import java.util.ArrayList;
import java.util.NoSuchElementException;

public class Ranges extends ArrayList<Ranges.Transition>
{
  public Ranges(int point, Object property)
  {
    super();
    add(new Transition(point, -1, property));
  }

  /**
   * The last transition; NoSuchElementException if there is none, which
   * the bars that paint ranges catch.
   */
  private Transition last()
  {
    if (isEmpty()) throw new NoSuchElementException();
    return get(size() - 1);
  }

  protected int find_transition(int point)
  {
    int upper = size() - 1;
    int lower = 0;

    if (upper >= 0)
      {
        while (upper > lower)
          {
            int upper_value = get(upper).point;
            int lower_value = get(lower).point;
            int middle = (upper + lower) / 2;
            int middle_value = get(middle).point;

            if (point >= upper_value)           lower = upper;
            else if (point <= lower_value)      upper = lower;
            else if (point > middle_value)      lower = middle + 1;
            else if (point < middle_value)      upper = middle - 1;
            else                                upper = lower = middle;
          }

        if (point > get(upper).point)
          return upper + 1;
        else return upper;
      }
    else return 0;
  }

  public int findIndex(int position)
  {
    int index = find_transition(position);
    if (index >= size())
      return size() - 1;
    else if (get(index).point == position)
      return index + 1;
    else
      return index;
  }

  protected int addTransition(int point)
  {
    if (point > 0)
      {
        int position = find_transition(point);

        if (position == size())
          {
            Transition transition = new Transition(point, -1, null);
            add(transition);
          }
        else if (point != get(position).point)
          {
            Transition
              old = get(position),
              transition = new Transition(point, old.level, old.property);
            add(position, transition);
          }

        return position;
      }
    else return -1;
  }

  public void addRange(int lower, int upper, int level, Object property)
  {
    int lower_position = addTransition(lower);
    int upper_position = addTransition(upper);

    for (int i = upper_position; i > lower_position; i--)
      {
        Transition target = get(i);
        if (target.level <= level)
          {
            target.property = property;
            target.level = level;
          }
      }
  }

  public Object getPropertyAt(int index)
  {
    if (index >= size())
      return last().property;
    else
      return get(index).property;
  }

  public int getPointAt(int index)
  {
    if (index >= size())
      return last().point;
    else
      return get(index).point;
  }

  public int getLevelAt(int index)
  {
    if (index >= size())
      return last().level;
    else
      return get(index).level;
  }

  public int getLengthOf()
  {
    return last().point;
  }

  public int getSizeOf() { return size(); }

  class Transition
  {
    int point, level;
    Object property;

    Transition(int point, int level, Object property)
    {
      this.point = point;
      this.property = property;
      this.level = level;
    }
  }
}
