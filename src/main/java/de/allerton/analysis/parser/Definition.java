package de.allerton.analysis.parser; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/Definition.java.rca $
 * $Revision: 1.15 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */
import de.allerton.analysis.suffix.Atom;
import java.util.ArrayList;

public interface Definition extends Symbol
{
  /** Returns an unique signature of the Definition as String.
   ** This methods needs to be redefined by every non-abstract class which
   ** inherits from Definition.
   ** It returns null when no unique signature exists. */
  public String getSignature();

  /** This method is called every time a reference to this Definition was
   ** found. */
  public void addReference(Reference ref);

  /** Returns all references that are made to the definition. */
  public ArrayList<Reference> getReferences();
}

