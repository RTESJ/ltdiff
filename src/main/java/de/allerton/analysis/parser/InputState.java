package de.allerton.analysis.parser;

import java.io.Reader;
import java.io.InputStream;
import antlr.InputBuffer;
import antlr.LexerSharedInputState;
import antlr.ANTLRStringBuffer;

/** This object contains the data associated with an
 *  input stream of characters.  Multiple lexers
 *  share a single LexerSharedInputState to lex
 *  the same input stream.
 */
public class InputState extends LexerSharedInputState
{
  public int column = 0;
  public int position = 0;
  public int tokColumn = 0;
  public int tokPosition = 0;
  public Token lastToken = null;
  private boolean _terminate_next = false;
  private boolean _start_group = false;
  public final static int BALANCE_DEFAULT = 0;
  private int _balance_next = BALANCE_DEFAULT;

  // public int guessing = 0;
  public InputState(InputBuffer inbuf)
  {
    super(inbuf);
    line = 0;
  }

  public InputState(InputStream in)
  {
    super(in);
    line = 0;
  }

  public InputState(Reader in)
  {
    super(in);
    line = 0;
  }

  public void newline()
  {
    column = 0;
  }

  public void consume(ANTLRStringBuffer text)
  {
    if (guessing == 0)
      {
	if (text.length() == 0)
	  {
	    // remember token start column
	    tokColumn = column;
	    tokPosition = position;
	  }
	column++;
	position++;
      }
  }

  public void processToken(TokenAST token)
  {
    token.setColumn(tokColumn);
    token.setPosition(tokPosition);
    lastToken = token;
    token.setTerminator(_terminate_next);
    _terminate_next = false;
    token.setBalanceType(_balance_next);
    _balance_next = BALANCE_DEFAULT;
    token.setGroupStart(_start_group);
    _start_group = false;
  }

  public void makeLastTokenTerminator()
  {
    if (lastToken != null) lastToken.setTerminator(true);
  }

  public void terminate() { terminate(BALANCE_DEFAULT); }

  public void terminate(int value)
  {
    _balance_next = value;
    _terminate_next = true;
  }

  public void balance(int value) { balance(value, false); }

  public void balance(int value, boolean is_start)
  {
    _balance_next = value;
    _start_group = is_start;
  }
}
