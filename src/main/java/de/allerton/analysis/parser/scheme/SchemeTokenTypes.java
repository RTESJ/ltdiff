// $ANTLR 2.7.1: "scheme.g" -> "SchemeLexer.java"$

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
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/scheme/scheme.g.rca $
   * $Revision: 1.23 $
   * $Aliases: Release_5.0_beta_1 $
   * $Author: jjh $
   * $Date: Wed Jul 26 14:46:16 2006 $
   * $State: Stable $
   */
  
  package de.allerton.analysis.parser.scheme;

  import de.allerton.analysis.parser.scheme.symtab.*;
  import de.allerton.analysis.parser.PushbackLexer;
  import de.allerton.analysis.parser.InputState;
  import de.allerton.analysis.parser.Block;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenASTFactory;
  import de.allerton.analysis.suffix.Atom;
  import de.allerton.analysis.VersionSet;

  import java.util.Vector;
  import java.util.Stack;
  import java.io.InputStream;
  import java.io.IOException;
  import java.io.FileInputStream;
  import java.io.Reader;
  import java.io.File;

public interface SchemeTokenTypes {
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
	int ELSE = 41;
	int ARROW = 42;
	int DEFINE = 43;
	int UNQUOTE = 44;
	int UNQUOTE_SPLICING = 45;
	int QUOTE = 46;
	int LAMBDA = 47;
	int IF = 48;
	int SET = 49;
	int BEGIN = 50;
	int COND = 51;
	int AND = 52;
	int OR = 53;
	int CASE = 54;
	int LET = 55;
	int LETREC = 56;
	int LETSTAR = 57;
	int DO = 58;
	int DELAY = 59;
	int QUASIQUOTE = 60;
	int LET_SYNTAX = 61;
	int LETREC_SYNTAX = 62;
	int SYNTAX_RULES = 63;
	int DEFINE_SYNTAX = 64;
	int LPAREN = 65;
	int RPAREN = 66;
	// "." = 67
	// "`" = 68
	// "'" = 69
	// "#(" = 70
	// "," = 71
	// "@" = 72
	int BOOLEAN = 73;
	int NUMBER = 74;
	int CHARACTER = 75;
	int STRING = 76;
	int IDENTIFIER = 77;
	int WS = 78;
	int COMMENT = 79;
	int CHARACTER_NAME = 80;
	int STRING_ELEMENT = 81;
	int NUM_2 = 82;
	int NUM_8 = 83;
	int NUM_10 = 84;
	int NUM_16 = 85;
	int COMPLEX_2 = 86;
	int COMPLEX_2B = 87;
	int COMPLEX_8 = 88;
	int COMPLEX_8B = 89;
	int COMPLEX_10 = 90;
	int COMPLEX_10B = 91;
	int COMPLEX_16 = 92;
	int COMPLEX_16B = 93;
	int REAL_2 = 94;
	int REAL_8 = 95;
	int REAL_10 = 96;
	int REAL_16 = 97;
	int UREAL_2 = 98;
	int UREAL_8 = 99;
	int UREAL_10 = 100;
	int UREAL_16 = 101;
	int DECIMAL_10 = 102;
	int UINTEGER_2 = 103;
	int UINTEGER_8 = 104;
	int UINTEGER_10 = 105;
	int UINTEGER_16 = 106;
	int PREFIX_2 = 107;
	int PREFIX_8 = 108;
	int PREFIX_10 = 109;
	int PREFIX_16 = 110;
	int SUFFIX = 111;
	int EXPONENT_MARKER = 112;
	int SIGN = 113;
	int EXACTNESS = 114;
	int RADIX_2 = 115;
	int RADIX_8 = 116;
	int RADIX_10 = 117;
	int RADIX_16 = 118;
	int DIGIT_2 = 119;
	int DIGIT_8 = 120;
	int DIGIT_10 = 121;
	int DIGIT_16 = 122;
	int VECTOR_START = 123;
	int INITIAL = 124;
	int LETTER = 125;
	int SPECIAL_INITIAL = 126;
	int SUBSEQUENT = 127;
	int DIGIT = 128;
	int SPECIAL_SUBSEQUENT = 129;
}
