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

/**
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/c/Scope.java.rca $
 * $Revision: 1.7 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:23 2009 $
 * $State: Released $
 */

package de.allerton.analysis.parser.c.symtab;

import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.parser.c.lexer.CLexer;

public class Scope
{
  protected Scope _parent = null;
  protected String _name = null;
  protected int block_count = 0;
  protected int class_count = 0;

  public Scope getNewNamedScope(TokenAST ast)
  {
    Scope scope = this;

    if (ast.getType() == CLexer.INODE_NAME)
      {
        StringBuffer name = new StringBuffer();

        for (TokenAST current = (TokenAST)ast.getFirstChild();
             current != null;
             current = (TokenAST)current.getNextSibling())
          name.append(current.getText());
        scope = scope.getNewNamedScope(name.toString());
      }
    return scope;
  }

  public Scope getNewNamedScope(String name)
  {
    Scope new_scope = new Scope();
    new_scope._parent = this;
    new_scope._name = name;
    return new_scope;
  }

  public Scope getNewBlockScope()
  {
    Scope new_scope = new Scope();
    new_scope._parent = this;
    new_scope._name = "#" + Integer.toString(++block_count);
    return new_scope;
  }

  public Scope getNewUnnamedScope()
  {
    Scope new_scope = new Scope();
    new_scope._parent = this;
    new_scope._name = Integer.toString(++class_count);
    return new_scope;
  }

  public Scope getOldScope()
  {
    return (_parent != null) ? _parent : this;
  }

  /**
   * The full name of a name node, or of an identifier, which a parameter
   * declaration gives.
   */
  public String getFullName(TokenAST ast)
  {
    if (ast == null) return toString();
    else
      {
        TokenAST first = (TokenAST)ast.getFirstChild();
        String name = (first == null) ? ast.getText() : first.getText();
        return toStringBuffer(new StringBuffer(name)).toString();
      }
  }

  public boolean equals(Object other)
  {
    if ((other == null) || !(other instanceof Object))
      return false;
    else if (_name != ((Scope)other)._name)
      return false;
    else if (_parent == null)
      return ((Scope)other)._parent == null;
    else
      return _parent.equals(((Scope)other)._parent);
  }

  /**
   * This methods prints out the fully qualified name of this scope.
   */
  public String toString()
  {
    return toStringBuffer().toString();
  }

  public StringBuffer toStringBuffer()
  {
    if (_parent == null) return new StringBuffer(_name);
    else return _parent.toStringBuffer(new StringBuffer(_name));
  }

  /**
   * This is a tail recursive helper method for toStringBuffer().
   */
  protected StringBuffer toStringBuffer(StringBuffer postfix)
  {
    if (_name == null) return postfix;
    else if (_parent == null)
      {
        postfix.insert(0, '.');
        postfix.insert(0, _name);
        return postfix;
      }
    else
      {
        postfix.insert(0, '.');
        postfix.insert(0, _name);
        return _parent.toStringBuffer(postfix);
      }
  }
}
