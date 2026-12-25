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

import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.parser.java.expression.ExpressionTreeParser;

/**
 * The walker of the expressions of a symbol table: the generated
 * ExpressionTreeParser, given what it asks of the table.
 */
class ExpressionWalker extends ExpressionTreeParser
{
  private final SymbolTable table;

  ExpressionWalker(SymbolTable table) { this.table = table; }

  /** The method that token calls, or null. */
  private MethodDef lookupMethod(TokenAST token)
  {
    Reference ref = (Reference)table.lookupRef(token);
    Definition def;
    if (ref != null &&
        (def = (Definition)ref.getDefinition()) instanceof MethodDef)
      {
        return (MethodDef)def;
      }
    else
      {
        return null;
      }
  }

  @Override
  protected boolean[] finalParameters(TokenAST token)
  {
    MethodDef method = lookupMethod(token);
    if (method == null) { return null; }
    Object[] params = method.getParameters(table);
    if (params == null) { return null; }
    boolean[] declFinal = new boolean[params.length];
    for (int i = params.length - 1; i >= 0; i--)
      if (params[i] instanceof VariableDef)
        {
          VariableDef param = (VariableDef)params[i];
          Modifiers mods = param.getModifiers();
          if (mods != null) { declFinal[i] = mods.isFinal(); }
          // special rule for primitive parameters:
          if (param.getType() instanceof PrimitiveDef) { declFinal[i] = true; }
        }
    return declFinal;
  }

  @Override
  protected void setPureReference(TokenAST token)
  {
    Reference ref = (Reference)table.lookupRef(token);
    if (ref != null) ref.setPureReference(true);
  }
}
