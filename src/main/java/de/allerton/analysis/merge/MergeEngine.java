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

package de.allerton.analysis.merge;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

import de.allerton.analysis.language.Language;
import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.SourceStream;
import de.allerton.analysis.parser.SymbolTable;
import de.allerton.analysis.parser.VersionEntry;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;
import de.allerton.analysis.suffix.Tree;

/*
 */
public class MergeEngine
{
  private
    static ParserResult parse(Language language, File alias, VersionSet set)
    throws IOException
  {
    ParserResult parse = language.parse(set.getEntry(alias).getAlias(), set);
    language.tokenize(parse);
    SymbolTable table = parse.getTable();
    if (table != null) table.resolve();
    return parse;
  }

  /** The text of file as the lexers read it. */
  private static String source(File file) throws IOException
  {
    try (InputStream in = new FileInputStream(file))
      {
        return SourceStream.read(in);
      }
  }
  /**
   *
   */
  public static Merge merge(String language_name, File alias, VersionSet base,
                            VersionSet variant_1, VersionSet variant_2)
    throws IOException
  {
    Language language = Language.getLanguage(language_name);
    long t0 = System.currentTimeMillis();

    ParserResult base_parse = parse(language, alias, base);
    ChunkList base_chunks = base_parse.getChunks();
    long t1 = System.currentTimeMillis();

    ParserResult variant_1_parse = parse(language, alias, variant_1);
    ChunkList variant_1_chunks = variant_1_parse.getChunks();
    long t2 = System.currentTimeMillis();

    ParserResult variant_2_parse = parse(language, alias, variant_2);
    ChunkList variant_2_chunks = variant_2_parse.getChunks();
    long t3 = System.currentTimeMillis();

    Tree tree = new Tree(base_chunks);
    long t4 = System.currentTimeMillis();

    Difference difference_1 = tree.difference(variant_1_chunks);
    long t5 = System.currentTimeMillis();

    Difference difference_2 = tree.difference(variant_2_chunks);
    long t6 = System.currentTimeMillis();

    RenamingStatistics statistics = new RenamingStatistics();
    ArrayList<File> references_1 = new ArrayList<>();
    Mapping map_1 = language.findRenaming(difference_1,
                                          base_parse, variant_1_parse,
                                          references_1, statistics);
    if (map_1 != null) map_1.insertRenamed(difference_1);
    long t7 = System.currentTimeMillis();

    ArrayList<File> references_2 = new ArrayList<>();
    Mapping map_2 = language.findRenaming(difference_2,
                                          base_parse, variant_2_parse,
                                          references_2, statistics);
    if (map_2 != null) map_2.insertRenamed(difference_2);
    long t8 = System.currentTimeMillis();

    if ((map_1 != null) && (map_2 != null))
      {
        map_1.insertRenamed(difference_2, map_2);
        map_2.insertRenamed(difference_1, map_1);
      }
    Merge merge = Merge.calculate(language,
                                  variant_1_parse.getTable(),
                                  variant_2_parse.getTable(),
                                  difference_1, difference_2);
    // So that the merge keeps the text between the tokens, where their
    // positions index their sources, as they do but for bytes.
    merge.setSources(source(base.getEntry(alias).getAlias()),
                     source(variant_1.getEntry(alias).getAlias()),
                     source(variant_2.getEntry(alias).getAlias()));
    long t9 = System.currentTimeMillis();

    Atom[] base_atoms = base_chunks.getAtoms();
    long end_time = System.currentTimeMillis();
    // -Dltdiff.timing=false leaves the timing out, as lamerge does.
    if (!"false".equals(System.getProperty("ltdiff.timing")))
      System.err.println("Timing " + base.getEntry(0).getName().getName() +
                         "\t" + base_atoms.length +
                         " p1 " + (t1 - t0) +
                         " p2 " + (t2 - t1) +
                         " p3 " + (t3 - t2) +
                         " st " + (t4 - t3) +
                         " d1 " + (t5 - t4) +
                         " d2 " + (t6 - t5) +
                         " r1 " + (t7 - t6) +
                         " r2 " + (t8 - t7) +
                         " m  " + (t9 - t8));
    return merge;
  }

  public static void main(String[] args) throws IOException
  {
    String language = args[0];
    VersionSet base_set = new VersionSet();
    VersionSet variant_1_set = new VersionSet();
    VersionSet variant_2_set = new VersionSet();
    int limit = args.length - 2;
    for (int i = 1; i < limit; i += 3)
      {
        File base = new File(args[i]);
        File variant_1 = new File(args[i + 1]);
        File variant_2 = new File(args[i + 2]);
        System.err.println(base + " - " + variant_1 + " - " + variant_2);
        base_set.addEntry(base, base);
        variant_1_set.addEntry(base, variant_1);
        variant_2_set.addEntry(base, variant_2);
      }

    for (VersionEntry entry : base_set)
      {
        File alias = entry.getAlias();
        Merge result = merge(language, alias, base_set,
                             variant_1_set, variant_2_set);
        result.setLabels(variant_1_set.getEntry(alias).getAlias().getPath(),
                         alias.getPath(),
                         variant_2_set.getEntry(alias).getAlias().getPath());
        result.print(System.out);
      }
  }
}
