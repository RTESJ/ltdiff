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
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/comment.g.rca $
   * $Revision: 1.12 $
   * $Aliases: Release_5.0_beta_1 $
   * $Author: jjh $
   * $Date: Wed Jul 26 14:46:05 2006 $
   * $State: Stable $
   */
  
  package de.allerton.analysis.parser.java;
  
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.InputState;
  
  import de.allerton.analysis.parser.java.symtab.*;
  import java.util.Vector;
  import java.util.Stack;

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

	public final void lineComment() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST lineComment_AST = null;
		
		try {      // for error handling
			TokenAST tmp1_AST = null;
			tmp1_AST = (TokenAST)astFactory.create(LT(1));
			astFactory.addASTChild(currentAST, tmp1_AST);
			match(SL_COMMENT_BEGIN);
			{
			_loop3:
			do {
				switch ( LA(1)) {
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
				case P_STAR:
				{
					TokenAST tmp5_AST = null;
					tmp5_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp5_AST);
					match(P_STAR);
					break;
				}
				case ML_COMMENT_BEGIN:
				{
					TokenAST tmp6_AST = null;
					tmp6_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp6_AST);
					match(ML_COMMENT_BEGIN);
					break;
				}
				case DOC_COMMENT_BEGIN:
				{
					TokenAST tmp7_AST = null;
					tmp7_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp7_AST);
					match(DOC_COMMENT_BEGIN);
					break;
				}
				case ML_COMMENT_END:
				{
					TokenAST tmp8_AST = null;
					tmp8_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp8_AST);
					match(ML_COMMENT_END);
					break;
				}
				default:
				{
					break _loop3;
				}
				}
			} while (true);
			}
			TokenAST tmp9_AST = null;
			tmp9_AST = (TokenAST)astFactory.create(LT(1));
			match(NEWLINE);
			lineComment_AST = (TokenAST)currentAST.root;
			lineComment_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_COMMENT,"lineComment")).add(lineComment_AST));
				  ((TokenAST)lineComment_AST).setComment(true);
				
			currentAST.root = lineComment_AST;
			currentAST.child = lineComment_AST!=null &&lineComment_AST.getFirstChild()!=null ?
				lineComment_AST.getFirstChild() : lineComment_AST;
			currentAST.advanceChildToEnd();
			lineComment_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			reportError(ex);
			consume();
			consumeUntil(_tokenSet_0);
		}
		returnAST = lineComment_AST;
	}
	
	public final void docComment() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST docComment_AST = null;
		
		try {      // for error handling
			TokenAST tmp10_AST = null;
			tmp10_AST = (TokenAST)astFactory.create(LT(1));
			astFactory.addASTChild(currentAST, tmp10_AST);
			match(DOC_COMMENT_BEGIN);
			{
			_loop6:
			do {
				switch ( LA(1)) {
				case WORD:
				{
					TokenAST tmp11_AST = null;
					tmp11_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp11_AST);
					match(WORD);
					break;
				}
				case PUNCTUATION:
				{
					TokenAST tmp12_AST = null;
					tmp12_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp12_AST);
					match(PUNCTUATION);
					break;
				}
				case SPECIALS:
				{
					TokenAST tmp13_AST = null;
					tmp13_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp13_AST);
					match(SPECIALS);
					break;
				}
				case NEWLINE:
				{
					TokenAST tmp14_AST = null;
					tmp14_AST = (TokenAST)astFactory.create(LT(1));
					match(NEWLINE);
					break;
				}
				case P_STAR:
				{
					TokenAST tmp15_AST = null;
					tmp15_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp15_AST);
					match(P_STAR);
					break;
				}
				case ML_COMMENT_BEGIN:
				{
					TokenAST tmp16_AST = null;
					tmp16_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp16_AST);
					match(ML_COMMENT_BEGIN);
					break;
				}
				case DOC_COMMENT_BEGIN:
				{
					TokenAST tmp17_AST = null;
					tmp17_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp17_AST);
					match(DOC_COMMENT_BEGIN);
					break;
				}
				default:
				{
					break _loop6;
				}
				}
			} while (true);
			}
			TokenAST tmp18_AST = null;
			tmp18_AST = (TokenAST)astFactory.create(LT(1));
			astFactory.addASTChild(currentAST, tmp18_AST);
			match(ML_COMMENT_END);
			docComment_AST = (TokenAST)currentAST.root;
			docComment_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_COMMENT,"docComment")).add(docComment_AST));
				  ((TokenAST)docComment_AST).setComment(true);
				
			currentAST.root = docComment_AST;
			currentAST.child = docComment_AST!=null &&docComment_AST.getFirstChild()!=null ?
				docComment_AST.getFirstChild() : docComment_AST;
			currentAST.advanceChildToEnd();
			docComment_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			reportError(ex);
			consume();
			consumeUntil(_tokenSet_0);
		}
		returnAST = docComment_AST;
	}
	
	public final void mlComment() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST mlComment_AST = null;
		
		try {      // for error handling
			TokenAST tmp19_AST = null;
			tmp19_AST = (TokenAST)astFactory.create(LT(1));
			astFactory.addASTChild(currentAST, tmp19_AST);
			match(ML_COMMENT_BEGIN);
			{
			_loop9:
			do {
				switch ( LA(1)) {
				case WORD:
				{
					TokenAST tmp20_AST = null;
					tmp20_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp20_AST);
					match(WORD);
					break;
				}
				case PUNCTUATION:
				{
					TokenAST tmp21_AST = null;
					tmp21_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp21_AST);
					match(PUNCTUATION);
					break;
				}
				case SPECIALS:
				{
					TokenAST tmp22_AST = null;
					tmp22_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp22_AST);
					match(SPECIALS);
					break;
				}
				case NEWLINE:
				{
					TokenAST tmp23_AST = null;
					tmp23_AST = (TokenAST)astFactory.create(LT(1));
					match(NEWLINE);
					break;
				}
				case P_STAR:
				{
					TokenAST tmp24_AST = null;
					tmp24_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp24_AST);
					match(P_STAR);
					break;
				}
				case ML_COMMENT_BEGIN:
				{
					TokenAST tmp25_AST = null;
					tmp25_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp25_AST);
					match(ML_COMMENT_BEGIN);
					break;
				}
				case DOC_COMMENT_BEGIN:
				{
					TokenAST tmp26_AST = null;
					tmp26_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp26_AST);
					match(DOC_COMMENT_BEGIN);
					break;
				}
				default:
				{
					break _loop9;
				}
				}
			} while (true);
			}
			TokenAST tmp27_AST = null;
			tmp27_AST = (TokenAST)astFactory.create(LT(1));
			astFactory.addASTChild(currentAST, tmp27_AST);
			match(ML_COMMENT_END);
			mlComment_AST = (TokenAST)currentAST.root;
			mlComment_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_COMMENT,"mlComment")).add(mlComment_AST));
				  ((TokenAST)mlComment_AST).setComment(true);
				
			currentAST.root = mlComment_AST;
			currentAST.child = mlComment_AST!=null &&mlComment_AST.getFirstChild()!=null ?
				mlComment_AST.getFirstChild() : mlComment_AST;
			currentAST.advanceChildToEnd();
			mlComment_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			reportError(ex);
			consume();
			consumeUntil(_tokenSet_0);
		}
		returnAST = mlComment_AST;
	}
	
	
	public static final String[] _tokenNames = {
		"<0>",
		"EOF",
		"<2>",
		"NULL_TREE_LOOKAHEAD",
		"INODE_SPECIAL",
		"INODE_FILE",
		"INODE_MODULE",
		"INODE_IMPORT",
		"INODE_BLOCK",
		"INODE_CALL_ARGUMENTS",
		"INODE_DEFINE_ARGUMENTS",
		"INODE_CLASS",
		"INODE_METHOD",
		"INODE_ROUTINE",
		"INODE_VARIABLE",
		"INODE_QUALIFIERS",
		"INODE_NAME",
		"INODE_INHERIT",
		"INODE_COMMENT",
		"INODE_TYPE",
		"INODE_STATEMENT",
		"INODE_ARRAY_INITIALIZER",
		"INODE_EXPRESSION",
		"INODE_ASSIGNMENT_EXPR",
		"INODE_COND_TEST_EXPR",
		"INODE_LOGICAL_EXPR",
		"INODE_INCL_OR_EXPR",
		"INODE_EXCL_OR_EXPR",
		"INODE_AND_EXPR",
		"INODE_EQUAL_EXPR",
		"INODE_REL_EXPR",
		"INODE_SHIFT_EXPR",
		"INODE_ADD_EXPR",
		"INODE_MULT_EXPR",
		"INODE_CAST_EXPR",
		"INODE_POSTFIX_EXPR",
		"INODE_PRIMARY_EXPR",
		"INODE_NEW_EXPR",
		"INODE_UNARY_EXPR",
		"INODE_INSTANCE_EXPR",
		"INODE_PARAMETER_LIST",
		"INODE_CONSTANT",
		"DOC_COMMENT_BEGIN",
		"ML_COMMENT_BEGIN",
		"SL_COMMENT_BEGIN",
		"WORD",
		"PUNCTUATION",
		"SPECIALS",
		"NEWLINE",
		"P_STAR",
		"ML_COMMENT_END",
		"SPACE"
	};
	
	private static final long _tokenSet_0_data_[] = { 2L, 0L };
	public static final BitSet _tokenSet_0 = new BitSet(_tokenSet_0_data_);
	
	}
