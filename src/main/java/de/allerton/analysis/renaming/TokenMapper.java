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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/TokenMapper.java.rca $
 * $Revision: 1.9 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:21 2009 $
 * $State: Released $
 */

package de.allerton.analysis.renaming;

import java.util.ArrayList;

import de.allerton.analysis.suffix.ChunkList;
import de.allerton.analysis.suffix.Difference;

/**
 * This class is used to represent the difference between two file.
 */

public class TokenMapper
{
  Difference _difference;
  int[] _up_index;
  ChunkList.Chunk[][] _mapping; 

  /**
   * This constructor takes the differences between two versions of a
   * files and produces an object that can map the tokens in the base
   * version to the corresponding variant version.
   */
  public TokenMapper(Difference difference) { initialize(difference); }

  private void initialize(Difference difference)
  {
    int length = difference.getBaseChunks().length;
    _difference = difference;
    _up_index = new int[length];
    _mapping = new ChunkList.Chunk[length][];
    ArrayList<ArrayList<ChunkList.Chunk>> temp = new ArrayList<>(length);
    fillTemp(temp);

    for (int i=0; i<length; i++) _up_index[i] = -1;
    for (Difference.Block current = (Difference.Block)difference.getFirst();
         current != null;
         current = (Difference.Block)current.getNext())
      {
        if (current.isCopyBlock())
          addEntries(temp, (Difference.MatchBlock)current);
        else if (current.isUpBlock())
          addEntries(temp, (Difference.MatchBlock)current);
      }

    fillMapping(temp);
  }

  /**
   * This method just returns the difference object correspond to this
   * mapper.
   */
  public Difference getDifference() { return _difference; }

  /**
   * This method just returns an array of the token elements in the base
   * version of the corresponding file.
   */
  public ChunkList.Chunk[] getBaseChunks()
  {
    return _difference.getBaseChunks();
  }

  /**
   * This method just returns an array of the token elements in the variant
   * version of the corresponding file.
   */
  public ChunkList.Chunk[] getVariantChunks()
  {
    return _difference.getVariantChunks();
  }

  /**
   * This method initializes the tempory vectors used to build the
   * mapping array.
   */
  private void fillTemp(ArrayList<ArrayList<ChunkList.Chunk>> temp)
  {
    for (int i = 0, limit = size(); i < limit; i++)
      temp.add(new ArrayList<>());
  }

  /**
   * This method adds an entry from the difference object into the
   * mapping temporary array.
   */
  private void addEntries(ArrayList<ArrayList<ChunkList.Chunk>> temp,
                          Difference.MatchBlock current)
  {
    for (int i = 0, limit = current.getLength(); i < limit; i++)
      {
        ChunkList.Chunk variant_chunk = current.getChunk(i);
        ChunkList.Chunk base_chunk = current.getMatchChunk(i);
        int index = base_chunk.getIndex();
        if (current.isUpBlock())
          _up_index[index] = temp.get(index).size();
        temp.get(index).add(variant_chunk);
      }
  }

  /** This method uses the temporary to fill the mapping array. */
  private void fillMapping(ArrayList<ArrayList<ChunkList.Chunk>> temp)
  {
    for (int i = 0, limit = size(); i < limit; i++)
      _mapping[i] = temp.get(i).toArray(new ChunkList.Chunk[0]);
  }

  /** This method returns the size of that mapping array. */
  public int size() { return _mapping.length; }

  /** This method returns the corresponding up block in the variant or null. */
  public ChunkList.Chunk mapToVariant(int index)
  {
    int up_index = _up_index[index];
    return (up_index > -1) ? _mapping[index][up_index] : null;
  }

  /**
   * This method indecates whether or not an up block exists for the
   * given index. */
  public boolean isUpBlock(int index)
  {
    return _up_index[index] > -1;
  }

  /**
   * This method returns a list of all the matching blocks in the
   * variant including both up blocks and copy blocks.
   */
  public ChunkList.Chunk[] mapToVariants(int index)
  {
    return _mapping[index];
  }

  /**
   * This method returns the index of the up block in the list of all
   * blocks or -1 if none exists.
   */
  public int upBlockIndex(int index)
  {
    return _up_index[index];
  }
}

