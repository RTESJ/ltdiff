package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/ClassDef.java.rca $
 * $Revision: 1.20 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:24 2009 $
 * $State: Released $
 */
import java.util.ArrayList;
import java.util.List;

import de.allerton.analysis.suffix.Atom;

/** A Definition of a class. */
class ClassDef extends HasImports {
  /** Before type resolution this holds a Reference, afterwards a HasImports
   ** object */
  private Object superClass;

  /** Before type resolution this holds References, afterwards HasImports
     ** objects */
  private Object[] superInterfaces;

  private Modifiers mods;

  /** The super class and interfaces with their type arguments, after type
   ** resolution; null for one without. */
  private transient HasImports genericSuperClass;
  private transient HasImports[] genericSuperInterfaces;

  ClassDef(String name, ScopeDef parentScope, Atom atom, SymbolTable table,
           Modifiers mods) {
    super(name, parentScope, atom, table);
    superClass = null;
    superInterfaces = null;
    this.mods = mods;
  }

  /** Resolves the type of its super class as well as the types of all
     ** implemented interfaces using the SymbolTables resolveType method. */
  void resolveTypes(SymbolTable sym) {
    super.resolveTypes(sym);
    Reference ref = null;
    if (superClass!=null && superClass instanceof Reference) {
      superClass = sym.resolveType(ref = (Reference)superClass, this);
      if (superClass != null) {
        sym.addReferences(ref, (Definition)superClass);
        genericSuperClass =
          sym.parameterize((HasImports)superClass, ref, this);
      }
    }
    // Implicitly we subclass java.lang.Object, if nothing else */
    if (superClass==null && !(this instanceof PrimitiveDef))
      superClass = sym.loadClass("java.lang.Object");
    // java.lang.Object itself has no superclass
    if (superClass == this)
      superClass = null;
    if (superInterfaces!=null) {
      genericSuperInterfaces = new HasImports[superInterfaces.length];
      for (int i=0; i<superInterfaces.length; i++) {
        if (superInterfaces[i]!=null && 
            superInterfaces[i] instanceof Reference) {
          superInterfaces[i] =
            sym.resolveType(ref = (Reference)superInterfaces[i], this);
          if (superInterfaces[i] != null) {
            sym.addReferences(ref, (Definition)superInterfaces[i]);
            genericSuperInterfaces[i] =
              sym.parameterize((HasImports)superInterfaces[i], ref, this);
          }
        }
      }
    }
  }

  /** The super class and interfaces, with their type arguments. */
  List<HasImports> getGenericSupertypes() {
    ArrayList<HasImports> result = new ArrayList<>();
    if (genericSuperClass != null) result.add(genericSuperClass);
    else if (superClass instanceof HasImports)
      result.add((HasImports)superClass);
    for (int i = 0; superInterfaces != null && i < superInterfaces.length; i++)
      if (genericSuperInterfaces != null && genericSuperInterfaces[i] != null)
        result.add(genericSuperInterfaces[i]);
      else if (superInterfaces[i] instanceof HasImports)
        result.add((HasImports)superInterfaces[i]);
    return result;
  }
    
  public Modifiers getModifiers() { return mods; }

  /** Sets the superClass variable */
  void setSuperClass(Object sc) {
    superClass = sc;
  }

  /** Sets the superInterfaces variable */
  void setSuperInterfaces(Object[] si) {
    superInterfaces = si;
  }

  /** Returns the superClass */
  Object getSuperClass() { return superClass; }

  /** Returns an array of all implemented interfaces */
  Object[] getSuperInterfaces() { return superInterfaces; }

  /** Returns false */
  public boolean isInterface() { return false; }

  public String getSignature() {
    if (getAtom() == null) return null; // anonymous class
    return super.getSignature();
  }

  public String toString() {
    return "(CLASS:"+getName()+"|"+
      (mods!=null ? mods.toString() : "")+")";
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

    /** Returns true if the class is not private */
  public boolean save_me() {
    return ((getParentScope() instanceof ScopeDef) && !mods.isPrivate());
  }
}
