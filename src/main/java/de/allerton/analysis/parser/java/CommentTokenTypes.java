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

public interface CommentTokenTypes {
	int EOF = 1;
	int NULL_TREE_LOOKAHEAD = 3;
	int INODE_SPECIAL = 4;
	int INODE_FILE = 5;
	int INODE_MODULE = 6;
	int INODE_IMPORT = 7;
	int INODE_BLOCK = 8;
	int INODE_CALL_ARGUMENTS = 9;
	int INODE_DEFINE_ARGUMENTS = 10;
	int INODE_CLASS = 11;
	int INODE_METHOD = 12;
	int INODE_ROUTINE = 13;
	int INODE_VARIABLE = 14;
	int INODE_QUALIFIERS = 15;
	int INODE_NAME = 16;
	int INODE_INHERIT = 17;
	int INODE_COMMENT = 18;
	int INODE_TYPE = 19;
	int INODE_STATEMENT = 20;
	int INODE_ARRAY_INITIALIZER = 21;
	int INODE_EXPRESSION = 22;
	int INODE_ASSIGNMENT_EXPR = 23;
	int INODE_COND_TEST_EXPR = 24;
	int INODE_LOGICAL_EXPR = 25;
	int INODE_INCL_OR_EXPR = 26;
	int INODE_EXCL_OR_EXPR = 27;
	int INODE_AND_EXPR = 28;
	int INODE_EQUAL_EXPR = 29;
	int INODE_REL_EXPR = 30;
	int INODE_SHIFT_EXPR = 31;
	int INODE_ADD_EXPR = 32;
	int INODE_MULT_EXPR = 33;
	int INODE_CAST_EXPR = 34;
	int INODE_POSTFIX_EXPR = 35;
	int INODE_PRIMARY_EXPR = 36;
	int INODE_NEW_EXPR = 37;
	int INODE_UNARY_EXPR = 38;
	int INODE_INSTANCE_EXPR = 39;
	int INODE_PARAMETER_LIST = 40;
	int INODE_CONSTANT = 41;
	int DOC_COMMENT_BEGIN = 42;
	int ML_COMMENT_BEGIN = 43;
	int SL_COMMENT_BEGIN = 44;
	int WORD = 45;
	int PUNCTUATION = 46;
	int SPECIALS = 47;
	int NEWLINE = 48;
	int P_STAR = 49;
	int ML_COMMENT_END = 50;
	int SPACE = 51;
}
