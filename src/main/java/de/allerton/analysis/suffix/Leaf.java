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

/**
 * This is an element in a Suffix Tree that has not children.
 */

class Leaf extends Element
{
  public Leaf(int id, Node father, int label, int length, int start,
              ChunkList.Chunk[] chunks)
  {
    super(id, father, label, length, start, chunks);
  }

  public boolean isLeaf() { return true; }

  public String toString(String indent)
  {
    return (indent + "[Leaf " + getID() + " " + getLabel() +
            " f:" + getFather().hashCode() +
            " l:" + getLabel() + " " + getLabelLength() + "]");
  }
}
