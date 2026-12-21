/* * Last edited: Aug 27 16:34 1997 (jjh) */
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

/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/suffix/ChunkList.java.rca $
 * $Revision: 1.37 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:28 2009 $
 * $State: Released $
 */

package de.allerton.analysis.suffix;

import java.io.InputStream;
import java.io.PrintStream;

import de.allerton.util.Chain;

public class ChunkList extends Chain implements java.io.Serializable
{
  public Chunk appendAtom(Atom content)
  {
    Chunk chunk = new Chunk(content, getLength());
    append(chunk);
    return chunk;
  }

  public String getHeaderString() { return "Chunk List"; }

  public Atom[] getAtoms()
  {
    int i;
    Chunk current;
    Atom[] result = new Atom[_length];
    for (i = 0, current = (Chunk)getFirst();
         i < _length;
         i++, current = (Chunk)current.getNext())
      result[i] = current._value;
    return result;
  }

  public Chunk[] getChunks()
  {
    int i;
    Chunk current;
    Chunk[] result = new Chunk[_length];
    for (i = 0, current = (Chunk)getFirst();
         i < _length;
         i++, current = (Chunk)current.getNext())
      result[i] = current;
    return result;
  }

  public class Chunk extends Link implements java.io.Serializable
  {
    private Atom _value;

    /**
     * This variable holds the index of the current chunk.
     */
    protected int _index = 0;

    protected Chunk(Atom content, int index)
    {
      content.setOwner(this);
      _value = content;
      _index = index;
    }
    public int getIndex() { return _index; }
    public int getPosition() { return _value.getPosition(); }
    public int getPosition(boolean fat)
    {
      ChunkList.Chunk prev;

      if (!fat) return getPosition();
      else if (null == (prev = (ChunkList.Chunk)getPrev()))
        return getPosition();
      else return prev.getEndPosition();
    }

    public int getEndPosition(int offset)
    {
      ChunkList.Chunk end = (ChunkList.Chunk)getNext(offset - 1);
      return end.getEndPosition();
    }
    
    public int getEndPosition(int offset, boolean fat)
    {
      ChunkList.Chunk next;

      if (!fat) return getEndPosition(offset);
      else if (null == (next = (ChunkList.Chunk)getNext(offset)))
        return getEndPosition(offset);
      else return next.getPosition();
    }
    
    public int getEndPosition(boolean fat)
    {
      ChunkList.Chunk next;

      if (!fat) return getEndPosition();
      else if (null == (next = (ChunkList.Chunk)getNext()))
        return getEndPosition();
      else return next.getPosition();
    }

    public int getEndPosition() { return getPosition() + getLength(); }
    public Atom getValue() { return _value; }
    public int getColumn() { return _value.getColumn(); }
    /** This routine assumes that tokens do not span lines! */
    public int getEndColumn() { return _value.getColumn() + getLength(); }
    public int getLine() { return _value.getLine(); }
    public int getLength() { return _value.getLength(); }
    public String getText() { return _value.getText(); }
    public int getType() { return _value.getType(); }
    public int getDepth() { return _value.getDepth(); }
    public boolean isTerminator() { return _value.isTerminator(); }
    public boolean isGroupStart() { return _value.isGroupStart(); }
    public Chunk findBalanceChunk()
    {
      Atom result = _value.findBalanceAtom();
      if (result == null) return null;
      else return result.getOwner();
    }
  
    public boolean equals(Chunk label)
    {
      return (label != null) && _value.equals(label._value);
    }

    public int hashCode() { return _value.hashCode(); }

    private int indent(PrintStream stream, int column, int count)
    {
      for (int index = count; index > 0; index--, column++)
        stream.print(' ');
      return column;
    }

    public int adjustIndent(PrintStream stream, int column)
    {
      int position = getColumn();
      Chunk last = (Chunk)getPrev();
      if (last == null)
        column = indent(stream, column, position);
      else if (column == 0)
        column = indent(stream, column, position);
      else if (last.getLine() == getLine())
        column = indent(stream, column, getColumn() - last.getEndColumn());
      else if (position > column)
        column = indent(stream, column, position - column);
      else if (last.getEndColumn() < position)
        column = indent(stream, column, 1);
      return column;
    }

    public int advanceLine(PrintStream stream, int column)
    {
      Chunk next = (Chunk)getNext();
      if (next == null)
        {
          stream.println();
          return 0;
        }
      else if (getLine() != next.getLine())
        {
          for (int index = getLine(), end = next.getLine();
               index < end;
               index++)
            stream.println();
          return 0;
        }
      else return column;
    }

    public int reposition(PrintStream stream, int column)
    {
      Chunk last = (Chunk)getPrev();
      if (last == null);
      else if (column != 0)
        {
          if (getLine() != last.getLine())
            {
              stream.println();
              column = indent(stream, 0, getColumn());
            }
        }
      else if (getLine() == last.getLine())
        column = indent(stream, column, last.getEndColumn() - column);

      return column;
    }

    public int print(PrintStream stream, int column)
    {
      String text = getText();
      stream.print(text);
      return column + text.length();
    }

    public String toString()
    {
      return "<Chunk \"" + _value.getText() +
        "\" type=" + _value.getType() +
        " index=" + _index + "/>";
    }
  }
}
