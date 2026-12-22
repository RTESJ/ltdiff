package de.allerton.analysis.renaming;

import java.util.concurrent.atomic.LongAdder;

/**
 * Counts the work of the renaming: the definitions that take part and the
 * comparisons collected as evidence.  The counts cover every renaming
 * since the program started, also of tabs computed at the same time;
 * DifferencerEngine.main prints them.
 */
public final class RenamingStatistics
{
  private static final LongAdder DEFINITIONS = new LongAdder();
  private static final LongAdder COMPARISONS = new LongAdder();

  private RenamingStatistics() { }

  /** Count a definition that takes part in a renaming. */
  public static void countDefinition() { DEFINITIONS.increment(); }

  /** Count a comparison collected as evidence. */
  public static void countComparison() { COMPARISONS.increment(); }

  /** How many definitions took part in renamings. */
  public static long getDefinitions() { return DEFINITIONS.sum(); }

  /** How many comparisons were collected. */
  public static long getComparisons() { return COMPARISONS.sum(); }
}
