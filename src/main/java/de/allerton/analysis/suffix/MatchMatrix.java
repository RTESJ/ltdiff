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

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import de.allerton.util.Walker;

/**
 * This class implements a modified version of Osterhauts stitched data
 * structure.  Here the X-axis represents base sequence and the Y-axis
 * represents the variant sequence.  Matches are represented by blocks
 * in the so defined plane.
 */
public class MatchMatrix implements Walker
{
  private static final short BASE_EMPTY = 0;
  private static final short BASE_COVERED = 1;
  private static final short BASE_USED = 2;
  private static final short BASE_MARKED = 4;

  /** This is the tree structure representing the base version. */
  private Tree _tree;

  /** This is the array of chunks representing the varaint version. */
  private ChunkList.Chunk[] _chunks;

  /** This is the Tile in the top, right corner of the MatchMatrix. */
  private Tile _north_east;

  /** This is the Tile in the bottom, left corner of the MatchMatrix. */
  private Tile _south_west;

  /**
   * This array is used to mark which columns have at least one
   * occupied column.
   */
  private short[] _coverage;

  private int _base_start;
  private int _base_end;

  private JPanel _panel;

  /** The bracket partners of both sequences, shared by the recursion. */
  private Brackets _brackets;

  public MatchMatrix(Tree tree, int start, int end)
  {
    this(tree, start, end, null);
  }

  private MatchMatrix(Tree tree, int start, int end, Brackets brackets)
  {
    _tree = tree;
    _base_start = start;
    _base_end = end;
    _chunks = null;
    _north_east = _south_west = null;
    _coverage = new short[_base_end - _base_start];
    _brackets = brackets;
  }

  public MatchMatrix(Tree tree) { this(tree, 0, tree.getSequenceLength()); }

  /**
   * The partner of every bracket of the base and the variant: the
   * index of the closing bracket for an opening one and the other way
   * around, or -1 for any other token and for a bracket left without a
   * partner by a syntax error.  The brackets are paired by nesting in
   * the token sequence, since the trees of some languages are too flat
   * to pair them; the trees only tell which type closes which.
   */
  private static final class Brackets
  {
    final int[] _base;
    final int[] _variant;

    Brackets(ChunkList.Chunk[] base, ChunkList.Chunk[] variant)
    {
      java.util.Map<Integer, Integer> closers = new java.util.HashMap<>();
      learnClosers(base, closers);
      learnClosers(variant, closers);
      _base = partners(base, closers);
      _variant = partners(variant, closers);
    }

    /** Records the type that closes each type of opening bracket. */
    private static void learnClosers(ChunkList.Chunk[] chunks,
                                     java.util.Map<Integer, Integer> closers)
    {
      for (ChunkList.Chunk chunk : chunks)
        if (chunk.isGroupStart() && !closers.containsKey(chunk.getType()))
          {
            ChunkList.Chunk balance = chunk.findBalanceChunk();
            if (balance != null)
              closers.put(chunk.getType(), balance.getType());
          }
    }

    private static int[] partners(ChunkList.Chunk[] chunks,
                                  java.util.Map<Integer, Integer> closers)
    {
      int[] result = new int[chunks.length];
      int[] open = new int[chunks.length];
      int depth = 0;
      java.util.Arrays.fill(result, -1);
      for (int i = 0; i < chunks.length; i++)
        {
          int type = chunks[i].getType();
          if (chunks[i].isGroupStart() && closers.containsKey(type))
            open[depth++] = i;
          else if (closers.containsValue(type))
            {
              // A closing bracket closes the innermost open bracket of
              // its type; the ones inside it stay without a partner.
              int k = depth - 1;
              while ((k >= 0) &&
                     (closers.get(chunks[open[k]].getType()) != type))
                k--;
              if (k >= 0)
                {
                  result[open[k]] = i;
                  result[i] = open[k];
                  depth = k;
                }
            }
        }
      return result;
    }
  }

  /**
   * This method walks through chucks and adds all matches to this
   * MatchMatrix.
   */
  private boolean getMatches(ChunkList.Chunk[] chunks, int start, int end)
  {
    boolean result = false;
    int index, length;

    if (_south_west != null) throw new IllegalStateException();
    _chunks = chunks;

    for (index = start; index < end; index += length)
      {
        length = _tree.match(this, chunks, index, end, _base_start, _base_end);
        if (length == 0)
          {
            // System.err.println(_tree.getEntry(chunks[index], null) +
            // " " + chunks[index]);
            index++;
          }
        else result = true;
      }
    return result;
  }
  /**
   * This method adds a row onto the top edge of the plane: top of the
   * first quadrant.  The row represents the next match of variant in
   * base.  The row is empty and will be filled out by successive calls
   * to the method processElement.
   */
  Row expand(int start, int length)
  {
    int y;
    Tile old = _north_east;
    if (_north_east == null)
      {
        int width = _base_end - _base_start;
        _north_east = _south_west =
          new Tile(_base_start, start, width, length);
        return new Row(_north_east, start, length, old);
      }
    else if (start >= (y = _north_east.endY()))
      {
        int height = length + (start - y);
        int width = _base_end - _base_start;
        Tile current = new Tile(_base_start, y, width, height);
        current.setSouth(_north_east);
        for (Tile next = _north_east; next != null; next = next.getWest())
          next.setNorth(current);
        return new Row(_north_east = current, start, length, old);
      }
    else
      return null;
  }

  /**
   * This method is part of the Walker interface.  It is used by Tree to
   * add tiles to the plane for each match that is found.  It should not
   * be used for any other purpose.
   */
  public boolean processElement(Object index, Object argument)
  {
    Row target = (Row)argument;
    int x = ((SegmentCons)index).getFirst();

    if (x < _base_start) return false;
    else if (x >= _base_end) return true;
    else
      {
        Tile current = target.getTile().insert(x, target);
        return true;
      }
  }

  public Difference getDifference(ChunkList.Chunk[] chunks)
  {
    _brackets = new Brackets(_tree.getSequence(), chunks);
    Difference result = getDifference(chunks, 0, chunks.length);
    demoteShortCopies(result);
    // The plane can leave an insertion of whole groups shifted onto the
    // brackets around it; sliding it first puts the brackets back on
    // their own groups, where enforceBrackets would unmatch them.
    joinInserts(result);
    slideGaps(result);
    enforceBrackets(result);
    // Unmatching brackets makes new gaps, so they are slid in turn, and
    // sliding can move a match of a bracket, so the rule is checked again.
    if (slideGaps(result)) enforceBrackets(result);
    joinCopies(result);
    removeEmptyBlocks(result);
    // debugFrame(chunks, 0, chunks.length);
    return result;
  }

  public Difference getDifference(ChunkList.Chunk[] chunks, int start, int end)
  {
    if (_brackets == null)
      _brackets = new Brackets(_tree.getSequence(), chunks);
    Difference anchored = anchorEnds(chunks, start, end);
    if (anchored != null) return anchored;
    else if (getMatches(chunks, start, end))
      {
        Tile best_start = findBestPath();
        Difference result = makeUpSequence(best_start, chunks, start, end);
        (new TreeTrimmer(result, best_start, start, end)).run();
        mapCopyBlocks(result, best_start);
        fillGaps(result, start, end);
        realignCopyBlocks(chunks, start, end, result);
        removeCopies(result);
        return result;
      }
    else return new Difference(_tree.getSequence(), chunks, start, end);
  }

  /**
   * Matches the common start and the common end of the base and the
   * variant directly and diffs only what lies between them, in a plane
   * of its own.  Both ends stop at the first bracket that would break
   * the bracket rule: a matched bracket must have its partner matched
   * to the partner of its counterpart.  An opening bracket at the start
   * is kept only when the end holds its partner at the same place in
   * both sequences.
   *
   * @return the difference, or null when neither end matches.
   */
  private Difference anchorEnds(ChunkList.Chunk[] chunks, int start, int end)
  {
    int max = Math.min(_base_end - _base_start, end - start);
    int head = commonHead(chunks, start, max);
    int tail = commonTail(chunks, end, max - head);
    int[] ends = balanceEnds(start, end, head, tail);
    int tail_first = commonTail(chunks, end, max);
    if (tail_first > tail)
      {
        int[] other = balanceEnds(start, end,
                                  commonHead(chunks, start, max - tail_first),
                                  tail_first);
        if ((other[0] + other[1]) > (ends[0] + ends[1])) ends = other;
      }
    head = ends[0];
    tail = ends[1];
    if ((head + tail) == 0) return null;

    // The middle is diffed on its own, so it need not match the partners
    // of the brackets that the ends keep for having them in the middle,
    // as when the tail ends a method that moved there and the method that
    // was last in the base.  Then those ends stop before such a bracket.
    Difference middle;
    for (;;)
      {
        middle = diffMiddle(chunks, start, end, head, tail);
        int[] kept = keptEnds(start, end, head, tail, middle);
        if ((kept[0] == head) && (kept[1] == tail)) { break; }
        ends = balanceEnds(start, end, kept[0], kept[1]);
        head = ends[0];
        tail = ends[1];
        if ((head + tail) == 0) { return null; }
      }

    Difference result =
      new Difference(_tree.getSequence(), chunks, start, end);
    int base_end = _base_end - tail, middle_end = end - tail;
    if (head > 0) appendUp(result, head, _base_start, start);
    if (middle != null)
      {
        for (Difference.Block block = (Difference.Block)middle.getFirst();
             block != null;
             block = (Difference.Block)block.getNext())
          {
            result.fillEnd(start, block.getStartIndex());
            if (block.isUpBlock())
              {
                Difference.MatchBlock match = (Difference.MatchBlock)block;
                appendUp(result, match.getLength(),
                         match.getMatchStartIndex(), match.getStartIndex());
              }
            else if (block.isCopyBlock())
              {
                Difference.MatchBlock match = (Difference.MatchBlock)block;
                result.appendMatch(match.getLength(),
                                   match.getMatchStartIndex(),
                                   match.getStartIndex());
              }
          }
      }
    result.fillEnd(start, middle_end);
    if (tail > 0) appendUp(result, tail, base_end, middle_end);
    return result;
  }

