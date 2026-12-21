/************************************************************************
 *                                                                      *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any use without the author's explicit permission is prohibitted.     *
 *                                                                      *
 * Copyright 2000 by James J. Hunt                                      *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/

/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/suffix/SegmentCons.java.rca $
 * $Revision: 1.7 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:28 2009 $
 * $State: Released $
 */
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
