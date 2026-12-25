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

package de.allerton.analysis.parser.scheme.symtab;

import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

import de.allerton.analysis.parser.Definition;
import de.allerton.analysis.suffix.Atom;

/** This class represents a variable or parameter definition. */
public class Variable implements java.io.Serializable, Definition
{
  private String name;

  /** Every local definition is linked to a atom */
  private Atom atom;

  private File file = null;

  /** Every Definition is member of a scope. */
  private Scope parentScope;

  /** All references that are made to this definition are collected here. */
  private ArrayList<de.allerton.analysis.parser.Reference> references;

  Variable(Atom atom, Scope parentScope, File file)
  {
    this.atom = atom;
    this.name = atom.getText();
    this.parentScope = parentScope;
    this.file = file;
    references = null;
  }

  /** Returns the atom linked to this definition. */
  public Atom getAtom() { return atom; }

  /** Returns the name of a definition */
  public String getName() { return name; }

  /** Returns the scope wherein the definition exists. */
  public de.allerton.analysis.parser.Scope getScope() { return parentScope; }
  /** Returns the scope wherein the definition exists. */
  Scope getParentScope() { return parentScope; }
  /** Sets the scope of the definition. */
  void setParentScope(Scope scope) { parentScope=scope; }

  /** Is this definition a local definition (= read from a source file)? */
  public boolean isLocal() { return (file != null); }

  /** Returns all references that are made to the definition. */
  public ArrayList<de.allerton.analysis.parser.Reference> getReferences()
  {
    return references;
  }

  public String toString()
  {
    return "(VAR:" + getName() + "|" +
      (getAtom() != null ? "" + getAtom().getLine() : "no Atom") + ")";
  }

  /** This method is called every time a refernce to this Definition was
   ** found. The returned value is the object itself. */
  public void addReference(de.allerton.analysis.parser.Reference ref)
  {
    if (references == null) { references = new ArrayList<>(); }
    references.add(ref);
    ref.setDefinition(this);
  }

  public String getSignature() { return name; }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public boolean isSummarySave() { return parentScope.isSummarySave(); }

  /** serializing... */
  private void writeObject(ObjectOutputStream out) throws IOException
  {
    out.writeBoolean(isSummarySave());

    if (isSummarySave())
      {
        out.writeObject(name);
        out.writeObject(parentScope);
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
        atom = null;
        file = null;
        parentScope = (Scope)in.readObject();
        references = null;
      }
    else
      {
        in.defaultReadObject();
      }
  }
}