  /** Appends an up block, merging it into a preceding one it continues. */
  private void appendUp(Difference result, int length, int base, int variant)
  {
    Difference.Block last = (Difference.Block)result.getLast();
    if ((last != null) && last.isUpBlock() &&
        (last.getEndIndex() == variant) &&
        (((Difference.MatchBlock)last).getMatchEndIndex() == base))
      last.setLength(last.getLength() + length);
    else
      result.appendMatch(length, base, variant).mark();
  }

  /**
   * The difference of what lies between the common head and tail of the
   * variant from start to end and of this plane's base, in a plane of its
   * own, or null when one of them is empty.
   */
  private Difference diffMiddle(ChunkList.Chunk[] chunks, int start, int end,
                                int head, int tail)
  {
    int base_start = _base_start + head, base_end = _base_end - tail;
    int middle_start = start + head, middle_end = end - tail;
    if ((middle_end <= middle_start) || (base_end <= base_start))
      {
        return null;
      }
    MatchMatrix plane = new MatchMatrix(_tree, base_start, base_end, _brackets);
    return plane.getDifference(chunks, middle_start, middle_end);
  }

  /**
   * The lengths of head and tail up to the first bracket in each whose
   * partners lie in the middle, but which middle does not match to each
   * other.
   */
  private int[] keptEnds(int start, int end, int head, int tail,
                         Difference middle)
  {
    int[] base = _brackets._base, variant = _brackets._variant;
    int base_from = _base_start + head, base_to = _base_end - tail;
    int from = start + head, to = end - tail;
    int kept_head = head, kept_tail = tail;
    for (int k = 0; k < head; k++)
      {
        int pi = base[_base_start + k], pj = variant[start + k];
        if ((pi >= base_from) && (pi < base_to) && (pj >= from) && (pj < to) &&
            !matches(middle, pj, pi))
          {
            kept_head = k;
            break;
          }
      }
    for (int k = 0; k < tail; k++)
      {
        int pi = base[_base_end - 1 - k], pj = variant[end - 1 - k];
        if ((pi >= base_from) && (pi < base_to) && (pj >= from) && (pj < to) &&
            !matches(middle, pj, pi))
          {
            kept_tail = k;
            break;
          }
      }
    return new int[] { kept_head, kept_tail };
  }

  /** Whether an up block of difference matches variant to base. */
  private static boolean matches(Difference difference, int variant, int base)
  {
    if (difference == null) { return false; }
    for (Difference.Block block = (Difference.Block)difference.getFirst();
         block != null;
         block = (Difference.Block)block.getNext())
      {
        if (block.isUpBlock() && (block.getStartIndex() <= variant) &&
            (variant < block.getEndIndex()))
          {
            return (((Difference.MatchBlock)block).getMatchStartIndex() +
                    variant - block.getStartIndex()) == base;
          }
      }
    return false;
  }

  private int commonHead(ChunkList.Chunk[] chunks, int start, int max)
  {
    int length = 0;
    while ((length < max) &&
           _tree.isEqual(_base_start + length, chunks[start + length]))
      length++;
    return length;
  }

  private int commonTail(ChunkList.Chunk[] chunks, int end, int max)
  {
    int length = 0;
    while ((length < max) &&
           _tree.isEqual(_base_end - 1 - length, chunks[end - 1 - length]))
      length++;
    return length;
  }

  /**
   * Shortens a common head and tail until every bracket in them obeys
   * the bracket rule.  The head is scanned forwards and stops at a
   * closing bracket that does not close the last open one, the tail is
   * scanned backwards likewise, and a bracket whose partner lies outside
   * this plane stops either one.  An opening bracket left open by the
   * head must then either have its partner in the tail, at the same
   * place in both sequences, or have its partner in the middle in both
   * sequences, which the middle must then match; otherwise the head
   * stops before it.  The closing brackets left open by the tail are
   * treated likewise.
   *
   * @return the new lengths of head and tail.
   */
  private int[] balanceEnds(int start, int end, int head, int tail)
  {
    int[] base = _brackets._base, variant = _brackets._variant;
    int[] opens = new int[head], closes = new int[tail];
    int open_count = 0, close_count = 0, k;

    for (k = 0; k < head; k++)
      {
        int i = _base_start + k, j = start + k;
        int pi = base[i], pj = variant[j];
        if ((pi < 0) && (pj < 0)) continue;
        else if ((pi < 0) || (pj < 0) || ((pi > i) != (pj > j))) break;
        else if (pj > j)
          {
            if ((pi >= _base_end) || (pj >= end)) break;
            opens[open_count++] = k;
          }
        else if ((open_count == 0) ||
                 (pi != _base_start + opens[open_count - 1]) ||
                 (pj != start + opens[open_count - 1]))
          break;
        else open_count--;
      }
    head = k;

    for (k = 0; k < tail; k++)
      {
        int i = _base_end - 1 - k, j = end - 1 - k;
        int pi = base[i], pj = variant[j];
        if ((pi < 0) && (pj < 0)) continue;
        else if ((pi < 0) || (pj < 0) || ((pi < i) != (pj < j))) break;
        else if (pj < j)
          {
            if ((pi < _base_start) || (pj < start)) break;
            closes[close_count++] = k;
          }
        else if ((close_count == 0) ||
                 (pi != _base_end - 1 - closes[close_count - 1]) ||
                 (pj != end - 1 - closes[close_count - 1]))
          break;
        else close_count--;
      }
    tail = k;

    // Shortening one end only moves brackets into the middle, which
    // can only settle other brackets, so this repeats until it holds.
    boolean changed = true;
    while (changed)
      {
        changed = false;
        int base_from = _base_start + head, base_to = _base_end - tail;
        int from = start + head, to = end - tail;
        for (int n = 0; (n < open_count) && !changed; n++)
          {
            int i = base[_base_start + opens[n]];
            int j = variant[start + opens[n]];
            boolean paired = (i >= base_to) && (j >= to) &&
              ((_base_end - i) == (end - j));
            boolean inside = (i < base_to) && (j < to);
            if (!paired && !inside)
              {
                head = opens[n];
                open_count = n;
                changed = true;
              }
          }
        for (int n = 0; (n < close_count) && !changed; n++)
          {
            int i = base[_base_end - 1 - closes[n]];
            int j = variant[end - 1 - closes[n]];
            boolean paired = (i < base_from) && (j < from) &&
              ((i - _base_start) == (j - start));
            boolean inside = (i >= base_from) && (j >= from);
            if (!paired && !inside)
              {
                tail = closes[n];
                close_count = n;
                changed = true;
              }
          }
      }
    return new int[] { head, tail };
  }

  /** How far slideGaps moves an insertion or a deletion at most. */
  private static final int SLIDE_LIMIT = 64;

  /**
   * Moves every insertion and every deletion between two up blocks to
   * a canonical place.  Where the tokens next to such a gap repeat its
   * own, the gap can slide along them without changing the difference.
   * The plane leaves it wherever its splitting into matches happened to
   * end, so two differences against the same base can place the same
   * change differently, which a merge then takes for two changes.  Of
   * the places a gap can take, the first best one is chosen, by these
   * preferences in falling order: its tokens pair their brackets among
   * themselves, it ends with a token that ends a unit, the token before
   * it ends one, its first token does not end one, it ends with a
   * terminator, and the token before it is one.  A token ends a unit
   * when it is a terminator but no bracket, such as a semicolon or the
   * last token of a line, so a gap breaks after a semicolon rather than
   * before it.  A place whose tokens do not pair their brackets is not
   * taken when moving there would move a bracket into the gap or out of
   * it, for that bracket was matched to its own group.
   *
   * @return whether any gap moved.
   */
  private boolean slideGaps(Difference result)
  {
    boolean moved = false;
    ChunkList.Chunk[] base = result.getBaseChunks();
    ChunkList.Chunk[] variant = result.getVariantChunks();
    Difference.Block block = (Difference.Block)result.getFirst();
    while (block != null)
      {
        Difference.Block next = (Difference.Block)block.getNext();
        if ((next != null) && block.isUpBlock() && next.isInsertBlock() &&
            (next.getNext() != null) &&
            ((Difference.Block)next.getNext()).isUpBlock())
          {
            Difference.MatchBlock after =
              (Difference.MatchBlock)next.getNext();
            Difference.MatchBlock before = (Difference.MatchBlock)block;
            if (before.getMatchEndIndex() == after.getMatchStartIndex())
              moved |= slide(before, after, next, variant, _brackets._variant);
          }
        else if ((next != null) && block.isUpBlock() && next.isUpBlock())
          {
            Difference.MatchBlock before = (Difference.MatchBlock)block;
            Difference.MatchBlock after = (Difference.MatchBlock)next;
            if (before.getMatchEndIndex() < after.getMatchStartIndex())
              moved |= slide(before, after, null, base, _brackets._base);
          }
        block = next;
      }
    return moved;
  }

