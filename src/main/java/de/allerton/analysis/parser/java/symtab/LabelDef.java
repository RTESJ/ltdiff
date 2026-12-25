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

package de.allerton.analysis.parser.java.symtab;

import de.allerton.analysis.suffix.Atom;

/** This class represents a Java label. */
public class LabelDef extends Definition
{
  LabelDef(String name, ScopeDef parentScope, Atom atom, SymbolTable table)
  {
    super(name, parentScope, atom, table);
  }

  void resolveTypes(SymbolTable sym) { /* I know that I am a label. */ }

  public String getSignature() { return super.getSignature(); }

  public String toString() { return "(LABEL:" + getName() + ")"; }

  public void addReference(de.allerton.analysis.parser.Reference ref)
  {
    super.addReference(ref);
    ((Reference)ref).setPureReference(true);
    // A reference to a label is always a "pure" one.
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public boolean save_me() { return false; }
}
