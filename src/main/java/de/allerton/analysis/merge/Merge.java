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

package de.allerton.analysis.merge;

import java.io.PrintStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import de.allerton.analysis.language.Language;
import de.allerton.analysis.parser.Definition;
import de.allerton.analysis.parser.Reference;
import de.allerton.analysis.parser.Scope;
import de.allerton.analysis.parser.SymbolTable;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;
import de.allerton.util.Chain;

/**
 * This class is used to represent the difference between two file.
 */

public class Merge extends Chain implements Serializable
{
  public final static boolean LEFT = true;
  public final static boolean RIGHT = false;

  private ChunkList.Chunk[] _base;
  private ChunkList.Chunk[] _left_variant;
  private ChunkList.Chunk[] _right_variant;

  public Merge(ChunkList.Chunk[] base,
               ChunkList.Chunk[] left_variant,
               ChunkList.Chunk[] right_variant)
  {
    _base = base;
    _left_variant = left_variant;
    _right_variant = right_variant;
  }

  /** The names that follow the conflict markers, or null for none. */
  private String _left_label, _base_label, _right_label;

  /**
   * Names the left variant, the base, and the right variant in the
   * conflict markers that print writes; null leaves a marker bare.
   */
  public void setLabels(String left, String base, String right)
  {
    _left_label = left;
    _base_label = base;
    _right_label = right;
  }

  /**
   * Writes the merge.  A conflict is written as git writes one in its
   * diff3 style: the left text after "<<<<<<<", the base text after
   * "|||||||", the right text after "=======", and ">>>>>>>" at its end,
   * each marker on a line of its own and followed by its label, if any.
   * Where one side deleted text that the other changed, the side that
   * deleted it is empty.  The conflict still begins and ends with its
   * tokens, not with whole lines.
   */
  public void print(PrintStream stream)
  {
    if (_base_source != null)
      {
        TextWriter writer = new TextWriter(stream);
        for (Block element = (Block)getFirst();
             element != null;
             element = (Block)element.getNext())
          element.write(writer);
        writer.finish();
      }
    else
      {
        int column = 0;
        for (Block element = (Block)getFirst();
             element != null;
             element = (Block)element.getNext())
          column = element.print(stream, column);
      }
  }

  /**
   * The texts that the tokens of the base and of the variants were read
   * from, as SourceStream gives them; null while unknown.
   */
  private String _base_source, _left_source, _right_source;

  /**
   * Gives the texts of the base, the left variant, and the right variant,
   * as SourceStream.normalize gives them, so that print copies what lies
   * between the tokens, such as tabs, rather than laying the tokens out
   * by their lines and columns.  The texts are taken only if each token
   * is found at its position in them, in order.
   *
   * @return whether the texts were taken.
   */
  public boolean setSources(String base, String left, String right)
  {
    if (matches(_base, base) && matches(_left_variant, left) &&
        matches(_right_variant, right))
      {
        _base_source = base;
        _left_source = left;
        _right_source = right;
        return true;
      }
    else return false;
  }

  /** Whether each of chunks is found at its position in source, in order. */
  private static boolean matches(ChunkList.Chunk[] chunks, String source)
  {
    int end = 0;
    for (ChunkList.Chunk chunk : chunks)
      {
        String text = chunk.getText();
        int position = chunk.getPosition();
        if ((position < end) || (text.length() != chunk.getLength()) ||
            !source.startsWith(text, position))
          return false;
        end = position + text.length();
      }
    return true;
  }

  /**
   * Writes the tokens of a merge with the text between them taken from
   * their sources, so that spaces, tabs, and line ends stay as they were.
   * Between two tokens that follow each other in a source, it writes what
   * lies between them there.  Where a token of a variant follows one of
   * another source, it writes what lies before it in its variant, and
   * where a token follows one of a variant, what lies after that one in
   * its variant; between two tokens of the base that do not follow each
   * other, what lies before the second.  The first token after a conflict
   * marker is indented as on its line in its source.
   */
  private class TextWriter
  {
    private final PrintStream _stream;
    /** The chunks of the last token written, or null for none. */
    private ChunkList.Chunk[] _last_chunks;
    /** The index of the last token written in _last_chunks. */
    private int _last;
    /** Whether the output is at the start of a line. */
    private boolean _line_start = true;
    /** Whether a marker was written after the last token. */
    private boolean _after_marker = false;

    TextWriter(PrintStream stream)
    {
      _stream = stream;
    }

    private String sourceOf(ChunkList.Chunk[] chunks)
    {
      if (chunks == _base) return _base_source;
      else if (chunks == _left_variant) return _left_source;
      else if (chunks == _right_variant) return _right_source;
      else throw new IllegalArgumentException("unknown chunks");
    }

    /** What lies before the token at index in its source. */
    private String before(ChunkList.Chunk[] chunks, int index)
    {
      int start = (index == 0) ? 0 : chunks[index - 1].getEndPosition();
      return sourceOf(chunks).substring(start, chunks[index].getPosition());
    }

    /** What lies after the token at index in its source. */
    private String after(ChunkList.Chunk[] chunks, int index)
    {
      String source = sourceOf(chunks);
      int end = (index + 1 == chunks.length) ?
        source.length() : chunks[index + 1].getPosition();
      return source.substring(chunks[index].getEndPosition(), end);
    }

    /**
     * The indentation of the token at index: what lies before it on its
     * line in its source, with each character but a tab as a space.
     */
    private String indentation(ChunkList.Chunk[] chunks, int index)
    {
      String source = sourceOf(chunks);
      int position = chunks[index].getPosition();
      int start = source.lastIndexOf('\n', position - 1) + 1;
      StringBuilder result = new StringBuilder();
      for (int i = start; i < position; i++)
        result.append((source.charAt(i) == '\t') ? '\t' : ' ');
      return result.toString();
    }

    private String gap(ChunkList.Chunk[] chunks, int index)
    {
      if (_after_marker) return indentation(chunks, index);
      else if ((_last_chunks == null) && (chunks == _base) && (index == 0))
        return baseStart();
      else if (_last_chunks == null)
        return sourceOf(chunks).substring(0, chunks[index].getPosition());
      else if ((chunks == _base) && (_last_chunks == _base))
        return baseGap(_last, index);
      else if ((_last_chunks == chunks) && (_last + 1 == index))
        return before(chunks, index);
      else if (chunks != _base) return before(chunks, index);
      else return after(_last_chunks, _last);
    }

    /**
     * What lies between the tokens first and second of the base, which
     * follow each other in the merge, as the variants have it where they
     * keep both tokens next to each other.  Where the tokens follow each
     * other in the base too, the text between them merges in three ways,
     * so that a variant that changed only that text, as by indenting, keeps
     * its change; where both changed it, the left one wins.  Where the
     * merge dropped the tokens between them, the text of a variant that
     * dropped them too is taken, or else what lies before second.
     */
    private String baseGap(int first, int second)
    {
      String left = variantGap(_left_map, _left_variant, first, second);
      String right = variantGap(_right_map, _right_variant, first, second);
      if (first + 1 == second)
        return merge3(before(_base, second), left, right);
      else if (left != null) return left;
      else if (right != null) return right;
      else return before(_base, second);
    }

    /**
     * The text between tokens merged in three ways: that of a variant that
     * changed it, the left one where both did, or else that of the base.
     * A variant without the text, null, has not changed it.
     */
    private String merge3(String base, String left, String right)
    {
      if ((left == null) || left.equals(base))
        return (right == null) ? base : right;
      else return left;
    }

    /**
     * What lies before the first token of the base, merged in three ways
     * with what lies before its token in the variants where that is their
     * first token too.
     */
    private String baseStart()
    {
      return merge3(before(_base, 0),
                    variantStart(_left_map, _left_variant),
                    variantStart(_right_map, _right_variant));
    }

