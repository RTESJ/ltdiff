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

package de.allerton.analysis.difference;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import de.allerton.analysis.language.Language;
import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.SymbolTable;
import de.allerton.analysis.parser.SyntaxError;
import de.allerton.analysis.parser.VersionEntry;
import de.allerton.analysis.parser.VersionSet;
import de.allerton.analysis.renaming.Mapping;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;
import de.allerton.analysis.suffix.Tree;

/** Computes the difference between base and variant versions of files. */
public class DifferencerEngine
{
  private VersionSet _base_set;
  private VersionSet _variant_set;
  private Language _language;
  private boolean _is_initialized = false;
  private ArrayList<File> _externalRefs = new ArrayList<>();
  private boolean _do_renaming;
  private final RenamingStatistics _statistics = new RenamingStatistics();

  /**
   *  Constructor
   */
  public DifferencerEngine() { this(false); }

  public DifferencerEngine(boolean do_renaming)
  {
    _do_renaming = do_renaming;
  }

  public synchronized void initialize(String language,
                                      VersionSet base_set,
                                      VersionSet variant_set)
    throws IOException
  {
    _language = Language.getLanguage(language);
    _base_set = base_set;
    _variant_set = variant_set;
    // System.err.println("initialize");

    if (_do_renaming && (_base_set.size() > 1))
      {
        if (_language.isSummaryNeeded())
          {
            System.err.println("pass1");
            pass1(_base_set);
            pass1(_variant_set);
          }
        if (_language.isXReferenceNeeded())
          {
            System.err.println("pass2");
            pass2();
          }
      }

    _is_initialized = true;
  }

  private synchronized boolean isInitialized()
  {
    return _is_initialized;
  }

  private void pass1(VersionSet set) throws IOException
  {
    for (VersionEntry file : set)
      {
        long begin = System.currentTimeMillis();

        ParserResult result = _language.parse(file.getAlias(), set);
        SymbolTable table = result.getTable();
        if (table != null) table.saveSummary();
        long time = System.currentTimeMillis() - begin;

        _language.tokenize(result);
        Atom[] atoms = result.getChunks().getAtoms();
        int lines = (atoms.length == 0) ? 0 : atoms[atoms.length - 1].getLine() + 1;
        System.err.println(lines + " " + time);
      }
    System.err.println();
  }

  private void pass2() throws IOException
  {
    for (VersionEntry entry : _base_set)
      {
        File file = entry.getName();
        File baseFile = _base_set.getEntry(file).getAlias();
        File variantFile = _variant_set.getEntry(file).getAlias();
        long t0 = System.currentTimeMillis();

        ParserResult baseParse = _language.parse(baseFile, _base_set);
        SymbolTable table = baseParse.getTable();
        if (table != null) table.resolve();
        _language.tokenize(baseParse);
        long t1 = System.currentTimeMillis();

        ParserResult variantParse = _language.parse(variantFile, _variant_set);
        table = variantParse.getTable();
        if (table != null) table.resolve();
        _language.tokenize(variantParse);
        long t2 = System.currentTimeMillis();

        Tree tree = new Tree(baseParse.getChunks());
        long t3 = System.currentTimeMillis();

        Difference difference = tree.difference(variantParse.getChunks());
        File externalRef = File.createTempFile(baseFile.getName() + "." +
                                               variantFile.getName(),
                                               ".ext");
        externalRef.deleteOnExit();
        _language.saveXReferences(difference, baseParse, variantParse,
                                  externalRef);
        _externalRefs.add(externalRef);
        long t4 = System.currentTimeMillis();

        Atom[] base_atoms = baseParse.getChunks().getAtoms();
        System.err.println("Pass 2 " + base_atoms.length +
                           " p1 " + (t1 - t0) +
                           " p2 " + (t2 - t1) +
                           " st " + (t3 - t2) +
                           " d " + (t4 - t3));
      }
  }

  /** The counts of the work of this engine's renamings. */
  public RenamingStatistics getStatistics() { return _statistics; }

  /** The syntax errors of the base of the last difference(File). */
  public List<SyntaxError> getBaseErrors() { return _base_errors; }

