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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/ChameleonTokenizer.java.rca $
 * $Revision: 1.8 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser;

import java.io.IOException;

import antlr.TokenStream;
import antlr.TokenStreamException;

/**
 * This is a special Tokenizer that can be used to combine multiple
 * ANTLR generated scanners.  It is a variation on the State pattern
 * from Messrs Gamma, Helm, Johnson, and Vlissides.  The various lexers
 * to be employed are specified at create time and a method
 * selectTokenizer is provides to switch between them.  Further more,
 * the lexers must implement a SlaveTokenizer interface (see the ANTLR
 * option classHeaderSuffix for adding an interface to the implements
 * clause of an ANTLR generated scanner).  That interface provides,
 * amoung other things, a refreshCache method for preventing data lose
 * at switch time.  The class passes calls to nextToken to the currently
 * active Tokenizer. 
 */

public class ChameleonTokenizer implements TokenStream
{
  SlaveTokenizer _current;
  SlaveTokenizer[] _available;

  /**
   * A ChameleonTokenizer is initialized with two SlaveTokenizers as
   * arguments.  This binds these scanners to the new ChameleonTokenizer
   * and sets the initial current scanner to base.  The slave scanners
   * can then use the selectTokenizer method to switch between the two.
   */
  public ChameleonTokenizer(SlaveTokenizer base, SlaveTokenizer alternate)
  {
    _current = base;
    _available = new SlaveTokenizer[2];
    _available[0] = base;
    _available[1] = alternate;

    base.setControlTokenizer(this);
    alternate.setControlTokenizer(this);
  }

  /**
   * This initializer takes three SlaveTokenizers as arguments.  This
   * binds these scanners to the new ChameleonTokenizer and sets the
   * initial current scanner to base.  The slave scanners can then use
   * the selectTokenizer method to switch between the three.
   */
  public ChameleonTokenizer(SlaveTokenizer base,
			    SlaveTokenizer alternate_1, 
			    SlaveTokenizer alternate_2) 
  {
    _current = base;
    _available = new SlaveTokenizer[3];
    _available[0] = base;
    _available[1] = alternate_1;
    _available[2] = alternate_2;

    base.setControlTokenizer(this);
    alternate_1.setControlTokenizer(this);
    alternate_2.setControlTokenizer(this);
  }

  /**
   * This initializer takes an array of SlaveTokenizers as an argument.
   * This binds these scanners to the new ChameleonTokenizer and sets
   * the initial current scanner to first element of the array.  The
   * slave scanners can then use the selectTokenizer method to switch
   * between the member of the array.
   */
  public ChameleonTokenizer(SlaveTokenizer[] scanners)
  {
    _current = scanners[0];
    _available = scanners;

    for (int i = 0; i < scanners.length; i++)
      scanners[i].setControlTokenizer(this);
  }

  /**
   * The nextToken method just passes the call to the currently active
   * scanner.
   * @throws TokenStreamException 
   */
  public antlr.Token nextToken() throws TokenStreamException
  {
    return _current.nextToken();
  }

  /**
   * Engage the scanner indicated by index.
   */
  public void selectTokenizer(int index)
  {
    try { _current = _available[index]; }
    catch (ArrayIndexOutOfBoundsException e) {}
   }
}

