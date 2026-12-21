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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/doc/ResourceHelper.java.rca $
 * $Revision: 1.12 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:06:01 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff.doc;

import java.net.URL;
import java.util.ResourceBundle;

public class ResourceHelper
{
  public static URL getURL(ResourceBundle bundle, String name)
  {
    try { return ResourceHelper.class.getResource(bundle.getString(name)); }
    catch (Exception ex) { return null; }
  }
}
