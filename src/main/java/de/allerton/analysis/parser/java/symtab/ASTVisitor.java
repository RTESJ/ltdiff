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

package de.allerton.analysis.parser.java.symtab;

/**
 *
 */
import java.io.PrintStream;
import java.util.ArrayList;

import de.allerton.analysis.parser.Definition;
import de.allerton.analysis.parser.Reference;
import de.allerton.analysis.parser.SymbolTable;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.suffix.Atom;

/**
 * Simple class to dump the contents of a TokenAST to the output
 */
public class ASTVisitor extends de.allerton.analysis.parser.ASTVisitor
{
  private SymbolTable table;

  public ASTVisitor(SymbolTable table, PrintStream out)
  {
    super(out);
    this.table = table;
  }

  public void visit(TokenAST startNode)
  {
    line = column = 0;
    refs = new ArrayList<>();
    visitNode(startNode);
  }

  private int line, column;
  private ArrayList<Reference> refs;

  private void print(TokenAST token)
  {
    int targetLine = ((de.allerton.analysis.parser.Token)token).getLine();
    int targetColumn = ((de.allerton.analysis.parser.Token)token).getColumn();
    for (; line<targetLine; line++)
      {
        out.println();
        annotateLastLine();
        column = 0;
      }

    Reference ref = (Reference)table.lookupRef((Atom)token);
    if (ref != null) { refs.add(ref); }

    for (; column<targetColumn; column++) { out.print(" "); }
    out.print(token.getText());
    column += token.getText().length();
  }

  private void annotateLastLine()
  {
    for (Reference ref : refs)
      {
        out.print("\t\t> "+ ref.getName() +
                  (ref.isPureReference() ? " (TRUE)" : " (FALSE)"));
        Definition def = (ref != null ? (Definition)ref.getDefinition() : null);
        if (def != null /*&&
                          !(def instanceof DummyVariable ||
                          def instanceof DummyClass ||
                          def instanceof DummyMethod)*/)
          out.println(" [resolved]"); //" + def.getQualifiedName() + "]");
        else
          out.println();
      }
    refs.clear();
  }

  private void visitNode(TokenAST startNode)
  {
    TokenAST node;

    for (node = startNode; node != null;
         node = ((TokenAST)node).getNextSiblingOrComment())
      {

        if (((TokenAST)node).getFirstChildOrComment() == null)
          {
            // Definition def = (ref != null ? (Definition)ref.getDefinition():null);
            // if (def != null /*&&
            //     !(def instanceof DummyVariable ||
            //     def instanceof DummyClass ||
            //     def instanceof DummyMethod)*/)
            //   out.println(def+" ["+def.getQualifiedName()+"]");

            print(node);
          }
        else
          {
            visitNode(((TokenAST)node).getFirstChildOrComment());
          }
      }
  }
}
