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
