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

/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/TokenAST.java.rca $
 * $Revision: 1.31 $
 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:23 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser;

import de.allerton.analysis.suffix.Atom;
import antlr.collections.AST;
import antlr.collections.ASTEnumeration;
import antlr.collections.impl.ASTEnumerator;
import antlr.collections.impl.Vector;

/**
 * A Child-Sibling Tree.
 *
 * A tree with PLUS at the root and with two children 3 and 4 is
 * structured as:
 *
 * PLUS
 * |
 * 3 -- 4
 *
 * and can be specified easily in LISP notation as
 *
 * (PLUS 3 4)
 *
 * where every '(' starts a new subtree.
 *
 * These trees are particular useful for translators because of
 * the flexibility of the children lists. They are also very easy
 * to walk automatically, whereas trees with specific children
 * reference fields can't easily be walked automatically.
 *
 * This class contains the basic support for an AST.
 */
/** NEW: !!!!!  21.   08.2001
 * getNextSibling() and getFirstChild() do not return comment-nodes anymore.
 * If you want to get comments, you need to use getNextSiblingOrComment() and
 * getFirstChildOrComment()
 */

public class TokenAST extends Token implements Atom, AST
{
  // parse time:
  private TokenAST _down = null;
  private TokenAST _right = null;
  // later:
  private TokenAST _parent = null;

  public TokenAST() { super(); }

  public TokenAST(int type) { super(type); }

  public TokenAST(int type, String text) { super(type, text); }

  public void initialize(int type, String text)
  {
    setType(type);
    setText(text);
  }

  public void initialize(AST ast)
  {
    initialize(ast.getType(), ast.getText());
  }

  public void initialize(antlr.Token token)
  {
    initialize(token.getType(), token.getText());
  }

  /** The last child, if known; see lastChild(). */
  private TokenAST _last = null;

  /**
   * A list without a root: ANTLR 3 builds the trees of rules from such
   * lists and adds their children, not them, to other trees.
   */
  private static final class Nil extends TokenAST
  {
    Nil() { super(org.antlr.runtime.Token.INVALID_TOKEN_TYPE); }
    public boolean isNil() { return true; }
  }

  /** A new empty list. */
  public static TokenAST nil() { return new Nil(); }

  /** Whether this node is only a list of its children. */
  public boolean isNil() { return false; }

  /**
   * The tree of root with children, which may be null, nodes or lists.  Like
   * #(root, child, ...) in ANTLR 2, it drops any children root had, and a
   * child brings the siblings that follow it along.
   */
  public static TokenAST tree(TokenAST root, TokenAST... children)
  {
    root.setFirstChild(null);
    for (TokenAST child : children) root.append(child);
    return root;
  }

  /** The tree of a new node of type and text with children. */
  public static TokenAST tree(int type, String text, TokenAST... children)
  {
    return tree(new TokenAST(type, text), children);
  }

  /** The last child, comments included, or null without children. */
  TokenAST lastChild()
  {
    TokenAST last = _last;
    if (last == null || last._parent != this) last = _down;
    if (last != null)
      while (last._right != null) last = last._right;
    return _last = last;
  }

  /**
   * Add node and the siblings following it, or for a list its children,
   * to the end of the children of this node.
   */
  public void append(TokenAST node)
  {
    if (node != null && node.isNil()) node = node._down;
    if (node == null) return;
    TokenAST last = lastChild();
    if (last == null) _down = node;
    else last._right = node;
    for (;; node = node._right)
      {
	node._parent = this;
	if (node._right == null) break;
      }
    _last = node;
  }

  public void setParent(TokenAST parent)
  {
    _parent = parent;
  }

  public Atom getParent()
  {
    return _parent;
  }

  public int getPosition() {
      int pos = super.getPosition();
      if (pos >= 0) return pos;
      if (getFirstChildOrComment() != null)
          return ((TokenAST)getFirstChildOrComment()).getPosition();
      else
          return pos;
  }

  public boolean isFirst()
  {
    return (_parent == null) || (_parent.getFirstChildOrComment() == this);
  }

  public boolean isLast() { return this.getNextSiblingOrComment() == null; }

//    public String toString()
//    {
//      if (getPosition() >= 0) return super.toString();
//      else if (_down == null) return getText();
//      else
//        {
//  	String results = "#(" + getText();
//  	//for (TokenAST next = _down; next != null; next = next._right)
//  	//  results += " " + next.toString();
//  	return results + ")";
//        }
//    }

