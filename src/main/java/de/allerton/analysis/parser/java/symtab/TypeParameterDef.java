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

import java.util.ArrayList;
import java.util.List;

import de.allerton.analysis.suffix.Atom;

/**
 * A type parameter of a generic class, interface, record, method or
 * constructor, of Java 5.  It is defined in the scope of its declaration
 * and is a type whose members are those of its bounds: its super class is
 * its first bound, or java.lang.Object when that is an interface or there
 * is no bound, and its super interfaces are the other bounds.
 */
class TypeParameterDef extends ClassDef
{
  /** The longest chain of type parameters bounded by each other. */
  private static final int MAX_CHAIN = 32;

  /** The bounds: References until they are resolved, then the types. */
  private Object[] bounds;

  TypeParameterDef(Atom atom, Object[] bounds, SymbolTable table)
  {
    super(atom.getText(), null, atom, table, null);
    this.bounds = bounds;
  }

  /** A type parameter of a class that was not parsed, of owner, whose
   ** bounds setBounds sets. */
  TypeParameterDef(String name, HasImports owner, SymbolTable table)
  {
    super(name, null, null, table, null);
    setParentScope(owner);
  }

  /**
   * Resolves the bounds in the scope of the declaration, where the other
   * type parameters are, too.  A bound that would make a type parameter
   * its own bound, which is an error, is dropped.
   */
  void resolveTypes(SymbolTable sym)
  {
    for (int i = 0; bounds != null && i < bounds.length; i++)
      {
        if (bounds[i] instanceof Reference)
          {
            Reference ref = (Reference)bounds[i];
            HasImports type = sym.resolveType(ref, getParentScope());
            if (type != null) { sym.addReferences(ref, type); }
            if (type instanceof TypeParameterDef && boundBy(type))
              {
                type = null;
              }
            bounds[i] = sym.parameterize(type, ref, getParentScope());
          }
      }
    applyBounds(sym);
  }

  /** Sets the resolved bounds, with their type arguments. */
  void setBounds(HasImports[] resolved, SymbolTable sym)
  {
    bounds = resolved;
    for (int i = 0; i < bounds.length; i++)
      {
        if (bounds[i] instanceof TypeParameterDef &&
            boundBy((HasImports)bounds[i]))
          {
            bounds[i] = null;
          }
      }
    applyBounds(sym);
  }

  /** Makes the bounds, without their type arguments, the super class and
   ** interfaces, which lookups use. */
  private void applyBounds(SymbolTable sym)
  {
    HasImports superClass = null;
    ArrayList<Object> interfaces = new ArrayList<>();
    for (int i = 0; bounds != null && i < bounds.length; i++)
      {
        if (!(bounds[i] instanceof HasImports)) { continue; }
        HasImports type = ParameterizedDef.raw((HasImports)bounds[i]);
        if (i == 0 && !type.isInterface()) { superClass = type; }
        else { interfaces.add(type); }
      }
    if (superClass == null) { superClass = sym.loadClass("java.lang.Object"); }
    setSuperClass(superClass);
    setSuperInterfaces(interfaces.isEmpty() ? null : interfaces.toArray());
  }

  /** Whether type is this or is bounded by this, through first bounds. */
  private boolean boundBy(HasImports type)
  {
    for (int i = 0; i < MAX_CHAIN && type instanceof TypeParameterDef; i++)
      {
        if (type == this) return true;
        Object[] next = ((TypeParameterDef)type).bounds;
        type = (next != null && next.length > 0 &&
                next[0] instanceof HasImports ? (HasImports)next[0] : null);
      }
    return type == this;
  }

  /** The bounds with their type arguments, or java.lang.Object. */
  List<HasImports> getGenericSupertypes()
  {
    ArrayList<HasImports> result = getBounds();
    if (result.isEmpty() && getSuperClass() instanceof HasImports)
      {
        result.add((HasImports)getSuperClass());
      }
    return result;
  }

  /** The resolved bounds. */
  ArrayList<HasImports> getBounds()
  {
    ArrayList<HasImports> result = new ArrayList<>();
    for (int i = 0; bounds != null && i < bounds.length; i++)
      {
        if (bounds[i] instanceof HasImports)
          {
            result.add((HasImports)bounds[i]);
          }
      }
    return result;
  }

  /**
   * The erasure: the first bound, or java.lang.Object without bound, or
   * null when the first bound was not resolved.
   */
  HasImports erasure()
  {
    Object first =
      (bounds != null && bounds.length > 0 ? bounds[0] : getSuperClass());
    return (first instanceof HasImports ?
            ParameterizedDef.raw((HasImports)first) : null);
  }

  /**
   * The signature of type with its type parameters erased, as a method
   * signature has them, or null if it has none.
   */
  static String erasedSignature(Definition type)
  {
    int dimensions = 0;
    while (type instanceof ArrayDef)
      {
        type = ((ArrayDef)type).getComponent();
        dimensions++;
      }
    for (int i = 0; i < MAX_CHAIN && type instanceof TypeParameterDef; i++)
      {
        type = ((TypeParameterDef)type).erasure();
      }
    if (type == null || type instanceof TypeParameterDef)
      {
        return null;
      }
    String signature = type.getSignature();
    return (signature == null ? null : signature + "[]".repeat(dimensions));
  }

  /** The signature of the declaration, with the name in angle brackets. */
  public String getSignature()
  {
    ScopeDef scope = getParentScope();
    String owner = (scope != null ? scope.getSignature() : null);
    return (owner == null ? null : owner + "<" + getName() + ">");
  }

  /** The qualified name of the declaration, with the name in brackets. */
  public String getQualifiedName()
  {
    ScopeDef scope = getParentScope();
    return (scope != null ? scope.getQualifiedName() : "") +
      "<" + getName() + ">";
  }

  public String toString()
  {
    return "(TYPEPARAM:" + getName() + "|" + getLine() + ")";
  }

  /** A type parameter is not visible outside its declaration. */
  public boolean save_me() { return false; }
}
