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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Queue;
import java.util.Set;

import org.antlr.runtime.RecognitionException;
import org.antlr.runtime.TokenStream;
import org.antlr.runtime.tree.TreeAdaptor;

/**
 * Builds the trees of the ANTLR 3 parsers from TokenAST nodes: a token
 * of the lexers is its own node.
 *
 * Comments are not tokens of the parsers; their lexers parse them into
 * trees of their own.  When a parser adds a child to a tree, the trees of
 * the comments before the child come first.  When it adds the end of
 * file, which is not added itself, the remaining comments are.
 *
 * For tree parsers, the children of a node are those that are not
 * comments.
 */
public class TokenAdaptor implements TreeAdaptor
{
  private final Queue<TokenAST> _comments;
  /** The comments taken from _comments so far, in order. */
  private final ArrayList<TokenAST> _given = new ArrayList<>();
  private int _lastPosition = -1;

  /** An adaptor for a parser of a language without comments. */
  public TokenAdaptor() { this(new ArrayDeque<TokenAST>()); }

  /** An adaptor that inserts comments, in order, as a lexer finds them. */
  public TokenAdaptor(Queue<TokenAST> comments) { _comments = comments; }

  private static TokenAST node(Object t) { return (TokenAST)t; }

  // Building trees

  public Object nil() { return TokenAST.nil(); }

  public boolean isNil(Object tree)
  {
    return (tree != null) && node(tree).isNil();
  }

  public Object create(org.antlr.runtime.Token payload)
  {
    if (payload instanceof TokenAST) return payload;
    if (payload == null) return null;
    // a token the parser made up
    TokenAST node = new TokenAST(payload.getType(), payload.getText());
    node.setLine(payload.getLine() - 1);
    node.setColumn(payload.getCharPositionInLine());
    return node;
  }

  public Object create(int type, org.antlr.runtime.Token from)
  {
    return create(type, from, (from == null) ? null : from.getText());
  }

  public Object create(int type, org.antlr.runtime.Token from, String text)
  {
    TokenAST node = new TokenAST(type, text);
    if (from instanceof Token)
      {
        Token token = (Token)from;
        node.setPosition(token.getPosition());
        node.setLine(token.getLine());
        node.setColumn(token.getColumn());
      }
    return node;
  }

  public Object create(int type, String text) { return new TokenAST(type, text); }

  public Object dupNode(Object tree)
  {
    if (tree == null) return null;
    TokenAST from = node(tree);
    if (from.isNil()) return nil();
    TokenAST node = new TokenAST(from.getType(), from.getText());
    node.setPosition(from.getPosition());
    node.setLine(from.getLine());
    node.setColumn(from.getColumn());
    node.setTerminator(from.isTerminator());
    node.setComment(from.isComment());
    node.setGroupStart(from.isGroupStart());
    node.setBalanceType(from.getBalanceType());
    return node;
  }

  public Object dupTree(Object tree)
  {
    if (tree == null) return null;
    TokenAST copy = (TokenAST)dupNode(tree);
    for (TokenAST child = (TokenAST)node(tree).getFirstChildOrComment();
         child != null; child = (TokenAST)child.getNextSiblingOrComment())
      {
        TokenAST next = (TokenAST)dupTree(child);
        copy.append(next);
      }
    return copy;
  }

  /** Add child, after the comments before it, to tree. */
  public void addChild(Object tree, Object child)
  {
    if (child == null) return;
    TokenAST parent = node(tree);
    TokenAST node = node(child);
    // The type of the end of file is -1, which (and ...) and (or ...)
    // also have as the root of their trees in Scheme.
    boolean eof = (node.getType() == org.antlr.runtime.Token.EOF) &&
      (node.getFirstChildOrComment() == null);
    int position = node.getPosition();
    while (!_comments.isEmpty())
      {
        int commentPosition = _comments.peek().getPosition();
        if (eof || ((_lastPosition < commentPosition) &&
                    (position > commentPosition)))
          {
            TokenAST comment = _comments.remove();
            _given.add(comment);
            parent.append(comment);
          }
        else break;
      }
    if (!eof) parent.append(node);
    if (position >= 0) _lastPosition = Math.max(_lastPosition, position);
  }

  public Object becomeRoot(Object newRoot, Object oldRoot)
  {
    TokenAST root = node(newRoot);
    if (root.isNil())
      {
        TokenAST only = (TokenAST)root.getFirstChildOrComment();
        if (only != null && only.getNextSiblingOrComment() != null)
          throw new IllegalArgumentException("more than one node as root");
        root = only;
      }
    if (oldRoot == null) return root;
    root.append(node(oldRoot));
    return root;
  }

  public Object becomeRoot(org.antlr.runtime.Token newRoot, Object oldRoot)
  {
    return becomeRoot(create(newRoot), oldRoot);
  }

  public Object rulePostProcessing(Object tree)
  {
    TokenAST root = node(tree);
    if (root != null && root.isNil())
      {
        TokenAST first = (TokenAST)root.getFirstChildOrComment();
        if (first == null) return null;
        if (first.getNextSiblingOrComment() == null)
          {
            first.setParent(null);
            return first;
          }
      }
    return root;
  }

