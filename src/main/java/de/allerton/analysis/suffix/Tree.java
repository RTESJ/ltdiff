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

/***********************************************************************
 *
 * Definitions for the program that determines the minimal set of
 * block moves of string S with respect to string T,
 * using McCreight's suffix tree construction algorithm with hashing.
 *
 * $Id: Tree.java.rca 1.25 Sun Oct  4 00:04:29 2009 jjh Released $
 ***********************************************************************/

/**
 * This program builds a suffix tree from string S,
 * using McCreight's suffix tree construction algorithm.
 *
 * Runtime: O(length(S))
 *
 * The suffix tree is then used to determine the minimal
 * set of block moves of S covering a second string T.
 *
 * Runtime: O(length(T))
 *
 * Unlike McCreight's original algorithm, this one does not need a unique
 * termination character for the string from which the suffix tree is built.
 */

public class Tree extends Hash
{
  private Node _root = null;    // root of suffix tree
  private int _next_id = 0;

  /**
   * This routine splits the arc father[oldnode] --> oldnode.
   */
  private Node _split_Arc(Element old_node, int label, int length, int start)
  {
    Node new_node;              // split point node

    removeEntry(old_node);      // will get a new label

    // Create new node, which hashes to the same location as old node had.
    new_node = _insert_Node(old_node, label, length, start);

    // Must add new location to new_node node list.


    // Adjust old node
    old_node.setFather(new_node);
    old_node.trimLabels(length);

    putEntry(old_node);         // rehash old node to new location.

    return new_node;
  }

  private int _new_id() { return _next_id++; }

  /**
   * This routine allocates and initializes a leaf, including hashing
   */
  private Leaf _insert_Leaf(Node father, int label, int start)
  {
    int length = _chunks.length - label;

    Leaf leaf = new Leaf(_new_id(), father, label, length, start, _chunks);
    putEntry(leaf);
    return leaf;
  }

  /**
   * This routine allocates and initializes an internal node, including
   * hashing.
   */
  private Node _insert_Node(Element old, int label, int length, int start)
  {
    Node node = new Node(_new_id(), old.getFather(), label, length,
                         old, _chunks);
    node.addStart(start);
    putEntry(node);
    return node;
  }

  /**
   * This class is for passing arguments between the various phases of
   * McCreight's Suffix Tree construction algorithm.
   */
  private class PlaceHolder
  {
    public Element alpha_locus; // The "c" node in Mr. McCreight's paper
    public Node prev_head;      // head[i] pointer
    public int rest;
    public int alpha_length;
    public int beta_length;
  }

  /**
   * Substep A of McCreight's algorithm.
   */
  private void _find_Alpha(int position, PlaceHolder place, int tail_length)
  {
    if (place.prev_head == _root)
      {
        place.alpha_length = 0;
        place.beta_length = 0;
        place.alpha_locus = _root;
      }
    else if (place.prev_head.getFather() == _root)
      {
        place.alpha_length = 0;
        place.beta_length = place.prev_head.getLabelLength() - 1;
        place.alpha_locus = _root;
      }
    else
      {
        place.beta_length = place.prev_head.getLabelLength();
        place.alpha_length = (_chunks.length - position -
                              place.beta_length - tail_length);
        // get suffix link from father of head[i - 1]
        place.alpha_locus = place.prev_head.getFather().getSuffixLink();
      }
  }

  /**
   * Substep B of McCreight's algorithm.
   *
   * The alpha_locus slot in place is now the locus of alpha.
   * Here matching starts with rest.  A match for alpha has already been
   * found, so jumping the arcs is sufficient.  The characters need not
   * be compared.
   */
  private int _rescan_Beta(int position, PlaceHolder place)
  {
    boolean first;
    int match_length = 0, beta_rest_length;
    int old_rest = position;

    for (beta_rest_length = place.beta_length,
           first = true,
           old_rest = position,
           place.rest = position + place.alpha_length;
         beta_rest_length > 0;
         beta_rest_length -= match_length,
           first = false,
           old_rest = place.rest,
           place.rest += match_length)
      {
        // find offspring of *alpha_locus that begins w/ current tail of beta
        place.alpha_locus = getEntry(_chunks[place.rest],
                                     (Node)place.alpha_locus);
        match_length = place.alpha_locus.getLabelLength();

        if (match_length <= beta_rest_length)
          ((Node)place.alpha_locus).addStart(position);

        if (first) place.alpha_locus.ancestorsAddStart(position);
      }

    if (0 > beta_rest_length)
      {
        // overshot; must split arc prev_father--->*alpha_locus
        Node new_root = _split_Arc(place.alpha_locus,
                                   old_rest,
                                   match_length + beta_rest_length,
                                   position);
        place.prev_head.setSuffixLink(new_root);
        place.prev_head = new_root;
      }
    else                                // beta_rest_length == 0
      {
        // found exact match for beta at place.alpha_locus
        place.prev_head.setSuffixLink(place.alpha_locus);
      }
    return beta_rest_length;
  }

  /**
   * Substep C.1 of McCreight's algorithm.
   */
  private int _insert_Tail(int position, PlaceHolder place)
  {
    int tail_length = (_chunks.length - position -
                       place.alpha_length - place.beta_length);
    // insert tail
    if (0 < tail_length)
      _insert_Leaf(place.prev_head,
                   position + place.alpha_length + place.beta_length,
                   position);
    return tail_length;
  }