  /**
   * Slides the gap between two up blocks: the insertion gap when it is
   * not null, which lies in the variant, or else the deletion between
   * them, which lies in the base.
   *
   * @return whether the gap moved.
   */
  private boolean slide(Difference.MatchBlock before,
                     Difference.MatchBlock after, Difference.Block gap,
                     ChunkList.Chunk[] chunks, int[] partners)
  {
    int start, end;
    if (gap != null)
      {
        start = gap.getStartIndex();
        end = gap.getEndIndex();
      }
    else
      {
        start = before.getMatchEndIndex();
        end = after.getMatchStartIndex();
      }
    int left = 0, right = 0;
    while ((left < SLIDE_LIMIT) && (left < before.getLength() - 1) &&
           chunks[start - left - 1].equals(chunks[end - left - 1]))
      left++;
    while ((right < SLIDE_LIMIT) && (right < after.getLength() - 1) &&
           chunks[start + right].equals(chunks[end + right]))
      right++;
    if ((left == 0) && (right == 0)) return false;

    int best = 0, best_score = -1;
    for (int shift = -left; shift <= right; shift++)
      {
        int from = start + shift, to = end + shift;
        int low = Math.min(shift, 0), high = Math.max(shift, 0);
        boolean pairs = pairsWithin(partners, from, to);
        if (!pairs &&
            (hasBracket(partners, start + low, start + high) ||
             hasBracket(partners, end + low, end + high)))
          continue;
        int score = 0;
        if (pairs) score += 32;
        if (endsUnit(chunks, partners, to - 1)) score += 16;
        if ((from == 0) || endsUnit(chunks, partners, from - 1)) score += 8;
        if (!endsUnit(chunks, partners, from)) score += 4;
        if (chunks[to - 1].isTerminator()) score += 2;
        if ((from == 0) || chunks[from - 1].isTerminator()) score += 1;
        if (score > best_score)
          {
            best = shift;
            best_score = score;
          }
      }
    if (best == 0) return false;

    before.setLength(before.getLength() + best);
    after.setStartIndex(after.getStartIndex() + best);
    after.setMatchStartIndex(after.getMatchStartIndex() + best);
    after.setLength(after.getLength() - best);
    if (gap != null) gap.setStartIndex(gap.getStartIndex() + best);
    return true;
  }

  /**
   * Whether the token at index ends a unit: it is a terminator, but no
   * bracket, as every closing bracket is a terminator too.
   */
  private static boolean endsUnit(ChunkList.Chunk[] chunks, int[] partners,
                                  int index)
  {
    return chunks[index].isTerminator() && (partners[index] < 0);
  }

  /** Whether a bracket lies from start up to end. */
  private static boolean hasBracket(int[] partners, int start, int end)
  {
    for (int i = start; i < end; i++)
      if (partners[i] >= 0) return true;
    return false;
  }

  /** Whether every bracket from start up to end has its partner there. */
  private static boolean pairsWithin(int[] partners, int start, int end)
  {
    for (int i = start; i < end; i++)
      if ((partners[i] >= 0) &&
          ((partners[i] < start) || (partners[i] >= end)))
        return false;
    return true;
  }

  /**
   * Enforces the bracket rule on a finished difference: a matched
   * bracket whose partner is not matched to the partner of its
   * counterpart breaks the rule.  When the bracket lies in an up block
   * and its partner is inserted, the partner is matched to the partner
   * of the counterpart, if the match keeps the up blocks in order and
   * that bracket is free or held by a bracket that breaks the rule
   * itself, which then loses it.  This moves the match of a closing
   * bracket that an insertion of whole groups shifted onto the wrong
   * group.  Any other bracket that breaks the rule loses its match and
   * becomes an insertion of its own.  Either can break the rule for
   * another bracket, so this repeats until no bracket breaks it.
   *
   * @return the number of brackets that lost their match.
   */
  private int enforceBrackets(Difference result)
  {
    int[] base = _brackets._base, variant = _brackets._variant;
    int[] map = new int[variant.length];
    int[] up = new int[variant.length];
    int[] owner = new int[base.length];
    boolean[] tried = new boolean[variant.length];
    boolean[] broken = new boolean[variant.length];
    int cut = 0;
    for (;;)
      {
        // Cutting a bracket out of a copy can leave a single token of it.
        demoteShortCopies(result);
        java.util.Arrays.fill(map, -1);
        java.util.Arrays.fill(up, -1);
        java.util.Arrays.fill(owner, -1);
        for (Difference.Block block = (Difference.Block)result.getFirst();
             block != null;
             block = (Difference.Block)block.getNext())
          if (block.isMatched())
            for (int j = block.getStartIndex(); j < block.getEndIndex(); j++)
              {
                int i = ((Difference.MatchBlock)block).mapIndex(j);
                map[j] = i;
                if (block.isUpBlock())
                  {
                    up[j] = i;
                    owner[i] = j;
                  }
              }

        java.util.ArrayList<Integer> breaking = new java.util.ArrayList<>();
        for (int j = 0; j < variant.length; j++)
          {
            int i = map[j];
            broken[j] = (i >= 0) && (variant[j] >= 0) && (base[i] >= 0) &&
              (map[variant[j]] != base[i]);
            if (broken[j]) breaking.add(j);
          }

        boolean repaired = false;
        for (int j : breaking)
          if (broken[j] && repair(result, j, map, up, owner, tried, broken))
            repaired = true;
        if (repaired) continue;

        int before = cut;
        Difference.Block block = (Difference.Block)result.getFirst();
        for (int j : breaking)
          {
            Difference.Block holder = findMatch(block, j);
            if (holder == null)
              holder = findMatch((Difference.Block)result.getFirst(), j);
            if (holder == null) continue;
            block = unmatch((Difference.MatchBlock)holder, j);
            cut++;
          }
        if (cut == before) break;
      }
    joinInserts(result);
    return cut;
  }

  /**
   * Matches the inserted partner of the bracket at index, which an up
   * block matches, to the partner of its counterpart, taking that from
   * a bracket that breaks the rule.
   *
   * @return whether the partner is matched now.
   */
  private boolean repair(Difference result, int index, int[] map, int[] up,
                         int[] owner, boolean[] tried, boolean[] broken)
  {
    int[] base = _brackets._base, variant = _brackets._variant;
    int partner = variant[index];
    int other = (up[index] < 0) ? -1 : base[up[index]];
    if ((other < 0) || (map[partner] >= 0) || tried[partner] ||
        !_tree.isEqual(other, result.getVariantChunks()[partner]))
      return false;
    int holder = owner[other];
    if ((holder >= 0) && (!broken[holder] || (holder == index)))
      return false;
    if (holder >= 0) up[holder] = -1;
    boolean fits = fitsUp(up, partner, other);
    if (holder >= 0) up[holder] = other;
    Difference.Block block =
      findBlock((Difference.Block)result.getFirst(), partner);
    if (!fits || (block == null) || !block.isInsertBlock()) return false;
    if (holder >= 0)
      {
        unmatch((Difference.MatchBlock)
                findMatch((Difference.Block)result.getFirst(), holder),
                holder);
        map[holder] = up[holder] = -1;
        broken[holder] = false;
      }
    matchAt((Difference.InsertBlock)block, partner, other);
    tried[partner] = true;
    map[partner] = up[partner] = other;
    owner[other] = partner;
    return true;
  }

  /** Finds the match block holding index, starting at block. */
  private Difference.Block findMatch(Difference.Block block, int index)
  {
    for (; block != null; block = (Difference.Block)block.getNext())
      if (block.isMatched() && block.contains(index)) return block;
    return null;
  }

  /** Finds the block holding index, starting at block. */
  private Difference.Block findBlock(Difference.Block block, int index)
  {
    for (; block != null; block = (Difference.Block)block.getNext())
      if (block.contains(index)) return block;
    return null;
  }

  /**
   * Tells whether matching variant index to base index keeps the up
   * blocks in order: every up match before index is before base in the
   * base, and every one after it is after base.
   */
  private boolean fitsUp(int[] up, int index, int base)
  {
    for (int j = index - 1; j >= 0; j--)
      if (up[j] >= 0)
        {
          if (up[j] >= base) return false;
          else break;
        }
    for (int j = index + 1; j < up.length; j++)
      if (up[j] >= 0)
        {
          if (up[j] <= base) return false;
          else break;
        }
    return true;
  }

  /** Matches the token at index of an insert block to base. */
  private void matchAt(Difference.InsertBlock block, int index, int base)
  {
    if (index > block.getStartIndex()) block.split(index);
    Difference.Block piece = block;
    if (block.getEndIndex() > index + 1) piece = block.split(index + 1);
    ((Difference.InsertBlock)piece).toUp(base);
  }

  /**
   * Turns the token at index of a match block into an insertion.
   *
   * @return the block that now holds index.
   */
  private Difference.Block unmatch(Difference.MatchBlock block, int index)
  {
    if (index > block.getStartIndex()) block.split(index);
    if (block.getEndIndex() > index + 1)
      block = (Difference.MatchBlock)block.split(index + 1);
    return block.demote();
  }

  /** The fewest tokens a copy block keeps; a shorter one is an insertion. */
  private static final int MIN_COPY = 2;

  /**
   * What a matched token adds to the score of a path through the plane,
   * and what each match takes off it: a single token counts a quarter of
   * a token in a longer match, so that it decides only where nothing
   * longer competes.
   */
  private static final int TOKEN_SCORE = 4;
  private static final int MATCH_COST = 3;

