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
import de.allerton.analysis.suffix.Atom;

/** This class represents a variable or parameter definition. */
public class VariableDef extends Definition implements TypedDef
{
  /** After parsing the type is a Reference and becomes a HasImports after
   ** resoling */
  private Object type;
  private Modifiers mods;

  /** This variable is used to save the number of array dimensions until the
   ** type is resolved. This is necessary, since the number of dimensions
   ** stored in the Reference object may change, for example when something
   ** like this is parsed:   int[] a, b[], c[][];       */
  private int dims;

  VariableDef(String name, ScopeDef parentScope, Atom atom,
              SymbolTable table, Modifiers mods)
  {
    super(name, parentScope, atom, table);
    type = null;
    this.mods = mods;
    this.dims = 0;
  }

  /** Resolves the type of an object using the SymbolTable and and adds a
   ** reference to the definition. */
  void resolveTypes(SymbolTable sym)
  {
    Reference ref;
    //System.err.println("  *** " + type + " (" + getName() + ")");
    if (type != null && type instanceof Reference)
      {
        type = sym.resolveType(ref = (Reference)type, getParentScope());
        //System.err.println("   -> " + type);
        if (type != null)
          {
            sym.addReferences(ref, (Definition)type);
            type = sym.getArrayOf(sym.parameterize((HasImports)type, ref,
                                                   getParentScope()), dims);
          }
      }
  }

  /** Returns the modifiers of this variable */
  public Modifiers getModifiers() { return mods; }

  /** This method sets the type of an variable and, if called with an
   ** Refernce object, saves the number of (array-)dimensions
   ** (interface: TypedDef) */
  public void setType(Object type)
  {
    this.type = type;
    if (type instanceof Reference)
      {
        dims = ((Reference)type).getDimension();
      }
  }

  /** Returns the type of this variable. (interface: TypedDef) */
  public Type getType()
  {
    return (type instanceof Type ? (Type)type : null);
  }

  public String getSignature() { return super.getSignature(); }

  public String toString()
  {
    return "(VAR:" + getName() + "|" + type + "|" +
      (mods != null ? mods.toString() : "") + "|" + getLine() + ")";
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  /** Only class or interface variables are saved. */
  public boolean save_me()
  {
    return (getParentScope() instanceof HasImports &&  // Interface / Class
            !mods.isPrivate());
  }
}
