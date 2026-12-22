package de.allerton.analysis.language;

import java.io.*;
import java.util.ArrayList;

import de.allerton.analysis.*;
import de.allerton.analysis.parser.*;
import de.allerton.analysis.parser.c.CLexer;
import de.allerton.analysis.parser.c.CTokenParser;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.Difference;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.TokenRenaming;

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
                              ArrayList<File> xRefs)
  {
    return TokenRenaming.find(diff, base_parse, variant_parse,
                              (Atom atom) -> atom.getType() == CLexer.IDENT,
                              getName());
  }
}
