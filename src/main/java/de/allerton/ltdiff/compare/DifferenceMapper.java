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

import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;

public class DifferenceMapper
{
  public final static int DELETE = 0;
  public final static int INSERT = 1;
  public final static int COPY_BLOCK = 2;
  public final static int UP_BLOCK = 3;
  public final static int MULTIPLE_COPY = 4;
  public final static int RENAME = 5;
  public final static int RENAME_INSERT = 6;

  private MapperRanges _base = null;
  private MapperRanges _variant = null;
  private int _limit;
  private Difference _difference = null;

  /**
   *  Constructor
   */
  public DifferenceMapper() {}

  public void initialize(Difference diff)
  {
    int index = 0;
    _difference = diff;
    _base = new MapperRanges(diff.getBaseCharLength(), null);
    _variant = new MapperRanges(diff.getVariantCharLength(), null);

    if (diff.getBaseCharLength() > diff.getVariantCharLength())
      _limit = diff.getBaseCharLength();
    else
      _limit = diff.getVariantCharLength();

    for (Difference.Block current = (Difference.Block)diff.getFirst();
         current != null;
         current = (Difference.Block)current.getNext(), index++)
      {
        if (current.isRenameBlock())
          mapToBase(index, RENAME, 3, (Difference.RenameBlock)current);
        else if (current.isRenameInsertBlock())
          mapRename(index, RENAME_INSERT, 1,
                    (Difference.RenameInsertBlock)current);
        else if (current.isCopyBlock())
          mapToBase(index, COPY_BLOCK, 1, (Difference.MatchBlock)current);
        else if (current.isUpBlock())
          mapToBase(index, UP_BLOCK, 2, (Difference.MatchBlock)current);
        else
          {
            int start = current.getStartPosition();
            int end = current.getEndPosition(true);
            _variant.addRange(start, end, current.getLength(), null);
          }
      }
    retypeMultipleCopies();
  }

  public Difference getDifference() { return _difference; }

  public ChunkList.Chunk[] getBaseChunks()
  {
    return _difference.getBaseChunks();
  }

  public ChunkList.Chunk[] getVariantChunks()
  {
    return _difference.getVariantChunks();
  }

  private void
  mapToBase(int index, int type, int level, Difference.MatchBlock current)
  {
    int length = current.getLength();
    ChunkList.Chunk last = current.getChunk(-1);
    ChunkList.Chunk chunk = current.getChunk(0);
    ChunkList.Chunk base_last = current.getMatchChunk(-1);
    ChunkList.Chunk base_chunk = current.getMatchChunk(0);

    if (base_chunk == null)
      {
        System.err.println("Error: start = " + current.getMatchStartIndex());
        System.err.println(current);
      }

    for (int i = 0; i < length; i++)
      {
        ChunkList.Chunk next = current.getChunk(i + 1);
        ChunkList.Chunk base_next = current.getMatchChunk(i + 1);

        addRange(_variant, index, type, level, last, chunk, next, base_chunk);
        addRange(_base, index, type, level,
                 base_last, base_chunk, base_next, chunk);

        last = chunk; chunk = next;
        base_last = base_chunk; base_chunk = base_next;
      }
  }

  private void mapRename(int index, int type, int level,
                         Difference.RenameInsertBlock current)
  {
    int length = current.getLength();
    ChunkList.Chunk last = current.getChunk(-1);
    ChunkList.Chunk chunk = current.getChunk(0);

    for (int i = 0; i < length; i++)
      {
        ChunkList.Chunk next = current.getChunk(i + 1);
        int start = chunk.getPosition();
        int end = chunk.getEndPosition();
        int prefix = (last == null) ? start : last.getEndPosition();
        int postfix = (next == null) ? end : next.getPosition();
        Translator translator = new Translator(index, type, 0,
                                               start, prefix, end);
        _variant.addRange(start, postfix, level, translator);
        last = chunk; chunk = next;
      }
  }

  private void addRange(MapperRanges ranges, int index, int type, int level,
                        ChunkList.Chunk last, ChunkList.Chunk current,
                        ChunkList.Chunk next, ChunkList.Chunk other)
  {
    int start = current.getPosition();
    int end = current.getEndPosition();
    int prefix = (last == null) ? start : last.getEndPosition();
    int postfix = (next == null) ? end : next.getPosition();

    Translator translator = new Translator(index, type, other.getPosition(),
                                           start, prefix, end);
    ranges.addRange(start, postfix, level, translator);
  }

