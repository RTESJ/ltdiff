package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/VariableDef.java.rca $
 * $Revision: 1.22 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.parser.Type;
import java.io.File;

/** This class represents a variable or parameter definition. */
public class VariableDef extends Definition implements TypedDef {
  /** After parsing the type is a Reference and becomes a HasImports after
   ** resoling */
  private Object type;
  private Modifiers mods;

    /** This variable is used to save the number of array dimensions until the
     ** type is resolved. This is necessary, since the number of dimensions
     ** stored in the Reference object may change, for example when something
     ** like this is parsed:   int[] a, b[], c[][];       */
  private int dims;

  VariableDef(String name, ScopeDef parentScope, Atom atom,
              SymbolTable table, Modifiers mods) {
    super(name, parentScope, atom, table);
    type=null;
    this.mods = mods;
    this.dims = 0;
  }

  /** Resolves the type of an object using the SymbolTable and and adds a
     ** reference to the definition. */
  void resolveTypes(SymbolTable sym) {
    Reference ref;
    //System.err.println("  *** "+type+" ("+getName()+")");
    if (type!=null && type instanceof Reference) {
      type = sym.resolveType(ref = (Reference)type, getParentScope());
      //System.err.println("   -> "+type);
      if (type != null) {
        sym.addReferences(ref, (Definition)type);
        type = sym.getArrayOf(sym.parameterize((HasImports)type, ref,
                                               getParentScope()), dims);
      }
    }
  }

  /** Returns the modifiers of this variable */
  public Modifiers getModifiers() { return mods; }

  /** This method sets the type of an variable and, if called with an
     ** Refernce object, saves the number of (array-)dimensions
     ** (interface: TypedDef) */
  public void setType(Object type) {
    this.type=type;
    if (type instanceof Reference)
      dims = ((Reference)type).getDimension();
  }

  /** Returns the type of this variable. (interface: TypedDef) */
  public Type getType() {
    return (type instanceof Type ? (Type)type : null);
  }

  public String getSignature() {
    return super.getSignature();
  }

  public String toString() {
    return "(VAR:"+getName()+"|"+type+"|"+
      (mods!=null ? mods.toString() : "")+"|"+getLine()+")";
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

    /** Only class or interface variables are saved. */
  public boolean save_me() {
    return (getParentScope() instanceof HasImports &&  // Interface / Class
            !mods.isPrivate());
  }
}




