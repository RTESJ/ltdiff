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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/SlaveTokenizer.java.rca $
 * $Revision: 1.7 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser;

import antlr.TokenStream;

/**
 * This interface must be implemented by any Scanner that is to be used
 * with a ChameleonTokenizer.
 */

public interface SlaveTokenizer extends TokenStream
{
  /**
   * This method is used to save the ChameleonTokenizer from which this
   * Tokenizer is being used.  Normally, it is only called once.  It
   * should save its argument in a class instance variable.
   */

  public void setControlTokenizer(ChameleonTokenizer master);

  /**
   * This method allows this Tokenizer to pass control to another
   * Tokenizer.  It should do no more than call the routine of the same
   * name in its master ChameleonTokenizer.
   */
  public void selectTokenizer(int index);
}
