header
{
/************************************************************************
 *									*
 * This file is part of James J. Hunt's Doctoral Thesis.		*
 *									*
 * Any usage without the permission of the authors is prohibitted.	*
 *									*
 * Copyright 1997 by James J. Hunt					*
 * Hallesche Allee 11, D-76139 Karlsruhe, Germany			*
 *									*
 ************************************************************************/

/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/test.g.rca $
 * $Revision: 1.3 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:25 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser.java;

// Include classes used by all parsers and lexers in this file.

import de.allerton.analysis.parser.PlaceKeeper;
import de.allerton.analysis.parser.SlaveTokenizer;
import de.allerton.analysis.parser.ChameleonTokenizer;
import java.io.InputStream;
import java.io.FileInputStream;
}
// Java 1.1 Parser Grammar
//
// A note about conflicts.  There are four points in this grammar where
//   two tokens of lookahead cannot predict which alternative to select.  These
//   points are:
//   1) standard "else" ambiguity
//   2) index reference after array creation:
//        new int[1][2][3]  // is the "3" an index or dim spec?
//   3) {1,2,3,}    // does the last comma start a new init or is it garbage?
//   4) ((caseLabel|"default")+ (statement)* )*
//      nasty conflict, but proper code is generated
//
// Each of these conflicts are noted in the grammar where they occur, and these
//   are no worry as long as these are the only conflicts reported by ANTLR

// tell ANTLR that we want to generate Java source code
options
{
  language="Java";
}

//-----------------------------------------------------------------------------
// Define a Parser, calling it TestParser
//-----------------------------------------------------------------------------

// Import the necessary classes
{
import antlr.CharBufferNoBacktrackingNoInteractive;
import antlr.collections.AST;
import de.allerton.analysis.parser.DifferenceParser;
import de.allerton.analysis.parser.DumpASTVisitor;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.parser.SymbolTable;
import de.allerton.analysis.parser.Scope;

/**
 * This is the main class for parsing Test code.
 * @author James J. Hunt (jjh@ira.uka.de)
 */
}

class TestParser extends Parser;
options
{
  k = 2;			// two token lookahead
  exportVocab = Test;	// Call its vocabulary "Test"
  codeGenMakeSwitchThreshold = 2; // Some optimizations
  codeGenBitsetTestThreshold = 3;
  defaultErrorHandler = false;	// Do generate parser error handlers
  buildAST = true;
  classHeaderSuffix = DifferenceParser;
  ASTLabelType = "TokenAST";
}

{
  public TokenAST makeAST(SymbolTable table) throws antlr.ParserException
    {
      setASTNodeType("de.allerton.analysis.parser.TokenAST");
      compilationUnit();
      return (TokenAST)getAST();
    }
}

//
// This is the start rule for this parser
//

compilationUnit :
  ( "comment" )*

  // starts with an optional package definition
  ( packageDefinition )?

  // Next we have a series of zero or more import statements
  ( "importDefinition" )*

  // Wrapping things up with any number of class or interface definitions
  ( "objectDefinition" )*

  EOF 
  {
    System.err.println($getText);
    System.err.println($FIRST(compilationUnit));
    System.err.println($FOLLOW(compilationUnit));
  };
  exception
  catch [ParserException exception]
  {
    reportError(exception);
    consume();
    consumeUntil($FOLLOW(compilationUnit));
  }

packageDefinition :
  "package" "foo" ";"
  {
    System.err.println($getText);
    System.err.println($FIRST(compilationUnit));
    System.err.println($FOLLOW(compilationUnit));
  } ;
  exception
  catch [ParserException exception]
  {
    reportError(exception);
    consume();
    consumeUntil($FOLLOW(compilationUnit));
  }
