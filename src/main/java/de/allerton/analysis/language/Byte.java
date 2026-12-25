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
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.parser.bytes.ByteToken;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;

public class Byte extends Language
{
  public boolean isSummaryNeeded()    { return false; }
  public boolean isXReferenceNeeded() { return false; }

  protected ParserResult parseFile(File inputFile, VersionSet versionSet)
    throws IOException
  {
    FileInputStream in = new FileInputStream(inputFile);
    ParserResult result = new ParserResult();
    ChunkList list = new ChunkList();
    for (int index = 0, column = 0, line = 0, current = in.read();
         current >= 0;
         index++, column++, current = in.read())
      {
        String text = String.valueOf((char)current);
        ByteToken content = new ByteToken(text);
        content.setPosition(index);
        content.setColumn(column);
        content.setLine(line);
        list.appendAtom(content);
        if ((char)current == '\n') { column = -1; line++; }
      }
    result.setChunks(list);
    return result;
  }

  public void tokenize(ParserResult result) {}

  public void saveXReferences(Difference diff, ParserResult base_parse,
                              ParserResult variant_parse, File file)
  {}

  public Mapping findRenaming(Difference diff, ParserResult base_parse,
                              ParserResult variant_parse,
                              ArrayList<File> xRefs,
                              RenamingStatistics statistics)
  {
    return null;
  }
}