  /**
   * Substep C.2 of McCreight's algorithm.
  `*
   * Now alpha and beta are scanned; scan rest of suffix[i], if any.
   */
  private int _scan_Rest(int position, PlaceHolder place)
  {
    int tail_length, match_length = 0;
    int old_rest = position;

    place.rest = position + place.alpha_length + place.beta_length;
    for (place.prev_head = (Node)place.alpha_locus;
         place.rest < _chunks.length &&
           (null != (place.alpha_locus =
                     getEntry(_chunks[place.rest], place.prev_head)));
         place.prev_head = (Node)place.alpha_locus)
      {
        Element.Match temp;

        old_rest = place.rest;
        temp = place.alpha_locus.matchRest(place.rest);
        match_length = temp.length;
        place.rest = temp.rest;

        // Can not match entire label--split the arc
        if (match_length != place.alpha_locus.getLabelLength())
          break;
        else
          ((Node)place.alpha_locus).addStart(position);
      }

    // now act on various termination conditions
    if ((place.rest == _chunks.length) &&
        (place.alpha_locus == place.prev_head))
      {
        // found a complete match of suffix[i], no split necessary
        tail_length = 0;
      }
    else if (place.alpha_locus == null)
      {
        // incomplete match--add new leaf
        _insert_Leaf(place.prev_head, place.rest, position);
        tail_length = _chunks.length - place.rest;
        place.alpha_locus = place.prev_head;
      }
    else
      {
        // split last edge
        Node new_root =
          _split_Arc(place.alpha_locus, old_rest, match_length, position);
        tail_length = _chunks.length - place.rest;
        // insert tail
        if (tail_length > 0) _insert_Leaf(new_root, place.rest, position);

        place.prev_head = new_root;
      }
    return tail_length;
  }

  /**
   * Builds a suffix tree for string segment seq[0] to maximally
   * seq[SLength - 1], space permitting. Returns actualLength, the
   * length of the string, for which the suffix tree was actually built.
   * returns -1 on error.
   */
  private synchronized int _build_tree()
  {
    if (0 < _chunks.length)
      {
        // chunk being examined
        PlaceHolder place = new PlaceHolder();

        int tail_length = 0;

        // set up _root
        // note: The _root and some other node x could have the same
        //       hashcode and the same first label character. To avoid
        //       that the _root and x might be confused by Hash::Lookup,
        //       they need a different father pointer. Therefore, we give _root
        //       an impossible father pointer: the first leaf.
        //       This is a trick. Could also use the length to distinguish,
        //       but that's slower.

        // System.err.println(chunks);

        place.prev_head = _root = new Node(_new_id(), _chunks);
        putEntry(_root);

        for (int position = 0; position < _chunks.length; position++)
          {
            _find_Alpha(position, place, tail_length);

            if (0 > _rescan_Beta(position, place))
              tail_length = _insert_Tail(position, place);
            else
              tail_length = _scan_Rest(position, place);
          }

        return _chunks.length; // number of chunks placed into suffix tree.
      }
    else return 0;
  }

  // Constructs a suffix tree

  public Tree(ChunkList.Chunk[] chunks) { super(chunks);  _build_tree(); }

  public Tree(ChunkList chunk_list) { this(chunk_list.getChunks()); }

  public void clearEntries()
  {
    _root = null;
    _next_id = 0;
    super.clearEntries();
  }

  public ChunkList.Chunk[] getSequence() { return _chunks; }

  public int getSequenceLength() { return _chunks.length; }

  /**
   * This routine is only called to add matches to a MatrixMatrix.
   */
  int match(MatchMatrix matrix, ChunkList.Chunk[] chunks,
            int start, int end, int base_start, int base_end)
  {
    Element last;
    int label, tp, lp;
    Element next, current = null;
    int total_length = 0, rest_length = 0, label_length = 0;

    if (_root == null) return 0;

    if ((base_start == 0) && (base_end == _chunks.length)) base_start = -1;

    for (tp = start, rest_length = 0, last = _root;
         // last match must be complete
         (tp < chunks.length) && (rest_length == 0);
         last = current)
      {
        // first, try to find suitable offspring
        if (last.isLeaf()) break;
        else if (null == (next = getEntry(chunks[tp], (Node)last))) break;
        else if (!next.isInRange(base_start, base_end)) break;
        else current = next;

        // second, trace label
        label = current.getIndex();
        label_length = current.getLabelLength();
        total_length += label_length;

        for (rest_length = label_length - 1, tp++, lp = label + 1;
             (rest_length > 0) && (tp < end) && _chunks[lp].equals(chunks[tp]);
             rest_length--, tp++, lp++);
      }

    if (current != null)
      {
        int limit = Math.min(base_end - base_start, end - start);
        int length = Math.min(total_length - rest_length, limit);
        MatchMatrix.Row target = matrix.expand(start, length);
        current.walk(matrix, target);
        return length;
      }
    else return 0;
  }

  /**
   * Find minimal set of block moves covering a chunk list in this
   * suffix tree.
   */
  public Difference difference(ChunkList.Chunk[] chunks)
  {
    MatchMatrix plane = new MatchMatrix(this);
    Difference result = plane.getDifference(chunks);
    return result;
  }

  public Difference difference(ChunkList chunks)
  {
    return difference(chunks.getChunks());
  }

  /*
   * recursively prints the suffix tree st starting at node root in
   * prefix form.
   */

  public String toString()
  {
    Element entry;

    String result = "[Suffix Tree";
    for (int i = 0; i < HASH_TABLE_SIZE; i++)
      if (_table[i] != null)
        for (entry = _table[i]; entry != null; entry = entry.getBucketLink())
          result += "\n" + entry.toString("  ");

    return result + "]";
  }
}
