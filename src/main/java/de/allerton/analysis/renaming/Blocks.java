/************************************************************************
 *                                                                      *
 * This file is part of the de.allerton.analysis package.               *
 *                                                                      *
 * Any use without the author's permission is prohibited.               *
 *                                                                      *
 * Copyright James J. Hunt 1999--2009                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/renaming/Blocks.java.rca $
 * $Revision: 1.13 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:26 2009 $
 * $State: Released $
 */

package de.allerton.analysis.renaming;

import de.allerton.analysis.parser.Block;

public class Blocks
{
  private boolean linksUpToDate = true;
  private Block[] blocks;
    
  private int size;
  private final int increment = 20;
    
  public Blocks()
  {
    blocks = new Block[10];
    size = 0;
  }
    
  public final int size()
  {
    if (!linksUpToDate) setAllLinks();
    return size;
  }
    
  public Block getBlockAt(int i)
  {
    if (!linksUpToDate) setAllLinks();
    return blocks[i];
  }

  /** insert sorted. */
  public final void addBlock(Block block)
  {
    ensureCapacity(size + 1);
    int pos = findApprox(block.getBegin());
    // System.err.println(block.getBegin() + " ---> " + pos + " ("+size+")");
    // if (pos-1 >= 0) System.err.println("-1 - "+blocks[pos-1]);
    // if (pos >= 0 && pos < size) System.err.println("+0 - "+blocks[pos]);
    // if (pos+1 < size) System.err.println("+1 - "+blocks[pos+1]);
       
    if (pos >= 0 && pos < size)
      {
        System.arraycopy(blocks, pos, blocks, pos+1, size-pos);
        blocks[pos] = block;
      }
    else
      blocks[pos = size] = block;
    size++;
    linksUpToDate = false;
  }

  /** IMPORTANT: This method has to be called after all insertions! It
   ** updates all the parent links. */
  private final void setAllLinks()
  {
    //System.err.println("SetLinks:");
    if (size == 0)
      {
        linksUpToDate = true;
        return;
      }
    blocks[0].setIndex(0);
    for (int i = (size - 1); i > 0; i--)
      {
        blocks[i].setIndex(i);
        //System.err.println("  "+blocks[i]);
        for (int j = (i - 1); j >= 0; j--)
          {
            //System.err.println("   "+blocks[j]);
            if (blocks[j].contains(blocks[i].getBegin()))
              {
                // the block blocks[i] is included in the block blocks[j]
                blocks[i].setParent(blocks[j]);
                //System.err.println("parentSet!");
                break; // we only look for the first parent
              }
            //System.err.println("parentUnset!");
            blocks[i].setParent(null);
          }
      }
    linksUpToDate = true;
  }
  
  private final void ensureCapacity(int minCapacity)
  {
    int oldCapacity = blocks.length;
    if (minCapacity > oldCapacity)
      {
        Block[] oldBlocks = blocks;
        int newCapacity = (oldCapacity + increment);
        if (newCapacity < minCapacity)
          {
            newCapacity = minCapacity;
          }
        blocks = new Block[newCapacity];
        System.arraycopy(oldBlocks, 0, blocks, 0, oldCapacity);
      }
  }

  /** binary search! */
  private final int findApprox(int index)
  {
    if (size < 1) return -1;
    int l = 0;
    int r = size - 1;
    int x;
    while (r >= l)
      {
        x = (l + r) / 2;
        if (index == blocks[x].getBegin()) return x + 1;
        if (index < blocks[x].getBegin()) 
          r = x - 1;
        else
          l = x + 1;
      }
    return r+1;
  }

  //public final void addBlock(Definition block, int begin, int end) {
  //    addBlock(new Block(block, begin, end));
  //}

  /** binary search! */
  public final int find(int index)
  {
    if (!linksUpToDate) setAllLinks();
    int l = 0;
    int r = size - 1;
    int x ;
    while (r >= l)
      {
        x = (l + r) / 2;
        int diff = (index - blocks[x].getBegin());

        if (diff < 0) 
          r = x - 1;
        else
          {
            if (x == size-1 || x == 0 ||
                ((index - blocks[x+1].getBegin()) < 0))
              {
                Block result = blocks[x]; 
                while (result != null && !result.contains(index))
                  result = result.getParent();
                return (result==null ? -1 : result.getIndex());
              }
            else
              l = x + 1;
          }
      }
    return -1;
  }

  public String toString()
  {
    String erg = "";
    for (int i = 0; i < size; i++)
      {
        erg += i + " - " + blocks[i] + "\n";
        if (blocks[i].getParent() != null)
          erg += "       " + blocks[i].getParent() + "\n";
      }
    return erg;
  }
}
