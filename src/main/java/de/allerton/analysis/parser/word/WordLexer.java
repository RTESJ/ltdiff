// $ANTLR 2.7.1: "word.g" -> "WordLexer.java"$

  /************************************************************************
 *									*
 * This file is part of James J. Hunt's Doctoral Thesis.		*
 *									*
 * Any usage without the permission of the author is prohibitted.	*
 *									*
 * Copyright 1997--2009 by James J. Hunt				*
 * Neue Straße 33, D-76297 Stutensee, Germany    			*
 *									*
 ************************************************************************/
  /*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/word/word.g.rca $
 * $Revision: 1.14 $
 * $Aliases: Release_5.0_beta_1 $
 * $Author: jjh $
 * $Date: Wed Jul 26 14:46:16 2006 $
 * $State: Stable $
 */

  package de.allerton.analysis.parser.word;

  // Include classes used by all parsers and lexers in this file.

  import de.allerton.analysis.parser.InputState;
  import de.allerton.analysis.parser.TokenAST;
  import java.io.InputStream;
  import java.io.InputStreamReader;
  import java.io.FileInputStream;
  import java.io.IOException;

import java.io.InputStream;
import antlr.TokenStreamException;
import antlr.TokenStreamIOException;
import antlr.TokenStreamRecognitionException;
import antlr.CharStreamException;
import antlr.CharStreamIOException;
import antlr.ANTLRException;
import java.io.Reader;
import java.util.Hashtable;
import antlr.CharScanner;
import antlr.InputBuffer;
import antlr.ByteBuffer;
import antlr.CharBuffer;
import antlr.Token;
import antlr.CommonToken;
import antlr.RecognitionException;
import antlr.NoViableAltForCharException;
import antlr.MismatchedCharException;
import antlr.TokenStream;
import antlr.ANTLRHashString;
import antlr.LexerSharedInputState;
import antlr.collections.impl.BitSet;
import antlr.SemanticException;

