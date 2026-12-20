// $ANTLR 2.7.1: "comment.g" -> "CommentLexer.java"$

  /************************************************************************
   *                                   									  *
   * This file is part of James J. Hunt's Doctoral Thesis.		          *
   *									                                  *
   * Any usage without the permission of the author is prohibitted.	      *
   *									                                  *
   * Copyright 1997--2009 by James J. Hunt				                  *
   * Neue Straße 33, D-76297 Stutensee, Germany    			              *
   *									                                  *
   ************************************************************************/
  /*
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/c/comment.g.rca $
   * $Revision: 1.7 $
   * $Aliases: Release_5.0_beta_1 $
   * $Author: jjh $
   * $Date: Wed Jul 26 14:46:05 2006 $
   * $State: Stable $
   */
  
  package de.allerton.analysis.parser.c;
  
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.InputState;
  
  import java.util.Vector;
  import java.util.Stack;

public interface CommentTokenTypes {
	int EOF = 1;
	int NULL_TREE_LOOKAHEAD = 3;
	int INODE_FILE = 4;
	int INODE_STATEMENT = 5;
	int INODE_VARIABLE = 6;
	int INODE_QUALIFIERS = 7;
	int INODE_TYPE = 8;
	int INODE_NAME = 9;
	int INODE_DEFINE_ARGUMENTS = 10;
	int INODE_COMMENT = 11;
	int ML_COMMENT_BEGIN = 12;
	int SL_COMMENT_BEGIN = 13;
	int WORD = 14;
	int PUNCTUATION = 15;
	int SPECIALS = 16;
	int NEWLINE = 17;
	int P_STAR = 18;
	int ML_COMMENT_END = 19;
	int SPACE = 20;
}
