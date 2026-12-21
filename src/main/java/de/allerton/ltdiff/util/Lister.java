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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/util/Lister.java.rca $
 * $Revision: 1.17 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:06:13 2009 $
 * $State: Released $
 */
package de.allerton.ltdiff.util;

import java.awt.Image;
import java.awt.image.ImageProducer;

import java.util.Enumeration;
import java.util.NoSuchElementException;

import javax.swing.Icon;

import de.allerton.ltdiff.ResourceHelper;

/**
 * This interface is used for delayed expansion of a tree data structure
 * such as a file system.  Though this a bit of overkill for this jls,
 * it illustrated how lazy expansion of a tree can be done.  We may
 * return to this later in the course.
 */
public abstract class Lister implements Cloneable
{
  /*
   * The attribute contents.
   */
  private String _selectable = null;
  private String _mode = null;
  private String _root = null;

  /**
   * Is the content of this node valid?  This might happen when the user
   * tries to use an invalid name to open the root node of a tree.  For
   * example, this might return .exists() for a file.
   */
  public abstract boolean valid();

  /**
   * A simple test to see if the Lister object has children.
   */
  public abstract boolean isExpandable();

  /**
   * This routine expands one layer deeper in the tree from a specific
   * node.  The Enumeration returned should return objects of the same
   * class as the object that is implementing this interface.  For
   * example, for FileLister a FileEnumeration should be returned that
   * traverses a list of FileListers.
   */
  public abstract Enumeration<? extends Lister> expand();

  public abstract String getName();

  public abstract String getPath();

  public abstract long getDateCode();

  public abstract int getChildCount();

  public abstract Lister getChildAt(int index);

  public String getSelectable() { return _selectable; }
  public abstract Icon getLeafIcon(boolean is_pick);
  public abstract Icon getOpenedIcon(boolean is_pick);
  public abstract Icon getClosedIcon(boolean is_pick);

  public String getMode() { return _mode; }
  public String getRoot() { return _root; }

  public void setSelectable(String value) { _selectable = value; }
  public void setMode(String value) { _mode = value; }
  public void setRoot(String root) { _root = root; }

  /**
   * This method should invalidate any internal caches so that the
   * elements are recalculated or refetched from any underlying object.
   */
  public void refresh() {}

  /**
   * This is a utility method to help in loading icon images.
   * It takes the name of a resource file associated with the
   * current object's class file and loads an image object
   * from that file.  Typically images will be GIFs.
   * <p>
   * @param image_name  A pathname relative to the de.allerton.ltdiff package.
   * @return an image object which may be null if the load failed.
   */
  public static Image loadImage(String image_name)
  {
    return ResourceHelper.loadImage(image_name);
  }
}
 