  /**
   * Turns every copy block shorter than MIN_COPY into an insertion: a
   * single token found elsewhere in the base, such as an operator or a
   * keyword, is no copy and no move of anything.
   */
  /**
   * Joins two adjacent copies into one where the base holds the tokens of
   * one right next to the source of the other.  A common head or tail can
   * take the first tokens of a moved block, such as public int, for the
   * same tokens of what follows it, and the move then shows as two
   * copies from different places.
   */
  private void joinCopies(Difference result)
  {
    ChunkList.Chunk[] base = _tree.getSequence();
    Difference.Block block = (Difference.Block)result.getFirst();
    while (block != null)
      {
        Difference.Block next = (Difference.Block)block.getNext();
        if (block.isCopyBlock() && (next != null) && next.isCopyBlock() &&
            (next.getStartIndex() == block.getEndIndex()))
          {
            Difference.MatchBlock first = (Difference.MatchBlock)block;
            Difference.MatchBlock second = (Difference.MatchBlock)next;
            int before = second.getMatchStartIndex() - first.getLength();
            int after = first.getMatchEndIndex();
            if (sameTokens(base, before, first.getMatchStartIndex(),
                           first.getLength()))
              {
                second._start = first._start;
                second._length += first._length;
                second._base_start = before;
                first.delete();
              }
            else if (sameTokens(base, after, second.getMatchStartIndex(),
                                second.getLength()))
              {
                first._length += second._length;
                second.delete();
                next = first;
              }
          }
        block = next;
      }
  }

  /**
   * Removes the blocks without tokens.  TreeTrimmer can shorten an up
   * block to nothing, and the empty block keeps its place in the base,
   * which can lie after the matches that follow it.  It stays until here
   * because mapCopyBlocks walks the blocks in step with the tiles.
   */
  private void removeEmptyBlocks(Difference result)
  {
    Difference.Block block = (Difference.Block)result.getFirst();
    while (block != null)
      {
        Difference.Block next = (Difference.Block)block.getNext();
        if (block.getLength() == 0) { block.delete(); }
        block = next;
      }
  }

  /**
   * Whether the length base tokens from from are the same as those from
   * source, and from lies inside this plane.
   */
  private boolean sameTokens(ChunkList.Chunk[] base, int from, int source,
                             int length)
  {
    if ((from < _base_start) || (from + length > _base_end) ||
        (from == source))
      {
        return false;
      }
    for (int i = 0; i < length; i++)
      {
        if (!base[from + i].equals(base[source + i])) { return false; }
      }
    return true;
  }

  private void demoteShortCopies(Difference result)
  {
    Difference.Block block = (Difference.Block)result.getFirst();
    while (block != null)
      {
        Difference.Block next = (Difference.Block)block.getNext();
        if (block.isCopyBlock() && (block.getLength() < MIN_COPY))
          {
            if (block.getLength() == 0) block.delete();
            else ((Difference.MatchBlock)block).demote();
          }
        block = next;
      }
  }

  /** Joins insertions, and up blocks, that continue each other. */
  private void joinInserts(Difference result)
  {
    Difference.Block block = (Difference.Block)result.getFirst();
    while (block != null)
      {
        Difference.Block next = (Difference.Block)block.getNext();
        if (next == null) break;
        else if ((block.isInsertBlock() && next.isInsertBlock() &&
                  (block.getEndIndex() == next.getStartIndex())) ||
                 (block.isUpBlock() && next.isUpBlock() &&
                  ((Difference.MatchBlock)block).isExtendedBy(next)))
          {
            block.setLength(block.getLength() + next.getLength());
            next.delete();
          }
        else block = next;
      }
  }

  /**
   * Start with an empty tile and return the next match in the lower
   * path.
   */
  private Tile findNextUp(Tile current, int limit)
  {
    if (null == current) return null;
    else if (null == (current = current.getNorth())) return null;
    else if (null == (current = current.alignEast(limit))) return null;
    else if (!current.isEmpty()) return current;
    else if (null != current.getEast()) return current.getEast();
    else return findNextUp(current, limit);
  }

  private Tile findLowerPath()
  {
    Tile last = null;
    Tile current = _south_west.isEmpty() ? _south_west.getEast() : _south_west;
    while (current != null)
      {
        current.setDownLink(last);
        last = current;
        current = findNextUp(current.getEast(), current.endX());
      }
    return last;
  }

  private Tile splitEmpty(Tile current)
  {
    int end;
    for (Tile north = current.getNorth();
         (north != null) && ((end = north.endX()) < current.endX());
         north = north.getEast())
      if ((north.getUpLink() != north.getEast().getUpLink()) ||
          (north.getMaxLength() != north.getEast().getMaxLength()))
        return current.splitVertically(end);
    return current;
  }

  private void updateMatchMaxLength(Tile current, Tile last_end)
  {
    Tile east = current.getEast();
    Tile previous = (east == null) ? null : east.getNorth();
    if (previous == null);
    else if ((previous.getUpLink() == null) &&
             (previous.getX() <= last_end.getX()))
      previous = last_end;

    current.setMatchUpLink(previous);
  }

  private void updateEmptyMaxLength(Tile current, Tile last_end)
  {
    Tile east = current.getEast();
    Tile north = current.getNorth();
    int limit = current.endX();
    if ((east != null) && east.isEmpty()) east = east.getUpLink();
    if (null == north) current.setUpLink(east);
    else
      {
        if ((north.getUpLink() == null) && (north.getX() <= last_end.getX()))
          north = last_end;

        Tile last = null;
        while ((north != null) && (north.endX() < limit))
          {
            if (max(last, north) == last)
              {
                Tile split = current.splitVertically(last.endX());
                split.setUpLink(last.isEmpty() ? last.getUpLink() : last);
              }
            else if (max(east, north) == east) break;
            last = north;
            north = north.getEast();
          }
        if ((last != null) && max(last, north) == last)
          {
            Tile split = current.splitVertically(last.endX());
            split.setUpLink(last.isEmpty() ? last.getUpLink() : last);
          }
        Tile best = max(east, north);
        if (best == null) current.setUpLink(null);
        else if (best.isEmpty()) current.setUpLink(best.getUpLink());
        else current.setUpLink(best);
      }
  }

  private Tile max(Tile current, Tile longest)
  {
    if (current == null)
      return longest;
    else if (longest == null)
      return current;
    else if (current.getMaxLength() > longest.getMaxLength())
      return current;
    else if (current.getMaxLength() < longest.getMaxLength())
      return longest;
    else if (current.getX() >= longest.getX()) // bias towards compacter path.
      return current;
    else
      return longest;
  }

  private Tile advanceLimit(Tile limit, Tile start)
  {
    if (limit == null)
      return limit;
    else if (limit.getDownLink() == null)
      return limit;
    else if (limit.getDownLink().getY() >= start.getY())
      return limit.getDownLink();
    else
      return limit;
  }

  private Tile findFirst(Tile limit, Tile start)
  {
    if (limit == null)
      return start;
    else if (limit.getY() == start.getY())
      return limit;
    else
      return start.splitVertically(limit.getX() + limit.getWidth());
  }

  private Tile findBestPath()
  {
    Tile limit = findLowerPath();
    Tile longest = _north_east.isEmpty() ? _north_east.getWest() : _north_east;
    Tile last_end = longest;
    for (Tile start = _north_east.getSouth();
         start != null;
         start = start.getSouth())
      {
        Tile next_last_end = last_end;
        limit = advanceLimit(limit, start);
        for (Tile current = findFirst(limit, start);
             current != null;
             current = current.getWest())
          {
            if (current.isEmpty())
              {
                // splitEmpty(current);
                updateEmptyMaxLength(current, last_end);
              }
            else
              {
                updateMatchMaxLength(current, last_end);
                longest = max(current, longest);
                next_last_end = current;
                if (current.endX() <= last_end.getX())
                  break;
              }
          }
        if (next_last_end.getX() <= last_end.getX())
          last_end = next_last_end;
      }
    return longest;
  }

  private Difference makeUpSequence(Tile first, ChunkList.Chunk[] chunks,
                                    int start, int end)
  {
    Difference result =
      new Difference(_tree.getSequence(), chunks, start, end);
    for (Tile last = null, current = first;
         current != null;
         current = current.getUpLink())
      {
        current.mark(result);
        last = current;
      }
    return result;
  }

  private void refineError(Tile start, Difference.MatchBlock match_block)
  {
    if (match_block == null)
      System.err.println("missed <end>");
    else
      System.err.println("missed " + match_block.getStartIndex());
    for (Tile miss = start; miss != null; miss = miss.getEast())
      System.err.println("\t" + miss + " " + miss.isEmpty());
  }

  private class TreeTrimmer implements Runnable
  {
    private Difference.MatchBlock _block;
    private Tile _tile;
    private Tile _last;
    private int _start, _end;

    public TreeTrimmer(Difference difference, Tile tile, int start, int end)
    {
      _block = (Difference.MatchBlock)difference.getFirst();
      _tile = tile;
      _last = null;
      _start = start;
      _end = end;
    }

    public void run() { treeTrim(_start, _end); }

    private int treeTrim(int start, int end)
    {
      while ((_block != null) && (_tile != null) && (start < end))
        start = walkBlock(start, end);
      return start;
    }

