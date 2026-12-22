package de.allerton.analysis.renaming;

/**
 * Counts the work of renamings: the definitions that take part and the
 * comparisons collected as evidence.  Whoever wants the counts makes one
 * and passes it to Language.findRenaming, which hands it to the
 * Renaming; DifferencerEngine keeps one for all its files.  It is not
 * synchronized: one is meant for the renamings of one thread.
 */
public final class RenamingStatistics
{
  private long _definitions;
  private long _comparisons;

  /** Count a definition that takes part in a renaming. */
  public void countDefinition() { _definitions++; }

  /** Count a comparison collected as evidence. */
  public void countComparison() { _comparisons++; }

  /** How many definitions took part in renamings. */
  public long getDefinitions() { return _definitions; }

  /** How many comparisons were collected. */
  public long getComparisons() { return _comparisons; }
}
