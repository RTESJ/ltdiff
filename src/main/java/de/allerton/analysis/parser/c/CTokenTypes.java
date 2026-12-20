// $ANTLR 2.7.1: "c.g" -> "CParser.java"$

  /************************************************************************
   *									                                  *
   * This file is part of James J. Hunt's Doctoral Thesis.		          *
   *									                                  *
   * Any usage without the permission of the author is prohibitted.	      *
   *									                                  *
   * Copyright 1997--2009 by James J. Hunt				                  *
   * Neue Straße 33, D-76297 Stutensee, Germany    			              *
   *									                                  *
   ************************************************************************/
  
  /*
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/c/c.g.rca $
   * $Revision: 1.12 $
   * $Aliases: Release_5.0_beta_1 $
   * $Author: jjh $
   * $Date: Wed Jul 26 14:46:05 2006 $
   * $State: Stable $
   */
  
  package de.allerton.analysis.parser.c;
  
  import de.allerton.analysis.parser.InputState;
  import de.allerton.analysis.parser.TokenASTFactory;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.PushbackLexer;
  import java.io.InputStream;
  import java.io.InputStreamReader;
  import java.io.FileInputStream;
  import java.io.IOException;

public interface CTokenTypes {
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
	int LITERAL_void = 21;
	int LITERAL_long = 22;
	int LITERAL_double = 23;
	int LITERAL_signed = 24;
	int LITERAL_unsigned = 25;
	int LITERAL_char = 26;
	int LITERAL_short = 27;
	int LITERAL_int = 28;
	int LITERAL_float = 29;
	int IDENT = 30;
	int LITERAL_static = 31;
	int LITERAL_inline = 32;
	int LITERAL_const = 33;
	int LITERAL_volatile = 34;
	int SEMI = 35;
	int COMMA = 36;
	int LBRACK = 37;
	int RBRACK = 38;
	int ASSIGN = 39;
	int LCURLY = 40;
	int RCURLY = 41;
	int LPAREN = 42;
	int RPAREN = 43;
	int LITERAL_final = 44;
	int COLON = 45;
	int LITERAL_if = 46;
	int LITERAL_else = 47;
	int LITERAL_for = 48;
	int LITERAL_while = 49;
	int LITERAL_do = 50;
	int LITERAL_break = 51;
	int LITERAL_continue = 52;
	int LITERAL_return = 53;
	int LITERAL_switch = 54;
	int LITERAL_case = 55;
	int LITERAL_default = 56;
	int LITERAL_throw = 57;
	int LITERAL_synchronized = 58;
	int LITERAL_try = 59;
	int LITERAL_finally = 60;
	int LITERAL_catch = 61;
	int PLUS_ASSIGN = 62;
	int MINUS_ASSIGN = 63;
	int STAR_ASSIGN = 64;
	int DIV_ASSIGN = 65;
	int MOD_ASSIGN = 66;
	int SR_ASSIGN = 67;
	int BSR_ASSIGN = 68;
	int SL_ASSIGN = 69;
	int BAND_ASSIGN = 70;
	int BXOR_ASSIGN = 71;
	int BOR_ASSIGN = 72;
	int QUESTION = 73;
	int LOR = 74;
	int LAND = 75;
	int BOR = 76;
	int BXOR = 77;
	int BAND = 78;
	int NOT_EQUAL = 79;
	int EQUAL = 80;
	int LT = 81;
	int GT = 82;
	int LE = 83;
	int GE = 84;
	int SL = 85;
	int SR = 86;
	int BSR = 87;
	int PLUS = 88;
	int MINUS = 89;
	int STAR = 90;
	int DIV = 91;
	int MOD = 92;
	int INC = 93;
	int DEC = 94;
	int BNOT = 95;
	int LNOT = 96;
	int LITERAL_instanceof = 97;
	int DOT = 98;
	int LITERAL_this = 99;
	int LITERAL_class = 100;
	int LITERAL_null = 101;
	int LITERAL_new = 102;
	int NUM_INT = 103;
	int CHAR_LITERAL = 104;
	int STRING_LITERAL = 105;
	int NUM_FLOAT = 106;
	int WS = 107;
	int ESC = 108;
	int HEX_DIGIT = 109;
	int FLOAT_EXTEND = 110;
	int EXPONENT = 111;
	int FLOAT_SUFFIX = 112;
}
