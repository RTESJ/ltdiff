package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/ScopeDef.java.rca $
 * $Revision: 1.25 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */
import java.util.*;
import java.io.*;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.parser.*;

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
  private Hashtable children;
    
  /** dOrBScope means: Default or Base scope
   ** Base scope: the scope that contains primitive types
   ** Default package: where Java classes reside that are not explicitly in
   **                  another scope.
   */
  private boolean DorBScope = false;

  /** All expressions used in this scope which contain an identfier are
   ** stored in this data structure. */
  private /*transient*/ Vector unresolved = null;

  ScopeDef(String name, ScopeDef parentScope, Atom atom,
           SymbolTable table) {
    super(name, parentScope, atom, table);
    children = new Hashtable();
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
  void resolveTypes(SymbolTable sym) {
    /* nothing, since the traversion is done in the symboltable ... */
  }

  /** This method traverses all the expressions (or References in case of
   ** labels) and resolves them using the SymbolTables lookup(...) and
   ** lookupLabel(...) methods.  */
  void resolveReferences(SymbolTable sym) {
    //System.err.println("\nIn: "+getQualifiedName());
    if (unresolved!=null) {
      for (int i=0, l=unresolved.size(); i<l; i++) {
        Object o = unresolved.elementAt(i);
        Definition def;
        if (o instanceof TokenAST) {
          TokenAST ref = (TokenAST)o;
          def = sym.lookup(ref);
          if (def!=null) {
            /*System.err.println("  Resolved: "+
              SymbolTable.traverse(ref)+" to: "+
              def.toString()+" ["+
              def.getQualifiedName()+"]");*/
          } /*else
              System.err.println("  Not resolved: "+
              SymbolTable.traverse(ref));   */
        } else {
          // ok, this must be a label then...
          def = sym.lookupLabel((Reference)o);
          if (def != null) {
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
  void add(Definition def) {
    Definition oldDef = (Definition)children.get(def.getName());
    if (oldDef == null) {
      children.put(def.getName(),def);
    } else {
      if (!(oldDef instanceof MultiDef)) {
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
  Hashtable getChildren() { return children; }

  /** Set or clear the setDorBScope flag */
  void setDorBScope(boolean DorB) { DorBScope = DorB; }
  /** Is this scope the default or base scope? */
  boolean getDorBScope() { return DorBScope; }

  /** The method is either called with TokenAST objects (in case of unsolved 
   ** expressions or Reference object (in case of labels) */
  void addUnresolved(Object ref) {
    if (unresolved==null)    // lazy initialisation
      unresolved = new Vector();
    unresolved.addElement(ref);
  }

  /** Debug method. */
  String getUnresolvedText() {
    String erg="";
    if (unresolved!=null)
      for (Enumeration e=unresolved.elements(); e.hasMoreElements(); ) {
        Object o = e.nextElement();
        if (o instanceof Reference)
          erg += "   "+((Reference)o).getText()+"\n";
        else
          erg += "   "+SymbolTable.traverse((TokenAST)o, true)+"\n";
      }
    return erg;
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  /** Only save me, if I am not the default or base scope */
  public boolean save_me() {
    return !DorBScope;
  }

  /** serializing... */
  private void writeObject(ObjectOutputStream out) throws IOException {
    boolean saveSummary = isSaveSummary();
        
    out.writeBoolean(saveSummary);
    if (saveSummary) {
      out.writeBoolean(DorBScope);
      int i=0;
      for (Enumeration e=children.elements(); e.hasMoreElements(); ) {
        Definition child = (Definition)e.nextElement();
        if (child.save_me()) i++;
      }
      out.writeInt(i);
      for (Enumeration e=children.elements(); e.hasMoreElements(); ) {
        Definition child = (Definition)e.nextElement();
        if (child.save_me()) {
          //System.err.println("SPEICHER: "+getQualifiedName()+" - "+
          //               ((Definition)child).getQualifiedName());
          out.writeObject(child);
        }
        /*else System.err.println("NICHT: "+
          ((Definition)child).getQualifiedName());*/
      }
    } else 
      out.defaultWriteObject();
  }

  /** deserializing... */
  private void readObject(ObjectInputStream in)
    throws IOException, ClassNotFoundException {
    boolean loadSummary = in.readBoolean();

    if (loadSummary) {
      DorBScope = in.readBoolean();
      int anz = in.readInt();
      children = new Hashtable();
      for (int i=0; i<anz; i++) {
        Definition child = (Definition)in.readObject();
        children.put(child.getName(),child);
      }
    } else
      in.defaultReadObject();
  }
}
