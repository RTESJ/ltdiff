// $ANTLR 2.7.1: "comment.g" -> "CommentParser.java"$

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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/scheme/comment.g.rca $
 * $Revision: 1.9 $
 * $Aliases: Release_5.0_beta_1 $
 * $Author: jjh $
 * $Date: Wed Jul 26 14:46:16 2006 $
 * $State: Stable $
 */

  package de.allerton.analysis.parser.scheme;

  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.InputState;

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

public class CommentParser extends antlr.LLkParser
       implements CommentTokenTypes
 {

  public void setup()
  {
    setASTFactory(new de.allerton.analysis.parser.TokenASTFactory());
    setASTNodeType("de.allerton.analysis.parser.TokenAST");
  }

protected CommentParser(TokenBuffer tokenBuf, int k) {
  super(tokenBuf,k);
  tokenNames = _tokenNames;
}

public CommentParser(TokenBuffer tokenBuf) {
  this(tokenBuf,2);
}

protected CommentParser(TokenStream lexer, int k) {
  super(lexer,k);
  tokenNames = _tokenNames;
}

public CommentParser(TokenStream lexer) {
  this(lexer,2);
}

public CommentParser(ParserSharedInputState state) {
  super(state,2);
  tokenNames = _tokenNames;
}

	public final void comment() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST comment_AST = null;
		Token  semi = null;
		TokenAST semi_AST = null;
		
		try {      // for error handling
			semi = LT(1);
			semi_AST = (TokenAST)astFactory.create(semi);
			astFactory.addASTChild(currentAST, semi_AST);
			match(SEMI);
			{
			_loop3:
			do {
				switch ( LA(1)) {
				case SEMI:
				{
					TokenAST tmp1_AST = null;
					tmp1_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp1_AST);
					match(SEMI);
					break;
				}
				case WORD:
				{
					TokenAST tmp2_AST = null;
					tmp2_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp2_AST);
					match(WORD);
					break;
				}
				case PUNCTUATION:
				{
					TokenAST tmp3_AST = null;
					tmp3_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp3_AST);
					match(PUNCTUATION);
					break;
				}
				case SPECIALS:
				{
					TokenAST tmp4_AST = null;
					tmp4_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp4_AST);
					match(SPECIALS);
					break;
				}
				case COMMENT_BEGIN:
				{
					TokenAST tmp5_AST = null;
					tmp5_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp5_AST);
					match(COMMENT_BEGIN);
					break;
				}
				default:
				{
					break _loop3;
				}
				}
			} while (true);
			}
			TokenAST tmp6_AST = null;
			tmp6_AST = (TokenAST)astFactory.create(LT(1));
			match(NEWLINE);
			comment_AST = (TokenAST)currentAST.root;
			comment_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_COMMENT,"comment")).add(comment_AST));
				  ((TokenAST)comment_AST).setComment(true);
				  comment_AST.setPosition(((TokenAST)semi).getPosition());
			currentAST.root = comment_AST;
			currentAST.child = comment_AST!=null &&comment_AST.getFirstChild()!=null ?
				comment_AST.getFirstChild() : comment_AST;
			currentAST.advanceChildToEnd();
			comment_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			reportError(ex);
			consume();
			consumeUntil(_tokenSet_0);
		}
		returnAST = comment_AST;
	}
	
	
	public static final String[] _tokenNames = {
		"<0>",
		"EOF",
		"<2>",
		"NULL_TREE_LOOKAHEAD",
		"SEMI",
		"WORD",
		"PUNCTUATION",
		"SPECIALS",
		"NEWLINE",
		"SPACE",
		"ELLIPSIS",
		"DOT",
		"<12>",
		"<13>",
		"<14>",
		"INODE_COMMENT",
		"INODE_FILE",
		"INODE_BLOCK",
		"INODE_DEFINE",
		"INODE_DEFINE_SYNTAX",
		"INODE_VECTOR",
		"INODE_LIST",
		"INODE_IDENTIFIER",
		"INODE_CONSTANT",
		"INODE_QUOTATION",
		"INODE_CALL",
		"INODE_LAMBDA",
		"INODE_COND",
		"INODE_BODY",
		"INODE_SET",
		"INODE_LET",
		"INODE_LETSTAR",
		"INODE_LETREC",
		"INODE_DO",
		"INODE_DELAY",
		"INODE_MACRO_BLOCK",
		"INODE_QUASIQUOTE",
		"INODE_UNQUOTE",
		"INODE_UNQUOTE_SPLICING",
		"INODE_SYNTAX_RULES",
		"INODE_SYNTAX_RULE",
		"COMMENT_BEGIN"
	};
	
	private static final long _tokenSet_0_data_[] = { 2L, 0L };
	public static final BitSet _tokenSet_0 = new BitSet(_tokenSet_0_data_);
	
	}
