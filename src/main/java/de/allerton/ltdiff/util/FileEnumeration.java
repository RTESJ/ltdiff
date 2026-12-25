/*----------------------------------------------------------------------*
 *                                                                      *
 * Copyright Dr. James J. Hunt 1997--2027                               *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 * This file is part of the de.allerton.ltdiff package, derived from    *
 * the author's Doctoral Thesis.                                        *
 *                                                                      *
 * LTDiff is free software. You may redistribute it, modify it under    *
 * the terms of the GNU General Public License as published by the      *
 * Free Software Foundation, either version 3 of the License.           *
 *                                                                      *
 * LTDiff is distributed in the hope that it will be useful, but        *
 * WITHOUT ANY WARRANTY; without even the implied warranty of           *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU     *
 * General Public License for more details.                             *
 *                                                                      *
 * You should have received a copy of the GNU General Public License    *
 * along with Foobar. If not, see <https://www.gnu.org/licenses/>.      *
 *                                                                      *
 *----------------------------------------------------------------------*/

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