    private String variantStart(int[] map, ChunkList.Chunk[] variant)
    {
      return ((map != null) && (map[0] == 0)) ? before(variant, 0) : null;
    }

    /**
     * What lies after the last token of the base, merged in three ways
     * with what lies after its token in the variants where that is their
     * last token too, as where a variant adds the last line end.
     */
    private String baseEnd()
    {
      int last = _base.length - 1;
      return merge3(after(_base, last),
                    variantEnd(_left_map, _left_variant, last),
                    variantEnd(_right_map, _right_variant, last));
    }

    private String variantEnd(int[] map, ChunkList.Chunk[] variant,
                              int last)
    {
      if ((map == null) || (map[last] != variant.length - 1)) return null;
      else return after(variant, map[last]);
    }

    /**
     * What lies between the tokens that stand for the tokens first and
     * second of the base in a variant, or null unless they follow each
     * other there.
     */
    private String variantGap(int[] map, ChunkList.Chunk[] variant,
                              int first, int second)
    {
      if (map == null) return null;
      int index = map[second];
      if ((index < 0) || (map[first] + 1 != index)) return null;
      else return before(variant, index);
    }

    private void write(String text)
    {
      if (!text.isEmpty())
        {
          _stream.print(text);
          _line_start = (text.charAt(text.length() - 1) == '\n');
        }
    }

    /** Writes the tokens of chunks from start up to end. */
    void tokens(ChunkList.Chunk[] chunks, int start, int end)
    {
      for (int index = start; index < end; index++)
        {
          write(gap(chunks, index));
          write(chunks[index].getText());
          _last_chunks = chunks;
          _last = index;
          _after_marker = false;
        }
    }

    /** Writes text in place of the tokens of chunks from start up to end. */
    void replace(ChunkList.Chunk[] chunks, int start, int end, String text)
    {
      if (start < end)
        {
          write(gap(chunks, start));
          write(text);
          _last_chunks = chunks;
          _last = end - 1;
          _after_marker = false;
        }
    }

    /**
     * Writes a conflict marker on a line of its own, after the line ends
     * that follow the last token in its source.
     */
    void marker(char kind, String label)
    {
      if (!_line_start)
        {
          String rest = _after_marker ? "" : after(_last_chunks, _last);
          int newline = rest.lastIndexOf('\n');
          write((newline < 0) ? "\n" : rest.substring(0, newline + 1));
        }
      write(markerLine(kind, label));
      _after_marker = true;
    }

    /**
     * Writes what follows the last token: the end of its source, if it is
     * the last token there, and else the line ends after it.  The last
     * line ends as in that source, without a line end if it has none.
     */
    void finish()
    {
      if ((_last_chunks == null) || _after_marker) return;
      String rest = ((_last_chunks == _base) && (_last + 1 == _base.length)) ?
        baseEnd() : after(_last_chunks, _last);
      if (_last + 1 < _last_chunks.length)
        {
          int newline = rest.lastIndexOf('\n');
          write((newline < 0) ? "\n" : rest.substring(0, newline + 1));
        }
      else write(rest);
    }
  }

  /** The length of a conflict marker, git's conflict-marker-size. */
  private int _marker_size = 7;

  /** Sets the length of the conflict markers that print writes. */
  public void setMarkerSize(int size)
  {
    if (size < 1)
      throw new IllegalArgumentException("marker size " + size);
    _marker_size = size;
  }

  /** Writes a conflict marker of kind on a line, with label, if any. */
  private void printMarker(PrintStream stream, char kind, String label)
  {
    stream.print(markerLine(kind, label));
  }

  /** A conflict marker of kind with label, if any, and a line end. */
  private String markerLine(char kind, String label)
  {
    StringBuilder line = new StringBuilder();
    for (int i = 0; i < _marker_size; i++) line.append(kind);
    if (label != null) line.append(' ').append(label);
    return line.append('\n').toString();
  }

  abstract public class Block extends Link
  {
    private ChunkList.Chunk[] _chunks;
    private int _length;
    private int _start;

    protected Block(ChunkList.Chunk[] chunks, int start, int end)
    {
      super();
      _chunks = chunks;
      _start = start;
      _length = end - start;
    }

    public boolean isCommonBlock() { return false; }

    public boolean isLeftMoveBlock() { return false; }

    public boolean isRightMoveBlock() { return false; }

    public boolean isLeftInsertBlock() { return false; }

    public boolean isRightInsertBlock() { return false; }

    public boolean isLeftRenameInsertBlock() { return false; }

    public boolean isRightRenameInsertBlock() { return false; }

    public boolean isLeftRenameBlock() { return false; }

    public boolean isRightRenameBlock() { return false; }

    public boolean isLeftDeleteConflictBlock() { return false; }

    public boolean isRightDeleteConflictBlock() { return false; }

    public boolean isConflictBlock() { return false; }

    public final ChunkList.Chunk getStart() { return _chunks[_start]; }

    public final ChunkList.Chunk getEnd()
    {
      return _chunks[_start + _length - 1];
    }

    public final int getStartIndex() { return _start; }

    public final int getEndIndex() { return _start + _length; }

    public final int getLength() { return _length; }

    public final int getStartPosition() { return getStartPosition(false); }

    public final int getStartPosition(boolean is_fat)
    {
      if (!is_fat) return _chunks[_start].getPosition();
      else if (_start == 0) return 0;
      else return _chunks[_start - 1].getEndPosition() + 1;
    }

    public final int getEndPosition() { return getEndPosition(false); }

    public final int getEndPosition(boolean is_fat)
    {
      int end = _start + _length;
      if (!is_fat || (end == _chunks.length))
        return _chunks[end - 1].getEndPosition();
      else
        return _chunks[end].getPosition();
    }

    public int print(PrintStream stream, int column)
    {
      if (_length > 0)
        {
          ChunkList.Chunk chunk = getStart();
          column = chunk.reposition(stream, column);
          for (ChunkList.Chunk last = getEnd();
               chunk != last;
               chunk = (ChunkList.Chunk)chunk.getNext())
            {
              column = chunk.adjustIndent(stream, column);
              column = chunk.print(stream, column);
              column = chunk.advanceLine(stream, column);
            }
          column = chunk.adjustIndent(stream, column);
          column = chunk.print(stream, column);
          column = chunk.advanceLine(stream, column);
        }

      return column;
    }

    /** Writes the tokens of this block with the text between them. */
    void write(TextWriter writer)
    {
      writer.tokens(_chunks, _start, _start + _length);
    }

    public boolean equals(Object other)
    {
      if (!(other instanceof Block)) return false;
      else if (_start != ((Block)other)._start) return false;
      else if (_length != ((Block)other)._length) return false;
      else return true;
    }
  }

  public class CommonBlock extends Block
  {
    protected CommonBlock(int start, int end)
    {
      super(_base, start, end);
    }

    public boolean isCommonBlock() { return true; }

    public boolean equals(Object other)
    {
      if (!(other instanceof CommonBlock)) return false;
      else if (!((CommonBlock)other).isCommonBlock()) return false;
      else return super.equals(other);
    }
  }

  public class MoveBlock extends Block
  {
    private boolean _which;
    private int _base_start;
    private int _base_end;

    protected MoveBlock(boolean which,
                        int start, int end,
                        int base_start, int base_end)
    {
      super((which == LEFT) ? _left_variant : _right_variant, start, end);
      _base_start = base_start;
      _base_end = base_end;
      _which = which;
    }

    public boolean isLeftMoveBlock() { return _which == LEFT; }

    public boolean isRightMoveBlock() { return _which == RIGHT; }

    public int getBaseStartIndex() { return _base_start; }

    public int getBaseEndIndex() { return _base_end; }

    public ChunkList.Chunk getBaseStart() { return _base[_base_start]; }

