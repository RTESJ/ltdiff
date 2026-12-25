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
