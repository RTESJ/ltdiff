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
// The Comment parser: makes the tree of a comment, from its ';' to the end
// of its line, which the SchemeLexer gives the SchemeParser to insert.
//----------------------------------------------------------------------------

parser grammar SchemeCommentParser;

options
{
  tokenVocab = SchemeCommentLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
}

@header
{
  package de.allerton.analysis.parser.scheme.lexer;

  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenParser;
}

// The last line of a file may end without a new line.
comment
  : semi=SEMI
    ( SEMI | WORD | PUNCTUATION | SPECIALS )* (NEWLINE!)?
        { root_0 = TokenAST.tree(INODE_COMMENT, "comment", root_0);
          root_0.setComment(true);
          root_0.setPosition(((TokenAST)$semi).getPosition()); }
  ;
