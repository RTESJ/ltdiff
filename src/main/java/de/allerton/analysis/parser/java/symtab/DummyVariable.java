package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/DummyVariable.java.rca $
 * $Revision: 1.18 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */
import java.io.File;
import java.lang.reflect.*;

/** This class represents a class field created via reflection. */
class DummyVariable extends VariableDef {

    /** The contructor needs the reference to the SymbolTable to do the
     ** type resolution. */
    DummyVariable(Field field, HasImports parent, SymbolTable symtab) {
        super(field.getName(), parent, null, symtab, new Modifiers(field));
        this.field = field;
        //System.err.println("  CONST: "+this);
        Class<?> type = field.getType();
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

    /** Resolving is already done in the contructor */
    void resolveTypes(SymbolTable sym) { }

    /** The field, for its type with type parameters and arguments. */
    private transient Field field;

    /** That type, when it is first needed; null until then. */
    private transient HasImports genericType;

    /** Returns the type with its type parameters and type arguments. */
    HasImports getGenericType(SymbolTable symtab) {
        if (genericType == null) {
            try {
                if (field != null)
                    genericType = symtab.reflectedType(field.getGenericType());
            } catch (RuntimeException | LinkageError e) {
                // a signature the VM does not understand: the erased type
            }
            if (genericType == null) genericType = (HasImports)getType();
        }
        return genericType;
    }

    /** Returns the package name of the class */
    public String getPackageName() {
        return getParentScope().getPackageName();
    }

    /** Does nothing */
    public void addReference(Reference ref) {}

    public String toString() {
        Modifiers mods = getModifiers();
        Object type = getType();
        return "(DUMMYVAR: "+getName()+"|"+type+"|"+
            (mods!=null ? mods.toString() : "")+")";
    }

    //////////////////////////////////////////////////////////////////////////
    // All About Saving... ///////////////////////////////////////////////////
    //////////////////////////////////////////////////////////////////////////

    /** Return false */
    public boolean save_me() { return false; }
}
