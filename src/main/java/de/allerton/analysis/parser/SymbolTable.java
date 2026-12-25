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

package de.allerton.analysis.parser;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import de.allerton.analysis.suffix.Atom;

public abstract class SymbolTable
{
  private File file = null;
  private VersionSet versionSet;

  /** A list of all References is maintained. The key to this hashtable is
   ** the Atom. */
  private HashMap<Atom, Reference> references = new HashMap<>();

  /** (key: atom      element: Block) */
  private HashMap<Atom, Block> blocks = new HashMap<>();

  /** An additional data structure that collects all the definitions from the
   ** compilation unit. */
  private HashMap<Atom, Definition> definitions = new HashMap<>();
  // (key: atom,     element: Definition)
  private HashMap<String, Definition> table = new HashMap<>();
  // (key: signature, element: Definition)
  private ArrayList<Definition> externalDefs = new ArrayList<>();

  //////////////////////////////////////////////////////////////////////////
  // Access Routines ///////////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  // FILE
  /** Returns the file that is/was parsed (when set) */
  public File getFile() { return file; }

  /** Sets the file that will be parsed */
  public void setFile(File file)
  {
    this.file = (file.isAbsolute() ?
                 file : new File(file.getAbsolutePath()));
  }

  // VERSIONSET
  public VersionSet getVersionSet() { return versionSet; }
  public void setVersionSet(VersionSet v) { versionSet = v; }

  // BLOCKS
  public Block findBlock(Atom atom)
  {
    return (atom != null ? blocks.get(atom) : null);
  }

  public void saveBlock(Block block)
  {
    blocks.put(block.getAtom(), block);
  }

  public Collection<Block> blocks() { return blocks.values(); }

  // SIGNATURE
  public Definition findSignature(String sig)
  {
    return table.get(sig);
  }

  public void saveSignature(String signature, Definition def)
  {
    if (table.put(signature, def) != null)
      System.err.println(" Error in getSignature(). " +
                         "Two equal signatures found: " + signature +
                         "\nObject: " + def);
  }

  // DEFINITIONS
  public Definition findDefinition(Atom atom)
  {
    return (atom != null ? definitions.get(atom) : null);
  }

  public void saveDefinition(Atom atom, Definition def)
  {
    definitions.put(atom, def);
  }

  public HashMap<Atom, Definition> getDefinitions()
  {
    return definitions;
  }

  // EXTERNAL DEFINITIONS
  public ArrayList<Definition> getExternalDefinitions()
  {
    return externalDefs;
  }

  public void saveExternalDefinition(Definition def)
  {
    if (externalDefs.contains(def)) return;
    externalDefs.add(def);
  }

  //////////////////////////////////////////////////////////////////////////
  // Abstract Routines /////////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public abstract void resolve();

  public abstract void saveSummary();

  protected abstract Reference createReference(Atom atom);

  //////////////////////////////////////////////////////////////////////////
  // "Reference-Management" Routines ///////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  /** Returns the corresponding Reference to a Atom.
   ** It only creates a Reference if it does not already exist. */
  public Reference getRef(Atom atom)
  {
    Reference ref = references.get(atom);
    if (ref == null)
      {
        ref = createReference(atom);
        references.put(atom, ref);
      }
    return ref;
  }

  /** Checks if a Reference to a Atom exists and returns it
   **/
  public Reference lookupRef(Atom atom)
  {
    return (atom != null &&
            atom.getText() != null ? references.get(atom) : null);
  }

  /** Returns all References. */
  public Collection<Reference> references()
  {
    return references.values();
  }
}
