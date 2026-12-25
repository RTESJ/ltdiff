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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import javax.swing.BorderFactory;
import javax.swing.JTextArea;

import de.allerton.ltdiff.util.Constrain;

/*
 * NOTE: LineDifferenceBar should implement Externalizable for explicit
 * serialization of the bean when versioning and serialization functionality
 * is needed.
 */
public class LineDifferenceBar extends DifferencePanel
{
  private LineRangeBar _left;
  private LineConnectBar _middle;
  private LineRangeBar _right;

  /**
   *  Constructor support method
   */
  LineRangeBar create_bar(int x_pos, int width, int left, int right)
  {
    LineRangeBar bar = new LineRangeBar();

    add(bar);
    new Constrain(this, bar, x_pos, 1, width, 3,
                  GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                  0, 0, 2, left, 2, right);
    return bar;
  }

  /**
   *  Constructor
   */
  public LineDifferenceBar()
  {
    super();
    setBorder(BorderFactory.createEtchedBorder());
    setLayout(new GridBagLayout());

    _left = create_bar(1, 1, 2, 0);
    _middle = new LineConnectBar();
    add(_middle);
    new Constrain(this, _middle, 2, 1, 1, 3,
                  GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 0, 2, 0);
    _right = create_bar(3, 1, 0, 2);
    addMouseListener(new DownListener());
    addMouseMotionListener(new DragListener());
  }

  /**
   * Set the foreground color of the component.
   */
  public void setForeground(Color color)
  {
    super.setForeground(color);
    if ((_left != null) && (color != null) && color.equals(getForeground()))
      {
        _left.setForeground(color);
        _middle.setForeground(color);
        _right.setForeground(color);
        repaint();
      }
  }

  /**
   * Set the background color of the component.
   */
  public void setBackground(Color color)
  {
    super.setBackground(color);
    if ((_left != null) && (color != null) && color.equals(getBackground()))
      {
        _left.setBackground(color);
        _middle.setBackground(color);
        _right.setBackground(color);
        repaint();
      }
  }

  /**
   * Set the delete color of the component.
   */
  public void setDeleteColor(Color color)
  {
    super.setDeleteColor(color);
    if ((color != null) && color.equals(getDeleteColor()))
      {
        _left.setDeleteColor(color);
        _middle.setDeleteColor(color);
        _right.setDeleteColor(color);
        repaint();
      }
  }

  /**
   * Set the insert color of the component.
   */
  public void setInsertColor(Color color)
  {
    super.setInsertColor(color);
    if ((color != null) && color.equals(getInsertColor()))
      {
        _left.setInsertColor(color);
        _middle.setInsertColor(color);
        _right.setInsertColor(color);
        repaint();
      }
  }

  /**
   * Set the copy color of the component.
   */
  public void setCopyColor(Color color)
  {
    super.setCopyColor(color);
    if ((color != null) && color.equals(getCopyColor()))
      {
        _left.setCopyColor(color);
        _middle.setCopyColor(color);
        _right.setCopyColor(color);
        repaint();
      }
  }

  /**
   * Set the multiple copy color of the component.
   */
  public void setMultipleCopyColor(Color color)
  {
    super.setMultipleCopyColor(color);
    if ((color != null) && color.equals(getMultipleCopyColor()))
      {
        _left.setMultipleCopyColor(color);
        _middle.setMultipleCopyColor(color);
        _right.setMultipleCopyColor(color);
        repaint();
      }
  }

  /**
   * Set the up sequence color of the component.
   */
  public void setUpSequenceColor(Color color)
  {
    super.setUpSequenceColor(color);
    if ((color != null) && color.equals(getUpSequenceColor()))
      {
        _left.setUpSequenceColor(color);
        _middle.setUpSequenceColor(color);
        _right.setUpSequenceColor(color);
        repaint();
      }
  }

  /**
   * Set the rename color of the component.
   */
  public void setRenameColor(Color color)
  {
    super.setRenameColor(color);
    if ((color != null) && color.equals(getRenameColor()))
      {
        _left.setRenameColor(color);
        _middle.setRenameColor(color);
        _right.setRenameColor(color);
        repaint();
      }
  }

  /**
   * Set the rename insert color of the component.
   */
  public void setRenameInsertColor(Color color)
  {
    super.setRenameInsertColor(color);
    if ((color != null) && color.equals(getRenameInsertColor()))
      {
        _left.setRenameInsertColor(color);
        _middle.setRenameInsertColor(color);
        _right.setRenameInsertColor(color);
        repaint();
      }
  }

  /**
   * Fetch the editor contained in this panel
   */
  public LineRangeBar getLeft() { return _left; }

  /**
   * Fetch the editor contained in this panel
   */
  public LineRangeBar getRight() { return _right; }

  int _max_length = 10;

  public void initialize(JTextArea base_text, JTextArea variant_text)
  {
    _left.initialize(base_text, getDeleteColor());
    _middle.initialize(base_text, variant_text);
    _right.initialize(variant_text, getInsertColor());
    _max_length = Math.max(_left.getLineCount(), _right.getLineCount());
    repaint();
  }

  public void display(DifferenceMapper mapper)
  {
    DifferenceMapper.MapperRanges base = mapper.getBaseRanges();
    DifferenceMapper.MapperRanges variant = mapper.getVariantRanges();

    _left.display(base, getDeleteColor());
    try { _middle.display(base, variant); }
    catch (Throwable error) {}
    _right.display(variant, getInsertColor());
    repaint();
  }

  private int _last_mouse_y = 0;
  private Object semaphore = new Object();

  /**
   *
   */
  class DownListener extends MouseAdapter
  {
    public void mousePressed(MouseEvent event)
    {
      synchronized (semaphore) { _last_mouse_y = event.getY(); }
    }
  }

  /**
   *
   */
  private class DragListener extends MouseMotionAdapter
  {
    public void mouseDragged(MouseEvent event)
    {
      synchronized (semaphore)
        {
          int ratio = SUMMARY_VERTICAL_RATIO;
          int y = event.getY();
          int base = _left.getScrollBase();
          int new_base = base + (_last_mouse_y - y) / ratio;
          // Could also be getRight() since they both have the same size.
          int limit = _max_length - getLeft().getHeight() / ratio;
          if (new_base > limit) new_base = limit;
          // no else before the if since limit can be negative!
          if (new_base < 0) new_base = 0;
          _left.setScrollBase(new_base);
          _middle.setScrollBase(new_base);
          _right.setScrollBase(new_base);
          _last_mouse_y = y;
          if (base != new_base) repaint();
        }
    }
  }
}
