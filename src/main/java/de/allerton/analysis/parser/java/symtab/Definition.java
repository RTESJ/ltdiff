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

import de.allerton.analysis.parser.Scope;
import de.allerton.analysis.suffix.Atom;

/** This class is the base for all objects in the symbol table. */
public abstract class Definition
  implements java.io.Serializable,
             de.allerton.analysis.parser.Definition
{
  private String name;
  /** Every Definition is member of a scope. */
  private ScopeDef parentScope;
  /** All references that are made to this definition are collected here. */
  private /*transient*/ ArrayList<de.allerton.analysis.parser.Reference> references;

  /** Every local definition is linked to a token */
  private /*transient*/ Atom atom = null;
  /** Every definition is done in a file, either source or summary... */
  private /*transient*/ SymbolTable table;

  Definition(String name, ScopeDef parentScope, Atom atom,
             SymbolTable table)
  {
    this.name = name;
    this.parentScope = parentScope;
    this.atom = atom;
    this.table = table;
    references = null;
  }

  /** This method resolves the types used in definitions. (ie. return types,
   ** etc.) */
  abstract void resolveTypes(SymbolTable sym);

  /** Returns the name of a definition */
  public String getName() { return name; }

  /** Returns the symboltable of a definition */
  public SymbolTable getTable() { return table; }

  /** Returns the atom linked to this definition. */
  public Atom getAtom() { return atom; }

  /** Returns the scope wherein the definition exists. */
  public Scope getScope() { return parentScope; }

  /** Returns the scope wherein the definition exists. */
  ScopeDef getParentScope() { return parentScope; }

  /** Sets the scope of the definition. */
  void setParentScope(ScopeDef scope) { parentScope=scope; }

  /** Is this definition a local definition (= read from a source file)? */
  public boolean isLocal() { return (atom != null); }

  /** Returns the qualified name of the definition as String. This is done
   ** by traversing all parent scopes up to the base scope. */
  public String getQualifiedName()
  {
    if (parentScope!=null && !parentScope.getDorBScope())
      {
        return parentScope.getQualifiedName()+"."+name;
      }
    else
      {
        return name;
      }
  }

  /** Returns an unique signature of the Definition as String.
   ** This methods needs to be redefined by every non-abstract class which
   ** inherits from Definition. */
  public String getSignature()
  {
    String tmp;
    if (name.equals("~unnamed~")) { return null; }
    //System.err.println("TEST2: "+getName());
    if (parentScope!=null && !parentScope.getDorBScope())
      {
        if ((tmp = parentScope.getSignature()) != null)
          {
            return tmp + "." + name;
          }
        else
          {
            return null;
          }
      }
    else
      {
        return name;
      }
  }

  /** This method is called every time a refernce to this Definition was
   ** found. The returned value is the object itself. */
  public void addReference(de.allerton.analysis.parser.Reference ref)
  {
    if (this instanceof PrimitiveDef) { return; }
    if (references == null) { references = new ArrayList<>(); }
    //  if (ref.getDefinition() != null && ref.getDefinition() != this)
    //    System.err.println("Huh? Two Definitions??? " +
    //    ref.toString() + " 1) " + this + " 2) " + ref.getDefinition());
    if (references.contains(ref)) { return; }
    references.add(ref);
    ((Reference)ref).setDefinition(this);
    //System.err.println("Reference added: "+toString());
  }

  /** Returns all references that are made to the definition. */
  public ArrayList<de.allerton.analysis.parser.Reference> getReferences()
  {
    return references;
  }

  public String getLine()
  {
    return (getAtom() != null ? "" + getAtom().getLine() : "*NoAtom*");
  }

  public String toString() { return "(Definition: " + name + ")"; }

  /** This method is used by the access control algorithms in the
   ** SymbolTable. */
  public String getPackageName()
  {
    ScopeDef tmp = parentScope;
    while (tmp != null &&
           !(tmp instanceof PackageDef)) tmp = tmp.getParentScope();
    if (tmp != null && !tmp.getDorBScope()) { return tmp.getQualifiedName(); }
    return "";
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  /** For serialization... */
  public abstract boolean save_me();

  protected boolean isSaveSummary()
  {
    return table != null && table.saveSummary;
  }

  /** serializing... */
  private void writeObject(ObjectOutputStream out) throws IOException
  {
    boolean saveSummary = isSaveSummary();

    out.writeBoolean(saveSummary);
    if (saveSummary)
      {
        out.writeObject(name);
        if (parentScope != null && !parentScope.getDorBScope())
          {
            out.writeObject(parentScope);
          }
        else
          {
            out.writeObject(null);
          }
      }
    else
      {
        out.defaultWriteObject();
      }
  }

  /** deserializing... */
  private void readObject(ObjectInputStream in)
    throws IOException, ClassNotFoundException
  {
    boolean loadSummary = in.readBoolean();

    if (loadSummary)
      {
        name = (String)in.readObject();
        parentScope = (ScopeDef)in.readObject();
      }
    else
      {
        in.defaultReadObject();
      }
  }
}
