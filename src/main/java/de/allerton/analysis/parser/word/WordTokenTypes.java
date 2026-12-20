// $ANTLR 2.7.1: "word.g" -> "WordLexer.java"$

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

public interface WordTokenTypes {
	int EOF = 1;
	int NULL_TREE_LOOKAHEAD = 3;
	int WORD = 4;
	int PUNCTUATION = 5;
	int SPECIALS = 6;
	int WS = 7;
}
