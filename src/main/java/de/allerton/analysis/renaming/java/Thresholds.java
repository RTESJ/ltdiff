package de.allerton.analysis.renaming.java;

/**
 * Tuning constants for rename-java.drl (formerly the defglobals of
 * rename.clp).  DIV_BLOCK is a double so that relevance / DIV_BLOCK is a
 * floating point division, as Jess's "/" always was.
 */
public final class Thresholds
{
  public static final double DIV_BLOCK = 30;
  public static final int BOUND_DRB = 60;
  public static final int BOUND_DR = 70;
  public static final int BOUND_DB = 70;
  public static final int RELEVANCE_DB = 10;
  public static final int BOUND_RB = 70;
  public static final int BOUND_R = 66;
  public static final int BOUND_B = 85;
  public static final int RELEVANCE_B = 5;

  private Thresholds() { }
}
