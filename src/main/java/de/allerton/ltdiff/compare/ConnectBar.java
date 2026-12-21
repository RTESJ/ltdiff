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

/*
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/compare/ConnectBar.java.rca $
 * $Revision: 1.16 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:05:54 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff.compare;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.NoSuchElementException;
import java.util.Vector;

public class ConnectBar extends DifferencePanel
{
  private Vector connections = new Vector();
  private int _extent = 1;

  /* 
   * Used for versioning in explicit serialization of the bean.
   * Get the serialVersionUID by executing the JDK tool serialver on the
   * bean class file.
   */
  private final static long serialVersionUID = 0L;
  private final static int versionNum = 1;

  public ConnectBar() { super(); }

  public void initialize(DifferenceMapper.MapperRanges base,
                         DifferenceMapper.MapperRanges variant,
                         int extent)
  {
    _extent = extent;
    connections.setSize(0);

    for (int i = 0, start = 0, size = variant.getSizeOf(); i < size; i++)
      {
        int j = variant.getSequenceEnd(i);
        DifferenceMapper.Translator
          from = (DifferenceMapper.Translator)variant.getPropertyAt(i),
          to = (DifferenceMapper.Translator)variant.getPropertyAt(i = j);
        
        int end = variant.getPointAt(i);
        int level = variant.getLevelAt(i);

        if ((from != null) && (to != null))
          {
            Color color = null;
            int base_start = from.translate(start);
            int base_end = to.translate(end);

            switch (from.getType())
              {
              case DifferenceMapper.COPY_BLOCK:
                color = getCopyColor();                 break;
              case DifferenceMapper.UP_BLOCK:
                color = getUpSequenceColor();           break;
              case DifferenceMapper.MULTIPLE_COPY:
                color = getMultipleCopyColor();         break;
              default:
              }
            addConnection(base_start, start, color);
            addConnection(base_end, end, color);
          }

        start = variant.getPointAt(i);
      }
    repaint();
  }

  /*
   * Implement minimum size method.
   */
  public Dimension getMinimumSize() { return new Dimension(20, 40); }

  /*
   * Implement preferred size method.
   */
  public Dimension getPreferredSize() { return getMinimumSize(); }

  /**
   * This method draws the backround and colors the connections.
   */
  public synchronized void paint(Graphics g)
  {
    Dimension size = getSize();
    g.setColor(getBackground());
    g.drawRect(0, 0, size.width, size.height);

    if ((size.width > 2) && (size.height > 2))
      try
      {
        float ratio = (((float)size.height) / _extent);

        for (int i = 0; i < connections.size(); i++)
          {
            Connection current = (Connection)connections.elementAt(i);

            g.setColor(current.color);
            g.drawLine(0, (int)(current.left * ratio),
                       size.width - 1, (int)(current.right * ratio));
          }
      }
    catch (NoSuchElementException e) {}
  }

  /**
   * This routine adds a connection to the list of connections.
   */
  void addConnection(int left, int right, Color color)
  {
    connections.addElement(new Connection(left, right, color));
  }

  public void clear() { connections.setSize(0); }

  class Connection
  {
    int left;
    int right;
    Color color = Color.gray;

    Connection(int left, int right, Color color)
    {
      this.left = left;
      this.right = right;
      this.color = color;
    }
  }
}
