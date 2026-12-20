package de.allerton.analysis.parser; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/Callable.java.rca $
 * $Revision: 1.6 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */

public interface Callable extends Definition {
  /** Returns parameter-types of this method/procedure/function. */
  public Type[] getParameterTypes();
}

