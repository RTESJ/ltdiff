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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/util/DirectoryNameComparator.java.rca $
 * $Revision: 1.2 $
 * $Aliases: to_allerton,Release_3.1.2,Thesis_Synch_1,Release_3.2,Release_3.3,Release_3.4,Release_3.4.1,Release_3.4.2,Release_3.4.3,Release_3.5_alpha_0,Release_3.5_alpha_1,Release_3.5_alpha_2,Release_3.5_beta_1,Release_3.9,Release_3.9.1,Release_3.9.2,Release_3.9.3,Release_3.9.4,Release_3.9.5,Release_3.9.6,Release_3.9.7,Release_3.9.8,Release_3.9.9,Release_3.9.10,Release_3.9.13,Release_3.9.14 $
 * $Author: jjh $
 * $Date: Sun Feb 11 19:28:10 2001 $
 * $State: Released $
 */

package de.allerton.ltdiff.util;

import java.io.File;

public class DirectoryNameComparator implements Comparator
{
  private String getName(Object thing)
  {
    return ((File)thing).getName();
  }

  private boolean isDirectory(Object thing)
  {
    return ((File)thing).isDirectory();
  }

  /**
   * @param x Some data.
   * @param y Some other data.
   * @return True, if the internal representation of object x equals
   *    that of object y.
   */
  public boolean isEqual(Object x, Object y)
  {
    if (isDirectory(x))
      if (isDirectory(y))
        return getName(x).compareTo(getName(y)) == 0;
      else
        return false;
    else
      if (isDirectory(y))
        return false;
      else
        return getName(x).compareTo(getName(y)) == 0;
  }

  /**
   * @param x Some data.
   * @param y Some other data.
   * @return True, if the internal representation of object x is
   *    'less' (in some user-specific context) than that of object y.
   */
  public boolean isLess(Object x, Object y)
  {
    if (isDirectory(x))
      if (isDirectory(y))
        return getName(x).compareTo(getName(y)) < 0;
      else
        return true;
    else
      if (isDirectory(y))
        return false;
      else
        return getName(x).compareTo(getName(y)) < 0;
  }

  /**
   * @param x Some data.
   * @param y Some other data.
   * @return True, if the internal representation of this object is
   *    'greater' (in some user-specific context) than that of object y.
   */
  public boolean isGreater(Object x, Object y)
  {
    if (isDirectory(x))
      if (isDirectory(y))
        return getName(x).compareTo(getName(y)) > 0;
      else
        return false;
    else
      if (isDirectory(y))
        return true;
      else
        return getName(x).compareTo(getName(y)) > 0;
  }
}
