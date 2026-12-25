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

package de.allerton.analysis.suffix;

import java.io.Serializable;

import de.allerton.util.Chain;

/**
 * This class is used to represent the difference between two file.
 */

public class Difference extends Chain implements Serializable
{
  private ChunkList.Chunk[] _base;
  private ChunkList.Chunk[] _variant;
  private int _from, _to;

  Difference(ChunkList.Chunk[] base, ChunkList.Chunk[] variant,
             int from, int to)
  {
    super();
    _base = base;
    _variant = variant;
    _from = from;
    _to = to;
  }

  public Difference(ChunkList.Chunk[] base, ChunkList.Chunk[] variant)
  {
    this(base, variant, -1, -1);
  }

  public int getFrom() { return _from; }

  public int getTo() { return _to; }

  public ChunkList.Chunk[] getBaseChunks() { return _base; }

  public ChunkList.Chunk[] getVariantChunks() { return _variant; }

  public int getBaseLength() { return _base.length; }

  public int getVariantLength() { return _variant.length; }

  public int getBaseCharLength()
  {
    if (_base.length == 0) return 0;
    else return _base[_base.length - 1].getEndPosition();
  }

  public int getVariantCharLength()
  {
    if (_variant.length == 0) return 0;
    else return _variant[_variant.length - 1].getEndPosition();
  }

  public InsertBlock fillEnd(int start, int end)
  {
    Block last = (Block)getLast();

    if (last == null)
      if (end > start)
        return (InsertBlock)append(new InsertBlock(end - start, start));
      else
        return null;
    else if (end > (start = last.getEndIndex()))
      return (InsertBlock)append(new InsertBlock(end - start, start));
    else
      return null;
  }

  public InsertBlock fillGap(MatchBlock block, int start)
  {
    int end;
    Block previous;

    if (null == block) return null;
    else if (null == (previous = (Block)block.getPrev()))
      if ((end = block.getStartIndex()) > start)
        return block.fillGap(start, end - start);
      else
        return null;
    else if ((end = block.getStartIndex()) > (start = previous.getEndIndex()))
      return block.fillGap(start, end - start);
    else
      return null;
  }

  public
    RenameBlock appendRename(int length, int base, int variant, String text)
  {
    return (RenameBlock)append(new RenameBlock(length, base, variant, text));
  }

  public
    RenameBlock prependRename(int length, int base, int variant, String text)
  {
    return (RenameBlock)prepend(new RenameBlock(length, base, variant, text));
  }

  public MatchBlock appendMatch(int length, int base, int variant)
  {
    return (MatchBlock)append(new MatchBlock(length, base, variant));
  }

  public MatchBlock prependMatch(int length, int base, int variant)
  {
    return (MatchBlock)prepend(new MatchBlock(length, base, variant));
  }

  public void join(Difference other) { join(other, (Block)getFirst()); }

  public void join(Difference other, Block base)
  {
    Block variant = (Block)other.getFirst();
    while ((base != null) && (variant != null))
      {
        int start = variant.getStartIndex();
        int end = variant.getEndIndex();
        if (variant.isInsertBlock() || variant.isCopyBlock())
          variant = (Block)variant.getNext();
        else if (base.getEndIndex() <= start)
          base = (Block)base.getNext();
        else if (start == end)
          variant = (Block)variant.getNext();
        else
          {
            if (base.getStartIndex() < start)
              base.split(start);
            while (base != null)
              {
                Block dead = base, next = (Block)base.getNext();
                if ((next != null) && (next.getStartIndex() < end))
                  {
                    base = next;
                    dead.delete();
                  }
                else break;
              }
            if (base.getEndIndex() > end) base = base.split(end);
            base = base.replace(variant);
            variant = (Block)variant.getNext();
            base = (Block)base.getNext();
          }
      }
  }

  public String getHeaderString() { return "Difference"; }

  abstract public class Block extends Link
  {
    protected int _start;
    protected int _length;
    protected boolean _shortened;

    protected Block(int length, int start)
    {
      super();
      _start = start;
      _length = length;
      _shortened = false;
    }

    public boolean isUpBlock() { return false; }

    public boolean isCopyBlock() { return false; }

    public boolean isInsertBlock() { return false; }

    public boolean isRenameInsertBlock() { return false; }

    public boolean isRenameBlock() { return false; }

    public boolean isMatched() { return false; }

    public ChunkList.Chunk getStart() { return _variant[_start]; }

