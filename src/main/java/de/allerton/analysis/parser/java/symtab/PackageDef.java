package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/PackageDef.java.rca $
 * $Revision: 1.19 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */
import de.allerton.analysis.suffix.Atom;
import java.io.File;

/** This class represents a java package and is created after the "package"
 ** definition in the parsed .java file. */
public class PackageDef extends ScopeDef {
  PackageDef(String name, ScopeDef parentScope, Atom atom,
             SymbolTable table) {
    super(name, parentScope, atom, table);
  }

  /** save me. */
  public boolean save_me() { return true; }

  public String getSignature() {
    //return null; // ... ???
    return super.getSignature();
  }

  public String toString() {
    return "(PackageDef: "+getName()+")";
  }
}
