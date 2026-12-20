// $ANTLR 2.7.1: "c.g" -> "CParser.java"$

  /************************************************************************
   *									                                  *
   * This file is part of James J. Hunt's Doctoral Thesis.		          *
   *									                                  *
   * Any usage without the permission of the author is prohibitted.	      *
   *									                                  *
   * Copyright 1997--2009 by James J. Hunt				                  *
   * Neue Straße 33, D-76297 Stutensee, Germany    			              *
   *									                                  *
   ************************************************************************/
  
  /*
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/c/c.g.rca $
   * $Revision: 1.12 $
   * $Aliases: Release_5.0_beta_1 $
   * $Author: jjh $
   * $Date: Wed Jul 26 14:46:05 2006 $
   * $State: Stable $
   */
  
  package de.allerton.analysis.parser.c;
  
  import de.allerton.analysis.parser.InputState;
  import de.allerton.analysis.parser.TokenASTFactory;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.PushbackLexer;
  import java.io.InputStream;
  import java.io.InputStreamReader;
  import java.io.FileInputStream;
  import java.io.IOException;

import antlr.TokenBuffer;
import antlr.TokenStreamException;
import antlr.TokenStreamIOException;
import antlr.ANTLRException;
import antlr.LLkParser;
import antlr.Token;
import antlr.TokenStream;
import antlr.RecognitionException;
import antlr.NoViableAltException;
import antlr.MismatchedTokenException;
import antlr.SemanticException;
import antlr.ParserSharedInputState;
import antlr.collections.impl.BitSet;
import antlr.collections.AST;
import antlr.ASTPair;
import antlr.collections.impl.ASTArray;

  import antlr.CharBuffer;
  import antlr.collections.AST;
  
  /**
   * This is the main class for parsing C code.
   * @author James J. Hunt (jjh@ira.uka.de), Guido Malpohl (malpohl@gmx.de)
   *
   * Since C programmers alway use the C preprocessor, several special cases
   * have to be considered:
   *
   * 1. #include	(handle like import in Java)
   * 2. #if ... #elif ... #else ... #endif
   * 3. #define	(save tokens and feed back to parser later)
   */