 /** Add a node to the end of the child list for this node */
  public void addChild(AST node)
  {
    System.err.println("addChild!");
    TokenAST token;

    if (node == null) return;
    else if (null != (token = this._down))
      {
        while (token._right != null) token = token._right;
        token._right = (TokenAST)node;
        token._depth = _depth + 1;
      }
    else
      {
        this._down = (TokenAST)node;
        token._depth = _depth + 1;
      }
  }

  private
  void doWorkForFindAll(Vector v, TokenAST target, boolean partialMatch)
  {
    TokenAST sibling;

    // Start walking sibling lists, looking for matches.
    for (sibling = this;
         sibling != null;
         sibling = (TokenAST)sibling.getNextSiblingOrComment())
      {
        if ((partialMatch && sibling.equalsTreePartial(target)) ||
             (!partialMatch && sibling.equalsTree(target)))
          v.appendElement(sibling);

        // regardless of match or not, check any children for matches
        if (sibling.getFirstChildOrComment() != null)
          ((TokenAST)sibling.getFirstChildOrComment()).
            doWorkForFindAll(v, target, partialMatch);
      }
  }

  /** Is node t equal to this? */
  public boolean equals(AST other)
  {
    return ((((Token)other).getType() == getType()) &&
	    (((Token)other)._text == _text));
  }

  /** Is node t equal to this? */
  public boolean equals(Atom other)
  {
    Atom other_parent = ((TokenAST)other).getParent();
    if (getParent() == null)
      return ((((Token)other).getType() == getType()) &&
	      (((Token)other)._text == _text) &&
	      (other_parent == null));
    else
      return ((((Token)other).getType() == getType()) &&
	      (((Token)other)._text == _text) &&
	      (other_parent != null) &&
	      (((Token)other_parent).getType() == getParent().getType()));
  }

  /** Is node an exact structural and equals() match of this tree. The
   * 'this' reference is considered the start of a sibling list.
   */
  public boolean equalsList(AST node)
  {
    TokenAST sibling;

    // the empty tree is not a match of any non-null tree.
    if (node == null) return false;

    // Otherwise, start walking sibling lists. First mismatch, return false.
    for (sibling = this;
         sibling != null && node != null;
         sibling = (TokenAST)sibling.getNextSiblingOrComment(),
	   node = ((TokenAST) node).getNextSiblingOrComment())
      {
        // as a quick optimization, check roots first.
        if (!sibling.equals(node)) return false;
        // if roots match, do full list match test on children.
        if (sibling.getFirstChildOrComment() != null)
          {
            if (!sibling.getFirstChildOrComment().
		equalsList(((TokenAST)node).getFirstChildOrComment()))
              return false;
          }
      }

    if (sibling == null && node == null) return true;
    // one sibling list has more than the other
    else return false;
  }

  /** Is 'sub' a subtree of this list?
   * The siblings of the root are NOT ignored.
   */
  public boolean equalsListPartial(AST sub)
  {
    TokenAST sibling;

    // the empty tree is always a subset of any tree.
    if (sub == null) return true;

    // Otherwise, start walking sibling lists. First mismatch, return false.
    for (sibling = this;
         sibling != null && sub != null;
         sibling = (TokenAST)sibling.getNextSiblingOrComment(),
           sub = ((TokenAST) sub).getNextSiblingOrComment())
      {
        // as a quick optimization, check roots first.
        if (sibling.getType() != sub.getType()) return false;
        // if roots match, do partial list match test on children.
        if (sibling.getFirstChildOrComment() != null)
          if (!sibling.getFirstChildOrComment().
	      equalsListPartial(((TokenAST)sub).getFirstChildOrComment()))
            return false;
      }

    // nothing left to match in this tree, but subtree has more
    if (sibling == null && sub != null) return false;
    // either both are null or sibling has more, but subtree doesn't
    else return true;
  }

  /** Is tree rooted at 'this' equal to 't'? The siblings
   * of 'this' are ignored.
   */
  public boolean equalsTree(AST node)
  {
    // check roots first.
    if (!this.equals(node)) return false;
    // if roots match, do full list match test on children.
    if (this.getFirstChildOrComment() != null)
      {
        if (!this.getFirstChildOrComment().
	    equalsList(((TokenAST)node).getFirstChildOrComment()))
	  return false;
      }
    return true;
  }

