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

package de.allerton.ltdiff.compare;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.beans.Customizer;
import java.beans.EventSetDescriptor;
import java.beans.MethodDescriptor;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.beans.PropertyDescriptor;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/*
 * This class provides a complete custom GUI for customizing the
 * Differencer Java Bean.
 */
public class DifferencerCustomizer extends JPanel implements Customizer
{
  private Differencer target;
  private JComboBox<String>     fgChooser;
  private JComboBox<String>     bgChooser;
  private JComboBox<String>     insert_color_chooser;
  private JComboBox<String>     delete_color_chooser;
  private JComboBox<String>     copy_color_chooser;
  private JComboBox<String>     multi_copy_color_chooser;
  private JComboBox<String>     up_sequence_color_chooser;
  private JComboBox<String>     rename_color_chooser;

  /*
   * Create instance of PropertyChangeSupport utility class
   */
  private PropertyChangeSupport support = new PropertyChangeSupport(this);

  /*
   *  The list of colors in the color chooser.
   */
  private String colorNames[] = { "", "white", "lightGray", "gray",
                                  "darkGray", "black", "red", "pink",
                                  "orange", "yellow", "green",
                                  "magenta", "cyan", "blue"};
  /*
   *  The corresponding Color objects for colors in the color chooser.
   */
  private Color colors[] = { null, Color.white, Color.lightGray,
                             Color.gray, Color.darkGray, Color.black,
                             Color.red, Color.pink, Color.orange,
                             Color.yellow, Color.green, Color.magenta,
                             Color.cyan, Color.blue};
  /*
   *  A customizer must have a null constructor
   */
  public DifferencerCustomizer()
  {
    setLayout(new BorderLayout());
  }

  private void
  add_field(String name, int alignment, JComboBox<String> chooser)
  {
    JPanel p = new JPanel();
    p.setLayout(new FlowLayout());
    p.add(new JLabel(name, alignment));
    fgChooser = new JComboBox<>(colorNames);
    fgChooser.setEditable(false);
    p.add(chooser);
    add("Center", p);
  }

  /*
   *  Sets the object to be customized.  Only call this method once,
   *  before the customizer has been added to any parent AWT container.
   */
  public void setObject(Object obj)
  {
    target = (Differencer)obj; // the bean to customize

    add_field("Foreground", JLabel.RIGHT, fgChooser);
    add_field("Background", JLabel.RIGHT, bgChooser);
    add_field("Insert Color", JLabel.RIGHT, insert_color_chooser);
    add_field("Delete Color", JLabel.RIGHT, delete_color_chooser);
    add_field("Copy Color", JLabel.RIGHT, copy_color_chooser);
    add_field("Multi Copy Color", JLabel.RIGHT, multi_copy_color_chooser);
    add_field("Up Sequence Color", JLabel.RIGHT, up_sequence_color_chooser);
    add_field("Rename Color", JLabel.RIGHT, rename_color_chooser);

    // initialize the foreground and background settings
    if (target != null)
      {
        Color fg = target.getForeground();
        Color bg = target.getBackground();
        Color insert_color = target.getInsertColor();
        Color delete_color = target.getDeleteColor();
        Color copy_color = target.getCopyColor();
        Color multi_copy_color = target.getMultipleCopyColor();
        Color up_sequence_color = target.getUpSequenceColor();
        Color rename_color = target.getRenameColor();

        boolean fgUninitialized = true;
        boolean bgUninitialized = true;
        boolean insert_color_uninitialized = true;
        boolean delete_color_uninitialized = true;
        boolean copy_color_uninitialized = true;
        boolean multi_copy_color_uninitialized = true;
        boolean up_sequence_color_uninitialized = true;
        boolean rename_color_uninitialized = true;

        int i = 0;
        while ((fgUninitialized ||
                bgUninitialized ||
                insert_color_uninitialized ||
                delete_color_uninitialized ||
                copy_color_uninitialized ||
                multi_copy_color_uninitialized ||
                up_sequence_color_uninitialized ||
                rename_color_uninitialized) &&
               i < colors.length)
          {
            if (fg != null && fg.equals(colors[i]))
              {
                fgChooser.setSelectedIndex(i);
                fgUninitialized = false;
              }
            if (bg != null && bg.equals(colors[i]))
              {
                bgChooser.setSelectedIndex(i);
                bgUninitialized = false;
              }
            if (insert_color != null && insert_color.equals(colors[i]))
              {
                insert_color_chooser.setSelectedIndex(i);
                insert_color_uninitialized = false;
              }
            if (delete_color != null && delete_color.equals(colors[i]))
              {
                delete_color_chooser.setSelectedIndex(i);
                delete_color_uninitialized = false;
              }
            if (copy_color != null && copy_color.equals(colors[i]))
              {
                copy_color_chooser.setSelectedIndex(i);
                copy_color_uninitialized = false;
              }
            if (multi_copy_color != null && multi_copy_color.equals(colors[i]))
              {
                multi_copy_color_chooser.setSelectedIndex(i);
                multi_copy_color_uninitialized = false;
              }
            if (up_sequence_color != null &&
                up_sequence_color.equals(colors[i]))
              {
                up_sequence_color_chooser.setSelectedIndex(i);
                up_sequence_color_uninitialized = false;
              }
            if (rename_color != null &&
                rename_color.equals(colors[i]))
              {
                rename_color_chooser.setSelectedIndex(i);
                rename_color_uninitialized = false;
              }
            i++;
          }
      }

    DifferencerItemListener itemListener = new DifferencerItemListener(this);
    fgChooser.addItemListener(itemListener);
    bgChooser.addItemListener(itemListener);
    insert_color_chooser.addItemListener(itemListener);
    delete_color_chooser.addItemListener(itemListener);
    copy_color_chooser.addItemListener(itemListener);
    multi_copy_color_chooser.addItemListener(itemListener);
    up_sequence_color_chooser.addItemListener(itemListener);
    rename_color_chooser.addItemListener(itemListener);
  }

