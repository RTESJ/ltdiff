/************************************************************************
 *                                                                      *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any use without the author's explicit permission is prohibitted.     *
 *                                                                      *
 * Copyright 1997-2009, James J. Hunt                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/

/**
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/VersionEntry.java.rca $
 * $Revision: 1.8 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:21 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;

public class VersionEntry implements Serializable
{
  private File _name;
  private File _alias;
  private File _summary;

  private static File createTempFile(File name, String extension)
    throws IOException
  {
    File file = File.createTempFile(name.getName() + ".", extension);
    file.deleteOnExit();
    return file;
  }

  public VersionEntry(File name) throws IOException
  {
    this(name, createTempFile(name, null));
  }

  public VersionEntry(File name, File alias) throws IOException
  {
    this(name, alias, createTempFile(name, ".sum"));
  }

  public VersionEntry(File name, File alias, File summary)
  {
    _name = name.isAbsolute() ? name : new File(name.getAbsolutePath());
    _alias = alias.isAbsolute() ? alias : new File(alias.getAbsolutePath());
    _summary =
      summary.isAbsolute() ? summary : new File(summary.getAbsolutePath());
  }

  /**
   * The name of the file as found in an archive and known to the
   * user.
   */
  public File getName() { return _name; }

  /**
   * A second name under which the file is stored in the file system.
   * This is necessary for distinguishing between different revisions
   * of the same file.  It may be derived from name.
   */
  public File getAlias() { return _alias; }

  /**
   * This is a file for holding summary information about a file.
   */
  public File getSummary() { return _summary; }

  public String toString()
  {
    return "<VersionEntry" +
      "\n\tname = \"" + _name +
      "\"\n\talias = \"" + _alias +
      "\"\n\tsummary = \"" + _summary + "\"/>";
  }
    
  protected void finalize() throws Throwable
  {
    super.finalize();
    // _alias.delete();
    // ^ This leads to some problems during testing -> suddenly your
    // test-files are gone!
    _summary.delete();
  }
}
