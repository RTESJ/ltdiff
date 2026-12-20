// $ANTLR 2.7.1: "comment.g" -> "CommentLexer.java"$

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

public interface CommentTokenTypes {
	int EOF = 1;
	int NULL_TREE_LOOKAHEAD = 3;
	int SEMI = 4;
	int WORD = 5;
	int PUNCTUATION = 6;
	int SPECIALS = 7;
	int NEWLINE = 8;
	int SPACE = 9;
	int ELLIPSIS = 10;
	int DOT = 11;
	int INODE_COMMENT = 15;
	int INODE_FILE = 16;
	int INODE_BLOCK = 17;
	int INODE_DEFINE = 18;
	int INODE_DEFINE_SYNTAX = 19;
	int INODE_VECTOR = 20;
	int INODE_LIST = 21;
	int INODE_IDENTIFIER = 22;
	int INODE_CONSTANT = 23;
	int INODE_QUOTATION = 24;
	int INODE_CALL = 25;
	int INODE_LAMBDA = 26;
	int INODE_COND = 27;
	int INODE_BODY = 28;
	int INODE_SET = 29;
	int INODE_LET = 30;
	int INODE_LETSTAR = 31;
	int INODE_LETREC = 32;
	int INODE_DO = 33;
	int INODE_DELAY = 34;
	int INODE_MACRO_BLOCK = 35;
	int INODE_QUASIQUOTE = 36;
	int INODE_UNQUOTE = 37;
	int INODE_UNQUOTE_SPLICING = 38;
	int INODE_SYNTAX_RULES = 39;
	int INODE_SYNTAX_RULE = 40;
	int COMMENT_BEGIN = 41;
}
