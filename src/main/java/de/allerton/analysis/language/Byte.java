/************************************************************************
 *                                                                      *
 * This file is part of the de.allerton.analysis package.               *
 *                                                                      *
 * Any use without the author's permission is prohibited.               *
 *                                                                      *
 * Copyright James J. Hunt 1997--2009                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/
/**
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/language/Byte.java.rca $
 * $Revision: 1.9 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:21 2009 $
 * $State: Released $
 */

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



