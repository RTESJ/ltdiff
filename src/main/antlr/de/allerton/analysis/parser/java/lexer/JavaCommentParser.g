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
// The Comment parser: makes the tree of a comment, which the JavaLexer
// gives the JavaParser to insert.
//----------------------------------------------------------------------------

parser grammar JavaCommentParser;

options
{
  tokenVocab = JavaCommentLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
}

@header
{
  package de.allerton.analysis.parser.java.lexer;

  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenParser;
}

// The last line of a file may end without a new line.
lineComment
  :
    SL_COMMENT_BEGIN
    ( WORD | PUNCTUATION | SPECIALS | P_STAR | ML_COMMENT_BEGIN |
      DOC_COMMENT_BEGIN | ML_COMMENT_END)* (NEWLINE!)?
        { root_0 = TokenAST.tree(INODE_COMMENT, "lineComment", root_0);
          root_0.setComment(true);
        }
  ;

docComment
  :
    DOC_COMMENT_BEGIN
    ( WORD | PUNCTUATION | SPECIALS | NEWLINE! | P_STAR | ML_COMMENT_BEGIN |
      DOC_COMMENT_BEGIN)*
    ML_COMMENT_END
        { root_0 = TokenAST.tree(INODE_COMMENT, "docComment", root_0);
          root_0.setComment(true);
        }
  ;

mlComment
  :
    ML_COMMENT_BEGIN
    ( WORD | PUNCTUATION | SPECIALS | NEWLINE! | P_STAR | ML_COMMENT_BEGIN |
      DOC_COMMENT_BEGIN)*
    ML_COMMENT_END
        { root_0 = TokenAST.tree(INODE_COMMENT, "mlComment", root_0);
          root_0.setComment(true);
        }
  ;