    public ChunkList.Chunk getBaseEnd() { return _base[_base_end - 1]; }

    public boolean equals(Object other)
    {
      if (!(other instanceof MoveBlock)) return false;
      else return ((_which == ((MoveBlock)other)._which) &&
                   (_base_start == ((MoveBlock)other)._base_start) &&
                   super.equals(other));
    }
  }

  public class InsertBlock extends Block
  {
    private boolean _which;

    protected InsertBlock(boolean which, int start, int end)
    {
      super((which == LEFT) ? _left_variant : _right_variant, start, end);
      _which = which;
    }

    public boolean isLeftInsertBlock() { return _which == LEFT; }

    public boolean isRightInsertBlock() { return _which == RIGHT; }

    public boolean equals(Object other)
    {
      if (!(other instanceof InsertBlock)) return false;
      else return _which && super.equals(other);
    }
  }

  public class RenameInsertBlock extends InsertBlock
  {
    private String _text;

    protected RenameInsertBlock(boolean which, int start, int end, String text)
    {
      super(which, start, end);
      _text = text;
    }

    public boolean isLeftRenameInsertBlock()
    {
      return super.isLeftInsertBlock();
    }

    public boolean isRightRenameInsertBlock()
    {
      return super.isRightInsertBlock();
    }

    public boolean isLeftInsertBlock() { return false; }

    public boolean isRightInsertBlock() { return false; }

    public boolean equals(Object other)
    {
      if (!(other instanceof RenameInsertBlock)) return false;
      else return super.equals(other);
    }

    public int print(PrintStream stream, int column)
    {
      ChunkList.Chunk chunk = getStart();
      column = chunk.reposition(stream, column);
      column = chunk.adjustIndent(stream, column);
      column = _text.length();  stream.print(_text);
      column = chunk.advanceLine(stream, column);
      return column;
    }

    void write(TextWriter writer)
    {
      writer.replace((isLeftRenameInsertBlock() ? _left_variant :
                      _right_variant),
                     getStartIndex(), getEndIndex(), _text);
    }
  }

  public class RenameBlock extends MoveBlock
  {
    private String _text;

    protected RenameBlock(boolean which, int start, int end,
                          int base_start, int base_end, String text)
    {
      super(which, start, end, base_start, base_end);
      _text = text;
    }

    public boolean isLeftRenameBlock() { return super.isLeftMoveBlock(); }

    public boolean isRightRenameBlock() { return super.isRightMoveBlock(); }

    public boolean isLeftMoveBlock() { return false; }

    public boolean isRightMoveBlock() { return false; }

    public boolean equals(Object other)
    {
      if (!(other instanceof RenameBlock)) return false;
      else return super.equals(other);
    }

    public int print(PrintStream stream, int column)
    {
      ChunkList.Chunk chunk = getStart();
      column = chunk.reposition(stream, column);
      column = chunk.adjustIndent(stream, column);
      column = _text.length();  stream.print(_text);
      column = chunk.advanceLine(stream, column);
      return column;
    }

    void write(TextWriter writer)
    {
      writer.replace((isLeftRenameBlock() ? _left_variant : _right_variant),
                     getStartIndex(), getEndIndex(), _text);
    }
  }

  public class BlockList extends ArrayList<Block>
  {
    private boolean _which;
    private int _start_index;
    private int _end_index;

    public BlockList(boolean which, int base_start, int base_end,
                     Difference.Block current,
                     Difference.Block next)
    {
      super();
      _which = which;
      _start_index = current.getStartIndex();

      if (current != next)
        {
          for (;current != next; current = (Difference.Block)current.getNext())
            {
              int start = current.getStartIndex();
              int end = current.getEndIndex();

              if (current.isUpBlock())
                {
                  int block_start =
                    ((Difference.MatchBlock)current).getMatchStartIndex();
                  int common_start = Math.max(base_start, block_start);
                  int common_end =
                    ((Difference.MatchBlock)current).getMatchEndIndex();
                  add(new CommonBlock(common_start, common_end));
                  if (block_start < base_start)
                    _start_index = ((Difference.MatchBlock)current).
                      mapMatchIndex(base_start);
                }
              else if (current.isCopyBlock())
                {
                  int common_start =
                    ((Difference.MatchBlock)current).getMatchStartIndex();
                  int common_end =
                    ((Difference.MatchBlock)current).getMatchEndIndex();
                  add(new MoveBlock(which, start, end,
                                    common_start, common_end));
                }
              else if (current.isInsertBlock())
                add(new InsertBlock(which, start, end));
              else if (current.isRenameInsertBlock())
                {
                  String text =
                    ((Difference.RenameInsertBlock)current).getText();
                  add(new RenameInsertBlock(which, start, end, text));
                }
              else if (current.isRenameBlock())
                {
                  int common_start =
                    ((Difference.MatchBlock)current).getMatchStartIndex();
                  int common_end =
                    ((Difference.MatchBlock)current).getMatchEndIndex();
                  String text = ((Difference.RenameBlock)current).getText();
                  add(new RenameBlock(which, start, end,
                                      common_start, common_end, text));
                }
              _end_index = current.getEndIndex();
            }
          if ((current != null) && current.isUpBlock() &&
              (base_end >
               ((Difference.MatchBlock)current).getMatchStartIndex()))
            {
              int common_start =
                ((Difference.MatchBlock)current).getMatchStartIndex();
              add(new CommonBlock(common_start, base_end));
              _end_index =
                ((Difference.MatchBlock)current).mapMatchIndex(base_end);
            }
        }
      else if (base_start < base_end)
        {
          // The variant keeps only what its next match covers.
          Difference.MatchBlock match = (Difference.MatchBlock)current;
          int common_start = Math.max(base_start, match.getMatchStartIndex());
          if (common_start < base_end)
            {
              add(new CommonBlock(common_start, base_end));
              _start_index = match.mapMatchIndex(common_start);
              _end_index = match.mapMatchIndex(base_end);
            }
          else
            _end_index = _start_index;
        }
    }

    public int getStartIndex() { return _start_index; }

    public int getEndIndex() { return _end_index; }

    public int getLength() { return _end_index - _start_index; }

    public ChunkList.Chunk getStart()
    {
      return first(this).getStart();
    }

    public ChunkList.Chunk getEnd()
    {
      return last(this).getEnd();
    }

    public int getStartPosition(boolean is_fat)
    {
      return first(this).getStartPosition(is_fat);
    }

    public int getEndPosition(boolean is_fat)
    {
      return last(this).getEndPosition(is_fat);
    }

    public int print(PrintStream stream, int column)
    {
      for (int size = size(), index = 0; index < size; index++)
        column = ((Block)get(index)).print(stream, column);
      return column;
    }

    void write(TextWriter writer)
    {
      for (Block block : this) block.write(writer);
    }
  }

  /**
   * This class describes a block in the merge where no decision can be
   * made as to from which variant the code should be taken.
   */
  public class ConflictBlock extends CommonBlock
  {
    private BlockList _left_blocks;
    private BlockList _right_blocks;

    protected ConflictBlock(int base_start, int base_end,
                            Difference.Block left_current,
                            Difference.Block left_next,
                            Difference.Block right_current,
                            Difference.Block right_next)
    {
      super(base_start, base_end);
      _left_blocks = new BlockList(LEFT, base_start, base_end,
                                   left_current, left_next);
      _right_blocks = new BlockList(RIGHT, base_start, base_end,
                                    right_current, right_next);
    }

    protected final BlockList getLeftBlockList() { return _left_blocks; }

    protected final BlockList getRightBlockList() { return _right_blocks; }

    protected void prepend(Block block) { insertBefore(block); }

    public int getLeftStartIndex()
    {
      return _left_blocks.getStartIndex();
    }

    public int getLeftEndIndex()
    {
      return _left_blocks.getEndIndex();
    }

