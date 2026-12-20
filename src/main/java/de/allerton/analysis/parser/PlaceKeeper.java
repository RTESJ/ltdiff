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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/PlaceKeeper.java.rca $
 * $Revision: 1.7 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser;

public class PlaceKeeper
{
  /**
   * This variable holds the line number of the current lexim.
   */
  protected int _line = 0;

  /**
   * This variable holds the position of the current lexim.
   */
  protected int _position = 0;

  /**
   * This variable holds the position of the current token.
   */
  protected int _token_position = 0;

  /**
   * This variable holds the offset of the current lexim in its line.
   */
  protected int _column = 0;

  /**
   * This variable holds the offset of the current token in its line.
   */
  protected int _token_column = 0;

  public void consume(int length)
    {
      if (length == 0)
	{
	  // remember token start position and column
	  _token_position = _position;
	  _token_column = _column;
	}
      _position++;
      _column++;
    }

  public Token makeToken(int type, String text)
    {
      de.allerton.analysis.parser.Token token =
        new de.allerton.analysis.parser.TokenAST(type, text);
      token.setLine(_line);
      token.setColumn(_token_column);
      token.setPosition(_token_position);
      return token;
    }

  public int newline() { _column = 0; _line++; return _line; }

  public String toString() 
  {
    return ("[PlaceKeeper" +
	    " " + Integer.toString(_line) +
	    " " + Integer.toString(_column) +
	    " " + Integer.toString(_position) +
	    "  " + Integer.toString(_token_column) +
	    " " + Integer.toString(_token_position) +
	    "]");
  }
}
