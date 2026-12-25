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

/**
 *
 */
import java.io.PrintStream;

/**
 * Simple class to dump the contents of a TokenAST to the output
 */
public class ASTVisitor
{
  protected int level = 0;
  protected PrintStream out;

  public ASTVisitor(PrintStream out)
  {
    this.out = out;
  }

  private void tabs()
  {
    for (int i = 0; i < level; i++) out.print("   ");
  }

  public void visit(TokenAST node)
  {
    // Flatten this level of the tree if it has no children
    boolean flatten = /* false */ true;
    TokenAST node2;
    for (node2 = node; node2 != null ; node2 = node2.getNextSibling())
      {
        if (node2.getFirstChild() != null)
          {
            flatten = false;
            break;
          }
      }

    for (node2 = node; node2 != null; node2 = node2.getNextSibling())
      {
        if (!flatten || node2 == node) tabs();

        if (node2.getText() == null) out.print("nil");
        else out.print(node2.getText());

        out.print(" [" + node2.getType() + "] ");

        if (flatten) out.print(" ");
        else out.println("");

        if ( node2.getFirstChild() != null )
          {
            level++;
            visit(node2.getFirstChild());
            level--;
          }
      }

    if (flatten) out.println("");
  }
}