  /** The syntax errors of the variant of the last difference(File). */
  public List<SyntaxError> getVariantErrors() { return _variant_errors; }

  private List<SyntaxError> _base_errors = new ArrayList<>();
  private List<SyntaxError> _variant_errors = new ArrayList<>();

  /**
   * The difference between the base and the variant of file, after which
   * getBaseErrors() and getVariantErrors() give their syntax errors.
   */
  public Difference difference(File file) throws IOException
  {
    for (; !isInitialized();) Thread.yield();

    long t0 = System.currentTimeMillis();
    ParserResult base_parse =
      _language.parse(_base_set.getEntry(file).getAlias(), _base_set);
    _language.tokenize(base_parse);
    SymbolTable table = base_parse.getTable();
    if (table != null) table.resolve();
    ChunkList base_chunks = base_parse.getChunks();
    long t1 = System.currentTimeMillis();

    ParserResult variant_parse =
      _language.parse(_variant_set.getEntry(file).getAlias(), _variant_set);
    _language.tokenize(variant_parse);
    table = variant_parse.getTable();
    if (table != null) table.resolve();
    ChunkList variant_chunks = variant_parse.getChunks();
    long t2 = System.currentTimeMillis();
    _base_errors = base_parse.getErrors();
    _variant_errors = variant_parse.getErrors();

    Tree tree = new Tree(base_chunks);
    long t3 = System.currentTimeMillis();

    Difference difference = tree.difference(variant_chunks);
    long t4 = System.currentTimeMillis();

    if (_do_renaming)
      {
        Mapping map = _language.findRenaming(difference,
                                             base_parse, variant_parse,
                                             _externalRefs, _statistics);
        if (map != null) map.insertRenamed(difference);
      }
    long t5 = System.currentTimeMillis();

    Atom[] base_atoms = base_parse.getChunks().getAtoms();
    Atom[] variant_atoms = variant_parse.getChunks().getAtoms();
    if (_do_renaming)
      System.err.println("Timing " + file.getName() + "\t" +
                         ((base_atoms.length + variant_atoms.length) / 2) +
                         " p1 " + (t1 - t0) +
                         " p2 " + (t2 - t1) +
                         " st " + (t3 - t2) +
                         " d "  + (t4 - t3) +
                         " r "  + (t5 - t4));
    return difference;
  }

  /**
   *
   */
  public static Difference difference(String language_name,
                                      VersionEntry base, VersionEntry variant)
    throws IOException
  {
    long begin = System.currentTimeMillis();
    Language language = Language.getLanguage(language_name);

    ParserResult base_parse = language.parse(base.getAlias());
    language.tokenize(base_parse);
    ChunkList base_chunks = base_parse.getChunks();

    ParserResult variant_parse = language.parse(variant.getAlias());
    language.tokenize(variant_parse);
    ChunkList variant_chunks = variant_parse.getChunks();

    Tree tree = new Tree(base_chunks);
    Difference difference = tree.difference(variant_chunks);

    long time = System.currentTimeMillis() - begin;
    Atom[] base_atoms = base_chunks.getAtoms();
    Atom[] variant_atoms = variant_chunks.getAtoms();
    System.err.println("Timing " + (base_atoms.length + variant_atoms.length) +
                       " " + time);

    return difference;
  }

  public static void main(String[] args) throws IOException
  {
    System.err.println("Language: " + args[0]);
    String language = args[0];
    System.err.println("Building VersionSets");
    VersionSet base_set = new VersionSet();
    VersionSet variant_set = new VersionSet();
    for (int i = 1; i < args.length; i += 3)
      {
        File name = new File(args[i]);
        File base = new File(args[i + 1]);
        File variant = new File(args[i + 2]);
        base_set.addEntry(name, base);
        variant_set.addEntry(name, variant);
      }

    System.err.println("Los gehts...");
    DifferencerEngine engine = new DifferencerEngine(true);
    engine.initialize(language, base_set, variant_set);

    System.err.println("pass3");
    for (VersionEntry file : base_set)
      engine.difference(file.getName());
    RenamingStatistics statistics = engine.getStatistics();
    System.err.println("Definitions: " + statistics.getDefinitions());
    System.err.println("Facts: " + statistics.getComparisons());
  }
}
