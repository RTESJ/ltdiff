/*======================================================================*
 *                                                                      *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any use without the author's explicit permission is prohibitted.     *
 *                                                                      *
 * Copyright 1997-2009, James J. Hunt                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 *======================================================================*/

/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/suffix/Node.java.rca $
 * $Revision: 1.15 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:28 2009 $
 * $State: Released $
 */

package de.allerton.analysis.suffix;

import de.allerton.util.Chain;

class Node extends Element
{
  //@ public model instance Element _model_suffix_link;
  //@ private depends _model_suffix_link <- _suffix_link;
  //@ private represents _model_suffix_link <- _suffix_link;
  private Element _suffix_link;

  /**
     Create the root node.
     <pre><jml>
       public normal_behavior
         assignable _model_suffix_link;
         ensures _model_suffix_link == null;
     </jml></pre>
  */
  public Node(int id, ChunkList.Chunk[] chunks)
  {
    super(id, null, 0, 0, 0, chunks);
    _suffix_link = null;
  }

  /**
     Create an internal node.
     <pre><jml>
       public normal_behavior
         assignable _model_suffix_link;
         ensures _model_suffix_link == null;
     </jml></pre>
  */
  public Node(int id, Node father, int label, int length, Element was,
              ChunkList.Chunk[] chunks)
  {
    super(id, father, label, length, was, chunks);
    _suffix_link = null;
  }

  /**
     <pre><jml>
       public normal_behavior
         ensures \result == _model_suffix_link;
     </jml></pre>
  */
  public Element getSuffixLink() { return _suffix_link; }

  /**
     <pre><jml>
       public normal_behavior
         requires entry != null;
         assignable _model_suffix_link;
         ensures _model_suffix_link == entry;
     </jml></pre>
  */
  void setSuffixLink(Element entry)
  {
    if (_suffix_link == null) _suffix_link = entry;
  }

  /**
     <pre><jml>
       public normal_behavior
         ensures \result == true;
     </jml></pre>
  */
  public boolean isNode() { return true; }

  public String toString(String indent)
  {
    Node father = getFather();
    String result = indent + "[Node " + getID() + " " + getLabel();
    if (father != null)
      result += " f:" + Integer.toString(father.hashCode());
    else
      result += " f:" + "null";
    result += " l:" + getLabelLength();
    if (_suffix_link != null)
      result += " sl:" + Integer.toString(_suffix_link.hashCode());
    else
      result += " sl:" + "null";
    result += "\n";
    result += getStartList().toString();
    return result + "]";
  }
}
