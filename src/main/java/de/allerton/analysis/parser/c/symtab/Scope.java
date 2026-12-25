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
