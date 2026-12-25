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

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

import de.allerton.analysis.suffix.Atom;

/** This class is used to represent multible objects with the same name in one
 ** scope. This is necessary since they are stored in a hashtable using their
 ** name as key. */
class MultiDef extends Definition
{
  /** these are the multible definitions... */
  private ArrayList<Definition> defs;

  MultiDef(Definition def, SymbolTable table)
  {
    this(def.getName(), def.getParentScope(), null, table);
  }

  private MultiDef(String name, ScopeDef parentScope, Atom atom,
                   SymbolTable table)
  {
    super(name, parentScope, atom, table);
    defs = new ArrayList<>();
  }

  /** Nothing to resolve, since the SymbolTable traverses the contents of
   ** a MultiDef */
  void resolveTypes(SymbolTable sym) {}

  public String getSignature() { return null; }

  /** Add a definition to this MultiDef */
  void addDef(Definition def) { defs.add(def); }

  /** Returns all definitions of this MultiDef */
  ArrayList<Definition> getDefs() { return defs; }

  public String toString()
  {
    return "(MultiDef: " + getQualifiedName() + ")";
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public boolean save_me()
  {
    for (int i = 0; i < defs.size(); i++)
      {
        if (defs.get(i).save_me()) { return true; }
      }
    return false;
  }

  /** serialize... */
  private void writeObject(ObjectOutputStream out) throws IOException
  {
    int n = 0;

    for (int i = 0; i < defs.size(); i++)
      {
        if (defs.get(i).save_me()) { n++; }
      }
    out.writeInt(n);
    for (int i = 0; i < defs.size(); i++)
      {
        Definition def = defs.get(i);
        if (def.save_me()) { out.writeObject(def); }
        /*else System.err.println("NICHT: "+
          ((Definition)child).getQualifiedName());*/
      }
  }
  /** deserialize... */
  private void readObject(ObjectInputStream in)
    throws IOException, ClassNotFoundException
  {
    int anz = in.readInt();
    defs = new ArrayList<>();
    for (int i = 0; i < anz; i++)
      {
        Definition def = (Definition)in.readObject();
        defs.add(def);
      }
  }
}
