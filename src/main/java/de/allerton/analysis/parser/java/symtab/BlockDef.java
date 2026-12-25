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

/** This class is used to represent unnamed Blocks and the base scope.
 ** It is basically a not-abstract ScopeDef. */
class BlockDef extends ScopeDef
{
  BlockDef(String name, ScopeDef parentScope, Atom atom, SymbolTable table)
  {
    super(name, parentScope, atom, table);
  }

  public String getSignature() { return null; }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public boolean save_me() { return false; }
}
