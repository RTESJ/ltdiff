package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/LabelDef.java.rca $
 * $Revision: 1.19 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */
import java.io.File;
import de.allerton.analysis.suffix.Atom;

/** This class represents a Java label. */
public class LabelDef extends Definition {
  LabelDef(String name, ScopeDef parentScope, Atom atom,
           SymbolTable table) {
    super(name, parentScope, atom, table);
  }

  void resolveTypes(SymbolTable sym) { /* I know that I am a label. */ }

  public String getSignature() {
    return super.getSignature();
  }

  public String toString() {
    return "(LABEL:"+getName()+")";
  }

  public void addReference(de.allerton.analysis.parser.Reference ref) {
    super.addReference(ref);
    ((Reference)ref).setPureReference(true);
    // A reference to a label is always a "pure" one.
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public boolean save_me() { return false; }
}
