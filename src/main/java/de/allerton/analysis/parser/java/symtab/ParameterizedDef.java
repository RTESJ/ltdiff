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

import java.util.HashMap;
import java.util.List;

import de.allerton.analysis.suffix.Atom;

/**
 * A generic type with type arguments, of Java 5, such as List<String>.
 * It is its generic type in all but the types of its members: its name,
 * members and super types are those of the generic type, and the types of
 * its members are those of the generic type with the type arguments for
 * its type parameters.  Lookups use the generic type, which raw gives.
 */
class ParameterizedDef extends HasImports
{
  /** The generic type. */
  private final HasImports generic;

  /** The type arguments, one for each type parameter of the generic
   ** type; null for one that is not known, such as a wildcard. */
  private final HasImports[] arguments;

  ParameterizedDef(HasImports generic, HasImports[] arguments,
                   SymbolTable table)
  {
    super(null, null, null, table);
    this.generic = generic;
    this.arguments = arguments;
  }

  /** The generic type of type if that is a ParameterizedDef, else type. */
  static HasImports raw(HasImports type)
  {
    return (type instanceof ParameterizedDef ?
            ((ParameterizedDef)type).generic : type);
  }

  HasImports getGeneric() { return generic; }

  HasImports[] getArguments() { return arguments; }

  /** The type parameters of the generic type, each with its argument, but
   ** those whose argument is not known. */
  HashMap<TypeParameterDef, HasImports> bindings()
  {
    HashMap<TypeParameterDef, HasImports> result = new HashMap<>();
    List<TypeParameterDef> parameters = generic.getTypeParameters();
    if (parameters.size() != arguments.length) return result;
    for (int i = 0; i < arguments.length; i++)
      {
        if (arguments[i] != null)
          {
            result.put(parameters.get(i), arguments[i]);
          }
      }
    return result;
  }

  /** nothing to resolve */
  void resolveTypes(SymbolTable sym) {}

  public String getName() { return generic.getName(); }

  public String getQualifiedName() { return generic.getQualifiedName(); }

  public String getSignature() { return generic.getSignature(); }

  public String getPackageName() { return generic.getPackageName(); }

  public Atom getAtom() { return null; }

  ScopeDef getParentScope() { return generic.getParentScope(); }

  HashMap<String, Definition> getChildren() { return generic.getChildren(); }

  Object[] getSuperInterfaces() { return generic.getSuperInterfaces(); }

  List<HasImports> getGenericSupertypes()
  {
    return generic.getGenericSupertypes();
  }

  List<TypeParameterDef> getTypeParameters()
  {
    return generic.getTypeParameters();
  }

  public boolean isInterface() { return generic.isInterface(); }

  public Modifiers getModifiers() { return generic.getModifiers(); }

  /** A reference is one to the generic type. */
  public void addReference(de.allerton.analysis.parser.Reference ref) {}

  public String toString()
  {
    StringBuilder text = new StringBuilder(String.valueOf(generic));
    text.append('<');
    for (int i = 0; i < arguments.length; i++)
      {
        if (i > 0) { text.append(','); }
        text.append(arguments[i] != null ? arguments[i].getName() : "?");
      }
    return text.append('>').toString();
  }

  /** A type is not saved on its own. */
  public boolean save_me() { return false; }
}
