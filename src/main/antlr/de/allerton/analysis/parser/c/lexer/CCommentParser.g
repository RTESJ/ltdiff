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
// The Comment parser: makes the tree of a comment, which the CLexer gives
// the CParser to insert.
//----------------------------------------------------------------------------

parser grammar CCommentParser;

options
{
  tokenVocab = CCommentLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
}

@header
{
  package de.allerton.analysis.parser.c.lexer;

  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenParser;
}

// The last line of a file may end without a new line.
lineComment
  :
    SL_COMMENT_BEGIN
    ( WORD | PUNCTUATION | SPECIALS | P_STAR | ML_COMMENT_BEGIN |
      ML_COMMENT_END)* (NEWLINE!)?
        { root_0 = TokenAST.tree(INODE_COMMENT, "comment", root_0); }
  ;

mlComment
  :
    ML_COMMENT_BEGIN
    ( WORD | PUNCTUATION | SPECIALS | NEWLINE! | P_STAR | ML_COMMENT_BEGIN )*
    ML_COMMENT_END
        { root_0 = TokenAST.tree(INODE_COMMENT, "comment", root_0); }
  ;
