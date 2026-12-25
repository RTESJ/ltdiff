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
import java.util.NoSuchElementException;

public class RangeBar extends DifferencePanel
{
  private Ranges ranges;

  /*
   * Used for versioning in explicit serialization of the bean.
   * Get the serialVersionUID by executing the JDK tool serialver on the
   * bean class file.
   */
  private final static long serialVersionUID = 0L;
  private final static int versionNum = 1;

  RangeBar(int point, Color color)
  {
    super();
    ranges = new Ranges(point, color);
  }

  RangeBar(int point) { this(point, Color.red); }

  RangeBar() { this(0, Color.red); }

  /**
   * This method draws the outline and colors the ranges.
   */
  public synchronized void paint(Graphics g)
  {
    Dimension size = getSize();

    try
      {
        float ratio = (((float)size.height) / ranges.getLengthOf());

        for (int i = 0, last = 0; i < ranges.size(); i++)
          {
            int current = ranges.getPointAt(i);
            int start = Math.round(last * ratio);
            int end = Math.round(current * ratio);

            if ((start + 1) < end)
              {
                g.setColor(getForeground());
                g.drawRect(1, start, size.width - 2, end);

                g.setColor((Color)ranges.getPropertyAt(i));
                g.fillRect(1, start + 1, size.width - 2, end - 1);
              }
            else if ((start & 1) == 1) // is odd
              {
                int midpoint = Math.round((size.width - 2) / 2);
                g.setColor(getForeground());
                g.drawLine(1, start, midpoint, start);

                g.setColor((Color)ranges.getPropertyAt(i));
                g.drawLine(midpoint, start, size.width - 2, start);
              }
            else
              {
                int midpoint = Math.round((size.width - 2) / 2);
                g.setColor((Color)ranges.getPropertyAt(i));
                g.drawLine(1, start, midpoint, start);

                g.setColor(getForeground());
                g.drawLine(midpoint, start, size.width - 2, start);
              }
            last = current;
          }

        g.setColor(getForeground());
        g.drawRect(0, 0, size.width, size.height);
      }
    catch (NoSuchElementException e)
      {
        g.setColor(Color.red);
        g.fillRect(1, 1, size.width - 2, size.height - 2);

        g.setColor(getForeground());
        g.drawRect(0, 0, size.width, size.height);
      }
  }

  public void initialize(DifferenceMapper.MapperRanges model, int
                         length, Color default_color)
  {
    ranges.clear();
    addRange(0, length, -1, getBackground().darker());

    for (int i = model.getSequenceEnd(0), start = 0, size = model.getSizeOf();
         i < size;
         i = model.getSequenceEnd(i + 1))
      {
        DifferenceMapper.Translator
          current = (DifferenceMapper.Translator)model.getPropertyAt(i);
        int end = model.getPointAt(i);
        int level = model.getLevelAt(i);

        if (current == null)
          addRange(start, end, 1, default_color);
        else switch (current.getType())
          {
          case DifferenceMapper.COPY_BLOCK:
            addRange(start, end, level, getCopyColor());                break;
          case DifferenceMapper.UP_BLOCK:
            addRange(start, end, level, getUpSequenceColor());          break;
          case DifferenceMapper.MULTIPLE_COPY:
            addRange(start, end, level, getMultipleCopyColor());        break;
          default:
          }

        start = model.getPointAt(i);
      }
    repaint();
  }

  public void addRange(int lower, int upper, int level, Color color)
  {
    ranges.addRange(lower, upper, level, color);
  }
}