    private int walkBlock(int start, int end)
    {
      Difference.Block entry = _block;
      Tile tile = _tile, last = _last;
      int limit = (_block == null) ? end : Math.min(end, _block.getEndIndex());
      for (;start < limit; start++)
        {
          ChunkList.Chunk chunk = _chunks[start];
          // A group that a syntax error left without its end is not one.
          ChunkList.Chunk balance =
            chunk.isGroupStart() ? chunk.findBalanceChunk() : null;
          if (balance != null)
            {
              /* System.err.println("Matching: " + chunk.getText() +
                                 "\t" + chunk.getIndex() +
                                 "\t" + balance.getText() +
                                 "\t" + balance.getIndex() +
                                 "\t" + entry.contains(chunk)); */
              start = treeTrim(start + 1, balance.getIndex());
              /* System.err.println("Matched:  " + _chunks[start].getText() +
                 "\t" + _chunks[start].getIndex()); */

              if (entry.contains(chunk))
                {
                  if ((_block != null) &&
                      !inBase((Difference.MatchBlock)entry, chunk))
                    shorten(start);
                }
              else if ((entry.contains((ChunkList.Chunk)chunk.getNext())) &&
                       steal((Difference.MatchBlock)entry, tile, last, chunk));
              else if (_block != null) shorten(start);
            }
          /* else System.err.println("No match: " + chunk.getText() +
             "\t" + chunk.getIndex()); */
        }
      if ((_block == entry) && (start >= _block.getEndIndex())) advance();
      return start;
    }

    private boolean inBase(Difference.MatchBlock entry, ChunkList.Chunk chunk)
    {
      Difference.MatchBlock block = (Difference.MatchBlock)_block;
      int index = entry.mapIndex(chunk.getIndex());
      ChunkList.Chunk other = _tree.getSequence()[index];
      ChunkList.Chunk balance = other.findBalanceChunk();
      // System.err.println(chunk + " => " + other + " => " + balance);
      // System.err.println(entry);
      // Without its end, the group of the base cannot be split.
      return (balance == null) || block.baseContains(balance);
    }

    /**
     * Moves chunk, the variant token before block, from the block before
     * into block, which then matches it to the base token before its
     * match, if that token is the same as chunk and lies in this plane.
     */
    private boolean steal(Difference.MatchBlock block,
                          Tile tile, Tile last_tile, ChunkList.Chunk chunk)
    {
      Difference.Block last_block = (Difference.Block)block.getPrev();
      int base = block.getMatchStartIndex() - 1;
      if (last_block == null) return false;
      else if ((base < _base_start) ||
               !_tree.getSequence()[base].equals(chunk))
        return false;
      // chunk must be the last token of the block before: where a gap
      // lies between them, an equal last token is another one, and
      // taking it from that block would leave the chunk unmatched.
      else if ((last_block.getEndIndex() == block.getStartIndex()) &&
               _chunks[last_block.getEndIndex() - 1].equals(chunk))
        {
          tile.adjust(last_tile, 1, BASE_MARKED);
          last_block.setLength(last_block.getLength() - 1);
          block.setStartIndex(block.getStartIndex() - 1);
          block.setMatchStartIndex(block.getMatchStartIndex() - 1);
          block.setLength(block.getLength() + 1);

          // System.err.println("Stealing " + chunk +
          //         " " + _chunks[last_block.getEndIndex() - 1]);
          // System.err.println("         " + tile);
          // System.err.println("         " + last_tile);
          return true;
        }
      else return false;
    }

    private void shorten(int end)
    {
      int start = _block.getStartIndex();
      // System.err.println("Shorten " + end + " " + start);
      // System.err.println("  " + _block);
      if (_block.contains(end)) _block.setLength(end - start);
    }

    private void advance()
    {
      _block = (Difference.MatchBlock)_block.getNext();
      _last = _tile;
      while ((_block != null) && (_tile.getVariant() < _block.getStartIndex()))
        _tile = _tile.getUpLink();
    }
  }

  /** Map copy blocks. */
  private void mapCopyBlocks(Difference result, Tile up)
  {
    Tile current, match, last = null;
    Difference.MatchBlock match_block;
    for (current = _south_west,
           match_block = (Difference.MatchBlock)result.getFirst();
         (current != null) && (match_block != null);
         current = current.getNorth(),
           up = up.getUpLink(),
           match_block = (Difference.MatchBlock)match_block.getNext())
      {
        for (; (current.getY() + current.getHeight()) <
               match_block.getEndIndex();
             current = current.getNorth())
          {
            if (null == (match = current.findMatch()))
              refineError(current, match_block);
            else
              {
                match.select(match_block, last);
                last = match;
              }
          }
        last = up;
      }
    for (;current != null; current = current.getNorth())
      {
        if (null == (match = current.findMatch()))
          refineError(current, null);
        else
          {
            match.select(result, last);
            last = match;
          }
      }
  }

  /** add insertion blocks */
  private void fillGaps(Difference result, int start, int end)
  {
    Difference.MatchBlock match_block;
    for (match_block = (Difference.MatchBlock)result.getFirst();
         match_block != null;
         match_block = (Difference.MatchBlock)match_block.getNext())
      result.fillGap(match_block, start);
    result.fillEnd(start, end);
  }

  /** try to expand copy blocks */
  private void realignCopyBlocks(ChunkList.Chunk[] chunks, int start, int end,
                                 Difference result)
  {
    Difference.MatchBlock last = null;
    if (result.getLength() > 1)
      for (Difference.Block block = (Difference.Block)result.getFirst();
           block != null;)
        if (block.isUpBlock())
          {
            last = (Difference.MatchBlock)block;
            block = (Difference.Block)block.getNext();
          }
        else
          {
            Difference.Block head = block, tail = block, longest = null;
            boolean recurs = (last != null) && last.isShortened();
            int new_start =
              (last == null) ? _base_start : last.getMatchEndIndex();
            while ((block != null) && !block.isUpBlock())
              {
                if (block.isCopyBlock())
                  {
                    recurs = true;
                    if ((longest == null) ||
                        (block.getLength() > longest.getLength()))
                      longest = block;
                  }
                tail = block;
                block = (Difference.Block)block.getNext();
              }
            // The plane matches greedily, so the copies can end on text
            // whose in-place counterpart lies behind a short match that
            // follows them, as when a reformatting adds a brace: the
            // added brace matches the old one, and the text between the
            // old brace and the next match is left unmatched.  Then that
            // short match is diffed again together with the copies.
            while (recurs && (block != null) &&
                   isTransposed(chunks, head.getStartIndex(),
                                (Difference.MatchBlock)block))
              {
                Difference.Block after = (Difference.Block)block.getNext();
                tail = ((Difference.MatchBlock)block).demote();
                block = after;
              }
            if (recurs)
              {
                int new_end = (block == null) ? _base_end :
                  ((Difference.MatchBlock)block).getMatchStartIndex();
                /*
                if ((longest != null) &&
                    (longest.getLength() > (new_end - new_start)))
                  {
                    System.err.println("C " + new_start + " " + new_end +
                                       " " + (new_end - new_start));
                    System.err.println("  " + longest);
                  }
                */
                recurseGetDifference(chunks, head, tail, new_start, new_end);
              }
          }
  }

  /**
   * Whether the match anchor is followed, without an insertion, by a
   * match that leaves base text unmatched after it, and more of the
   * variant text between from and anchor than anchor holds is that base
   * text.
   */
  private boolean isTransposed(ChunkList.Chunk[] chunks, int from,
                               Difference.MatchBlock anchor)
  {
    Difference.Block after = (Difference.Block)anchor.getNext();
    if ((after == null) || !after.isUpBlock() ||
        (after.getStartIndex() != anchor.getEndIndex()))
      {
        return false;
      }
    ChunkList.Chunk[] base = _tree.getSequence();
    int start = anchor.getStartIndex();
    int gap = anchor.getMatchEndIndex();
    int limit = Math.min(((Difference.MatchBlock)after).getMatchStartIndex() -
                         gap, start - from);
    for (int length = limit; length > anchor.getLength(); length--)
      {
        if (base[gap].equals(chunks[start - length]))
          {
            int i = 1;
            while ((i < length) &&
                   base[gap + i].equals(chunks[start - length + i]))
              {
                i++;
              }
            if (i == length) { return true; }
          }
      }
    return false;
  }

  private void removeCopies(Difference diff)
  {
    Difference.Block last = null, current = (Difference.Block)diff.getFirst();
    while (current != null)
      {
        /*
        if ((current instanceof Difference.MatchBlock) &&
            (((Difference.MatchBlock)current).getMatchStartIndex() >=
             ((Difference.MatchBlock)current).getMatchEndIndex()))
          System.err.println("$$$ " + current + " " +
                             ((Difference.MatchBlock)current).
                             getMatchStartIndex() + " " +
                             ((Difference.MatchBlock)current).
                             getMatchEndIndex());
        */
        if ((!current.isCopyBlock()) ||
            (getCoverage(((Difference.MatchBlock)current).getMatchStartIndex())
             == (BASE_USED | BASE_COVERED)))
          {
            last = current;
            current = (Difference.Block)current.getNext();
          }
        else if ((last == null) || !last.isInsertBlock())
          {
            Difference.Block next = (Difference.Block)current.getNext();
            last = ((Difference.MatchBlock)current).demote();
            current = next;
          }
        else
          {
            Difference.Block next = (Difference.Block)current.getNext();
            ((Difference.InsertBlock)last).
              extend((Difference.MatchBlock)current);
            current = next;
          }
      }
  }

  private void recurseGetDifference(ChunkList.Chunk[] chunks,
                                    Difference.Block first,
                                    Difference.Block last,
                                    int base_start,
                                    int base_end)
  {
    Difference.Block previous = (Difference.Block)first.getPrev();
    boolean shorter = (previous == null) ? false : previous.isShortened();
    int delta = ((previous instanceof Difference.MatchBlock) ?
                 ((Difference.MatchBlock)previous).depthDelta() : 0);
    int variant_start =
      first.getStartIndex() + (shorter && (delta > 0) ? 1 : 0);
    int variant_end = last.getEndIndex();

    if (shorter && (delta < 0)) base_start += 1;
    int base_length = base_end - base_start;

    if (base_length > 0)
      {
        MatchMatrix plane =
          new MatchMatrix(_tree, base_start, base_end, _brackets);
        Difference result = plane.getDifference(chunks,
                                                variant_start,
                                                variant_end);
        setCoverage(result);
        ((Difference)first.getParent()).join(result, first);
      }
  }

