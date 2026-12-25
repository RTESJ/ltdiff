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

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.antlr.runtime.ANTLRStringStream;

/**
 * The characters of a source file for the ANTLR 3 lexers.
 *
 * Every line ends in a single '\n': "\r\n" and a lone '\r' become '\n' as
 * they do in the text areas that show the file, so the index of a
 * character is its position there.  Lines count from 1, as in ANTLR 3;
 * columns from 0, with tab stops every eight columns.  A stream may
 * ignore case: the lexer then sees every letter in lower case, but token
 * texts keep the case of the source.
 */
public class SourceStream extends ANTLRStringStream
{
  private final boolean _ignoreCase;

  /** The characters of text, with case unless ignoreCase. */
  public SourceStream(String text, boolean ignoreCase)
  {
    super(normalize(text));
    _ignoreCase = ignoreCase;
  }

  /** The characters of the UTF-8 encoded in, with case unless ignoreCase. */
  public SourceStream(InputStream in, boolean ignoreCase) throws IOException
  {
    this(read(in), ignoreCase);
  }

  /** text with every line ending in a single '\n', as a stream has it. */
  public static String normalize(String text)
  {
    return text.replace("\r\n", "\n").replace('\r', '\n');
  }

  /**
   * The UTF-8 encoded text of in, as a stream made from in has it, so
   * that the positions of its tokens index it.
   */
  public static String read(InputStream in) throws IOException
  {
    return normalize(new String(in.readAllBytes(), StandardCharsets.UTF_8));
  }

  /**
   * The characters of source from start up to end, at their index in
   * source, starting at the given line and column, for a lexer that
   * takes a piece of what another one found apart, such as a comment.
   */
  public SourceStream(SourceStream source, int start, int end,
                      int line, int column)
  {
    super(source.data, end);
    _ignoreCase = source._ignoreCase;
    p = start;
    setLine(line);
    setCharPositionInLine(column);
  }

  public void consume()
  {
    if (p < n && data[p] == '\t')
      charPositionInLine += 7 - (charPositionInLine % 8);
    super.consume();
  }

  public int LA(int i)
  {
    int c = super.LA(i);
    return (_ignoreCase && c != EOF) ? Character.toLowerCase(c) : c;
  }
}