    public ChunkList.Chunk getChunk(int offset)
    {
      int position = _start + offset;
      if ((position >= 0) && (position < _variant.length))
        return _variant[position];
      else
        return null;
    }

    public final int getStartIndex() { return _start; }

    final void setStartIndex(int start) { _start = start; }

    public final int getEndIndex() { return _start + _length; }

    public int getStartPosition() { return _variant[_start].getPosition(); }

    public int getStartPosition(boolean is_fat)
    {
      if (!is_fat) return _variant[_start].getPosition();
      else if (_start == 0) return 0;
      else return _variant[_start - 1].getEndPosition() + 1;
    }

    public int getEndPosition()
    {
      return _variant[_start + _length - 1].getEndPosition();
    }

    public int getEndPosition(boolean is_fat)
    {
      int end = _start + _length;
      if (!is_fat || (end == _variant.length))
        return _variant[end - 1].getEndPosition();
      else
        return _variant[end].getPosition();
    }

    public boolean contains(Atom atom)
    {
      int index = atom.getIndex();
      return (index >= _start) && (index < (_start + _length));
    }

    public boolean contains(ChunkList.Chunk chunk)
    {
      int index = chunk.getIndex();
      return (index >= _start) && (index < (_start + _length));
    }

    public boolean contains(int index)
    {
      return (index >= _start) && (index < (_start + _length));
    }

    public Block insertRename(Atom atom, Atom other, String text)
    {
      int start = atom.getIndex();
      int end = start + 1;
      if (getEndIndex() <= start) return this;
      else if (getStartIndex() > start) return this;
      else
        {
          Block last =
            (getStartIndex() < start) ? split(start) : (Block)getPrev();
          Block target = (getEndIndex() > end) ? split(end) : this;
          if (other != null)
            return target.toRename(start, other.getIndex(), text);
          else if (target instanceof MatchBlock)
            return target.toRename(start,
                                   ((MatchBlock)target).mapIndex(start),
                                   text);
          else if (last instanceof MatchBlock)
            return target.toRename(start,
                                   ((MatchBlock)last).mapIndex(start),
                                   text);
          else if (this instanceof MatchBlock)
            return target.toRename(start,
                                   ((MatchBlock)this).mapIndex(start),
                                   text);
          else
            return target.toRenameInsert(start, text);
        }
    }

    public ChunkList.Chunk getMatch() { return null; }

    public ChunkList.Chunk getMatchChunk(int i) { return null; }

    public final int getLength() { return _length; }

    void setLength(int length)
    {
      if (length < _length) _shortened = true;
      if (length < 0) Thread.dumpStack();
      _length = length;
    }

    public final Difference getDifference() { return Difference.this; }

    boolean isShortened() { return _shortened; }

    public int getLength(int start)
    {
      if (_to < 0) return _length;
      else if (_to < start) return 0;
      else if (_to >= (start + _length - 1)) return _length;
      else return _to + 1 - start;
    }

    boolean isExtendedBy(Block block) { return false; }

    int getLastUpBaseEndIndex()
    {
      for (Difference.Block block = (Difference.Block)this.getPrev();
           block != null;
           block = (Difference.Block)block.getPrev())
        if (block.isUpBlock())
          return (((Difference.MatchBlock)block).getMatchEndIndex());
      return _from;
    }

    int getNextUpBaseStartIndex()
    {
      for (Difference.Block block = (Difference.Block)this.getNext();
           block != null;
           block = (Difference.Block)block.getNext())
        if (block.isUpBlock())
          return ((Difference.MatchBlock)block).getMatchStartIndex();
      return _to;
    }

    protected abstract Block split(int start);

    private Block toRename(int start, int base_start, String text)
    {
      Block result = new RenameBlock(1, base_start, start, text);
      insertBefore(result);
      delete();
      return result;
    }

    private Block toRenameInsert(int start, String text)
    {
      Block result = new RenameInsertBlock(1, start, text);
      insertBefore(result);
      delete();
      return result;
    }

    protected Block replace(Block interloper)
    {
      Block result;
      if (interloper.isRenameBlock())
        insertBefore(result = new RenameBlock((RenameBlock)interloper));
      else if (interloper.isUpBlock())
        insertBefore(result = new MatchBlock((MatchBlock)interloper));
      else return this;
      delete();
      return result;
    }

