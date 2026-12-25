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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import de.allerton.analysis.language.Language;
import de.allerton.analysis.merge.Merge;
import de.allerton.analysis.merge.MergeEngine;
import de.allerton.analysis.parser.VersionSet;

/**
 * The three-way merge of ltdiff on the command line, in the shape that
 * git mergetool calls:
 *
 * <pre>
 *   lamerge [--language=name] [--path=name] [--marker-size=n]
 *           [-L local-label [-L base-label [-L remote-label]]]
 *           base local remote [merged]
 * </pre>
 *
 * It merges the changes from base to local with those from base to
 * remote, by MergeEngine, and writes the result to merged, or else to
 * standard output.  The result is written as UTF-8, as the sources are
 * read.  A place where the changes conflict holds both, and the base
 * between them, within the markers of git's diff3 style, --marker-size
 * characters long, 7 by default.  The labels after the markers are those
 * of -L, in the order of git merge-file, or else the names of the files
 * as they were given.  The exit status is 0 for a merge without
 * conflicts, 1 for one with conflicts, and 2 when there is no merge;
 * then merged is left as it was.
 *
 * Without --language, the language comes from the name of --path, which
 * a git merge driver gets as %P, or else from the name of merged, which
 * git mergetool gives as the real name of the file, or else from those
 * of the three inputs, as Language.nameFor finds it.
 */
public final class LanguageAwareMerge
{
  /** The languages that --language takes. */
  private static final List<String> LANGUAGES =
    List.of("java", "c", "scheme", "meson", "word", "byte");

  private LanguageAwareMerge() {}

  public static void main(String[] args)
  {
    System.exit(run(args));
  }

  /** Merges as main does, and returns the exit status. */
  static int run(String[] args)
  {
    String language = null;
    File path = null;
    int marker_size = 7;
    List<String> labels = new ArrayList<String>();
    int next = 0;
    while ((next < args.length) && args[next].startsWith("-"))
      {
        String option = args[next++];
        if (option.equals("--")) break;
        else if (option.startsWith("--language="))
          {
            language = option.substring("--language=".length())
              .toLowerCase(Locale.ROOT);
            if (!LANGUAGES.contains(language))
              return usage("unknown language: " + language);
          }
        else if (option.startsWith("--path="))
          path = new File(option.substring("--path=".length()));
        else if (option.startsWith("--marker-size="))
          {
            String size = option.substring("--marker-size=".length());
            try
              {
                marker_size = Integer.parseInt(size);
              }
            catch (NumberFormatException not_a_number)
              {
                marker_size = 0;
              }
            if (marker_size < 1)
              return usage("bad marker size: " + size);
          }
        else if (option.equals("-L"))
          {
            if (next == args.length) return usage("-L without a label");
            else if (labels.size() == 3) return usage("more than three -L");
            labels.add(args[next++]);
          }
        else return usage("unknown option: " + option);
      }

    int count = args.length - next;
    if ((count != 3) && (count != 4)) return usage(null);
    File base = new File(args[next]);
    File local = new File(args[next + 1]);
    File remote = new File(args[next + 2]);
    File merged = (count == 4) ? new File(args[next + 3]) : null;
    for (File input : new File[] { base, local, remote })
      if (!input.isFile())
        {
          System.err.println("lamerge: no such file: " + input);
          return 2;
        }
    if (language != null);
    else if (path != null) language = Language.nameFor(path);
    else if (merged != null) language = Language.nameFor(merged);
    else language = Language.nameFor(base, local, remote);
    String[] names = { local.getPath(), base.getPath(), remote.getPath() };
    for (int i = 0; i < labels.size(); i++) names[i] = labels.get(i);

    try
      {
        Merge merge = merge(language, base, local, remote);
        merge.setLabels(names[0], names[1], names[2]);
        merge.setMarkerSize(marker_size);
        int conflicts = conflicts(merge);
        if (merged == null) print(merge, System.out);
        else write(merge, merged.toPath());
        if (conflicts > 0)
          System.err.println("lamerge: " + conflicts +
                             (conflicts == 1 ? " conflict" : " conflicts") +
                             " in " + (path != null ? path :
                                       merged != null ? merged : local));
        return (conflicts > 0) ? 1 : 0;
      }
    catch (IOException failed)
      {
        System.err.println("lamerge: " + failed.getMessage());
        return 2;
      }
    catch (RuntimeException failed)
      {
        failed.printStackTrace(System.err);
        return 2;
      }
  }

  /** The merge of local and remote, two variants of base. */
  private static Merge merge(String language,
                             File base, File local, File remote)
    throws IOException
  {
    VersionSet base_set = new VersionSet();
    VersionSet local_set = new VersionSet();
    VersionSet remote_set = new VersionSet();
    base_set.addEntry(base, base);
    local_set.addEntry(base, local);
    remote_set.addEntry(base, remote);
    return MergeEngine.merge(language, base, base_set, local_set, remote_set);
  }

  /** How many conflicts merge has, of either kind. */
  private static int conflicts(Merge merge)
  {
    int count = 0;
    for (Merge.Block block = (Merge.Block)merge.getFirst();
         block != null;
         block = (Merge.Block)block.getNext())
      if (block.isConflictBlock() || block.isLeftDeleteConflictBlock() ||
          block.isRightDeleteConflictBlock())
        count++;
    return count;
  }

  private static void print(Merge merge, PrintStream stream)
    throws IOException
  {
    merge.print(stream);
    stream.flush();
    if (stream.checkError()) throw new IOException("cannot write the merge");
  }

  /**
   * Writes merge to a file beside target, and then moves it onto target,
   * so that target is either the old file or the whole merge.  The new
   * file keeps the permissions of target, such as whether it can be run.
   */
  private static void write(Merge merge, Path target) throws IOException
  {
    Path directory = target.toAbsolutePath().getParent();
    Path temporary = Files.createTempFile(directory, ".lamerge", ".tmp");
    try
      {
        try (PrintStream stream =
               new PrintStream(new FileOutputStream(temporary.toFile()),
                               false, StandardCharsets.UTF_8))
          {
            print(merge, stream);
          }
        if (Files.exists(target))
          {
            try
              {
                Files.setPosixFilePermissions
                  (temporary, Files.getPosixFilePermissions(target));
              }
            catch (UnsupportedOperationException not_posix) {}
          }
        Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING,
                   StandardCopyOption.ATOMIC_MOVE);
      }
    finally
      {
        Files.deleteIfExists(temporary);
      }
  }

  private static int usage(String problem)
  {
    if (problem != null) System.err.println("lamerge: " + problem);
    System.err.println("usage: lamerge [--language=name] [--path=name] " +
                       "[--marker-size=n]");
    System.err.println("               [-L local-label [-L base-label " +
                       "[-L remote-label]]]");
    System.err.println("               base local remote [merged]");
    System.err.println("  --language:    java, c, scheme, meson, word, or " +
                       "byte; by default from the names");
    System.err.println("  --path:        the name to take the language " +
                       "from, such as git's %P");
    System.err.println("  --marker-size: the length of the conflict " +
                       "markers, 7 by default");
    System.err.println("  -L:            the labels of the markers, by " +
                       "default the file names");
    return 2;
  }
}