  /** Is 't' a subtree of the tree rooted at 'this'? The siblings
   * of 'this' are ignored.
   */
  public boolean equalsTreePartial(AST sub)
  {
    // the empty tree is always a subset of any tree.
    if (sub == null) return true;

    // check roots first.
    if (!this.equals(sub)) return false;
    // if roots match, do full list partial match test on children.
    if (this.getFirstChildOrComment() != null)
      {
        if (!this.getFirstChildOrComment().
	    equalsListPartial(((TokenAST)sub).getFirstChildOrComment()))
          return false;
      }
    return true;
  }

  /** Walk the tree looking for all exact subtree matches. Return
   * an ASTEnumerator that lets the caller walk the list
   * of subtree roots found herein.
   */
  public ASTEnumeration findAll(AST target)
  {
    Vector roots = new Vector(10);
    TokenAST sibling;

    // the empty tree cannot result in an enumeration
    if (target == null) return null;

    // find all matches recursively
    doWorkForFindAll(roots, (TokenAST)target, false);

    return new ASTEnumerator(roots);
  }

  /** Walk the tree looking for all subtrees. Return
   * an ASTEnumerator that lets the caller walk the list
   * of subtree roots found herein.
   */
  public ASTEnumeration findAllPartial(AST sub)
  {
    Vector roots = new Vector(10);
    TokenAST sibling;

    // the empty tree cannot result in an enumeration
    if (sub == null) return null;

    // find all matches recursively
    doWorkForFindAll(roots, (TokenAST)sub, true);

    return new ASTEnumerator(roots);
  }

  /**
   * Get the first child of this node; null if not children
   * getNextSibling() and getFirstChild() do not return comment-nodes anymore.
   * If you want to get comments, you need to use getNextSiblingOrComment() and
   * getFirstChildOrComment()
   */
  public AST getFirstChild() {
    TokenAST tmp = _down;
    while (tmp != null && tmp.isComment())
      tmp = tmp._right;
    return tmp;
  }
  public AST getFirstChildOrComment() { return _down; }

  /** Get the next sibling in line after this one
   * getNextSibling() and getFirstChild() do not return comment-nodes anymore.
   * If you want to get comments, you need to use getNextSiblingOrComment() and
   * getFirstChildOrComment()
   */
  public AST getNextSibling() {
    TokenAST tmp = _right;
    while (tmp != null && tmp.isComment())
      tmp = tmp._right;
    return tmp;
  }
  public AST getNextSiblingOrComment() { return _right; }

  /** Remove all children */
  public void removeChildren() { _down = null; _last = null; }

  public void setFirstChild(AST child) { _down = (TokenAST)child; _last = null; }

  public void setNextSibling(AST next) { _right = (TokenAST)next; }

  public Atom findBalanceAtom()
  {
    int end_type = getBalanceType();
    if (end_type == InputState.BALANCE_DEFAULT) return null;
    else
      {
        TokenAST result;
        for (result = this;
             (result != null) && (result.getType() != end_type);
             result = (TokenAST)result.getNextSibling());
        return result;
      }
  }

  /** Print out a child-sibling tree in LISP notation */
  public String toStringList()
  {
    TokenAST token = this;
    String token_string = "";

    if (token.getFirstChildOrComment() != null) token_string += " (";

    token_string += " " + this.toString();

    if (token.getFirstChildOrComment() != null)
      token_string += ((TokenAST)token.getFirstChildOrComment()).toStringList();

    if (token.getFirstChildOrComment() != null) token_string += ")";

    if (token.getNextSiblingOrComment() != null)
      token_string += ((TokenAST)token.getNextSiblingOrComment()).toStringList();

    return token_string;
  }

  public String toStringTree()
  {
    TokenAST token = this;
    String token_string = "";

    if (token.getFirstChildOrComment() != null) token_string += " (";

    token_string += " " + this.toString();

    if (token.getFirstChildOrComment() != null)
      token_string += ((TokenAST)token.getFirstChildOrComment()).toStringList();

    if (token.getFirstChildOrComment() != null) token_string += ")";

    return token_string;
  }

  public int getNumberOfChildren()
  {
    int count = 0;
    for (TokenAST child = _down; _down != null; child = child._right)
      count++;
    return count;
  }
}
