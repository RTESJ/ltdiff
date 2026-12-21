/************************************************************************
 *                                                                      *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any use without the author's explicit permission is prohibitted.     *
 *                                                                      *
 * Copyright 1997--2009 by James J. Hunt                                *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/

/**
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/compare/Ranges.java.rca $
 * $Revision: 1.10 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:06:01 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff.compare;

import java.util.Vector;

public class Ranges extends Vector
{
  public Ranges(int point, Object property)
  {
    super();
    addElement(new Transition(point, -1, property));
  }

  protected int find_transition(int point)
  {
    int upper = size() - 1;
    int lower = 0;

    if (upper >= 0)
      {
        while (upper > lower)
          {
            int upper_value = ((Transition)elementAt(upper)).point;
            int lower_value = ((Transition)elementAt(lower)).point;
            int middle = (upper + lower) / 2;
            int middle_value = ((Transition)elementAt(middle)).point;

            if (point >= upper_value)           lower = upper;
            else if (point <= lower_value)      upper = lower;
            else if (point > middle_value)      lower = middle + 1;
            else if (point < middle_value)      upper = middle - 1;
            else                                upper = lower = middle;
          }

        if (point > ((Transition)elementAt(upper)).point)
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
    else if (((Transition)elementAt(index)).point == position)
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
            addElement(transition);
          }
        else if (point != ((Transition)elementAt(position)).point)
          {
            Transition
              old = ((Transition)elementAt(position)),
              transition = new Transition(point, old.level, old.property);
            insertElementAt(transition, position);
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
        Transition target = ((Transition)elementAt(i));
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
      return ((Ranges.Transition)lastElement()).property;
    else
      return ((Ranges.Transition)elementAt(index)).property;
  }

  public int getPointAt(int index)
  {
    if (index >= size())
      return ((Ranges.Transition)lastElement()).point;
    else
      return ((Ranges.Transition)elementAt(index)).point;
  }

  public int getLevelAt(int index)
  {
    if (index >= size())
      return ((Ranges.Transition)lastElement()).level;
    else
      return ((Ranges.Transition)elementAt(index)).level;
  }

  public int getLengthOf()
  {
    return ((Ranges.Transition)lastElement()).point;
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
