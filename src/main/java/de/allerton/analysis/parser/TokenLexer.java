package de.allerton.analysis.parser;

import java.util.ArrayDeque;
import java.util.Queue;
import org.antlr.runtime.CharStream;
import org.antlr.runtime.Lexer;
import org.antlr.runtime.RecognizerSharedState;

/**
 * The superclass of the ANTLR 3 lexers: they make TokenAST tokens, which
 * the parsers use as tree nodes, and which know their position in the
 * source, whether they end a unit and what they balance.
 *
 * The actions of a lexer rule set the flags of the token it makes:
 * terminate() marks it as the end of a unit, balance() gives the type of
 * the token that closes it, and newline() marks the token before it as
 * the end of a unit.
 */
public abstract class TokenLexer extends Lexer
{
  public static final int BALANCE_DEFAULT = 0;

  private TokenAST _lastToken = null;
  private boolean _terminate = false;
  private int _balance = BALANCE_DEFAULT;
  private boolean _startGroup = false;

  /** The trees of the comments found so far, for the parser to insert. */
  private Queue<TokenAST> _comments = new ArrayDeque<>();

  protected TokenLexer() { }

  protected TokenLexer(CharStream input, RecognizerSharedState state)
  {
    super(input, state);
  }

  /** Make the token the rule matched. */
  public org.antlr.runtime.Token emit()
  {
    TokenAST token = token(state.type, getCharIndex() - state.tokenStartCharIndex);
    if (state.text != null) token.setText(state.text);
    token.setChannel(state.channel);
    emit(token);
    return token;
  }

  /**
   * A token of type for the first length characters the rule matched,
   * with the flags its actions set so far, as emit() makes it.  A rule
   * that leaves the rest of its match to another lexer, such as a
   * comment, makes the token of its start with it.
   */
  protected TokenAST token(int type, int length)
  {
    int start = state.tokenStartCharIndex;
    TokenAST token =
      new TokenAST(type, input.substring(start, start + length - 1));
    token.setPosition(start);
    token.setLine(state.tokenStartLine - 1);
    token.setColumn(state.tokenStartCharPositionInLine);
    token.setTerminator(_terminate);
    token.setBalanceType(_balance);
    token.setGroupStart(_startGroup);
    _terminate = false;
    _balance = BALANCE_DEFAULT;
    _startGroup = false;
    _lastToken = token;
    return token;
  }

  /**
   * What the rule matched after its first skip characters, which are on
   * one line, for another lexer to take apart.
   */
  protected SourceStream rest(int skip)
  {
    return new SourceStream((SourceStream)input,
                            state.tokenStartCharIndex + skip, getCharIndex(),
                            state.tokenStartLine,
                            state.tokenStartCharPositionInLine + skip);
  }

  public org.antlr.runtime.Token getEOFToken()
  {
    TokenAST eof = new TokenAST(org.antlr.runtime.Token.EOF, "<EOF>");
    eof.setPosition(input.index());
    eof.setLine(input.getLine() - 1);
    eof.setColumn(input.getCharPositionInLine());
    return eof;
  }

  /** The last token made. */
  public TokenAST getLastToken() { return _lastToken; }

  /** Make token the last token, for newline() to mark. */
  protected void setLastToken(TokenAST token) { _lastToken = token; }

  /** A line ended: the last token ends a unit. */
  public void newline()
  {
    if (_lastToken != null) _lastToken.setTerminator(true);
  }

  /** The token of the rule ends a unit. */
  public void terminate() { terminate(BALANCE_DEFAULT); }

  /** The token of the rule ends a unit and is closed by a type token. */
  public void terminate(int type)
  {
    _balance = type;
    _terminate = true;
  }

  /** The token of the rule is closed by a type token. */
  public void balance(int type) { balance(type, false); }

  /**
   * The token of the rule is closed by a type token, and starts a group
   * if start.
   */
  public void balance(int type, boolean start)
  {
    _balance = type;
    _startGroup = start;
  }

  /** The trees of the comments found so far, in order. */
  public Queue<TokenAST> getComments() { return _comments; }

  /** Share the comments of lexer, as a lexer of a part of its source. */
  public void shareComments(TokenLexer lexer) { _comments = lexer._comments; }

  /** A comment was found. */
  protected void comment(TokenAST tree)
  {
    if (tree != null) _comments.add(tree);
  }
}
