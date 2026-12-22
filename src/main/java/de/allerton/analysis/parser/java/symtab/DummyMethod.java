package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/DummyMethod.java.rca $
 * $Revision: 1.22 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */
import java.lang.reflect.Method;

/** This class represents a method that was created via reflection */
class DummyMethod extends MethodDef implements Constants {
  /** A reference to the Method object is needed to do initialisation of
   ** parameters later. */
  private Method method;

  /** Used as status flag for the lazy initialisation */
  private boolean parametersLoaded = false;

  /** The contructor already does the resolution of the return type */
  DummyMethod(Method method, HasImports parent, SymbolTable symtab) {
    super(method.getName(), parent, null, symtab, new Modifiers(method));
    this.method = method;
    //System.err.println("  CONST: "+this);
    Class<?> type = method.getReturnType();
    int dimension = 0;
    while (type.isArray()) {
      type = type.getComponentType();
      dimension++;
    }
    HasImports typeToSet = null;
    if (!type.isPrimitive()) {
      typeToSet = symtab.loadClass(type.getName());
    } else {
      if (type == Boolean.TYPE)        typeToSet = symtab.pBoolean;
      else if (type == Byte.TYPE)      typeToSet = symtab.pByte;
      else if (type == Character.TYPE) typeToSet = symtab.pChar;
      else if (type == Short.TYPE)     typeToSet = symtab.pShort;
      else if (type == Integer.TYPE)   typeToSet = symtab.pInt;
      else if (type == Long.TYPE)      typeToSet = symtab.pLong;
      else if (type == Float.TYPE)     typeToSet = symtab.pFloat;
      else if (type == Double.TYPE)    typeToSet = symtab.pDouble;
      else if (type == Void.TYPE)      typeToSet = symtab.pVoid;
      else                             typeToSet = null;
    }
    typeToSet = symtab.getArrayOf(typeToSet, dimension);
    //System.err.println("  INTERN "+typeToSet);
    setType(typeToSet);
  }

  /** Used for binops */
  DummyMethod(String name, ScopeDef parent) {
    super(name,parent,null,null,null);
  }

  /** nothing to resolve... */
  void resolveTypes(SymbolTable sym) { }

  /** The return type with its type parameters and type arguments, when it
   ** is first needed; null until then. */
  private transient HasImports genericType;

  /** Returns the return type with its type parameters and arguments. */
  HasImports getGenericType(SymbolTable symtab) {
    if (genericType == null) {
      try {
        if (method != null)
          genericType = symtab.reflectedType(method.getGenericReturnType());
      } catch (RuntimeException | LinkageError e) {
        // a signature the VM does not understand: the erased type
      }
      if (genericType == null) genericType = (HasImports)getType();
    }
    return genericType;
  }

  /** Used for binops... */
  void setParameters(Object[] param) {
    super.setParameters(param);
    parametersLoaded = true;
  }

  /** Returns an array of HasImports defintions which  reflect the types
   ** of the parameters. 
   ** These type are only resolved when necessary, that is when this method
   ** is called first. */
  public Object[] getParameters(SymbolTable symtab) {
    if (parametersLoaded) return super.getParameters(symtab);
    Class<?>[] types = method.getParameterTypes();
    HasImports[] parameters = new HasImports[types.length];
    for (int i=types.length-1; i>=0; i--) {
      int dimension = 0;
      while (types[i].isArray()) {
        types[i] = types[i].getComponentType();
        dimension++;
      }
      if (!types[i].isPrimitive()) {
        parameters[i] = symtab.loadClass(types[i].getName());
      } else {
        if (types[i] == Boolean.TYPE)  parameters[i] = symtab.pBoolean;
        else if (types[i] == Byte.TYPE)   parameters[i] = symtab.pByte;
        else if (types[i] == Character.TYPE)
          parameters[i] = symtab.pChar;
        else if (types[i] == Short.TYPE) parameters[i] = symtab.pShort;
        else if (types[i] == Integer.TYPE) parameters[i] = symtab.pInt;
        else if (types[i] == Long.TYPE)   parameters[i] = symtab.pLong;
        else if (types[i] == Float.TYPE) parameters[i] = symtab.pFloat;
        else if (types[i] == Double.TYPE)
          parameters[i] = symtab.pDouble;
        else                                      parameters[i] = null;
      }
      parameters[i] = symtab.getArrayOf(parameters[i], dimension);
    }
    setParameters(parameters);
    parametersLoaded = true;
    return parameters;
  }

  /** not used */
  void setExceptions(Object[] except) {}

  /** not used */
  Object[] getExceptions() {
    throw new RuntimeException("DummyMethod.getExceptions() called!");
  }

  /** Returns the package name of the class or interface this method is 
   ** defined in */
  public String getPackageName() {
    return getParentScope().getPackageName();
  }

  /** does nothing */
  public void addReference(Reference ref) {}

  /* not implemented: this meth. is only used as key in the STs hashtable */
  public String getSignature() { return null; }

  public String toString() {
    Modifiers mods = getModifiers();
    String params = "";
    if (parameters!=null)
      for (int i=0; i<parameters.length; i++)
        params += parameters[i].toString()+",";
    return "(DUMMYMETHOD:"+getName()+"|"+
      (mods!=null ? mods.toString() : "")+"|"+params+"|"+getType()+")";
  }

  //////////////////////////////////////////////////////////////////////////
  // All About Saving... ///////////////////////////////////////////////////
  //////////////////////////////////////////////////////////////////////////

  /** no, thanks */
  public boolean save_me() { return false; }
}
