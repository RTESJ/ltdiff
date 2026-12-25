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
import java.util.HashMap;

import de.allerton.analysis.parser.Scope;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.suffix.Atom;

/** A ScopeDef is a definition which is able to hold other definitions.
 ** The following Classes inherit from ScopeDef:
 ** - BlockDef
 ** - HasImports (-> [ArrayDef,] ClassDef, InterfaceDef)
 ** - MethodDef
 ** - PackageDef
 */
abstract class ScopeDef extends Definition implements Scope
{
  /** The keys of this hashtable are the names of the definitions. */
  private HashMap<String, Definition> children;

  /** dOrBScope means: Default or Base scope
   ** Base scope: the scope that contains primitive types
   ** Default package: where Java classes reside that are not explicitly in
   **                  another scope.
   */
  private boolean DorBScope = false;

  /** All expressions used in this scope which contain an identfier are
   ** stored in this data structure. */
  private /*transient*/ ArrayList<Object> unresolved = null;

  ScopeDef(String name, ScopeDef parentScope, Atom atom,
           SymbolTable table) {
    super(name, parentScope, atom, table);
    children = new HashMap<>();
  }

  /*
  public boolean equals(Object other)
  {
    return ((other instanceof ScopeDef) &&
            getName().equals((ScopeDef)other) &&
            ((getScope() == null) ?
             (((ScopeDef)other).getScope() == null) :
             getScope().equals(((ScopeDef)other).getScope())));
  }
  */
  /** This method is empty */
  void resolveTypes(SymbolTable sym)
  {
    /* nothing, since the traversion is done in the symboltable ... */
  }

  /** This method traverses all the expressions (or References in case of
   ** labels) and resolves them using the SymbolTables lookup(...) and
   ** lookupLabel(...) methods.  */
  void resolveReferences(SymbolTable sym)
  {
    //System.err.println("\nIn: "+getQualifiedName());
    if (unresolved != null)
      {
        for (int i = 0, l = unresolved.size(); i<l; i++)
          {
            Object o = unresolved.get(i);
            Definition def;
            if (o instanceof TokenAST)
              {
                TokenAST ref = (TokenAST)o;
                def = sym.lookup(ref);
                if (def != null)
                  {
                    /*System.err.println("  Resolved: "+
                      SymbolTable.traverse(ref)+" to: "+
                      def.toString()+" ["+
                      def.getQualifiedName()+"]");*/
                  }
                /*else
                    System.err.println("  Not resolved: "+
                    SymbolTable.traverse(ref));   */
              }
            else
              {
                // ok, this must be a label then...
                def = sym.lookupLabel((Reference)o);
                if (def != null)
                  {
                    def.addReference((Reference)o);
                    //System.err.println("  LabelRef: "+o+" -> "+
                    //     def.getQualifiedName());
                  } //else System.err.println("  Label not found: "+o);
              }
          }
      }
    unresolved = null;
  }

  /** Add a definition to this scope.
   ** If there is already another definition with the same name, create
   ** a MultiDef to hold them both. If there are already two definitions
   ** with the same name (==MultiDef already exists) just add this
   ** definition to the MultiDef.  */
  void add(Definition def)
  {
    Definition oldDef = children.get(def.getName());
    if (oldDef == null) { children.put(def.getName(),def); }
    else
      {
        if (!(oldDef instanceof MultiDef))
          {
            children.remove(oldDef.getName());
            MultiDef mDef = new MultiDef(oldDef, oldDef.getTable());
            mDef.addDef(oldDef);
            oldDef = mDef;
            children.put(mDef.getName(),mDef);
          }
        ((MultiDef)oldDef).addDef(def);
      }
    def.setParentScope(this);
  }

  /** Returns all definitions defined within this scope. */
  HashMap<String, Definition> getChildren() { return children; }

  /** Set or clear the setDorBScope flag */
  void setDorBScope(boolean DorB) { DorBScope = DorB; }
  /** Is this scope the default or base scope? */
  boolean getDorBScope() { return DorBScope; }

  /** The method is either called with TokenAST objects (in case of unsolved
   ** expressions or Reference object (in case of labels) */
  void addUnresolved(Object ref)
  {
    if (unresolved == null)    // lazy initialisation
      unresolved = new ArrayList<>();
    unresolved.add(ref);
  }

  /** Debug method. */
  String getUnresolvedText()
  {
    String erg="";
    if (unresolved != null)
      for (Object o : unresolved)
        {
          if (o instanceof Reference)
            {
              erg += "   " + ((Reference)o).getText() + "\n";
            }
          else
            {
              erg += "   " + SymbolTable.traverse((TokenAST)o, true) + "\n";
            }
        }
    return erg;
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  /** Only save me, if I am not the default or base scope */
  public boolean save_me() { return !DorBScope; }

  /** serializing... */
  private void writeObject(ObjectOutputStream out) throws IOException
  {
    boolean saveSummary = isSaveSummary();

    out.writeBoolean(saveSummary);
    if (saveSummary)
      {
        out.writeBoolean(DorBScope);
        int i = 0;
        for (Definition child : children.values())
          {
            if (child.save_me()) i++;
          }
        out.writeInt(i);
        for (Definition child : children.values())
          {
            if (child.save_me())
              {
                //System.err.println("SPEICHER: "+getQualifiedName()+" - "+
                //               ((Definition)child).getQualifiedName());
                out.writeObject(child);
              }
            /* else System.err.println("NICHT: " +
              ((Definition)child).getQualifiedName());*/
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
        DorBScope = in.readBoolean();
        int anz = in.readInt();
        children = new HashMap<>();
        for (int i = 0; i < anz; i++)
          {
            Definition child = (Definition)in.readObject();
            children.put(child.getName(),child);
          }
      }
    else
      {
        in.defaultReadObject();
      }
  }
}
