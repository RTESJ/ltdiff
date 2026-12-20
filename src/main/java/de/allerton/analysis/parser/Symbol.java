package de.allerton.analysis.parser; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/Symbol.java.rca $
 * $Revision: 1.6 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */

import de.allerton.analysis.suffix.Atom;

public interface Symbol
{
  /** Returns the Token's text */
  public String getName();
    
  /** Returns the Atom that is wraped in this Symbol */
  public Atom getAtom();

  /** Returns the Scope of this Symbol */
  public Scope getScope();
}
