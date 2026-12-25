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

package de.allerton.analysis.parser.java.symtab;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import de.allerton.analysis.parser.Scope;

import de.allerton.analysis.suffix.Atom;

/** A Reference is used to wrap a Atom object.
 ** During parsing it is used to store unresolved references of labels or
 ** types. In order to store qualified type names it is possible to create
 ** a linked list of Reference objects.
 */
public class Reference
  implements de.allerton.analysis.parser.Reference, java.io.Serializable
{
  /** The parsed Token is the data of an Reference object */
  private /*transient*/ Atom atom;
  private String text;

  /** This field is used to report the dimension of an array from the parser
   ** to the symbolTable */
  private /*transient*/ int dims;

  /** ...used to link several References to greate a qualified scope. */
  private Reference nextScope;

  /** Does this Reference represent a reference to a label? */
  private boolean label;

  /** After resolving this will point to the definition (when found) */
  private /*transient*/ Definition def;

  /** */
  private boolean _is_pure_reference;

  /** The type arguments of a generic type, null for a wildcard without
   ** upper bound; or null for none. */
  private transient Reference[] typeArguments;

  private /*transient*/ SymbolTable table;

  public Reference(Atom atom, SymbolTable table)
  {
    this();
    this.atom = atom;
    this.table = table;
    text = atom.getText();
  }

  private Reference()
  {
    atom = null;
    text = null;
    nextScope = null;
    def = null;
    label = false;
    _is_pure_reference = false;
    dims = 0;
  }

  public Scope getScope() { return def.getScope(); }

  // access functions
  /** Sets the definition referenced by this object */
  public void setDefinition(de.allerton.analysis.parser.Definition def)
  {
    this.def = (Definition)def;
  }

  /** Returns the definition referenced by this object */
  public de.allerton.analysis.parser.Definition getDefinition() { return def; }

  /** Makes the Reference a reference to a label. */
  public void setLabel() { label = true; }

  /** Is this a reference to a label? */
  public boolean isLabel() { return label; }

  /** Increase the dimension of the array that is declared */
  public void increaseDim() { dims++; }
  /** Set the dimension of the array that is declared */
  public void setDimension(int dims) { this.dims = dims; }
  /** Returns the dimension of the array that is declared */
  public int getDimension() { return dims; }

  /** Sets the type arguments of the type this names. */
  public void setTypeArguments(java.util.List<Reference> arguments) {
    typeArguments = (arguments == null ? null :
                     arguments.toArray(new Reference[arguments.size()]));
  }
  /** Returns the type arguments of the type this names, or null. */
  public Reference[] getTypeArguments() { return typeArguments; }

  public boolean isPureReference() { return _is_pure_reference; }
  public void setPureReference(boolean value) { _is_pure_reference = value; }

  /** The method links another Reference object to this one. */
  public void addScope(Reference ref) {
    if (ref == this) return;
    if (nextScope==null)
      nextScope = ref;
    else {
      Reference tmp = nextScope;
      while (tmp.nextScope!=null) tmp = tmp.nextScope;
      if (tmp != ref) tmp.nextScope = ref;
    }
  }

  /** Returns the next Reference object in the linked list. */
  public Reference getNextScope() { return nextScope; }
  /** Sets the link to the next Reference object */
  public void setNextScope(Reference next) { nextScope = next; }

  /** This method traverses the linked list an returns the last Reference
   ** object of the list */
  public Reference getLastScope() {
    if (nextScope==null) return this;
    Reference tmp = nextScope;
    while (tmp.nextScope!=null) tmp = tmp.nextScope;
    return tmp;
  }

  /** Returns the full scope defined by this Reference as String */
  public String getText() {
    return text+(nextScope!=null?"."+nextScope.getText():"");
  }

  /** Returns the Token's text */
  public String getName() { return text; }

  /** Returns the Atom that is wraped in this Reference */
  public Atom getAtom() { return atom; }

  /** Returns the Atoms name and information of the Tokens position as
   ** String */
  public String getInfo() {
    return getName()+(atom != null ? "("+(atom.getLine()+1)+","+
                      atom.getColumn()+")" : "");
  }

  public String toString() {
    return getInfo();
    //          return "(Ref: "+getName()+
    //              (nextScope!=null ? nextScope.toString() : "") + ")";
  }

  //////////////////////////////////////////////////////////////////////////
    // All About Saving... ///////////////////////////////////////////////////
    //////////////////////////////////////////////////////////////////////////

    protected boolean isSaveSummary() {
      return table.saveSummary;
    }

  /** serializing... */
  private void writeObject(ObjectOutputStream out) throws IOException {
    boolean saveSummary = isSaveSummary();

    out.writeBoolean(saveSummary);
    if (saveSummary) {
      out.writeObject(text);
      out.writeInt(dims);
      out.writeObject(nextScope);
      out.writeBoolean(label);
      out.writeBoolean(_is_pure_reference);
    } else
      out.defaultWriteObject();
  }

  /** deserializing... */
  private void readObject(ObjectInputStream in)
    throws IOException, ClassNotFoundException {
    boolean loadSummary = in.readBoolean();

    if (loadSummary) {
      text = (String)in.readObject();
      dims = in.readInt();
      nextScope = (Reference)in.readObject();
      label = in.readBoolean();
      _is_pure_reference = in.readBoolean();
    } else
      in.defaultReadObject();
  }

}
