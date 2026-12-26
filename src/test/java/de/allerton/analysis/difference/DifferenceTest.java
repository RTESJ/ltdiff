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

package de.allerton.analysis.difference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;

/**
 * The difference of two versions of a Java file, on the resources of
 * this package: Shapes, a class whose variants insert a method or move
 * one; Braces, whose variant only adds braces, in the GNU style; Header,
 * whose variant replaces a comment of RCS keywords after the package by
 * a license before it; and SymbolTable, a class of ltdiff before and
 * after a reformatting that did all of these.
 */
class DifferenceTest
{
  @TempDir
  Path directory;

  /** A block of the difference: what it is, and where its tokens are. */
  private record Block(String kind, int start, int end, int base_start)
  {
    int length() { return end - start; }
  }

  /** The blocks of a difference, with the tokens of both versions. */
  private record Diff(List<Block> blocks, ChunkList.Chunk[] base,
                      ChunkList.Chunk[] variant)
  {
    List<Block> kind(String kind)
    {
      return blocks.stream().filter(b -> b.kind().equals(kind)).toList();
    }

    /** The text of the variant tokens of the blocks of kind. */
    String variantText(String kind)
    {
      List<String> result = new ArrayList<String>();
      for (Block block : kind(kind))
        {
          for (int i = block.start(); i < block.end(); i++)
            {
              result.add(variant[i].getText());
            }
        }
      return String.join(" ", result);
    }

    /**
     * The indices of the base tokens that no up block keeps in place:
     * those deleted, or moved elsewhere by a copy.
     */
    List<Integer> deleted()
    {
      boolean[] kept = new boolean[base.length];
      for (Block block : kind("up"))
        {
          for (int i = 0; i < block.length(); i++)
            {
              kept[block.base_start() + i] = true;
            }
        }
      List<Integer> result = new ArrayList<Integer>();
      for (int i = 0; i < base.length; i++)
        {
          if (!kept[i]) { result.add(i); }
        }
      return result;
    }

    /** The text of the base tokens that no up block keeps in place. */
    String deletedText()
    {
      List<String> result = new ArrayList<String>();
      for (int i : deleted())
        {
          result.add(base[i].getText());
        }
      return String.join(" ", result);
    }

    /** The line of the variant token index, counted from 1. */
    int variantLine(int index) { return variant[index].getLine() + 1; }

    /** The line of the base token index, counted from 1. */
    int baseLine(int index) { return base[index].getLine() + 1; }

    /** Whether up blocks keep all tokens of the variant's line in place. */
    boolean keepsLine(int line)
    {
      for (int i = 0; i < variant.length; i++)
        {
          if ((variantLine(i) == line) && !inUpBlock(i)) { return false; }
        }
      return true;
    }

    private boolean inUpBlock(int index)
    {
      for (Block block : kind("up"))
        {
          if ((block.start() <= index) && (index < block.end()))
            {
              return true;
            }
        }
      return false;
    }

    /** Checks that all deleted base tokens lie in lines first to last. */
    void assertDeletedWithin(int first, int last)
    {
      for (int i : deleted())
        {
          assertTrue((first <= baseLine(i)) && (baseLine(i) <= last),
                     "deleted " + base[i].getText() + " in line " +
                     baseLine(i));
        }
    }
  }

  /** Copies the resource name into the directory under, as file. */
  private File copy(String name, String under, String file)
    throws IOException
  {
    Path path = directory.resolve(under);
    Files.createDirectories(path);
    path = path.resolve(file);
    try (InputStream stream =
           DifferenceTest.class.getResourceAsStream(name))
      {
        if (stream == null)
          {
            throw new IOException("no resource " + name);
          }
        Files.copy(stream, path);
      }
    return path.toFile();
  }

  /**
   * The difference from the resource base to the resource variant, both
   * taken as the Java file file, without the detection of renamings.
   */
  private Diff difference(String base, String variant, String file)
    throws IOException
  {
    return difference(base, variant, file, false);
  }