    public ChunkList.Chunk getLeftStart()
    {
      return _left_blocks.getStart();
    }

    public ChunkList.Chunk getLeftEnd()
    {
      return _left_blocks.getEnd();
    }

    public int getLeftStartPosition(boolean is_fat)
    {
      return _left_blocks.getStartPosition(is_fat);
    }

    public int getLeftEndPosition(boolean is_fat)
    {
      return _left_blocks.getEndPosition(is_fat);
    }

    public int getRightStartIndex()
    {
      return _right_blocks.getStartIndex();
    }

    public int getRightEndIndex()
    {
      return _right_blocks.getEndIndex();
    }

    public ChunkList.Chunk getRightStart()
    {
      return _right_blocks.getStart();
    }

    public ChunkList.Chunk getRightEnd()
    {
      return _right_blocks.getEnd();
    }

    public int getRightStartPosition(boolean is_fat)
    {
      return _right_blocks.getStartPosition(is_fat);
    }

    public int getRightEndPosition(boolean is_fat)
    {
      return _right_blocks.getEndPosition(is_fat);
    }

    public boolean isCommonBlock() { return false; }

    public boolean isConflictBlock() { return true; }

    public boolean equals(Object other)
    {
      if (!(other instanceof ConflictBlock)) return false;
      else if (getLeftStart() != ((ConflictBlock)other).getLeftStart())
        return false;
      else if (getLeftEnd() != ((ConflictBlock)other).getLeftEnd())
        return false;
      else if (getRightStart() != ((ConflictBlock)other).getRightStart())
        return false;
      else if (getRightEnd() != ((ConflictBlock)other).getRightEnd())
        return false;
      else return super.equals(other);
    }

    private int writeConflict(PrintStream stream,
                              ChunkList.Chunk chunk,
                              ChunkList.Chunk last)
    {
      int column = 0;
      column = chunk.reposition(stream, column);
      for (; chunk != last; chunk = (ChunkList.Chunk)chunk.getNext())
        {
          column = chunk.adjustIndent(stream, column);
          column = chunk.print(stream, column);
          column = chunk.advanceLine(stream, column);
        }
      column = chunk.adjustIndent(stream, column);
      column = chunk.print(stream, column);
      column = chunk.advanceLine(stream, column);
      return column;
    }

    public int print(PrintStream stream, int column)
    {
      if (column > 0) stream.println();
      printMarker(stream, '<', _left_label);
      column = _left_blocks.print(stream, 0);
      if (column > 0) stream.println();
      printMarker(stream, '|', _base_label);
      if (getLength() > 0)
        {
          column = writeConflict(stream, getStart(), getEnd());
          if (column > 0) stream.println();
        }
      printMarker(stream, '=', null);
      column = _right_blocks.print(stream, 0);
      if (column > 0) stream.println();
      printMarker(stream, '>', _right_label);
      return 0;
    }

    void write(TextWriter writer)
    {
      writer.marker('<', _left_label);
      _left_blocks.write(writer);
      writer.marker('|', _base_label);
      writer.tokens(_base, getStartIndex(), getEndIndex());
      writer.marker('=', null);
      _right_blocks.write(writer);
      writer.marker('>', _right_label);
    }
  }

  public class DeleteConflictBlock extends MoveBlock
  {
    private BlockList _blocks;

    private boolean _which;

    protected DeleteConflictBlock(boolean which,
                                  int base_start, int base_end,
                                  Difference.Block current,
                                  Difference.Block next)
    {
      super(which,
            adjustStart(base_start, current),
            adjustEnd(base_end, next, current.getDifference()),
            base_start, base_end);
      _blocks = new BlockList(which, base_start, base_end, current, next);
      _which = which;
    }

    public int getLeftStartIndex()
    {
      return (_which == LEFT) ? _blocks.getStartIndex() : getStartIndex();
    }

    public int getLeftEndIndex()
    {
      return (_which == LEFT) ? _blocks.getEndIndex() : getEndIndex();
    }

    public ChunkList.Chunk getLeftStart()
    {
      return (_which == LEFT) ? _blocks.getStart() : getStart();
    }

    public ChunkList.Chunk getLeftEnd()
    {
      return (_which == LEFT) ? _blocks.getEnd() : getEnd();
    }

    public int getLeftStartPosition(boolean is_fat)
    {
      if (_which == LEFT) return _blocks.getStartPosition(is_fat);
      else return getStartPosition(is_fat);
    }

    public int getLeftEndPosition(boolean is_fat)
    {
      if (_which == LEFT) return _blocks.getEndPosition(is_fat);
      else return getEndPosition(is_fat);
    }

    public int getRightStartIndex()
    {
      if (_which == RIGHT) return _blocks.getStartIndex();
      else return getStartIndex();
    }

    public int getRightEndIndex()
    {
      return (_which == RIGHT) ? _blocks.getEndIndex() : getEndIndex();
    }

    public ChunkList.Chunk getRightStart()
    {
      return (_which == RIGHT) ? _blocks.getStart() : getStart();
    }

    public ChunkList.Chunk getRightEnd()
    {
      return (_which == RIGHT) ? _blocks.getEnd() : getEnd();
    }

    public int getRightStartPosition(boolean is_fat)
    {
      if (_which == RIGHT) return _blocks.getStartPosition(is_fat);
      else return getStartPosition(is_fat);
    }

    public int getRightEndPosition(boolean is_fat)
    {
      if (_which == RIGHT) return _blocks.getEndPosition(is_fat);
      else return getEndPosition(is_fat);
    }

    public boolean isCommonBlock() { return false; }

    public boolean isLeftDeleteConflictBlock() { return _which == LEFT; }

    public boolean isRightDeleteConflictBlock() { return _which == RIGHT; }

    public boolean equals(Object other)
    {
      if (!(other instanceof ConflictBlock)) return false;
      else if (getLeftStart() != ((ConflictBlock)other).getLeftStart())
        return false;
      else if (getLeftEnd() != ((ConflictBlock)other).getLeftEnd())
        return false;
      else if (getRightStart() != ((ConflictBlock)other).getRightStart())
        return false;
      else if (getRightEnd() != ((ConflictBlock)other).getRightEnd())
        return false;
      else return super.equals(other);
    }

    private int writeConflict(PrintStream stream,
                              ChunkList.Chunk chunk,
                              ChunkList.Chunk last)
    {
      int column = 0;
      column = chunk.reposition(stream, column);
      for (; chunk != last; chunk = (ChunkList.Chunk)chunk.getNext())
        {
          column = chunk.adjustIndent(stream, column);
          column = chunk.print(stream, column);
          column = chunk.advanceLine(stream, column);
        }
      column = chunk.adjustIndent(stream, column);
      column = chunk.print(stream, column);
      column = chunk.advanceLine(stream, column);
      return column;
    }

    public int print(PrintStream stream, int column)
    {
      // The side that changed the text holds it, the other one, which
      // deleted it, is empty.
      if (column > 0) stream.println();
      printMarker(stream, '<', _left_label);
      if (_which == LEFT)
        {
          column = _blocks.print(stream, 0);
          if (column > 0) stream.println();
        }
      printMarker(stream, '|', _base_label);
      if (getLength() > 0)
        {
          column = writeConflict(stream, getBaseStart(), getBaseEnd());
          if (column > 0) stream.println();
        }
      printMarker(stream, '=', null);
      if (_which == RIGHT)
        {
          column = _blocks.print(stream, 0);
          if (column > 0) stream.println();
        }
      printMarker(stream, '>', _right_label);
      return 0;
    }

    void write(TextWriter writer)
    {
      writer.marker('<', _left_label);
      if (_which == LEFT) _blocks.write(writer);
      writer.marker('|', _base_label);
      writer.tokens(_base, getBaseStartIndex(), getBaseEndIndex());
      writer.marker('=', null);
      if (_which == RIGHT) _blocks.write(writer);
      writer.marker('>', _right_label);
    }
  }

