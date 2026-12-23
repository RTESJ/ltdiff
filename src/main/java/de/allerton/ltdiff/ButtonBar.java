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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/ButtonBar.java.rca $
 * $Revision: 2.10 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:05:29 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import de.allerton.ltdiff.util.Constrain;

public class ButtonBar extends JPanel
{
  // Attributes
  private ResourceBundle _resources = 
    ResourceBundle.getBundle("de.allerton.ltdiff.Resources");

  protected ButtonBar()
  {
    super();
    setLayout(new GridBagLayout());
    setBorder(new EmptyBorder(2, 2, 2, 2));
  }

  protected JButton addLocalizedButton(String name, int index)
  {
    JButton button = new JButton(_resources.getString(name));
    new Constrain(this, button, index, 0, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 0, 2, 2, 2, 2);
    return button;
  }

  protected JButton addButton(String name, int index)
  {
    JButton button = new JButton(name);
    new Constrain(this, button, index, 0, 1, 1,
                  GridBagConstraints.NONE, GridBagConstraints.CENTER,
                  1.0, 0, 2, 2, 2, 2);
    return button;
  }
}
