// $ANTLR 2.7.1: "scheme.g" -> "SchemeLexer.java"$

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
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/scheme/scheme.g.rca $
   * $Revision: 1.23 $
   * $Aliases: Release_5.0_beta_1 $
   * $Author: jjh $
   * $Date: Wed Jul 26 14:46:16 2006 $
   * $State: Stable $
   */
  
  package de.allerton.analysis.parser.scheme;

  import de.allerton.analysis.parser.scheme.symtab.*;
  import de.allerton.analysis.parser.PushbackLexer;
  import de.allerton.analysis.parser.InputState;
  import de.allerton.analysis.parser.Block;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenASTFactory;
  import de.allerton.analysis.suffix.Atom;
  import de.allerton.analysis.VersionSet;

  import java.util.Vector;
  import java.util.Stack;
  import java.io.InputStream;
  import java.io.IOException;
  import java.io.FileInputStream;
  import java.io.Reader;
  import java.io.File;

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

public class SchemeLexer extends antlr.CharScanner implements SchemeTokenTypes, TokenStream
 {

  private SchemeParser parser;
  public void setParser(SchemeParser parser) { this.parser = parser; }
  public SchemeParser getParser() { return parser; }

  public void newline()
  {
    super.newline();
    ((InputState)inputState).column = 0;
  }

  public void consume() throws antlr.CharStreamException
  {
    if (inputState.guessing == 0)
	{
	  InputState state = (InputState)inputState;
	  if (text.length() == 0)
	  {
	    // remember token start column
	    state.tokColumn = state.column;
	    state.tokPosition = state.position;
	  }
	  state.column++;
	  state.position++;
	}
    super.consume();
  }
  
  protected Token makeToken(int t) {
    TokenAST tok = (TokenAST)super.makeToken(t);
    ((InputState)inputState).processToken(tok);
    return tok;
  }
public SchemeLexer(InputStream in) {
	this(new ByteBuffer(in));
}
public SchemeLexer(Reader in) {
	this(new CharBuffer(in));
}
public SchemeLexer(InputBuffer ib) {
	this(new LexerSharedInputState(ib));
}
public SchemeLexer(LexerSharedInputState state) {
	super(state);
	literals = new Hashtable();
	literals.put(new ANTLRHashString(",", this), Integer.valueOf(71));
	literals.put(new ANTLRHashString("case", this), Integer.valueOf(54));
	literals.put(new ANTLRHashString("unquote-splicing", this), Integer.valueOf(45));
	literals.put(new ANTLRHashString("quote", this), Integer.valueOf(46));
	literals.put(new ANTLRHashString("=>", this), Integer.valueOf(42));
	literals.put(new ANTLRHashString("#(", this), Integer.valueOf(70));
	literals.put(new ANTLRHashString("and", this), Integer.valueOf(52));
	literals.put(new ANTLRHashString(")", this), Integer.valueOf(66));
	literals.put(new ANTLRHashString("letrec", this), Integer.valueOf(56));
	literals.put(new ANTLRHashString("syntax-rules", this), Integer.valueOf(63));
	literals.put(new ANTLRHashString("(", this), Integer.valueOf(65));
	literals.put(new ANTLRHashString("do", this), Integer.valueOf(58));
	literals.put(new ANTLRHashString("@", this), Integer.valueOf(72));
	literals.put(new ANTLRHashString("set!", this), Integer.valueOf(49));
	literals.put(new ANTLRHashString("'", this), Integer.valueOf(69));
	literals.put(new ANTLRHashString("lambda", this), Integer.valueOf(47));
	literals.put(new ANTLRHashString("quasiquote", this), Integer.valueOf(60));
	literals.put(new ANTLRHashString("or", this), Integer.valueOf(53));
	literals.put(new ANTLRHashString("if", this), Integer.valueOf(48));
	literals.put(new ANTLRHashString("unquote", this), Integer.valueOf(44));
	literals.put(new ANTLRHashString("define-syntax", this), Integer.valueOf(64));
	literals.put(new ANTLRHashString("delay", this), Integer.valueOf(59));
	literals.put(new ANTLRHashString("let*", this), Integer.valueOf(57));
	literals.put(new ANTLRHashString("define", this), Integer.valueOf(43));
	literals.put(new ANTLRHashString("let-syntax", this), Integer.valueOf(61));
	literals.put(new ANTLRHashString("cond", this), Integer.valueOf(51));
	literals.put(new ANTLRHashString("letrec-syntax", this), Integer.valueOf(62));
	literals.put(new ANTLRHashString("`", this), Integer.valueOf(68));
	literals.put(new ANTLRHashString("begin", this), Integer.valueOf(50));
	literals.put(new ANTLRHashString(".", this), Integer.valueOf(67));
	literals.put(new ANTLRHashString("else", this), Integer.valueOf(41));
	literals.put(new ANTLRHashString("let", this), Integer.valueOf(55));
caseSensitiveLiterals = false;
setCaseSensitive(false);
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
				case '\t':  case '\n':  case '\u000c':  case '\r':
				case ' ':
				{
					mWS(true);
					theRetToken=_returnToken;
					break;
				}
				case ';':
				{
					mCOMMENT(true);
					theRetToken=_returnToken;
					break;
				}
				case '"':
				{
					mSTRING(true);
					theRetToken=_returnToken;
					break;
				}
				case '!':  case '$':  case '%':  case '&':
				case '*':  case '/':  case ':':  case '<':
				case '=':  case '>':  case '?':  case '^':
				case '_':  case 'a':  case 'b':  case 'c':
				case 'd':  case 'e':  case 'f':  case 'g':
				case 'h':  case 'i':  case 'j':  case 'k':
				case 'l':  case 'm':  case 'n':  case 'o':
				case 'p':  case 'q':  case 'r':  case 's':
				case 't':  case 'u':  case 'v':  case 'w':
				case 'x':  case 'y':  case 'z':  case '~':
				{
					mIDENTIFIER(true);
					theRetToken=_returnToken;
					break;
				}
				case '(':
				{
					mLPAREN(true);
					theRetToken=_returnToken;
					break;
				}
				case ')':
				{
					mRPAREN(true);
					theRetToken=_returnToken;
					break;
				}
				case '\'':
				{
					mQUOTE(true);
					theRetToken=_returnToken;
					break;
				}
				case '`':
				{
					mQUASIQUOTE(true);
					theRetToken=_returnToken;
					break;
				}
				case ',':
				{
					mUNQUOTE(true);
					theRetToken=_returnToken;
					break;
				}
				case '@':
				{
					mUNQUOTE_SPLICING(true);
					theRetToken=_returnToken;
					break;
				}
				default:
					if ((LA(1)=='#') && (LA(2)=='f'||LA(2)=='t')) {
						mBOOLEAN(true);
						theRetToken=_returnToken;
					}
					else if ((LA(1)=='#') && (LA(2)=='\\')) {
						mCHARACTER(true);
						theRetToken=_returnToken;
					}
					else if ((LA(1)=='#') && (LA(2)=='(')) {
						mVECTOR_START(true);
						theRetToken=_returnToken;
					}
					else if ((_tokenSet_0.member(LA(1))) && (true)) {
						mNUMBER(true);
						theRetToken=_returnToken;
					}
				else {
					if (LA(1)==EOF_CHAR) {uponEOF(); _returnToken = makeToken(Token.EOF_TYPE);}
				else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
				}
				}
				if ( _returnToken==null ) continue tryAgain; // found SKIP token
				_ttype = _returnToken.getType();
				_ttype = testLiteralsTable(_ttype);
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

	public final void mWS(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = WS;
		int _saveIndex;
		
		{
		int _cnt190=0;
		_loop190:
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
				if ( inputState.guessing==0 ) {
					((InputState)inputState).column +=
							               7 - ((((InputState)inputState).column-1) % 8);
								
				}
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
				if ((LA(1)=='\r') && (LA(2)=='\n') && (true)) {
					match("\r\n");
					if ( inputState.guessing==0 ) {
						((InputState)inputState).position--;
					}
				}
				else if ((LA(1)=='\r') && (true) && (true)) {
					match('\r');
				}
				else if ((LA(1)=='\n')) {
					match('\n');
				}
				else {
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				
				}
				if ( inputState.guessing==0 ) {
					newline();
				}
				break;
			}
			default:
			{
				if ( _cnt190>=1 ) { break _loop190; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
			}
			}
			_cnt190++;
		} while (true);
		}
		if ( inputState.guessing==0 ) {
			_ttype = Token.SKIP;
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mCOMMENT(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = COMMENT;
		int _saveIndex;
		
		match(';');
		if ( inputState.guessing==0 ) {
			
				  PushbackLexer lexer =
				  new PushbackLexer(new CommentLexer(getInputState()));
				  _token = makeToken(SEMI);
				  _token.setText(new String(text.getBuffer(), _begin,
					  text.length()-_begin));
				  ((TokenAST)_token).setComment(true);
				  lexer.pushback((TokenAST)_token);
				  _token = null;
				  _ttype = Token.SKIP;
				  CommentParser parser = new CommentParser(lexer);
				  parser.setup();
				  parser.comment();
				  ((TokenASTFactory)getParser().getASTFactory()).insert(parser.getAST());
				
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mBOOLEAN(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = BOOLEAN;
		int _saveIndex;
		
		match('#');
		{
		switch ( LA(1)) {
		case 't':
		{
			match('t');
			break;
		}
		case 'f':
		{
			match('f');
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
	
	public final void mCHARACTER(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = CHARACTER;
		int _saveIndex;
		
		match("#\\");
		{
		if ((LA(1)=='n'||LA(1)=='s') && (LA(2)=='e'||LA(2)=='p')) {
			mCHARACTER_NAME(false);
		}
		else if ((_tokenSet_1.member(LA(1))) && (true)) {
			{
			match(_tokenSet_1);
			}
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mCHARACTER_NAME(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = CHARACTER_NAME;
		int _saveIndex;
		
		switch ( LA(1)) {
		case 's':
		{
			match("space");
			break;
		}
		case 'n':
		{
			match("newline");
			break;
		}
		default:
		{
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mSTRING(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = STRING;
		int _saveIndex;
		
		match("\"");
		{
		_loop200:
		do {
			if ((_tokenSet_2.member(LA(1)))) {
				mSTRING_ELEMENT(false);
			}
			else {
				break _loop200;
			}
			
		} while (true);
		}
		match("\"");
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mSTRING_ELEMENT(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = STRING_ELEMENT;
		int _saveIndex;
		
		if ((_tokenSet_3.member(LA(1)))) {
			{
			match(_tokenSet_3);
			}
		}
		else if ((LA(1)=='\\')) {
			match('\\');
			{
			switch ( LA(1)) {
			case '"':
			{
				match('"');
				break;
			}
			case '\\':
			{
				match('\\');
				break;
			}
			case 'n':
			{
				match('n');
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mNUMBER(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = NUMBER;
		int _saveIndex;
		
		boolean synPredMatched206 = false;
		if (((LA(1)=='#') && (LA(2)=='b'||LA(2)=='e'||LA(2)=='i') && (_tokenSet_4.member(LA(3))))) {
			int _m206 = mark();
			synPredMatched206 = true;
			inputState.guessing++;
			try {
				{
				if ((LA(1)=='#') && (LA(2)=='b')) {
					match("#b");
				}
				else if ((LA(1)=='#') && (LA(2)=='i')) {
					match("#i#b");
				}
				else if ((LA(1)=='#') && (LA(2)=='e')) {
					match("#e#b");
				}
				else {
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				
				}
			}
			catch (RecognitionException pe) {
				synPredMatched206 = false;
			}
			rewind(_m206);
			inputState.guessing--;
		}
		if ( synPredMatched206 ) {
			mNUM_2(false);
		}
		else {
			boolean synPredMatched208 = false;
			if (((LA(1)=='#') && (LA(2)=='e'||LA(2)=='i'||LA(2)=='o') && (_tokenSet_5.member(LA(3))))) {
				int _m208 = mark();
				synPredMatched208 = true;
				inputState.guessing++;
				try {
					{
					if ((LA(1)=='#') && (LA(2)=='o')) {
						match("#o");
					}
					else if ((LA(1)=='#') && (LA(2)=='i')) {
						match("#i#o");
					}
					else if ((LA(1)=='#') && (LA(2)=='e')) {
						match("#e#o");
					}
					else {
						throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
					}
					
					}
				}
				catch (RecognitionException pe) {
					synPredMatched208 = false;
				}
				rewind(_m208);
				inputState.guessing--;
			}
			if ( synPredMatched208 ) {
				mNUM_8(false);
			}
			else {
				boolean synPredMatched210 = false;
				if (((LA(1)=='#') && (LA(2)=='e'||LA(2)=='i'||LA(2)=='x') && (_tokenSet_6.member(LA(3))))) {
					int _m210 = mark();
					synPredMatched210 = true;
					inputState.guessing++;
					try {
						{
						if ((LA(1)=='#') && (LA(2)=='x')) {
							match("#x");
						}
						else if ((LA(1)=='#') && (LA(2)=='i')) {
							match("#i#x");
						}
						else if ((LA(1)=='#') && (LA(2)=='e')) {
							match("#e#x");
						}
						else {
							throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
						}
						
						}
					}
					catch (RecognitionException pe) {
						synPredMatched210 = false;
					}
					rewind(_m210);
					inputState.guessing--;
				}
				if ( synPredMatched210 ) {
					mNUM_16(false);
				}
				else {
					boolean synPredMatched219 = false;
					if (((LA(1)=='.') && (LA(2)=='.') && (LA(3)=='.'))) {
						int _m219 = mark();
						synPredMatched219 = true;
						inputState.guessing++;
						try {
							{
							match("...");
							}
						}
						catch (RecognitionException pe) {
							synPredMatched219 = false;
						}
						rewind(_m219);
						inputState.guessing--;
					}
					if ( synPredMatched219 ) {
						match("...");
						if ( inputState.guessing==0 ) {
							_ttype = ELLIPSIS;
						}
					}
					else {
						boolean synPredMatched214 = false;
						if (((LA(1)=='+'||LA(1)=='-') && (true) && (true))) {
							int _m214 = mark();
							synPredMatched214 = true;
							inputState.guessing++;
							try {
								{
								{
								switch ( LA(1)) {
								case '+':
								{
									match('+');
									break;
								}
								case '-':
								{
									match('-');
									break;
								}
								default:
								{
									throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
								}
								}
								}
								{
								switch ( LA(1)) {
								case '\t':  case '\n':  case '\u000c':  case '\r':
								case ' ':
								{
									mWS(false);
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
								default:
								{
									throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
								}
								}
								}
								}
							}
							catch (RecognitionException pe) {
								synPredMatched214 = false;
							}
							rewind(_m214);
							inputState.guessing--;
						}
						if ( synPredMatched214 ) {
							{
							switch ( LA(1)) {
							case '+':
							{
								match('+');
								break;
							}
							case '-':
							{
								match('-');
								break;
							}
							default:
							{
								throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
							}
							}
							}
							if ( inputState.guessing==0 ) {
								_ttype = IDENTIFIER;
							}
						}
						else {
							boolean synPredMatched217 = false;
							if (((LA(1)=='.') && (true) && (true))) {
								int _m217 = mark();
								synPredMatched217 = true;
								inputState.guessing++;
								try {
									{
									match('.');
									mWS(false);
									}
								}
								catch (RecognitionException pe) {
									synPredMatched217 = false;
								}
								rewind(_m217);
								inputState.guessing--;
							}
							if ( synPredMatched217 ) {
								match('.');
								if ( inputState.guessing==0 ) {
									_ttype = DOT;
								}
							}
							else if ((_tokenSet_0.member(LA(1))) && (true) && (true)) {
								mNUM_10(false);
							}
							else {
								throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
							}
							}}}}}
							if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
								_token = makeToken(_ttype);
								_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
							}
							_returnToken = _token;
						}
						
	protected final void mNUM_2(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = NUM_2;
		int _saveIndex;
		
		mPREFIX_2(false);
		mCOMPLEX_2(false);
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mNUM_8(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = NUM_8;
		int _saveIndex;
		
		mPREFIX_8(false);
		mCOMPLEX_8(false);
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mNUM_16(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = NUM_16;
		int _saveIndex;
		
		mPREFIX_16(false);
		mCOMPLEX_16(false);
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mNUM_10(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = NUM_10;
		int _saveIndex;
		
		mPREFIX_10(false);
		mCOMPLEX_10(false);
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mPREFIX_2(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = PREFIX_2;
		int _saveIndex;
		
		boolean synPredMatched329 = false;
		if (((LA(1)=='#') && (LA(2)=='b') && (_tokenSet_4.member(LA(3))))) {
			int _m329 = mark();
			synPredMatched329 = true;
			inputState.guessing++;
			try {
				{
				match("#b");
				}
			}
			catch (RecognitionException pe) {
				synPredMatched329 = false;
			}
			rewind(_m329);
			inputState.guessing--;
		}
		if ( synPredMatched329 ) {
			mRADIX_2(false);
			mEXACTNESS(false);
		}
		else {
			boolean synPredMatched331 = false;
			if (((LA(1)=='#') && (LA(2)=='b'||LA(2)=='e'||LA(2)=='i') && (_tokenSet_4.member(LA(3))))) {
				int _m331 = mark();
				synPredMatched331 = true;
				inputState.guessing++;
				try {
					{
					if ((LA(1)=='#') && (LA(2)=='i')) {
						match("#i");
					}
					else if ((LA(1)=='#') && (LA(2)=='e')) {
						match("#e");
					}
					else {
						throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
					}
					
					}
				}
				catch (RecognitionException pe) {
					synPredMatched331 = false;
				}
				rewind(_m331);
				inputState.guessing--;
			}
			if ( synPredMatched331 ) {
				mEXACTNESS(false);
				mRADIX_2(false);
			}
			else {
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
				_token = makeToken(_ttype);
				_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
			}
			_returnToken = _token;
		}
		
	protected final void mCOMPLEX_2(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = COMPLEX_2;
		int _saveIndex;
		
		boolean synPredMatched226 = false;
		if (((LA(1)=='+'||LA(1)=='-') && (_tokenSet_7.member(LA(2))) && (true))) {
			int _m226 = mark();
			synPredMatched226 = true;
			inputState.guessing++;
			try {
				{
				switch ( LA(1)) {
				case '+':
				{
					match('+');
					break;
				}
				case '-':
				{
					match('-');
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
			}
			catch (RecognitionException pe) {
				synPredMatched226 = false;
			}
			rewind(_m226);
			inputState.guessing--;
		}
		if ( synPredMatched226 ) {
			{
			switch ( LA(1)) {
			case '+':
			{
				match('+');
				break;
			}
			case '-':
			{
				match('-');
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			mCOMPLEX_2B(false);
		}
		else if ((_tokenSet_7.member(LA(1))) && (true) && (true)) {
			mCOMPLEX_2B(false);
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mPREFIX_8(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = PREFIX_8;
		int _saveIndex;
		
		boolean synPredMatched334 = false;
		if (((LA(1)=='#') && (LA(2)=='o') && (_tokenSet_5.member(LA(3))))) {
			int _m334 = mark();
			synPredMatched334 = true;
			inputState.guessing++;
			try {
				{
				match("#o");
				}
			}
			catch (RecognitionException pe) {
				synPredMatched334 = false;
			}
			rewind(_m334);
			inputState.guessing--;
		}
		if ( synPredMatched334 ) {
			mRADIX_8(false);
			mEXACTNESS(false);
		}
		else {
			boolean synPredMatched336 = false;
			if (((LA(1)=='#') && (LA(2)=='e'||LA(2)=='i'||LA(2)=='o') && (_tokenSet_5.member(LA(3))))) {
				int _m336 = mark();
				synPredMatched336 = true;
				inputState.guessing++;
				try {
					{
					if ((LA(1)=='#') && (LA(2)=='i')) {
						match("#i");
					}
					else if ((LA(1)=='#') && (LA(2)=='e')) {
						match("#e");
					}
					else {
						throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
					}
					
					}
				}
				catch (RecognitionException pe) {
					synPredMatched336 = false;
				}
				rewind(_m336);
				inputState.guessing--;
			}
			if ( synPredMatched336 ) {
				mEXACTNESS(false);
				mRADIX_8(false);
			}
			else {
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
				_token = makeToken(_ttype);
				_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
			}
			_returnToken = _token;
		}
		
	protected final void mCOMPLEX_8(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = COMPLEX_8;
		int _saveIndex;
		
		boolean synPredMatched239 = false;
		if (((LA(1)=='+'||LA(1)=='-') && (_tokenSet_8.member(LA(2))) && (true))) {
			int _m239 = mark();
			synPredMatched239 = true;
			inputState.guessing++;
			try {
				{
				switch ( LA(1)) {
				case '+':
				{
					match('+');
					break;
				}
				case '-':
				{
					match('-');
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
			}
			catch (RecognitionException pe) {
				synPredMatched239 = false;
			}
			rewind(_m239);
			inputState.guessing--;
		}
		if ( synPredMatched239 ) {
			{
			switch ( LA(1)) {
			case '+':
			{
				match('+');
				break;
			}
			case '-':
			{
				match('-');
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			mCOMPLEX_8B(false);
		}
		else if ((_tokenSet_8.member(LA(1))) && (true) && (true)) {
			mCOMPLEX_8B(false);
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mPREFIX_10(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = PREFIX_10;
		int _saveIndex;
		
		boolean synPredMatched339 = false;
		if (((_tokenSet_0.member(LA(1))) && (true) && (true))) {
			int _m339 = mark();
			synPredMatched339 = true;
			inputState.guessing++;
			try {
				{
				if ((LA(1)=='#') && (LA(2)=='i')) {
					match("#i");
				}
				else if ((LA(1)=='#') && (LA(2)=='e')) {
					match("#e");
				}
				else {
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				
				}
			}
			catch (RecognitionException pe) {
				synPredMatched339 = false;
			}
			rewind(_m339);
			inputState.guessing--;
		}
		if ( synPredMatched339 ) {
			mEXACTNESS(false);
			mRADIX_10(false);
		}
		else if ((_tokenSet_0.member(LA(1))) && (true) && (true)) {
			mRADIX_10(false);
			mEXACTNESS(false);
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mCOMPLEX_10(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = COMPLEX_10;
		int _saveIndex;
		
		boolean synPredMatched252 = false;
		if (((LA(1)=='+'||LA(1)=='-') && (_tokenSet_9.member(LA(2))) && (true))) {
			int _m252 = mark();
			synPredMatched252 = true;
			inputState.guessing++;
			try {
				{
				switch ( LA(1)) {
				case '+':
				{
					match('+');
					break;
				}
				case '-':
				{
					match('-');
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
			}
			catch (RecognitionException pe) {
				synPredMatched252 = false;
			}
			rewind(_m252);
			inputState.guessing--;
		}
		if ( synPredMatched252 ) {
			{
			switch ( LA(1)) {
			case '+':
			{
				match('+');
				break;
			}
			case '-':
			{
				match('-');
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			mCOMPLEX_10B(false);
		}
		else if ((_tokenSet_9.member(LA(1))) && (true) && (true)) {
			mCOMPLEX_10B(false);
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mPREFIX_16(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = PREFIX_16;
		int _saveIndex;
		
		boolean synPredMatched342 = false;
		if (((LA(1)=='#') && (LA(2)=='x') && (_tokenSet_6.member(LA(3))))) {
			int _m342 = mark();
			synPredMatched342 = true;
			inputState.guessing++;
			try {
				{
				match("#x");
				}
			}
			catch (RecognitionException pe) {
				synPredMatched342 = false;
			}
			rewind(_m342);
			inputState.guessing--;
		}
		if ( synPredMatched342 ) {
			mRADIX_16(false);
			mEXACTNESS(false);
		}
		else {
			boolean synPredMatched344 = false;
			if (((LA(1)=='#') && (LA(2)=='e'||LA(2)=='i'||LA(2)=='x') && (_tokenSet_6.member(LA(3))))) {
				int _m344 = mark();
				synPredMatched344 = true;
				inputState.guessing++;
				try {
					{
					if ((LA(1)=='#') && (LA(2)=='i')) {
						match("#i");
					}
					else if ((LA(1)=='#') && (LA(2)=='e')) {
						match("#e");
					}
					else {
						throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
					}
					
					}
				}
				catch (RecognitionException pe) {
					synPredMatched344 = false;
				}
				rewind(_m344);
				inputState.guessing--;
			}
			if ( synPredMatched344 ) {
				mEXACTNESS(false);
				mRADIX_16(false);
			}
			else {
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
				_token = makeToken(_ttype);
				_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
			}
			_returnToken = _token;
		}
		
	protected final void mCOMPLEX_16(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = COMPLEX_16;
		int _saveIndex;
		
		boolean synPredMatched265 = false;
		if (((LA(1)=='+'||LA(1)=='-') && (_tokenSet_10.member(LA(2))) && (true))) {
			int _m265 = mark();
			synPredMatched265 = true;
			inputState.guessing++;
			try {
				{
				switch ( LA(1)) {
				case '+':
				{
					match('+');
					break;
				}
				case '-':
				{
					match('-');
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
			}
			catch (RecognitionException pe) {
				synPredMatched265 = false;
			}
			rewind(_m265);
			inputState.guessing--;
		}
		if ( synPredMatched265 ) {
			{
			switch ( LA(1)) {
			case '+':
			{
				match('+');
				break;
			}
			case '-':
			{
				match('-');
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			mCOMPLEX_16B(false);
		}
		else if ((_tokenSet_10.member(LA(1))) && (true) && (true)) {
			mCOMPLEX_16B(false);
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mCOMPLEX_2B(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = COMPLEX_2B;
		int _saveIndex;
		
		boolean synPredMatched232 = false;
		if (((_tokenSet_7.member(LA(1))) && (_tokenSet_11.member(LA(2))) && (true))) {
			int _m232 = mark();
			synPredMatched232 = true;
			inputState.guessing++;
			try {
				{
				{
				switch ( LA(1)) {
				case '0':  case '1':
				{
					mUREAL_2(false);
					break;
				}
				case '+':  case '-':
				{
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
				{
				switch ( LA(1)) {
				case '+':
				{
					match('+');
					break;
				}
				case '-':
				{
					match('-');
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
				}
			}
			catch (RecognitionException pe) {
				synPredMatched232 = false;
			}
			rewind(_m232);
			inputState.guessing--;
		}
		if ( synPredMatched232 ) {
			{
			switch ( LA(1)) {
			case '0':  case '1':
			{
				mUREAL_2(false);
				break;
			}
			case '+':  case '-':
			{
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			{
			switch ( LA(1)) {
			case '+':
			{
				match('+');
				break;
			}
			case '-':
			{
				match('-');
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			{
			switch ( LA(1)) {
			case '0':  case '1':
			{
				mUREAL_2(false);
				break;
			}
			case 'i':
			{
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			match('i');
		}
		else if ((LA(1)=='0'||LA(1)=='1') && (true) && (true)) {
			mUREAL_2(false);
			{
			if ((LA(1)=='@')) {
				match('@');
				mREAL_2(false);
			}
			else {
			}
			
			}
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mUREAL_2(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = UREAL_2;
		int _saveIndex;
		
		mUINTEGER_2(false);
		{
		if ((LA(1)=='/')) {
			match('/');
			mUINTEGER_2(false);
		}
		else {
		}
		
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mREAL_2(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = REAL_2;
		int _saveIndex;
		
		mSIGN(false);
		mUREAL_2(false);
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mCOMPLEX_8B(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = COMPLEX_8B;
		int _saveIndex;
		
		boolean synPredMatched245 = false;
		if (((_tokenSet_8.member(LA(1))) && (_tokenSet_12.member(LA(2))) && (true))) {
			int _m245 = mark();
			synPredMatched245 = true;
			inputState.guessing++;
			try {
				{
				{
				switch ( LA(1)) {
				case '0':  case '1':  case '2':  case '3':
				case '4':  case '5':  case '6':  case '7':
				{
					mUREAL_8(false);
					break;
				}
				case '+':  case '-':
				{
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
				{
				switch ( LA(1)) {
				case '+':
				{
					match('+');
					break;
				}
				case '-':
				{
					match('-');
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
				}
			}
			catch (RecognitionException pe) {
				synPredMatched245 = false;
			}
			rewind(_m245);
			inputState.guessing--;
		}
		if ( synPredMatched245 ) {
			{
			switch ( LA(1)) {
			case '0':  case '1':  case '2':  case '3':
			case '4':  case '5':  case '6':  case '7':
			{
				mUREAL_8(false);
				break;
			}
			case '+':  case '-':
			{
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			{
			switch ( LA(1)) {
			case '+':
			{
				match('+');
				break;
			}
			case '-':
			{
				match('-');
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			{
			switch ( LA(1)) {
			case '0':  case '1':  case '2':  case '3':
			case '4':  case '5':  case '6':  case '7':
			{
				mUREAL_8(false);
				break;
			}
			case 'i':
			{
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			match('i');
		}
		else if (((LA(1) >= '0' && LA(1) <= '7')) && (true) && (true)) {
			mUREAL_8(false);
			{
			if ((LA(1)=='@')) {
				match('@');
				mREAL_8(false);
			}
			else {
			}
			
			}
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mUREAL_8(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = UREAL_8;
		int _saveIndex;
		
		mUINTEGER_8(false);
		{
		if ((LA(1)=='/')) {
			match('/');
			mUINTEGER_8(false);
		}
		else {
		}
		
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mREAL_8(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = REAL_8;
		int _saveIndex;
		
		mSIGN(false);
		mUREAL_8(false);
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mCOMPLEX_10B(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = COMPLEX_10B;
		int _saveIndex;
		
		boolean synPredMatched258 = false;
		if (((_tokenSet_9.member(LA(1))) && (_tokenSet_13.member(LA(2))) && (true))) {
			int _m258 = mark();
			synPredMatched258 = true;
			inputState.guessing++;
			try {
				{
				{
				switch ( LA(1)) {
				case '.':  case '0':  case '1':  case '2':
				case '3':  case '4':  case '5':  case '6':
				case '7':  case '8':  case '9':
				{
					mUREAL_10(false);
					break;
				}
				case '+':  case '-':
				{
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
				{
				switch ( LA(1)) {
				case '+':
				{
					match('+');
					break;
				}
				case '-':
				{
					match('-');
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
				}
			}
			catch (RecognitionException pe) {
				synPredMatched258 = false;
			}
			rewind(_m258);
			inputState.guessing--;
		}
		if ( synPredMatched258 ) {
			{
			switch ( LA(1)) {
			case '.':  case '0':  case '1':  case '2':
			case '3':  case '4':  case '5':  case '6':
			case '7':  case '8':  case '9':
			{
				mUREAL_10(false);
				break;
			}
			case '+':  case '-':
			{
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			{
			switch ( LA(1)) {
			case '+':
			{
				match('+');
				break;
			}
			case '-':
			{
				match('-');
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			{
			switch ( LA(1)) {
			case '.':  case '0':  case '1':  case '2':
			case '3':  case '4':  case '5':  case '6':
			case '7':  case '8':  case '9':
			{
				mUREAL_10(false);
				break;
			}
			case 'i':
			{
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			match('i');
		}
		else if ((_tokenSet_14.member(LA(1))) && (true) && (true)) {
			mUREAL_10(false);
			{
			if ((LA(1)=='@')) {
				match('@');
				mREAL_10(false);
			}
			else {
			}
			
			}
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mUREAL_10(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = UREAL_10;
		int _saveIndex;
		
		boolean synPredMatched290 = false;
		if (((_tokenSet_14.member(LA(1))) && (_tokenSet_15.member(LA(2))) && (true))) {
			int _m290 = mark();
			synPredMatched290 = true;
			inputState.guessing++;
			try {
				{
				switch ( LA(1)) {
				case '.':
				{
					match('.');
					mDIGIT_10(false);
					break;
				}
				case '0':  case '1':  case '2':  case '3':
				case '4':  case '5':  case '6':  case '7':
				case '8':  case '9':
				{
					{
					{
					int _cnt288=0;
					_loop288:
					do {
						if (((LA(1) >= '0' && LA(1) <= '9'))) {
							mDIGIT_10(false);
						}
						else {
							if ( _cnt288>=1 ) { break _loop288; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
						}
						
						_cnt288++;
					} while (true);
					}
					{
					switch ( LA(1)) {
					case '.':
					{
						match('.');
						break;
					}
					case '#':
					{
						match('#');
						break;
					}
					default:
					{
						throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
					}
					}
					}
					}
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
			}
			catch (RecognitionException pe) {
				synPredMatched290 = false;
			}
			rewind(_m290);
			inputState.guessing--;
		}
		if ( synPredMatched290 ) {
			mDECIMAL_10(false);
		}
		else if (((LA(1) >= '0' && LA(1) <= '9')) && (true) && (true)) {
			mUINTEGER_10(false);
			{
			if ((LA(1)=='/')) {
				match('/');
				mUINTEGER_10(false);
			}
			else {
			}
			
			}
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mREAL_10(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = REAL_10;
		int _saveIndex;
		
		mSIGN(false);
		mUREAL_10(false);
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mCOMPLEX_16B(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = COMPLEX_16B;
		int _saveIndex;
		
		boolean synPredMatched271 = false;
		if (((_tokenSet_10.member(LA(1))) && (_tokenSet_16.member(LA(2))) && (true))) {
			int _m271 = mark();
			synPredMatched271 = true;
			inputState.guessing++;
			try {
				{
				{
				switch ( LA(1)) {
				case '0':  case '1':  case '2':  case '3':
				case '4':  case '5':  case '6':  case '7':
				case '8':  case '9':  case 'a':  case 'b':
				case 'c':  case 'd':  case 'e':  case 'f':
				{
					mUREAL_16(false);
					break;
				}
				case '+':  case '-':
				{
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
				{
				switch ( LA(1)) {
				case '+':
				{
					match('+');
					break;
				}
				case '-':
				{
					match('-');
					break;
				}
				default:
				{
					throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
				}
				}
				}
				}
			}
			catch (RecognitionException pe) {
				synPredMatched271 = false;
			}
			rewind(_m271);
			inputState.guessing--;
		}
		if ( synPredMatched271 ) {
			{
			switch ( LA(1)) {
			case '0':  case '1':  case '2':  case '3':
			case '4':  case '5':  case '6':  case '7':
			case '8':  case '9':  case 'a':  case 'b':
			case 'c':  case 'd':  case 'e':  case 'f':
			{
				mUREAL_16(false);
				break;
			}
			case '+':  case '-':
			{
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			{
			switch ( LA(1)) {
			case '+':
			{
				match('+');
				break;
			}
			case '-':
			{
				match('-');
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			{
			switch ( LA(1)) {
			case '0':  case '1':  case '2':  case '3':
			case '4':  case '5':  case '6':  case '7':
			case '8':  case '9':  case 'a':  case 'b':
			case 'c':  case 'd':  case 'e':  case 'f':
			{
				mUREAL_16(false);
				break;
			}
			case 'i':
			{
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			match('i');
		}
		else if ((_tokenSet_17.member(LA(1))) && (true) && (true)) {
			mUREAL_16(false);
			{
			if ((LA(1)=='@')) {
				match('@');
				mREAL_16(false);
			}
			else {
			}
			
			}
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mUREAL_16(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = UREAL_16;
		int _saveIndex;
		
		mUINTEGER_16(false);
		{
		if ((LA(1)=='/')) {
			match('/');
			mUINTEGER_16(false);
		}
		else {
		}
		
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mREAL_16(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = REAL_16;
		int _saveIndex;
		
		mSIGN(false);
		mUREAL_16(false);
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mSIGN(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = SIGN;
		int _saveIndex;
		
		{
		switch ( LA(1)) {
		case '+':  case '-':
		{
			{
			switch ( LA(1)) {
			case '+':
			{
				match('+');
				break;
			}
			case '-':
			{
				match('-');
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			break;
		}
		case '.':  case '0':  case '1':  case '2':
		case '3':  case '4':  case '5':  case '6':
		case '7':  case '8':  case '9':  case 'a':
		case 'b':  case 'c':  case 'd':  case 'e':
		case 'f':
		{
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
	
	protected final void mUINTEGER_2(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = UINTEGER_2;
		int _saveIndex;
		
		{
		int _cnt309=0;
		_loop309:
		do {
			if ((LA(1)=='0'||LA(1)=='1')) {
				mDIGIT_2(false);
			}
			else {
				if ( _cnt309>=1 ) { break _loop309; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
			}
			
			_cnt309++;
		} while (true);
		}
		{
		_loop311:
		do {
			if ((LA(1)=='#')) {
				match('#');
			}
			else {
				break _loop311;
			}
			
		} while (true);
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mUINTEGER_8(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = UINTEGER_8;
		int _saveIndex;
		
		{
		int _cnt314=0;
		_loop314:
		do {
			if (((LA(1) >= '0' && LA(1) <= '7'))) {
				mDIGIT_8(false);
			}
			else {
				if ( _cnt314>=1 ) { break _loop314; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
			}
			
			_cnt314++;
		} while (true);
		}
		{
		_loop316:
		do {
			if ((LA(1)=='#')) {
				match('#');
			}
			else {
				break _loop316;
			}
			
		} while (true);
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mDIGIT_10(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = DIGIT_10;
		int _saveIndex;
		
		{
		matchRange('0','9');
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mDECIMAL_10(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = DECIMAL_10;
		int _saveIndex;
		
		{
		switch ( LA(1)) {
		case '.':
		{
			match('.');
			mUINTEGER_10(false);
			break;
		}
		case '0':  case '1':  case '2':  case '3':
		case '4':  case '5':  case '6':  case '7':
		case '8':  case '9':
		{
			{
			int _cnt297=0;
			_loop297:
			do {
				if (((LA(1) >= '0' && LA(1) <= '9'))) {
					mDIGIT_10(false);
				}
				else {
					if ( _cnt297>=1 ) { break _loop297; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
				}
				
				_cnt297++;
			} while (true);
			}
			{
			switch ( LA(1)) {
			case '.':
			{
				match('.');
				{
				_loop300:
				do {
					if (((LA(1) >= '0' && LA(1) <= '9'))) {
						mDIGIT_10(false);
					}
					else {
						break _loop300;
					}
					
				} while (true);
				}
				{
				_loop302:
				do {
					if ((LA(1)=='#')) {
						match('#');
					}
					else {
						break _loop302;
					}
					
				} while (true);
				}
				break;
			}
			case '#':
			{
				{
				int _cnt304=0;
				_loop304:
				do {
					if ((LA(1)=='#')) {
						match('#');
					}
					else {
						if ( _cnt304>=1 ) { break _loop304; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
					}
					
					_cnt304++;
				} while (true);
				}
				match('.');
				{
				_loop306:
				do {
					if ((LA(1)=='#')) {
						match('#');
					}
					else {
						break _loop306;
					}
					
				} while (true);
				}
				break;
			}
			default:
			{
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			}
			}
			break;
		}
		default:
		{
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		}
		}
		mSUFFIX(false);
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mUINTEGER_10(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = UINTEGER_10;
		int _saveIndex;
		
		{
		int _cnt319=0;
		_loop319:
		do {
			if (((LA(1) >= '0' && LA(1) <= '9'))) {
				mDIGIT_10(false);
			}
			else {
				if ( _cnt319>=1 ) { break _loop319; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
			}
			
			_cnt319++;
		} while (true);
		}
		{
		_loop321:
		do {
			if ((LA(1)=='#')) {
				match('#');
			}
			else {
				break _loop321;
			}
			
		} while (true);
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mUINTEGER_16(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = UINTEGER_16;
		int _saveIndex;
		
		{
		int _cnt324=0;
		_loop324:
		do {
			if ((_tokenSet_17.member(LA(1)))) {
				mDIGIT_16(false);
			}
			else {
				if ( _cnt324>=1 ) { break _loop324; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
			}
			
			_cnt324++;
		} while (true);
		}
		{
		_loop326:
		do {
			if ((LA(1)=='#')) {
				match('#');
			}
			else {
				break _loop326;
			}
			
		} while (true);
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mSUFFIX(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = SUFFIX;
		int _saveIndex;
		
		{
		if ((_tokenSet_18.member(LA(1)))) {
			mEXPONENT_MARKER(false);
			mSIGN(false);
			{
			int _cnt348=0;
			_loop348:
			do {
				if (((LA(1) >= '0' && LA(1) <= '9'))) {
					mDIGIT(false);
				}
				else {
					if ( _cnt348>=1 ) { break _loop348; } else {throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());}
				}
				
				_cnt348++;
			} while (true);
			}
		}
		else {
		}
		
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mDIGIT_2(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = DIGIT_2;
		int _saveIndex;
		
		{
		switch ( LA(1)) {
		case '0':
		{
			match('0');
			break;
		}
		case '1':
		{
			match('1');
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
	
	protected final void mDIGIT_8(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = DIGIT_8;
		int _saveIndex;
		
		{
		matchRange('0','7');
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mDIGIT_16(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = DIGIT_16;
		int _saveIndex;
		
		switch ( LA(1)) {
		case '0':  case '1':  case '2':  case '3':
		case '4':  case '5':  case '6':  case '7':
		case '8':  case '9':
		{
			mDIGIT_10(false);
			break;
		}
		case 'a':  case 'b':  case 'c':  case 'd':
		case 'e':  case 'f':
		{
			{
			matchRange('a','f');
			}
			break;
		}
		default:
		{
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mRADIX_2(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = RADIX_2;
		int _saveIndex;
		
		match("#b");
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mEXACTNESS(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = EXACTNESS;
		int _saveIndex;
		
		{
		boolean synPredMatched357 = false;
		if (((LA(1)=='#') && (LA(2)=='e'||LA(2)=='i') && (_tokenSet_19.member(LA(3))))) {
			int _m357 = mark();
			synPredMatched357 = true;
			inputState.guessing++;
			try {
				{
				match('#');
				}
			}
			catch (RecognitionException pe) {
				synPredMatched357 = false;
			}
			rewind(_m357);
			inputState.guessing--;
		}
		if ( synPredMatched357 ) {
			{
			if ((LA(1)=='#') && (LA(2)=='i')) {
				match("#i");
			}
			else if ((LA(1)=='#') && (LA(2)=='e')) {
				match("#e");
			}
			else {
				throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
			}
			
			}
		}
		else if ((_tokenSet_19.member(LA(1))) && (true) && (true)) {
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mRADIX_8(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = RADIX_8;
		int _saveIndex;
		
		match("#o");
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mRADIX_10(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = RADIX_10;
		int _saveIndex;
		
		{
		if ((LA(1)=='#') && (LA(2)=='d')) {
			match("#d");
		}
		else if ((_tokenSet_0.member(LA(1))) && (true)) {
		}
		else {
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mRADIX_16(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = RADIX_16;
		int _saveIndex;
		
		match("#x");
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mEXPONENT_MARKER(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = EXPONENT_MARKER;
		int _saveIndex;
		
		{
		switch ( LA(1)) {
		case 'e':
		{
			match('e');
			break;
		}
		case 's':
		{
			match('s');
			break;
		}
		case 'f':
		{
			match('f');
			break;
		}
		case 'd':
		{
			match('d');
			break;
		}
		case 'l':
		{
			match('l');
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
	
	protected final void mDIGIT(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = DIGIT;
		int _saveIndex;
		
		matchRange('0','9');
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mIDENTIFIER(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = IDENTIFIER;
		int _saveIndex;
		
		mINITIAL(false);
		{
		_loop374:
		do {
			if ((_tokenSet_20.member(LA(1)))) {
				mSUBSEQUENT(false);
			}
			else {
				break _loop374;
			}
			
		} while (true);
		}
		_ttype = testLiteralsTable(_ttype);
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mINITIAL(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = INITIAL;
		int _saveIndex;
		
		switch ( LA(1)) {
		case 'a':  case 'b':  case 'c':  case 'd':
		case 'e':  case 'f':  case 'g':  case 'h':
		case 'i':  case 'j':  case 'k':  case 'l':
		case 'm':  case 'n':  case 'o':  case 'p':
		case 'q':  case 'r':  case 's':  case 't':
		case 'u':  case 'v':  case 'w':  case 'x':
		case 'y':  case 'z':
		{
			mLETTER(false);
			break;
		}
		case '!':  case '$':  case '%':  case '&':
		case '*':  case '/':  case ':':  case '<':
		case '=':  case '>':  case '?':  case '^':
		case '_':  case '~':
		{
			mSPECIAL_INITIAL(false);
			break;
		}
		default:
		{
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mSUBSEQUENT(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = SUBSEQUENT;
		int _saveIndex;
		
		switch ( LA(1)) {
		case '!':  case '$':  case '%':  case '&':
		case '*':  case '/':  case ':':  case '<':
		case '=':  case '>':  case '?':  case '^':
		case '_':  case 'a':  case 'b':  case 'c':
		case 'd':  case 'e':  case 'f':  case 'g':
		case 'h':  case 'i':  case 'j':  case 'k':
		case 'l':  case 'm':  case 'n':  case 'o':
		case 'p':  case 'q':  case 'r':  case 's':
		case 't':  case 'u':  case 'v':  case 'w':
		case 'x':  case 'y':  case 'z':  case '~':
		{
			mINITIAL(false);
			break;
		}
		case '0':  case '1':  case '2':  case '3':
		case '4':  case '5':  case '6':  case '7':
		case '8':  case '9':
		{
			mDIGIT(false);
			break;
		}
		case '+':  case '-':  case '.':  case '@':
		{
			mSPECIAL_SUBSEQUENT(false);
			break;
		}
		default:
		{
			throw new NoViableAltForCharException((char)LA(1), getFilename(), getLine());
		}
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mLPAREN(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = LPAREN;
		int _saveIndex;
		
		match('(');
		if ( inputState.guessing==0 ) {
			((InputState)inputState).balance(RPAREN, true);
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mRPAREN(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = RPAREN;
		int _saveIndex;
		
		match(')');
		if ( inputState.guessing==0 ) {
			((InputState)inputState).terminate(LPAREN);
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mVECTOR_START(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = VECTOR_START;
		int _saveIndex;
		
		match("#(");
		if ( inputState.guessing==0 ) {
			((InputState)inputState).balance(RPAREN, true);
		}
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mQUOTE(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = QUOTE;
		int _saveIndex;
		
		match("'");
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mQUASIQUOTE(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = QUASIQUOTE;
		int _saveIndex;
		
		match("`");
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mUNQUOTE(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = UNQUOTE;
		int _saveIndex;
		
		match(",");
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	public final void mUNQUOTE_SPLICING(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = UNQUOTE_SPLICING;
		int _saveIndex;
		
		match("@");
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mLETTER(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = LETTER;
		int _saveIndex;
		
		matchRange('a','z');
		if ( _createToken && _token==null && _ttype!=Token.SKIP ) {
			_token = makeToken(_ttype);
			_token.setText(new String(text.getBuffer(), _begin, text.length()-_begin));
		}
		_returnToken = _token;
	}
	
	protected final void mSPECIAL_INITIAL(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = SPECIAL_INITIAL;
		int _saveIndex;
		
		{
		switch ( LA(1)) {
		case '!':
		{
			match('!');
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
		case ':':
		{
			match(':');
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
		case '>':
		{
			match('>');
			break;
		}
		case '?':
		{
			match('?');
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
		case '~':
		{
			match('~');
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
	
	protected final void mSPECIAL_SUBSEQUENT(boolean _createToken) throws RecognitionException, CharStreamException, TokenStreamException {
		int _ttype; Token _token=null; int _begin=text.length();
		_ttype = SPECIAL_SUBSEQUENT;
		int _saveIndex;
		
		{
		switch ( LA(1)) {
		case '.':
		{
			match('.');
			break;
		}
		case '+':
		{
			match('+');
			break;
		}
		case '-':
		{
			match('-');
			break;
		}
		case '@':
		{
			match('@');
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
	
	
	private static final long _tokenSet_0_data_[] = { 288063284744028160L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_0 = new BitSet(_tokenSet_0_data_);
	private static final long _tokenSet_1_data_[] = { -4294968328L, -1L, -1L, -1L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_1 = new BitSet(_tokenSet_1_data_);
	private static final long _tokenSet_2_data_[] = { -17179869192L, -1L, -1L, -1L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_2 = new BitSet(_tokenSet_2_data_);
	private static final long _tokenSet_3_data_[] = { -17179869192L, -268435457L, -1L, -1L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_3 = new BitSet(_tokenSet_3_data_);
	private static final long _tokenSet_4_data_[] = { 888439754981376L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_4 = new BitSet(_tokenSet_4_data_);
	private static final long _tokenSet_5_data_[] = { 71820133886066688L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_5 = new BitSet(_tokenSet_5_data_);
	private static final long _tokenSet_6_data_[] = { 287992915999850496L, 541165879296L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_6 = new BitSet(_tokenSet_6_data_);
	private static final long _tokenSet_7_data_[] = { 888405395243008L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_7 = new BitSet(_tokenSet_7_data_);
	private static final long _tokenSet_8_data_[] = { 71820099526328320L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_8 = new BitSet(_tokenSet_8_data_);
	private static final long _tokenSet_9_data_[] = { 288063250384289792L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_9 = new BitSet(_tokenSet_9_data_);
	private static final long _tokenSet_10_data_[] = { 287992881640112128L, 541165879296L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_10 = new BitSet(_tokenSet_10_data_);
	private static final long _tokenSet_11_data_[] = { 1029177243336704L, 2199023255552L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_11 = new BitSet(_tokenSet_11_data_);
	private static final long _tokenSet_12_data_[] = { 71960871374422016L, 2199023255552L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_12 = new BitSet(_tokenSet_12_data_);
	private static final long _tokenSet_13_data_[] = { 288204022232383488L, 2199023255552L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_13 = new BitSet(_tokenSet_13_data_);
	private static final long _tokenSet_14_data_[] = { 288019269919178752L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_14 = new BitSet(_tokenSet_14_data_);
	private static final long _tokenSet_15_data_[] = { 288019304278917120L, 0L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_15 = new BitSet(_tokenSet_15_data_);
	private static final long _tokenSet_16_data_[] = { 288133653488205824L, 2740189134848L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_16 = new BitSet(_tokenSet_16_data_);
	private static final long _tokenSet_17_data_[] = { 287948901175001088L, 541165879296L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_17 = new BitSet(_tokenSet_17_data_);
	private static final long _tokenSet_18_data_[] = { 0L, 2269873036066816L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_18 = new BitSet(_tokenSet_18_data_);
	private static final long _tokenSet_19_data_[] = { 288063284744028160L, 541165879296L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_19 = new BitSet(_tokenSet_19_data_);
	private static final long _tokenSet_20_data_[] = { -576482252909707264L, 5188146765362102273L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_20 = new BitSet(_tokenSet_20_data_);
	
	}
