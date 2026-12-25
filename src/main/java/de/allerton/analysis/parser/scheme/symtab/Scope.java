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
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import de.allerton.analysis.suffix.Atom;

/** A Scope is ...
 */
class Scope implements Serializable, de.allerton.analysis.parser.Scope
{
  /** The keys of this hashtable are the names of the definitions. */
  private HashMap<String, Variable> definitions;

  private Atom start;
  private Atom end;

  private Scope parentScope;
  /** */
  private ArrayList<Scope> scopes = null;  // lazy init

    /** Is this the top level scope? */
  private boolean topLevel;

  /** All identifiers are stored in this data structure. */
  private /*transient*/ ArrayList<Reference> unresolved = null;

  Scope(Atom start, Scope parentScope)
  {
    this.start = start;
    this.parentScope = parentScope;
    topLevel = false;
    definitions = new HashMap<>();
    //scopes = new ArrayList<>();
  }

  public de.allerton.analysis.parser.Scope getScope() { return parentScope; }
  public boolean equals(Object other)
  {
    return (other instanceof Scope) && (topLevel || super.equals(other));
  }

  public void setTopLevel() { topLevel = true; }
  public boolean isTopLevel() { return topLevel; }

  public void setEnd(Atom end) { this.end = end; }

  public boolean isInScope(Atom atom)
  {
    int pos = atom.getPosition();
    try { return (start.getPosition() <= pos && end.getPosition() >= pos); }
    catch (NullPointerException e) { return false; }
  }

  /** Returns the scope wherein the scope exists. */
  Scope getParentScope() { return parentScope; }

  /** Sets the scope of the scope. */
  void setParentScope(Scope scope) { parentScope=scope; }

  /** Returns all scopes contained in this scope. */
  ArrayList<Scope> getScopes() { return scopes; }

  /** */
  void resolveReferences(SymbolTable sym)
  {
    //System.err.println("\nIn: "+getQualifiedName());
    if (unresolved!=null) {
      for (int i=0, l=unresolved.size(); i<l; i++)
        {
          Reference ref = unresolved.get(i);
          Variable def = sym.lookup(ref);
          // if (def != null)
          //   {
          //     System.err.println("  Resolved: "+ref+" to: "+def);
          //   }
          // else
          //  {
          //    System.err.println("  Not resolved: "+ref);
          //  }
        }
    }
    unresolved = null;
  }

  /** Add a definition to this scope. */
  void add(Variable def)
  {
    Variable oldDef = definitions.get(def.getName());
    if (oldDef == null)
      {
        definitions.put(def.getName(),def);
        def.setParentScope(this);
      }
    //else throw new RuntimeException(def + " defined twice!");
  }

  /** Add a scope to this scope. */
  void add(Scope scope)
  {
    if (scopes == null) scopes = new ArrayList<>();
    scopes.add(scope);
    scope.setParentScope(this);
  }

  /** Returns all definitions defined within this scope. */
  HashMap<String, Variable> getDefinitions() { return definitions; }

  void addUnresolved(Reference ref)
  {
    if (unresolved==null)    // lazy initialisation
      unresolved = new ArrayList<>();
    unresolved.add(ref);
  }

  /** Debug method. */
  String getUnresolvedText(String space)
  {
    String erg="";
    if (unresolved != null)
      {
        for (Reference ref : unresolved)
          {
            erg += "   " + space + ref + "\n";
          }
      }
    return erg;
  }

  public String toString() { return "Scope  start:" + start + "  end:" + end; }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  private transient boolean saveSummary = false;

  public void setSaveSummary(boolean saveSummary)
  {
    this.saveSummary = saveSummary;
  }

  public boolean isSummarySave()
  {
    return saveSummary && isTopLevel();
  }

  /** serializing... */
  private void writeObject(ObjectOutputStream out) throws IOException
  {
    out.writeBoolean(isSummarySave());

    if (isSummarySave()) { out.writeObject(definitions); }
    else { out.defaultWriteObject(); }
  }

  /** deserializing... */
  private void readObject(ObjectInputStream in)
    throws IOException, ClassNotFoundException
  {
    boolean loadSummary = in.readBoolean();
    if (loadSummary)
      {
        @SuppressWarnings("unchecked")
          HashMap<String, Variable> saved =
          (HashMap<String, Variable>)in.readObject();
        definitions = saved;
        start = null;
        parentScope = null;
        scopes = null;
        topLevel = true;
        unresolved = null;
        saveSummary = false;
      }
    else
      {
        in.defaultReadObject();
      }
  }
}