    Block substitute(Difference replacement)
    {
      int length = replacement.getLength();

      if ((length == 0) ||
          ((length == 1) && (!equals(replacement.getFirst()))));
      else
        {
          Block block = null, last = null;

          for (block = (Block)replacement.getFirst();
               block != null;
               block = (Block)block.getNext())
            {
              if (block.isInsertBlock())
                last =
                  (Block)insertBefore(new InsertBlock(block.getLength(),
                                                      block.getStartIndex()));
              else
                {
                  Block next = new MatchBlock((MatchBlock)block);
                  if ((last != null) && last.isExtendedBy(next))
                    last._length += next._length;
                  else
                    last = (Block)insertBefore(next);
                }
            }
          if (last == null) return this;
          else if (last.isExtendedBy(block = (Block)getNext()))
            {
              Difference difference = (Difference)getParent();
              block._length += last._length;
              ((MatchBlock)block)._base_start -= last._length;
              block._start -= last._length;
              last.delete();
              delete();
              return block;
            }
          else
            {
              delete();
              return last;
            }
        }
      return this;
    }

    public String toString(String indent)
    {
      String new_indent = indent + "  ";
      String result = indent + "[" + getHeaderString();

      result += " " + Integer.toString(getLength());

      // This should be a method call.
      if (isMatched())
        for (int i = getLength(), current = getStartIndex(), offset = 0;
             (i > 0) && (current < _variant.length);
             i--, current++, offset++)
          {
            result += "\n" + new_indent + current + " " + _variant[current];
            result += "\t";
            result += ((MatchBlock)this).getMatchStartIndex() + offset;
            result += " " + ((MatchBlock)this).getMatchChunk(offset);
          }
      else
        for (int i = getLength(), current = getStartIndex();
             (i > 0) && (current < _variant.length);
             i--, current++)
          result += "\n" + new_indent + current + " " + _variant[current];

      return result + "]";
    }

    public String toString() { return toString(""); }

    abstract public String getHeaderString();

    public boolean equals(Object other)
    {
      if (!(other instanceof Block)) return false;
      else if (_start != ((Block)other)._start) return false;
      else if (_length != ((Block)other)._length) return false;
      else return true;
    }
  }

  public class InsertBlock extends Block
  {
    protected InsertBlock(int length, int start)
    {
      super(length, start);
    }

    protected InsertBlock(MatchBlock block)
    {
      this(block.getLength(), block.getStartIndex());
    }

    public boolean isInsertBlock() { return true; }

    /** Replaces this block by an up block that matches it to base. */
    MatchBlock toUp(int base)
    {
      MatchBlock result = new MatchBlock(_length, base, _start);
      result.mark();
      insertBefore(result);
      delete();
      return result;
    }

    protected Block split(int start)
    {
      int difference = start - _start;
      if ((difference <= 0) || (difference >= _length))
        throw new IllegalArgumentException("Split (" + start + " " +
                                           _start + " " + _length +
                                           ") position not in block.");
      Block interloper = new InsertBlock(difference, _start);
      insertBefore(interloper);
      _start = start;
      _length -= difference;
      return interloper;
    }

    protected void extend(MatchBlock block)
    {
      if (block.getStartIndex() == getStartIndex() + getLength())
        {
          _length += block.getLength();
          block.delete();
        }
    }

    public String getHeaderString() { return "Insert Block"; }
  }

  public class RenameInsertBlock extends InsertBlock
  {
    String _text;

    protected RenameInsertBlock(int length, int start, String text)
    {
      super(length, start);
      _text = text;
    }

    protected RenameInsertBlock(RenameInsertBlock old)
    {
      this(old._length, old._start, old._text);
    }

    protected Block split(int start)
    {
      int difference = start - _start;
      if ((difference <= 0) || (difference >= _length))
        throw new IllegalArgumentException("Split (" + start + " " +
                                           _start + " " + _length +
                                           ") position not in block.");
      Block interloper = new RenameInsertBlock(difference, _start, _text);
      insertBefore(interloper);
      _start = start;
      _length -= difference;
      return interloper;
    }

    public String getText() { return _text; }
    public boolean isRenameInsertBlock() { return true; }
    public boolean isInsertBlock() { return false; }

    public String getHeaderString() { return "Rename Insert Block"; }

    public boolean equals(Object other)
    {
      if (!(other instanceof RenameInsertBlock)) return false;
      else return super.equals(other);
    }
  }

  public class MatchBlock extends Block
  {
    protected int _base_start = -1;
    protected boolean _is_marked = false;

    protected MatchBlock(int length, int start)
    {
      this(length, start, -1);
    }

    protected MatchBlock(int length, int base, int start)
    {
      super(length, start);
      _base_start = base;
    }

