// $ANTLR 2.7.1: "java.g" -> "JavaLexer.java"$

  /**********************************************************************
   *                                                                    *
   * This file is part of James J. Hunt's Doctoral Thesis.		*
   *									*
   * Any usage without the permission of the author is prohibitted.     *
   *									*
   * Copyright 1997--2009 by James J. Hunt				*
   * Neue Straße 33, D-76297 Stutensee, Germany    			*
   *									*
   **********************************************************************/
  /*
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/java.g.rca $
   * $Revision: 1.54 $
   * $Aliases: Release_5.0_beta_1 $
   * $Author: jjh $
   * $Date: Wed Jul 26 14:46:06 2006 $
   * $State: Stable $
   */
  
  package de.allerton.analysis.parser.java;
  
  import de.allerton.analysis.parser.Block;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.InputState;
  import de.allerton.analysis.parser.TokenASTFactory;
  import de.allerton.analysis.parser.PushbackLexer;
  import de.allerton.analysis.parser.java.symtab.*;
  import de.allerton.analysis.VersionSet;
  import de.allerton.analysis.VersionEntry;
  import de.allerton.analysis.suffix.Atom;
  
  //import antlr.DumpASTVisitor;
  import java.io.IOException;
  import java.io.InputStream;
  import java.io.FileInputStream;
  import java.io.Reader;
  import java.io.File;
  import java.util.*;

public interface JavaTokenTypes {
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
	int LITERAL_package = 52;
	int SEMI = 53;
	int LITERAL_import = 54;
	int LITERAL_private = 55;
	int LITERAL_public = 56;
	int LITERAL_protected = 57;
	int LITERAL_static = 58;
	int LITERAL_transient = 59;
	int LITERAL_final = 60;
	int LITERAL_abstract = 61;
	int LITERAL_native = 62;
	int LITERAL_threadsafe = 63;
	int LITERAL_synchronized = 64;
	int LITERAL_volatile = 65;
	int LITERAL_strictfp = 66;
	int LBRACK = 67;
	int RBRACK = 68;
	int LITERAL_void = 69;
	int LITERAL_boolean = 70;
	int LITERAL_byte = 71;
	int LITERAL_char = 72;
	int LITERAL_short = 73;
	int LITERAL_int = 74;
	int LITERAL_float = 75;
	int LITERAL_long = 76;
	int LITERAL_double = 77;
	int IDENT = 78;
	int DOT = 79;
	int STAR = 80;
	int LITERAL_class = 81;
	int LITERAL_extends = 82;
	int LITERAL_implements = 83;
	int COMMA = 84;
	int LITERAL_interface = 85;
	int LCURLY = 86;
	int RCURLY = 87;
	int ASSIGN = 88;
	int LITERAL_throws = 89;
	int LPAREN = 90;
	int RPAREN = 91;
	int COLON = 92;
	int LITERAL_if = 93;
	int LITERAL_else = 94;
	int LITERAL_for = 95;
	int LITERAL_while = 96;
	int LITERAL_do = 97;
	int LITERAL_break = 98;
	int LITERAL_continue = 99;
	int LITERAL_return = 100;
	int LITERAL_switch = 101;
	int LITERAL_throw = 102;
	int LITERAL_case = 103;
	int LITERAL_default = 104;
	int LITERAL_try = 105;
	int LITERAL_finally = 106;
	int LITERAL_catch = 107;
	int PLUS_ASSIGN = 108;
	int MINUS_ASSIGN = 109;
	int STAR_ASSIGN = 110;
	int DIV_ASSIGN = 111;
	int MOD_ASSIGN = 112;
	int SR_ASSIGN = 113;
	int BSR_ASSIGN = 114;
	int SL_ASSIGN = 115;
	int BAND_ASSIGN = 116;
	int BXOR_ASSIGN = 117;
	int BOR_ASSIGN = 118;
	int QUESTION = 119;
	int LOR = 120;
	int LAND = 121;
	int BOR = 122;
	int BXOR = 123;
	int BAND = 124;
	int NOT_EQUAL = 125;
	int EQUAL = 126;
	int LT = 127;
	int GT = 128;
	int LE = 129;
	int GE = 130;
	int LITERAL_instanceof = 131;
	int SL = 132;
	int SR = 133;
	int BSR = 134;
	int PLUS = 135;
	int MINUS = 136;
	int DIV = 137;
	int MOD = 138;
	int INC = 139;
	int DEC = 140;
	int BNOT = 141;
	int LNOT = 142;
	int LITERAL_this = 143;
	int LITERAL_super = 144;
	int LITERAL_null = 145;
	int LITERAL_new = 146;
	int NUM_INT = 147;
	int CHAR_LITERAL = 148;
	int STRING_LITERAL = 149;
	int NUM_FLOAT = 150;
	int LITERAL_true = 151;
	int LITERAL_false = 152;
	int WS = 153;
	int ESC = 154;
	int HEX_DIGIT = 155;
	int VOCAB = 156;
	int EXPONENT = 157;
	int FLOAT_SUFFIX = 158;
}
