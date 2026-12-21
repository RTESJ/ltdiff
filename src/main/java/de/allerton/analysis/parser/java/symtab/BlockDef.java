package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/BlockDef.java.rca $
 * $Revision: 1.18 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:24 2009 $
 * $State: Released $
 */
import java.io.File;
import de.allerton.analysis.suffix.Atom;

/** This class is used to represent unnamed Blocks and the base scope.
 ** It is basically a not-abstract ScopeDef. */
class BlockDef extends ScopeDef {
  BlockDef(String name, ScopeDef parentScope, Atom atom,
           SymbolTable table) {
    super(name, parentScope, atom, table);
  }

  public String getSignature() {
    return null;
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public boolean save_me() { return false; }
} 
