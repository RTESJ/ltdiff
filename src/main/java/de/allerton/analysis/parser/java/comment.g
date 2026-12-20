header
{
  /************************************************************************
   *									*
   * This file is part of James J. Hunt's Doctoral Thesis.		*
   *									*
   * Any usage without the permission of the author is prohibitted.	*
   *									*
   * Copyright 1997--2001 by James J. Hunt				*
   * Hallesche Allee 11, D-76139 Karlsruhe, Germany			*
   *									*
   ************************************************************************/
  /*
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/comment.g.rca $
   * $Revision: 1.15 $
   * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
   * $Author: jjh $
   * $Date: Sun Oct  4 00:04:24 2009 $
   * $State: Released $
   */
  
  package de.allerton.analysis.parser.java;
  
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.InputState;
  
  import de.allerton.analysis.parser.java.symtab.*;
  import java.util.Vector;
  import java.util.Stack;
}

// Java Comment Parser


//----------------------------------------------------------------------------
// The Comment Parser
//----------------------------------------------------------------------------

class CommentParser extends Parser;
options
{
  importVocab = Common;
  exportVocab = Comment;
  k = 2;                           // two token lookahead
  codeGenMakeSwitchThreshold = 2;  // Some optimizations
  codeGenBitsetTestThreshold = 3;
  defaultErrorHandler = false;    // Don't generate parser error handlers
  buildAST = true;
  defaultErrorHandler = true;      // let ANTLR handle errors
  ASTLabelType = "TokenAST";
}

{
  public void setup()
  {
    setASTFactory(new de.allerton.analysis.parser.TokenASTFactory());
    setASTNodeType("de.allerton.analysis.parser.TokenAST");
  }
}

lineComment
  :
    SL_COMMENT_BEGIN
    ( WORD | PUNCTUATION | SPECIALS | P_STAR | ML_COMMENT_BEGIN |
      DOC_COMMENT_BEGIN | ML_COMMENT_END)* NEWLINE!
	{ #lineComment = #([INODE_COMMENT, "lineComment"], #lineComment);
	  ((TokenAST)#lineComment).setComment(true);
	}
  ;

docComment
  :
    DOC_COMMENT_BEGIN
    ( WORD | PUNCTUATION | SPECIALS | NEWLINE! | P_STAR | ML_COMMENT_BEGIN |
      DOC_COMMENT_BEGIN)*
    ML_COMMENT_END
	{ #docComment = #([INODE_COMMENT, "docComment"], #docComment);
	  ((TokenAST)#docComment).setComment(true);
	}
  ;

mlComment
  :
    ML_COMMENT_BEGIN
    ( WORD | PUNCTUATION | SPECIALS | NEWLINE! | P_STAR | ML_COMMENT_BEGIN |
      DOC_COMMENT_BEGIN)*
    ML_COMMENT_END
	{ #mlComment = #([INODE_COMMENT, "mlComment"], #mlComment);
	  ((TokenAST)#mlComment).setComment(true);
	}
  ;

//----------------------------------------------------------------------------
// The Comment scanner
//----------------------------------------------------------------------------

class CommentLexer extends Lexer;
options
{
  // longestPossible = true;  // gobble characters to find the longest match
  testLiterals = false;    // don't automatically test for literals
  k = 4;                   // four characters of lookahead
  charVocabulary = '\3'..'\377' ;
}

{
  public void newline()
  {
    super.newline();
    ((InputState)inputState).newline();
  }

  public void consume() throws antlr.CharStreamException
  {
    ((InputState)inputState).consume(text);
    super.consume();
  }

  protected Token makeToken(int t)
  {
    TokenAST tok = (TokenAST)super.makeToken(t);
    ((InputState)inputState).processToken(tok);
	tok.setComment(true);
    return tok;
  }
}

WORD : (( '0'..'9') | ('A'..'Z') | ('a'..'z') | '_' |
	  ('\300' .. '\326') | ('\330' .. '\366') | ('\370' .. '\377'))* ;

PUNCTUATION : (	'!' | '"' | '\'' | '(' | ')' | ',' | '-' | '.' |
	  ':' | ';' | '?'  | '[' | ']' | '`' | '{' | '}' |
	  '\253' | '\264' | '\273' | '\277') ;

SPECIALS : ('#' | '$' | '%' | '&' | '+' | '<' | '=' |
	  '/' | '>' | '@' | '\\' | '^' | '|' | '~' |
	  ('\241' .. '\252') | ('\254' .. '\263') | ('\265' .. '\272') |
	  ('\274' .. '\276') | '\327' | '\367' ) ; 

// Whitespace -- ignored
SPACE : (    ' '
	| ( '\t'
		{ ((InputState)inputState).column +=
		  					7 - ((((InputState)inputState).column-1) % 8);
		}
	  )
	| '\f' ) { _ttype = Token.SKIP; } ;

NEWLINE	: // handle newlines
	( "\r\n" | // Evil DOS
	  '\r'   | // Macintosh
	  '\n'   ) // Unix (the right way)
	{ newline(); } ;

P_STAR : '*';

// multiple-line comments
ML_COMMENT_BEGIN : "/*" ;

// multiple-line comments
DOC_COMMENT_BEGIN : "/**" ;

ML_COMMENT_END: "*/" { ((InputState)inputState).terminate(); } ;
