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

public class ConnectBar extends DifferencePanel
{
  private ArrayList<Connection> connections = new ArrayList<>();
  private int _extent = 1;

  /*
   * Used for versioning in explicit serialization of the bean.
   * Get the serialVersionUID by executing the JDK tool serialver on the
   * bean class file.
   */
  private final static long serialVersionUID = 0L;
  private final static int versionNum = 1;

  public ConnectBar() { super(); }

  public void initialize(DifferenceMapper.MapperRanges base,
                         DifferenceMapper.MapperRanges variant,
                         int extent)
  {
    _extent = extent;
    connections.clear();

    for (int i = 0, start = 0, size = variant.getSizeOf(); i < size; i++)
      {
        int j = variant.getSequenceEnd(i);
        DifferenceMapper.Translator
          from = (DifferenceMapper.Translator)variant.getPropertyAt(i),
          to = (DifferenceMapper.Translator)variant.getPropertyAt(i = j);

        int end = variant.getPointAt(i);
        int level = variant.getLevelAt(i);

        if ((from != null) && (to != null))
          {
            Color color = null;
            int base_start = from.translate(start);
            int base_end = to.translate(end);

            switch (from.getType())
              {
              case DifferenceMapper.COPY_BLOCK:
                color = getCopyColor();                 break;
              case DifferenceMapper.UP_BLOCK:
                color = getUpSequenceColor();           break;
              case DifferenceMapper.MULTIPLE_COPY:
                color = getMultipleCopyColor();         break;
              default:
              }
            addConnection(base_start, start, color);
            addConnection(base_end, end, color);
          }

        start = variant.getPointAt(i);
      }
    repaint();
  }

  /*
   * Implement minimum size method.
   */
  public Dimension getMinimumSize() { return new Dimension(20, 40); }

  /*
   * Implement preferred size method.
   */
  public Dimension getPreferredSize() { return getMinimumSize(); }

  /**
   * This method draws the backround and colors the connections.
   */
  public synchronized void paint(Graphics g)
  {
    Dimension size = getSize();
    g.setColor(getBackground());
    g.drawRect(0, 0, size.width, size.height);

    if ((size.width > 2) && (size.height > 2))
      try
      {
        float ratio = (((float)size.height) / _extent);

        for (int i = 0; i < connections.size(); i++)
          {
            Connection current = connections.get(i);

            g.setColor(current.color);
            g.drawLine(0, (int)(current.left * ratio),
                       size.width - 1, (int)(current.right * ratio));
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
