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

import de.allerton.analysis.parser.Callable;
import de.allerton.analysis.parser.Type;
import de.allerton.analysis.suffix.Atom;

/** This object represents a method definition. (It is also used for the
 ** "catch" clause of a try statement.) */
public class MethodDef extends ScopeDef implements TypedDef, Callable
{
  /** After parsing the returnType is a Reference and becomes a HasImports
   ** after resoling */
  private Object returnType;

  /** This array normally stores VariableDef objects, but DummyMethod (which
   ** inherits from this class) has HasImport objects in here (= just the
   ** type of the parameters). */
  protected Object[] parameters;

  /** The exceptions the method throws... */
  private /*transient*/ Object[] exceptions;
  private Modifiers mods;

  /** This variable is used to save the number of array dimensions until the
   ** returnType is resolved. This is necessary, since the number of
   ** dimensions stored in the Reference object may change, for example when
   ** something like this is parsed:   int[] a, b[], c[][];       */
  private int dims;

  MethodDef(String name, ScopeDef parentScope, Atom atom,
            SymbolTable table, Modifiers mods)
  {
    super(name, parentScope, atom, table);
    returnType = null;
    parameters = null;
    exceptions = null;
    this.mods = mods;
    this.dims = 0;
  }

  void resolveTypes(SymbolTable sym)
  {
    super.resolveTypes(sym);
    Reference ref;
    if (returnType!=null && returnType instanceof Reference)
      {
        returnType = sym.resolveType(ref = (Reference)returnType, this);
        if (returnType != null)
          {
            sym.addReferences(ref, (Definition)returnType);
            returnType =
              sym.getArrayOf(sym.parameterize((HasImports)returnType, ref, this),
                             dims);
          }
      }
    if (parameters != null)
      {
        for (int i=0; i<parameters.length; i++)
          {
            //System.err.println("  *** "+parameters[i]);
            if (parameters[i]!=null &&
                parameters[i] instanceof VariableDef) {
              ((VariableDef)parameters[i]).resolveTypes(sym);
            }
          }
      }
    if (exceptions != null)
      {
        for (int i = 0; i < exceptions.length; i++)
          {

            if (exceptions[i] != null && exceptions[i] instanceof Reference)
              {
                exceptions[i] =
                  sym.resolveType(ref =(Reference)exceptions[i], this);
                if (exceptions[i] != null)
                  {
                    sym.addReferences(ref, (Definition)exceptions[i]);
                  }
              }
          }
      }
  }

  void resolveReferences(SymbolTable sym)
  {
    super.resolveReferences(sym);
    // check if this is a constructor...
    HasImports cl = sym.findNextClass(this);
    if (cl == null) return;
    if (cl.getName().equals(getName()))
      {
        //System.err.println("Yes, I am a constructor! "+this);
        if (this instanceof DummyMethod || cl instanceof DummyClass)
          {
            return;
          }
        Reference ref = (Reference)sym.getRef(getAtom());
        cl.addReference(ref);
        //ref.setPureReference(true);
      }
  }

  public void addReference(de.allerton.analysis.parser.Reference ref)
  {
    super.addReference(ref);
    // ((Reference)ref).setPureReference(true);
    // A reference to a method is always a "pure" one.
    // => Yes, but we decide this elsewhere!
    // System.err.println(ref);
  }

  public Modifiers getModifiers() { return mods; }

  void setParameters(Object[] param)
  {
    if (parameters != null)
      {
        throw new RuntimeException("Problem setting method parameters!");
      }
    parameters = param;
    if (param != null)
      {
        for (int i = 0; i < param.length; i++)
          {
            Definition def = (Definition)param[i];
            if (def instanceof VariableDef)
              {
                def.setParentScope(this);
                add(def);
              }
          }
      }
  }

  void setExceptions(Object[] except) { exceptions = except; }

  public Object[] getParameters(SymbolTable symtab) { return parameters; }

  Object[] getExceptions() { return exceptions; }

  public Type[] getParameterTypes()
  {
    try
      {
        VariableDef[] params = (VariableDef[])parameters;
        Type[] types = new Type[params.length];
        for (int i = params.length - 1; i >= 0; i--)
          {
            types[i] = params[i].getType();
          }
        return types;
      }
    catch (Exception e)
      {
        return null;
      }
  }

  public Type getType()
  {
    return (returnType instanceof Type ? (Type)returnType : null);
  }

  public void setType(Object returnType)
  {
    this.returnType = returnType;
    if (returnType instanceof Reference)
      {
        dims = ((Reference)returnType).getDimension();
      }
  }

  public String getSignature()
  {
    String erg = super.getSignature();
    if (erg == null) { return null; }
    if (getName().equals("~catch~")) { return null; }
    erg += "(";
    try
      {
        if (parameters != null)
          {
            for (int i = 0; i < parameters.length; i++)
              {
                // the type parameters erased, as the signatures in Java
                // have them
                String signature = TypeParameterDef.
                  erasedSignature((Definition)((TypedDef)parameters[i]).
                                  getType());
                if (signature == null) { return null; }
                erg += signature;
                if (i < (parameters.length-1)) { erg += ","; }
              }
          }
      }
    catch (ClassCastException e) { return null; }
    return erg + ")";
  }

  public String toString()
  {
    String params = "";
    if (parameters != null)
      {
        for (int i = 0; i < parameters.length; i++)
          {
            params += parameters[i].toString() + ",";
          }
      }

    return "(METHOD:" + getName() + "|" +
      (mods != null ? mods.toString() : "") +
      "|" + params + "|" + returnType+"|" + getLine() + ")";
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  public boolean save_me()
  {
    return (getParentScope() instanceof HasImports && // Interface or Class
            !mods.isPrivate());
  }
}
