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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/language/Scheme.java.rca $
 * $Revision: 1.13 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */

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



