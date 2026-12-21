package de.allerton.analysis.parser;

/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/Block.java.rca $
 * $Revision: 1.13 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.ChunkList;

public class Block {
    private Block parentBlock = null;
    private SymbolTable symtab = null;
    private Atom definition = null;
    private Atom tokenBegin = null;
    private Atom tokenEnd = null;
    private int begin = -1;
    private int end = -1;
    private int type = 1;
    private int index = -1;
    
    public Block(SymbolTable symtab, Atom definition, Atom begin, Atom end,
                 int type) {
        this.definition = definition;
        this.tokenBegin = begin;
        this.tokenEnd = end;
        this.symtab = symtab;
        this.type = type;
        //System.err.println(">>> "+definition+" : "+type+" : "+tokenBegin+
        //" - "+tokenEnd);
    }

    public Block getParent() { return parentBlock; }
    public void setParent(Block parent) { parentBlock = parent; }

    public int getIndex() { return index; }
    public void setIndex(int index) { this.index = index; }

    public int getType() { return type; }

    public Atom getAtom() {
        return definition;
    }
    
    public Definition getDefinition() {
        return symtab.findDefinition(definition);
    }
    
    public boolean contains(int index) {
        if (begin < 0) setVariables();
        return (begin<=index && end>=index);
    }
    
    /** @returns -1 if index is smaller than the begin of the block
     **           1 if index is higher than the end of the block
     **           0 if index lies inside of the block.
     */
    public int position(int index) {
        if (begin < 0) setVariables();
        if (index < begin) return -1;
        if (index > end) return 1;
        return 0;
    }
    
    public int getBegin() {
        if (begin < 0) setVariables();
        return begin;
    }
    
    public int getEnd() {
        if (begin < 0) setVariables();
        return end;
    }

    public int getLength() {
        if (begin < 0) setVariables();
        return (end - begin +1);
    }
    
    public String toString() {
        return "Block: " + getBegin() + "-" + getEnd();
    }

    ////////////////////////////////////////////////////////////////////////
    private void setVariables() {
        ChunkList.Chunk tmpBegin = null;
        ChunkList.Chunk tmpEnd = null;
        if ((tmpBegin=tokenBegin.getOwner()) == null ||
            (tmpEnd=tokenEnd.getOwner()) == null) {
            System.err.println("Problem in 'Block': "+getDefinition()+"!");
            return;
        }
        begin = tmpBegin.getIndex();
        end = tmpEnd.getIndex();
    }
}
