/*----------------------------------------------------------------------*
 *                                                                      *
 * Copyright Dr. James J. Hunt 1997--2027                               *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 * This file is part of the de.allerton.ltdiff package, derived from    *
 * the author's Doctoral Thesis.                                        *
 *                                                                      *
 * LTDiff is free software. You may redistribute it, modify it under    *
 * the terms of the GNU General Public License as published by the      *
 * Free Software Foundation, either version 3 of the License.           *
 *                                                                      *
 * LTDiff is distributed in the hope that it will be useful, but        *
 * WITHOUT ANY WARRANTY; without even the implied warranty of           *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU     *
 * General Public License for more details.                             *
 *                                                                      *
 * You should have received a copy of the GNU General Public License    *
 * along with Foobar. If not, see <https://www.gnu.org/licenses/>.      *
 *                                                                      *
 *----------------------------------------------------------------------*/

package de.allerton.analysis.parser;

import de.allerton.analysis.suffix.Atom;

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

public class TokenAST extends Token implements Atom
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
//      String results = "#(" + getText();
//      //for (TokenAST next = _down; next != null; next = next._right)
//      //  results += " " + next.toString();
//      return results + ")";
//        }
//    }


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

  /**
   * Get the first child of this node; null if not children
   * getNextSibling() and getFirstChild() do not return comment-nodes anymore.
   * If you want to get comments, you need to use getNextSiblingOrComment() and
   * getFirstChildOrComment()
   */
  public TokenAST getFirstChild() {
    TokenAST tmp = _down;
    while (tmp != null && tmp.isComment())
      tmp = tmp._right;
    return tmp;
  }
  public TokenAST getFirstChildOrComment() { return _down; }

  /** Get the next sibling in line after this one
   * getNextSibling() and getFirstChild() do not return comment-nodes anymore.
   * If you want to get comments, you need to use getNextSiblingOrComment() and
   * getFirstChildOrComment()
   */
  public TokenAST getNextSibling() {
    TokenAST tmp = _right;
    while (tmp != null && tmp.isComment())
      tmp = tmp._right;
    return tmp;
  }
  public TokenAST getNextSiblingOrComment() { return _right; }

  /** Remove all children */
  public void removeChildren() { _down = null; _last = null; }

  public void setFirstChild(TokenAST child) { _down = child; _last = null; }

  public void setNextSibling(TokenAST next) { _right = next; }

  public Atom findBalanceAtom()
  {
    int end_type = getBalanceType();
    if (end_type == TokenLexer.BALANCE_DEFAULT) return null;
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
