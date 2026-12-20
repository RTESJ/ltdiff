package de.allerton.analysis.parser; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/Type.java.rca $
 * $Revision: 1.5 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:23 2009 $
 * $State: Released $
 */

public interface Type {
  /** Returns the Type as Text (full qualified)*/
  public String getTypeName();
    
  /** Returns the Definition that defines this type.
   * This work only with types that are defined within the VersionSet. */
  public Definition getTypeDefinition();
}
