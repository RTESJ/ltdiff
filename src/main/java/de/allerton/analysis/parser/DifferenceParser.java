/************************************************************************
 *									*
 * This file is part of James J. Hunt's Doctoral Thesis.		*
 *									*
 * Any use without the author's explicit permission is prohibitted.	*
 *									*
 * Copyright 1997-2009, James J. Hunt					*
 * Neue Straße 33, D-76297 Stutensee, Germany    			*
 *									*
 ************************************************************************/

/**
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/DifferenceParser.java.rca $
 * $Revision: 1.13 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser;

import java.io.IOException;

/**
 * This is the standard form for a parser used by the differencing tools.
 */

public interface DifferenceParser
{
  final static int LOWEST_ANTLR_ID		= -1;
  final static int INODE_SPECIAL		= LOWEST_ANTLR_ID - 1;
  final static int INODE_FILE			= LOWEST_ANTLR_ID - 2;
  final static int INODE_MODULE			= LOWEST_ANTLR_ID - 3;
  final static int INODE_IMPORT			= LOWEST_ANTLR_ID - 4;
  final static int INODE_BLOCK			= LOWEST_ANTLR_ID - 5;
  final static int INODE_CALL_ARGUMENTS		= LOWEST_ANTLR_ID - 6;
  final static int INODE_DEFINE_ARGUMENTS	= LOWEST_ANTLR_ID - 7;
  final static int INODE_CLASS			= LOWEST_ANTLR_ID - 8;
  final static int INODE_METHOD			= LOWEST_ANTLR_ID - 9;
  final static int INODE_ROUTINE		= LOWEST_ANTLR_ID - 10;
  final static int INODE_VARIABLE		= LOWEST_ANTLR_ID - 11;
  final static int INODE_QUALIFIERS		= LOWEST_ANTLR_ID - 12;
  final static int INODE_NAME			= LOWEST_ANTLR_ID - 13;
  final static int INODE_INHERIT		= LOWEST_ANTLR_ID - 14;
  final static int INODE_COMMENT		= LOWEST_ANTLR_ID - 15;
  final static int INODE_TYPE			= LOWEST_ANTLR_ID - 16;
  final static int INODE_STATEMENT		= LOWEST_ANTLR_ID - 17;
  final static int INODE_ARRAY_INITIALIZER	= LOWEST_ANTLR_ID - 18;

    // other INODE_* constants, see: durasoft.analysis.parser.java.symtab.Constants
  /**
   * Only one routine is defined.  It provides the differencing tools
   * with a standard entry point.  A TokenAST is returned for use by the
   * differencing engine.
   */
  public TokenAST makeAST() throws IOException;
}

