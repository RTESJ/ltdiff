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
