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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import de.allerton.analysis.suffix.Atom;

/** The DummyClass represents a class or interface that was not parsed, but
 ** created via reflection. Since interfaces are slightly more general than
 ** classes (they may have multiple super classes/interfaces), this class
 ** inherits from InterfaceDef and not ClassDef.
 ** (For name resolution to external classes it makes no difference if we are
 ** dealing with an interface of a class.) */
public class DummyClass extends InterfaceDef implements Constants
{
  /** The Class object of the represented class. */
  private Class<?> cl;

  /** Used for lazy initialisation. */
  private boolean fieldsLoaded;

  private Object superClass = null;

  /** This contructor is meant to be used for the "AnyClass" */
  public DummyClass()
  {
    super(null, null, null, null, new Modifiers(MOD_PUBLIC));
    this.cl = null;
    this.fieldsLoaded = true;
  }

  public DummyClass(Class<?> cl, SymbolTable symtab)
  {
    super(null, null, null, symtab, new Modifiers(cl));
    this.cl = cl;
    this.fieldsLoaded = false;
    //System.err.println("  CONST: "+this);
  }

  /** Since DummyClasses can be classes and interfaces, this method can be
   ** used to spot the difference */
  public boolean isInterface() { return cl.isInterface(); }

  /** Returns the full qualified name of the class of interface */
  public String getQualifiedName()
  {
    if (cl == null) return "~anyClass~";
    return cl.getName();
  }

  /** Returns the not-qualified name of this class or interface */
  public String getName()
  {
    if (cl==null) return "~anyClass~";
    String full = cl.getName();
    int ind = full.lastIndexOf("$");
    if (ind != -1) { ind = full.lastIndexOf("."); }
    //System.err.println(" -> " + full.substring(ind + 1));
    if (ind == 0) { return full; }
    else { return full.substring(ind + 1); }
  }
  //public Modifiers getModifiers();    not used...

  /** no saving necessary */
  public boolean save_me() { return false; }

  /** Returns null */
  public Atom getAtom() {return null; }

  /** Does nothing */
  public void addReference(Reference ref) {}

  /** Returns null */
  public ArrayList<de.allerton.analysis.parser.Reference> getReferences()
  {
    return null;
  }

  /** It is not sensible to call this method; the super interfaces are
   ** define in the class file */
  void setSuperInterfaces(Object[] si)
  {
    throw
      new RuntimeException("setSuperInterfaces() called in DummyClass!");
  }

  /** Returns null. (No scoping needed for reflected classes.) */
  ScopeDef getParentScope() { return null; }

  /** Returns an array of all inherited interfaces (including one class) */
  Object[] getSuperInterfaces()
  {
    loadAllFields();
    return superInterfaces;
  }

  Object getSuperClass()
  {
    loadAllFields();
    return superClass;
  }

  /** The type parameters, from the class file, when they are needed. */
  private transient ArrayList<TypeParameterDef> typeParameters;

  /** The super class and interfaces with their type arguments, from the
   ** class file, when they are needed. */
  private transient ArrayList<HasImports> genericSupertypes;

  /** Returns the type parameters of a generic class or interface. */
  List<TypeParameterDef> getTypeParameters()
  {
    if (typeParameters != null) return typeParameters;
    typeParameters = new ArrayList<>();
    if (cl == null) { return typeParameters; }
    try
      {
        TypeVariable<?>[] variables = cl.getTypeParameters();
        // all of them first, since the bounds may name them
        for (TypeVariable<?> variable : variables)
          {
            typeParameters.add(new TypeParameterDef(variable.getName(),
                                                    this, getTable()));
          }
        for (int i = 0; i < variables.length; i++)
          {
            Type[] bounds = variables[i].getBounds();
            HasImports[] resolved = new HasImports[bounds.length];
            for (int j = 0; j < bounds.length; j++)
              {
                resolved[j] = getTable().reflectedType(bounds[j]);
              }
            typeParameters.get(i).setBounds(resolved, getTable());
          }
      }
    catch (RuntimeException | LinkageError e)
      {
        typeParameters.clear();  // a class file the VM does not understand
      }
    return typeParameters;
  }

  /** Returns the super class and interfaces with their type arguments. */
  List<HasImports> getGenericSupertypes()
  {
    if (genericSupertypes != null) return genericSupertypes;
    if (cl == null) return super.getGenericSupertypes();
    genericSupertypes = new ArrayList<>();
    try
      {
        ArrayList<Type> supertypes = new ArrayList<>();
        if (cl.getGenericSuperclass() != null)
          {
            supertypes.add(cl.getGenericSuperclass());
          }
        supertypes.addAll(Arrays.asList(cl.getGenericInterfaces()));
        for (Type supertype : supertypes)
          {
            HasImports type = getTable().reflectedType(supertype);
            if (type != null) { genericSupertypes.add(type); }
          }
      }
    catch (RuntimeException | LinkageError e)
      {
        genericSupertypes = new ArrayList<>(super.getGenericSupertypes());
      }
    return genericSupertypes;
  }

  /** Returns a hashtable of all methods and variables defined within this
   ** class oder interface */
  HashMap<String, Definition> getChildren()
  {
    loadAllFields();
    return super.getChildren();
  }

  /** This method initializes all fields of this class or interface as soon
   ** as they are needed. (lazy initialisation)
   ** (This method needs the reference to the SymbolTable to make type
   ** resolution.) */
  private void loadAllFields()
  {
    try
      {
        if (fieldsLoaded) { return; }
        //System.err.println(" load fields: "+this);
        ArrayList<Object> superInter = new ArrayList<>();
        Class<?> tmp;
        // The super class is mixed with the super interfaces, since it does
        // make a difference if we are dealing with inherited field from a
        // class or from an interface.
        tmp = cl.getSuperclass();
        if (tmp != null)
          {
            superInter.add(superClass=getTable().
                           loadClass(tmp.getName()));
          }
        Class<?>[] inter = cl.getInterfaces();
        for (int i=0; i<inter.length; i++)
          {
            superInter.add(getTable().loadClass(inter[i].getName()));
          }
        super.setSuperInterfaces(superInter.toArray());

        Field[] fields = cl.getDeclaredFields();
        for (int i = 0; i < fields.length; i++)
          {
            add(new DummyVariable(fields[i], this, getTable()));
          }

        Method[] methods = cl.getDeclaredMethods();
        for (int i = 0; i < methods.length; i++)
          {
            add(new DummyMethod(methods[i], this, getTable()));
          }

        // this does not work as expected:    :-(((
        Class<?>[] classes = cl.getDeclaredClasses();
        for (int i = 0; i < classes.length; i++)
          {
            DummyClass dumm = new DummyClass(classes[i], getTable());
            add(dumm);
            getTable().addToLoadedClasses(dumm);
          }
      }
    catch(NoClassDefFoundError e) {}

    fieldsLoaded = true;
  }

  /** Returns the name of the package this class or interface is defined
   ** in */
  public String getPackageName()
  {
    Class<?> tmp = cl;
    while (tmp.getDeclaringClass() != null) tmp = tmp.getDeclaringClass();
    String full = tmp.getName();
    int ind = full.lastIndexOf(".");
    return (ind != 0) ? full.substring(0, ind) : "";
  }

  public String getSignature() { return cl.getName(); }

  public String toString()
  {
    Modifiers mods = getModifiers();
    return "(DUMMYCLASS: " + getQualifiedName() + "|" +
      (mods != null ? mods.toString() : "") + ")";
  }
}
