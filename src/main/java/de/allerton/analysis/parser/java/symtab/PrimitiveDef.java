package de.allerton.analysis.parser.java.symtab; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/symtab/PrimitiveDef.java.rca $
 * $Revision: 1.13 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */

/** This class represents the java primitives.
 ** It inherits from ClassDef as a shortcut for method parameter lookups.
 ** By defining primitives in a hierarchy we get the primitive type promotion
 ** for free. */
public class PrimitiveDef extends ClassDef {
    PrimitiveDef(String name, ScopeDef parentScope) {
        super(name, parentScope, null, null, null);
    }

    /** Returns false */
    public boolean save_me() { return false; }

    public String getSignature() {
        return getName();
    }

    public String toString() {
        return "(Primitive:"+getName()+")";
    }
}
