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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/Constrain.java.rca $
 * $Revision: 1.13 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:05:32 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff.util;

import java.awt.Component;
import java.awt.Container;
import java.awt.GridBagConstraints;
import java.awt.Insets;

public class Constrain extends GridBagConstraints
{
  public Constrain(Container parent, Component child,
                   int grid_x, int grid_y, int grid_width, int grid_height,
                   int fill, int anchor, double weight_x, double weight_y,
                   int top, int left, int bottom, int right)
  {
    super();
    gridx = grid_x;             gridy = grid_y;
    gridwidth = grid_width;     gridheight = grid_height;
    this.fill = fill;           this.anchor = anchor;
    weightx = weight_x;         weighty = weight_y;

    if ((top > 0) || (left > 0) || (bottom > 0) || (right > 0))
      insets = new Insets(top, left, bottom, right);

    // ((GridBagLayout)parent.getLayout()).setConstraints(child, this);
    parent.add(child, this);
  }

  public Constrain(Container parent, Component child,
                   int grid_x, int grid_y, int grid_width, int grid_height,
                   int fill, int anchor, double weight_x, double weight_y)
  {
    super();
    gridx = grid_x;             gridy = grid_y;
    gridwidth = grid_width;     gridheight = grid_height;
    this.fill = fill;           this.anchor = anchor;
    weightx = weight_x;         weighty = weight_y;

    // ((GridBagLayout)parent.getLayout()).setConstraints(child, this);
    parent.add(child, this);
  }

  public Constrain(Container parent, Component child,
                   int grid_x, int grid_y, int grid_width, int grid_height)
  {
    super();
    gridx = grid_x;             gridy = grid_y;
    gridwidth = grid_width;     gridheight = grid_height;

    // ((GridBagLayout)parent.getLayout()).setConstraints(child, this);
    parent.add(child, this);
  }
}
