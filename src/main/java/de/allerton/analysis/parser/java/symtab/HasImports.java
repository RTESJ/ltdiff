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
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import de.allerton.analysis.parser.Type;
import de.allerton.analysis.suffix.Atom;

/** This is the abstract base class for ClassDef, InterfaceDef and ArrayDef.
 ** In general a definition of this type is something like a "type". */
public abstract class HasImports extends ScopeDef implements Type
{
  /** This hashtable contains classes that have been explicitly imported. */
  HashMap<String, Object> importedClasses;

  /** This hashtable contains packages that have been imported using the
   ** "imports package.*;"  statement */
  HashMap<String, PackageDef> importedPackages;

  static PackageDef javaLang;
  static
  {
    PackageDef tmp = new PackageDef("java",null,null,null);
    tmp.add(javaLang = new PackageDef("lang",tmp,null,null));
  }

  HasImports(String name, ScopeDef parentScope, Atom atom, SymbolTable table)
  {
    super(name, parentScope, atom, table);
    //importedClasses = new HashMap<>();
    //importedPackages = new HashMap<>();
    //importedPackages.put("java.lang", javaLang);
  }

  abstract Object[] getSuperInterfaces();

  /** The type parameters of a generic type, in their order. */
  private transient ArrayList<TypeParameterDef> typeParameters;

  /** Returns the type parameters, in their order; none for a type that is
   ** not generic. */
  List<TypeParameterDef> getTypeParameters()
  {
    return (typeParameters != null ?
            typeParameters :
            Collections.<TypeParameterDef>emptyList());
  }

  /** Sets the type parameters of a generic type. */
  void setTypeParameters(ArrayList<TypeParameterDef> parameters) {
    typeParameters = parameters;
  }

  /** Returns the super class and interfaces with their type arguments,
   ** those that are known. */
  List<HasImports> getGenericSupertypes()
  {
    ArrayList<HasImports> result = new ArrayList<>();
    Object[] supertypes = getSuperInterfaces();
    for (int i = 0; supertypes != null && i < supertypes.length; i++)
      {
        if (supertypes[i] instanceof HasImports)
          {
            result.add((HasImports)supertypes[i]);
          }
      }
    return result;
  }

  /** This method is needed to distinguish between relfected classes and
   ** interfaces which are both represented by a DummyClass */
  abstract public boolean isInterface();

  //void setImports(ArrayList imports) { this.imports = imports; }
  //ArrayList getImports() { return imports; }

  /** Returns an unique signature of the Definition as String. */
  public String getSignature()
  {
    String tmp;
    //System.err.println("TEST1: "+getName());
    if (getParentScope()!=null && !getParentScope().getDorBScope())
      {
        if ((tmp = getParentScope().getSignature()) != null)
          {
            return tmp +
              (getParentScope() instanceof HasImports ? "$":".") +
              getName();
          }
        else
          {
            return null;
          }
      }
    else { return getName(); }
  }

  /** Returns the qualified name of the definition as String. This is done
   ** by traversing all parent scopes up to the base scope. */
  public String getQualifiedName()
  {
    if (getParentScope()!=null && !getParentScope().getDorBScope())
      {
        return getParentScope().getQualifiedName() +
          ( getParentScope() instanceof HasImports ? "$" : "." ) +
          getName();
      }
    else { return getName(); }
  }

  public abstract Modifiers getModifiers();

  void resolveTypes(SymbolTable sym)
  {
    for (Iterator<Map.Entry<String, Object>> entries =
           importedClasses.entrySet().iterator();
         entries.hasNext();)
      {
        Map.Entry<String, Object> entry = entries.next();

        if (entry.getValue() instanceof String)
          {
            String className = (String)entry.getValue();
            HasImports cl = sym.loadClass(className);
            if (cl != null)
              {
                //System.err.println("  put in: "+className);
                entry.setValue(cl);
              }
            else
              {
                //System.err.println("  put out: "+className);
                entries.remove();
              }
          }
      }
  }

  public String getTypeName() { return getSignature(); }
  public de.allerton.analysis.parser.Definition getTypeDefinition()
  {
    return this;
  }
  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public boolean save_me() { return true; }
}
