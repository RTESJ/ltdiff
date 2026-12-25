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

package de.allerton.analysis.suffix;

import de.allerton.util.Walker;
/**
 * This class is modeled after a lisp cons cell.  It restricts the
 * general lisp model to having an integer car (first) and a SegmentCons
 * cdr (rest).  Not all list methods are provided.  The result is a
 * simple segment list.
 * @see Node
 */
class SegmentCons
{
  /** The car of this cons. */
  private int _start;
  /** The cdr of this cons. */
  private SegmentCons _rest;
  /** Create a list that prepends start to rest. */
  public SegmentCons(int start, SegmentCons rest)
  {
    _start = start;
    _rest = rest;
  }
  /** Create a list with one element. */
  public SegmentCons(int start) { this(start, null); }
  /** Get the car of this list. */
  public int getFirst() { return _start; }
  /** Get the cdr of this list. */
  public SegmentCons getRest() { return _rest; }
  /** Make a new list that prepends an element to this list. */
  public SegmentCons cons(int start) { return new SegmentCons(start, this); }
  /** Perform an operation on all elements in this list. */
  public void walk(Walker walker, Object argument)
  {
    for (SegmentCons active = this; active != null; active = active.getRest())
      if (!walker.processElement(active, argument)) break;
  }

  public String toString() { return "(" + toStringHelper(); }

  private String toStringHelper()
  {
    if (_rest == null) return Integer.toString(_start) + ")";
    else return Integer.toString(_start) + " " + _rest.toStringHelper();
  }
}
