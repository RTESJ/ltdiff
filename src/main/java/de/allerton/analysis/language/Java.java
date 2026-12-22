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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/language/Java.java.rca $
 * $Revision: 1.16 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:21 2009 $
 * $State: Released $
 */
package de.allerton.analysis.language;

import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_CLASS;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_COMMENT;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_METHOD;
import static de.allerton.analysis.parser.java.lexer.JavaLexer.INODE_STATEMENT;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;

import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.parser.java.JavaParser;
import de.allerton.analysis.parser.java.symtab.SymbolTable;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.renaming.java.Renaming;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.Difference;

public class Java extends Language
{
  public boolean isSummaryNeeded()    { return true; }
  public boolean isXReferenceNeeded() { return true; }

  protected ParserResult parseFile(File inputFile, VersionSet versionSet)
    throws IOException
  {
    ParserResult result = new ParserResult();
    SymbolTable table = new SymbolTable(inputFile, versionSet);
    try
      {
        FileInputStream fstream = new FileInputStream(inputFile);
        TokenAST ast = JavaParser.makeAST(fstream, table);
        fstream.close();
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
    Renaming java = new Renaming(diff, base_parse, variant_parse,
                                 new RenamingStatistics());
    java.calculateExternalReferences().save(file);
  }

  public Mapping findRenaming(Difference diff, ParserResult base_parse,
                              ParserResult variant_parse,
                              ArrayList<File> xRefs,
                              RenamingStatistics statistics)
  {
    Renaming java = new Renaming(diff, base_parse, variant_parse,
                                 statistics);
    Mapping mapping = java.find(xRefs);
    return mapping;
  }

  public int compatibility(Atom atom)
  {
    switch (atom.getType())
      {
      case INODE_CLASS:
      case INODE_METHOD:        return SIGNATURE_COMPATIBLE;
      case INODE_STATEMENT:     return REFERENCE_COMPATIBLE;
      case INODE_COMMENT:       return COMPATIBLE;
      default:                  return INCOMPATIBLE;
      }
  }
}
