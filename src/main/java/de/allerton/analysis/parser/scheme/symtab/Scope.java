package de.allerton.analysis.parser.scheme.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/scheme/symtab/Scope.java.rca $
 * $Revision: 1.12 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:26 2009 $
 * $State: Released $
 */
import java.util.*;
import java.io.*;
import de.allerton.analysis.parser.*;
import de.allerton.analysis.suffix.Atom;

/** A Scope is ...
 */
class Scope implements Serializable, de.allerton.analysis.parser.Scope
{
  /** The keys of this hashtable are the names of the definitions. */
  private Hashtable definitions;
    
  private Atom start;
  private Atom end;

  private Scope parentScope;
  /** */
  private Vector scopes = null;  // lazy init

    /** Is this the top level scope? */
  private boolean topLevel;

  /** All identifiers are stored in this data structure. */
  private /*transient*/ Vector unresolved = null;

  Scope(Atom start, Scope parentScope) {
    this.start = start;
    this.parentScope = parentScope;
    topLevel = false;
    definitions = new Hashtable();
    //scopes = new Vector();    
  }

  public de.allerton.analysis.parser.Scope getScope() { return parentScope; }
  public boolean equals(Object other)
  {
    return (other instanceof Scope) && (topLevel || super.equals(other));
  }

  public void setTopLevel() { topLevel = true; }
  public boolean isTopLevel() { return topLevel; }

  public void setEnd(Atom end) { this.end = end; }

  public boolean isInScope(Atom atom) {
    int pos = atom.getPosition();
    try {
      return (start.getPosition() <= pos && end.getPosition() >= pos);
    } catch (NullPointerException e) {
      return false;
    }
  }

  /** Returns the scope wherein the scope exists. */
  Scope getParentScope() { return parentScope; }
  /** Sets the scope of the scope. */
  void setParentScope(Scope scope) { parentScope=scope; }

  /** Returns all scopes contained in this scope. */
  Vector getScopes() { return scopes; }
 
  /** */
  void resolveReferences(SymbolTable sym) {
    //System.err.println("\nIn: "+getQualifiedName());
    if (unresolved!=null) {
      for (int i=0, l=unresolved.size(); i<l; i++) {
        Reference ref = (Reference)unresolved.elementAt(i);
        Variable def = sym.lookup(ref);
        //              if (def!=null) {
        //                  System.err.println("  Resolved: "+ref+" to: "+def);
        //              } else
        //                  System.err.println("  Not resolved: "+ref);
      }
    }
    unresolved = null;
  }

  /** Add a definition to this scope. */
  void add(Variable def) {
    Variable oldDef = (Variable)definitions.get(def.getName());
    if (oldDef == null) {
      definitions.put(def.getName(),def);
      def.setParentScope(this);
    } //else throw new RuntimeException(def+" defined twice!");
  }

  /** Add a scope to this scope. */
  void add(Scope scope) {
    if (scopes == null) scopes = new Vector();
    scopes.addElement(scope);
    scope.setParentScope(this);
  }

  /** Returns all definitions defined within this scope. */
  Hashtable getDefinitions() { return definitions; }

  void addUnresolved(Reference ref) {
    if (unresolved==null)    // lazy initialisation
      unresolved = new Vector();
    unresolved.addElement(ref);
  }

  /** Debug method. */
  String getUnresolvedText(String space) {
    String erg="";
    if (unresolved!=null)
      for (Enumeration e=unresolved.elements(); e.hasMoreElements(); ) {
        Reference ref = (Reference)e.nextElement();
        erg += "   "+space+ref+"\n";
      }
    return erg;
  }

  public String toString() {
    return "Scope  start:"+start+"  end:"+end;
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  private transient boolean saveSummary = false;
    
  public void setSaveSummary(boolean saveSummary) {
    this.saveSummary = saveSummary;
  }

  public boolean isSummarySave() {
    return saveSummary && isTopLevel();
  }

  /** serializing... */
  private void writeObject(ObjectOutputStream out) throws IOException {
    out.writeBoolean(isSummarySave());
        
    if (isSummarySave()) {
      out.writeObject(definitions);
    } else
      out.defaultWriteObject();
  }
  /** deserializing... */
  private void readObject(ObjectInputStream in)
    throws IOException, ClassNotFoundException {
    boolean loadSummary = in.readBoolean();
    if (loadSummary) {
      definitions = (Hashtable)in.readObject();
      start = null;
      parentScope = null;
      scopes = null;
      topLevel = true;
      unresolved = null;
      saveSummary = false;
    } else
      in.defaultReadObject();
  }
}
