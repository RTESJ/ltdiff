package de.allerton.analysis.parser.java.symtab; 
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