  private void addCommonBlock(int start, int end)
  {
    append(new CommonBlock(start, end));
  }

  private void addMoveBlock(boolean which, Difference.MatchBlock block)
  {
    int start = block.getStartIndex();
    int end = block.getEndIndex();
    int base_start = block.getMatchStartIndex();
    int base_end = block.getMatchEndIndex();
    append(new MoveBlock(which, start, end, base_start, base_end));
  }

  private void addInsertBlock(boolean which, Difference.Block block)
  {
    int start = block.getStartIndex();
    int end = block.getEndIndex();
    append(new InsertBlock(which, start, end));
  }

  private void addRenameInsertBlock(boolean which,
                                    Difference.RenameInsertBlock block)
  {
    int start = block.getStartIndex();
    int end = block.getEndIndex();
    String text = block.getText();
    append(new RenameInsertBlock(which, start, end, text));
  }

  private void addRenameBlock(boolean which, Difference.RenameBlock block)
  {
    int start = block.getStartIndex();
    int end = block.getEndIndex();
    int base_start = block.getMatchStartIndex();
    int base_end = block.getMatchEndIndex();
    String text = block.getText();
    append(new RenameBlock(which, start, end, base_start, base_end, text));
  }

  /**
   * @param base_start The index in the base revision of the first token.
   * @param base_end The index in the base revision after the last token.
   * @param left_current The first block of the left variant in this range.
   * @param left_next The block in the left variant following this range.
   * @param right_current The first block of the right variant in this range.
   * @param right_next The block in the right variant following this range.
   */
  private void addConflictBlock(int start, int end,
                                Difference.Block left_current,
                                Difference.Block left_next,
                                Difference.Block right_current,
                                Difference.Block right_next)
  {
    append(new ConflictBlock(start, end,
                             left_current, left_next,
                             right_current, right_next));
  }

  private void addLeftDeleteConflictBlock(int start, int end,
                                             Difference.Block current,
                                             Difference.Block next)
  {
    append(new DeleteConflictBlock(LEFT, start, end, current, next));
  }

  private void addRightDeleteConflictBlock(int start, int end,
                                              Difference.Block current,
                                              Difference.Block next)
  {
    append(new DeleteConflictBlock(RIGHT, start, end, current, next));
  }

  private void addBlocks(boolean which, int start, int end,
                         Difference.Block current, Difference.Block next)
  {
    for (;current != next; current = (Difference.Block)current.getNext())
      {
        if (current.isCopyBlock())
          addMoveBlock(which, (Difference.MatchBlock)current);
        else if (current.isInsertBlock())
          addInsertBlock(which, current);
        else if (current.isRenameInsertBlock())
          addRenameInsertBlock(which, (Difference.RenameInsertBlock)current);
        else if (current.isRenameBlock())
          addRenameBlock(which, (Difference.RenameBlock)current);
      }
  }

  public static Merge calculate(Language language,
                                SymbolTable left_table,
                                SymbolTable right_table,
                                Difference left_difference,
                                Difference right_difference)
  {
    ChunkList.Chunk[] base = left_difference.getBaseChunks();
    if (base != right_difference.getBaseChunks())
      throw new IllegalArgumentException("Bases not equal!");
    else
      {
        ChunkList.Chunk[] left_variant = left_difference.getVariantChunks();
        ChunkList.Chunk[] right_variant = right_difference.getVariantChunks();
        Merge result = new Merge(base, left_variant, right_variant);
        result._left_map = baseMap(left_difference, base.length);
        result._right_map = baseMap(right_difference, base.length);
        // Handle renaming
        result.do_merge(language, left_table, right_table,
                        left_difference, right_difference, result);
        // Resolve conflicts
        return result;
      }
  }

  private int adjustStart(int base_start, Difference.Block block)
  {
    if (block.isUpBlock())
      {
        int match_index =
          ((Difference.MatchBlock)block).getMatchStartIndex();
        return block.getStartIndex() + (base_start - match_index);
      }
    else
      return block.getStartIndex();
  }

  private int adjustEnd(int base_end, Difference.Block block,
                        Difference difference)
  {
    if (block == null)
      return difference.getVariantLength();
    else if (block.isUpBlock())
      {
        int match_index = ((Difference.MatchBlock)block).getMatchEndIndex();
        return block.getEndIndex() + (base_end - match_index);
      }
    else
      return block.getEndIndex();
  }

  /**
   * For each token of the base, the index of the token that stands for it
   * in the left and in the right variant, by the blocks that match them
   * in order, or -1 for none; null while unknown.
   */
  private int[] _left_map, _right_map;

  /** For each of length tokens of the base, its token in the variant. */
  private static int[] baseMap(Difference difference, int length)
  {
    int[] map = new int[length];
    Arrays.fill(map, -1);
    for (Difference.Block block = (Difference.Block)difference.getFirst();
         block != null;
         block = (Difference.Block)block.getNext())
      if (block.isUpBlock())
        {
          Difference.MatchBlock match = (Difference.MatchBlock)block;
          int base = match.getMatchStartIndex();
          for (int index = match.getStartIndex();
               index < match.getEndIndex();
               index++)
            map[base++] = index;
        }
    return map;
  }

  private class MergeHelper implements Runnable
  {
    boolean _has_run;
    Merge _result;
    Difference _left_difference;
    Difference _right_difference;
    Difference.Block _left_current;
    Difference.Block _right_current;
    int _start;
    Difference.Block _left_next;
    Difference.Block _right_next;
    int _end;

    protected MergeHelper(Merge result,
                          Difference left_difference,
                          Difference right_difference)
    {
      _has_run = false;
      _result = result;
      _left_difference = left_difference;
      _right_difference = right_difference;
    }

    public void run()
    {
      if (_has_run) throw new RuntimeException();
      else
        {
          _left_current = (Difference.Block)_left_difference.getFirst();
          _right_current = (Difference.Block)_right_difference.getFirst();
          _start = 0;
          while ((_left_current != null) && (_right_current != null))
            {
              align();
              fillGap();
              addCommon();
            }
        }
    }

    private boolean aligned(Difference.Block left, Difference.Block right)
    {
      if ((left == null) && (right == null)) return true;
      else if ((left == null) ||
               (!left.isUpBlock() && !left.isRenameBlock()))
        return false;
      else if ((right == null) ||
               (!right.isUpBlock() && !right.isRenameBlock()))
        return false;
      else if (left.isUpBlock() != right.isUpBlock()) return false;
      else return ((((Difference.MatchBlock)left).getMatchStartIndex() <
                    ((Difference.MatchBlock)right).getMatchEndIndex()) &&
                   (((Difference.MatchBlock)right).getMatchStartIndex() <
                    ((Difference.MatchBlock)left).getMatchEndIndex()));
    }

    private void align()
    {
      Difference.Block left, right;
      for (left = _left_current;
           (left != null) && !left.isUpBlock() && !left.isRenameBlock();
           left = (Difference.Block)left.getNext());
      for (right = _right_current;
           (right != null) && !right.isUpBlock() && !right.isRenameBlock();
           right = (Difference.Block)right.getNext());
      while (!aligned(left, right))
        {
          if (left == null) right = null;
          else if (right == null) left = null;
          else if (!left.isUpBlock() && !left.isRenameBlock())
            while ((left != null) &&
                   !left.isUpBlock() && !left.isRenameBlock())
              left = (Difference.Block)left.getNext();
          else if (!right.isUpBlock() && !right.isRenameBlock())
            while ((right != null) &&
                   !right.isUpBlock() && !right.isRenameBlock())
              right = (Difference.Block)right.getNext();
          else if (left.isUpBlock() != right.isUpBlock())
            if (left.isUpBlock()) right = (Difference.Block)right.getNext();
            else left = (Difference.Block)left.getNext();
          else if (((Difference.MatchBlock)left).getMatchStartIndex() >=
                   ((Difference.MatchBlock)right).getMatchEndIndex())
            right = (Difference.Block)right.getNext();
          else if (((Difference.MatchBlock)right).getMatchStartIndex() >=
                   ((Difference.MatchBlock)left).getMatchEndIndex())
            left = (Difference.Block)left.getNext();
          else
            throw new MergeException("Processing Error!");
        }
      _left_next = left;
      _right_next = right;
      if (left != null)
        _end = Math.max(((Difference.MatchBlock)left).getMatchStartIndex(),
                        ((Difference.MatchBlock)right).getMatchStartIndex());
      else
        _end = _left_difference.getBaseLength();
    }

