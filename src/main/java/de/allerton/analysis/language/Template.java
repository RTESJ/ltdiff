///////////////////////////////////////////////////////
// This is a template file for including a new language
//
//                   DO NOT COMPILE!
///////////////////////////////////////////////////////
/************************************************************************
 *                                                                      *
 * This file is part of the de.allerton.ltdiff package.         *
 *                                                                      *
 * Any use without the author's permission is prohibited.               *
 *                                                                      *
 * Copyright James J. Hunt 1997--2009                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/
/**
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/language/Template.java.rca $
 * $Revision: 1.8 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */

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



