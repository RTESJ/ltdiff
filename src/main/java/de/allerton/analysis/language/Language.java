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
import java.util.HashMap;
import java.util.List;

import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.SyntaxError;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;

public abstract class Language
{
  static private HashMap<String, Language> languages;   // key: name
  // element: Language object
  static public String DEFAULT = "Word";

  static
  {
    languages = new HashMap<>();
    getLanguage(DEFAULT);
  }

  static public synchronized Language getLanguage(String name)
  {
    Language result = null;

    if (name == null || name.equals("")) name = DEFAULT;
    else name = capitalize(name);

    if ((result = languages.get(name)) == null)
      {
        String className = "de.allerton.analysis.language."+name;
        try
          {
            result = (Language)Class.forName(className).newInstance();
            languages.put(name, result);
          }
        catch (ClassNotFoundException e)
          {
            result = languages.get(DEFAULT);
          }
        catch (IllegalAccessException e)
          {
            result = languages.get(DEFAULT);
          }
        catch (InstantiationException e)
          {
            result = languages.get(DEFAULT);
          }
      }
    return result;
  }

  /**
   * The language that the names of files imply, the same for all of
   * them: java, c, scheme, or meson; null, for word, when they imply none
   * or not the same one.  A name need only end in that of a Meson file,
   * as the temporary files of git difftool do.
   */
  public static String nameFor(File... files)
  {
    String result = null;
    for (int i = 0; i < files.length; i++)
      {
        String name = nameFor(files[i].getName());
        if ((name == null) || ((i > 0) && !name.equals(result))) return null;
        result = name;
      }
    return result;
  }

  private static String nameFor(String file)
  {
    if (file.endsWith(".java")) return "java";
    else if (file.endsWith(".c") || file.endsWith(".h")) return "c";
    else if (file.endsWith(".scm")) return "scheme";
    else if (file.endsWith("meson.build") || file.endsWith("meson.options")
             || file.endsWith("meson_options.txt"))
      return "meson";
    else return null;
  }

  static private String capitalize(String text)
  {
    return (text.substring(0,1).toUpperCase() +
            text.substring(1).toLowerCase());
  }

  /////////////////////////////////////////////////////////////////////////
  // Here come the abstract methods: //////////////////////////////////////
  /////////////////////////////////////////////////////////////////////////

  /**
   * Whether renaming across files needs a summary of every file's symbol
   * table first (pass 1 of DifferencerEngine).
   */
  public abstract boolean isSummaryNeeded();

  /**
   * Whether renaming uses the references between files that
   * saveXReferences writes (pass 2 of DifferencerEngine).
   */
  public abstract boolean isXReferenceNeeded();

  public String getName()
  {
    String cl = this.getClass().getName();
    String name = cl.substring(cl.lastIndexOf(".") + 1);
    return name;
  }

  public ParserResult parse(File inputFile) throws IOException
  {
    return parse(inputFile, null);
  }

  /**
   * The tree and symbol table of inputFile, with the syntax errors found
   * in it; a result without tree if the parser gave up.
   */
  public final ParserResult parse(File inputFile, VersionSet versionSet)
    throws IOException
  {
    ParserResult result;
    List<SyntaxError> errors;
    SyntaxError.collect();
    try { result = parseFile(inputFile, versionSet); }
    finally { errors = SyntaxError.collected(); }
    if (result == null) result = new ParserResult();
    result.setErrors(errors);
    return result;
  }

  /**
   * The tree and symbol table of inputFile, or null if the parser gave
   * up; the lexers and parsers report their errors to SyntaxError.
   */
  protected abstract ParserResult parseFile(File inputFile,
                                            VersionSet versionSet)
    throws IOException;

  public abstract void saveXReferences(Difference diff,
                                       ParserResult base_parse,
                                       ParserResult variant_parse,
                                       File file);

  /**
   * The renamings from base_parse to variant_parse that diff shows, or
   * null if the language finds none; the work is counted in statistics.
   */
  public abstract Mapping findRenaming(Difference diff,
                                       ParserResult base_parse,
                                       ParserResult variant_parse,
                                       ArrayList<File> xRefs,
                                       RenamingStatistics statistics);

  public int compatibility(ArrayList<Atom> left_node_list,
                           ArrayList<Atom> right_node_list)
  {
    int left_compatibility = COMPATIBLE;
    int right_compatibility = COMPATIBLE;
    for (int index = 0, limit = left_node_list.size(); index < limit; index++)
      left_compatibility =
        Math.min(left_compatibility,
                 compatibility(left_node_list.get(index)));
    for (int index = 0, limit = right_node_list.size(); index < limit; index++)
      right_compatibility =
        Math.min(right_compatibility,
                 compatibility(right_node_list.get(index)));

    if ((left_compatibility == COMPATIBLE) ||
        (right_compatibility == COMPATIBLE))
      return COMPATIBLE;
    else
      return Math.min(left_compatibility, right_compatibility);
  }

  public static final int INCOMPATIBLE = 0;
  public static final int REFERENCE_COMPATIBLE = 1;
  public static final int NAME_COMPATIBLE = 2;
  public static final int SIGNATURE_COMPATIBLE = 3;
  public static final int COMPATIBLE = 4;

  public int compatibility(Atom atom) { return INCOMPATIBLE; }

  // This method should be the same for every language - but who knows...

  public void tokenize(ParserResult result)
  {
    if (result.getChunks() == null)
      result.setChunks(new ChunkList());
    if (result.getTree() != null)
      tokenize(result.getChunks(), (TokenAST)result.getTree(), null);
  }

  public void tokenize(TokenAST ast) { tokenize(new ChunkList(), ast, null); }

  private void tokenize(ChunkList chunks, TokenAST ast, TokenAST parent)
  {
    int depth = (parent != null ? parent.getDepth() + 1 : 0);
    for (; ast != null; ast = (TokenAST)ast.getNextSiblingOrComment())
      {
        ast.setDepth(depth);
        ast.setParent(parent);
        // A node the parser made, which a syntax error left without
        // children, is not a token of the source.
        if (ast.getFirstChildOrComment() == null)
          {
            if (ast.getPosition() >= 0) chunks.appendAtom(ast);
          }
        else
          tokenize(chunks, (TokenAST)ast.getFirstChildOrComment(), ast);
      }
  }
}
