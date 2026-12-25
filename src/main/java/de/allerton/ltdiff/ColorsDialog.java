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

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import de.allerton.ltdiff.Configuration.Highlight;

/**
 * Lets the user choose the highlight colors.  Each kind of text is a
 * button in its color, which opens a color chooser.  The open tabs show
 * a new color at once; Save keeps the colors in ~/.ltdiff, and Cancel
 * goes back to the colors from before.
 */
class ColorsDialog extends JDialog
{
  private static final long serialVersionUID = 1L;

  private final Configuration _configuration = Configuration.get();

  /** The colors when the dialog opened, for Cancel. */
  private final Map<Highlight, Color> _before = _configuration.getColors();

  private final Map<Highlight, JButton> _samples = new EnumMap<>(Highlight.class);

  ColorsDialog(Frame owner)
  {
    super(owner, Differencer.label("action.colors", "Highlight colors"), true);
    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
    addWindowListener(new WindowAdapter()
      {
        public void windowClosing(WindowEvent event) { cancel(); }
      });

    JPanel samples = new JPanel(new GridLayout(0, 1, 0, 4));
    samples.setBorder(new EmptyBorder(10, 10, 6, 10));
    for (Highlight kind : Highlight.values())
      {
        JButton sample = new JButton(kind.label());
        sample.setToolTipText(Differencer.label("label.choose_color",
                                                "Choose a color"));
        sample.setForeground(Color.black);
        sample.setFocusPainted(false);
        sample.addActionListener(event -> choose(kind));
        _samples.put(kind, sample);
        samples.add(sample);
      }

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    buttons.add(button(Differencer.label("action.default", "Default"),
                       this::standard));
    buttons.add(button(Differencer.label("action.cancel", "Cancel"),
                       this::cancel));
    JButton save = button(Differencer.label("action.save", "Save"), this::save);
    buttons.add(save);
    getRootPane().setDefaultButton(save);

    getContentPane().add(samples, BorderLayout.CENTER);
    getContentPane().add(buttons, BorderLayout.SOUTH);
    showColors();
    pack();
    setLocationRelativeTo(owner);
  }

  private static JButton button(String text, Runnable action)
  {
    JButton button = new JButton(text);
    button.addActionListener(event -> action.run());
    return button;
  }

  /** Paints each sample in the color of its kind. */
  private void showColors()
  {
    _samples.forEach((kind, sample) ->
                     sample.setBackground(_configuration.getColor(kind)));
  }

  /** Shows the configured colors in the samples and in all open tabs. */
  private void changed()
  {
    showColors();
    DiffWindow.recolorAll();
  }

  private void choose(Highlight kind)
  {
    Color color = JColorChooser.showDialog(this, kind.label(),
                                           _configuration.getColor(kind));
    if (color == null) return;
    _configuration.setColor(kind, color);
    changed();
  }

  /** Sets every color back to the standard one. */
  private void standard()
  {
    for (Highlight kind : Highlight.values())
      _configuration.setColor(kind, kind.standard);
    changed();
  }

  private void cancel()
  {
    _configuration.setColors(_before);
    changed();
    dispose();
  }

  private void save()
  {
    try
      {
        _configuration.save();
        dispose();
      }
    catch (IOException e)
      {
        JOptionPane.showMessageDialog(this,
                                      Differencer.label("label.cannot_save",
                                                        "Cannot save") + " " +
                                      _configuration.getFile() + ": " +
                                      e.getMessage(),
                                      "ltdiff", JOptionPane.ERROR_MESSAGE);
      }
  }
}
