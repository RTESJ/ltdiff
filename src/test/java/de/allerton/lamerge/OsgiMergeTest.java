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

package de.allerton.lamerge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;

/**
 * Merges taken from the history of the OSGi specification project,
 * https://github.com/osgi/osgi, under the Apache License 2.0; see
 * src/test/resources/osgi/README.md.  Each line of osgi/cases.txt names a
 * directory with the base, local, and remote versions of a file and the
 * merge that lamerge is expected to make of them, with its exit status:
 * where git merges cleanly, git's merge; where git conflicts and lamerge
 * does not, the merge that was committed; where both conflict, the
 * conflicts of lamerge, labelled local, base, and remote.
 */
class OsgiMergeTest
{
  @TempDir
  Path directory;

  private static Path root() throws IOException
  {
    URL url = OsgiMergeTest.class.getResource("/osgi/cases.txt");
    if (url == null) throw new IOException("no osgi/cases.txt");
    try
      {
        return Path.of(url.toURI()).getParent();
      }
    catch (URISyntaxException bad)
      {
        throw new IOException(bad);
      }
  }

  @TestFactory
  List<DynamicTest> merges() throws IOException
  {
    Path root = root();
    List<DynamicTest> tests = new ArrayList<DynamicTest>();
    for (String line : Files.readAllLines(root.resolve("cases.txt")))
      {
        line = line.strip();
        if (line.isEmpty() || line.startsWith("#")) continue;
        String[] fields = line.split("\\s+");
        String name = fields[0];
        int status = Integer.parseInt(fields[1]);
        tests.add(DynamicTest.dynamicTest
                  (name, () -> check(root.resolve(name), status)));
      }
    assertTrue(!tests.isEmpty(), "no cases in osgi/cases.txt");
    return tests;
  }

  private void check(Path cases, int status) throws IOException
  {
    Path merged = directory.resolve(cases.getFileName() + ".java");
    int actual = LanguageAwareMerge.run(new String[] {
        "-L", "local", "-L", "base", "-L", "remote",
        cases.resolve("base.java").toString(),
        cases.resolve("local.java").toString(),
        cases.resolve("remote.java").toString(),
        merged.toString() });
    assertEquals(status, actual, "exit status");
    assertEquals(Files.readString(cases.resolve("expected.java"),
                                  StandardCharsets.UTF_8),
                 Files.readString(merged, StandardCharsets.UTF_8));
  }
}
