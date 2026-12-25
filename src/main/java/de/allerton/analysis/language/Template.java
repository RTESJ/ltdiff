///////////////////////////////////////////////////////
// This is a template file for including a new language
//
//                   DO NOT COMPILE!
///////////////////////////////////////////////////////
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
import java.io.IOException;
import java.util.ArrayList;
import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.RenamingStatistics;

public class >>LanguageName<< extends Language
{
  public boolean isSummaryNeeded()    { return true/false; }
  public boolean isXReferenceNeeded() { return true/false; }

  protected ParserResult parseFile(File inputFile, VersionSet versionSet)
    throws IOException
  {
    // fill in
  }

  // overload this method, if necessary
  //      public void tokenize(ParserResult result)
  //  {
  //    // fill in
  //  }

  public void saveXReferences(Difference diff, ParserResult base_parse,
                              ParserResult variant_parse, File file)
  {
    // fill in
  }

  public Mapping findRenaming(Difference diff, ParserResult base_parse,
                              ParserResult variant_parse,
                              ArrayList<File> xRefs,
                              RenamingStatistics statistics)
  {
    // fill in
  }
}
