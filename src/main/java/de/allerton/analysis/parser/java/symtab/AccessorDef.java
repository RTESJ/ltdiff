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

import de.allerton.analysis.parser.Type;

/**
 * The implicit accessor method of a component of a record, of Java 16: a
 * public method without parameters, of the name and type of the component.
 * It has the token of the component, and a use of it in its file is a
 * reference to the component, so that renaming the component renames its
 * calls, too.
 */
class AccessorDef extends MethodDef
{
  /** The component, a field of the record. */
  private final VariableDef component;

  AccessorDef(VariableDef component, SymbolTable table)
  {
    super(component.getName(), null, component.getAtom(), table,
          new Modifiers(Constants.MOD_PUBLIC));
    this.component = component;
  }

  /** The type of the component. */
  public Type getType() { return component.getType(); }

  /** A use in its file is a reference to the component. */
  public void addReference(de.allerton.analysis.parser.Reference ref)
  {
    if (isLocal()) component.addReference(ref);
    else super.addReference(ref);
  }

  public String toString()
  {
    return "(ACCESSOR:" + getName() + "|" + getType() + "|" + getLine() + ")";
  }
}
