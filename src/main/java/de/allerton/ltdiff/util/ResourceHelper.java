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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/ResourceHelper.java.rca $
 * $Revision: 1.33 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:05:47 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff.util;

import java.awt.Image;
import java.awt.Toolkit;
import java.awt.image.ImageProducer;
import java.net.URL;

public class ResourceHelper
{
  static String MODE_PREFIX = "MODE_LABEL.";

  /** The folder of the resources of the application. */
  private static final String RESOURCES = "/de/allerton/ltdiff/";

  /**
   * This is a utility method to help in loading icon images.
   * It takes the name of a resource file of the application and loads
   * an image object from that file.  Typically images will be GIFs.
   * <p>
   * @param resourceName  A pathname relative to the resources of the
   *            de.allerton.ltdiff package.  For example, "wombat.gif".
   * @return  an image object.  May be null if the load failed.
   */
  public static Image loadImage(String resourceName)
  {
    try
      {
        URL url = ResourceHelper.class.getResource(RESOURCES + resourceName);
        Toolkit tool_kit = java.awt.Toolkit.getDefaultToolkit();
        return tool_kit.createImage((ImageProducer)url.getContent());
      }
    catch (Exception ex) { return null; }
  }
}
