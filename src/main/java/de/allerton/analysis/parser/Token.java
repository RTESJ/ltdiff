/************************************************************************
 *                                                                      *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any use without the author's explicit permission is prohibitted.     *
 *                                                                      *
 * Copyright 1997-2009, James J. Hunt                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/

/**
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/Token.java.rca $
 * $Revision: 1.36 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:23 2009 $
 * $State: Released $
 */
package de.allerton.analysis.parser;


import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.suffix.ChunkList;
import java.io.Serializable;

public class Token implements org.antlr.runtime.Token, Serializable
{
  /**
   * This variable holds the type of the current token.
   */
  protected int _type = INVALID_TOKEN_TYPE;

  /**
   * This variable holds the position of the current token.
   */
  protected int _position = -1;

  /**
   * This variable holds the line number of the current token.
   */
  protected int _line = -1;

  /**
   * This variable holds the column of the current token in its line.
   */
  protected int _column = -1;

  /**
   * This variable holds the label of the current token.
   */
  protected String _text;

  /**
   * This is a boolean that is true when the token is the last token
   * in some parse unit.
   */
  protected boolean _terminator = false;

  /**
   * This boolean is true, when this Token is part of a comment.
   */
  protected boolean _comment = false;

  /**
   * This is a boolean that is true when the token the start of a
   * grouping token pair.
   */
  protected boolean _group_start = false;

  /**
   * This variable holds the identifier of the current token.
   */

  protected int _id = -1;

  protected int _balance_type = 0;

  public Token() { }
  public Token(int type) { _type = type; }
  public Token(int type, String text) { _type = type; setText(text); }

  public int getType() { return _type; }
  public void setType(int type) { _type = type; }

  public void setPosition(int position) { _position = position; }
  public void setLine(int line) { _line = line;}
  public void setColumn(int column) { _column = column; }
  public void setID(int id) { _id = id; }
  public void setText(String text)
  {
    _text = (text!=null ? text.intern() : null);
  }

  ChunkList.Chunk _owner = null;
  public ChunkList.Chunk getOwner() { return _owner; }
  public void setOwner(ChunkList.Chunk value) { _owner = value; }

  public int getPosition() { return _position; }
  public int getIndex() { return (_owner == null) ? -1 : _owner.getIndex(); }
  public int getEndPosition()
  {
    if (_text == null) return _position;
    else return _position + _text.length();
  }
  public int getColumn() { return _column; }
  public int getLine() { return _line; }
  public String getText() { return _text; }
  public int getID() { return _id; }

  public int getLength() { return _text.length(); }
  public int hashCode() { return _text.hashCode(); }

  protected int _depth;
  public int getDepth() { return _depth; }
  public void setDepth(int value) { _depth = value; }

  public boolean isTerminator() { return _terminator; }
  public void setTerminator(boolean value) { _terminator = value; }

  public boolean isGroupStart() { return _group_start; }
  public void setGroupStart(boolean value) { _group_start = value; }

  public int getBalanceType() { return _balance_type; }
  public void setBalanceType(int value) { _balance_type = value; }

  public boolean isComment() { return _comment; }
  public void setComment(boolean value) { _comment = value; }

  // ANTLR 3 token interface.  Lines count from 0 here, from 1 in ANTLR 3.

  private int _channel = DEFAULT_CHANNEL;
  private int _index = -1;

  public int getCharPositionInLine() { return _column; }
  public void setCharPositionInLine(int column) { _column = column; }
  public int getChannel() { return _channel; }
  public void setChannel(int channel) { _channel = channel; }
  public int getTokenIndex() { return _index; }
  public void setTokenIndex(int index) { _index = index; }
  public org.antlr.runtime.CharStream getInputStream() { return null; }
  public void setInputStream(org.antlr.runtime.CharStream input) { }

  public String toString()
  {
    return "{\"" + getText() + "\", <" + getType() + " " + getDepth() + ">, " +
      getLine() + " " + getColumn() + " " + getPosition() + "}";
  }
}
