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