public class CParser extends antlr.LLkParser
       implements CTokenTypes
 {

  Scope _scope = new Scope();
  SymbolTable _symbols;

  /**
   * This routine parses an input stream and returns the created AST.
   */
  public static TokenAST makeAST(InputStream s, SymbolTable sym)
  throws IOException, antlr.TokenStreamException, antlr.RecognitionException
  {
    InputState inputState = new InputState(s);
    CLexer lexer = new CLexer(inputState);
    lexer.setTokenObjectClass("de.allerton.analysis.parser.TokenAST");
	
    // Create a parser that reads from the scanner
    CParser parser = new CParser(lexer);
    lexer.setParser(parser);
    parser.setASTFactory(new de.allerton.analysis.parser.TokenASTFactory());
    parser.setASTNodeType("de.allerton.analysis.parser.TokenAST");    
    //parser.setSymbolTable(sym);
    // start parsing at the compilationUnit rule
    parser.compilationUnit();
	
    return (TokenAST)parser.getAST();
  }

  /**
   * The main routine is just for testing.
   */
  /*
  public static void main(String[] args) throws Exception
  {
    try
      {
	InputStream in = new FileInputStream(args[0]);
	CParser parser = new CParser(in);
	AST ast = parser.makeAST();
	DumpASTVisitor visitor = new DumpASTVisitor(System.err);
	visitor.visit(ast);
      }
    catch(Exception e)
      {
	System.err.println("exception: " + e);
	throw e;   // so we can get stack trace
      }      
  }
  */

  protected void enterNamedScope(AST ast)
  {
    _scope = _scope.getNewNamedScope(ast);
    _symbols.defineSymbol(_scope.toString(), SymbolTable.GLOBAL_VISIBILITY);
  }

  protected void leaveScope() { _scope = _scope.getOldScope(); }

  protected void defineSymbol(AST ast)
  {
    _symbols.defineSymbol(_scope.getFullName(ast),
	  SymbolTable.GLOBAL_VISIBILITY);
  }

protected CParser(TokenBuffer tokenBuf, int k) {
  super(tokenBuf,k);
  tokenNames = _tokenNames;
}

public CParser(TokenBuffer tokenBuf) {
  this(tokenBuf,2);
}

protected CParser(TokenStream lexer, int k) {
  super(lexer,k);
  tokenNames = _tokenNames;
}

public CParser(TokenStream lexer) {
  this(lexer,2);
}

public CParser(ParserSharedInputState state) {
  super(state,2);
  tokenNames = _tokenNames;
}

	public final void compilationUnit() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST compilationUnit_AST = null;
		
		try {      // for error handling
			{
			_loop3:
			do {
				if (((LA(1) >= LITERAL_void && LA(1) <= LITERAL_volatile))) {
					definition();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop3;
				}
				
			} while (true);
			}
			TokenAST tmp1_AST = null;
			if (inputState.guessing==0) {
				tmp1_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp1_AST);
			}
			match(Token.EOF_TYPE);
			if ( inputState.guessing==0 ) {
				compilationUnit_AST = (TokenAST)currentAST.root;
				
					  compilationUnit_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_FILE,"compilationUnit")).add(compilationUnit_AST));
					  antlr.ASTVisitor visitor = new antlr.DumpASTVisitor();
					  visitor.visit(compilationUnit_AST);
					
				currentAST.root = compilationUnit_AST;
				currentAST.child = compilationUnit_AST!=null &&compilationUnit_AST.getFirstChild()!=null ?
					compilationUnit_AST.getFirstChild() : compilationUnit_AST;
				currentAST.advanceChildToEnd();
			}
			compilationUnit_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_0);
			} else {
			  throw ex;
			}
		}
		returnAST = compilationUnit_AST;
	}
	
	public final void definition() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST definition_AST = null;
		
		try {      // for error handling
			modifiers();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			typeSpec();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			if ((LA(1)==IDENT) && (LA(2)==LPAREN)) {
				procedureHead();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				switch ( LA(1)) {
				case LCURLY:
				{
					compoundStatement();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case SEMI:
				{
					TokenAST tmp2_AST = null;
					if (inputState.guessing==0) {
						tmp2_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp2_AST);
					}
					match(SEMI);
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
			}
			else if ((LA(1)==IDENT) && (_tokenSet_1.member(LA(2)))) {
				variableDefinitions();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp3_AST = null;
				if (inputState.guessing==0) {
					tmp3_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp3_AST);
				}
				match(SEMI);
			}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			
			}
			if ( inputState.guessing==0 ) {
				leaveScope();
			}
			}
			if ( inputState.guessing==0 ) {
				definition_AST = (TokenAST)currentAST.root;
				definition_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_STATEMENT,"Definition")).add(definition_AST));
				currentAST.root = definition_AST;
				currentAST.child = definition_AST!=null &&definition_AST.getFirstChild()!=null ?
					definition_AST.getFirstChild() : definition_AST;
				currentAST.advanceChildToEnd();
			}
			definition_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_2);
			} else {
			  throw ex;
			}
		}
		returnAST = definition_AST;
	}
	
	public final void declaration() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST declaration_AST = null;
		
		try {      // for error handling
			modifiers();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			typeSpec();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			variableDefinitions();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				declaration_AST = (TokenAST)currentAST.root;
				declaration_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_VARIABLE,"declaration")).add(declaration_AST));
				currentAST.root = declaration_AST;
				currentAST.child = declaration_AST!=null &&declaration_AST.getFirstChild()!=null ?
					declaration_AST.getFirstChild() : declaration_AST;
				currentAST.advanceChildToEnd();
			}
			declaration_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_3);
			} else {
			  throw ex;
			}
		}
		returnAST = declaration_AST;
	}
	
	public final void modifiers() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST modifiers_AST = null;
		
		try {      // for error handling
			{
			_loop7:
			do {
				if (((LA(1) >= LITERAL_static && LA(1) <= LITERAL_volatile))) {
					modifier();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop7;
				}
				
			} while (true);
			}
			if ( inputState.guessing==0 ) {
				modifiers_AST = (TokenAST)currentAST.root;
				modifiers_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_QUALIFIERS,"modifiers")).add(modifiers_AST));
				currentAST.root = modifiers_AST;
				currentAST.child = modifiers_AST!=null &&modifiers_AST.getFirstChild()!=null ?
					modifiers_AST.getFirstChild() : modifiers_AST;
				currentAST.advanceChildToEnd();
			}
			modifiers_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_4);
			} else {
			  throw ex;
			}
		}
		returnAST = modifiers_AST;
	}
	
	public final void typeSpec() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST typeSpec_AST = null;
		
		try {      // for error handling
			boolean synPredMatched18 = false;
			if (((_tokenSet_5.member(LA(1))) && (_tokenSet_6.member(LA(2))))) {
				int _m18 = mark();
				synPredMatched18 = true;
				inputState.guessing++;
				try {
					{
					switch ( LA(1)) {
					case LITERAL_void:
					{
						match(LITERAL_void);
						break;
					}
					case LITERAL_signed:
					{
						match(LITERAL_signed);
						break;
					}
					case LITERAL_unsigned:
					{
						match(LITERAL_unsigned);
						break;
					}
					case LITERAL_char:
					{
						match(LITERAL_char);
						break;
					}
					case LITERAL_short:
					{
						match(LITERAL_short);
						break;
					}
					case LITERAL_int:
					{
						match(LITERAL_int);
						break;
					}
					case LITERAL_float:
					{
						match(LITERAL_float);
						break;
					}
					case LITERAL_long:
					{
						match(LITERAL_long);
						break;
					}
					case LITERAL_double:
					{
						match(LITERAL_double);
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
				}
				catch (RecognitionException pe) {
					synPredMatched18 = false;
				}
				rewind(_m18);
				inputState.guessing--;
			}
			if ( synPredMatched18 ) {
				builtInType();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				typeSpec_AST = (TokenAST)currentAST.root;
			}
			else if ((LA(1)==IDENT) && (_tokenSet_7.member(LA(2)))) {
				TokenAST tmp4_AST = null;
				if (inputState.guessing==0) {
					tmp4_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp4_AST);
				}
				match(IDENT);
				if ( inputState.guessing==0 ) {
					typeSpec_AST = (TokenAST)currentAST.root;
					typeSpec_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_TYPE,"typeSpec")).add(typeSpec_AST));
					currentAST.root = typeSpec_AST;
					currentAST.child = typeSpec_AST!=null &&typeSpec_AST.getFirstChild()!=null ?
						typeSpec_AST.getFirstChild() : typeSpec_AST;
					currentAST.advanceChildToEnd();
				}
				typeSpec_AST = (TokenAST)currentAST.root;
			}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_7);
			} else {
			  throw ex;
			}
		}
		returnAST = typeSpec_AST;
	}
	
	public final void variableDefinitions() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST variableDefinitions_AST = null;
		
		try {      // for error handling
			variableDeclarator();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop26:
			do {
				if ((LA(1)==COMMA)) {
					TokenAST tmp5_AST = null;
					if (inputState.guessing==0) {
						tmp5_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp5_AST);
					}
					match(COMMA);
					variableDeclarator();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop26;
				}
				
			} while (true);
			}
			variableDefinitions_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_3);
			} else {
			  throw ex;
			}
		}
		returnAST = variableDefinitions_AST;
	}
	
	public final void modifier() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST modifier_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LITERAL_static:
			{
				TokenAST tmp6_AST = null;
				if (inputState.guessing==0) {
					tmp6_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp6_AST);
				}
				match(LITERAL_static);
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_inline:
			{
				TokenAST tmp7_AST = null;
				if (inputState.guessing==0) {
					tmp7_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp7_AST);
				}
				match(LITERAL_inline);
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_const:
			{
				TokenAST tmp8_AST = null;
				if (inputState.guessing==0) {
					tmp8_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp8_AST);
				}
				match(LITERAL_const);
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_volatile:
			{
				TokenAST tmp9_AST = null;
				if (inputState.guessing==0) {
					tmp9_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp9_AST);
				}
				match(LITERAL_volatile);
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_8);
			} else {
			  throw ex;
			}
		}
		returnAST = modifier_AST;
	}
	
	public final void builtInType() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST builtInType_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LITERAL_void:
			{
				TokenAST tmp10_AST = null;
				if (inputState.guessing==0) {
					tmp10_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp10_AST);
				}
				match(LITERAL_void);
				builtInType_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_float:
			{
				TokenAST tmp11_AST = null;
				if (inputState.guessing==0) {
					tmp11_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp11_AST);
				}
				match(LITERAL_float);
				builtInType_AST = (TokenAST)currentAST.root;
				break;
			}
			default:
				boolean synPredMatched10 = false;
				if (((LA(1)==LITERAL_long||LA(1)==LITERAL_double) && (_tokenSet_9.member(LA(2))))) {
					int _m10 = mark();
					synPredMatched10 = true;
					inputState.guessing++;
					try {
						{
						if ((LA(1)==LITERAL_long) && (true)) {
							match(LITERAL_long);
						}
						else if ((LA(1)==LITERAL_long) && (LA(2)==LITERAL_double)) {
							match(LITERAL_long);
							match(LITERAL_double);
						}
						else {
							throw new NoViableAltException(LT(1), getFilename());
						}
						
						}
					}
					catch (RecognitionException pe) {
						synPredMatched10 = false;
					}
					rewind(_m10);
					inputState.guessing--;
				}
				if ( synPredMatched10 ) {
					{
					switch ( LA(1)) {
					case LITERAL_long:
					{
						TokenAST tmp12_AST = null;
						if (inputState.guessing==0) {
							tmp12_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp12_AST);
						}
						match(LITERAL_long);
						break;
					}
					case LITERAL_double:
					{
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					TokenAST tmp13_AST = null;
					if (inputState.guessing==0) {
						tmp13_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp13_AST);
					}
					match(LITERAL_double);
					builtInType_AST = (TokenAST)currentAST.root;
				}
				else if ((_tokenSet_10.member(LA(1))) && (_tokenSet_11.member(LA(2)))) {
					{
					switch ( LA(1)) {
					case LITERAL_signed:
					{
						TokenAST tmp14_AST = null;
						if (inputState.guessing==0) {
							tmp14_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp14_AST);
						}
						match(LITERAL_signed);
						break;
					}
					case LITERAL_unsigned:
					{
						TokenAST tmp15_AST = null;
						if (inputState.guessing==0) {
							tmp15_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp15_AST);
						}
						match(LITERAL_unsigned);
						break;
					}
					case LITERAL_long:
					case LITERAL_char:
					case LITERAL_short:
					case LITERAL_int:
					case IDENT:
					case SEMI:
					case COMMA:
					case LBRACK:
					case RBRACK:
					case ASSIGN:
					case RCURLY:
					case LPAREN:
					case RPAREN:
					case COLON:
					case PLUS_ASSIGN:
					case MINUS_ASSIGN:
					case STAR_ASSIGN:
					case DIV_ASSIGN:
					case MOD_ASSIGN:
					case SR_ASSIGN:
					case BSR_ASSIGN:
					case SL_ASSIGN:
					case BAND_ASSIGN:
					case BXOR_ASSIGN:
					case BOR_ASSIGN:
					case QUESTION:
					case LOR:
					case LAND:
					case BOR:
					case BXOR:
					case BAND:
					case NOT_EQUAL:
					case EQUAL:
					case LT:
					case GT:
					case LE:
					case GE:
					case SL:
					case SR:
					case BSR:
					case PLUS:
					case MINUS:
					case STAR:
					case DIV:
					case MOD:
					case DOT:
					{
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					{
					switch ( LA(1)) {
					case LITERAL_char:
					{
						TokenAST tmp16_AST = null;
						if (inputState.guessing==0) {
							tmp16_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp16_AST);
						}
						match(LITERAL_char);
						break;
					}
					case LITERAL_long:
					case LITERAL_short:
					case LITERAL_int:
					case IDENT:
					case SEMI:
					case COMMA:
					case LBRACK:
					case RBRACK:
					case ASSIGN:
					case RCURLY:
					case LPAREN:
					case RPAREN:
					case COLON:
					case PLUS_ASSIGN:
					case MINUS_ASSIGN:
					case STAR_ASSIGN:
					case DIV_ASSIGN:
					case MOD_ASSIGN:
					case SR_ASSIGN:
					case BSR_ASSIGN:
					case SL_ASSIGN:
					case BAND_ASSIGN:
					case BXOR_ASSIGN:
					case BOR_ASSIGN:
					case QUESTION:
					case LOR:
					case LAND:
					case BOR:
					case BXOR:
					case BAND:
					case NOT_EQUAL:
					case EQUAL:
					case LT:
					case GT:
					case LE:
					case GE:
					case SL:
					case SR:
					case BSR:
					case PLUS:
					case MINUS:
					case STAR:
					case DIV:
					case MOD:
					case DOT:
					{
						{
						switch ( LA(1)) {
						case LITERAL_short:
						{
							TokenAST tmp17_AST = null;
							if (inputState.guessing==0) {
								tmp17_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp17_AST);
							}
							match(LITERAL_short);
							break;
						}
						case LITERAL_long:
						{
							TokenAST tmp18_AST = null;
							if (inputState.guessing==0) {
								tmp18_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp18_AST);
							}
							match(LITERAL_long);
							break;
						}
						case LITERAL_int:
						case IDENT:
						case SEMI:
						case COMMA:
						case LBRACK:
						case RBRACK:
						case ASSIGN:
						case RCURLY:
						case LPAREN:
						case RPAREN:
						case COLON:
						case PLUS_ASSIGN:
						case MINUS_ASSIGN:
						case STAR_ASSIGN:
						case DIV_ASSIGN:
						case MOD_ASSIGN:
						case SR_ASSIGN:
						case BSR_ASSIGN:
						case SL_ASSIGN:
						case BAND_ASSIGN:
						case BXOR_ASSIGN:
						case BOR_ASSIGN:
						case QUESTION:
						case LOR:
						case LAND:
						case BOR:
						case BXOR:
						case BAND:
						case NOT_EQUAL:
						case EQUAL:
						case LT:
						case GT:
						case LE:
						case GE:
						case SL:
						case SR:
						case BSR:
						case PLUS:
						case MINUS:
						case STAR:
						case DIV:
						case MOD:
						case DOT:
						{
							break;
						}
						default:
						{
							throw new NoViableAltException(LT(1), getFilename());
						}
						}
						}
						{
						switch ( LA(1)) {
						case LITERAL_int:
						{
							TokenAST tmp19_AST = null;
							if (inputState.guessing==0) {
								tmp19_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp19_AST);
							}
							match(LITERAL_int);
							break;
						}
						case IDENT:
						case SEMI:
						case COMMA:
						case LBRACK:
						case RBRACK:
						case ASSIGN:
						case RCURLY:
						case LPAREN:
						case RPAREN:
						case COLON:
						case PLUS_ASSIGN:
						case MINUS_ASSIGN:
						case STAR_ASSIGN:
						case DIV_ASSIGN:
						case MOD_ASSIGN:
						case SR_ASSIGN:
						case BSR_ASSIGN:
						case SL_ASSIGN:
						case BAND_ASSIGN:
						case BXOR_ASSIGN:
						case BOR_ASSIGN:
						case QUESTION:
						case LOR:
						case LAND:
						case BOR:
						case BXOR:
						case BAND:
						case NOT_EQUAL:
						case EQUAL:
						case LT:
						case GT:
						case LE:
						case GE:
						case SL:
						case SR:
						case BSR:
						case PLUS:
						case MINUS:
						case STAR:
						case DIV:
						case MOD:
						case DOT:
						{
							break;
						}
						default:
						{
							throw new NoViableAltException(LT(1), getFilename());
						}
						}
						}
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					builtInType_AST = (TokenAST)currentAST.root;
				}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_12);
			} else {
			  throw ex;
			}
		}
		returnAST = builtInType_AST;
	}
	
	public final void procedureHead() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST procedureHead_AST = null;
		TokenAST name_AST = null;
		
		try {      // for error handling
			name();
			if (inputState.guessing==0) {
				name_AST = (TokenAST)returnAST;
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				enterNamedScope(name_AST);
			}
			parameterDeclarationList();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop39:
			do {
				if ((LA(1)==LBRACK)) {
					TokenAST tmp20_AST = null;
					if (inputState.guessing==0) {
						tmp20_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp20_AST);
					}
					match(LBRACK);
					TokenAST tmp21_AST = null;
					if (inputState.guessing==0) {
						tmp21_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp21_AST);
					}
					match(RBRACK);
				}
				else {
					break _loop39;
				}
				
			} while (true);
			}
			procedureHead_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_13);
			} else {
			  throw ex;
			}
		}
		returnAST = procedureHead_AST;
	}
	
	public final void compoundStatement() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST compoundStatement_AST = null;
		
		try {      // for error handling
			TokenAST tmp22_AST = null;
			if (inputState.guessing==0) {
				tmp22_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp22_AST);
			}
			match(LCURLY);
			{
			_loop50:
			do {
				if ((_tokenSet_14.member(LA(1)))) {
					statement();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop50;
				}
				
			} while (true);
			}
			TokenAST tmp23_AST = null;
			if (inputState.guessing==0) {
				tmp23_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp23_AST);
			}
			match(RCURLY);
			if ( inputState.guessing==0 ) {
				compoundStatement_AST = (TokenAST)currentAST.root;
				
					  compoundStatement_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_STATEMENT,"compoundStatement")).add(compoundStatement_AST));
					
				currentAST.root = compoundStatement_AST;
				currentAST.child = compoundStatement_AST!=null &&compoundStatement_AST.getFirstChild()!=null ?
					compoundStatement_AST.getFirstChild() : compoundStatement_AST;
				currentAST.advanceChildToEnd();
			}
			compoundStatement_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_15);
			} else {
			  throw ex;
			}
		}
		returnAST = compoundStatement_AST;
	}
	
	public final void variableDeclarator() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST variableDeclarator_AST = null;
		TokenAST name_AST = null;
		
		try {      // for error handling
			name();
			if (inputState.guessing==0) {
				name_AST = (TokenAST)returnAST;
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				defineSymbol(name_AST);
			}
			{
			_loop29:
			do {
				if ((LA(1)==LBRACK)) {
					TokenAST tmp24_AST = null;
					if (inputState.guessing==0) {
						tmp24_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp24_AST);
					}
					match(LBRACK);
					TokenAST tmp25_AST = null;
					if (inputState.guessing==0) {
						tmp25_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp25_AST);
					}
					match(RBRACK);
				}
				else {
					break _loop29;
				}
				
			} while (true);
			}
			{
			switch ( LA(1)) {
			case ASSIGN:
			{
				TokenAST tmp26_AST = null;
				if (inputState.guessing==0) {
					tmp26_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp26_AST);
				}
				match(ASSIGN);
				initializer();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case SEMI:
			case COMMA:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			variableDeclarator_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_16);
			} else {
			  throw ex;
			}
		}
		returnAST = variableDeclarator_AST;
	}
	
	public final void name() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST name_AST = null;
		
		try {      // for error handling
			TokenAST tmp27_AST = null;
			if (inputState.guessing==0) {
				tmp27_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp27_AST);
			}
			match(IDENT);
			if ( inputState.guessing==0 ) {
				name_AST = (TokenAST)currentAST.root;
				name_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_NAME,"name")).add(name_AST));
				currentAST.root = name_AST;
				currentAST.child = name_AST!=null &&name_AST.getFirstChild()!=null ?
					name_AST.getFirstChild() : name_AST;
				currentAST.advanceChildToEnd();
			}
			name_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_17);
			} else {
			  throw ex;
			}
		}
		returnAST = name_AST;
	}
	
	public final void initializer() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST initializer_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LITERAL_void:
			case LITERAL_long:
			case LITERAL_double:
			case LITERAL_signed:
			case LITERAL_unsigned:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case IDENT:
			case LPAREN:
			case MINUS:
			case INC:
			case DEC:
			case BNOT:
			case LNOT:
			case DOT:
			case LITERAL_null:
			case LITERAL_new:
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			{
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				initializer_AST = (TokenAST)currentAST.root;
				break;
			}
			case LCURLY:
			{
				arrayInitializer();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				initializer_AST = (TokenAST)currentAST.root;
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_18);
			} else {
			  throw ex;
			}
		}
		returnAST = initializer_AST;
	}
	
	public final void arrayInitializer() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST arrayInitializer_AST = null;
		
		try {      // for error handling
			TokenAST tmp28_AST = null;
			if (inputState.guessing==0) {
				tmp28_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp28_AST);
			}
			match(LCURLY);
			{
			switch ( LA(1)) {
			case LITERAL_void:
			case LITERAL_long:
			case LITERAL_double:
			case LITERAL_signed:
			case LITERAL_unsigned:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case IDENT:
			case LCURLY:
			case LPAREN:
			case MINUS:
			case INC:
			case DEC:
			case BNOT:
			case LNOT:
			case DOT:
			case LITERAL_null:
			case LITERAL_new:
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			{
				initializer();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				_loop35:
				do {
					if ((LA(1)==COMMA)) {
						TokenAST tmp29_AST = null;
						if (inputState.guessing==0) {
							tmp29_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp29_AST);
						}
						match(COMMA);
						{
						switch ( LA(1)) {
						case LITERAL_void:
						case LITERAL_long:
						case LITERAL_double:
						case LITERAL_signed:
						case LITERAL_unsigned:
						case LITERAL_char:
						case LITERAL_short:
						case LITERAL_int:
						case LITERAL_float:
						case IDENT:
						case LCURLY:
						case LPAREN:
						case MINUS:
						case INC:
						case DEC:
						case BNOT:
						case LNOT:
						case DOT:
						case LITERAL_null:
						case LITERAL_new:
						case NUM_INT:
						case CHAR_LITERAL:
						case STRING_LITERAL:
						case NUM_FLOAT:
						{
							initializer();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
							break;
						}
						case COMMA:
						case RCURLY:
						{
							break;
						}
						default:
						{
							throw new NoViableAltException(LT(1), getFilename());
						}
						}
						}
					}
					else {
						break _loop35;
					}
					
				} while (true);
				}
				break;
			}
			case RCURLY:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			TokenAST tmp30_AST = null;
			if (inputState.guessing==0) {
				tmp30_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp30_AST);
			}
			match(RCURLY);
			arrayInitializer_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_17);
			} else {
			  throw ex;
			}
		}
		returnAST = arrayInitializer_AST;
	}
	
	public final void expression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST expression_AST = null;
		
		try {      // for error handling
			assignmentExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			expression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_19);
			} else {
			  throw ex;
			}
		}
		returnAST = expression_AST;
	}
	
	public final void parameterDeclarationList() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST parameterDeclarationList_AST = null;
		
		try {      // for error handling
			TokenAST tmp31_AST = null;
			if (inputState.guessing==0) {
				tmp31_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp31_AST);
			}
			match(LPAREN);
			{
			switch ( LA(1)) {
			case LITERAL_void:
			case LITERAL_long:
			case LITERAL_double:
			case LITERAL_signed:
			case LITERAL_unsigned:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case IDENT:
			case LITERAL_final:
			{
				parameterDeclaration();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				_loop43:
				do {
					if ((LA(1)==COMMA)) {
						TokenAST tmp32_AST = null;
						if (inputState.guessing==0) {
							tmp32_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp32_AST);
						}
						match(COMMA);
						parameterDeclaration();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						break _loop43;
					}
					
				} while (true);
				}
				break;
			}
			case RPAREN:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			TokenAST tmp33_AST = null;
			if (inputState.guessing==0) {
				tmp33_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp33_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				parameterDeclarationList_AST = (TokenAST)currentAST.root;
				
					  parameterDeclarationList_AST =
				(TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_DEFINE_ARGUMENTS,"parameterDeclarationList")).add(parameterDeclarationList_AST));
					
				currentAST.root = parameterDeclarationList_AST;
				currentAST.child = parameterDeclarationList_AST!=null &&parameterDeclarationList_AST.getFirstChild()!=null ?
					parameterDeclarationList_AST.getFirstChild() : parameterDeclarationList_AST;
				currentAST.advanceChildToEnd();
			}
			parameterDeclarationList_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_20);
			} else {
			  throw ex;
			}
		}
		returnAST = parameterDeclarationList_AST;
	}
	
	public final void parameterDeclaration() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST parameterDeclaration_AST = null;
		Token  name = null;
		TokenAST name_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case LITERAL_final:
			{
				TokenAST tmp34_AST = null;
				if (inputState.guessing==0) {
					tmp34_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp34_AST);
				}
				match(LITERAL_final);
				break;
			}
			case LITERAL_void:
			case LITERAL_long:
			case LITERAL_double:
			case LITERAL_signed:
			case LITERAL_unsigned:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case IDENT:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			typeSpec();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			name = LT(1);
			if (inputState.guessing==0) {
				name_AST = (TokenAST)astFactory.create(name);
				astFactory.addASTChild(currentAST, name_AST);
			}
			match(IDENT);
			if ( inputState.guessing==0 ) {
				defineSymbol(name_AST);
			}
			{
			_loop47:
			do {
				if ((LA(1)==LBRACK)) {
					TokenAST tmp35_AST = null;
					if (inputState.guessing==0) {
						tmp35_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp35_AST);
					}
					match(LBRACK);
					TokenAST tmp36_AST = null;
					if (inputState.guessing==0) {
						tmp36_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp36_AST);
					}
					match(RBRACK);
				}
				else {
					break _loop47;
				}
				
			} while (true);
			}
			if ( inputState.guessing==0 ) {
				parameterDeclaration_AST = (TokenAST)currentAST.root;
				
					  parameterDeclaration_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_DEFINE_ARGUMENTS,"parameterDeclaration")).add(parameterDeclaration_AST));
					
				currentAST.root = parameterDeclaration_AST;
				currentAST.child = parameterDeclaration_AST!=null &&parameterDeclaration_AST.getFirstChild()!=null ?
					parameterDeclaration_AST.getFirstChild() : parameterDeclaration_AST;
				currentAST.advanceChildToEnd();
			}
			parameterDeclaration_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_21);
			} else {
			  throw ex;
			}
		}
		returnAST = parameterDeclaration_AST;
	}
	
	public final void statement() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST statement_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LCURLY:
			{
				compoundStatement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_if:
			{
				TokenAST tmp37_AST = null;
				if (inputState.guessing==0) {
					tmp37_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp37_AST);
				}
				match(LITERAL_if);
				TokenAST tmp38_AST = null;
				if (inputState.guessing==0) {
					tmp38_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp38_AST);
				}
				match(LPAREN);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp39_AST = null;
				if (inputState.guessing==0) {
					tmp39_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp39_AST);
				}
				match(RPAREN);
				statement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				switch ( LA(1)) {
				case LITERAL_else:
				{
					TokenAST tmp40_AST = null;
					if (inputState.guessing==0) {
						tmp40_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp40_AST);
					}
					match(LITERAL_else);
					statement();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case LITERAL_for:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				TokenAST tmp41_AST = null;
				if (inputState.guessing==0) {
					tmp41_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp41_AST);
				}
				match(LITERAL_for);
				TokenAST tmp42_AST = null;
				if (inputState.guessing==0) {
					tmp42_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp42_AST);
				}
				match(LPAREN);
				{
				switch ( LA(1)) {
				case LITERAL_void:
				case LITERAL_long:
				case LITERAL_double:
				case LITERAL_signed:
				case LITERAL_unsigned:
				case LITERAL_char:
				case LITERAL_short:
				case LITERAL_int:
				case LITERAL_float:
				case IDENT:
				case LITERAL_static:
				case LITERAL_inline:
				case LITERAL_const:
				case LITERAL_volatile:
				case LPAREN:
				case MINUS:
				case INC:
				case DEC:
				case BNOT:
				case LNOT:
				case DOT:
				case LITERAL_null:
				case LITERAL_new:
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				{
					forInit();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case SEMI:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				TokenAST tmp43_AST = null;
				if (inputState.guessing==0) {
					tmp43_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp43_AST);
				}
				match(SEMI);
				{
				switch ( LA(1)) {
				case LITERAL_void:
				case LITERAL_long:
				case LITERAL_double:
				case LITERAL_signed:
				case LITERAL_unsigned:
				case LITERAL_char:
				case LITERAL_short:
				case LITERAL_int:
				case LITERAL_float:
				case IDENT:
				case LPAREN:
				case MINUS:
				case INC:
				case DEC:
				case BNOT:
				case LNOT:
				case DOT:
				case LITERAL_null:
				case LITERAL_new:
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				{
					expression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case SEMI:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				TokenAST tmp44_AST = null;
				if (inputState.guessing==0) {
					tmp44_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp44_AST);
				}
				match(SEMI);
				{
				switch ( LA(1)) {
				case LITERAL_void:
				case LITERAL_long:
				case LITERAL_double:
				case LITERAL_signed:
				case LITERAL_unsigned:
				case LITERAL_char:
				case LITERAL_short:
				case LITERAL_int:
				case LITERAL_float:
				case IDENT:
				case LPAREN:
				case MINUS:
				case INC:
				case DEC:
				case BNOT:
				case LNOT:
				case DOT:
				case LITERAL_null:
				case LITERAL_new:
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				{
					expressionList();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case RPAREN:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				TokenAST tmp45_AST = null;
				if (inputState.guessing==0) {
					tmp45_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp45_AST);
				}
				match(RPAREN);
				statement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_while:
			{
				TokenAST tmp46_AST = null;
				if (inputState.guessing==0) {
					tmp46_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp46_AST);
				}
				match(LITERAL_while);
				TokenAST tmp47_AST = null;
				if (inputState.guessing==0) {
					tmp47_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp47_AST);
				}
				match(LPAREN);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp48_AST = null;
				if (inputState.guessing==0) {
					tmp48_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp48_AST);
				}
				match(RPAREN);
				statement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_do:
			{
				TokenAST tmp49_AST = null;
				if (inputState.guessing==0) {
					tmp49_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp49_AST);
				}
				match(LITERAL_do);
				statement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp50_AST = null;
				if (inputState.guessing==0) {
					tmp50_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp50_AST);
				}
				match(LITERAL_while);
				TokenAST tmp51_AST = null;
				if (inputState.guessing==0) {
					tmp51_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp51_AST);
				}
				match(LPAREN);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp52_AST = null;
				if (inputState.guessing==0) {
					tmp52_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp52_AST);
				}
				match(RPAREN);
				TokenAST tmp53_AST = null;
				if (inputState.guessing==0) {
					tmp53_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp53_AST);
				}
				match(SEMI);
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_break:
			{
				TokenAST tmp54_AST = null;
				if (inputState.guessing==0) {
					tmp54_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp54_AST);
				}
				match(LITERAL_break);
				{
				switch ( LA(1)) {
				case IDENT:
				{
					TokenAST tmp55_AST = null;
					if (inputState.guessing==0) {
						tmp55_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp55_AST);
					}
					match(IDENT);
					break;
				}
				case SEMI:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				TokenAST tmp56_AST = null;
				if (inputState.guessing==0) {
					tmp56_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp56_AST);
				}
				match(SEMI);
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_continue:
			{
				TokenAST tmp57_AST = null;
				if (inputState.guessing==0) {
					tmp57_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp57_AST);
				}
				match(LITERAL_continue);
				{
				switch ( LA(1)) {
				case IDENT:
				{
					TokenAST tmp58_AST = null;
					if (inputState.guessing==0) {
						tmp58_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp58_AST);
					}
					match(IDENT);
					break;
				}
				case SEMI:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				TokenAST tmp59_AST = null;
				if (inputState.guessing==0) {
					tmp59_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp59_AST);
				}
				match(SEMI);
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_return:
			{
				TokenAST tmp60_AST = null;
				if (inputState.guessing==0) {
					tmp60_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp60_AST);
				}
				match(LITERAL_return);
				{
				switch ( LA(1)) {
				case LITERAL_void:
				case LITERAL_long:
				case LITERAL_double:
				case LITERAL_signed:
				case LITERAL_unsigned:
				case LITERAL_char:
				case LITERAL_short:
				case LITERAL_int:
				case LITERAL_float:
				case IDENT:
				case LPAREN:
				case MINUS:
				case INC:
				case DEC:
				case BNOT:
				case LNOT:
				case DOT:
				case LITERAL_null:
				case LITERAL_new:
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				{
					expression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case SEMI:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				TokenAST tmp61_AST = null;
				if (inputState.guessing==0) {
					tmp61_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp61_AST);
				}
				match(SEMI);
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_switch:
			{
				TokenAST tmp62_AST = null;
				if (inputState.guessing==0) {
					tmp62_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp62_AST);
				}
				match(LITERAL_switch);
				TokenAST tmp63_AST = null;
				if (inputState.guessing==0) {
					tmp63_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp63_AST);
				}
				match(LPAREN);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp64_AST = null;
				if (inputState.guessing==0) {
					tmp64_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp64_AST);
				}
				match(RPAREN);
				TokenAST tmp65_AST = null;
				if (inputState.guessing==0) {
					tmp65_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp65_AST);
				}
				match(LCURLY);
				{
				_loop67:
				do {
					if ((LA(1)==LITERAL_case||LA(1)==LITERAL_default)) {
						{
						int _cnt64=0;
						_loop64:
						do {
							if ((LA(1)==LITERAL_case||LA(1)==LITERAL_default) && (_tokenSet_22.member(LA(2)))) {
								{
								switch ( LA(1)) {
								case LITERAL_case:
								{
									TokenAST tmp66_AST = null;
									if (inputState.guessing==0) {
										tmp66_AST = (TokenAST)astFactory.create(LT(1));
										astFactory.addASTChild(currentAST, tmp66_AST);
									}
									match(LITERAL_case);
									expression();
									if (inputState.guessing==0) {
										astFactory.addASTChild(currentAST, returnAST);
									}
									break;
								}
								case LITERAL_default:
								{
									TokenAST tmp67_AST = null;
									if (inputState.guessing==0) {
										tmp67_AST = (TokenAST)astFactory.create(LT(1));
										astFactory.addASTChild(currentAST, tmp67_AST);
									}
									match(LITERAL_default);
									break;
								}
								default:
								{
									throw new NoViableAltException(LT(1), getFilename());
								}
								}
								}
								TokenAST tmp68_AST = null;
								if (inputState.guessing==0) {
									tmp68_AST = (TokenAST)astFactory.create(LT(1));
									astFactory.addASTChild(currentAST, tmp68_AST);
								}
								match(COLON);
							}
							else {
								if ( _cnt64>=1 ) { break _loop64; } else {throw new NoViableAltException(LT(1), getFilename());}
							}
							
							_cnt64++;
						} while (true);
						}
						{
						_loop66:
						do {
							if ((_tokenSet_14.member(LA(1)))) {
								statement();
								if (inputState.guessing==0) {
									astFactory.addASTChild(currentAST, returnAST);
								}
							}
							else {
								break _loop66;
							}
							
						} while (true);
						}
					}
					else {
						break _loop67;
					}
					
				} while (true);
				}
				TokenAST tmp69_AST = null;
				if (inputState.guessing==0) {
					tmp69_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp69_AST);
				}
				match(RCURLY);
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_try:
			{
				tryBlock();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_throw:
			{
				TokenAST tmp70_AST = null;
				if (inputState.guessing==0) {
					tmp70_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp70_AST);
				}
				match(LITERAL_throw);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp71_AST = null;
				if (inputState.guessing==0) {
					tmp71_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp71_AST);
				}
				match(SEMI);
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_synchronized:
			{
				TokenAST tmp72_AST = null;
				if (inputState.guessing==0) {
					tmp72_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp72_AST);
				}
				match(LITERAL_synchronized);
				TokenAST tmp73_AST = null;
				if (inputState.guessing==0) {
					tmp73_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp73_AST);
				}
				match(LPAREN);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp74_AST = null;
				if (inputState.guessing==0) {
					tmp74_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp74_AST);
				}
				match(RPAREN);
				statement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			case SEMI:
			{
				TokenAST tmp75_AST = null;
				if (inputState.guessing==0) {
					tmp75_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp75_AST);
				}
				match(SEMI);
				if ( inputState.guessing==0 ) {
					statement_AST = (TokenAST)currentAST.root;
					statement_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_STATEMENT,"statement")).add(statement_AST));
					currentAST.root = statement_AST;
					currentAST.child = statement_AST!=null &&statement_AST.getFirstChild()!=null ?
						statement_AST.getFirstChild() : statement_AST;
					currentAST.advanceChildToEnd();
				}
				statement_AST = (TokenAST)currentAST.root;
				break;
			}
			default:
				boolean synPredMatched53 = false;
				if ((((LA(1) >= LITERAL_void && LA(1) <= LITERAL_volatile)) && (_tokenSet_23.member(LA(2))))) {
					int _m53 = mark();
					synPredMatched53 = true;
					inputState.guessing++;
					try {
						{
						declaration();
						}
					}
					catch (RecognitionException pe) {
						synPredMatched53 = false;
					}
					rewind(_m53);
					inputState.guessing--;
				}
				if ( synPredMatched53 ) {
					declaration();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp76_AST = null;
					if (inputState.guessing==0) {
						tmp76_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp76_AST);
					}
					match(SEMI);
					statement_AST = (TokenAST)currentAST.root;
				}
				else if ((LA(1)==IDENT) && (LA(2)==COLON)) {
					name();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp77_AST = null;
					if (inputState.guessing==0) {
						tmp77_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp77_AST);
					}
					match(COLON);
					statement();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					statement_AST = (TokenAST)currentAST.root;
				}
				else if ((_tokenSet_24.member(LA(1))) && (_tokenSet_25.member(LA(2)))) {
					expression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp78_AST = null;
					if (inputState.guessing==0) {
						tmp78_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp78_AST);
					}
					match(SEMI);
					statement_AST = (TokenAST)currentAST.root;
				}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_26);
			} else {
			  throw ex;
			}
		}
		returnAST = statement_AST;
	}
	
	public final void forInit() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST forInit_AST = null;
		
		try {      // for error handling
			boolean synPredMatched70 = false;
			if ((((LA(1) >= LITERAL_void && LA(1) <= LITERAL_volatile)) && (_tokenSet_23.member(LA(2))))) {
				int _m70 = mark();
				synPredMatched70 = true;
				inputState.guessing++;
				try {
					{
					declaration();
					}
				}
				catch (RecognitionException pe) {
					synPredMatched70 = false;
				}
				rewind(_m70);
				inputState.guessing--;
			}
			if ( synPredMatched70 ) {
				declaration();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				forInit_AST = (TokenAST)currentAST.root;
			}
			else if ((_tokenSet_24.member(LA(1))) && (_tokenSet_27.member(LA(2)))) {
				expressionList();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				forInit_AST = (TokenAST)currentAST.root;
			}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_3);
			} else {
			  throw ex;
			}
		}
		returnAST = forInit_AST;
	}
	
	public final void expressionList() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST expressionList_AST = null;
		
		try {      // for error handling
			expression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop79:
			do {
				if ((LA(1)==COMMA)) {
					TokenAST tmp79_AST = null;
					if (inputState.guessing==0) {
						tmp79_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp79_AST);
					}
					match(COMMA);
					expression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop79;
				}
				
			} while (true);
			}
			expressionList_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_28);
			} else {
			  throw ex;
			}
		}
		returnAST = expressionList_AST;
	}
	
	public final void tryBlock() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST tryBlock_AST = null;
		
		try {      // for error handling
			TokenAST tmp80_AST = null;
			if (inputState.guessing==0) {
				tmp80_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp80_AST);
			}
			match(LITERAL_try);
			compoundStatement();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop73:
			do {
				if ((LA(1)==LITERAL_catch)) {
					handler();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop73;
				}
				
			} while (true);
			}
			{
			switch ( LA(1)) {
			case LITERAL_finally:
			{
				TokenAST tmp81_AST = null;
				if (inputState.guessing==0) {
					tmp81_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp81_AST);
				}
				match(LITERAL_finally);
				compoundStatement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LITERAL_void:
			case LITERAL_long:
			case LITERAL_double:
			case LITERAL_signed:
			case LITERAL_unsigned:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case IDENT:
			case LITERAL_static:
			case LITERAL_inline:
			case LITERAL_const:
			case LITERAL_volatile:
			case SEMI:
			case LCURLY:
			case RCURLY:
			case LPAREN:
			case LITERAL_if:
			case LITERAL_else:
			case LITERAL_for:
			case LITERAL_while:
			case LITERAL_do:
			case LITERAL_break:
			case LITERAL_continue:
			case LITERAL_return:
			case LITERAL_switch:
			case LITERAL_case:
			case LITERAL_default:
			case LITERAL_throw:
			case LITERAL_synchronized:
			case LITERAL_try:
			case MINUS:
			case INC:
			case DEC:
			case BNOT:
			case LNOT:
			case DOT:
			case LITERAL_null:
			case LITERAL_new:
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			tryBlock_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_26);
			} else {
			  throw ex;
			}
		}
		returnAST = tryBlock_AST;
	}
	
	public final void handler() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST handler_AST = null;
		
		try {      // for error handling
			TokenAST tmp82_AST = null;
			if (inputState.guessing==0) {
				tmp82_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp82_AST);
			}
			match(LITERAL_catch);
			TokenAST tmp83_AST = null;
			if (inputState.guessing==0) {
				tmp83_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp83_AST);
			}
			match(LPAREN);
			parameterDeclaration();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			TokenAST tmp84_AST = null;
			if (inputState.guessing==0) {
				tmp84_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp84_AST);
			}
			match(RPAREN);
			compoundStatement();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			handler_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_29);
			} else {
			  throw ex;
			}
		}
		returnAST = handler_AST;
	}
	
	public final void assignmentExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST assignmentExpression_AST = null;
		
		try {      // for error handling
			conditionalExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			switch ( LA(1)) {
			case ASSIGN:
			case PLUS_ASSIGN:
			case MINUS_ASSIGN:
			case STAR_ASSIGN:
			case DIV_ASSIGN:
			case MOD_ASSIGN:
			case SR_ASSIGN:
			case BSR_ASSIGN:
			case SL_ASSIGN:
			case BAND_ASSIGN:
			case BXOR_ASSIGN:
			case BOR_ASSIGN:
			{
				{
				switch ( LA(1)) {
				case ASSIGN:
				{
					TokenAST tmp85_AST = null;
					if (inputState.guessing==0) {
						tmp85_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp85_AST);
					}
					match(ASSIGN);
					break;
				}
				case PLUS_ASSIGN:
				{
					TokenAST tmp86_AST = null;
					if (inputState.guessing==0) {
						tmp86_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp86_AST);
					}
					match(PLUS_ASSIGN);
					break;
				}
				case MINUS_ASSIGN:
				{
					TokenAST tmp87_AST = null;
					if (inputState.guessing==0) {
						tmp87_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp87_AST);
					}
					match(MINUS_ASSIGN);
					break;
				}
				case STAR_ASSIGN:
				{
					TokenAST tmp88_AST = null;
					if (inputState.guessing==0) {
						tmp88_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp88_AST);
					}
					match(STAR_ASSIGN);
					break;
				}
				case DIV_ASSIGN:
				{
					TokenAST tmp89_AST = null;
					if (inputState.guessing==0) {
						tmp89_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp89_AST);
					}
					match(DIV_ASSIGN);
					break;
				}
				case MOD_ASSIGN:
				{
					TokenAST tmp90_AST = null;
					if (inputState.guessing==0) {
						tmp90_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp90_AST);
					}
					match(MOD_ASSIGN);
					break;
				}
				case SR_ASSIGN:
				{
					TokenAST tmp91_AST = null;
					if (inputState.guessing==0) {
						tmp91_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp91_AST);
					}
					match(SR_ASSIGN);
					break;
				}
				case BSR_ASSIGN:
				{
					TokenAST tmp92_AST = null;
					if (inputState.guessing==0) {
						tmp92_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp92_AST);
					}
					match(BSR_ASSIGN);
					break;
				}
				case SL_ASSIGN:
				{
					TokenAST tmp93_AST = null;
					if (inputState.guessing==0) {
						tmp93_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp93_AST);
					}
					match(SL_ASSIGN);
					break;
				}
				case BAND_ASSIGN:
				{
					TokenAST tmp94_AST = null;
					if (inputState.guessing==0) {
						tmp94_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp94_AST);
					}
					match(BAND_ASSIGN);
					break;
				}
				case BXOR_ASSIGN:
				{
					TokenAST tmp95_AST = null;
					if (inputState.guessing==0) {
						tmp95_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp95_AST);
					}
					match(BXOR_ASSIGN);
					break;
				}
				case BOR_ASSIGN:
				{
					TokenAST tmp96_AST = null;
					if (inputState.guessing==0) {
						tmp96_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp96_AST);
					}
					match(BOR_ASSIGN);
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				assignmentExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case SEMI:
			case COMMA:
			case RBRACK:
			case RCURLY:
			case RPAREN:
			case COLON:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			assignmentExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_19);
			} else {
			  throw ex;
			}
		}
		returnAST = assignmentExpression_AST;
	}
	
	public final void conditionalExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST conditionalExpression_AST = null;
		
		try {      // for error handling
			logicalOrExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			switch ( LA(1)) {
			case QUESTION:
			{
				TokenAST tmp97_AST = null;
				if (inputState.guessing==0) {
					tmp97_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp97_AST);
				}
				match(QUESTION);
				conditionalExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp98_AST = null;
				if (inputState.guessing==0) {
					tmp98_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp98_AST);
				}
				match(COLON);
				conditionalExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case SEMI:
			case COMMA:
			case RBRACK:
			case ASSIGN:
			case RCURLY:
			case RPAREN:
			case COLON:
			case PLUS_ASSIGN:
			case MINUS_ASSIGN:
			case STAR_ASSIGN:
			case DIV_ASSIGN:
			case MOD_ASSIGN:
			case SR_ASSIGN:
			case BSR_ASSIGN:
			case SL_ASSIGN:
			case BAND_ASSIGN:
			case BXOR_ASSIGN:
			case BOR_ASSIGN:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			conditionalExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_30);
			} else {
			  throw ex;
			}
		}
		returnAST = conditionalExpression_AST;
	}
	
	public final void logicalOrExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST logicalOrExpression_AST = null;
		
		try {      // for error handling
			logicalAndExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop87:
			do {
				if ((LA(1)==LOR)) {
					TokenAST tmp99_AST = null;
					if (inputState.guessing==0) {
						tmp99_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp99_AST);
					}
					match(LOR);
					logicalAndExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop87;
				}
				
			} while (true);
			}
			logicalOrExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_31);
			} else {
			  throw ex;
			}
		}
		returnAST = logicalOrExpression_AST;
	}
	
	public final void logicalAndExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST logicalAndExpression_AST = null;
		
		try {      // for error handling
			inclusiveOrExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop90:
			do {
				if ((LA(1)==LAND)) {
					TokenAST tmp100_AST = null;
					if (inputState.guessing==0) {
						tmp100_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp100_AST);
					}
					match(LAND);
					inclusiveOrExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop90;
				}
				
			} while (true);
			}
			logicalAndExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_32);
			} else {
			  throw ex;
			}
		}
		returnAST = logicalAndExpression_AST;
	}
	
	public final void inclusiveOrExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST inclusiveOrExpression_AST = null;
		
		try {      // for error handling
			exclusiveOrExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop93:
			do {
				if ((LA(1)==BOR)) {
					TokenAST tmp101_AST = null;
					if (inputState.guessing==0) {
						tmp101_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp101_AST);
					}
					match(BOR);
					exclusiveOrExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop93;
				}
				
			} while (true);
			}
			inclusiveOrExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_33);
			} else {
			  throw ex;
			}
		}
		returnAST = inclusiveOrExpression_AST;
	}
	
	public final void exclusiveOrExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST exclusiveOrExpression_AST = null;
		
		try {      // for error handling
			andExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop96:
			do {
				if ((LA(1)==BXOR)) {
					TokenAST tmp102_AST = null;
					if (inputState.guessing==0) {
						tmp102_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp102_AST);
					}
					match(BXOR);
					andExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop96;
				}
				
			} while (true);
			}
			exclusiveOrExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_34);
			} else {
			  throw ex;
			}
		}
		returnAST = exclusiveOrExpression_AST;
	}
	
	public final void andExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST andExpression_AST = null;
		
		try {      // for error handling
			equalityExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop99:
			do {
				if ((LA(1)==BAND)) {
					TokenAST tmp103_AST = null;
					if (inputState.guessing==0) {
						tmp103_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp103_AST);
					}
					match(BAND);
					equalityExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop99;
				}
				
			} while (true);
			}
			andExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_35);
			} else {
			  throw ex;
			}
		}
		returnAST = andExpression_AST;
	}
	
	public final void equalityExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST equalityExpression_AST = null;
		
		try {      // for error handling
			relationalExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop103:
			do {
				if ((LA(1)==NOT_EQUAL||LA(1)==EQUAL)) {
					{
					switch ( LA(1)) {
					case NOT_EQUAL:
					{
						TokenAST tmp104_AST = null;
						if (inputState.guessing==0) {
							tmp104_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp104_AST);
						}
						match(NOT_EQUAL);
						break;
					}
					case EQUAL:
					{
						TokenAST tmp105_AST = null;
						if (inputState.guessing==0) {
							tmp105_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp105_AST);
						}
						match(EQUAL);
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					relationalExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop103;
				}
				
			} while (true);
			}
			equalityExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_36);
			} else {
			  throw ex;
			}
		}
		returnAST = equalityExpression_AST;
	}
	
	public final void relationalExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST relationalExpression_AST = null;
		
		try {      // for error handling
			shiftExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop107:
			do {
				if (((LA(1) >= LT && LA(1) <= GE))) {
					{
					switch ( LA(1)) {
					case LT:
					{
						TokenAST tmp106_AST = null;
						if (inputState.guessing==0) {
							tmp106_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp106_AST);
						}
						match(LT);
						break;
					}
					case GT:
					{
						TokenAST tmp107_AST = null;
						if (inputState.guessing==0) {
							tmp107_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp107_AST);
						}
						match(GT);
						break;
					}
					case LE:
					{
						TokenAST tmp108_AST = null;
						if (inputState.guessing==0) {
							tmp108_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp108_AST);
						}
						match(LE);
						break;
					}
					case GE:
					{
						TokenAST tmp109_AST = null;
						if (inputState.guessing==0) {
							tmp109_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp109_AST);
						}
						match(GE);
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					shiftExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop107;
				}
				
			} while (true);
			}
			relationalExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_37);
			} else {
			  throw ex;
			}
		}
		returnAST = relationalExpression_AST;
	}
	
	public final void shiftExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST shiftExpression_AST = null;
		
		try {      // for error handling
			additiveExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop111:
			do {
				if (((LA(1) >= SL && LA(1) <= BSR))) {
					{
					switch ( LA(1)) {
					case SL:
					{
						TokenAST tmp110_AST = null;
						if (inputState.guessing==0) {
							tmp110_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp110_AST);
						}
						match(SL);
						break;
					}
					case SR:
					{
						TokenAST tmp111_AST = null;
						if (inputState.guessing==0) {
							tmp111_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp111_AST);
						}
						match(SR);
						break;
					}
					case BSR:
					{
						TokenAST tmp112_AST = null;
						if (inputState.guessing==0) {
							tmp112_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp112_AST);
						}
						match(BSR);
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					additiveExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop111;
				}
				
			} while (true);
			}
			shiftExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_38);
			} else {
			  throw ex;
			}
		}
		returnAST = shiftExpression_AST;
	}
	
	public final void additiveExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST additiveExpression_AST = null;
		
		try {      // for error handling
			multiplicativeExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop115:
			do {
				if ((LA(1)==PLUS||LA(1)==MINUS)) {
					{
					switch ( LA(1)) {
					case PLUS:
					{
						TokenAST tmp113_AST = null;
						if (inputState.guessing==0) {
							tmp113_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp113_AST);
						}
						match(PLUS);
						break;
					}
					case MINUS:
					{
						TokenAST tmp114_AST = null;
						if (inputState.guessing==0) {
							tmp114_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp114_AST);
						}
						match(MINUS);
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					multiplicativeExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop115;
				}
				
			} while (true);
			}
			additiveExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_39);
			} else {
			  throw ex;
			}
		}
		returnAST = additiveExpression_AST;
	}
	
	public final void multiplicativeExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST multiplicativeExpression_AST = null;
		
		try {      // for error handling
			castExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop119:
			do {
				if (((LA(1) >= STAR && LA(1) <= MOD))) {
					{
					switch ( LA(1)) {
					case STAR:
					{
						TokenAST tmp115_AST = null;
						if (inputState.guessing==0) {
							tmp115_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp115_AST);
						}
						match(STAR);
						break;
					}
					case DIV:
					{
						TokenAST tmp116_AST = null;
						if (inputState.guessing==0) {
							tmp116_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp116_AST);
						}
						match(DIV);
						break;
					}
					case MOD:
					{
						TokenAST tmp117_AST = null;
						if (inputState.guessing==0) {
							tmp117_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp117_AST);
						}
						match(MOD);
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					castExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop119;
				}
				
			} while (true);
			}
			multiplicativeExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_40);
			} else {
			  throw ex;
			}
		}
		returnAST = multiplicativeExpression_AST;
	}
	
	public final void castExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST castExpression_AST = null;
		TokenAST c_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case INC:
			{
				TokenAST tmp118_AST = null;
				if (inputState.guessing==0) {
					tmp118_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp118_AST);
				}
				match(INC);
				castExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				castExpression_AST = (TokenAST)currentAST.root;
				break;
			}
			case DEC:
			{
				TokenAST tmp119_AST = null;
				if (inputState.guessing==0) {
					tmp119_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp119_AST);
				}
				match(DEC);
				castExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				castExpression_AST = (TokenAST)currentAST.root;
				break;
			}
			case MINUS:
			{
				TokenAST tmp120_AST = null;
				if (inputState.guessing==0) {
					tmp120_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp120_AST);
				}
				match(MINUS);
				castExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				castExpression_AST = (TokenAST)currentAST.root;
				break;
			}
			case BNOT:
			{
				TokenAST tmp121_AST = null;
				if (inputState.guessing==0) {
					tmp121_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp121_AST);
				}
				match(BNOT);
				castExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				castExpression_AST = (TokenAST)currentAST.root;
				break;
			}
			case LNOT:
			{
				TokenAST tmp122_AST = null;
				if (inputState.guessing==0) {
					tmp122_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp122_AST);
				}
				match(LNOT);
				castExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				castExpression_AST = (TokenAST)currentAST.root;
				break;
			}
			default:
				boolean synPredMatched122 = false;
				if (((LA(1)==LPAREN) && (_tokenSet_41.member(LA(2))))) {
					int _m122 = mark();
					synPredMatched122 = true;
					inputState.guessing++;
					try {
						{
						match(LPAREN);
						typeSpec();
						match(RPAREN);
						castExpression();
						}
					}
					catch (RecognitionException pe) {
						synPredMatched122 = false;
					}
					rewind(_m122);
					inputState.guessing--;
				}
				if ( synPredMatched122 ) {
					TokenAST tmp123_AST = null;
					if (inputState.guessing==0) {
						tmp123_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp123_AST);
					}
					match(LPAREN);
					typeSpec();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp124_AST = null;
					if (inputState.guessing==0) {
						tmp124_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp124_AST);
					}
					match(RPAREN);
					castExpression();
					if (inputState.guessing==0) {
						c_AST = (TokenAST)returnAST;
						astFactory.addASTChild(currentAST, returnAST);
					}
					castExpression_AST = (TokenAST)currentAST.root;
				}
				else if ((_tokenSet_42.member(LA(1))) && (_tokenSet_43.member(LA(2)))) {
					postfixExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					{
					switch ( LA(1)) {
					case LITERAL_instanceof:
					{
						TokenAST tmp125_AST = null;
						if (inputState.guessing==0) {
							tmp125_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp125_AST);
						}
						match(LITERAL_instanceof);
						typeSpec();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						break;
					}
					case SEMI:
					case COMMA:
					case RBRACK:
					case ASSIGN:
					case RCURLY:
					case RPAREN:
					case COLON:
					case PLUS_ASSIGN:
					case MINUS_ASSIGN:
					case STAR_ASSIGN:
					case DIV_ASSIGN:
					case MOD_ASSIGN:
					case SR_ASSIGN:
					case BSR_ASSIGN:
					case SL_ASSIGN:
					case BAND_ASSIGN:
					case BXOR_ASSIGN:
					case BOR_ASSIGN:
					case QUESTION:
					case LOR:
					case LAND:
					case BOR:
					case BXOR:
					case BAND:
					case NOT_EQUAL:
					case EQUAL:
					case LT:
					case GT:
					case LE:
					case GE:
					case SL:
					case SR:
					case BSR:
					case PLUS:
					case MINUS:
					case STAR:
					case DIV:
					case MOD:
					{
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					castExpression_AST = (TokenAST)currentAST.root;
				}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_44);
			} else {
			  throw ex;
			}
		}
		returnAST = castExpression_AST;
	}
	
	public final void postfixExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST postfixExpression_AST = null;
		
		try {      // for error handling
			primaryExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop128:
			do {
				switch ( LA(1)) {
				case DOT:
				{
					TokenAST tmp126_AST = null;
					if (inputState.guessing==0) {
						tmp126_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp126_AST);
					}
					match(DOT);
					{
					switch ( LA(1)) {
					case IDENT:
					{
						name();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						break;
					}
					case LITERAL_this:
					{
						TokenAST tmp127_AST = null;
						if (inputState.guessing==0) {
							tmp127_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp127_AST);
						}
						match(LITERAL_this);
						break;
					}
					case LITERAL_class:
					{
						TokenAST tmp128_AST = null;
						if (inputState.guessing==0) {
							tmp128_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp128_AST);
						}
						match(LITERAL_class);
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					break;
				}
				case LBRACK:
				{
					TokenAST tmp129_AST = null;
					if (inputState.guessing==0) {
						tmp129_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp129_AST);
					}
					match(LBRACK);
					expression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp130_AST = null;
					if (inputState.guessing==0) {
						tmp130_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp130_AST);
					}
					match(RBRACK);
					break;
				}
				case LPAREN:
				{
					TokenAST tmp131_AST = null;
					if (inputState.guessing==0) {
						tmp131_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp131_AST);
					}
					match(LPAREN);
					{
					switch ( LA(1)) {
					case LITERAL_void:
					case LITERAL_long:
					case LITERAL_double:
					case LITERAL_signed:
					case LITERAL_unsigned:
					case LITERAL_char:
					case LITERAL_short:
					case LITERAL_int:
					case LITERAL_float:
					case IDENT:
					case LPAREN:
					case MINUS:
					case INC:
					case DEC:
					case BNOT:
					case LNOT:
					case DOT:
					case LITERAL_null:
					case LITERAL_new:
					case NUM_INT:
					case CHAR_LITERAL:
					case STRING_LITERAL:
					case NUM_FLOAT:
					{
						expressionList();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						break;
					}
					case RPAREN:
					{
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					TokenAST tmp132_AST = null;
					if (inputState.guessing==0) {
						tmp132_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp132_AST);
					}
					match(RPAREN);
					break;
				}
				default:
				{
					break _loop128;
				}
				}
			} while (true);
			}
			{
			switch ( LA(1)) {
			case INC:
			{
				TokenAST tmp133_AST = null;
				if (inputState.guessing==0) {
					tmp133_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp133_AST);
				}
				match(INC);
				break;
			}
			case DEC:
			{
				TokenAST tmp134_AST = null;
				if (inputState.guessing==0) {
					tmp134_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp134_AST);
				}
				match(DEC);
				break;
			}
			case SEMI:
			case COMMA:
			case RBRACK:
			case ASSIGN:
			case RCURLY:
			case RPAREN:
			case COLON:
			case PLUS_ASSIGN:
			case MINUS_ASSIGN:
			case STAR_ASSIGN:
			case DIV_ASSIGN:
			case MOD_ASSIGN:
			case SR_ASSIGN:
			case BSR_ASSIGN:
			case SL_ASSIGN:
			case BAND_ASSIGN:
			case BXOR_ASSIGN:
			case BOR_ASSIGN:
			case QUESTION:
			case LOR:
			case LAND:
			case BOR:
			case BXOR:
			case BAND:
			case NOT_EQUAL:
			case EQUAL:
			case LT:
			case GT:
			case LE:
			case GE:
			case SL:
			case SR:
			case BSR:
			case PLUS:
			case MINUS:
			case STAR:
			case DIV:
			case MOD:
			case LITERAL_instanceof:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			postfixExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_45);
			} else {
			  throw ex;
			}
		}
		returnAST = postfixExpression_AST;
	}
	
	public final void primaryExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST primaryExpression_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case IDENT:
			{
				TokenAST tmp135_AST = null;
				if (inputState.guessing==0) {
					tmp135_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp135_AST);
				}
				match(IDENT);
				primaryExpression_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_new:
			{
				newExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				primaryExpression_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_void:
			case LITERAL_long:
			case LITERAL_double:
			case LITERAL_signed:
			case LITERAL_unsigned:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case DOT:
			case LITERAL_null:
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			{
				{
				switch ( LA(1)) {
				case LITERAL_void:
				case LITERAL_long:
				case LITERAL_double:
				case LITERAL_signed:
				case LITERAL_unsigned:
				case LITERAL_char:
				case LITERAL_short:
				case LITERAL_int:
				case LITERAL_float:
				case DOT:
				{
					builtInType();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp136_AST = null;
					if (inputState.guessing==0) {
						tmp136_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp136_AST);
					}
					match(DOT);
					TokenAST tmp137_AST = null;
					if (inputState.guessing==0) {
						tmp137_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp137_AST);
					}
					match(LITERAL_class);
					break;
				}
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				{
					constant();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case LITERAL_null:
				{
					TokenAST tmp138_AST = null;
					if (inputState.guessing==0) {
						tmp138_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp138_AST);
					}
					match(LITERAL_null);
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				primaryExpression_AST = (TokenAST)currentAST.root;
				break;
			}
			case LPAREN:
			{
				TokenAST tmp139_AST = null;
				if (inputState.guessing==0) {
					tmp139_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp139_AST);
				}
				match(LPAREN);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp140_AST = null;
				if (inputState.guessing==0) {
					tmp140_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp140_AST);
				}
				match(RPAREN);
				primaryExpression_AST = (TokenAST)currentAST.root;
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_17);
			} else {
			  throw ex;
			}
		}
		returnAST = primaryExpression_AST;
	}
	
	public final void newExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST newExpression_AST = null;
		
		try {      // for error handling
			TokenAST tmp141_AST = null;
			if (inputState.guessing==0) {
				tmp141_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp141_AST);
			}
			match(LITERAL_new);
			typeSpec();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			switch ( LA(1)) {
			case LPAREN:
			{
				TokenAST tmp142_AST = null;
				if (inputState.guessing==0) {
					tmp142_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp142_AST);
				}
				match(LPAREN);
				{
				switch ( LA(1)) {
				case LITERAL_void:
				case LITERAL_long:
				case LITERAL_double:
				case LITERAL_signed:
				case LITERAL_unsigned:
				case LITERAL_char:
				case LITERAL_short:
				case LITERAL_int:
				case LITERAL_float:
				case IDENT:
				case LPAREN:
				case MINUS:
				case INC:
				case DEC:
				case BNOT:
				case LNOT:
				case DOT:
				case LITERAL_null:
				case LITERAL_new:
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				{
					expressionList();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case RPAREN:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				TokenAST tmp143_AST = null;
				if (inputState.guessing==0) {
					tmp143_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp143_AST);
				}
				match(RPAREN);
				break;
			}
			case LBRACK:
			{
				{
				int _cnt137=0;
				_loop137:
				do {
					if ((LA(1)==LBRACK) && (_tokenSet_46.member(LA(2)))) {
						TokenAST tmp144_AST = null;
						if (inputState.guessing==0) {
							tmp144_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp144_AST);
						}
						match(LBRACK);
						{
						switch ( LA(1)) {
						case LITERAL_void:
						case LITERAL_long:
						case LITERAL_double:
						case LITERAL_signed:
						case LITERAL_unsigned:
						case LITERAL_char:
						case LITERAL_short:
						case LITERAL_int:
						case LITERAL_float:
						case IDENT:
						case LPAREN:
						case MINUS:
						case INC:
						case DEC:
						case BNOT:
						case LNOT:
						case DOT:
						case LITERAL_null:
						case LITERAL_new:
						case NUM_INT:
						case CHAR_LITERAL:
						case STRING_LITERAL:
						case NUM_FLOAT:
						{
							expression();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
							break;
						}
						case RBRACK:
						{
							break;
						}
						default:
						{
							throw new NoViableAltException(LT(1), getFilename());
						}
						}
						}
						TokenAST tmp145_AST = null;
						if (inputState.guessing==0) {
							tmp145_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp145_AST);
						}
						match(RBRACK);
					}
					else {
						if ( _cnt137>=1 ) { break _loop137; } else {throw new NoViableAltException(LT(1), getFilename());}
					}
					
					_cnt137++;
				} while (true);
				}
				{
				switch ( LA(1)) {
				case LCURLY:
				{
					arrayInitializer();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case SEMI:
				case COMMA:
				case LBRACK:
				case RBRACK:
				case ASSIGN:
				case RCURLY:
				case LPAREN:
				case RPAREN:
				case COLON:
				case PLUS_ASSIGN:
				case MINUS_ASSIGN:
				case STAR_ASSIGN:
				case DIV_ASSIGN:
				case MOD_ASSIGN:
				case SR_ASSIGN:
				case BSR_ASSIGN:
				case SL_ASSIGN:
				case BAND_ASSIGN:
				case BXOR_ASSIGN:
				case BOR_ASSIGN:
				case QUESTION:
				case LOR:
				case LAND:
				case BOR:
				case BXOR:
				case BAND:
				case NOT_EQUAL:
				case EQUAL:
				case LT:
				case GT:
				case LE:
				case GE:
				case SL:
				case SR:
				case BSR:
				case PLUS:
				case MINUS:
				case STAR:
				case DIV:
				case MOD:
				case INC:
				case DEC:
				case LITERAL_instanceof:
				case DOT:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			newExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_17);
			} else {
			  throw ex;
			}
		}
		returnAST = newExpression_AST;
	}
	
	public final void constant() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST constant_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case NUM_INT:
			{
				TokenAST tmp146_AST = null;
				if (inputState.guessing==0) {
					tmp146_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp146_AST);
				}
				match(NUM_INT);
				constant_AST = (TokenAST)currentAST.root;
				break;
			}
			case CHAR_LITERAL:
			{
				TokenAST tmp147_AST = null;
				if (inputState.guessing==0) {
					tmp147_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp147_AST);
				}
				match(CHAR_LITERAL);
				constant_AST = (TokenAST)currentAST.root;
				break;
			}
			case STRING_LITERAL:
			{
				TokenAST tmp148_AST = null;
				if (inputState.guessing==0) {
					tmp148_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp148_AST);
				}
				match(STRING_LITERAL);
				constant_AST = (TokenAST)currentAST.root;
				break;
			}
			case NUM_FLOAT:
			{
				TokenAST tmp149_AST = null;
				if (inputState.guessing==0) {
					tmp149_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp149_AST);
				}
				match(NUM_FLOAT);
				constant_AST = (TokenAST)currentAST.root;
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_17);
			} else {
			  throw ex;
			}
		}
		returnAST = constant_AST;
	}
	
	
	public static final String[] _tokenNames = {
		"<0>",
		"EOF",
		"<2>",
		"NULL_TREE_LOOKAHEAD",
		"INODE_FILE",
		"INODE_STATEMENT",
		"INODE_VARIABLE",
		"INODE_QUALIFIERS",
		"INODE_TYPE",
		"INODE_NAME",
		"INODE_DEFINE_ARGUMENTS",
		"INODE_COMMENT",
		"ML_COMMENT_BEGIN",
		"SL_COMMENT_BEGIN",
		"WORD",
		"PUNCTUATION",
		"SPECIALS",
		"NEWLINE",
		"P_STAR",
		"ML_COMMENT_END",
		"SPACE",
		"\"void\"",
		"\"long\"",
		"\"double\"",
		"\"signed\"",
		"\"unsigned\"",
		"\"char\"",
		"\"short\"",
		"\"int\"",
		"\"float\"",
		"IDENT",
		"\"static\"",
		"\"inline\"",
		"\"const\"",
		"\"volatile\"",
		"SEMI",
		"COMMA",
		"LBRACK",
		"RBRACK",
		"ASSIGN",
		"LCURLY",
		"RCURLY",
		"LPAREN",
		"RPAREN",
		"\"final\"",
		"COLON",
		"\"if\"",
		"\"else\"",
		"\"for\"",
		"\"while\"",
		"\"do\"",
		"\"break\"",
		"\"continue\"",
		"\"return\"",
		"\"switch\"",
		"\"case\"",
		"\"default\"",
		"\"throw\"",
		"\"synchronized\"",
		"\"try\"",
		"\"finally\"",
		"\"catch\"",
		"PLUS_ASSIGN",
		"MINUS_ASSIGN",
		"STAR_ASSIGN",
		"DIV_ASSIGN",
		"MOD_ASSIGN",
		"SR_ASSIGN",
		"BSR_ASSIGN",
		"SL_ASSIGN",
		"BAND_ASSIGN",
		"BXOR_ASSIGN",
		"BOR_ASSIGN",
		"QUESTION",
		"LOR",
		"LAND",
		"BOR",
		"BXOR",
		"BAND",
		"NOT_EQUAL",
		"EQUAL",
		"LT",
		"GT",
		"LE",
		"GE",
		"SL",
		"SR",
		"BSR",
		"PLUS",
		"MINUS",
		"STAR",
		"DIV",
		"MOD",
		"INC",
		"DEC",
		"BNOT",
		"LNOT",
		"\"instanceof\"",
		"DOT",
		"\"this\"",
		"\"class\"",
		"\"null\"",
		"\"new\"",
		"NUM_INT",
		"CHAR_LITERAL",
		"STRING_LITERAL",
		"NUM_FLOAT",
		"WS",
		"ESC",
		"HEX_DIGIT",
		"FLOAT_EXTEND",
		"EXPONENT",
		"FLOAT_SUFFIX"
	};
	
	private static final long _tokenSet_0_data_[] = { 2L, 0L };
	public static final BitSet _tokenSet_0 = new BitSet(_tokenSet_0_data_);
	private static final long _tokenSet_1_data_[] = { 790273982464L, 0L };
	public static final BitSet _tokenSet_1 = new BitSet(_tokenSet_1_data_);
	private static final long _tokenSet_2_data_[] = { 34357641218L, 0L };
	public static final BitSet _tokenSet_2 = new BitSet(_tokenSet_2_data_);
	private static final long _tokenSet_3_data_[] = { 34359738368L, 0L };
	public static final BitSet _tokenSet_3 = new BitSet(_tokenSet_3_data_);
	private static final long _tokenSet_4_data_[] = { 2145386496L, 0L };
	public static final BitSet _tokenSet_4 = new BitSet(_tokenSet_4_data_);
	private static final long _tokenSet_5_data_[] = { -4611634373595234304L, 536870911L, 0L, 0L };
	public static final BitSet _tokenSet_5 = new BitSet(_tokenSet_5_data_);
	private static final long _tokenSet_6_data_[] = { -3458782106008682494L, 8693013807103L, 0L, 0L };
	public static final BitSet _tokenSet_6 = new BitSet(_tokenSet_6_data_);
	private static final long _tokenSet_7_data_[] = { -4611634374666878976L, 536870911L, 0L, 0L };
	public static final BitSet _tokenSet_7 = new BitSet(_tokenSet_7_data_);
	private static final long _tokenSet_8_data_[] = { 34357641216L, 0L };
	public static final BitSet _tokenSet_8 = new BitSet(_tokenSet_8_data_);
	private static final long _tokenSet_9_data_[] = { -4611634374658490368L, 17716740095L, 0L, 0L };
	public static final BitSet _tokenSet_9 = new BitSet(_tokenSet_9_data_);
	private static final long _tokenSet_10_data_[] = { -4611634374142590976L, 17716740095L, 0L, 0L };
	public static final BitSet _tokenSet_10 = new BitSet(_tokenSet_10_data_);
	private static final long _tokenSet_11_data_[] = { -3458782106008682494L, 8761733283839L, 0L, 0L };
	public static final BitSet _tokenSet_11 = new BitSet(_tokenSet_11_data_);
	private static final long _tokenSet_12_data_[] = { -4611634374666878976L, 17716740095L, 0L, 0L };
	public static final BitSet _tokenSet_12 = new BitSet(_tokenSet_12_data_);
	private static final long _tokenSet_13_data_[] = { 1133871366144L, 0L };
	public static final BitSet _tokenSet_13 = new BitSet(_tokenSet_13_data_);
	private static final long _tokenSet_14_data_[] = { 1044348098616229888L, 8683920556032L, 0L, 0L };
	public static final BitSet _tokenSet_14 = new BitSet(_tokenSet_14_data_);
	private static final long _tokenSet_15_data_[] = { 4611623414981984258L, 8683920556032L, 0L, 0L };
	public static final BitSet _tokenSet_15 = new BitSet(_tokenSet_15_data_);
	private static final long _tokenSet_16_data_[] = { 103079215104L, 0L };
	public static final BitSet _tokenSet_16 = new BitSet(_tokenSet_16_data_);
	private static final long _tokenSet_17_data_[] = { -4611634375740620800L, 27917287423L, 0L, 0L };
	public static final BitSet _tokenSet_17 = new BitSet(_tokenSet_17_data_);
	private static final long _tokenSet_18_data_[] = { 2302102470656L, 0L };
	public static final BitSet _tokenSet_18 = new BitSet(_tokenSet_18_data_);
	private static final long _tokenSet_19_data_[] = { 46557445488640L, 0L };
	public static final BitSet _tokenSet_19 = new BitSet(_tokenSet_19_data_);
	private static final long _tokenSet_20_data_[] = { 1271310319616L, 0L };
	public static final BitSet _tokenSet_20 = new BitSet(_tokenSet_20_data_);
	private static final long _tokenSet_21_data_[] = { 8864812498944L, 0L };
	public static final BitSet _tokenSet_21 = new BitSet(_tokenSet_21_data_);
	private static final long _tokenSet_22_data_[] = { 39584563986432L, 8683920556032L, 0L, 0L };
	public static final BitSet _tokenSet_22 = new BitSet(_tokenSet_22_data_);
	private static final long _tokenSet_23_data_[] = { 824631623680L, 0L };
	public static final BitSet _tokenSet_23 = new BitSet(_tokenSet_23_data_);
	private static final long _tokenSet_24_data_[] = { 4400191897600L, 8683920556032L, 0L, 0L };
	public static final BitSet _tokenSet_24 = new BitSet(_tokenSet_24_data_);
	private static final long _tokenSet_25_data_[] = { -4611672100587962368L, 8761733283839L, 0L, 0L };
	public static final BitSet _tokenSet_25 = new BitSet(_tokenSet_25_data_);
	private static final long _tokenSet_26_data_[] = { 1152858901161443328L, 8683920556032L, 0L, 0L };
	public static final BitSet _tokenSet_26 = new BitSet(_tokenSet_26_data_);
	private static final long _tokenSet_27_data_[] = { -4611672031868485632L, 8761733283839L, 0L, 0L };
	public static final BitSet _tokenSet_27 = new BitSet(_tokenSet_27_data_);
	private static final long _tokenSet_28_data_[] = { 8830452760576L, 0L };
	public static final BitSet _tokenSet_28 = new BitSet(_tokenSet_28_data_);
	private static final long _tokenSet_29_data_[] = { 4611623414981984256L, 8683920556032L, 0L, 0L };
	public static final BitSet _tokenSet_29 = new BitSet(_tokenSet_29_data_);
	private static final long _tokenSet_30_data_[] = { -4611638911226085376L, 511L, 0L, 0L };
	public static final BitSet _tokenSet_30 = new BitSet(_tokenSet_30_data_);
	private static final long _tokenSet_31_data_[] = { -4611638911226085376L, 1023L, 0L, 0L };
	public static final BitSet _tokenSet_31 = new BitSet(_tokenSet_31_data_);
	private static final long _tokenSet_32_data_[] = { -4611638911226085376L, 2047L, 0L, 0L };
	public static final BitSet _tokenSet_32 = new BitSet(_tokenSet_32_data_);
	private static final long _tokenSet_33_data_[] = { -4611638911226085376L, 4095L, 0L, 0L };
	public static final BitSet _tokenSet_33 = new BitSet(_tokenSet_33_data_);
	private static final long _tokenSet_34_data_[] = { -4611638911226085376L, 8191L, 0L, 0L };
	public static final BitSet _tokenSet_34 = new BitSet(_tokenSet_34_data_);
	private static final long _tokenSet_35_data_[] = { -4611638911226085376L, 16383L, 0L, 0L };
	public static final BitSet _tokenSet_35 = new BitSet(_tokenSet_35_data_);
	private static final long _tokenSet_36_data_[] = { -4611638911226085376L, 32767L, 0L, 0L };
	public static final BitSet _tokenSet_36 = new BitSet(_tokenSet_36_data_);
	private static final long _tokenSet_37_data_[] = { -4611638911226085376L, 131071L, 0L, 0L };
	public static final BitSet _tokenSet_37 = new BitSet(_tokenSet_37_data_);
	private static final long _tokenSet_38_data_[] = { -4611638911226085376L, 2097151L, 0L, 0L };
	public static final BitSet _tokenSet_38 = new BitSet(_tokenSet_38_data_);
	private static final long _tokenSet_39_data_[] = { -4611638911226085376L, 16777215L, 0L, 0L };
	public static final BitSet _tokenSet_39 = new BitSet(_tokenSet_39_data_);
	private static final long _tokenSet_40_data_[] = { -4611638911226085376L, 67108863L, 0L, 0L };
	public static final BitSet _tokenSet_40 = new BitSet(_tokenSet_40_data_);
	private static final long _tokenSet_41_data_[] = { 8798238408704L, 0L };
	public static final BitSet _tokenSet_41 = new BitSet(_tokenSet_41_data_);
	private static final long _tokenSet_42_data_[] = { 4400191897600L, 8675833937920L, 0L, 0L };
	public static final BitSet _tokenSet_42 = new BitSet(_tokenSet_42_data_);
	private static final long _tokenSet_43_data_[] = { -4611634373595234304L, 8761733283839L, 0L, 0L };
	public static final BitSet _tokenSet_43 = new BitSet(_tokenSet_43_data_);
	private static final long _tokenSet_44_data_[] = { -4611638911226085376L, 536870911L, 0L, 0L };
	public static final BitSet _tokenSet_44 = new BitSet(_tokenSet_44_data_);
	private static final long _tokenSet_45_data_[] = { -4611638911226085376L, 9126805503L, 0L, 0L };
	public static final BitSet _tokenSet_45 = new BitSet(_tokenSet_45_data_);
	private static final long _tokenSet_46_data_[] = { 4675069804544L, 8683920556032L, 0L, 0L };
	public static final BitSet _tokenSet_46 = new BitSet(_tokenSet_46_data_);
	
	}
