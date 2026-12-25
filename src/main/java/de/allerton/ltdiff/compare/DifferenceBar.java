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

import javax.swing.BorderFactory;

import de.allerton.ltdiff.util.Constrain;

/*
 * NOTE: DifferenceBar should implement Externalizable for explicit
 * serialization of the bean when versioning and serialization functionality
 * is needed.
 */
public class DifferenceBar extends DifferencePanel
{
  private RangeBar _left;
  private ConnectBar _middle;
  private RangeBar _right;

  private int _length = 0;

  /**
   *  Constructor support method
   */
  RangeBar create_bar(int x_pos, int width, int left, int right)
  {
    RangeBar bar = new RangeBar();

    add(bar);
    new Constrain(this, bar, x_pos, 1, width, 3,
                  GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                  0, 0, 2, left, 2, right);
    return bar;
  }

  /**
   *  Constructor
   */
  public DifferenceBar()
  {
    super();
    setBorder(BorderFactory.createEtchedBorder());
    setLayout(new GridBagLayout());

    _left = create_bar(1, 1, 2, 0);
    _middle = new ConnectBar();
    add(_middle);
    new Constrain(this, _middle, 2, 1, 2, 3,
                  GridBagConstraints.BOTH, GridBagConstraints.CENTER,
                  1.0, 1.0, 2, 0, 2, 0);
    _right = create_bar(4, 1, 0, 2);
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
   * Fetch the editor contained in this panel
   */
  public RangeBar getLeft() { return _left; }

  /**
   * Fetch the editor contained in this panel
   */
  public RangeBar getRight() { return _right; }

  public int getLength() { return _length; }

  private void colorBackToBase(Color color, int level,
                               int base_start, int base_end,
                               int alt_start, int alt_end)
  {
    _left.addRange(base_start, base_end, level, color);
    _middle.addConnection(base_start, alt_start, color);
    _middle.addConnection(base_end, alt_end, color);
  }

  public void initialize(DifferenceMapper mapper)
  {
    DifferenceMapper.MapperRanges base = mapper.getBaseRanges();
    DifferenceMapper.MapperRanges variant = mapper.getVariantRanges();

    _length = mapper.getLimit();

    _left.initialize(base, _length, getDeleteColor());
    _middle.initialize(base, variant, _length);
    _right.initialize(variant, _length, getInsertColor());
    repaint();
  }
}
