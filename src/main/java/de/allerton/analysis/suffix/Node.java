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

class Node extends Element
{
  //@ public model instance Element _model_suffix_link;
  //@ private depends _model_suffix_link <- _suffix_link;
  //@ private represents _model_suffix_link <- _suffix_link;
  private Element _suffix_link;

  /**
     Create the root node.
     <pre><jml>
       public normal_behavior
         assignable _model_suffix_link;
         ensures _model_suffix_link == null;
     </jml></pre>
  */
  public Node(int id, ChunkList.Chunk[] chunks)
  {
    super(id, null, 0, 0, 0, chunks);
    _suffix_link = null;
  }

  /**
     Create an internal node.
     <pre><jml>
       public normal_behavior
         assignable _model_suffix_link;
         ensures _model_suffix_link == null;
     </jml></pre>
  */
  public Node(int id, Node father, int label, int length, Element was,
              ChunkList.Chunk[] chunks)
  {
    super(id, father, label, length, was, chunks);
    _suffix_link = null;
  }

  /**
     <pre><jml>
       public normal_behavior
         ensures \result == _model_suffix_link;
     </jml></pre>
  */
  public Element getSuffixLink() { return _suffix_link; }

  /**
     <pre><jml>
       public normal_behavior
         requires entry != null;
         assignable _model_suffix_link;
         ensures _model_suffix_link == entry;
     </jml></pre>
  */
  void setSuffixLink(Element entry)
  {
    if (_suffix_link == null) _suffix_link = entry;
  }

  /**
     <pre><jml>
       public normal_behavior
         ensures \result == true;
     </jml></pre>
  */
  public boolean isNode() { return true; }

  public String toString(String indent)
  {
    Node father = getFather();
    String result = indent + "[Node " + getID() + " " + getLabel();
    if (father != null)
      result += " f:" + Integer.toString(father.hashCode());
    else
      result += " f:" + "null";
    result += " l:" + getLabelLength();
    if (_suffix_link != null)
      result += " sl:" + Integer.toString(_suffix_link.hashCode());
    else
      result += " sl:" + "null";
    result += "\n";
    result += getStartList().toString();
    return result + "]";
  }
}
