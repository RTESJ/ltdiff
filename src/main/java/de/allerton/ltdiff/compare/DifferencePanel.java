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
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;

import javax.swing.JPanel;

/*
 * This class is an extension to JPanel that provides the basic color
 * properties needed to display differences.
 */
public class DifferencePanel extends JPanel
{
  public static final int SUMMARY_VERTICAL_RATIO = 1;

  private Color _delete_color = Color.red;
  private Color _insert_color = Color.cyan;
  private Color _copy_color = Color.green;
  private Color _multiple_copy_color = Color.yellow;
  private Color _up_sequence_color = Color.white;
  private Color _rename_color = Color.magenta;
  private Color _rename_insert_color = Color.blue;

  /**
   *  Constructor
   */
  public DifferencePanel() { super(false); }

  /*
   * This is the access method for the delete color.
   */
  public Color getDeleteColor() { return _delete_color; }

  /*
   * This is the access method for the insert color.
   */
  public Color getInsertColor() { return _insert_color; }

  /*
   * This is the access method for the copy color.
   */
  public Color getCopyColor() { return _copy_color; }

  /*
   * This is the access method for the multiple color.
   */
  public Color getMultipleCopyColor() { return _multiple_copy_color; }

  /*
   * This is the access method for the up sequence color.
   */
  public Color getUpSequenceColor() { return _up_sequence_color; }

  /*
   * This is the access method for the rename color.
   */
  public Color getRenameColor() { return _rename_color; }

  /*
   * This is the access method for the rename insert color.
   */
  public Color getRenameInsertColor() { return _rename_insert_color; }

  /**
   * Set the delete color of the component.
   */
  public void setDeleteColor(Color color)
  {
    if (color != null)
      {
        Color old = getDeleteColor();
        _delete_color = color;
        firePropertyChange("deleteColor", old, color);
      }
  }

  /**
   * Set the insert color of the component.
   */
  public void setInsertColor(Color color)
  {
    if (color != null)
      {
        Color old = getInsertColor();
        _insert_color = color;
        firePropertyChange("insertColor", old, color);
      }
  }

  /**
   * Set the copy color of the component.
   */
  public void setCopyColor(Color color)
  {
    if (color != null)
      {
        Color old = getCopyColor();
        _copy_color = color;
        firePropertyChange("copyColor", old, color);
      }
  }

  /**
   * Set the multiple copy color of the component.
   */
  public void setMultipleCopyColor(Color color)
  {
    if (color != null)
      {
        Color old = getMultipleCopyColor();
        _multiple_copy_color = color;
        firePropertyChange("multipleCopyColor", old, color);
      }
  }

  /**
   * Set the up sequence color of the component.
   */
  public void setUpSequenceColor(Color color)
  {
    if (color != null)
      {
        Color old = getUpSequenceColor();
        _up_sequence_color = color;
        firePropertyChange("upSequenceColor", old, color);
      }
  }

  /**
   * Set the rename color of the component.
   */
  public void setRenameColor(Color color)
  {
    if (color != null)
      {
        Color old = getRenameColor();
        _rename_color = color;
        firePropertyChange("renameColor", old, color);
      }
  }

  /**
   * Set the rename insert color of the component.
   */
  public void setRenameInsertColor(Color color)
  {
    if (color != null)
      {
        Color old = getRenameInsertColor();
        _rename_insert_color = color;
        firePropertyChange("renameInsertColor", old, color);
      }
  }

  protected void writeColor(ObjectOutput out, Color color) throws IOException
  {
    if (color == null)  out.writeInt(0);
    else                out.writeInt(color.getRGB());
  }

  protected Color readColor(ObjectInput in)
       throws IOException, ClassNotFoundException
  {
    int code = in.readInt();
    if (code != 0) return new Color(code);
    else return null;
  }
}
