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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/suffix/Atom.java.rca $
 * $Revision: 1.16 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:27 2009 $
 * $State: Released $
 */

package de.allerton.analysis.suffix;

public interface Atom
{
  public boolean equals(Atom value);
  public int hashCode();
  public int getColumn();
  public int getLine();
  public int getPosition();
  public int getIndex();
  public Atom getParent();
  public int getLength();
  public String getText();
  public int getType();
  public int getDepth();
  public ChunkList.Chunk getOwner();
  public void setOwner(ChunkList.Chunk chunk);
  public boolean isTerminator();
  public boolean isGroupStart();
  public boolean isFirst();
  public boolean isLast();
  public Atom findBalanceAtom();
}

