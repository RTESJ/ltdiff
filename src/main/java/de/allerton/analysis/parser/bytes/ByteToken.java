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

package de.allerton.analysis.parser.bytes;

import de.allerton.analysis.parser.TokenLexer;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.ChunkList;

public class ByteToken implements Atom
{
  /**
   * This variable holds the position of the current token.
   */
  protected int _position = -1;

  /**
   * This variable holds the line number of the current token.
   */
  protected int _line = -1;

  /**
   * This variable holds the column of the current token in its line.
   */
  protected int _column = -1;

  /**
   * This variable holds the label of the current token.
   */
  protected String _text = null;

  public ByteToken() {}
  public ByteToken(String text) { setText(text); }

  public void setPosition(int position) { _position = position; }
  public void setLine(int line) { _line = line;}
  public void setColumn(int column) { _column = column; }
  public void setText(String text) { _text = text.intern(); }

  ChunkList.Chunk _owner = null;
  public ChunkList.Chunk getOwner() { return _owner; }
  public void setOwner(ChunkList.Chunk value) { _owner = value; }

  public int getPosition() { return _position; }
  public int getIndex() { return (_owner == null) ? -1 : _owner.getIndex(); }
  public int getEndPosition()
  {
    if (_text == null) return _position;
    else return _position + _text.length();
  }
  public int getColumn() { return _column; }
  public int getLine() { return _line; }
  public String getText() { return _text; }

  public int getLength() { return _text.length(); }
  public int hashCode() { return _text.hashCode(); }

  public int getDepth() { return 0; }

  public int getType() { return 0; }

  private boolean _is_terminator = false;
  public void setTerminator(boolean value) { _is_terminator = value; }
  public boolean isTerminator() { return _is_terminator; }

  public boolean isGroupStart() { return false; }
  public int getBalanceType() { return TokenLexer.BALANCE_DEFAULT; }
  public Atom getParent() { return null; }

  public Atom findBalanceAtom() { return null; }

  public boolean isFirst() { return false; }
  public boolean isLast() { return false; }

  public boolean equals(Atom label)
  {
    return ((label instanceof ByteToken) &&
            (_text == ((ByteToken)label)._text));
  }

  public String toString()
  {
    return "{\"" + getText() + "\", <" + getType() + ">, " +
      _line + " " + _column + " " + _position + "}";
  }
}
