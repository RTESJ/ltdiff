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
import de.allerton.util.Walker;

abstract public class Element
{
  //@ public model instance int _model_id;
  //@ private depends _model_id <- _id;
  //@ private represents _model_id <- _id;
  private int _id;
  //@ public model instance Node _model_father;
  //@ private depends _model_father <- _father;
  //@ private represents _model_father <- _father;
  private Node _father;
  //@ public model instance int _model_index;
  //@ private depends _model_index <- _index;
  //@ private represents _model_index <- _index;
  private int _index;
  //@ public model instance int _model_label_length;
  //@ private depends _model_label_length <- _label_length;
  //@ private represents _model_label_length <- _label_length;
  private int _label_length;
  //@ public model instance SegmentCons _model_starts;
  //@ private depends _model_starts <- _starts;
  //@ private represents _model_starts <- _starts;
  private SegmentCons _starts;
  //@ public model instance Element _model_bucket_link;
  //@ private depends _model_bucket_link <- _bucket_link;
  //@ private represents _model_bucket_link <- _bucket_link;
  private Element _bucket_link = null;
  //@ public model instance ChunkList.Chunk[] _model_chunks;
  //@ private depends _model_chunks <- _chunks;
  //@ private represents _model_chunks <- _chunks;
  private ChunkList.Chunk[] _chunks;

  public Element(int id, Node father, int index, int size, int start,
                 ChunkList.Chunk[] chunks)
  {
    this(id, father, index, size, new SegmentCons(start), chunks);
  }

  public Element(int id, Node father, int index, int size, Element old,
                 ChunkList.Chunk[] chunks)
  {
    this(id, father, index, size, old._starts, chunks);
  }

  /**
     Create the root node.
     <pre><jml>
     public normal_behavior
       requires (size > 0) || (father == null);
       assignable _model_id, _model_father, _model_index;
       assignable _model_label_length, _model_starts, _model_chunks;
       ensures _model_bucket_link == null;
     public exceptional_behavoir
       requires (size < 1) && (father != null);
       signals (NegativeArraySizeException);
     </jml></pre>
  */
  private Element(int id, Node father, int index, int size, SegmentCons starts,
                  ChunkList.Chunk[] chunks)
  {
    if ((size < 1) && (father != null))
      throw new NegativeArraySizeException("Bad Element Size " + size);
    _id = id;
    _father = father;
    _index = index;
    _label_length = size;
    _starts = starts;
    _chunks = chunks;
  }

  /**
     <pre><jml>
     public normal_behavior
       ensures \result == _model_bucket_link;
     </jml></pre>
  */
  final Element getBucketLink() { return _bucket_link; }
  /**
     <pre><jml>
     public normal_behavior
       assignable _model_bucket_link;
       ensures _model_bucket_link == value;
     </jml></pre>
  */
  final void setBucketLink(Element value) { _bucket_link = value; }
  /**
     <pre><jml>
     public normal_behavior
       ensures \result == _model_starts;
     </jml></pre>
  */
  final SegmentCons getStartList() { return _starts; }

  /**
     <pre><jml>
     public normal_behavior
       ensures \result == _model_id;
     </jml></pre>
  */
  public int getID() { return _id; }
  /**
     <pre><jml>
     public normal_behavior
       ensures \result == _model_father;
     </jml></pre>
  */
  public Node getFather() { return _father; }
  /**
     <pre><jml>
     public normal_behavior
       ensures _model_father == value;
     </jml></pre>
  */
  void setFather(Node value) { _father = value; }
  /**
     <pre><jml>
     public normal_behavior
       ensures \result == _model_index;
     </jml></pre>
  */
  public int getIndex() { return _index; }
  /**
     <pre><jml>
     public normal_behavior
       ensures \result == _model_label_length;
     </jml></pre>
  */
  public int getLabelLength() { return _label_length; }
  /**
     <pre><jml>
     public normal_behavior
       {|
         requires _model_father != null;
         ensures \result == _model_id;
       also
         requires _model_father == null;
         ensures \result == _model_father.getLabelLength() +
                            _model_father.getOffset();
       |}
     </jml></pre>
  */
  public int getOffset()
  {
    if (_father == null) return 0;
    else return _father.getLabelLength() + _father.getOffset();
  }

