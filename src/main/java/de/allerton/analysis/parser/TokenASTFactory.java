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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/TokenASTFactory.java.rca $
 * $Revision: 1.17 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:23 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser;

import antlr.ASTPair;
import antlr.ASTFactory;
import antlr.Parser;
import antlr.collections.AST;
import antlr.collections.impl.ASTArray;
import java.util.Vector;

/**
 * Implements ASTFactory interface for AST
 */
public class TokenASTFactory extends ASTFactory
{
  /** The parser using this factory, or null if it never guesses. */
  private final Parser _parser;

  /** A factory for a parser without syntactic predicates. */
  public TokenASTFactory() { this(null); }

  /**
   * A factory for parser, which may guess with syntactic predicates.
   * While it guesses, no tree is built: the nodes are the tokens
   * themselves (see create(Token)), so linking them in while guessing
   * and again after rewinding would make a cycle.  ANTLR 2.7.1 guarded
   * tree building itself; since 2.7.2 the generated code does not.
   */
  public TokenASTFactory(Parser parser) { _parser = parser; }

  private boolean guessing()
  {
    return (_parser != null) && (_parser.getInputState().guessing > 0);
  }

  /** Create a new empty AST node */
  public AST create() { return new TokenAST(); }
    
  /** Create a new AST node from type */
  public AST create(int ttype) { return new TokenAST(ttype); }
    
  /** Create a new AST node from type and text */
  public AST create(int ttype, String text)
  {
    return new TokenAST(ttype, text);
  }
    
  /** Create a new AST node from an existing AST node */
  public AST create(AST ast)
  {
    return new TokenAST(((TokenAST)ast).getType(),
			((TokenAST)ast).getText());
  }
    
  /** Create a new AST node from a Token */
  public AST create(antlr.Token token) { return (AST)token; }
    
  private int lastPosition = -1;
  public void addASTChild(ASTPair currentAST, AST child)
  {
    if (child == null || guessing())
      {
	//super_addASTChild(currentAST, child);
	return;
      }

    int currentPosition = ((Token)child).getPosition();

    int n = 0;
    for (int i = 0, l = toBeInserted.size(); i < l; i++)
      {
	//System.err.println("INS"+i+": "+
	//	     ((Token)toBeInserted.elementAt(i)).getPosition());
	int commentPosition =
	  ((Token)toBeInserted.elementAt(i)).getPosition();
	if (((lastPosition < commentPosition) &&
	     (currentPosition > commentPosition)) ||
	    (child.getType() == 1))
	  {
	    super_addASTChild(currentAST, (AST)toBeInserted.elementAt(i));
	    n++;
	  }
	else break;
      }
    for (int i = 0; i < n; i++) toBeInserted.removeElementAt(0);
    if (child.getType() != antlr.Token.EOF_TYPE)  // not EOF
      super_addASTChild(currentAST, child);

    if (currentPosition >= 0)
      lastPosition = currentPosition;

    ((TokenAST)child).setParent((TokenAST)currentAST.root);
  }

  private Vector toBeInserted = new Vector();
  public void insert(AST ast) { toBeInserted.addElement(ast); }



  /*************************************************************
   * The following methods are overwritten since they used the 
   * getFirstChild / getNextSibling methods...
   *************************************************************/

  /** Add a child to the current AST */
  private void super_addASTChild(ASTPair currentAST, AST child) {
    if (child != null) {
      if (currentAST.root == null) {   // Make new child the current root
	currentAST.root = child;
      } 
      else {
	if (currentAST.child == null) {
	  // Add new child to current root
	  currentAST.root.setFirstChild(child);
	}
	else {
	  currentAST.child.setNextSibling(child);
	}
      }
      // Make new child the current child
      currentAST.child = child;

      // BEFORE:  currentAST.advanceChildToEnd();
      // AFTER:
      if (currentAST.child != null) {
	while (((TokenAST)currentAST.child).getNextSiblingOrComment() !=null) {
	  currentAST.child =
	    ((TokenAST)currentAST.child).getNextSiblingOrComment();
	}
      }
    }
  }
  
  /** Duplicate tree including siblings of root. */
  public AST dupList(AST t) {
    AST result = dupTree(t);            // if t == null, then result==null
    AST nt = result;
    while (t != null) {			// for each sibling of the root
      // BEFORE: t = t.getNextSibling;
      // AFTER:
      t = ((TokenAST)t).getNextSiblingOrComment();
      nt.setNextSibling(dupTree(t));	// dup each subtree, building new tree
      // BEFORE: nt = nt.getNextSibling();
      // AFTER:
      nt = ((TokenAST)nt).getNextSiblingOrComment();
    }
    return result;
  }

  /**Duplicate a tree, assuming this is a root node of a tree--
   * duplicate that node and what's below; ignore siblings of root node.
   */
  public AST dupTree(AST t) {
    AST result = dup(t);		// make copy of root
    // copy all children of root.
    if ( t!=null ) {
      // BEFORE: result.setFirstChild( dupList(t.getFirstChild()) );
      // AFTER:
      result.setFirstChild( dupList(((TokenAST)t).getFirstChildOrComment()) );
    }
    return result;
  }

  /** Make a tree from a list of nodes.  The first element in the
   *  array is the root.  If the root is null, then the tree is
   *  a simple list not a tree.  Handles null children nodes correctly.
   *  For example, build(a, b, null, c) yields tree (a b c).  build(null,a,b)
   *  yields tree (nil a b).
   */
  public AST make(AST[] nodes) {
    if ( nodes==null || nodes.length==0 ) return null;
    AST root = nodes[0];
    AST tail = null;
    if (root != null) {
      root.setFirstChild(null);	// don't leave any old pointers set
    }
    // link in children;
    for (int i=1; i<nodes.length; i++) {
      if ( nodes[i]==null ) continue;	// ignore null nodes
      if (root == null) {
				// Set the root and set it up for a flat list
	root = tail = nodes[i];
      }
      else if ( tail==null ) {
	root.setFirstChild(nodes[i]);
	// BEFORE: tail = root.getFirstChild();
	// AFTER:
	tail = ((TokenAST)root).getFirstChildOrComment();
      }
      else {
	tail.setNextSibling(nodes[i]);
	// BEFORE: tail = tail.getNextSibling();
	// AFTER:
	tail = ((TokenAST)tail).getNextSiblingOrComment();
      }
      // Chase tail to last sibling
      // BEFORE:
      // while (tail.getNextSibling() != null) {
      //   tail = tail.getNextSibling();
      // }
      while (((TokenAST)tail).getNextSiblingOrComment() != null) {
	tail = ((TokenAST)tail).getNextSiblingOrComment();
      }
    }
    return root;
  }
}



