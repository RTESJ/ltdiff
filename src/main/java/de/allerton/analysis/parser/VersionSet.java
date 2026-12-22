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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/VersionSet.java.rca $
 * $Revision: 1.21 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:21 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/** Files, by their names and aliases, in the order they were added. */
public class VersionSet implements Serializable, Iterable<VersionEntry>
{
  private HashMap<File, VersionEntry> table = new HashMap<>();
  private ArrayList<VersionEntry> content = new ArrayList<>();

  public void addEntry(File name) throws IOException
  {
    addEntry(new VersionEntry(name));
  }

  public void addEntry(File name, File alias) throws IOException
  {
    addEntry(new VersionEntry(name, alias));
  }

  public void addEntry(File name, File alias, File summary)
  {
    addEntry(new VersionEntry(name, alias, summary));
  }

  void addEntry(VersionEntry entry)
  {
    table.put(entry.getName(), entry);
    table.put(entry.getAlias(), entry);
    content.add(entry);
  }

  public void removeEntry(File name)
  {
    VersionEntry entry = getEntry(name);
    table.remove(entry.getName());
    table.remove(entry.getAlias());
    content.remove(entry);
  }

  public VersionEntry getEntry(File name)
  {
    if (name.isAbsolute())
      return table.get(name);
    else
      return table.get(name.getAbsoluteFile());
  }

  public VersionEntry getEntry(int index)
  {
    return content.get(index);
  }

  /** The entries, in the order they were added. */
  public Iterator<VersionEntry> iterator() { return content.iterator(); }

  public int size() { return content.size(); }

  public String toString()
  {
    String result = "VersionSet:\n";
    for (VersionEntry entry : this)
      result += "  " + entry + "\n";
    return result;
  }
}
