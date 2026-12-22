/************************************************************************
 *                                                                      *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any use without the author's explicit permission is prohibitted.     *
 *                                                                      *
 * Copyright 1997-2009, James J. Hunt                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/

/**
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/ParserResult.java.rca $
 * $Revision: 1.10 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser;

import java.util.ArrayList;
import java.util.List;

import de.allerton.analysis.suffix.ChunkList;

public class ParserResult implements java.io.Serializable {
    private ChunkList chunks;
    private TokenAST tree;
    private SymbolTable table;
      
    public ParserResult() { this(null,null,null); }
    public ParserResult(ChunkList chunks, TokenAST tree, SymbolTable table) {
      this.chunks = chunks;
      this.tree = tree;
      this.table = table;
    }

    public ChunkList getChunks() {return chunks;}
    public void setChunks(ChunkList chunks) {this.chunks = chunks; }

    public SymbolTable getTable() {return table;}
    public void setTable(SymbolTable table) {this.table = table; }

    public TokenAST getTree() {return tree;}
    public void setTree(TokenAST tree) {this.tree = tree; }

    private List<SyntaxError> errors = new ArrayList<>();

    /** The syntax errors of the file, in the order they were found. */
    public List<SyntaxError> getErrors() { return errors; }
    public void setErrors(List<SyntaxError> errors) { this.errors = errors; }
}
