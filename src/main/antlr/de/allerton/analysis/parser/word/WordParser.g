/************************************************************************
 *                                                                      *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any usage without the permission of the author is prohibitted.       *
 *                                                                      *
 * Copyright 1997--2001 by James J. Hunt                                *
 * Hallesche Allee 11, D-76139 Karlsruhe, Germany                       *
 *                                                                      *
 ************************************************************************/

//----------------------------------------------------------------------------
// The Word parser, for languages without a parser of their own: a file is
// a list of words, punctuation and other characters.
//----------------------------------------------------------------------------

parser grammar WordParser;

options
{
  tokenVocab = WordLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
}

@header
{
  package de.allerton.analysis.parser.word;

  import de.allerton.analysis.parser.SourceStream;
  import de.allerton.analysis.parser.SymbolTable;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenAdaptor;
  import de.allerton.analysis.parser.TokenParser;
  import java.io.IOException;
  import java.io.InputStream;
}

@members
{
  /**
   * This routine parses an input stream and returns the created AST.
   * @author James J. Hunt (jjh@ira.uka.de), Guido Malpohl (malpohl@gmx.de)
   */
  public static TokenAST makeAST(InputStream s, SymbolTable sym)
    throws IOException, RecognitionException
  {
    WordLexer lexer = new WordLexer(new SourceStream(s, false));
    WordParser parser = new WordParser(new CommonTokenStream(lexer));
    parser.setTreeAdaptor(new TokenAdaptor(lexer.getComments()));
    return siblings(parser.file().getTree());
  }
}

file : ( WORD | PUNCTUATION | SPECIALS )* EOF ;
