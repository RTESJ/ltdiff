package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/HasImports.java.rca $
 * $Revision: 1.20 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */
import java.util.Vector;
import java.util.Hashtable;
import java.util.Enumeration;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.parser.Type;
import java.io.File;

/** This is the abstract base class for ClassDef, InterfaceDef and ArrayDef.
 ** In general a definition of this type is something like a "type". */
public abstract class HasImports extends ScopeDef implements Type {

  /** This hashtable contains classes that have been explicitly imported. */
  Hashtable importedClasses;

  /** This hashtable contains packages that have been imported using the
   ** "imports package.*;"  statement */
  Hashtable importedPackages;

  static PackageDef javaLang;    
  static {
    PackageDef tmp = new PackageDef("java",null,null,null);
    tmp.add(javaLang = new PackageDef("lang",tmp,null,null));
  }

  HasImports(String name, ScopeDef parentScope, Atom atom,
             SymbolTable table) {
    super(name, parentScope, atom, table);
    //importedClasses = new Hashtable();
    //importedPackages = new Hashtable();
    //importedPackages.put("java.lang", javaLang);
  }

  abstract Object[] getSuperInterfaces();

  /** This method is needed to distinguish between relfected classes and
   ** interfaces which are both represented by a DummyClass */
  abstract public boolean isInterface();

  //void setImports(Vector imports) { this.imports = imports; }
  //Vector getImports() { return imports; }

  /** Returns an unique signature of the Definition as String. */
  public String getSignature() {
    String tmp;
    //System.err.println("TEST1: "+getName());
    if (getParentScope()!=null && !getParentScope().getDorBScope()) {
      if ((tmp = getParentScope().getSignature()) != null)
        return tmp + (getParentScope() instanceof HasImports ? "$":".")
          + getName();
      else
        return null;
    } else return getName();
  }

  /** Returns the qualified name of the definition as String. This is done 
   ** by traversing all parent scopes up to the base scope. */
  public String getQualifiedName() {
    if (getParentScope()!=null && !getParentScope().getDorBScope()) {
      return getParentScope().getQualifiedName()+
        ( getParentScope() instanceof HasImports ? "$" : "." ) +
        getName();
    } else return getName();
  }

  public abstract Modifiers getModifiers();

  void resolveTypes(SymbolTable sym) {
    for (Enumeration keys = importedClasses.keys();
         keys.hasMoreElements();) {
      Object key = keys.nextElement();
            
      if (importedClasses.get(key) instanceof String) {
        String className = (String)importedClasses.get(key);
        HasImports cl = sym.loadClass(className);
        if (cl!=null) {
          //System.err.println("  put in: "+className);
          importedClasses.put(key, cl);
        } else {
          //System.err.println("  put out: "+className);
          importedClasses.remove(key);
        }
      }
    }
  }

  public String getTypeName() {
    return getSignature();
  }
  public de.allerton.analysis.parser.Definition getTypeDefinition() {
    return this;
  }
  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public boolean save_me() { return true; }
}
