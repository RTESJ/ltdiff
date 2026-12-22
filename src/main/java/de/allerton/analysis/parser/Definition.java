package de.allerton.analysis.parser; 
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

