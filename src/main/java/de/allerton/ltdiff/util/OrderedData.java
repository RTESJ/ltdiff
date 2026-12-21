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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/util/OrderedData.java.rca $
 * $Revision: 1.6 $
 * $Aliases: to_allerton,Release_3.1.2,Thesis_Synch_1,Release_3.2,Release_3.3,Release_3.4,Release_3.4.1,Release_3.4.2,Release_3.4.3,Release_3.5_alpha_0,Release_3.5_alpha_1,Release_3.5_alpha_2,Release_3.5_beta_1,Release_3.9,Release_3.9.1,Release_3.9.2,Release_3.9.3,Release_3.9.4,Release_3.9.5,Release_3.9.6,Release_3.9.7,Release_3.9.8,Release_3.9.9,Release_3.9.10,Release_3.9.13,Release_3.9.14 $
 * $Author: jjh $
 * $Date: Sun Feb 11 19:28:11 2001 $
 * $State: Released $
 */

package de.allerton.ltdiff.util;

/**
 * This interface is used as a placeholder for any ordered data type. It is
 * used in complex datastructures that are based on ordered data, e.g.
 * a sorted list or a sorted AVL tree.<BR>
 * The concrete data type has to provide an ordered relation via the
 * equals(), isLessThan() and isGreaterThan() methods.
 * @author jjh
 * @version $Aliases: to_allerton,Release_3.1.2,Thesis_Synch_1,Release_3.2,Release_3.3,Release_3.4,Release_3.4.1,Release_3.4.2,Release_3.4.3,Release_3.5_alpha_0,Release_3.5_alpha_1,Release_3.5_alpha_2,Release_3.5_beta_1,Release_3.9,Release_3.9.1,Release_3.9.2,Release_3.9.3,Release_3.9.4,Release_3.9.5,Release_3.9.6,Release_3.9.7,Release_3.9.8,Release_3.9.9,Release_3.9.10,Release_3.9.13,Release_3.9.14 $ $Revision: 1.6 $
 */
public interface OrderedData extends Cloneable, java.io.Serializable
{
  /**
   * @param orderedData The OrderedData object to compare this object with.
   * @return true, if the internal representation of this object equals
   *    that of the specified OrderedData object.
   */
  public abstract boolean isEqual(Object orderedData);

  /**
   * @param orderedData The OrderedData object to compare this object with.
   * @return true, if the internal representation of this object is
   *    'less' (in some user-specific context) than that of the specified
   *    OrderedData object.
   */
  public abstract boolean isLess(Object orderedData);

  /**
   * @param orderedData The OrderedData object to compare this object with.
   * @return true, if the internal representation of this object is
   *    'greater' (in some user-specific context) than that of the specified
   *    OrderedData object.
   */
  public abstract boolean isGreater(Object orderedData);
}
