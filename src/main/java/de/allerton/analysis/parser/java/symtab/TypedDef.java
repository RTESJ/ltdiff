package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/TypedDef.java.rca $
 * $Revision: 1.15 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */

import de.allerton.analysis.parser.HasType;

/** All definitions which have or return a type implement this interface:
 ** - MethodDef   (-> DummyMethod)
 ** - VariableDef (-> DummyVariable)
 */
interface TypedDef extends HasType {
  /** Returns the type of this definition. */
  //    Object getType();
  /** Sets the type of this definition */
  //  void setType(Object type);
}
