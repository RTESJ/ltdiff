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
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/util/FileLister.java.rca $
 * $Revision: 1.16 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:06:13 2009 $
 * $State: Released $
 */

package de.allerton.ltdiff.util;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;

import java.util.Enumeration;
import java.util.NoSuchElementException;

import javax.swing.Icon;
import javax.swing.UIManager;


public class FileLister extends Lister
{
  protected File _file;
  protected Comparator _comparator;
  protected FilenameFilter _filter;
  protected transient File[] _files;

  private String getInternalMode()
  {
    String mode = "";

    mode += _file.canRead() ? "r" : "-";
    mode += _file.canWrite() ? "w" : "-";

    mode += " " + new java.util.Date(_file.lastModified());

    mode += " " + _file.length();

    return mode;
  }

  private synchronized void initAttributes()
  {
    setMode(getInternalMode());
    setRoot(_file.getPath());
    _files = null;
  }

  public FileLister()
  {
    _file = new File(File.separator);
    initAttributes();
  }

  public FileLister(File file)
  {
    _file = file;
    initAttributes();
  }

  public FileLister(String path)
  {
    _file = new File(path);
    initAttributes();
  }

  public FileLister(String path, String name)
  {
    _file = new File(path, name);
    initAttributes();
  }

  public FileLister(File dir, String name)
  {
    _file = new File(dir, name);
    initAttributes();
  }

  public Icon getLeafIcon(boolean is_pick)
  {
    return UIManager.getIcon("Tree.FileIcon");
  }

  public Icon getClosedIcon(boolean is_pick)
  {
    return UIManager.getIcon("Tree.closedIcon");
  }

  public Icon getOpenedIcon(boolean is_pick)
  {
    return UIManager.getIcon("Tree.openIcon");
  }

  public Comparator getComparator() { return _comparator; }

  public synchronized void setComparator(Comparator value)
  {
    _comparator = value;
    _files = null;
  }

  public FilenameFilter getFilter() { return _filter; }

  public synchronized void setFilter(FilenameFilter value)
  {
    _filter = value;
    _files = null;
  }

  public int getChildCount()
  {
    if (_file.isDirectory())
      {
        initFiles();
        return _files.length;
      }
    else return 0;
  }

  public Lister getChildAt(int index)
  {
    if (_file.isDirectory())
      {
        initFiles();
        FileLister child = new FileLister(_files[index]);
        child.setFilter(_filter);
        child.setComparator(_comparator);
        return child;
      }
    else throw new IndexOutOfBoundsException("FileLister has no Elements!");
  }

  public Enumeration<FileLister> expand()
  {
    return _file.isDirectory() ? new FileEnumeration() : null;
  }

  public boolean isExpandable() { return _file.isDirectory(); }

  public String getName() { return _file.getName(); }

  public File getFile() { return _file; }

  public String getPath()
  {
    try { return _file.getCanonicalPath(); }
    catch (IOException io) { return _file.getAbsolutePath(); }
  }

  public long getDateCode() { return _file.lastModified(); }

  public synchronized void setRoot(String root)
  { 
    if (root == null) root = "";
    _file = new File(root);
    _files = null;
    super.setRoot(root);
  }

  public boolean valid() { return _file.exists(); }
  
  public Object clone()
  {
    FileLister lister;
    if (_file == null) lister = new FileLister();
    else lister = new FileLister(_file);
    lister.setFilter(_filter);
    lister.setComparator(_comparator);
    return lister;
  }

  public void refresh() { _files = null; }

  public boolean equals(Object value)
  {
    if (super.equals(value)) return true;
    else if (value instanceof FileLister)
      {
        File other_file = ((FileLister)value)._file;
        if (_file == null) return other_file == null;
        else return _file.equals(other_file);
      }
    else return false;
  }

  private synchronized void initFiles()
  {
    String[] file_names;
    if (_files == null)
      {
        file_names = (_filter == null) ? _file.list() : _file.list(_filter);
        _files = new File[file_names.length];
        for (int index = 0; index < _files.length; index++)
          _files[index] = new File(_file, file_names[index]);
        if (_comparator != null) QuickSort.sort(_files, _comparator);
      }
  }

  protected class FileEnumeration implements Enumeration<FileLister>
  {
    int _index;
    File[] _content;

    protected FileEnumeration()
    {
      initFiles();
      _index = 0;
      _content = (File[])_files.clone();
    }

    public boolean hasMoreElements() { return _index < _content.length; }
  
    public FileLister nextElement()
    {
      try
        {
          FileLister next = new FileLister(_content[_index++]);
          next.setFilter(_filter);
          next.setComparator(_comparator);
          return next;
        }
      catch (ArrayIndexOutOfBoundsException e)
        {
          throw new NoSuchElementException("No more files");
        }
    }
  }
}
