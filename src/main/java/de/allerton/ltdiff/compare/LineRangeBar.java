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
import java.awt.Point;
import java.util.ArrayList;
import java.util.NoSuchElementException;

import javax.swing.JTextArea;
import javax.swing.text.BadLocationException;

public class LineRangeBar extends DifferencePanel
{
  private Ranges _ranges;
  private ArrayList<Line> _lines;
  private int _scroll_base = 0;

  LineRangeBar()
  {
    super();
    _ranges = new Ranges(0, Color.blue);
    _lines = new ArrayList<>();
  }

  public int getLineCount() { return _lines.size(); }

  public int getScrollBase() { return _scroll_base; }

  public void setScrollBase(int value) { _scroll_base = value; }

  /**
   * This method draws the outline and colors the ranges.
   */
  public synchronized void paint(Graphics g)
  {
    Dimension size = getSize();

    try
      {
        Color no_text = getBackground().brighter();
        int length = _lines.isEmpty() ? 1 : _lines.size();
        // int ratio = Math.max(1, size.height / length);
        int end = 0, ratio = SUMMARY_VERTICAL_RATIO;
        int limit = Math.min(_lines.size(),
                             size.height / ratio + _scroll_base);

        g.setColor(no_text);
        g.fillRect(0, 0, size.width, size.height);

        for (int i = _scroll_base, range = 0; i < limit; i++)
          {
            int current = _ranges.getPointAt(range);
            Line line = (Line)_lines.get(i);
            int line_length = line.getLength();
            int line_position = line.getPosition();
            int line_limit = line_position + line_length;
            int line_end = Math.min(size.width - 2, line_length / 2 + 1);
            int start = (i - _scroll_base) * ratio;
            end = start + ratio;

            g.setColor((Color)_ranges.getPropertyAt(range));
            g.fillRect(1, start, line_end, end);
            for (; current < line_limit;)
              {
                int line_start = 1 + (current - line_position) / 2;
                current = _ranges.getPointAt(++range);
                if (line_start < line_end)
                  {
                    g.setColor((Color)_ranges.getPropertyAt(range));
                    g.fillRect(line_start, start, line_end, end);
                  }
              }
            g.setColor(no_text);
            g.fillRect(line_end + 1, start, size.width, end);
          }
        g.fillRect(0, end + 1, size.width, size.height);
        if ((end + 1) < size.height)
          {
            g.setColor(getBackground());
            g.fillRect(0, end + 1, size.width, size.height);
          }
      }
    catch (NoSuchElementException e)
      {
        g.setColor(getBackground());
        g.fillRect(0, 0, size.width, size.height);
      }
  }

  public synchronized void initialize(JTextArea text, Color default_color)
  {
    int count = text.getLineCount();
    _lines.clear();
    _ranges.clear();
    addRange(0, text.getText().length(), -1, default_color);
    for (int index = 0; index < count; index++)
      try
        {
          _lines.add(new Line(text.getLineStartOffset(index),
                              text.getLineEndOffset(index)));
        }
      catch (BadLocationException bad) { _lines.add(new Line(-1, 0)); }
    repaint();
  }

  public void display(DifferenceMapper.MapperRanges model, Color default_color)
  {
    int length =
      (_ranges.size() == 0) ? 0 : _ranges.getPointAt(_ranges.size() - 1);
    _ranges.clear();
    addRange(0, length, -1, getBackground().brighter());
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
            addRange(start, end, level, getForeground());               break;
          case DifferenceMapper.MULTIPLE_COPY:
            addRange(start, end, level, getMultipleCopyColor());        break;
          case DifferenceMapper.RENAME:
            addRange(start, end, level, getRenameColor());              break;
          case DifferenceMapper.RENAME_INSERT:
            addRange(start, end, level, getRenameInsertColor());        break;
          default:
          }

        start = model.getPointAt(i);
      }
    repaint();
  }

  public void addRange(int lower, int upper, int level, Color color)
  {
    _ranges.addRange(lower, upper, level, color);
  }

  public int pointToPosition(Point point)
  {
    Dimension size = getSize();
    if (_lines.isEmpty()) return 0;
    else
      {
        int length = _lines.size();
        // int ratio = Math.max(1, size.height / length);
        int ratio = SUMMARY_VERTICAL_RATIO;
        int index = (point.y + _scroll_base - 1) / ratio;
        Line line =
          (Line)_lines.get((index < _lines.size()) ? index : length - 1);
        int offset = Math.min(line.getLength(), point.x * 2) - 1;
        return line.getPosition() + offset;
      }
  }

  /*
   * Implement minimum size method.
   */
  public Dimension getMinimumSize() { return new Dimension(20, 20); }

  /*
   * Implement preferred size method.
   */
  public Dimension getPreferredSize() { return new Dimension(20, 80); }

  private class Line
  {
    private int _position = 0;
    private int _length = 0;
    public Line(int start, int end)
    {
      _position = start;
      _length = end - start;
    }
    public int getLength() { return _length; }
    public void setLength(int value) { _length = value; }
    public int getPosition() { return _position; }
    public void setPosition(int value) { _position = value; }
  }
}