  /**
   * The difference as difference gives it, but where the versions may
   * have syntax errors when errors says so.  Each difference must be
   * consistent: its up blocks follow each other in both versions, so
   * that no two match the same token.
   */
  private Diff difference(String base, String variant, String file,
                          boolean errors)
    throws IOException
  {
    File name = new File(file);
    VersionSet base_set = new VersionSet();
    VersionSet variant_set = new VersionSet();
    base_set.addEntry(name, copy(base, "base", file));
    variant_set.addEntry(name, copy(variant, "variant", file));
    DifferencerEngine engine = new DifferencerEngine(false);
    engine.initialize("java", base_set, variant_set);
    Difference difference = engine.difference(name);
    if (!errors)
      {
        assertEquals(List.of(), engine.getBaseErrors());
        assertEquals(List.of(), engine.getVariantErrors());
      }
    assertConsistent(difference);

    List<Block> blocks = new ArrayList<Block>();
    for (Difference.Block block = (Difference.Block)difference.getFirst();
         block != null;
         block = (Difference.Block)block.getNext())
      {
        String kind = block.isUpBlock() ? "up" :
          block.isCopyBlock() ? "copy" :
          block.isInsertBlock() ? "insert" : block.getClass().getSimpleName();
        int base_start = (block instanceof Difference.MatchBlock) ?
          ((Difference.MatchBlock)block).getMatchStartIndex() : -1;
        blocks.add(new Block(kind, block.getStartIndex(), block.getEndIndex(),
                             base_start));
      }
    return new Diff(blocks, difference.getBaseChunks(),
                    difference.getVariantChunks());
  }

  /**
   * Checks that the blocks of difference cover the variant in order, and
   * that each up block begins in the base where the one before it ends,
   * or after that.
   */
  private static void assertConsistent(Difference difference)
  {
    int variant_end = 0, base_end = 0;
    for (Difference.Block block = (Difference.Block)difference.getFirst();
         block != null;
         block = (Difference.Block)block.getNext())
      {
        assertEquals(variant_end, block.getStartIndex(),
                     "a gap or an overlap in the variant before " + block);
        variant_end = block.getEndIndex();
        if (block.isUpBlock())
          {
            Difference.MatchBlock match = (Difference.MatchBlock)block;
            assertTrue(match.getMatchStartIndex() >= base_end,
                       "up block " + block + " matches base " +
                       match.getMatchStartIndex() +
                       ", which the up block before matched up to " +
                       base_end);
            base_end = match.getMatchEndIndex();
          }
      }
    assertEquals(difference.getVariantChunks().length, variant_end,
                 "the blocks do not reach the end of the variant");
  }

  @Test
  void anUnchangedFileIsOneUpBlock() throws IOException
  {
    Diff diff = difference("Shapes.java", "Shapes.java", "Shapes.java");
    assertEquals(1, diff.blocks().size(), diff.blocks().toString());
    assertEquals("up", diff.blocks().get(0).kind());
    assertEquals(diff.variant().length, diff.blocks().get(0).length());
    assertEquals("", diff.deletedText());
  }

  @Test
  void anInsertedMethodIsOneInsertion() throws IOException
  {
    Diff diff = difference("Shapes.java", "Shapes_inserted.java",
                           "Shapes.java");
    assertEquals(1, diff.kind("insert").size(), diff.blocks().toString());
    assertEquals("public int diagonalSquared ( ) "
                 + "{ return width * width + height * height ; }",
                 diff.variantText("insert"));
    assertEquals(List.of(), diff.kind("copy"));
    assertEquals("", diff.deletedText());
  }

