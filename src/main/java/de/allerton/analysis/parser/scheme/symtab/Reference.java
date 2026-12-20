package de.allerton.analysis.parser.scheme.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/scheme/symtab/Reference.java.rca $
 * $Revision: 1.14 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:26 2009 $
 * $State: Released $
 */
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.parser.Definition;
import java.util.Vector;
import java.util.Enumeration;
import java.util.Hashtable;

/** A Reference is used to wrap a Atom object. */
public class Reference
  implements de.allerton.analysis.parser.Reference, java.io.Serializable
{
  /** The parsed Atom is the data of an Reference object */
  private Atom atom;
  private String text;

    /** */
  private boolean _is_pure_reference;

  /** After resolving this will point to the definition (when found) */
  private Variable def;

  Reference(Atom atom) {
    this();
    this.atom = atom;
    text = atom.getText();
  }
  private Reference() {
    atom = null;
    text = null;
    def = null;
    _is_pure_reference = false;
  }

  public de.allerton.analysis.parser.Scope getScope()
  {
    return def.getScope();
  }

  // access functions
  /** Sets the definition referenced by this object */
  public void setDefinition(de.allerton.analysis.parser.Definition def) {
    this.def = (Variable)def;
  }
  /** Returns the definition referenced by this object */
  public Definition getDefinition() { return def; }

  /** Returns the Token's text */
  public String getName() { return text; }
    
  /** Returns the Atom that is wraped in this Reference */
  public Atom getAtom() { return atom; }

  public boolean isPureReference() { return _is_pure_reference; }
  public void setPureReference(boolean value) { _is_pure_reference = value; }

  /** Returns the Token name and information of the Tokens position as
   ** String */
  public String toString() {
    return getName()+"("+(atom.getLine()+1)+","+atom.getColumn()+")";
  }
}