  private void retypeMultipleCopies()
  {
    for (int i = 0; i < _variant.getSizeOf(); i++) // size can change!
      {
        Translator from = (Translator)_variant.getPropertyAt(i);
        if ((from != null) && (from.getType() == COPY_BLOCK))
          {
            int from_start = (i > 0) ? _variant.getPointAt(i - 1) : 0;
            int from_length = _variant.getPointAt(i) - from_start;
            int to_start = from.translate(from_start);
            int index = _base.findIndex(to_start);
            int to_end = _base.getPointAt(index);
            int to_length = to_end - to_start;
            Translator to = (Translator)_base.getPropertyAt(index);

            if ((to != null) && (from_start != to.translate(to_start)))
              {
                to._type = MULTIPLE_COPY;
                from._type = MULTIPLE_COPY;
              }
          }
      }
  }

  public MapperRanges getBaseRanges() { return _base; }

  public MapperRanges getVariantRanges() { return _variant; }

  public int getLimit() { return _limit; }

  /**
   * This method maps the index of a character in the base sequence to
   * the corresponding character in the variant sequence.
   */
  public int baseToVariant(int from)
  {
    if (_base == null) return 0;
    else return translate(_base, from);
  }

  /**
   * This method maps the index of a character in the variant sequence to
   * the corresponding character in the base sequence.
   */
  public int variantToBase(int from)
  {
    if (_variant == null) return 0;
    else return translate(_variant, from);
  }

  private int translate(Ranges ranges, int from)
  {
    int index = ranges.findIndex(from);
    Translator translator = (Translator)ranges.getPropertyAt(index);

    if ((translator == null) || (translator.getType() == RENAME_INSERT))
      {
        for (int i = index - 1; i >= 0; i--)
          if (((translator = (Translator)ranges.getPropertyAt(i)) != null) &&
              (translator.getType() != RENAME_INSERT) &&
              (translator.getType() != COPY_BLOCK))
            {
              int end = ranges.getPointAt(i);
              return translator.translate(end);
            }
        return 0;
      }
    else
      return ((Translator)ranges.getPropertyAt(index)).translate(from);
  }

  public class MapperRanges extends Ranges
  {
    public MapperRanges(int point, Translator property)
    {
      super(point, property);
    }

    public int getSequenceEnd(int start)
    {
      DifferenceMapper.Translator next, current;

      if (start >= size()) return start;
      else if (null == (current =
                        (DifferenceMapper.Translator)getPropertyAt(start)))
        for (int i = start + 1; i < size(); i++)
          {
            next = (DifferenceMapper.Translator)getPropertyAt(i);
            if (next == null) start = i;
            else break;
          }
      else
        {
          int index = current.getIndex(), type = current.getType();

          for (int i = start + 1; i < size(); i++)
            {
              next = (DifferenceMapper.Translator)getPropertyAt(i);
              if ((next == null) ||
                  (next.getIndex() != index) ||
                  (next.getType() != type))
                break;
              else start = i;
            }
        }
      return start;
    }
  }

  public class Translator implements Cloneable
  {
    private int _prefix;
    private int _index;
    private int _delta;
    protected int _type;
    private int _end;

    protected Translator(int index, int type, int to_start,
                         int from_start, int from_prefix, int from_end)
    {
      this(index, type, to_start - from_start, from_prefix, from_end);
    }

    protected Translator(int index, int type, int delta, int prefix, int end)
    {
      _index = index;
      _type = type;
      _delta = delta;
      _prefix = prefix;
      _end = end;
    }

    public Object clone()
    {
      return new Translator(_index, _type, _delta, _end, _prefix);
    }

    public int getIndex() { return _index; }

    public int getType() { return _type; }

    public int getEndPosition() { return _end; }

    public int getPrefixPosition() { return _prefix; }

    public int translate(int from) { return from + _delta; }

    public String toString()
    {
      return ("[Translator _delta = " +
              Integer.toString(_delta) + " _type = " +
              Integer.toString(_type) + " _end = " +
              Integer.toString(_end) + "]");
    }
  }
}