  @Test
  void aDeletedMethodIsOneDeletion() throws IOException
  {
    Diff diff = difference("Shapes_inserted.java", "Shapes.java",
                           "Shapes.java");
    assertEquals(List.of(), diff.kind("insert"));
    assertEquals(List.of(), diff.kind("copy"));
    assertEquals("public int diagonalSquared ( ) "
                 + "{ return width * width + height * height ; }",
                 diff.deletedText());
  }

  /**
   * Moving area from the first method to the last broke it into pieces:
   * anchorEnds matched the common end, height ; } }, directly, although
   * it ends area in the variant but isSquare in the base, and the bracket
   * rule then unmatched the braces of both methods.
   */
  @Test
  void aMovedMethodIsACopy() throws IOException
  {
    Diff diff = difference("Shapes.java", "Shapes_moved.java", "Shapes.java");
    assertEquals(List.of(), diff.kind("insert"), diff.blocks().toString());
    assertEquals(1, diff.kind("copy").size(), diff.blocks().toString());
    assertEquals("public int area ( ) { return width * height ; }",
                 diff.variantText("copy"));
    assertEquals("public int area ( ) { return width * height ; }",
                 diff.deletedText());
  }

  /**
   * Adding braces before a block made the added brace of the for loop
   * match the old brace of the if, and the block between them showed as
   * deleted and inserted, as the greedy plane had matched it to the same
   * text in count.
   */
  @Test
  void addedBracesAreTheOnlyChange() throws IOException
  {
    Diff diff = difference("Braces.java", "Braces_gnu.java", "Braces.java");
    assertEquals("", diff.variantText("insert").replaceAll("[{} ]", ""),
                 diff.blocks().toString());
    assertEquals(List.of(), diff.kind("copy"));
    assertEquals("", diff.deletedText());
  }

  /**
   * The single dots, commas, and words that the license shares with the
   * RCS keywords outweighed the package statement, which showed as moved.
   */
  @Test
  void aNewLicenseDoesNotMoveThePackage() throws IOException
  {
    Diff diff = difference("Header.java", "Header_license.java",
                           "Header.java");
    assertTrue(diff.keepsLine(21), diff.blocks().toString());
    diff.assertDeletedWithin(2, 9);
  }

  /**
   * The reformatting of SymbolTable in ltdiff's history: it replaced the
   * RCS keywords after the package by a license in its first 21 lines, and
   * added braces.  It also turned two chains of ifs into chains of else
   * ifs and added // to three lines of comments.
   */
  @Test
  void theReformattedSymbolTableChangesOnlyWhatChanged() throws IOException
  {
    Diff diff = difference("SymbolTable.java", "SymbolTable_reformatted.java",
                           "SymbolTable.java");
    Set<String> changes = Set.of("{", "}", "else", "//");
    for (Block block : diff.kind("insert"))
      {
        for (int i = block.start(); i < block.end(); i++)
          {
            String token = diff.variant()[i].getText();
            assertTrue((diff.variantLine(i) <= 21) || changes.contains(token),
                       "inserted " + token + " in line " + diff.variantLine(i));
          }
      }
    for (Block block : diff.kind("copy"))
      {
        assertTrue(diff.variantLine(block.start()) <= 21,
                   "copy in line " + diff.variantLine(block.start()));
      }
    diff.assertDeletedWithin(2, 9);
    assertTrue(diff.keepsLine(23), "the package statement moved");
  }

  /**
   * In the local side of an OSGi merge, the up block after an inserted
   * else-if was extended back past a single-token match into the else
   * that the long block before it already matched, as only the variant
   * had a gap there.  The consistency check of difference catches that.
   */
  @Test
  void anExtensionDoesNotMatchABaseTokenTwice() throws IOException
  {
    Diff diff = difference("/osgi/bdd9ce24d5_XmlDoclet/base.java",
                           "/osgi/bdd9ce24d5_XmlDoclet/local.java",
                           "XmlDoclet.java", true);
    assertTrue(diff.kind("up").size() > 1, diff.blocks().toString());
  }
}
