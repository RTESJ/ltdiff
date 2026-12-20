package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/ArrayDef.java.rca $
 * $Revision: 1.21 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:24 2009 $
 * $State: Released $
 */
import de.allerton.analysis.suffix.Atom;
import java.util.Hashtable;
import java.io.File;

/** ArrayDef inherits from HasImports and is therefore a kind of "ClassDef" or
 ** "InterfaceDef".
 ** Every ArrayDef holds another HasImports object (component) which is the
 ** type of the elements of the array. ArrayDef has no public constructor.
 ** To get an ArrayDef one has to call the functions
 ** SymbolTable.getArrayOf(...)
 ** which return _the_ ArrayDef for a certain kind of type. This is done to  
 ** make sure that only one ArrayDef for a certain kind of component exists and
 ** it is possible to use "==" to compare array types. */
public class ArrayDef extends HasImports {
  /** if this an array called "a[]", then "component" is the type of an
   ** "a[i]"  */
  private HasImports component;

  /** The superClass array only holds a reference to java.lang.Object */
  private Object[] superClass;

  /** just one constructor */
  ArrayDef(HasImports component, SymbolTable sym) {
    super(null, null, null, sym);
    this.component = component;
    superClass = new Object[1];
    superClass[0] = sym.loadClass("java.lang.Object");
  }

  /** Returns the component of the ArrayDef */
  public HasImports getComponent() { return component; }

  /** The name of the ArrayDef is that of its component plus "[]" */
  public String getName() { return component.getName()+"[]"; }

  /** Returns the Atom of its component */
  public Atom getAtom() { return component.getAtom(); }

  /** Returns the scope of its component */
  ScopeDef getParentScope() { return component.getParentScope(); }

  /** Its not allowed to call this function */
  void setParentScope(ScopeDef scope) {
    throw new RuntimeException("ArrayDef.setParentScope() called!");
  }

  /** Returns the qualified name of its component plus "[]" */
  public String getQualifiedName() {
    return component.getQualifiedName()+"[]";
  }
  public String getSignature() {
    String erg = component.getSignature();
    return (erg == null ? null : erg+"[]");
  }

  /** This Method works its way up to a component which is not an ArrayDef
     ** and calls addReference on this object. */
  public void addReference(Reference ref) {
    HasImports tmp = this;
    while (tmp instanceof ArrayDef) tmp = ((ArrayDef)tmp).component;
  }

  public String toString() { return "(Array: "+component; }

  /** Returns the package name of its component */
  public String getPackageName() { return component.getPackageName(); }

  /** Returns the modifiers of the component. */
  public Modifiers getModifiers() { return component.getModifiers(); }

  /** no, I am not an interface */
  public boolean isInterface() { return false; }

  /** Returns an array with just one element: java.lang.Object */
  Object[] getSuperInterfaces() { return superClass; }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

    /** yes, please. */
  public boolean save_me() { return true; }
}
