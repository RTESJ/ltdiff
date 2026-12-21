package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/InterfaceDef.java.rca $
 * $Revision: 1.19 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */
import java.util.*;
import de.allerton.analysis.suffix.Atom;
import java.io.File;

/** This class represents a java class. */
class InterfaceDef extends HasImports {
  /** Right after parsing this array contains References, after type
   ** resolution it holds other InterfaceDefs. */
  protected Object[] superInterfaces;
  private Modifiers mods;

  InterfaceDef(String name, ScopeDef parentScope, Atom atom,
               SymbolTable table, Modifiers mods) {
    super(name, parentScope, atom, table);
    superInterfaces = null;
    this.mods = mods;
  }

  /** This method resolves the type of all super interfaces using the
     ** SymbolTables resolveType method and also calls the addReference on the
     ** definition. */
  void resolveTypes(SymbolTable sym) {
    super.resolveTypes(sym);
    Object obj;
    Reference ref;
    if (superInterfaces != null)
      for (int i=0; i<superInterfaces.length; i++)
        if (superInterfaces[i]!=null && 
            superInterfaces[i] instanceof Reference) {
          superInterfaces[i] =
            sym.resolveType(ref = (Reference)superInterfaces[i], this);
          if (superInterfaces[i] != null)
            sym.addReferences(ref,(Definition)superInterfaces[i]);
        }
  }

  /** Returns the Modifiers of this class. */
  public Modifiers getModifiers() { return mods; }

  /** Sets the superInterfaces variable. */
  void setSuperInterfaces(Object[] si) {
    superInterfaces = si;
  }

  /** Seturns the superInterfaces variable */
  Object[] getSuperInterfaces() { return superInterfaces; }

  /** Yes, an InterfaceDef is always an interface. (Overwrites the abstract
     ** method from HasImports) */
  public boolean isInterface() { return true; }

  public String getSignature() {
    return super.getSignature();
  }

  public String toString() {
    return "(INTERFACE:"+getName()+"|"+
      (mods!=null ? mods.toString() : "")+")";
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

    /** yes please. */
  public boolean save_me() { return true; }
}

