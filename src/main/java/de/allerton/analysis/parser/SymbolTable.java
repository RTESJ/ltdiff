package de.allerton.analysis.parser; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/SymbolTable.java.rca $
 * $Revision: 1.15 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */
import java.io.File;
import java.util.Vector;
import java.util.Hashtable;
import java.util.Enumeration;
import de.allerton.analysis.VersionSet;
import de.allerton.analysis.suffix.Difference;
import de.allerton.analysis.suffix.Atom;

public abstract class SymbolTable {
    private File file = null;
    private VersionSet versionSet;

    /** A list of all References is maintained. The key to this hashtable is
     ** the Atom. */
    private Hashtable references = new Hashtable();

    /** (key: atom      element: Block) */
    private Hashtable blocks = new Hashtable();

    /** An additional data structure that collects all the definitions from the
     ** compilation unit. */
    private Hashtable definitions = new Hashtable();
                                       // (key: atom,     element: Definition)
    private Hashtable table = new Hashtable();
                                       // (key: signature, element: Definition)
    private Vector externalDefs = new Vector();

    //////////////////////////////////////////////////////////////////////////
    // Access Routines ///////////////////////////////////////////////////////
    //////////////////////////////////////////////////////////////////////////

    // FILE
    /** Returns the file that is/was parsed (when set) */
    public File getFile() { return file; }

    /** Sets the file that will be parsed */
    public void setFile(File file) {
        this.file = (file.isAbsolute() ?
                     file : new File(file.getAbsolutePath()));
    }

    // VERSIONSET
    public VersionSet getVersionSet() { return versionSet; }
    public void setVersionSet(VersionSet v) { versionSet = v; }

    // BLOCKS
    public Block findBlock(Atom atom) {
        return (atom != null ? (Block)blocks.get(atom) : null);
    }

    public void saveBlock(Block block) {
        blocks.put(block.getAtom(), block);
    }

    public Enumeration enumerateBlocks() { return blocks.elements(); }

    // SIGNATURE
    public Object findSignature(String sig) {
        return table.get(sig);
    }

    public void saveSignature(String signature, Definition def) {
        if (table.put(signature, def) != null)
            System.err.println(" Error in getSignature(). "+
                               "Two equal signatures found: "+signature+
                               "\nObject: "+def);
    }

    // DEFINITIONS
    public Definition findDefinition(Atom atom) {
        return (atom != null ? (Definition)definitions.get(atom) : null);
    }

    public void saveDefinition(Atom atom, Definition def) {
        definitions.put(atom, def);
    }

    public Hashtable getDefinitions() {
        return definitions;
    }

    // EXTERNAL DEFINITIONS
    public Vector getExternalDefinitions() {
        return externalDefs;
    }

    public void saveExternalDefinition(Definition def) {
        if (externalDefs.contains(def)) return;
        externalDefs.addElement(def);
    }

    //////////////////////////////////////////////////////////////////////////
    // Abstract Routines /////////////////////////////////////////////////////
    //////////////////////////////////////////////////////////////////////////

    public abstract void resolve();
    
    public abstract void saveSummary();

    protected abstract Reference createReference(Atom atom);

    //////////////////////////////////////////////////////////////////////////
    // "Reference-Management" Routines ///////////////////////////////////////
    //////////////////////////////////////////////////////////////////////////

    /** Returns the corresponding Reference to a Atom.
     ** It only creates a Reference if it does not already exist. */
    public Reference getRef(Atom atom) {
        Reference ref = (Reference)references.get(atom);
        if (ref == null) {
            ref = createReference(atom);
            references.put(atom, ref);
        }
        return ref;
    }

    /** Checks if a Reference to a Atom exists and returns it
     **/
    public Reference lookupRef(Atom atom) {
        return (atom != null && atom.getText() != null ?
                (Reference)references.get(atom) : null);
    }

    /** Returns an Enumeration of all References. */
    public Enumeration references() {
        return references.elements();
    }

}