    /**
     * Whether the left variant only deletes between _start and _end: it
     * has only matches in order there, and they leave some of the base
     * out.  A renaming is a change, even where it matches a token of the
     * base elsewhere.
     */
    private boolean isLeftDelete()
    {
      return (onlyInOrder(_left_current, _left_next) &&
              leavesOut(_left_current, _left_next));
    }

    /** Whether the right variant only deletes between _start and _end. */
    private boolean isRightDelete()
    {
      return (onlyInOrder(_right_current, _right_next) &&
              leavesOut(_right_current, _right_next));
    }

    /** Whether the blocks from current up to next all match in order. */
    private boolean onlyInOrder(Difference.Block current,
                                Difference.Block next)
    {
      for (Difference.Block block = current;
           block != next;
           block = (Difference.Block)block.getNext())
        if (!block.isUpBlock()) return false;
      return true;
    }

    /**
     * Whether the matches of a variant from current up to next leave some
     * of the base from _start to _end out.  A difference has no block for
     * a deletion, only a gap between the base ranges of two matches.  The
     * part of current before _start is behind, and next covers the base
     * from its own start on.
     */
    private boolean leavesOut(Difference.Block current, Difference.Block next)
    {
      int covered = _start;
      for (Difference.Block block = current;
           block != next;
           block = (Difference.Block)block.getNext())
        if (block.isUpBlock() || block.isRenameBlock())
          {
            Difference.MatchBlock match = (Difference.MatchBlock)block;
            if (match.getMatchStartIndex() > covered) return true;
            covered = Math.max(covered, match.getMatchEndIndex());
          }
      int limit = (next == null) ? _end :
        Math.min(_end, ((Difference.MatchBlock)next).getMatchStartIndex());
      return covered < limit;
    }

    /**
     * The parts of the base from _start to _end that the matches of a
     * variant from current up to next keep, as start and end indices.
     */
    private List<Integer> kept(Difference.Block current,
                               Difference.Block next)
    {
      List<Integer> result = new ArrayList<Integer>();
      for (Difference.Block block = current;
           block != next;
           block = (Difference.Block)block.getNext())
        if (block.isUpBlock() || block.isRenameBlock())
          {
            Difference.MatchBlock match = (Difference.MatchBlock)block;
            addRange(result, Math.max(_start, match.getMatchStartIndex()),
                     Math.min(_end, match.getMatchEndIndex()));
          }
      if (next != null)
        addRange(result,
                 Math.max(_start,
                          ((Difference.MatchBlock)next).getMatchStartIndex()),
                 _end);
      return result;
    }

    /** Adds a range to ranges, joining it with the last if they touch. */
    private void addRange(List<Integer> ranges, int start, int end)
    {
      int last = ranges.size() - 1;
      if (start >= end);
      else if ((last > 0) && (ranges.get(last).intValue() == start))
        ranges.set(last, end);
      else
        {
          ranges.add(start);
          ranges.add(end);
        }
    }

    /**
     * The parts of the base from _start to _end that a variant deletes,
     * given the parts it keeps.
     */
    private List<Integer> deleted(List<Integer> kept)
    {
      List<Integer> result = new ArrayList<Integer>();
      int start = _start;
      for (int i = 0; i < kept.size(); i += 2)
        {
          addRange(result, start, kept.get(i));
          start = kept.get(i + 1);
        }
      addRange(result, start, _end);
      return result;
    }

    /**
     * Whether both variants only delete between _start and _end, and a part
     * that one deletes overlaps a different part that the other deletes.
     * Like diff3, the merge takes deletions that are equal or apart, but
     * not overlapping ones.
     */
    private boolean isDeleteConflict()
    {
      if (!isLeftDelete() || !isRightDelete()) return false;
      List<Integer> left = deleted(kept(_left_current, _left_next));
      List<Integer> right = deleted(kept(_right_current, _right_next));
      for (int i = 0; i < left.size(); i += 2)
        for (int j = 0; j < right.size(); j += 2)
          {
            int left_start = left.get(i), left_end = left.get(i + 1);
            int right_start = right.get(j), right_end = right.get(j + 1);
            if ((left_start < right_end) && (right_start < left_end) &&
                ((left_start != right_start) || (left_end != right_end)))
              return true;
          }
      return false;
    }

    private boolean isLeftUnchanged()
    {
      return (_left_current == _left_next);
    }

    private boolean isRightUnchanged()
    {
      return (_right_current == _right_next);
    }

    /**
     * Whether both sides insert the same tokens before their next up
     * blocks, or before their ends when both have no more.
     */
    private boolean isEquivalentInsert()
    {
      ChunkList.Chunk[] left = _left_difference.getVariantChunks();
      ChunkList.Chunk[] right = _right_difference.getVariantChunks();
      int left_start = _left_current.getStartIndex();
      int right_start = _right_current.getStartIndex();
      int left_end =
        (_left_next == null) ? left.length : _left_next.getStartIndex();
      int right_end =
        (_right_next == null) ? right.length : _right_next.getStartIndex();
      if ((left_end - left_start) != (right_end - right_start)) return false;
      for (int i = 0; i < left_end - left_start; i++)
        if (!left[left_start + i].equals(right[right_start + i]))
          return false;
      return true;
    }

    private void fillGap()
    {
      if (isDeleteConflict())
        addConflictBlock(_start, _end,
                         _left_current, _left_next,
                         _right_current, _right_next);
      else if ((_left_current == _left_next) &&
               (_right_current == _right_next));
      else if (isLeftDelete())
        addRightInsertBlock(_start, _end, _right_current, _right_next);
      else if (isRightDelete())
        addLeftInsertBlock(_start,  _end, _left_current,  _left_next);
      else if (isLeftUnchanged())
        addBlocks(RIGHT, _start, _end, _right_current, _right_next);
      else if (isRightUnchanged())
        addBlocks(LEFT,  _start, _end, _left_current,  _left_next);
      else if (isEquivalentInsert())
        addBlocks(LEFT,  _start, _end, _left_current,  _left_next);
      else
        addConflictBlock(_start, _end,
                         _left_current, _left_next,
                         _right_current, _right_next);
    }

    private boolean isSafeDelete(Difference.Block current,
                                 Difference.Block next)
    {
      while (current != next)
        {
          if (!current.isUpBlock() && !current.isRenameBlock()) return false;
          else current = (Difference.Block)current.getNext();
        }
      return true;
    }

    private boolean containsMatch(Difference.Block current,
                                  Difference.Block next)
    {
      while (current != next)
        {
          if (current instanceof Difference.MatchBlock) return true;
          else current = (Difference.Block)current.getNext();
        }
      return false;
    }

    private void addLeftInsertBlock(int base_start, int base_end,
                                       Difference.Block current,
                                       Difference.Block next)
    {
      if (base_start == base_end)
        addBlocks(LEFT, base_start, base_end, current, next);
      else if (!isSafeDelete(current, next))
        addLeftDeleteConflictBlock(base_start, base_end, current, next);
    }

