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

import org.antlr.runtime.Token;
import org.antlr.runtime.TokenSource;

/**
 * The tokens of a source with one more in front: for a comment, the token
 * of its start, which the lexer of the program made, then the tokens the
 * lexer of comments made from the rest.
 */
public class PushbackTokenSource implements TokenSource
{
  private Token _first;
  private final TokenSource _source;

  public PushbackTokenSource(Token first, TokenSource source)
  {
    _first = first;
    _source = source;
  }

  public Token nextToken()
  {
    Token token = _first;
    if (token == null) return _source.nextToken();
    _first = null;
    return token;
  }

  public String getSourceName() { return _source.getSourceName(); }
}