public class WordLexer extends antlr.CharScanner implements WordTokenTypes, TokenStream
 {

  public void newline()
  {
    super.newline();
    ((InputState)inputState).newline();
    ((InputState)inputState).makeLastTokenTerminator();
  }

  public void consume() throws antlr.CharStreamException
  {
    ((InputState)inputState).consume(text);
    super.consume();
  }

  protected Token makeToken(int t)
  {
    TokenAST tok = (TokenAST)super.makeToken(t);
    ((InputState)inputState).processToken(tok);
    return tok;
  }
public WordLexer(InputStream in) {
	this(new ByteBuffer(in));
}
public WordLexer(Reader in) {
	this(new CharBuffer(in));
}
public WordLexer(InputBuffer ib) {
	this(new LexerSharedInputState(ib));
}
public WordLexer(LexerSharedInputState state) {
	super(state);
	literals = new Hashtable();
caseSensitiveLiterals = true;
setCaseSensitive(true);
}

public Token nextToken() throws TokenStreamException {
	Token theRetToken=null;
tryAgain:
	for (;;) {
		Token _token = null;
		int _ttype = Token.INVALID_TYPE;
		resetText();
		try {   // for char stream error handling
			try {   // for lexical error handling
				switch ( LA(1)) {
				case '0':  case '1':  case '2':  case '3':
				case '4':  case '5':  case '6':  case '7':
				case '8':  case '9':  case 'A':  case 'B':
				case 'C':  case 'D':  case 'E':  case 'F':
				case 'G':  case 'H':  case 'I':  case 'J':
				case 'K':  case 'L':  case 'M':  case 'N':
				case 'O':  case 'P':  case 'Q':  case 'R':
				case 'S':  case 'T':  case 'U':  case 'V':
				case 'W':  case 'X':  case 'Y':  case 'Z':
				case 'a':  case 'b':  case 'c':  case 'd':
				case 'e':  case 'f':  case 'g':  case 'h':
				case 'i':  case 'j':  case 'k':  case 'l':
				case 'm':  case 'n':  case 'o':  case 'p':
				case 'q':  case 'r':  case 's':  case 't':
				case 'u':  case 'v':  case 'w':  case 'x':
				case 'y':  case 'z':  case '\u00c0':  case '\u00c1':
				case '\u00c2':  case '\u00c3':  case '\u00c4':  case '\u00c5':
				case '\u00c6':  case '\u00c7':  case '\u00c8':  case '\u00c9':
				case '\u00ca':  case '\u00cb':  case '\u00cc':  case '\u00cd':
				case '\u00ce':  case '\u00cf':  case '\u00d0':  case '\u00d1':
				case '\u00d2':  case '\u00d3':  case '\u00d4':  case '\u00d5':
				case '\u00d6':  case '\u00d8':  case '\u00d9':  case '\u00da':
				case '\u00db':  case '\u00dc':  case '\u00dd':  case '\u00de':
				case '\u00df':  case '\u00e0':  case '\u00e1':  case '\u00e2':
				case '\u00e3':  case '\u00e4':  case '\u00e5':  case '\u00e6':
				case '\u00e7':  case '\u00e8':  case '\u00e9':  case '\u00ea':
				case '\u00eb':  case '\u00ec':  case '\u00ed':  case '\u00ee':
				case '\u00ef':  case '\u00f0':  case '\u00f1':  case '\u00f2':
				case '\u00f3':  case '\u00f4':  case '\u00f5':  case '\u00f6':
				case '\u00f8':  case '\u00f9':  case '\u00fa':  case '\u00fb':
				case '\u00fc':  case '\u00fd':  case '\u00fe':  case '\u00ff':
				{
					mWORD(true);
					theRetToken=_returnToken;
					break;
				}
				case '!':  case '"':  case '\'':  case '(':
				case ')':  case ',':  case '-':  case '.':
				case ':':  case ';':  case '?':  case '[':
				case ']':  case '`':  case '{':  case '}':
				case '\u00ab':  case '\u00b4':  case '\u00bb':  case '\u00bf':
				{
					mPUNCTUATION(true);
					theRetToken=_returnToken;
					break;
				}
				case '#':  case '$':  case '%':  case '&':
				case '*':  case '+':  case '/':  case '<':
				case '=':  case '>':  case '@':  case '\\':
				case '^':  case '_':  case '|':  case '~':
				case '\u0080':  case '\u0081':  case '\u0082':  case '\u0083':
				case '\u0084':  case '\u0085':  case '\u0086':  case '\u0087':
				case '\u0088':  case '\u0089':  case '\u008a':  case '\u008b':
				case '\u008c':  case '\u008d':  case '\u008e':  case '\u008f':
				case '\u0090':  case '\u0091':  case '\u0092':  case '\u0093':
				case '\u0094':  case '\u0095':  case '\u0096':  case '\u0097':
				case '\u0098':  case '\u0099':  case '\u009a':  case '\u009b':
				case '\u009c':  case '\u009d':  case '\u009e':  case '\u009f':
				case '\u00a1':  case '\u00a2':  case '\u00a3':  case '\u00a4':
				case '\u00a5':  case '\u00a6':  case '\u00a7':  case '\u00a8':
				case '\u00a9':  case '\u00aa':  case '\u00ac':  case '\u00ad':
				case '\u00ae':  case '\u00af':  case '\u00b0':  case '\u00b1':
				case '\u00b2':  case '\u00b3':  case '\u00b5':  case '\u00b6':
				case '\u00b7':  case '\u00b8':  case '\u00b9':  case '\u00ba':
				case '\u00bc':  case '\u00bd':  case '\u00be':  case '\u00d7':
				case '\u00f7':
				{
					mSPECIALS(true);
					theRetToken=_returnToken;
					break;
				}
				case '\t':  case '\n':  case '\u000c':  case '\r':
				case ' ':
				{
					mWS(true);
					theRetToken=_returnToken;
					break;
				}
				default:
				{
					if (LA(1)==EOF_CHAR) {uponEOF(); _returnToken = makeToken(Token.EOF_TYPE);}
				else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
				}
				}
				if ( _returnToken==null ) continue tryAgain; // found SKIP token
				_ttype = _returnToken.getType();
				_returnToken.setType(_ttype);
				return _returnToken;
			}
			catch (RecognitionException e) {
				throw new TokenStreamRecognitionException(e);
			}
		}
		catch (CharStreamException cse) {
			if ( cse instanceof CharStreamIOException ) {
				throw new TokenStreamIOException(((CharStreamIOException)cse).io);
			}
			else {
				throw new TokenStreamException(cse.getMessage());
			}
		}
	}
}

	public final void mWORD(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = WORD;
		int _saveIndex;
		
		{
		int _cnt12=0;
		_loop12:
		do {
			switch ( LA(1)) {
			case '0':  case '1':  case '2':  case '3':
			case '4':  case '5':  case '6':  case '7':
			case '8':  case '9':
			{
				{
				matchRange('0','9');
				}
				break;
			}
			case 'A':  case 'B':  case 'C':  case 'D':
			case 'E':  case 'F':  case 'G':  case 'H':
			case 'I':  case 'J':  case 'K':  case 'L':
			case 'M':  case 'N':  case 'O':  case 'P':
			case 'Q':  case 'R':  case 'S':  case 'T':
			case 'U':  case 'V':  case 'W':  case 'X':
			case 'Y':  case 'Z':
			{
				{
				matchRange('A','Z');
				}
				break;
			}
			case 'a':  case 'b':  case 'c':  case 'd':
			case 'e':  case 'f':  case 'g':  case 'h':
			case 'i':  case 'j':  case 'k':  case 'l':
			case 'm':  case 'n':  case 'o':  case 'p':
			case 'q':  case 'r':  case 's':  case 't':
			case 'u':  case 'v':  case 'w':  case 'x':
			case 'y':  case 'z':
			{
				{
				matchRange('a','z');
				}
				break;
			}
			case '\u00c0':  case '\u00c1':  case '\u00c2':  case '\u00c3':
			case '\u00c4':  case '\u00c5':  case '\u00c6':  case '\u00c7':
			case '\u00c8':  case '\u00c9':  case '\u00ca':  case '\u00cb':
			case '\u00cc':  case '\u00cd':  case '\u00ce':  case '\u00cf':
			case '\u00d0':  case '\u00d1':  case '\u00d2':  case '\u00d3':
			case '\u00d4':  case '\u00d5':  case '\u00d6':
			{
				{
				matchRange('\300','\326');
				}
				break;
			}
			case '\u00d8':  case '\u00d9':  case '\u00da':  case '\u00db':
			case '\u00dc':  case '\u00dd':  case '\u00de':  case '\u00df':
			case '\u00e0':  case '\u00e1':  case '\u00e2':  case '\u00e3':
			case '\u00e4':  case '\u00e5':  case '\u00e6':  case '\u00e7':
			case '\u00e8':  case '\u00e9':  case '\u00ea':  case '\u00eb':
			case '\u00ec':  case '\u00ed':  case '\u00ee':  case '\u00ef':
			case '\u00f0':  case '\u00f1':  case '\u00f2':  case '\u00f3':
			case '\u00f4':  case '\u00f5':  case '\u00f6':
			{
				{
				matchRange('\330','\366');
				}
				break;
			}
			case '\u00f8':  case '\u00f9':  case '\u00fa':  case '\u00fb':
			case '\u00fc':  case '\u00fd':  case '\u00fe':  case '\u00ff':
			{
				{
				matchRange('\370','\377');
				}
				break;
			}
			default:
			{
				if ( _cnt12>=1 ) { break _loop12; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
			}
			}
			_cnt12++;
		} while (true);
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mPUNCTUATION(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = PUNCTUATION;
		int _saveIndex;
		
		{
		switch ( LA(1)) {
		case '!':
		{
			match('!');
			break;
		}
		case '"':
		{
			match('"');
			break;
		}
		case '\'':
		{
			match('\'');
			break;
		}
		case '(':
		{
			match('(');
			break;
		}
		case ')':
		{
			match(')');
			break;
		}
		case ',':
		{
			match(',');
			break;
		}
		case '-':
		{
			match('-');
			break;
		}
		case '.':
		{
			match('.');
			break;
		}
		case ':':
		{
			match(':');
			break;
		}
		case ';':
		{
			match(';');
			break;
		}
		case '?':
		{
			match('?');
			break;
		}
		case '[':
		{
			match('[');
			break;
		}
		case ']':
		{
			match(']');
			break;
		}
		case '`':
		{
			match('`');
			break;
		}
		case '{':
		{
			match('{');
			break;
		}
		case '}':
		{
			match('}');
			break;
		}
		case '\u00ab':
		{
			match('\253');
			break;
		}
		case '\u00b4':
		{
			match('\264');
			break;
		}
		case '\u00bb':
		{
			match('\273');
			break;
		}
		case '\u00bf':
		{
			match('\277');
			break;
		}
		default:
		{
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		}
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mSPECIALS(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = SPECIALS;
		int _saveIndex;
		
		{
		switch ( LA(1)) {
		case '#':
		{
			match('#');
			break;
		}
		case '$':
		{
			match('$');
			break;
		}
		case '%':
		{
			match('%');
			break;
		}
		case '&':
		{
			match('&');
			break;
		}
		case '+':
		{
			match('+');
			break;
		}
		case '<':
		{
			match('<');
			break;
		}
		case '=':
		{
			match('=');
			break;
		}
		case '*':
		{
			match('*');
			break;
		}
		case '/':
		{
			match('/');
			break;
		}
		case '>':
		{
			match('>');
			break;
		}
		case '@':
		{
			match('@');
			break;
		}
		case '\\':
		{
			match('\\');
			break;
		}
		case '^':
		{
			match('^');
			break;
		}
		case '_':
		{
			match('_');
			break;
		}
		case '|':
		{
			match('|');
			break;
		}
		case '~':
		{
			match('~');
			break;
		}
		case '\u00a1':  case '\u00a2':  case '\u00a3':  case '\u00a4':
		case '\u00a5':  case '\u00a6':  case '\u00a7':  case '\u00a8':
		case '\u00a9':  case '\u00aa':
		{
			{
			matchRange('\241','\252');
			}
			break;
		}
		case '\u00ac':  case '\u00ad':  case '\u00ae':  case '\u00af':
		case '\u00b0':  case '\u00b1':  case '\u00b2':  case '\u00b3':
		{
			{
			matchRange('\254','\263');
			}
			break;
		}
		case '\u00b5':  case '\u00b6':  case '\u00b7':  case '\u00b8':
		case '\u00b9':  case '\u00ba':
		{
			{
			matchRange('\265','\272');
			}
			break;
		}
		case '\u00bc':  case '\u00bd':  case '\u00be':
		{
			{
			matchRange('\274','\276');
			}
			break;
		}
		case '\u00d7':
		{
			match('\327');
			break;
		}
		case '\u00f7':
		{
			match('\367');
			break;
		}
		case '\u0080':  case '\u0081':  case '\u0082':  case '\u0083':
		case '\u0084':  case '\u0085':  case '\u0086':  case '\u0087':
		case '\u0088':  case '\u0089':  case '\u008a':  case '\u008b':
		case '\u008c':  case '\u008d':  case '\u008e':  case '\u008f':
		case '\u0090':  case '\u0091':  case '\u0092':  case '\u0093':
		case '\u0094':  case '\u0095':  case '\u0096':  case '\u0097':
		case '\u0098':  case '\u0099':  case '\u009a':  case '\u009b':
		case '\u009c':  case '\u009d':  case '\u009e':  case '\u009f':
		{
			{
			matchRange('\200','\237');
			}
			break;
		}
		default:
		{
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		}
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mWS(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = WS;
		int _saveIndex;
		
		{
		int _cnt25=0;
		_loop25:
		do {
			switch ( LA(1)) {
			case ' ':
			{
				match(' ');
				break;
			}
			case '\t':
			{
				match('\t');
				((InputState)inputState).column +=
						               7 - ((((InputState)inputState).column-1) % 8);
							
				break;
			}
			case '\u000c':
			{
				match('\f');
				break;
			}
			case '\n':  case '\r':
			{
				{
				if ((LA(1)=='\r') && (LA(2)=='\n')) {
					match("\r\n");
					((InputState)inputState).position--;
				}
				else if ((LA(1)=='\r') && (true)) {
					match('\r');
				}
				else if ((LA(1)=='\n')) {
					match('\n');
				}
				else {
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				
				}
				newline();
				break;
			}
			default:
			{
				if ( _cnt25>=1 ) { break _loop25; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
			}
			}
			_cnt25++;
		} while (true);
		}
		_ttype = Token.SKIP;
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	
	
	}
