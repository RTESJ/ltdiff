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

import java.util.ArrayList;
import java.util.List;

import de.allerton.analysis.suffix.Atom;

/** This class represents a java class. */
class InterfaceDef extends HasImports
{
  /** Right after parsing this array contains References, after type
   ** resolution it holds other InterfaceDefs. */
  protected Object[] superInterfaces;
  private Modifiers mods;

  /** The super interfaces with their type arguments, after type
   ** resolution; null for one without. */
  private transient HasImports[] genericSuperInterfaces;

  InterfaceDef(String name, ScopeDef parentScope, Atom atom,
               SymbolTable table, Modifiers mods)
  {
    super(name, parentScope, atom, table);
    superInterfaces = null;
    this.mods = mods;
  }

  /** This method resolves the type of all super interfaces using the
   ** SymbolTables resolveType method and also calls the addReference on the
   ** definition. */
  void resolveTypes(SymbolTable sym)
  {
    super.resolveTypes(sym);
    Object obj;
    Reference ref;
    if (superInterfaces != null)
      {
        genericSuperInterfaces = new HasImports[superInterfaces.length];
        for (int i=0; i<superInterfaces.length; i++)
          if (superInterfaces[i]!=null &&
              superInterfaces[i] instanceof Reference)
            {
              superInterfaces[i] =
                sym.resolveType(ref = (Reference)superInterfaces[i], this);
              if (superInterfaces[i] != null)
                {
                  sym.addReferences(ref,(Definition)superInterfaces[i]);
                  genericSuperInterfaces[i] =
                    sym.parameterize((HasImports)superInterfaces[i], ref, this);
                }
            }
      }
  }

  /** The super interfaces, with their type arguments. */
  List<HasImports> getGenericSupertypes()
  {
    if (genericSuperInterfaces == null) return super.getGenericSupertypes();
    ArrayList<HasImports> result = new ArrayList<>();
    for (int i = 0; superInterfaces != null && i < superInterfaces.length; i++)
      {
        if (genericSuperInterfaces[i] != null)
          {
            result.add(genericSuperInterfaces[i]);
          }
        else if (superInterfaces[i] instanceof HasImports)
          {
            result.add((HasImports)superInterfaces[i]);
          }
      }
    return result;
  }

  /** Returns the Modifiers of this class. */
  public Modifiers getModifiers() { return mods; }

  /** Sets the superInterfaces variable. */
  void setSuperInterfaces(Object[] si) { superInterfaces = si; }

  /** Seturns the superInterfaces variable */
  Object[] getSuperInterfaces() { return superInterfaces; }

  /** Yes, an InterfaceDef is always an interface.
      (Overwrites the abstract method from HasImports) */
  public boolean isInterface() { return true; }

  public String getSignature() { return super.getSignature();  }

  public String toString()
  {
    return "(INTERFACE:" + getName() + "|" +
      (mods != null ? mods.toString() : "") + ")";
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  /** yes please. */
  public boolean save_me() { return true; }
}
