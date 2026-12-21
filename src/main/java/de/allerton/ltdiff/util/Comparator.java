/************************************************************************
 *                                                                      *
 * This file is part of the de.allerton.ltdiff package.         *
 *                                                                      *
 * Any use without the author's permission is prohibited.               *
 *                                                                      *
 * Copyright James J. Hunt 1997--2009                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/
/*
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/util/Comparator.java.rca $
 * $Revision: 1.6 $
 * $Aliases: to_allerton,Release_3.1.2,Thesis_Synch_1,Release_3.2,Release_3.3,Release_3.4,Release_3.4.1,Release_3.4.2,Release_3.4.3,Release_3.5_alpha_0,Release_3.5_alpha_1,Release_3.5_alpha_2,Release_3.5_beta_1,Release_3.9,Release_3.9.1,Release_3.9.2,Release_3.9.3,Release_3.9.4,Release_3.9.5,Release_3.9.6,Release_3.9.7,Release_3.9.8,Release_3.9.9,Release_3.9.10,Release_3.9.13,Release_3.9.14 $
 * $Author: jjh $
 * $Date: Sun Feb 11 19:28:10 2001 $
 * $State: Released $
 */

package de.allerton.ltdiff.util;

/**
 * This interface is defines the methods required for ordering objects.
 * It defines basic comparison routines.  It is used for sorting one
 * dimensional data such as arrays or Vectors.
 * @see QuickSort
 * @author jjh
 * @version $Aliases: to_allerton,Release_3.1.2,Thesis_Synch_1,Release_3.2,Release_3.3,Release_3.4,Release_3.4.1,Release_3.4.2,Release_3.4.3,Release_3.5_alpha_0,Release_3.5_alpha_1,Release_3.5_alpha_2,Release_3.5_beta_1,Release_3.9,Release_3.9.1,Release_3.9.2,Release_3.9.3,Release_3.9.4,Release_3.9.5,Release_3.9.6,Release_3.9.7,Release_3.9.8,Release_3.9.9,Release_3.9.10,Release_3.9.13,Release_3.9.14 $ $Revision: 1.6 $
 */
public interface Comparator
{
  /**
   * Returns true, if the internal representation of object x equals
   * that of object y.
   * @param x Some data.
   * @param y Some other data.
   * @return true, if x equals y.
   */
  public boolean isEqual(Object x, Object y);

  /**
   * Returns true, if the internal representation of this object is
   * 'less' (in some user-defined context) than that of object y.
   * @param x Some data.
   * @param y Some other data.
   * @return true, if x is 'less' y.
   */
  public boolean isLess(Object x, Object y);

  /**
   * Returns true, if the internal representation of this object is
   * 'greater' (in some user-defined context) than that of object y.
   * @param x Some data.
   * @param y Some other data.
   * @return true, if x is 'greater' than y.
   */
  public boolean isGreater(Object x, Object y);
}
