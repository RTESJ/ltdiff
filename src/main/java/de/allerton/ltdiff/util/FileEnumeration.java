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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/util/FileEnumeration.java.rca $
 * $Revision: 1.10 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:06:13 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff.util;

import java.io.File;
import java.io.FilenameFilter;
import java.util.Enumeration;
import java.util.NoSuchElementException;

public class FileEnumeration implements Enumeration<FileLister>
{
  int _index;
  File _content[];

  public FileEnumeration(File file)
  {
    this(file, new DirectoryNameComparator(), null);
  }

  public FileEnumeration(File file, FilenameFilter filter)
  {
    this(file, new DirectoryNameComparator(), filter);
  }

  public FileEnumeration(File file, Comparator comparator)
  {
    this(file, comparator, null);
  }

  public FileEnumeration(File file,
                         Comparator comparator,
                         FilenameFilter filter)
  {
    String[] file_names;
    if (filter != null) file_names = file.list(filter);
    else                file_names = file.list(filter);
    _content = new File[file_names.length];
    for (int index = 0; index < _content.length; index++)
      _content[index] = new File(file, file_names[index]);
    if (comparator != null) QuickSort.sort(_content, comparator);
    _index = 0;
  }

  public boolean hasMoreElements() { return _index < _content.length; }
  
  public FileLister nextElement()
  {
    try { return new FileLister(_content[_index++]); }
    catch (ArrayIndexOutOfBoundsException e)
      {
        throw new NoSuchElementException("No more files");
      }
  }
}
