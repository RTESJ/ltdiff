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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/compare/LineConnectBar.java.rca $
 * $Revision: 1.12 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:05:58 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff.compare;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.NoSuchElementException;
import java.util.Vector;

import javax.swing.JTextArea;
import javax.swing.text.BadLocationException;

public class LineConnectBar extends DifferencePanel
{
  private Vector connections = new Vector();
  private JTextArea _base_text;
  private JTextArea _variant_text;
  private int _scroll_base;

  public LineConnectBar() { super(); }

  public void initialize(JTextArea base_text, JTextArea variant_text)
  {
    connections.setSize(0);
    _base_text = base_text;
    _variant_text = variant_text;
  }

  public void display(DifferenceMapper.MapperRanges base,
                      DifferenceMapper.MapperRanges variant)
    throws BadLocationException
  {
    for (int i = 0, start = 0, size = variant.getSizeOf(); i < size; i++)
      {
        int j = variant.getSequenceEnd(i);
        DifferenceMapper.Translator
          from = (DifferenceMapper.Translator)variant.getPropertyAt(i),
          to = (DifferenceMapper.Translator)variant.getPropertyAt(i = j);

        if (from.getType() != DifferenceMapper.RENAME_INSERT)
          {
            int end = variant.getPointAt(i);
            int level = variant.getLevelAt(i);
            int variant_start = _variant_text.getLineOfOffset(start);
            int variant_end = _variant_text.getLineOfOffset(end);

            if ((from != null) && (to != null))
              {
                Color color = null;
                int base_start =
                  _base_text.getLineOfOffset(from.translate(start));
                int base_end = _base_text.getLineOfOffset(to.translate(end));

                switch (from.getType())
                  {
                  case DifferenceMapper.COPY_BLOCK:
                    color = getCopyColor();                     break;
                  case DifferenceMapper.UP_BLOCK:
                    color = getForeground();                    break;
                  case DifferenceMapper.MULTIPLE_COPY:
                    color = getMultipleCopyColor();             break;
                  case DifferenceMapper.RENAME:
                    color = getRenameColor();                   break;
                  default:
                  }
                addConnection(base_start, variant_start, color);
                addConnection(base_end + 1, variant_end + 1, color);
              }
          }
        start = variant.getPointAt(i);
      }
    repaint();
  }

  public int getScrollBase() { return _scroll_base; }

  public void setScrollBase(int value) { _scroll_base = value; }

  /*
   * Implement minimum size method.
   */
  public Dimension getMinimumSize() { return new Dimension(20, 40); }

  /*
   * Implement preferred size method.
   */
  public Dimension getPreferredSize() { return getMinimumSize(); }

  /**
   * This method draws the background and colors the connections.
   */
  public synchronized void paint(Graphics g)
  {
    Dimension size = getSize();
    g.setColor(getBackground());
    g.drawRect(0, 0, size.width, size.height);

    if ((size.width > 2) && (size.height > 2))
      try
        {
          int ratio = SUMMARY_VERTICAL_RATIO;

          for (int i = 0; i < connections.size(); i++)
            {
              Connection current = (Connection)connections.elementAt(i);

              g.setColor(current.color);
              g.drawLine(0,
                         (current.left - _scroll_base) * ratio,
                         size.width - 1,
                         (current.right - _scroll_base) * ratio);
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