  private short getCoverage(int i) { return _coverage[i - _base_start]; }

  private void setCoverage(int i, short value)
  {
    try { _coverage[i - _base_start] |= value; }
    catch (ArrayIndexOutOfBoundsException bounds)
      {
        System.err.println("Coverage " + i + "\t" +
                           _base_start + "\t" + _coverage.length);
        bounds.printStackTrace();
      }
  }

  private void setCoverage(Tile tile, short value)
  {
    int start = tile.getBase(), end = start + tile.getLength();
    for (int i = start; i < end; i++)
      setCoverage(i, value);
  }

  private void setCoverage(Difference.MatchBlock block, short value)
  {
    int start = block.getMatchStartIndex(), end = block.getMatchEndIndex();
    for (int i = start; i < end; i++)
      setCoverage(i, value);
  }

  private void setCoverage(Difference difference)
  {
    for (Difference.Block block = (Difference.Block)difference.getFirst();
         block != null;
         block = (Difference.Block)block.getNext())
      if (block.isUpBlock())
        setCoverage((Difference.MatchBlock)block, BASE_MARKED);
      else if (block.isCopyBlock())
        setCoverage((Difference.MatchBlock)block, BASE_USED);
      else if (block.isRenameBlock())
        setCoverage((Difference.MatchBlock)block, BASE_MARKED);
  }

  private final int _margin = 1;
  private final int _scale = 4;

  /**
   * A MatchMatrix is composed off a set of rectangular tiles.  This
   * class describes those tiles.  Each tile is linked to one neighbor
   * on each edge.
   */
  private class Tile
  {
    /** This is the x coordinate of the lower left corner of the tile. */
    private int _start_x;
    /** This is the y coordinate of the lower left corner of the tile. */
    private int _start_y;
    /** The difference between the tile start and the variant start. */
    private int _y_offset;
    /** This is the width of the tile (this is redundant information). */
    private int _width;
    /** This is the heigth of the tile (this is redundant information). */
    private int _height;
    /** This is the neighbor above the left edge of the tile. */
    private Tile _north;
    /** This is the neighbor to the right of the bottom edge of the tile. */
    private Tile _east;
    /** This is the neighbor below the right edge of the tile. */
    private Tile _south;
    /** This is the neighbor to the left of the top edge of the tile. */
    private Tile _west;
    /** This is the length of the match represented by this tile. */
    private int _length;
    /** This is the length of the best up sequence that includes this tile. */
    private int _max_length;
    /**
     * This is the next tile of the best up sequence that includes this
     * tile.
     */
    private Tile _up_link;
    /**
     * This is the next tile of the lower limit for the best up sequence
     * that includes this tile.
     */
    private Tile _down_link;
    /**
     * This is the amount that needs to be trimmed off this tile so
     * that it fits into the best up sequence that includes this tile.
     */
    private int _trim;
    /**
     * This is the amount that this tile can be extended backwards and
     * still fit into the best up sequence that includes this tile.
     */
    private int _extend;
    /**
     * This is the amount that the tile overlaps the tile pointed to by
     * _up_link.
     */
    private int _overlap;

    /**
     * When true, this variable indicated that the tile belongs to the
     * best up sequence (used for debugging display).
     */
    private boolean _best;

    /**
     * This constructor is only for use in this class.
     * @see #splitHorizontally
     * @see #splitVertically
     */
    protected Tile(int start_x, int start_y, int width, int height)
    {
      _start_x = start_x; _width = width;
      _start_y = start_y; _height = height;
      _overlap = _extend = _max_length = _length = 0;
    }

    private int findMaximumExtend(int x_limit, int y_limit)
    {
      return findMaximumExtend(x_limit, y_limit, _base_start, 0);
    }

    /**
     * How far this tile extends back over equal tokens while it lies
     * beyond x_limit or y_limit, but not below x_floor and y_floor.
     */
    private int findMaximumExtend(int x_limit, int y_limit,
                                  int x_floor, int y_floor)
    {
      int extend = 0;
      for (int i = getBase() - 1, j = getVariant() - 1;
           ((i >= x_limit) || (j >= y_limit)) &&
             (i >= Math.max(x_floor, 0)) && (j >= Math.max(y_floor, 0)) &&
             _tree.isEqual(i, _chunks[j]) &&
             (i >= _base_start);
           i--, j--)
        {
          extend++;
        }
      return extend;
    }

    protected void adjust(Tile previous, int amount, short coverage_type)
    {
      _extend += amount;
      previous._trim -= amount;

      for (int index = amount,
             from = previous.getBase() + previous.getLength() - 1,
             to = getBase() - 1;
           index > 0;
           index--, from--, to--)
        {
          setCoverage(from, BASE_COVERED);
          setCoverage(to, coverage_type);
        }
    }

    /**
     * The method extendTo is used to extend a copy block back to the
     * end of the previous block.  The previous blocks trim and extend
     * are already set.  Therefore the access methods must be used.
     */
    private int extendTo(Tile down)
    {
      return extendTo(down, _base_start, 0);
    }

    private int extendTo(Tile down, int x_floor, int y_floor)
    {
      int length = down.getLength();
      int x_limit = down.getBase() + length;
      int y_limit = down.getVariant() + length;
      int max_extend = findMaximumExtend(x_limit, y_limit, x_floor, y_floor);
      return findBestSplit(getBase(), getVariant(), max_extend);
    }

    private int extendInto(Tile down, int x_floor, int y_floor)
    {
      int x_limit = down.getBase();
      int y_limit = down.getVariant();
      int max_extend = findMaximumExtend(x_limit, y_limit, x_floor, y_floor);
      if (max_extend > 0)
        return findBestSplit(getBase(), getVariant(), max_extend);
      else
        return 0;
    }

    /**
     * Appends the up block of this tile to result, after extending the
     * next tile of the up sequence back over equal tokens.  The extension
     * stops at the end of the last block of result in both sequences, so
     * that no two up blocks match the same token: extending while only
     * the variant has a gap could otherwise reach back past a short tile
     * below into the base tokens of the block before it.  Where this tile
     * is not trimmed, it stops at the end of this tile.
     */
    protected void mark(Difference result)
    {
      Difference.Block previous = (Difference.Block)result.getLast();
      int x_floor = _base_start, y_floor = 0;
      if (previous instanceof Difference.MatchBlock)
        {
          x_floor = ((Difference.MatchBlock)previous).getMatchEndIndex();
          y_floor = previous.getEndIndex();
        }
      if (_up_link == null);
      else if (_overlap != 0)
        {
          int x_limit = getBase();
          int y_limit = getVariant();
          int max_extend =
            _up_link.findMaximumExtend(x_limit, y_limit, x_floor, y_floor);
          int split = findBestSplit(_up_link.getBase() + _overlap,
                                    _up_link.getVariant() + _overlap,
                                    max_extend + _overlap);
          _trim = split;
          _up_link._extend = split - _overlap;
        }
      else if (((getBase() + getLength()) == _up_link.getBase()) ||
               ((getVariant() + getLength()) == _up_link.getVariant()))
        _trim = _up_link._extend =
          _up_link.extendInto(this, x_floor, y_floor);
      else
        _up_link._extend =
          _up_link.extendTo(this, getBase() + getLength(),
                            getVariant() + getLength());

      int length = getLength();
      if (length > 0)
        {
          Difference.MatchBlock match =
            result.appendMatch(length, getBase(), getVariant());
          if ((match instanceof Difference.MatchBlock) &&
              (((Difference.MatchBlock)match).getMatchStartIndex() >=
               ((Difference.MatchBlock)match).getMatchEndIndex()))
            System.err.println("+++ " + match + " " +
                               ((Difference.MatchBlock)match).
                               getMatchStartIndex() + " " +
                               ((Difference.MatchBlock)match).
                               getMatchEndIndex());
          setCoverage(this, BASE_MARKED);
          _best = true;
          match.mark();
        }
    }

    /**
     * This routine is responsible for establishing the mapping between
     * block in the base version and the variant version for copy blocks.
     */
    private Difference.MatchBlock select(Difference result, Tile last)
    {
      if (last == null);
      else if (last._trim == 0);
      else if (last._up_link == this);
      else _extend = extendTo(last);

      Difference.MatchBlock match =
        result.appendMatch(getLength(), getBase(), getVariant());
      setCoverage(this, BASE_USED);
      return match;
    }

    private Difference.MatchBlock select(Difference.MatchBlock block,
                                         Tile last)
    {
      if (last == null);
      else if (last._trim == 0);
      else if (last._up_link == this);
      else _extend = extendTo(last);

      int base = getBase();
      int variant = getVariant();
      int length = getLength();
      int start = block.getStartIndex();
      if ((variant + length) > start) length = start - variant;

      Difference.MatchBlock match = block.insertMatch(length, base, variant);
      setCoverage(this, BASE_USED);
      return match;
    }

    public final int getX() { return _start_x; }

    public final int endX() { return _start_x + _width; }

    public final int getY() { return _start_y; }

    public final int endY() { return _start_y + _height; }

    public final int getWidth() { return _width; }

    void setWidth(int value) { _width = value; }

    public final int getHeight() { return _height; }

    protected void setHeight(int value) { _height = value; }

    public int getLength() { return _length + _extend - _trim; }

    public int getBase() { return _start_x - _extend; }

    public int getVariant()
    {
      return _start_y + _y_offset - _extend;
    }

