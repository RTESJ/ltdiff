package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/Modifiers.java.rca $
 * $Revision: 1.14 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** This class represents all modifiers relevant for the symboltable:
 ** - static
 ** - visibility: public/private/protected/package
 */
public class Modifiers implements java.io.Serializable, Constants {
    /** The modifers are coded into an integer variable */
    private int modifier;

    public Modifiers() {
        this(MOD_DEFAULT);
    }
    public Modifiers(int modifier) {
        this.modifier = modifier;
    }

    /** This contructor is used by the DummyClass class */
    public Modifiers(Class<?> cl) {
        int mods = cl.getModifiers();
        if (Modifier.isStatic(mods))    setModifier(MOD_STATIC);
        if (Modifier.isProtected(mods)) setModifier(MOD_PROTECTED);
        if (Modifier.isPrivate(mods))   setModifier(MOD_PRIVATE);
        if (Modifier.isPublic(mods))    setModifier(MOD_PUBLIC);
    }
    /** This contructor is used by the DummyVariable class */
    public Modifiers(Field field) {
        int mods = field.getModifiers();
        if (Modifier.isStatic(mods))    setModifier(MOD_STATIC);
        if (Modifier.isProtected(mods)) setModifier(MOD_PROTECTED);
        if (Modifier.isPrivate(mods))   setModifier(MOD_PRIVATE);
        if (Modifier.isPublic(mods))    setModifier(MOD_PUBLIC);
    }
    /** This contructor is used by the DummyMethod class */
    public Modifiers(Method method) {
        int mods = method.getModifiers();
        if (Modifier.isStatic(mods))    setModifier(MOD_STATIC);
        if (Modifier.isProtected(mods)) setModifier(MOD_PROTECTED);
        if (Modifier.isPrivate(mods))   setModifier(MOD_PRIVATE);
        if (Modifier.isPublic(mods))    setModifier(MOD_PUBLIC);
    }

    /** The method does not clear any other modifier when setting the new one.
     ** so the modifiers may become "private" and "public" at the same time for
     ** example.  */
    public void setModifier(int modifier) {
        this.modifier |= modifier;
    }

    /** Is the definition declared private? */
    public boolean isPrivate() { return ((modifier & MOD_PRIVATE)!=0); }
    /** Is the definition declared protected? */
    public boolean isProtected() { return ((modifier & MOD_PROTECTED)!=0); }
    /** Is the definition declared public? */
    public boolean isPublic() { return ((modifier & MOD_PUBLIC)!=0); }
    /** Is the definition declared static? */
    public boolean isStatic() { return ((modifier & MOD_STATIC)!=0); }
    /** Is the definition declared final? */
    public boolean isFinal() { return ((modifier & MOD_FINAL)!=0); }

    public String toString() {
        return ((isFinal() ? "final ":"")+
                (isStatic() ? "static ":"")+
                (isPrivate() ? "private":
                 (isPublic() ? "public":
                  (isProtected() ? "protected":"default"))));
    }
}
