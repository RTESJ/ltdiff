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

import org.antlr.runtime.BitSet;
import org.antlr.runtime.IntStream;
import org.antlr.runtime.MismatchedTokenException;
import org.antlr.runtime.Parser;
import org.antlr.runtime.RecognitionException;
import org.antlr.runtime.RecognizerSharedState;
import org.antlr.runtime.TokenStream;

/**
 * The superclass of the ANTLR 3 parsers, which build trees of TokenAST
 * nodes with a TokenAdaptor.
 *
 * On a syntax error, a rule reports it, skips tokens and adds the tokens
 * it took as a list, without the tree it was building (see
 * TokenAdaptor.errorNode): it does not make up a missing token, which
 * would have no place in the source.
 */
public abstract class TokenParser extends Parser
{
  protected TokenParser(TokenStream input, RecognizerSharedState state)
  {
    super(input, state);
  }

  /**
   * The nodes of tree, for the tree a parser returns: the children of a
   * list, linked as siblings, without parent, as ANTLR 2 returned them.
   */
  public static TokenAST siblings(Object tree)
  {
    TokenAST root = (TokenAST)tree;
    if (root == null || !root.isNil()) return root;
    TokenAST first = (TokenAST)root.getFirstChildOrComment();
    for (TokenAST node = first; node != null;
         node = (TokenAST)node.getNextSiblingOrComment())
      node.setParent(null);
    return first;
  }

  protected Object recoverFromMismatchedToken(IntStream input, int type,
                                              BitSet follow)
    throws RecognitionException
  {
    throw new MismatchedTokenException(type, input);
  }

  public Object recoverFromMismatchedSet(IntStream input,
                                         RecognitionException e,
                                         BitSet follow)
    throws RecognitionException
  {
    throw e;
  }

  /** Lines count from 0 in the tokens, from 1 in messages. */
  public String getErrorHeader(RecognitionException e)
  {
    String header = "line " + (e.line + 1) + ":" + e.charPositionInLine;
    String source = getSourceName();
    return (source == null) ? header : source + " " + header;
  }

  /** Report e, also to the errors of the file, see SyntaxError. */
  public void displayRecognitionError(String[] tokenNames,
                                      RecognitionException e)
  {
    String message = getErrorHeader(e) + " " + getErrorMessage(e, tokenNames);
    int position = (e.token instanceof Token)
      ? ((Token)e.token).getPosition() : -1;
    SyntaxError.report(new SyntaxError(position, e.line + 1, message));
    emitErrorMessage(message);
  }
}
