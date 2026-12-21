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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/suffix/Hash.java.rca $
 * $Revision: 1.11 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:28 2009 $
 * $State: Released $
 */

package de.allerton.analysis.suffix;

import java.io.PrintStream;

/**
 * Hashtable routines for the program that determines the minimal set 
 * of block moves of string S with respect to string T, using McCreight's
 * suffix tree construction algorithm with hashing.
 */

class Hash
{
  protected ChunkList.Chunk[] _chunks;
  protected Element _table[];
  protected int _entry_count;
  protected int _collision_count;

  final static int HASH_TABLE_SIZE = 32755; // always large 
  final static int HASH_DIVISOR = 32749; // largest prime < HASH_TABLE_SIZE
  // Note: Not all entries will be used.

  private static int _get_Hash_Code(ChunkList.Chunk label, Element node)
  {
    int index = (node != null) ? node.hashCode() : Integer.MAX_VALUE;
    return ((((index << 13) ^ label.hashCode()) & Integer.MAX_VALUE) %
            HASH_DIVISOR);
  }

  public Hash(ChunkList.Chunk[] chunks)
  {
    _chunks = chunks;
    _table = new Element[HASH_TABLE_SIZE];
    for (int i = 0; i < HASH_TABLE_SIZE; i++) _table[i] = null;
    _entry_count = 0;
  }

  public boolean isEqual(int position, ChunkList.Chunk chunk)
  {
    return _chunks[position].equals(chunk);
  }

  public void clearEntries()
  {
    Element entry, next;
    for (int i = 0; i < HASH_TABLE_SIZE; i++)
      if (_table[i] != null)
        {
          for (entry = _table[i]; entry != null; entry = next)
            {
              next = entry.getBucketLink();
              entry.setBucketLink(null);
            }
          _table[i] = null;
        }
    _entry_count = 0;
  }
  
  /**
   * This routine returns the index of the node for which there exists
   * an edge from node with first label character c, if it exists; 
   * null otherwise.
   */

  Element getEntry(ChunkList.Chunk label, Node father)
  {
    Element entry;
    int bucket = _get_Hash_Code(label, father);

    for (entry = _table[bucket];
         (entry != null) && !(entry.isEqual(label, father));
         entry = entry.getBucketLink());

    return entry;
  }

  /**
   * This routine enters node into hashtable of st. No check for
   * duplicate is done.
   * node._father must contain the father of node and
   * node._label the label of the arc from father to node.
   */

  void putEntry(Element entry)
  {
    Element first;
    int bucket = _get_Hash_Code(entry.getLabel(), entry.getFather());

    first = _table[bucket];

    if (first != null) _collision_count++;
    _entry_count++;

    entry.setBucketLink(first);
    _table[bucket] = entry;
  }

  /**
   * This routine unlinks node from Table in st (via field next).
   * Unlink does not do anything else with the node. 
   * In particular, it is not deallocated. 
   * _entry_count and _collision_count are fixed 
   */

  void removeEntry(Element entry)
  {
    ChunkList.Chunk label = entry.getLabel();
    Node father = entry.getFather();
    int bucket = _get_Hash_Code(label, father);
    Element last, next = _table[bucket];

    if (next == null);
    else if (next.isEqual(label, father))
      {
        if (null != (_table[bucket] = next.getBucketLink()))
          _collision_count--;
        next.setBucketLink(null);
        _entry_count--;
      }
    else
      for (last = next, next = next.getBucketLink();
           next != null;
           last = next, next = next.getBucketLink())
        if (next.isEqual(label, father))
          {
            last.setBucketLink(next.getBucketLink());
            next.setBucketLink(null);
            _collision_count--;
            _entry_count--;
            return;
          }
  }

  void printStats(PrintStream os)
  {
    os.print("Hash entries:\t");
    os.print(_entry_count);
    os.print(" (");
    os.print(((float)(_entry_count)) * 100 / HASH_DIVISOR);
    os.print("% of tablesize = ");
    os.print(HASH_DIVISOR);
    os.println(")");

    // Actually HASH_TABLE_SIZE is the real hashtable space reserved.
    // HASH_DIVISOR is the amount used by hash coding.

    os.print("Collisions:\t");
    os.print(_collision_count);
    os.print(" (");
    os.print(((float)(_collision_count)) * 100 / _entry_count);
    os.println("% of hash entries)");
  }
};
