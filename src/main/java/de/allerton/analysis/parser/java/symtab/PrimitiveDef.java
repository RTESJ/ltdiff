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

/** This class represents the java primitives.
 ** It inherits from ClassDef as a shortcut for method parameter lookups.
 ** By defining primitives in a hierarchy we get the primitive type promotion
 ** for free. */
public class PrimitiveDef extends ClassDef
{
  PrimitiveDef(String name, ScopeDef parentScope)
  {
    super(name, parentScope, null, null, null);
  }

  /** Returns false */
  public boolean save_me() { return false; }

  public String getSignature() { return getName(); }

  public String toString() { return "(Primitive:" + getName() + ")"; }
}
