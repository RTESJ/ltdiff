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
import java.util.ArrayList;

import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.parser.scheme.SchemeParser;
import de.allerton.analysis.parser.scheme.symtab.SymbolTable;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.renaming.scheme.Renaming;
import de.allerton.analysis.suffix.Difference;

public class Scheme extends Language
{
  // The Scheme symbol table resolves names within a file only: it records
  // no external definitions, and nothing reads its summaries.
  public boolean isSummaryNeeded()    { return false; }
  public boolean isXReferenceNeeded() { return false; }

  protected ParserResult parseFile(File inputFile, VersionSet versionSet)
    throws IOException
  {
    ParserResult result = new ParserResult();
    SymbolTable table = new SymbolTable(inputFile, versionSet);
    try
      {
        TokenAST ast =
          SchemeParser.makeAST(new FileInputStream(inputFile), table);
        result.setTree(ast);
        result.setTable(table);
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
    // never called: there are no external references (isXReferenceNeeded)
  }

  public Mapping findRenaming(Difference diff, ParserResult base_parse,
                              ParserResult variant_parse,
                              ArrayList<File> xRefs,
                              RenamingStatistics statistics)
  {
    Renaming scheme = new Renaming(diff, base_parse, variant_parse,
                                   statistics);
    return scheme.find(xRefs);
  }
}
