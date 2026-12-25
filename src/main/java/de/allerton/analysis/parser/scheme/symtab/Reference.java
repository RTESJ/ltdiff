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

package de.allerton.analysis.parser.scheme.symtab;

import de.allerton.analysis.parser.Definition;
import de.allerton.analysis.suffix.Atom;

/** A Reference is used to wrap a Atom object. */
public class Reference
  implements de.allerton.analysis.parser.Reference, java.io.Serializable
{
  /** The parsed Atom is the data of an Reference object */
  private Atom atom;
  private String text;

    /** */
  private boolean _is_pure_reference;

  /** After resolving this will point to the definition (when found) */
  private Variable def;

  Reference(Atom atom)
  {
    this();
    this.atom = atom;
    text = atom.getText();
  }

  private Reference()
  {
    atom = null;
    text = null;
    def = null;
    _is_pure_reference = false;
  }

  public de.allerton.analysis.parser.Scope getScope()
  {
    return def.getScope();
  }

  // access functions
  /** Sets the definition referenced by this object */
  public void setDefinition(de.allerton.analysis.parser.Definition def) {
    this.def = (Variable)def;
  }
  /** Returns the definition referenced by this object */
  public Definition getDefinition() { return def; }

  /** Returns the Token's text */
  public String getName() { return text; }

  /** Returns the Atom that is wraped in this Reference */
  public Atom getAtom() { return atom; }

  public boolean isPureReference() { return _is_pure_reference; }
  public void setPureReference(boolean value) { _is_pure_reference = value; }

  /** Returns the Token name and information of the Tokens position as
   ** String */
  public String toString()
  {
    return getName()+"("+(atom.getLine()+1)+","+atom.getColumn()+")";
  }
}