    /**
     * This constuctor looks like a copy, but it is not because old
     * many belong to another block list.
     */
    protected MatchBlock(MatchBlock old)
    {
      this(old._length, old._base_start, old._start);
      _is_marked = old._is_marked;
    }

    protected MatchBlock(MatchBlock old, int offset, int length)
    {
      this(length, old._base_start + offset, old._start + offset);
    }

    public int mapIndex(int index)
    {
      int start = getStartIndex();
      int match_start = getMatchStartIndex();
      return match_start + index - start;
    }

    public int mapMatchIndex(int index)
    {
      int start = getStartIndex();
      int match_start = getMatchStartIndex();
      return start + index - match_start;
    }

    public boolean baseContains(ChunkList.Chunk chunk)
    {
      if (chunk == null) return false;
      else
        {
          int index = chunk.getIndex();
          return (index >= _base_start) && (index < (_base_start + _length));
        }
    }

    public ChunkList.Chunk getMatch() { return getBaseChunks()[_base_start]; }

    public ChunkList.Chunk getMatchChunk(int offset)
    {
      int position = _base_start + offset;
      if ((position >= 0) && (position < getBaseLength()))
        return getBaseChunks()[position];
      else
        return null;
    }

    public final int getMatchStartIndex() { return _base_start; }

    public final int getMatchEndIndex() { return _base_start + _length; }

    public boolean isCopyBlock() { return !_is_marked; }

    public boolean isUpBlock() { return _is_marked; }

    public boolean isMatched() { return _base_start > -1; }

    public int depthDelta()
    {
      try { return getStart().getDepth() - getMatch().getDepth(); }
      catch (NullPointerException error) { return 0; }
    }

    void setMatchStartIndex(int from) { _base_start = from; }

    void mark() { _is_marked = true; }

    public String getHeaderString()
    {
      if (_is_marked) return "Up Block";
      else return "Copy Block";
    }

    InsertBlock fillGap(int start, int length)
    {
      return (InsertBlock)insertBefore(new InsertBlock(length, start));
    }

    MatchBlock insertMatch(int length, int start, int base)
    {
      return (MatchBlock)insertBefore(new MatchBlock(length, start, base));
    }

    protected Block demote()
    {
      Block result = (Block)insertBefore(new InsertBlock(this));
      delete();
      return result;
    }

    boolean isExtendedBy(Block block)
    {
      if (block == null) return false;
      else if (!block.isMatched()) return false;
      else if (!isMatched()) return false;
      else if ((_start + _length) != block._start) return false;
      else if ((_base_start + _length) != ((MatchBlock)block)._base_start)
        return false;
      else return true;
    }

    public boolean equals(Object other)
    {
      if (!(other instanceof MatchBlock)) return false;
      else if (_base_start != ((MatchBlock)other)._base_start) return false;
      else if (_is_marked != ((MatchBlock)other)._is_marked) return false;
      else return super.equals(other);
    }

    protected Block split(int start)
    {
      int difference = start - _start;
      if ((difference <= 0) || (difference >= _length))
        throw new IllegalArgumentException("Split (" + start + " " +
                                           _start + " " + _length +
                                           ") position not in block.");
      MatchBlock interloper = new MatchBlock(difference, _base_start, _start);
      insertBefore(interloper);
      _start = start;
      _base_start += difference;
      _length -= difference;
      interloper._is_marked = _is_marked;
      return interloper;
    }
  }

  public class RenameBlock extends MatchBlock
  {
    private String _text;

    protected RenameBlock(int length, int base, int start, String text)
    {
      super(length, base, start);
      _text = text;
    }

    protected RenameBlock(RenameBlock old)
    {
      this(old._length, old._base_start, old._start, old._text);
    }

    protected Block split(int start)
    {
      int difference = start - _start;
      if ((difference <= 0) || (difference >= _length))
        throw new IllegalArgumentException("Split (" + start + " " +
                                           _start + " " + _length +
                                           ") position not in block.");
      Block interloper =
        new RenameBlock(difference, _base_start, _start, _text);
      insertBefore(interloper);
      _start = start;
      _base_start += difference;
      _length -= difference;
      return interloper;
    }

    public String getText() { return _text; }
    public boolean isRenameBlock() { return true; }
    public boolean isCopyBlock() { return false; }
    public boolean isUpBlock() { return false; }
    void mark() {}

    public String getHeaderString() { return "Rename Block"; }

    public boolean equals(Object other)
    {
      if (!(other instanceof RenameBlock)) return false;
      else if (_base_start != ((RenameBlock)other)._base_start) return false;
      else return super.equals(other);
    }
  }
}
