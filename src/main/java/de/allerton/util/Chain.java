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

package de.allerton.util;

public class Chain implements java.io.Serializable
{
  protected int _length;

  protected Link _first = null;
  protected Link _last = null;

  protected Chain() {}

  public int getLength() { return _length; }
  public Link getFirst() { return _first; }
  public Link getLast() { return _last; }

  protected Link append(Link element) throws IllegalArgumentException
  {
    if (element.getParent() != this)
      throw new IllegalArgumentException("Not valid member!");
    else if (_first == null)
      {
        _first = _last = element;
        element._prev = element._next = null;
        _length = 1;
      }
    else
      {
        element._next = null;
        element._prev = _last;
        _last = _last._next = element;
        _length++;
      }

    return element;
  }

  protected Link prepend(Link element) throws IllegalArgumentException
  {
    if (element.getParent() != this)
      throw new IllegalArgumentException("Not valid member!");
    else if (_first == null)
      {
        _first = _last = element;
        element._prev = element._next = null;
        _length = 1;
      }
    else
      {
        element._prev = null;
        element._next = _first;
        _first = _first._prev = element;
        _length++;
      }

    return element;
  }

  public void delete(Link element)
  {
    if (element == null)
      throw new IllegalArgumentException("Nothing to delete!");
    else if (this != element.getParent())
      throw new IllegalArgumentException("Not in this Chain!");
    else if (_first == _last)
      {
        if (element != _last)
          throw new IllegalArgumentException("Not in this Chain!");
        _first = _last = null;
        _length--;
      }
    else if (element == _first)
      {
        _first = _first._next;
        _first._prev = null;
        element._next = null;
        _length--;
      }
    else if (element == _last)
      {
        _last = _last._prev;
        _last._next = null;
        element._prev = null;
        _length--;
      }
    else
      {
        Link next = element._next;
        Link prev = element._prev;

        prev._next = next;
        next._prev = prev;
        element._next = element._prev = null;
        _length--;
      }
    element._prev = element._next = null;
  }

  public String getHeaderString() { return "Chain"; }

  public String toString(String indent)
  {
    int last_end = 0;
    String header = getHeaderString();
    String new_indent = indent + "  ";

    String result = indent + "[" + header;
    for (Link victim = _first; victim != null; victim = victim._next)
      result += "\n" + victim.toString(new_indent);
    return result + "]";
  }

  public String toString() { return toString(""); }

  public class Link implements java.io.Serializable
  {
    protected Link _prev = null;
    protected Link _next = null;

    protected Link() {}

    public Chain getParent() { return Chain.this; }

    public Link getNext() { return _next; }

    public Link getNext(int count)
    {
      int i;

      Link start = this;
      for (i = count; (i > 0) && (start != null); i--, start = start._next);
      return start;
    }

    public Link getNext(long count)
    {
      long i;

      Link start = this;
      for (i = count; (i > 0) && (start != null); i--, start = start._next);
      return start;
    }

    public Link getPrev() { return _prev; }

    public Link getPrev(int count)
    {
      int i;

      Link start = this;
      for (i = count; (i > 0) && (start != null); i--, start = start._prev);
      return start;
    }

    public Link getPrev(long count)
    {
      long i;

      Link start = this;
      for (i = count; (i > 0) && (start != null); i--, start = start._prev);
      return start;
    }

    protected Link insertBefore(Link element)
    {
      if (this == _first) prepend(element);
      else if (element.getParent() != getParent())
        throw new IllegalArgumentException("Not valid member!");
      else
        {
          Link prev = _prev;
          prev._next = element;
          element._next = this;
          element._prev = prev;
          _prev = element;
          _length++;
        }
      return element;
    }

    protected Link insertAfter(Link element)
    {
      if (this == _last) append(element);
      else if (element.getParent() != getParent())
        throw new IllegalArgumentException("Not valid member!");
      else
        {
          Link next = _next;
          next._prev = element;
          element._prev = this;
          element._next = next;
          _next = element;
          _length++;
        }
      return element;
    }

    public void delete() { getParent().delete(this); }

    public String toString(String indent) { return indent + this.toString(); }
  }
}
