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
    TokenAST token = new TokenAST(state.type, getText());
    token.setPosition(state.tokenStartCharIndex);
    token.setLine(state.tokenStartLine - 1);
    token.setColumn(state.tokenStartCharPositionInLine);
    token.setChannel(state.channel);
    token.setTerminator(_terminate);
    token.setBalanceType(_balance);
    token.setGroupStart(_startGroup);
    _terminate = false;
    _balance = BALANCE_DEFAULT;
    _startGroup = false;
    _lastToken = token;
    emit(token);
    return token;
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
