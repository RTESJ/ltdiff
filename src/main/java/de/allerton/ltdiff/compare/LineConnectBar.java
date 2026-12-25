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

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.NoSuchElementException;

import javax.swing.JTextArea;
import javax.swing.text.BadLocationException;

public class LineConnectBar extends DifferencePanel
{
  private ArrayList<Connection> connections = new ArrayList<>();
  private JTextArea _base_text;
  private JTextArea _variant_text;
  private int _scroll_base;

  public LineConnectBar() { super(); }

  public void initialize(JTextArea base_text, JTextArea variant_text)
  {
    connections.clear();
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
              Connection current = connections.get(i);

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
    connections.add(new Connection(left, right, color));
  }

  public void clear() { connections.clear(); }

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
