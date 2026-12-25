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

package de.allerton.analysis.language;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.parser.meson.MesonLexer;
import de.allerton.analysis.parser.meson.MesonParser;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.renaming.TokenRenaming;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.Difference;

/**
 * Meson build files: meson.build, meson.options and meson_options.txt.
 * The parser nests the blocks of if and foreach, so the keywords that open
 * and close one are matched as brackets are.  Without a symbol table,
 * renamings are found from the difference itself, by TokenRenaming.
 */
public class Meson extends Language
{
  public boolean isSummaryNeeded()    { return false; }
  public boolean isXReferenceNeeded() { return false; }

  protected ParserResult parseFile(File inputFile, VersionSet versionSet)
    throws IOException
  {
    ParserResult result = new ParserResult();
    try (InputStream input = new FileInputStream(inputFile))
      {
        result.setTree(MesonParser.makeAST(input, null));
        return result;
      }
    catch (org.antlr.runtime.RecognitionException e)
      {
        System.err.println("Parser Exception: " + e);
        return null;
      }
  }

  public void saveXReferences(Difference diff, ParserResult base_parse,
                              ParserResult variant_parse, File file)
  {
    // null
  }

  public Mapping findRenaming(Difference diff, ParserResult base_parse,
                              ParserResult variant_parse,
                              ArrayList<File> xRefs,
                              RenamingStatistics statistics)
  {
    return TokenRenaming.find(diff, base_parse, variant_parse,
                              (Atom atom) -> atom.getType() == MesonLexer.IDENT,
                              getName());
  }
}