    private void addRightInsertBlock(int base_start, int base_end,
                                       Difference.Block current,
                                       Difference.Block next)
    {
      if (base_start == base_end)
        addBlocks(RIGHT, base_start, base_end, current, next);
      else if (!isSafeDelete(current, next))
        addRightDeleteConflictBlock(base_start, base_end, current, next);
    }

    private void addCommon()
    {
      if (_left_next != null)
        {
          Difference.MatchBlock left = (Difference.MatchBlock)_left_next;
          Difference.MatchBlock right = (Difference.MatchBlock)_right_next;
          int end = Math.min(left.getMatchEndIndex(),
                             right.getMatchEndIndex());
          try
            {
              if (left.isRenameBlock())
                addRenameBlock(LEFT, (Difference.RenameBlock)left);
              else
                addCommonBlock(_end, end);
            }
          catch (IllegalArgumentException arg)
            {
              System.err.println(arg);
              System.err.println("   " + left.getMatchStartIndex() +
                                 " " + left.getMatchEndIndex());
              System.err.println("   " + right.getMatchStartIndex() +
                                 " " + right.getMatchEndIndex());
            }
          _start = end;

          if (left.getMatchEndIndex() == end)
            _left_current = (Difference.Block)left.getNext();
          else
            _left_current = left;
          if (right.getMatchEndIndex() == end)
            _right_current = (Difference.Block)right.getNext();
          else
            _right_current = right;
        }
      else
        {
          _start = _end;
          _left_current = null;
          _right_current = null;
        }
    }
  }

  /** The first element of list; NoSuchElementException if it is empty. */
  private static <T> T first(List<T> list)
  {
    if (list.isEmpty()) throw new NoSuchElementException();
    return list.get(0);
  }

  /** The last element of list; NoSuchElementException if it is empty. */
  private static <T> T last(List<T> list)
  {
    if (list.isEmpty()) throw new NoSuchElementException();
    return list.get(list.size() - 1);
  }

  private void  replaceConflict(ConflictBlock block,
                                ArrayList<Atom> left_node_list,
                                ArrayList<Atom> right_node_list)
  {
    try
      {
        if ((last(left_node_list).getDepth() >
             last(right_node_list).getDepth()) ||
            (first(left_node_list).getDepth() <
             first(right_node_list).getDepth()))
          replaceConflictRL(block);
        else
          replaceConflictLR(block);
      }
    catch (NoSuchElementException exception) { replaceConflictLR(block); }
  }

  private void  replaceConflictLR(ConflictBlock block)
  {
    BlockList left = block.getLeftBlockList();
    BlockList right = block.getRightBlockList();
    for (int index = 0, limit = left.size(); index < limit; index++)
      block.prepend(left.get(index));
    for (int index = 0, limit = right.size(); index < limit; index++)
      block.prepend(right.get(index));
    block.delete();
  }

  private void  replaceConflictRL(ConflictBlock block)
  {
    BlockList left = block.getLeftBlockList();
    BlockList right = block.getRightBlockList();
    for (int index = 0, limit = right.size(); index < limit; index++)
      block.prepend(right.get(index));
    for (int index = 0, limit = left.size(); index < limit; index++)
      block.prepend(left.get(index));
    block.delete();
  }

  private class NodeList extends ArrayList<Atom>
  {
    private Atom _start;
    private Atom _end;
    private boolean _is_first;
    private boolean _is_last;
    public NodeList(Atom start, Atom end)
    {
      super();
      _start = start;
      _end = end;
      _is_first = true;
      _is_last = true;
      // System.err.println("Add Nodes " + _start + " " + _end);
      if (!addNodes())
        {
          clear();
          addCover(start, end);
        }
    }

    /**
     * Climbs from both ends in step.  This needs the tree to be as deep
     * after the start as before the end: it fails when the start runs
     * out of siblings, as when the tokens start with the end of one group
     * and end with the end of another.
     *
     * @return whether the climb reached its end.
     */
    private boolean addNodes()
    {
      boolean process = true;
      if (_start.getIndex() < _end.getIndex())
        {
          while ((_start != null) && (_start.getDepth() > _end.getDepth()))
            startStepUp();
          while ((_start != null) && (_end != null) &&
                 (_start.getDepth() < _end.getDepth()))
            process = endStepUp();
          if ((_start == null) || (_end == null)) return false;
          while (process)
            {
              startStepUp();
              if (_start == null) return false;
              process = endStepUp();
            }
          if (_start == null) return false;
        }
      else if (_start.getIndex() == _end.getIndex())
        add(_start);
      return true;
    }

    /**
     * Adds the largest trees that the tokens from start to end cover,
     * in order.
     */
    private void addCover(Atom start, Atom end)
    {
      int limit = end.getIndex();
      ChunkList.Chunk chunk = start.getOwner();
      while ((chunk != null) && (chunk.getIndex() <= limit))
        {
          Atom node = chunk.getValue();
          for (Atom parent = node.getParent();
               (parent != null) && (firstLeaf(parent) == chunk.getValue());
               parent = parent.getParent())
            {
              Atom last = lastLeaf(parent);
              if ((last.getOwner() == null) || (last.getIndex() > limit))
                break;
              node = parent;
            }
          add(node);
          Atom last = lastLeaf(node);
          if (last.getOwner() == null) break;
          chunk = (ChunkList.Chunk)last.getOwner().getNext();
        }
    }

    private Atom firstLeaf(Atom node)
    {
      TokenAST tree = (TokenAST)node;
      while (tree.getFirstChildOrComment() != null)
        tree = (TokenAST)tree.getFirstChildOrComment();
      return tree;
    }

    private Atom lastLeaf(Atom node)
    {
      TokenAST tree = (TokenAST)node;
      while (tree.getFirstChildOrComment() != null)
        {
          tree = (TokenAST)tree.getFirstChildOrComment();
          while (tree.getNextSiblingOrComment() != null)
            tree = (TokenAST)tree.getNextSiblingOrComment();
        }
      return tree;
    }

    /**
       <pre><jml>
       normal_behavoir
         require _start.getDepth >= _end.getDepth();
       </jml></end>
    */
    private void startStepUp()
    {
      _is_first &= _start.isFirst();
      // System.err.println("Start Up " + _is_first + " " + _start + " " + _end);
      if (!_is_first)
        {
          Atom result = addSiblings(_start);
          if (result == _end)
            _start = result;
          else if (_start.getParent() == null)
            _start = null;
          else
            _start =
              (Atom)((TokenAST)_start.getParent()).getNextSiblingOrComment();
        }
      else if ((_start.getDepth() != _end.getDepth()) ||
               (_start.getParent() != _end.getParent()) ||
               (_start != _end) || (_is_last && _end.isLast()))
        _start = _start.getParent();
      else
        _start = addSiblings(_start);
    }

    /**
       <pre><jml>
       normal_behavoir
         require _end.getDepth() >= start.getDepth;
         require _end.getDepth() > 0;
       </jml></end>
    */
    private boolean endStepUp()
    {
      // System.err.println("End Up " + _start + " " + _end);
      _is_last &= _end.isLast();
      if (_start == _end)
        {
          add(_end);
          return false;
        }
      else if (_is_last)
        {
          _end = _end.getParent();
          return _end != null;
        }
      else if (_end.getParent() == null)
        {
          // The siblings before a top node cannot be reached.
          _start = null;
          return false;
        }
      else
        {
          Atom start =
            (Atom)((TokenAST)_end.getParent()).getFirstChildOrComment();
          addSiblings(start);
          add(_end);
          _end = _end.getParent();
          return _end != null;
        }
    }

    private Atom addSiblings(Atom start)
    {
      while ((start != null) && (start != _end))
        {
          add(start);
          start = (Atom)((TokenAST)start).getNextSiblingOrComment();
        }
      return start;
    }
  }

