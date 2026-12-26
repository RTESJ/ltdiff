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
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The three-way merge of lamerge, on the variants in the resources of this
 * package: A, a class whose methods the variants add or change; E, a class
 * whose methods f and g they delete or change; and F, the same in C.  The
 * name of a variant says what it does to its base, such as E_no_f, which
 * deletes f, or E_f10, which makes f return 10.
 */
class LanguageAwareMergeTest
{
  @TempDir
  Path directory;

  /** The exit status and the merged file of a run of lamerge. */
  private record Result(int status, String text) {}

  /** Copies the resource name into the temporary directory as target. */
  private Path copy(String name, String target) throws IOException
  {
    Path path = directory.resolve(target);
    try (InputStream stream =
           LanguageAwareMergeTest.class.getResourceAsStream(name))
      {
        if (stream == null) throw new IOException("no resource " + name);
        Files.copy(stream, path);
      }
    return path;
  }

  /**
   * Merges the resources local and remote, two variants of base, into
   * merged, whose name gives the language unless the options say
   * otherwise.  The variants keep their names, and so label the markers.
   */
  private Result merge(String base, String local, String remote,
                       String merged, String... options)
    throws IOException
  {
    List<String> args = new ArrayList<String>(List.of(options));
    args.add(copy(base, "base-" + base).toString());
    args.add(copy(local, "local-" + local).toString());
    args.add(copy(remote, "remote-" + remote).toString());
    Path target = directory.resolve(merged);
    args.add(target.toString());
    int status = LanguageAwareMerge.run(args.toArray(new String[0]));
    String text = Files.exists(target) ?
      Files.readString(target, StandardCharsets.UTF_8) : null;
    return new Result(status, text);
  }

  /** Merges as merge does, with the names of the files as the labels. */
  private Result labelled(String base, String local, String remote)
    throws IOException
  {
    String extension = base.substring(base.lastIndexOf('.'));
    return merge(base, local, remote, "merged" + extension,
                 "-L", local, "-L", base, "-L", remote);
  }

  @Test
  void changesInDifferentPlacesMerge() throws IOException
  {
    Result result = labelled("A.java", "A_height.java", "A_width10.java");
    assertEquals(0, result.status());
    assertEquals("""
      class A
      {
        int width() { return 10; }

        int height() { return 2; }

        int length() { return 3; }
      }
      """, result.text());
  }

  /** Java keeps both methods that the variants add at the same place. */
  @Test
  void methodsAddedAtTheSamePlaceMerge() throws IOException
  {
    Result result =
      labelled("A.java", "A_height.java", "A_depth_length30.java");
    assertEquals(0, result.status());
    assertEquals(INSERTS, result.text());
  }

  private static final String INSERTS = """
    class A
    {
      int width() { return 1; }

      int height() { return 2; }

      int depth() { return 4; }

      int length() { return 30; }
    }
    """;

  /** A conflict is marked as in git's diff3 style, around its tokens. */
  @Test
  void differentChangesOfATokenConflict() throws IOException
  {
    Result result = labelled("A.java", "A_width2.java", "A_width3.java");
    assertEquals(1, result.status());
    assertEquals("""
      class A
      {
        int width() { return
      <<<<<<< A_width2.java
                             2
      ||||||| A.java
                             1
      =======
                             3
      >>>>>>> A_width3.java
                              ; }

        int length() { return 3; }
      }
      """, result.text());
  }

  /**
   * Where the local variant deletes f and the remote one changes it, the
   * local side of the conflict is empty.
   */
  @Test
  void deletingWhatTheOtherChangesConflicts() throws IOException
  {
    Result result = labelled("E.java", "E_no_f.java", "E_f10.java");
    assertEquals(1, result.status());
    assertEquals("""
      class E
      {
      <<<<<<< E_no_f.java
      ||||||| E.java
        int f() { return 1; }

      =======
        int f() { return 10; }

      >>>>>>> E_f10.java
        int g() { return 2; }
      }
      """, result.text());
  }

  /** The same, with the sides swapped. */
  @Test
  void changingWhatTheOtherDeletesConflicts() throws IOException
  {
    Result result = labelled("E.java", "E_f10.java", "E_no_f.java");
    assertEquals(1, result.status());
    assertEquals("""
      class E
      {
      <<<<<<< E_f10.java
        int f() { return 10; }

      ||||||| E.java
        int f() { return 1; }

      =======
      >>>>>>> E_no_f.java
        int g() { return 2; }
      }
      """, result.text());
  }

  /** The conflict stays when the deleting side also changes g. */
  @Test
  void deletingWhatTheOtherChangesConflictsBesideAChange()
    throws IOException
  {
    Result result = labelled("E.java", "E_no_f_g20.java", "E_f10.java");
    assertEquals(1, result.status());
    assertEquals("""
      class E
      {
      <<<<<<< E_no_f_g20.java
      ||||||| E.java
        int f() { return 1; }

      =======
        int f() { return 10; }

      >>>>>>> E_f10.java
        int g() { return 20; }
      }
      """, result.text());
  }

  /** The same in C, where a conflict begins and ends with its tokens. */
  @Test
  void deletingWhatTheOtherChangesConflictsInC() throws IOException
  {
    Result result = labelled("F.c", "F_no_f.c", "F_f10.c");
    assertEquals(1, result.status());
    assertEquals("""
      int
      <<<<<<< F_no_f.c
      ||||||| F.c
          f(void)
      {
        return 1;
      }

      int
      =======
          f(void)
      {
        return 10;
      }

      int
      >>>>>>> F_f10.c
          g(void)
      {
        return 2;
      }
      """, result.text());
  }