    public MatchMatrix getParent() { return MatchMatrix.this; }

    public final Tile getUpLink() { return _up_link; }
    protected final void setUpLink(Tile value)
    {
      _trim = 0;
      _up_link = value;
      if (value == null)
        _max_length = isEmpty() ? 0 : score(_length);
      else if (isEmpty())
        _max_length = value.getMaxLength();
      else if (endX() <= value.getX())
        _max_length = value.getMaxLength() + score(_length);
      else if (endX() >= value.endX())
        setUpLink(value.getUpLink());
      else
        {
          _overlap = overlap(value);
          _max_length = value.getMaxLength() + score(_length - _overlap);
        }
    }
    protected final void setMatchUpLink(Tile value)
    {
      if ((value != null) && value.isEmpty()) value = value.getUpLink();
      if ((value == null) || !overlaps(value)) setUpLink(value);
      else
        {
          Tile next = value.getEast();
          while ((next != null) && next.isEmpty()) next = next.getEast();
          if (next == null)
            setUpLink(value);
          else if ((value._max_length - TOKEN_SCORE * overlap(value)) <
                   next._max_length)
            setUpLink(next);
          else
            setUpLink(value);
        }
    }

    public final Tile getDownLink() { return _down_link; }
    protected final void setDownLink(Tile value) { _down_link = value; }

    public final Tile getNorth() { return _north; }
    protected void setNorth(Tile value) { _north = value; }

    public final Tile getSouth() { return _south; }
    protected final void setSouth(Tile value) { _south = value; }

    public final Tile getEast() { return _east; }
    protected final void setEast(Tile value) { _east = value; }

    public final Tile getWest() { return _west; }
    protected final void setWest(Tile value) { _west = value; }

    /**
     * The score of the best path from this tile on: each matched token
     * counts TOKEN_SCORE, and each match MATCH_COST less, so that of two
     * paths with as many tokens the one of fewer, longer matches wins, and
     * a few long matches win over many single tokens scattered through a
     * comment.
     */
    public final int getMaxLength() { return _max_length; }

    private int score(int length)
    {
      return (TOKEN_SCORE * length) - MATCH_COST;
    }

    public final boolean isEmpty() { return _length < 1; }

    public final Tile alignWest(int limit)
    {
      Tile next = this;
      while ((next.getWest() != null) && (limit <= next.getX()))
        next = next.getWest();
      return next;
    }

    public final Tile alignEast(int limit)
    {
      Tile next = this;
      while ((next.getEast() != null) &&
             (limit >= next.getX() + next.getWidth()))
        next = next.getEast();
      return next;
    }

    /**
     * This is a simple method for testing whether or not previous
     * overlaps this tile in the variant (x-axis).  It assumes that
     * previous has a lower x coordinate than this tile.  It returns
     * true when the right edge is past the left edge of this tile.
     */
    private boolean overlaps(Tile previous)
    {
      return (_start_x + _width) > previous._start_x;
    }

    private int overlap(Tile previous)
    {
      return Math.max((_start_x + _width) - previous._start_x, 0);
    }

    /**
     * This routine is only used by findBestSplit, thus no try block
     * is necessary.
     */
    private int minDepth(ChunkList.Chunk chunk, int overlap)
    {
      chunk = (ChunkList.Chunk)chunk.getPrev();
      int index, min_depth = chunk.getDepth();
      for (index = 0;
           index < overlap;
           index++, chunk = (ChunkList.Chunk)chunk.getPrev())
        {
          int depth = chunk.getDepth();
          if (depth < min_depth) min_depth = depth;
        }
      return min_depth;
    }

    /**
     * This method walks backwards in the tile to find the best split
     * point between overlapping tiles.
     */
    private int findBestSplit(int start_x, int start_y, int overlap)
    {
      int split = 0;
      try
        {
          ChunkList.Chunk chunk_x = _tree.getSequence()[start_x];
          ChunkList.Chunk chunk_y = _chunks[start_y];
          int last_depth = 0; // chunk_y.getDepth();
          int min_depth = minDepth(chunk_y, overlap);
          // System.err.println(last_depth + " " + min_depth);
          for (split = 0, chunk_y = (ChunkList.Chunk)chunk_y.getPrev();
               split < overlap;
               split++, chunk_y = (ChunkList.Chunk)chunk_y.getPrev())
            {
              int depth = chunk_y.getDepth();

              if ((last_depth == min_depth) && (depth > last_depth)) break;
              else if (depth > min_depth) last_depth = depth;
              else if (chunk_y.isTerminator()) break;
              else last_depth = depth;
            }
          /*
          System.err.println("Split " + _chunks[start_y - overlap].getDepth() +
                             " " + _chunks[start_y - overlap] +
                             " " + _chunks[start_x - overlap]);
          System.err.println("  ... " + _chunks[start_y].getDepth() +
                             " " + _chunks[start_y] +
                             " " + _chunks[start_x]);
          System.err.println("   at " +  _chunks[start_y - split].getDepth() +
                             " " +  _chunks[start_y - split] +
                             " " +  _chunks[start_x - split]);
          */
        }
      catch (ArrayIndexOutOfBoundsException out) { System.err.println(out); }
      return split;
    }

    /**
     * This method finds the Tile at a given location.
     */
    public Tile find(int x, int y)
    {
      if (y < _start_y)                 return _south.find(x, y);
      else if (y >= _start_y + _height) return _north.find(x, y);
      else if (x < _start_x)            return _west.find(x, y);
      else if (x >= _start_x + _width)  return _east.find(x, y);
      else                              return this;
    }

    /**
     * This method inserts a tile representing a match into an empty
     * tile.  It assumes that the left edge of the new tile is contained
     * by the empty tile.  When it is finished, target contains the new
     * leftmost tile.
     */
    protected Tile insert(int x, Row target)
    {
      Tile result;
      int length = target.getLength();
      int to = x + length;

      target._tile = splitVertically(x);
      if (to < (_start_x + _width))
        result = splitVertically(x + length);
      else
        result = this;
      result._y_offset = result._height - length;
      result._length = result._width;
      result._max_length = score(result._length);

      if (_panel != null) _panel.revalidate();
      setCoverage(result, BASE_COVERED);
      return result;
    }
    /*
      private void update_Panel()
      {
      Runnable doWorkRunnable = new Runnable()
      {
      public void run() { draw(_panel.getGraphics()); }
      };
      try { SwingUtilities.invokeAndWait(doWorkRunnable); }
      catch (java.lang.InterruptedException interrupt)
      {
      System.err.println(interrupt);
      }
      catch (java.lang.reflect.InvocationTargetException target_exception)
      {
      System.err.println(target_exception);
      }
      }
    */
    /**
     * This method splits a tile along a horizontal axis through the
     * tile.  The old tile is reused for the upper piece.  A new tile is
     * created for the lower piece.  The match matrix's lower left
     * entry point is updated.
     * @param position the y coordinate at which to cut the tile
     * @return the new lower tile
     */
    private Tile splitHorizontally(int position)
    {
      if (position <= _start_y) return this;
      else if (position >= (_start_y + _height)) return this;
      else
        {
          int offset = position - _start_y;
          Tile bottom = new Tile(_start_x, _start_y, _width, offset);
          _start_y = position;
          _height -= offset;
          bottom._south = _south;
          bottom._east = _east;
          bottom._north = this;
          if (_west != null) bottom._west = _west.findWest(_start_y);
          _south = bottom;
          if (_east != null) _east = _east.findEast(_start_y);
          if ((bottom._west == null) && (bottom._south == null))
            _south_west = bottom;

          bottom.horizontalFixNorth(this);
          bottom.horizontalFixEast(this);
          bottom.horizontalFixWest(this);
          return bottom;
        }
    }

    /**
     * This method is used to correct links of other tiles after a
     * horizontal split.  All the tiles to the south that had pointed to
     * the tile that was split must now be set to point to the new
     * tile.  After stepping to the south, this method traces west
     * setting each north link that points to the old tile to this tile.
     */
    private void horizontalFixNorth(Tile old)
    {
      for (Tile current = _south;
           (current != null) && (current._north == old);
           current = current._west)
        current._north = this;
    }

    private void horizontalFixEast(Tile old)
    {
      for (Tile current = _west;
           (current != null) && (current._east == old);
           current = current._south)
        current._east = this;
    }

    private void horizontalFixWest(Tile old)
    {
      for (Tile current = _east;
           ((current != null) && (current._west == old) &&
            (current.endY() <= old.getY()));
           current = current._north)
        current._west = this;
    }

    /**
     * This method splits a tile along a vertical axis through the
     * tile.  The old tile is reused for the right piece.  A new tile is
     * created for the left piece.  The match matrix's lower left
     * entry point is updated.
     * @param position the x coordinate at which to cut the tile
     * @return the new left tile
     */
    private Tile splitVertically(int position)
    {
      if (position <= _start_x) return this;
      else if (position >= (_start_x + _width)) return this;
      else
        {
          int offset = position - _start_x;
          Tile left = new Tile(_start_x, _start_y, offset, _height);
          _start_x = position;
          _width -= offset;
          left._north = _north;
          left._west = _west;
          if (_south != null) left._south = _south.findSouth(_start_x);
          left._east = this;
          if (_north != null) _north = _north.findNorth(_start_x);
          _west = left;
          if ((left._west == null) && (left._south == null))
            _south_west = left;

          left.verticalFixEast(this);
          left.verticalFixNorth(this);
          left.verticalFixSouth(this);
          return left;
        }
    }

