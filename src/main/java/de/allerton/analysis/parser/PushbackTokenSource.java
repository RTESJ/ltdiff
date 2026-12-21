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
