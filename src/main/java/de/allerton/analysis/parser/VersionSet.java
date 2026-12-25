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