    /**
     * This method is used to correct links of other tiles after a
     * vertical split.  All the tiles to the west that had pointed to
     * the tile that was split must now be set to point to the new
     * tile.  After stepping to the east, this method traces south
     * setting each east link that points to the old tile to this tile.
     */
    private void verticalFixEast(Tile old)
    {
      for (Tile current = _west;
           (current != null) && (current._east == old);
           current = current._south)
        current._east = this;
    }

    private void verticalFixNorth(Tile old)
    {
      for (Tile current = _south;
           (current != null) && (current._north == old);
           current = current._west)
        current._north = this;
    }

    private void verticalFixSouth(Tile old)
    {
      for (Tile current = _north;
           ((current != null) && (current._south == old) &&
            ((current.getX() + current.getWidth()) <= old.getX()));
           current = current._east)
        current._south = this;
    }

    /**
     * This method finds a new south link for a tile.  Since the south
     * link links the lower right corner of the title to the next tile
     * below it, the search starts from the tile to the right and works
     * leftward.  The search ends when a tile is found that extends
     * to the left of the right edge of the original tile.
     */
    private Tile findSouth(int x)
    {
      Tile south = this;
      while (x <= south.getX()) south = south._west;
      return south;
    }

    /**
     * This method finds a new north link for a tile.  Since the north
     * link links the upper left corner of the title to the next tile
     * above it, the search starts from the tile to the left and works
     * rightward.  The search ends when a tile is found that extends
     * to the right of the left edge of the original tile.
     */
    private Tile findNorth(int x)
    {
      Tile north = this;
      while (x >= (north.getX() + north.getWidth())) north = north._east;
      return north;
    }

    /**
     * This method finds a new east link for a tile.  Since the east
     * link links the lower right corner of the title to the next tile to
     * the right, the search starts from the tile below and works
     * upward.  The search ends when a tile is found that extends
     * above the lower edge of the original tile.
     */
    private Tile findEast(int y)
    {
      Tile east = this;
      while (y >= east.endY()) east = east._north;
      return east;
    }

    /**
     * This method finds a new west link for a tile.  Since the west
     * link links the upper left corner of the title to the next tile to
     * the left, the search starts from the tile above and works
     * downward.  The search ends when a tile is found that extends
     * below the upper edge of the original tile.
     */
    private Tile findWest(int y)
    {
      Tile west = this;
      while (y <= west.getY()) west = west._south;
      return west;
    }

    private int fitLength()
    {
      int length = 0, start = getBase(), end = start + getLength();
      for (int i = start; i < end; i++)
        if (getCoverage(i) == BASE_COVERED) length++;
      return length;
    }

    private boolean hasOverhang()
    {
      int start = getBase(), end = start + getLength();

      return (((start > _base_start) &&
               (getCoverage(start - 1) == BASE_COVERED)) ||
              ((end < _base_end) && (getCoverage(end) == BASE_COVERED)));
    }

    private Tile findMatch()
    {
      int fit, length = 0;
      boolean overhang = false;
      Tile best = null;

      for (Tile current = this; current != null; current = current._east)
        {
          if (current.isEmpty())
            continue;
          else if (best == null)
            {
              length = current.fitLength();
              overhang = current.hasOverhang();
              best = current;
            }
          else if (length < (fit = current.fitLength()))
            {
              length = fit;
              overhang = current.hasOverhang();
              best = current;
            }
          else if ((length == fit) && (!current.hasOverhang()))
            {
              length = fit;
              overhang = false;
              best = current;
            }

          if (!overhang && (length == current.getLength())) break;
        }
      return best;
    }

    public String toString()
    {
      return "[MatchMatrix.Tile x=" + _start_x + " y=" + _start_y +
        " w=" + _width + " h=" + _height + " l=" + _length +
        " o=" + _y_offset + " t=" + _trim + " e=" + _extend +
        " u=" + _overlap +
        (String)((isEmpty()) ?
                 " " :
                 ((getCoverage(getBase()) & BASE_MARKED) != 0) ?
                 " # " : " * ") +
        "]";
    }

    public void draw(Graphics graphics)
    {
      if (isEmpty()) graphics.setColor(Color.white);
      else if (_best) graphics.setColor(Color.cyan);
      else if ((getCoverage(getBase()) & BASE_MARKED) != 0)
        graphics.setColor(Color.yellow);
      else if (_max_length > 0) graphics.setColor(Color.pink);
      else graphics.setColor(Color.red);
      int x = _start_x * _scale;
      int y = _start_y * _scale;
      int width = _width * _scale;
      int height = _height * _scale;
      graphics.fillRect(x, y, width, height);
      graphics.setColor(Color.blue);
      graphics.drawRect(x, y, width, height);
    }

    public void drawLinks(Graphics graphics)
    {
      Rectangle bounds = graphics.getClipBounds();
      if (bounds.intersects(new Rectangle(westLimitX(), southLimitY(),
                                          eastLimitX(), northLimitY())))
        {
          if (_north != null)
            drawLink(graphics, westLimitX(), northLimitY(),
                     _north.LimitX(westLimitX()), _north.southLimitY());
          if (_south != null)
            drawLink(graphics, eastLimitX(), southLimitY(),
                     _south.LimitX(eastLimitX()), _south.northLimitY());
          if (_east != null)
            drawLink(graphics, eastLimitX(), southLimitY(),
                     _east.westLimitX(), _east.LimitY(southLimitY()));
          if (_west != null)
            drawLink(graphics, westLimitX(), northLimitY(),
                     _west.eastLimitX(), _west.LimitY(northLimitY()));
        }
      if (_up_link != null)
        drawUpLink(graphics, middleX(), middleY(),
                   _up_link.middleX(), _up_link.middleY());
      if (_down_link != null)
        drawDownLink(graphics, middleX(), middleY(),
                     _down_link.middleX(), _down_link.middleY());
    }

    private void
      drawLink(Graphics graphics, int from_x, int from_y, int to_x, int to_y)
    {
      graphics.setColor(Color.red);
      graphics.drawLine(from_x, from_y, to_x, to_y);
      graphics.setColor(Color.black);
      graphics.drawLine(from_x, from_y, from_x, from_y);
      graphics.setColor(Color.green);
      graphics.drawLine(to_x, to_y, to_x, to_y);
    }

    private int eastLimitX()
    {
      return ((_start_x + _width) * _scale) - _margin;
    }
    private int westLimitX() { return (_start_x * _scale) + _margin; }
    private int LimitY(int tail)
    {
      if (tail < ((_start_y * _scale) + _margin))
        return (_start_y * _scale) + _margin;
      else if (tail > (((_start_y + _height) * _scale) - _margin))
        return ((_start_y + _height) * _scale) - _margin;
      else
        return tail;
    }

    private int southLimitY() { return _start_y * _scale + _margin; }
    private int northLimitY()
    {
      return ((_start_y + _height) * _scale) - _margin;
    }
    private int LimitX(int tail)
    {
      if (tail < ((_start_x * _scale) + _margin))
        return _start_x * _scale + _margin;
      else if (tail > (((_start_x + _width) * _scale) - _margin))
        return ((_start_x + _width) * _scale) - _margin;
      else
        return tail;
    }

    private void
      drawUpLink(Graphics graphics, int from_x, int from_y, int to_x, int to_y)
    {
      graphics.setColor(Color.magenta);
      graphics.drawLine(from_x, from_y, to_x, to_y);
    }

    private void
      drawDownLink(Graphics graphics, int from_x, int from_y, int to_x, int to_y)
    {
      graphics.setColor(Color.black);
      graphics.drawLine(from_x + _margin, from_y, to_x + _margin, to_y);
    }

    public int middleX() { return (_start_x + (_width / 2)) * _scale; }
    public int middleY() { return (_start_y + (_height / 2)) * _scale; }
  }

  class Row
  {
    private Tile _tile;
    private int _start;
    private int _length;
    private Tile _last_best;
    Row(Tile tile, int start, int length, Tile last)
    {
      _tile = tile;
      _start = start;
      _length = length;
      _last_best = last;
    }
    final Tile getTile() { return _tile; }
    final int getLength() { return _length; }
    final Tile getLastBest() { return _last_best; }
    final void setLastBest(Tile value) { _last_best = value; }
    /**
     * This method is for test purposes only.  When it is removed, the
     * class can be made static.  No other references are made to the
     * outer class.
     */
    final ChunkList.Chunk getStartToken() { return _chunks[_start]; }
  }

  /**
   * This method can be used to draw the tile structure of the
   * MatchMatrix.
   */
  public synchronized void draw(Graphics graphics)
  {
    Rectangle bounds = graphics.getClipBounds();
    int lower = bounds.x;
    int upper = lower + bounds.height;
    for (Tile i = _south_west; i != null; i = i.getNorth())
      for (Tile j = i; j != null; j = j.getEast())
          j.draw(graphics);

    // This second loop is necessary to insure that the links come out on top.
    for (Tile i = _south_west; i != null; i = i.getNorth())
      for (Tile j = i; j != null; j = j.getEast())
        j.drawLinks(graphics);
  }

  /**
   * This is a debugging routine that prints displays the tile
   * structure in a separate window.
   */
  private void debugFrame(ChunkList.Chunk[] chunks, int start, int end)
  {
    _panel = new JPanel()
    {
      public void paintComponent(Graphics graphics) { draw(graphics); }
    };
    _panel.setPreferredSize(new Dimension(_tree.getSequenceLength() * _scale,
                                          chunks.length * _scale));

    JScrollPane pane = new JScrollPane(_panel);
    pane.setPreferredSize(new Dimension(600, 600));
    JFrame window = new JFrame("View MatchMatrix (" + start + "," + end + ")");
    window.getContentPane().add("Center", pane);
    window.pack();
    window.show();
  }
}
