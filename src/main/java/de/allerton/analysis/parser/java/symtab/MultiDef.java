package de.allerton.analysis.parser.java.symtab; 
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/MultiDef.java.rca $
 * $Revision: 1.19 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */
import java.util.ArrayList;

import de.allerton.analysis.suffix.Atom;

/** This class is used to represent multible objects with the same name in one
 ** scope. This is necessary since they are stored in a hashtable using their
 ** name as key. */
class MultiDef extends Definition {
  /** these are the multible definitions... */
  private ArrayList<Definition> defs;

  MultiDef(Definition def, SymbolTable table) {
    this(def.getName(), def.getParentScope(), null, table);
  }

  private MultiDef(String name, ScopeDef parentScope, Atom atom,
                   SymbolTable table) {
    super(name, parentScope, atom, table);
    defs = new ArrayList<>();
  }

  //      /** just says ´no´... */
  //      public boolean isLike(Definition def) {
  //    return false;
  //    /*if (!(def instanceof MultiDef)) return false;
  //      MultiDef mdef = (MultiDef)def;
  //      if (defs.size() != mdef.defs.size()) return false;
  //      boolean res = true;
  //      for (int i=0; i<defs.size(); i++)
  //      if (!((Definition)defs.get(i)).
  //      isLike((Definition)mdef.defs.get(i)))
  //      res = false;
  //      return res;*/
  //      }

  /** Nothing to resolve, since the SymbolTable traverses the contents of
   ** a MultiDef */
  void resolveTypes(SymbolTable sym) {}

  public String getSignature() {
    return null;
  }

  /** Add a definition to this MultiDef */
  void addDef(Definition def) { defs.add(def); }
  /** Returns all definitions of this MultiDef */
  ArrayList<Definition> getDefs() { return defs; }

  public String toString() {
    return "(MultiDef: "+getQualifiedName()+")";
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public boolean save_me() {
    for (int i=0; i<defs.size(); i++)
      if (defs.get(i).save_me()) return true;
    return false;
  }

  /** serialize... */
  private void writeObject(ObjectOutputStream out) throws IOException {
    int n=0;
        
    for (int i=0; i<defs.size(); i++)
      if (defs.get(i).save_me()) n++;
    out.writeInt(n);
    for (int i=0; i<defs.size(); i++) {
      Definition def = defs.get(i);
      if (def.save_me()) out.writeObject(def);
      /*else System.err.println("NICHT: "+
        ((Definition)child).getQualifiedName());*/
    }
  }
  /** deserialize... */
  private void readObject(ObjectInputStream in)
    throws IOException, ClassNotFoundException {
    int anz = in.readInt();
    defs = new ArrayList<>();
    for (int i=0; i<anz; i++) {
      Definition def = (Definition)in.readObject();
      defs.add(def);
    }
  }
}