  private static final String NO_F = """
    class E
    {
      int g() { return 2; }
    }
    """;

  @Test
  void aDeletionOnOneSideMerges() throws IOException
  {
    Result result = labelled("E.java", "E_no_f.java", "E.java");
    assertEquals(0, result.status());
    assertEquals(NO_F, result.text());
  }

  @Test
  void theSameDeletionOnBothSidesMerges() throws IOException
  {
    Result result = labelled("E.java", "E_no_f.java", "E_no_f.java");
    assertEquals(0, result.status());
    assertEquals(NO_F, result.text());
  }

  /** Deletions that are apart are both taken. */
  @Test
  void separateDeletionsMerge() throws IOException
  {
    Result result = labelled("E.java", "E_no_f.java", "E_no_g.java");
    assertEquals(0, result.status());
    assertEquals("""
      class E
      {
      }
      """, result.text());
  }

  /** A deletion beside a change of the other side merges. */
  @Test
  void aDeletionBesideAChangeMerges() throws IOException
  {
    Result result = labelled("E.java", "E_no_g.java", "E_f10.java");
    assertEquals(0, result.status());
    assertEquals("""
      class E
      {
        int f() { return 10; }

      }
      """, result.text());
  }

  /**
   * Deletions that overlap without being equal conflict.  The difference
   * matches the f of E_no_g_f10 with parts of g, so in the base it keeps
   * "int f()" and deletes up to "int g()", which E_no_f keeps.  The empty
   * line before the last brace is that of E_no_g_f10, whose change of the
   * space between the two braces is kept.
   */
  @Test
  void overlappingDeletionsConflict() throws IOException
  {
    Result result = labelled("E.java", "E_no_g_f10.java", "E_no_f.java");
    assertEquals(1, result.status());
    assertEquals("""
      class E
      {
      <<<<<<< E_no_g_f10.java
        int f()
      ||||||| E.java
        int f() { return 1; }

        int g()
      =======
        int g()
      >>>>>>> E_no_f.java
                { return 10; }

      }
      """, result.text());
  }

  /** Without -L, the markers are labelled with the names of the files. */
  @Test
  void theMarkersNameTheFilesByDefault() throws IOException
  {
    Result result =
      merge("A.java", "A_width2.java", "A_width3.java", "merged.java");
    assertEquals(1, result.status());
    String local = directory.resolve("local-A_width2.java").toString();
    String base = directory.resolve("base-A.java").toString();
    String remote = directory.resolve("remote-A_width3.java").toString();
    assertTrue(result.text().contains("\n<<<<<<< " + local + "\n"));
    assertTrue(result.text().contains("\n||||||| " + base + "\n"));
    assertTrue(result.text().contains("\n>>>>>>> " + remote + "\n"));
  }

  @Test
  void theMarkersTakeTheirSize() throws IOException
  {
    Result result =
      merge("A.java", "A_width2.java", "A_width3.java", "merged.java",
            "--marker-size=10", "-L", "ours", "-L", "base", "-L", "theirs");
    assertEquals(1, result.status());
    assertTrue(result.text().contains("\n<<<<<<<<<< ours\n"));
    assertTrue(result.text().contains("\n|||||||||| base\n"));
    assertTrue(result.text().contains("\n==========\n"));
    assertTrue(result.text().contains("\n>>>>>>>>>> theirs\n"));
  }

  /**
   * Without a name that tells the language, the methods added at the same
   * place conflict, as words; --path, like git's %P, makes them Java.
   */
  @Test
  void thePathGivesTheLanguage() throws IOException
  {
    Result words =
      merge("A.java", "A_height.java", "A_depth_length30.java", "merged");
    assertEquals(1, words.status());
    Files.delete(directory.resolve("merged"));
    for (String name : List.of("base-A.java", "local-A_height.java",
                               "remote-A_depth_length30.java"))
      Files.delete(directory.resolve(name));
    Result java =
      merge("A.java", "A_height.java", "A_depth_length30.java", "merged",
            "--path=src/A.java");
    assertEquals(0, java.status());
    assertEquals(INSERTS, java.text());
  }

  /** Without a merge, the exit status is 2 and merged stays as it was. */
  @Test
  void aMissingInputLeavesTheMergedFile() throws IOException
  {
    Path merged = directory.resolve("merged.java");
    Files.writeString(merged, "unchanged\n");
    int status = LanguageAwareMerge.run(new String[] {
        copy("A.java", "A.java").toString(),
        directory.resolve("missing.java").toString(),
        copy("A_width10.java", "A_width10.java").toString(),
        merged.toString() });
    assertEquals(2, status);
    assertEquals("unchanged\n", Files.readString(merged));
  }

  @Test
  void badArgumentsFail()
  {
    assertEquals(2, LanguageAwareMerge.run(new String[] { "a", "b" }));
    assertEquals(2, LanguageAwareMerge.run(
      new String[] { "--unknown", "a", "b", "c" }));
    assertEquals(2, LanguageAwareMerge.run(
      new String[] { "--language=cobol", "a", "b", "c" }));
    assertEquals(2, LanguageAwareMerge.run(
      new String[] { "--marker-size=0", "a", "b", "c" }));
    assertEquals(2, LanguageAwareMerge.run(
      new String[] { "-L", "1", "-L", "2", "-L", "3", "-L", "4",
                     "a", "b", "c" }));
  }
}
