/* * Last edited: Aug 27 16:34 1997 (jjh) */
/************************************************************************
 *                                                                      *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any use without the author's explicit permission is prohibitted.     *
 *                                                                      *
 * Copyright 1997-2009, James J. Hunt                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/

/*
 * $Source: /home/rce/archive/src/java/de/allerton/util/Chain.java.rca $
 * $Revision: 1.13 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:05:18 2009 $
 * $State: Released $
 */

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