  /**
   * A rule failed: instead of the tree it was building, it adds what it
   * took from start to stop, the tokens it skipped to recover included, as
   * a list in the order of the source: the trees that rules within it
   * completed, and the other tokens and comments as leaves.  The tokens
   * are those of the lexer, so the definitions and references of the
   * symbol table stay in the tree, and the trees of the references stay
   * whole.  Without tokens, it adds nothing.
   */
  public Object errorNode(TokenStream input, org.antlr.runtime.Token start,
                          org.antlr.runtime.Token stop, RecognitionException e)
  {
    if (start == null || stop == null) return null;
    int from = start.getTokenIndex();
    int to = stop.getTokenIndex();
    if (from < 0 || to < from) return null;
    ArrayList<TokenAST> tokens = new ArrayList<>();
    for (int i = from; i <= to; i++)
      {
        org.antlr.runtime.Token token = input.get(i);
        if (token.getType() != org.antlr.runtime.Token.EOF &&
            token instanceof TokenAST)
          tokens.add((TokenAST)token);
      }
    if (tokens.isEmpty()) return null;
    int first = (from > 0) ? ((Token)input.get(from - 1)).getPosition() : -1;
    int last = tokens.get(tokens.size() - 1).getPosition();
    boolean atEnd = input.LA(1) == org.antlr.runtime.Token.EOF;

    // The comments the rule inserted into the tree it was building, and
    // those still to be inserted among its tokens, or after them at the
    // end of the file.
    ArrayList<TokenAST> comments = new ArrayList<>();
    int given = _given.size();
    while (given > 0 && _given.get(given - 1).getPosition() > first) given--;
    comments.addAll(_given.subList(given, _given.size()));
    while (!_comments.isEmpty() &&
           (atEnd || _comments.peek().getPosition() < last))
      {
        TokenAST comment = _comments.remove();
        _given.add(comment);
        comments.add(comment);
      }

    // Each token or comment, in order, belongs to the largest tree that
    // holds it, which is the token or comment itself if it is in none:
    // the tree the rule was building is a list, or has no parent.
    ArrayList<TokenAST> trees = new ArrayList<>();
    Set<TokenAST> seen = Collections.newSetFromMap(new IdentityHashMap<>());
    int c = 0;
    for (int t = 0; t <= tokens.size(); t++)
      {
        TokenAST token = (t < tokens.size()) ? tokens.get(t) : null;
        while (c < comments.size() &&
               (token == null ||
                comments.get(c).getPosition() < token.getPosition()))
          {
            TokenAST tree = largestTree(comments.get(c++));
            if (seen.add(tree)) trees.add(tree);
          }
        if (token == null) break;
        TokenAST tree = largestTree(token);
        if (seen.add(tree)) trees.add(tree);
      }

    TokenAST list = TokenAST.nil();
    for (TokenAST tree : trees)
      {
        tree.setNextSibling(null);
        tree.setParent(null);
        list.append(tree);
      }
    _lastPosition = Math.max(_lastPosition, last);
    return list;
  }

  /** The largest tree that holds node, below any list. */
  private static TokenAST largestTree(TokenAST node)
  {
    TokenAST tree = node;
    for (TokenAST parent = (TokenAST)tree.getParent();
         parent != null && !parent.isNil();
         parent = (TokenAST)tree.getParent())
      tree = parent;
    return tree;
  }

  public int getUniqueID(Object node) { return System.identityHashCode(node); }

  // Nodes

  public int getType(Object tree)
  {
    return (tree == null) ? org.antlr.runtime.Token.INVALID_TOKEN_TYPE
      : node(tree).getType();
  }

  public void setType(Object tree, int type) { node(tree).setType(type); }

  public String getText(Object tree)
  {
    return (tree == null) ? null : node(tree).getText();
  }

  public void setText(Object tree, String text) { node(tree).setText(text); }

  public org.antlr.runtime.Token getToken(Object tree) { return node(tree); }

  public void setTokenBoundaries(Object tree, org.antlr.runtime.Token start,
                                 org.antlr.runtime.Token stop)
  {
  }

  public int getTokenStartIndex(Object tree) { return -1; }

  public int getTokenStopIndex(Object tree) { return -1; }

  // Children, without comments, for tree parsers

  // the last child getChild found, to walk the children in order quickly
  private TokenAST _parent;
  private int _index;
  private TokenAST _child;

  public Object getChild(Object tree, int i)
  {
    TokenAST parent = node(tree);
    TokenAST child;
    int index;
    if (parent == _parent && _child != null && i >= _index)
      {
        child = _child;
        index = _index;
      }
    else
      {
        child = (TokenAST)parent.getFirstChild();
        index = 0;
      }
    for (; child != null && index < i; index++)
      child = (TokenAST)child.getNextSibling();
    _parent = parent;
    _index = index;
    _child = child;
    return child;
  }

  public int getChildCount(Object tree)
  {
    int count = 0;
    for (TokenAST child = (TokenAST)node(tree).getFirstChild();
         child != null; child = (TokenAST)child.getNextSibling())
      count++;
    return count;
  }

  public Object getParent(Object tree) { return node(tree).getParent(); }

  public void setParent(Object tree, Object parent)
  {
    node(tree).setParent(node(parent));
  }

  public int getChildIndex(Object tree)
  {
    TokenAST parent = (TokenAST)node(tree).getParent();
    if (parent == null) return 0;
    int index = 0;
    for (TokenAST child = (TokenAST)parent.getFirstChild();
         child != null && child != tree;
         child = (TokenAST)child.getNextSibling())
      index++;
    return index;
  }

  public void setChildIndex(Object tree, int index) { }

  public void setChild(Object tree, int i, Object child)
  {
    throw new UnsupportedOperationException("setChild");
  }

  public Object deleteChild(Object tree, int i)
  {
    throw new UnsupportedOperationException("deleteChild");
  }

  public void replaceChildren(Object parent, int start, int stop, Object tree)
  {
    throw new UnsupportedOperationException("replaceChildren");
  }
}
