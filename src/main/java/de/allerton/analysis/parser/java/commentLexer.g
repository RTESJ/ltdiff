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
 * $Source: /home/i41s28/rce/archive/src/java/durasoft/analysis/parser/java/java.g.rca $
 * $Revision: 1.23 $
 * $Aliases:  $
 * $Author: malpohl $
 * $Date: Fri Aug  6 17:10:40 1999 $
 * $State: Experimental $
 */

package de.allerton.analysis.parser.java;

// Include classes used by all parsers and lexers in this file.

import de.allerton.analysis.parser.SlaveTokenizer;
import de.allerton.analysis.parser.ChameleonTokenizer;
import de.allerton.analysis.parser.PlaceKeeper;
}

options { language="Java"; }

class LineCommentLexer extends Lexer;

options {
	testLiterals=false;
	k=4;
	classHeaderSuffix=SlaveTokenizer;
	charVocabulary='\3'..'\377' ;
}

{
  // This must agree with ChameleonTokenizer initialization!
  protected final int BASE_SCANNER = 0;

  ChameleonTokenizer _master;
  PlaceKeeper _position;

  public LineCommentLexer(CharBuffer buffer, PlaceKeeper position) {
      this(buffer);
      _position = position;
  }

  public void consume() throws IOException {
      _position.consume(text.length());
      super.consume();
  }

  protected Token makeToken(int type) {
      return _position.makeToken(type, getText());
  }
 
  public void newline() { line = _position.newline(); }
  

  public void setControlTokenizer(ChameleonTokenizer master)
  {
    _master = master;
  }

  public void selectTokenizer(int index)
  {
    _master.selectTokenizer(index);
  }
}
WORD :(( '0'..'9') | ('A'..'Z') | ('a'..'z') |
	('\300' .. '\326') | ('\330' .. '\366') | ('\370' .. '\377'))* ;

PUNCTUATION :(	'!' | '"' | '\'' | '(' | ')' | ',' | '-' | '.' |
		':' | ';' | '?'  | '[' | ']' | '`' | '{' | '}' |
		'\253' | '\264' | '\273' | '\277') ;

SPECIALS :('#' | '$' | '%' | '&' | '+' | '<' | '=' |
	    '/' | '>' | '@' | '\\' | '^' | '_' | '|' | '~' |
	    ('\241' .. '\252') | ('\254' .. '\263') | ('\265' .. '\272') |
	    ('\274' .. '\276') | '\327' | '\367' ) ;

SPACE :( ' ' |	'\t' |	'\f' ) { _ttype = Token.SKIP; } ;

NEWLINE :// handle newlines
  ( "\r\n" | // Evil DOS
    '\r'   | // Macintosh
    '\n'   ) // Unix (the right way)
  { newline(); selectTokenizer(BASE_SCANNER); } ;

P_STAR :'*';

class CommentLexer extends Lexer;

options {
	tokenVocabulary=Java;
	testLiterals=false;
	k=4;
	classHeaderSuffix=SlaveTokenizer;
	charVocabulary='\3'..'\377' ;
}

{
  // This must agree with ChameleonTokenizer initialization!
  protected final int BASE_SCANNER = 0;

  ChameleonTokenizer _master;
  PlaceKeeper _position;

  public CommentLexer(CharBuffer buffer, PlaceKeeper position) {
      this(buffer);
      _position = position;
  }

  public void consume() throws IOException {
      _position.consume(text.length());
      super.consume();
  }

  protected Token makeToken(int type) {
      return _position.makeToken(type, getText());
  }
 
  public void newline() { line = _position.newline(); }
  

  public void setControlTokenizer(ChameleonTokenizer master)
  {
    _master = master;
  }

  public void selectTokenizer(int index)
  {
    _master.selectTokenizer(index);
  }
}
NEWLINE :// handle newlines
  ( "\r\n" | // Evil DOS
    '\r'   | // Macintosh
    '\n'   ) // Unix (the right way)
  { newline(); _ttype = Token.SKIP; } ;

ML_COMMENT_BEGIN :"/*" ;

DOC_COMMENT_BEGIN :"/**" ;

ML_COMMENT_END :"*/" { selectTokenizer(BASE_SCANNER); } ;

// inherited from grammar LineCommentLexer
WORD :(( '0'..'9') | ('A'..'Z') | ('a'..'z') |
	('\300' .. '\326') | ('\330' .. '\366') | ('\370' .. '\377'))* ;

// inherited from grammar LineCommentLexer
PUNCTUATION :(	'!' | '"' | '\'' | '(' | ')' | ',' | '-' | '.' |
		':' | ';' | '?'  | '[' | ']' | '`' | '{' | '}' |
		'\253' | '\264' | '\273' | '\277') ;

// inherited from grammar LineCommentLexer
SPECIALS :('#' | '$' | '%' | '&' | '+' | '<' | '=' |
	    '/' | '>' | '@' | '\\' | '^' | '_' | '|' | '~' |
	    ('\241' .. '\252') | ('\254' .. '\263') | ('\265' .. '\272') |
	    ('\274' .. '\276') | '\327' | '\367' ) ;

// inherited from grammar LineCommentLexer
SPACE :( ' ' |	'\t' |	'\f' ) { _ttype = Token.SKIP; } ;

// inherited from grammar LineCommentLexer
P_STAR :'*';