  /**
     <pre><jml>
     public normal_behavior
       requires rest >= 0 && rest <= _model_chunks.length;
     </jml></pre>
  */
  public Match matchRest(int rest)
  {
    int match_length, label;

    for (match_length = 0, label = getIndex();
         (match_length < _label_length) && (rest < _chunks.length) &&
           _chunks[rest].equals(_chunks[label]);
         match_length++, rest++, label++);

    return new Match(match_length, rest);
  }

  /**
     <pre><jml>
     public normal_behavior
       requires true;
     </jml></pre>
  */
  public Element getHead()
  {
    Element head;

    for (head = this; head._father.getLabelLength() > 0; head = head._father);
    return head;
  }

  /**
     <pre><jml>
     public normal_behavior
       requires start >= 0 && start <= _model_starts.getFirst();
       ensures _model_starts == \old(_model_starts).cons(start);
     </jml></pre>
  */
  public void addStart(int start)
  {
    if (start <= _starts.getFirst())
      {
        System.err.println("Start " + start + " out of order!");
        Thread.dumpStack();
      }
    _starts = _starts.cons(start);
  }

  /**
     <pre><jml>
     public normal_behavior
       requires current >= 0 && current <= _model_starts.getFirst();
     </jml></pre>
  */
  public void ancestorsAddStart(int current)
  {
    if (this._father != null)
      for (Node node = this._father;
           node.getFather() != null;
           node = node.getFather())
        node.addStart(current);
  }

  /**
     <pre><jml>
     public normal_behavior
       ensures \result <==> \typeof(this) == \type(Leaf);
     </jml></pre>
  */
  public boolean isLeaf() { return false; }
  /**
     <pre><jml>
     public normal_behavior
       ensures \result <==> \typeof(this) == \type(Node);
     </jml></pre>
  */
  public boolean isNode() { return false; }
  /**
     <pre><jml>
     public normal_behavior
       ensures \result == _model_id;
     </jml></pre>
  */
  public int hashCode() { return _id; }
  /**
     <pre><jml>
     public normal_behavior
       ensures \result == _model_chunks[_model_index];
     </jml></pre>
  */
  public ChunkList.Chunk getLabel() { return _chunks[getIndex()]; }

  /**
     <pre><jml>
     public normal_behavior
       requires length >= 0 && length <= _model_label_length;
     </jml></pre>
  */
  public void trimLabels(int length)
  {
    _label_length -= length;
    _index += length;
  }

  /**
     <pre><jml>
     public normal_behavior
       ensures \result <==> _model_father == node &&
                            getLabel().equals(label);
     </jml></pre>
  */
  public boolean isEqual(ChunkList.Chunk label, Node node)
  {
    return (_father == node) && getLabel().equals(label);
  }

  /**
     <pre><jml>
     public normal_behavior
       requires from <= to;
     </jml></pre>
  */
  public boolean isInRange(int from, int to)
  {
    if (from < 0) return true;
    else
      {
        for (SegmentCons rest = _starts; rest != null; rest = rest.getRest())
          {
            int current = rest.getFirst();
            if (current >= to);
            else if (current < from) return false;
            else return true;
          }
        return false;
      }
  }

  /**
     <pre><jml>
     public normal_behavior
       requires walker != null;
     </jml></pre>
  */
  public void walk(Walker walker, Object argument)
  {
    _starts.walk(walker, argument);
  }

  public final class Match
  {
    public int length;
    public int rest;

    /**
       <pre><jml>
       public normal_behavior
         requires count >= 0 && count + tail <= _chunks.length;
       </jml></pre>
    */
    protected Match(int count, int tail)
    {
      length = count;
      rest = tail;
    }
  }

  /**
     <pre><jml>
     public normal_behavior
       requires indent != null;
       ensures \result != null;
     </jml></pre>
  */
  abstract public String toString(String indent);

  /**
     <pre><jml>
     public normal_behavior
       ensures \result != null;
     </jml></pre>
  */
  public String toString() { return toString(""); }
};
