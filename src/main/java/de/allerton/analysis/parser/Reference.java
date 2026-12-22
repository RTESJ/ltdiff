package de.allerton.analysis.parser;

public interface Reference extends Symbol
{
  /** Sets the definition referenced by this object */
  public void setDefinition(Definition def);

  /** Returns the definition referenced by this object */
  public Definition getDefinition();

  /** */
  public boolean isPureReference();
}
