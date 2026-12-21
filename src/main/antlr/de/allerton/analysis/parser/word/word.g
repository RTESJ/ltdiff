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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/word/word.g.rca $
 * $Revision: 1.17 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:26 2009 $
 * $State: Released $
 */

  package de.allerton.analysis.parser.word;

  // Include classes used by all parsers and lexers in this file.

  import de.allerton.analysis.parser.InputState;
  import de.allerton.analysis.parser.TokenAST;
  import java.io.InputStream;
  import java.io.InputStreamReader;
  import java.io.FileInputStream;
  import java.io.IOException;
}

// tell ANTLR that we want to generate Java source code
options
{
  language="Java";
}

//-----------------------------------------------------------------------------
// Define a Parser, calling it WordParser
//-----------------------------------------------------------------------------

// Import the necessary classes
{
  import antlr.CharBuffer;
  import antlr.collections.AST;
  import de.allerton.analysis.parser.ASTVisitor;
  import de.allerton.analysis.parser.SymbolTable;

  /**
 * This is a class for parsing unsupported programming languages.
 * @author James J. Hunt (jjh@ira.uka.de), Guido Malpohl (malpohl@gmx.de)
 */
}

class WordParser extends Parser;
options
{
  k = 2;			  // two token lookahead
  exportVocab=Word;	          // Call its vocabulary "Word"
  codeGenMakeSwitchThreshold = 2; // Some optimizations
  codeGenBitsetTestThreshold = 3;
  defaultErrorHandler = true;
  buildAST = true;
  //classHeaderSuffix = DifferenceParser;
}

// Define some methods and variables to use in the generated parser.

{
  /**
   * This routine parses an input stream and returns the created AST.
   */
  public static TokenAST makeAST(InputStream s, SymbolTable sym)
  throws IOException, antlr.TokenStreamException, antlr.RecognitionException
  {
    InputState inputState = new InputState(s);
    WordLexer lexer = new WordLexer(inputState);
    lexer.setTokenObjectClass("de.allerton.analysis.parser.TokenAST");
	
    // Create a parser that reads from the scanner
    WordParser parser = new WordParser(lexer);
    parser.setASTFactory(new de.allerton.analysis.parser.TokenASTFactory(parser));
    parser.setASTNodeType("de.allerton.analysis.parser.TokenAST");    
    // parser.setSymbolTable(sym);
    // start parsing at the compilationUnit rule
    parser.file();
	
    return (TokenAST)parser.getAST();
  }

  /**
   * The main routine is just for testing.
   */
  /*
  public static void main(String[] args) throws Exception
  {
    try
      {
	InputStream in = new FileInputStream(args[0]);
	WordParser parser = new WordParser(in);
	AST ast = parser.makeAST();
	ASTVisitor visitor = new ASTVisitor(System.err);
	visitor.visit(ast);
      }
    catch(Exception e)
      {
	System.err.println("exception: " + e);
	throw e;   // so we can get stack trace
      }      
  }
  */
}

file : ( WORD | PUNCTUATION | SPECIALS )* EOF ;

//----------------------------------------------------------------------------
// The Word scanner
//----------------------------------------------------------------------------

class WordLexer extends Lexer;
options
{
  exportVocab = Word;        // call the vocabulary "Word"
  testLiterals = false;    // don't automatically test for literals
  k = 2;                   // two characters of lookahead
  charVocabulary = '\u0000'..'\u00FF';
}

{
  public void newline()
  {
    super.newline();
    ((InputState)inputState).newline();
    ((InputState)inputState).makeLastTokenTerminator();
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
    return tok;
  }
}

WORD 
options { paraphrase = "an identifier"; }
  : (( '0'..'9') | ('A'..'Z') | ('a'..'z') | ('\300' .. '\326')
	| ('\330' .. '\366') | ('\370' .. '\377'))+
  ;

PUNCTUATION
  : ( '!' | '"' | '\'' | '(' | ')' | ',' | '-' | '.' | ':' | ';' | '?'
	| '[' | ']' | '`' | '{' | '}' | '\253' | '\264' | '\273' | '\277')
  ;

SPECIALS
  : ('#' | '$' | '%' | '&' | '+' | '<' | '=' | '*' | '/' | '>' | '@'
	| '\\' | '^' | '_' | '|' | '~' | ('\241' .. '\252') | ('\254' .. '\263')
	| ('\265' .. '\272') | ('\274' .. '\276') | '\327' | '\367' 
	| ('\200' .. '\237')
	)
  ; 

// Whitespace -- ignored
WS	:	(	' '
		|	'\t'
			{ ((InputState)inputState).column +=
		               7 - ((((InputState)inputState).column-1) % 8);
			}
		|	'\f'
			// handle newlines
		|	(	options {generateAmbigWarnings=false;}
			:	"\r\n"  // Evil DOS
			{ ((InputState)inputState).position--; }
			|	'\r'    // Macintosh
			|	'\n'    // Unix (the right way)
			)
			{ newline(); }
		)+
		{ _ttype = Token.SKIP; }
	;
