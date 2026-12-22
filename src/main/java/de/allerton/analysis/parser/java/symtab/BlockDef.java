package de.allerton.analysis.parser.java.symtab; 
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