  // Not quite correct, probably also include definitions
  private boolean isReferenceCompatible(SymbolTable left_table,
                                        SymbolTable right_table,
                                        ChunkList.Chunk left_start,
                                        ChunkList.Chunk left_end,
                                        ChunkList.Chunk right_start,
                                        ChunkList.Chunk right_end)
  {
    HashMap<String, Reference> left_references = new HashMap<>();
    HashMap<String, Reference> right_references = new HashMap<>();
    Reference reference = null;
    for (ChunkList.Chunk current = left_start;
         current != left_end;
         current = (ChunkList.Chunk)current.getNext())
      if (null != (reference = left_table.lookupRef(current.getValue())))
        left_references.put(reference.getName(), reference);
    for (ChunkList.Chunk current = right_start;
         current != right_end;
         current = (ChunkList.Chunk)current.getNext())
      if (null != (reference = right_table.lookupRef(current.getValue())))
        right_references.put(reference.getName(), reference);
    for (String key : left_references.keySet())
      {
        if (key == null);
        else if (null == (reference = right_references.get(key)));
        else if ((!reference.isPureReference()) ||
                 (!left_references.get(key).isPureReference()))
          return false;
      }
    return true;
  }

  /**
   * The definitions in the chunks from start up to end that are not
   * within another of them, such as the parameters and local variables of
   * a method are: the definitions that the nodes of the chunks add.
   */
  private static ArrayList<Definition> outerDefinitions(SymbolTable table,
                                                        ChunkList.Chunk start,
                                                        ChunkList.Chunk end)
  {
    ArrayList<Definition> all = new ArrayList<>();
    Definition definition;
    for (ChunkList.Chunk current = start;
         current != end;
         current = (ChunkList.Chunk)current.getNext())
      if (null != (definition = table.findDefinition(current.getValue())))
        all.add(definition);
    Set<Object> inRange = Collections.newSetFromMap(new IdentityHashMap<>());
    inRange.addAll(all);
    ArrayList<Definition> result = new ArrayList<>();
  outer:
    for (Definition one : all)
      {
        for (Scope scope = one.getScope(); scope != null;
             scope = scope.getScope())
          if (inRange.contains(scope)) continue outer;
        result.add(one);
      }
    return result;
  }

  /**
   * Whether a definition that the left chunks add and one that the right
   * ones add clash: they have the same name, and with signatures, the same
   * signature too.  A definition without signature clashes by its name.
   */
  private static boolean clash(SymbolTable left_table,
                               SymbolTable right_table,
                               ChunkList.Chunk left_start,
                               ChunkList.Chunk left_end,
                               ChunkList.Chunk right_start,
                               ChunkList.Chunk right_end,
                               boolean signatures)
  {
    ArrayList<Definition> right_definitions =
      outerDefinitions(right_table, right_start, right_end);
    for (Definition left : outerDefinitions(left_table, left_start, left_end))
      for (Definition right : right_definitions)
        {
          if (left.getName() == null ||
              !left.getName().equals(right.getName()))
            continue;
          String left_signature = left.getSignature();
          String right_signature = right.getSignature();
          if (!signatures || left_signature == null ||
              right_signature == null ||
              left_signature.equals(right_signature))
            return true;
        }
    return false;
  }

  /** Whether the two sides add no definitions of the same name. */
  private boolean isNameCompatible(SymbolTable left_table,
                                   SymbolTable right_table,
                                   ChunkList.Chunk left_start,
                                   ChunkList.Chunk left_end,
                                   ChunkList.Chunk right_start,
                                   ChunkList.Chunk right_end,
                                   ArrayList<Atom> left_node_list,
                                   ArrayList<Atom> right_node_list)

  {
    return !clash(left_table, right_table, left_start, left_end,
                  right_start, right_end, false);
  }

  /**
   * Whether the two sides add no definitions of the same signature, so
   * that overloaded methods may be kept from both.
   */
  private boolean isSignatureCompatible(SymbolTable left_table,
                                        SymbolTable right_table,
                                        ChunkList.Chunk left_start,
                                        ChunkList.Chunk left_end,
                                        ChunkList.Chunk right_start,
                                        ChunkList.Chunk right_end,
                                        ArrayList<Atom> left_node_list,
                                        ArrayList<Atom> right_node_list)

  {
    return !clash(left_table, right_table, left_start, left_end,
                  right_start, right_end, true);
  }
  /*
  private int debug_print(int value)
  {
    System.err.println("Type = " + value);
    return value;
  }
  */
  private void resolveConflictBlock(Language language,
                                    SymbolTable left_table,
                                    SymbolTable right_table,
                                    ConflictBlock block)
  {
    // block.print(System.err, 0);
    ChunkList.Chunk left_start = _left_variant[block.getLeftStartIndex()];
    ChunkList.Chunk left_end = _left_variant[block.getLeftEndIndex() - 1];
    ChunkList.Chunk right_start = _right_variant[block.getRightStartIndex()];
    ChunkList.Chunk right_end = _right_variant[block.getRightEndIndex() - 1];
    ArrayList<Atom> left_node_list = new NodeList(left_start.getValue(),
                                                  left_end.getValue());
    ArrayList<Atom> right_node_list = new NodeList(right_start.getValue(),
                                                   right_end.getValue());
    /*
    System.err.println("nodes " + left_start.getText() +
                       " " + left_end.getText() +
                       " " + left_node_list.size());
    System.err.println("      " + right_start.getText() +
                       " " + right_end.getText() +
                       " " + right_node_list.size());
    */
    switch (language.compatibility(left_node_list, right_node_list))
      {
      case Language.INCOMPATIBLE:
        // System.err.println("Incompatible");
        break;
      case Language.REFERENCE_COMPATIBLE:
        // System.err.println("Reference Compatible");
        if (isReferenceCompatible(left_table, right_table,
                                  left_start, left_end,
                                  right_start, right_end))
          replaceConflict(block, left_node_list, right_node_list);
        break;
      case Language.NAME_COMPATIBLE:
        // System.err.println("Name Compatible");
        if (isNameCompatible(left_table, right_table,
                             left_start, left_end,
                             right_start, right_end,
                             left_node_list, right_node_list))
          replaceConflict(block, left_node_list, right_node_list);
        break;
      case Language.SIGNATURE_COMPATIBLE:
        // System.err.println("Signature Compatible");
        if (isSignatureCompatible(left_table, right_table,
                             left_start, left_end,
                             right_start, right_end,
                             left_node_list, right_node_list))
          replaceConflict(block, left_node_list, right_node_list);
        break;
      case Language.COMPATIBLE:
        // System.err.println("Compatible");
        replaceConflict(block, left_node_list, right_node_list);
        break;
      }
  }

  private Merge resolveConflicts(Language language,
                                 SymbolTable left_table,
                                 SymbolTable right_table,
                                 Merge result)
  {
    for (Block next, current = (Block)result.getFirst();
         current != null;
         current = next)
      {
        next = (Block)current.getNext();
        if (current.isConflictBlock())
          resolveConflictBlock(language, left_table, right_table,
                               (ConflictBlock)current);
        else if (current.isLeftDeleteConflictBlock())
          {
          }
        else if (current.isRightDeleteConflictBlock())
          {
          }
      }
    return result;
  }

  private Merge do_merge(Language language,
                         SymbolTable left_table, SymbolTable right_table,
                         Difference left_difference,
                         Difference right_difference,
                         Merge result)
  {
    MergeHelper helper =
      new MergeHelper(result, left_difference, right_difference);
    helper.run();
    result = resolveConflicts(language, left_table, right_table, result);
    return result;
  }

  private class MergeException extends RuntimeException
  {
    public MergeException() { super(); }
    public MergeException(String message) { super(message); }
  }
}