  /*
   *  The preferred size of the custom property editor.
   */
  public Dimension getPreferredSize()
  {
    return new Dimension(200, 75);
  }

  /*
   *  This method should be called to update the target bean colors.
   */
  public void updateColors()
  {
    target.setForeground(colors[fgChooser.getSelectedIndex()]);
    target.setBackground(colors[bgChooser.getSelectedIndex()]);
    target.setInsertColor(colors[delete_color_chooser.getSelectedIndex()]);
    target.setDeleteColor(colors[delete_color_chooser.getSelectedIndex()]);
    target.setCopyColor(colors[copy_color_chooser.getSelectedIndex()]);
    target.setMultipleCopyColor(colors[copy_color_chooser.getSelectedIndex()]);
    target.setUpSequenceColor(colors[copy_color_chooser.getSelectedIndex()]);
  }

  /*
   *   Register a listener for the PropertyChange event.
   */
  public void addPropertyChangeListener(PropertyChangeListener l)
  {
    support.addPropertyChangeListener(l);
  }

  /*
   *   Remove a listener from the PropertyChange event.
   */
  public void removePropertyChangeListener(PropertyChangeListener l)
  {
    support.removePropertyChangeListener(l);
  }

  /*
   * Return "null" indicating that the information should be obtained
   * elsewhere.
   */
  public PropertyDescriptor[] getTargetPropertyInfo()
  {
    return (null);
  }

  /*
   * Return "null" indicating that the information should be obtained
   * elsewhere.
   */
  public EventSetDescriptor[] getTargetEventInfo()
  {
    return (null);
  }

  /*
   * Return "null" indicating that the information should be obtained
   * elsewhere.
   */
  public MethodDescriptor[] getTargetMethodInfo()
  {
    return (null);
  }
}

/*
 *  This class receives events for the choice components
 */
class DifferencerItemListener implements ItemListener
{
  DifferencerCustomizer customizer;

  public DifferencerItemListener(DifferencerCustomizer customizer)
  {
    this.customizer = customizer;
  }

  /*
   *  Call the customizer to update the colors.
   */
  public void itemStateChanged(ItemEvent e)
  {
    System.err.println(e);
    customizer.updateColors();
  }
}
