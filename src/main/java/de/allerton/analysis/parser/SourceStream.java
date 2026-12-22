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
    super(text.replace("\r\n", "\n").replace('\r', '\n'));
    _ignoreCase = ignoreCase;
  }

  /** The characters of the UTF-8 encoded in, with case unless ignoreCase. */
  public SourceStream(InputStream in, boolean ignoreCase) throws IOException
  {
    this(new String(in.readAllBytes(), StandardCharsets.UTF_8), ignoreCase);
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
