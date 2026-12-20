// $ANTLR 2.7.1: "word.g" -> "WordParser.java"$

  /************************************************************************
 *									*
 * This file is part of James J. Hunt's Doctoral Thesis.		*
 *									*
 * Any usage without the permission of the author is prohibitted.	*
 *									*
 * Copyright 1997--2009 by James J. Hunt				*
 * Neue Straße 33, D-76297 Stutensee, Germany    			*
 *									*
 ************************************************************************/
  /*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/word/word.g.rca $
 * $Revision: 1.14 $
 * $Aliases: Release_5.0_beta_1 $
 * $Author: jjh $
 * $Date: Wed Jul 26 14:46:16 2006 $
 * $State: Stable $
 */

  package de.allerton.analysis.parser.word;

  // Include classes used by all parsers and lexers in this file.

  import de.allerton.analysis.parser.InputState;
  import de.allerton.analysis.parser.TokenAST;
  import java.io.InputStream;
  import java.io.InputStreamReader;
  import java.io.FileInputStream;
  import java.io.IOException;

import antlr.TokenBuffer;
import antlr.TokenStreamException;
import antlr.TokenStreamIOException;
import antlr.ANTLRException;
import antlr.LLkParser;
import antlr.Token;
import antlr.TokenStream;
import antlr.RecognitionException;
import antlr.NoViableAltException;
import antlr.MismatchedTokenException;
import antlr.SemanticException;
import antlr.ParserSharedInputState;
import antlr.collections.impl.BitSet;
import antlr.collections.AST;
import antlr.ASTPair;
import antlr.collections.impl.ASTArray;

  import antlr.CharBuffer;
  import antlr.collections.AST;
  import de.allerton.analysis.parser.ASTVisitor;
  import de.allerton.analysis.parser.SymbolTable;

  /**
 * This is a class for parsing unsupported programming languages.
 * @author James J. Hunt (jjh@ira.uka.de), Guido Malpohl (malpohl@gmx.de)
 */

public class WordParser extends antlr.LLkParser
       implements WordTokenTypes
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
    parser.setASTFactory(new de.allerton.analysis.parser.TokenASTFactory());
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

protected WordParser(TokenBuffer tokenBuf, int k) {
  super(tokenBuf,k);
  tokenNames = _tokenNames;
}

public WordParser(TokenBuffer tokenBuf) {
  this(tokenBuf,2);
}

protected WordParser(TokenStream lexer, int k) {
  super(lexer,k);
  tokenNames = _tokenNames;
}

public WordParser(TokenStream lexer) {
  this(lexer,2);
}

public WordParser(ParserSharedInputState state) {
  super(state,2);
  tokenNames = _tokenNames;
}

	public final void file() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		AST file_AST = null;
		
		try {      // for error handling
			{
			_loop3:
			do {
				switch ( LA(1)) {
				case WORD:
				{
					AST tmp1_AST = null;
					tmp1_AST = (AST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp1_AST);
					match(WORD);
					break;
				}
				case PUNCTUATION:
				{
					AST tmp2_AST = null;
					tmp2_AST = (AST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp2_AST);
					match(PUNCTUATION);
					break;
				}
				case SPECIALS:
				{
					AST tmp3_AST = null;
					tmp3_AST = (AST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp3_AST);
					match(SPECIALS);
					break;
				}
				default:
				{
					break _loop3;
				}
				}
			} while (true);
			}
			AST tmp4_AST = null;
			tmp4_AST = (AST)astFactory.create(LT(1));
			astFactory.addASTChild(currentAST, tmp4_AST);
			match(Token.EOF_TYPE);
			file_AST = (AST)currentAST.root;
		}
		catch (RecognitionException ex) {
			reportError(ex);
			consume();
			consumeUntil(_tokenSet_0);
		}
		returnAST = file_AST;
	}
	
	
	public static final String[] _tokenNames = {
		"<0>",
		"EOF",
		"<2>",
		"NULL_TREE_LOOKAHEAD",
		"an identifier",
		"PUNCTUATION",
		"SPECIALS",
		"WS"
	};
	
	private static final long _tokenSet_0_data_[] = { 2L, 0L };
	public static final BitSet _tokenSet_0 = new BitSet(_tokenSet_0_data_);
	
	}
