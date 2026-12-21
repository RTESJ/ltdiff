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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/suffix/Leaf.java.rca $
 * $Revision: 1.11 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:28 2009 $
 * $State: Released $
 */

package de.allerton.analysis.suffix;
import de.allerton.util.Chain;
import de.allerton.util.Walker;

/**
 * This is an element in a Suffix Tree that has not children.
 */

class Leaf extends Element
{
  public Leaf(int id, Node father, int label, int length, int start,
              ChunkList.Chunk[] chunks)
  {
    super(id, father, label, length, start, chunks);
  }

  public boolean isLeaf() { return true; }

  public String toString(String indent)
  {
    return (indent + "[Leaf " + getID() + " " + getLabel() +
            " f:" + getFather().hashCode() + 
            " l:" + getLabel() + " " + getLabelLength() + "]");
  }
}
