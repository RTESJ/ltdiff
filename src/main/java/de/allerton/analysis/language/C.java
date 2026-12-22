package de.allerton.analysis.language;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.parser.c.lexer.CLexer;
import de.allerton.analysis.parser.c.CTokenParser;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.renaming.TokenRenaming;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.Difference;

/**
 * C, and its header files.  A file is the list of its C tokens: nothing is
 * parsed, so the lines of the preprocessor need not be expanded.  Without
 * a symbol table, renamings are found from the difference itself, by
 * TokenRenaming.
 */
public class C extends Language
{
  public boolean isSummaryNeeded()    { return false; }
  public boolean isXReferenceNeeded() { return false; }

  protected ParserResult parseFile(File inputFile, VersionSet versionSet)
    throws IOException
  {
    ParserResult result = new ParserResult();
    try (InputStream input = new FileInputStream(inputFile))
      {
        result.setTree(CTokenParser.makeAST(input, null));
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
                              (Atom atom) -> atom.getType() == CLexer.IDENT,
                              getName());
  }
}
