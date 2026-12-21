/************************************************************************
 *                                                                      *
 * This file is part of the de.allerton.ltdiff package.         *
 *                                                                      *
 * Any use without the author's permission is prohibited.               *
 *                                                                      *
 * Copyright James J. Hunt 1997--2009                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/
/*
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/SelectableLabel.java.rca $
 * $Revision: 1.9 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:05:53 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff;

import java.awt.Graphics;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.UIManager;

public class SelectableLabel extends JLabel
{
  /**
   * Whether or not the item that was last configured is selected.
   */
  private boolean _selected;

  public boolean isSelected() { return _selected; }
  
  public void setSelected(boolean value) { _selected = value; }

  /**
   * paint is subclassed to draw the background correctly.  JLabel
   * currently does not allow backgrounds other than white, and it
   * will also fill behind the icon.  Something that isn't desirable.
   */
  public void paint(Graphics g)
  {
    if (_selected)
      g.setColor(UIManager.getColor("Tree.selectionBackground"));
    else
      g.setColor(getBackground());

    // clear background
    Icon currentIcon = getIcon();
    if ((currentIcon != null) && (getText() != null))
      {
        int offset = currentIcon.getIconWidth() + getIconTextGap();
        g.fillRect(offset, 0, getWidth() - 1 - offset, getHeight() - 1);
      }
    else
      g.fillRect(0, 0, getWidth() - 1, getHeight() - 1);

    super.paint(g);
  }
}
