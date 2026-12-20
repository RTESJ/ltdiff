// $ANTLR 2.7.1: "scheme.g" -> "SchemeParser.java"$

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

  /**
   * This is the parser for Scheme code.
   * @author Guido Malpohl (malpohl@gmx.de)
   */

public class SchemeParser extends antlr.LLkParser
       implements SchemeTokenTypes
 {

  /**
   * The parser program.
   */
  SymbolTable _symbolTable;

  public static void main(String[] args)
  {
    try
	{
	  System.err.println("Building VersionSet:");
	  VersionSet versionSet = new VersionSet();
	  for (int i = 0; i < args.length; i += 2)
	  {
	    File source = new File(args[i]);
	    File summary = new File(args[i + 1]);
	    System.err.println("  " + source + ", " + summary);
	    versionSet.addEntry(source, source, summary);
	  }
	  
	  System.err.println("File: " + args[0]);
	  InputStream in = new FileInputStream(args[0]);
	  
	  InputState inputState = new InputState(in);
	  SchemeLexer lexer = new SchemeLexer(inputState);
	  lexer.setTokenObjectClass("de.allerton.analysis.parser.TokenAST");
	  SymbolTable table = new SymbolTable(new File(args[0]), versionSet);

	  // AST token = null;
	  // while ((token = (AST)lexer.nextToken()).getText() != null)
	  //   System.err.println(token);

	  AST ast = makeAST(in,table);
	  table.resolve();

	  //ASTVisitor visitor = new ASTVisitor(table, System.err);
	  //visitor.visit(ast);
	  de.allerton.analysis.parser.java.symtab.ASTVisitor visitor =
	    new de.allerton.analysis.parser.java.symtab.ASTVisitor(table,
		  System.err);
	  visitor.visit(ast);
	  System.err.println();
	}
    catch(Exception e)
	{
	  System.err.println("exception: " + e);
	  e.printStackTrace(System.err);   // so we can get stack trace
	}      
  }

  /**
   * This routine parses an input stream and returns the created AST.
   */
  public static TokenAST makeAST(InputStream s, SymbolTable sym)
  throws IOException, antlr.RecognitionException, antlr.TokenStreamException
  {
    InputState inputState = new InputState(s);
    SchemeLexer lexer = new SchemeLexer(inputState);
    lexer.setTokenObjectClass("de.allerton.analysis.parser.TokenAST");
	
    // Create a parser that reads from the scanner
    SchemeParser parser = new SchemeParser(lexer);
    lexer.setParser(parser);
    parser.setASTFactory(new de.allerton.analysis.parser.TokenASTFactory());
    parser.setASTNodeType("de.allerton.analysis.parser.TokenAST");    
    parser.setSymbolTable(sym);

    // start parsing at the compilationUnit rule
    parser.program();

	TokenAST root =(TokenAST)parser.getAST();
	sym.setRoot(root);
    return root;
  }

  public void setSymbolTable(SymbolTable symboltable)
  {
    _symbolTable = symboltable;
  }

  ///////////////////////////
  // SymbolTable Gateways: //
  ///////////////////////////

  protected void defineVariable(Token token)
  {
    _symbolTable.defineVariable((Atom)token);
    //System.err.println("Variable: " + token.getText());
  }

  private Vector definesForNextScope = new Vector();;
  protected void defineInNextScope(Token token)
  {
    definesForNextScope.addElement(token);
  }

  protected void pushScope(Token token)
  {
    _symbolTable.pushScope((Atom)token);
    // System.err.println("newScope");
    if (definesForNextScope != null && definesForNextScope.size() > 0)
	{
	  // System.err.println("Variables:");
	  for (int i = 0, l = definesForNextScope.size(); i < l; i++)
	  	defineVariable((Token)definesForNextScope.elementAt(i));
	  definesForNextScope.removeAllElements();
	}
  }

  protected void popScope(Token token)
  {
    _symbolTable.popScope((Atom)token);
    //System.err.println("popScope");
  }

  protected void reference(Token token)
  {
    _symbolTable.reference((Atom)token);
    //System.err.println("Reference: " + token);
  }

  protected void defineBlock(Token name, Token begin, Token end)
  {
    Block block = new Block(_symbolTable, (Atom)name, (Atom)begin,
	  (Atom)end, 0);
    _symbolTable.defineBlock(block);
    // System.err.println("Block: " + def.getText() + " - " + block.getText());
  }

  protected Token findEnd(TokenAST token) {
	TokenAST tmp = null;
	if (token.getNextSibling() == null &&
	  	(tmp=(TokenAST)token.getFirstChild()) != null) token = tmp;
	while ((tmp=(TokenAST)token.getNextSibling()) != null) token=tmp;
	return token;
  }

protected SchemeParser(TokenBuffer tokenBuf, int k) {
  super(tokenBuf,k);
  tokenNames = _tokenNames;
}

public SchemeParser(TokenBuffer tokenBuf) {
  this(tokenBuf,2);
}

protected SchemeParser(TokenStream lexer, int k) {
  super(lexer,k);
  tokenNames = _tokenNames;
}

public SchemeParser(TokenStream lexer) {
  this(lexer,2);
}

public SchemeParser(ParserSharedInputState state) {
  super(state,2);
  tokenNames = _tokenNames;
}

	public final void program() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST program_AST = null;
		
		try {      // for error handling
			{
			_loop3:
			do {
				if ((_tokenSet_0.member(LA(1)))) {
					commandOrDefinition();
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
				program_AST = (TokenAST)currentAST.root;
				program_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_FILE,"File")).add(program_AST));
				currentAST.root = program_AST;
				currentAST.child = program_AST!=null &&program_AST.getFirstChild()!=null ?
					program_AST.getFirstChild() : program_AST;
				currentAST.advanceChildToEnd();
			}
			program_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_1);
			} else {
			  throw ex;
			}
		}
		returnAST = program_AST;
	}
	
	public final void commandOrDefinition() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST commandOrDefinition_AST = null;
		
		try {      // for error handling
			{
			boolean synPredMatched7 = false;
			if (((LA(1)==LPAREN) && (LA(2)==BEGIN))) {
				int _m7 = mark();
				synPredMatched7 = true;
				inputState.guessing++;
				try {
					{
					match(LPAREN);
					match(BEGIN);
					}
				}
				catch (RecognitionException pe) {
					synPredMatched7 = false;
				}
				rewind(_m7);
				inputState.guessing--;
			}
			if ( synPredMatched7 ) {
				TokenAST tmp2_AST = null;
				if (inputState.guessing==0) {
					tmp2_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp2_AST);
				}
				match(LPAREN);
				TokenAST tmp3_AST = null;
				if (inputState.guessing==0) {
					tmp3_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp3_AST);
				}
				match(BEGIN);
				{
				_loop9:
				do {
					if ((_tokenSet_0.member(LA(1)))) {
						commandOrDefinition();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						break _loop9;
					}
					
				} while (true);
				}
				TokenAST tmp4_AST = null;
				if (inputState.guessing==0) {
					tmp4_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp4_AST);
				}
				match(RPAREN);
				if ( inputState.guessing==0 ) {
					commandOrDefinition_AST = (TokenAST)currentAST.root;
					commandOrDefinition_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_BLOCK,"Block")).add(commandOrDefinition_AST));
					currentAST.root = commandOrDefinition_AST;
					currentAST.child = commandOrDefinition_AST!=null &&commandOrDefinition_AST.getFirstChild()!=null ?
						commandOrDefinition_AST.getFirstChild() : commandOrDefinition_AST;
					currentAST.advanceChildToEnd();
				}
			}
			else {
				boolean synPredMatched11 = false;
				if (((LA(1)==LPAREN) && (LA(2)==DEFINE))) {
					int _m11 = mark();
					synPredMatched11 = true;
					inputState.guessing++;
					try {
						{
						match(LPAREN);
						match(DEFINE);
						}
					}
					catch (RecognitionException pe) {
						synPredMatched11 = false;
					}
					rewind(_m11);
					inputState.guessing--;
				}
				if ( synPredMatched11 ) {
					definition();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					boolean synPredMatched13 = false;
					if (((LA(1)==LPAREN) && (LA(2)==DEFINE_SYNTAX))) {
						int _m13 = mark();
						synPredMatched13 = true;
						inputState.guessing++;
						try {
							{
							match(LPAREN);
							match(DEFINE_SYNTAX);
							}
						}
						catch (RecognitionException pe) {
							synPredMatched13 = false;
						}
						rewind(_m13);
						inputState.guessing--;
					}
					if ( synPredMatched13 ) {
						syntaxDefinition();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else if ((_tokenSet_0.member(LA(1))) && (_tokenSet_2.member(LA(2)))) {
						command();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						throw new NoViableAltException(LT(1), getFilename());
					}
					}}
					}
					commandOrDefinition_AST = (TokenAST)currentAST.root;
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
				returnAST = commandOrDefinition_AST;
			}
			
	public final void definition() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST definition_AST = null;
		TokenAST ex_AST = null;
		Token  begin = null;
		TokenAST begin_AST = null;
		Token  rp = null;
		TokenAST rp_AST = null;
		TokenAST b_AST = null;
		Token  end = null;
		TokenAST end_AST = null;
		Token id = null;
		Token id2 = null;
		
		try {      // for error handling
			TokenAST tmp5_AST = null;
			if (inputState.guessing==0) {
				tmp5_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp5_AST);
			}
			match(LPAREN);
			TokenAST tmp6_AST = null;
			if (inputState.guessing==0) {
				tmp6_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp6_AST);
			}
			match(DEFINE);
			{
			switch ( LA(1)) {
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			case IDENTIFIER:
			{
				id=identifier();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					defineVariable(id);
				}
				expression(id);
				if (inputState.guessing==0) {
					ex_AST = (TokenAST)returnAST;
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LPAREN:
			{
				begin = LT(1);
				if (inputState.guessing==0) {
					begin_AST = (TokenAST)astFactory.create(begin);
					astFactory.addASTChild(currentAST, begin_AST);
				}
				match(LPAREN);
				id2=identifier();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					defineVariable(id2);
				}
				defFormals();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				rp = LT(1);
				if (inputState.guessing==0) {
					rp_AST = (TokenAST)astFactory.create(rp);
					astFactory.addASTChild(currentAST, rp_AST);
				}
				match(RPAREN);
				if ( inputState.guessing==0 ) {
					pushScope(rp_AST);
				}
				body();
				if (inputState.guessing==0) {
					b_AST = (TokenAST)returnAST;
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					popScope(findEnd(b_AST));
				}
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			end = LT(1);
			if (inputState.guessing==0) {
				end_AST = (TokenAST)astFactory.create(end);
				astFactory.addASTChild(currentAST, end_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				definition_AST = (TokenAST)currentAST.root;
				definition_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_DEFINE,"Define")).add(definition_AST));
					  if (id2 != null) defineBlock(id2, begin, end);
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
				consumeUntil(_tokenSet_3);
			} else {
			  throw ex;
			}
		}
		returnAST = definition_AST;
	}
	
	public final void syntaxDefinition() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST syntaxDefinition_AST = null;
		Token id = null;
		
		try {      // for error handling
			TokenAST tmp7_AST = null;
			if (inputState.guessing==0) {
				tmp7_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp7_AST);
			}
			match(LPAREN);
			TokenAST tmp8_AST = null;
			if (inputState.guessing==0) {
				tmp8_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp8_AST);
			}
			match(DEFINE_SYNTAX);
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				defineVariable(id);
			}
			transformerSpec(id);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			TokenAST tmp9_AST = null;
			if (inputState.guessing==0) {
				tmp9_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp9_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				syntaxDefinition_AST = (TokenAST)currentAST.root;
				syntaxDefinition_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_DEFINE_SYNTAX,"Define Syntax")).add(syntaxDefinition_AST));
				currentAST.root = syntaxDefinition_AST;
				currentAST.child = syntaxDefinition_AST!=null &&syntaxDefinition_AST.getFirstChild()!=null ?
					syntaxDefinition_AST.getFirstChild() : syntaxDefinition_AST;
				currentAST.advanceChildToEnd();
			}
			syntaxDefinition_AST = (TokenAST)currentAST.root;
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
		returnAST = syntaxDefinition_AST;
	}
	
	public final void command() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST command_AST = null;
		
		try {      // for error handling
			expression(null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			command_AST = (TokenAST)currentAST.root;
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
		returnAST = command_AST;
	}
	
	public final Token  identifier() throws RecognitionException, TokenStreamException {
		Token t;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST identifier_AST = null;
		Token  id = null;
		TokenAST id_AST = null;
		t = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case IDENTIFIER:
			{
				id = LT(1);
				if (inputState.guessing==0) {
					id_AST = (TokenAST)astFactory.create(id);
					astFactory.addASTChild(currentAST, id_AST);
				}
				match(IDENTIFIER);
				if ( inputState.guessing==0 ) {
					t = id;
				}
				break;
			}
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			{
				t=syntacticKeyword();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			identifier_AST = (TokenAST)currentAST.root;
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
		returnAST = identifier_AST;
		return t;
	}
	
	public final void expression(
		Token name
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST expression_AST = null;
		Token id = null;
		
		try {      // for error handling
			if ((_tokenSet_5.member(LA(1)))) {
				id=identifier();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					reference(id);
				}
				expression_AST = (TokenAST)currentAST.root;
			}
			else {
				boolean synPredMatched48 = false;
				if (((_tokenSet_6.member(LA(1))) && (_tokenSet_7.member(LA(2))))) {
					int _m48 = mark();
					synPredMatched48 = true;
					inputState.guessing++;
					try {
						{
						literal();
						}
					}
					catch (RecognitionException pe) {
						synPredMatched48 = false;
					}
					rewind(_m48);
					inputState.guessing--;
				}
				if ( synPredMatched48 ) {
					literal();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					expression_AST = (TokenAST)currentAST.root;
				}
				else {
					boolean synPredMatched51 = false;
					if (((LA(1)==LPAREN||LA(1)==68) && (_tokenSet_8.member(LA(2))))) {
						int _m51 = mark();
						synPredMatched51 = true;
						inputState.guessing++;
						try {
							{
							switch ( LA(1)) {
							case LPAREN:
							{
								match(LPAREN);
								{
								switch ( LA(1)) {
								case COND:
								{
									match(COND);
									break;
								}
								case CASE:
								{
									match(CASE);
									break;
								}
								case AND:
								{
									match(AND);
									break;
								}
								case OR:
								{
									match(OR);
									break;
								}
								case LET:
								{
									match(LET);
									break;
								}
								case LETSTAR:
								{
									match(LETSTAR);
									break;
								}
								case LETREC:
								{
									match(LETREC);
									break;
								}
								case BEGIN:
								{
									match(BEGIN);
									break;
								}
								case DO:
								{
									match(DO);
									break;
								}
								case DELAY:
								{
									match(DELAY);
									break;
								}
								case QUASIQUOTE:
								{
									match(QUASIQUOTE);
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
							case 68:
							{
								match(68);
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
							synPredMatched51 = false;
						}
						rewind(_m51);
						inputState.guessing--;
					}
					if ( synPredMatched51 ) {
						derivedExpression();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						expression_AST = (TokenAST)currentAST.root;
					}
					else {
						boolean synPredMatched53 = false;
						if (((LA(1)==LPAREN) && (LA(2)==LAMBDA))) {
							int _m53 = mark();
							synPredMatched53 = true;
							inputState.guessing++;
							try {
								{
								match(LPAREN);
								match(LAMBDA);
								}
							}
							catch (RecognitionException pe) {
								synPredMatched53 = false;
							}
							rewind(_m53);
							inputState.guessing--;
						}
						if ( synPredMatched53 ) {
							lambdaExpression(name);
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
							expression_AST = (TokenAST)currentAST.root;
						}
						else {
							boolean synPredMatched55 = false;
							if (((LA(1)==LPAREN) && (LA(2)==IF))) {
								int _m55 = mark();
								synPredMatched55 = true;
								inputState.guessing++;
								try {
									{
									match(LPAREN);
									match(IF);
									}
								}
								catch (RecognitionException pe) {
									synPredMatched55 = false;
								}
								rewind(_m55);
								inputState.guessing--;
							}
							if ( synPredMatched55 ) {
								conditional();
								if (inputState.guessing==0) {
									astFactory.addASTChild(currentAST, returnAST);
								}
								expression_AST = (TokenAST)currentAST.root;
							}
							else {
								boolean synPredMatched57 = false;
								if (((LA(1)==LPAREN) && (LA(2)==SET))) {
									int _m57 = mark();
									synPredMatched57 = true;
									inputState.guessing++;
									try {
										{
										match(LPAREN);
										match(SET);
										}
									}
									catch (RecognitionException pe) {
										synPredMatched57 = false;
									}
									rewind(_m57);
									inputState.guessing--;
								}
								if ( synPredMatched57 ) {
									assignment();
									if (inputState.guessing==0) {
										astFactory.addASTChild(currentAST, returnAST);
									}
									expression_AST = (TokenAST)currentAST.root;
								}
								else {
									boolean synPredMatched60 = false;
									if (((LA(1)==LPAREN) && (LA(2)==LET_SYNTAX||LA(2)==LETREC_SYNTAX))) {
										int _m60 = mark();
										synPredMatched60 = true;
										inputState.guessing++;
										try {
											{
											match(LPAREN);
											{
											switch ( LA(1)) {
											case LET_SYNTAX:
											{
												match(LET_SYNTAX);
												break;
											}
											case LETREC_SYNTAX:
											{
												match(LETREC_SYNTAX);
												break;
											}
											default:
											{
												throw new NoViableAltException(LT(1), getFilename());
											}
											}
											}
											}
										}
										catch (RecognitionException pe) {
											synPredMatched60 = false;
										}
										rewind(_m60);
										inputState.guessing--;
									}
									if ( synPredMatched60 ) {
										macroBlock();
										if (inputState.guessing==0) {
											astFactory.addASTChild(currentAST, returnAST);
										}
										expression_AST = (TokenAST)currentAST.root;
									}
									else if ((LA(1)==LPAREN) && (_tokenSet_0.member(LA(2)))) {
										procedureCall();
										if (inputState.guessing==0) {
											astFactory.addASTChild(currentAST, returnAST);
										}
										expression_AST = (TokenAST)currentAST.root;
									}
									else {
										throw new NoViableAltException(LT(1), getFilename());
									}
									}}}}}}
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
								returnAST = expression_AST;
							}
							
	public final void defFormals() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST defFormals_AST = null;
		Token id = null;
		
		try {      // for error handling
			{
			_loop18:
			do {
				if ((_tokenSet_5.member(LA(1)))) {
					id=identifier();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						defineInNextScope(id);
					}
				}
				else {
					break _loop18;
				}
				
			} while (true);
			}
			{
			switch ( LA(1)) {
			case 67:
			{
				TokenAST tmp10_AST = null;
				if (inputState.guessing==0) {
					tmp10_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp10_AST);
				}
				match(67);
				id=identifier();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					defineInNextScope(id);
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
			defFormals_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_9);
			} else {
			  throw ex;
			}
		}
		returnAST = defFormals_AST;
	}
	
	public final void body() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST body_AST = null;
		
		try {      // for error handling
			sequence();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				body_AST = (TokenAST)currentAST.root;
				body_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_BODY,"Body")).add(body_AST));
				currentAST.root = body_AST;
				currentAST.child = body_AST!=null &&body_AST.getFirstChild()!=null ?
					body_AST.getFirstChild() : body_AST;
				currentAST.advanceChildToEnd();
			}
			body_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_9);
			} else {
			  throw ex;
			}
		}
		returnAST = body_AST;
	}
	
	public final void transformerSpec(
		Token name
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST transformerSpec_AST = null;
		Token  begin = null;
		TokenAST begin_AST = null;
		Token  syn = null;
		TokenAST syn_AST = null;
		Token  end = null;
		TokenAST end_AST = null;
		Token id = null;
		
		try {      // for error handling
			begin = LT(1);
			if (inputState.guessing==0) {
				begin_AST = (TokenAST)astFactory.create(begin);
				astFactory.addASTChild(currentAST, begin_AST);
			}
			match(LPAREN);
			syn = LT(1);
			if (inputState.guessing==0) {
				syn_AST = (TokenAST)astFactory.create(syn);
				astFactory.addASTChild(currentAST, syn_AST);
			}
			match(SYNTAX_RULES);
			if ( inputState.guessing==0 ) {
				pushScope(syn_AST);
			}
			TokenAST tmp11_AST = null;
			if (inputState.guessing==0) {
				tmp11_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp11_AST);
			}
			match(LPAREN);
			{
			_loop141:
			do {
				if ((_tokenSet_5.member(LA(1)))) {
					id=identifier();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						defineVariable(id);
					}
				}
				else {
					break _loop141;
				}
				
			} while (true);
			}
			TokenAST tmp12_AST = null;
			if (inputState.guessing==0) {
				tmp12_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp12_AST);
			}
			match(RPAREN);
			{
			_loop143:
			do {
				if ((LA(1)==LPAREN)) {
					syntaxRule();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop143;
				}
				
			} while (true);
			}
			end = LT(1);
			if (inputState.guessing==0) {
				end_AST = (TokenAST)astFactory.create(end);
				astFactory.addASTChild(currentAST, end_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				popScope(end_AST);
			}
			if ( inputState.guessing==0 ) {
				transformerSpec_AST = (TokenAST)currentAST.root;
				transformerSpec_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_SYNTAX_RULES,"SyntaxRules")).add(transformerSpec_AST));
					  if (name != null) defineBlock(name, begin, end);
				currentAST.root = transformerSpec_AST;
				currentAST.child = transformerSpec_AST!=null &&transformerSpec_AST.getFirstChild()!=null ?
					transformerSpec_AST.getFirstChild() : transformerSpec_AST;
				currentAST.advanceChildToEnd();
			}
			transformerSpec_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_9);
			} else {
			  throw ex;
			}
		}
		returnAST = transformerSpec_AST;
	}
	
	public final void quasiquotation() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST quasiquotation_AST = null;
		
		try {      // for error handling
			quasiquotation2(1);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			quasiquotation_AST = (TokenAST)currentAST.root;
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
		returnAST = quasiquotation_AST;
	}
	
	public final void quasiquotation2(
		int d
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST quasiquotation2_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case 68:
			{
				TokenAST tmp13_AST = null;
				if (inputState.guessing==0) {
					tmp13_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp13_AST);
				}
				match(68);
				qqTemplate(d);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LPAREN:
			{
				TokenAST tmp14_AST = null;
				if (inputState.guessing==0) {
					tmp14_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp14_AST);
				}
				match(LPAREN);
				TokenAST tmp15_AST = null;
				if (inputState.guessing==0) {
					tmp15_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp15_AST);
				}
				match(QUASIQUOTE);
				qqTemplate(d);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp16_AST = null;
				if (inputState.guessing==0) {
					tmp16_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp16_AST);
				}
				match(RPAREN);
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				quasiquotation2_AST = (TokenAST)currentAST.root;
				quasiquotation2_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_QUASIQUOTE,"Quasiquotation")).add(quasiquotation2_AST));
				currentAST.root = quasiquotation2_AST;
				currentAST.child = quasiquotation2_AST!=null &&quasiquotation2_AST.getFirstChild()!=null ?
					quasiquotation2_AST.getFirstChild() : quasiquotation2_AST;
				currentAST.advanceChildToEnd();
			}
			quasiquotation2_AST = (TokenAST)currentAST.root;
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
		returnAST = quasiquotation2_AST;
	}
	
	public final void qqTemplate(
		int d
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST qqTemplate_AST = null;
		
		try {      // for error handling
			{
			if (((_tokenSet_0.member(LA(1))) && (_tokenSet_10.member(LA(2))))&&( d == 0 )) {
				expression(null);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
			}
			else if ((_tokenSet_8.member(LA(1))) && (_tokenSet_7.member(LA(2)))) {
				{
				switch ( LA(1)) {
				case ELSE:
				case ARROW:
				case DEFINE:
				case UNQUOTE:
				case UNQUOTE_SPLICING:
				case QUOTE:
				case LAMBDA:
				case IF:
				case SET:
				case BEGIN:
				case COND:
				case AND:
				case OR:
				case CASE:
				case LET:
				case LETREC:
				case LETSTAR:
				case DO:
				case DELAY:
				case QUASIQUOTE:
				case BOOLEAN:
				case NUMBER:
				case CHARACTER:
				case STRING:
				case IDENTIFIER:
				{
					simpleDatum();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case 70:
				{
					vectorQqTemplate(d);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				default:
					boolean synPredMatched26 = false;
					if (((LA(1)==LPAREN||LA(1)==71) && (_tokenSet_8.member(LA(2))))) {
						int _m26 = mark();
						synPredMatched26 = true;
						inputState.guessing++;
						try {
							{
							unquotation(d);
							}
						}
						catch (RecognitionException pe) {
							synPredMatched26 = false;
						}
						rewind(_m26);
						inputState.guessing--;
					}
					if ( synPredMatched26 ) {
						unquotation(d);
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else if ((LA(1)==LPAREN||LA(1)==68||LA(1)==69) && (_tokenSet_11.member(LA(2)))) {
						listQqTemplate(d);
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
				else {
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
			}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			
			}
			qqTemplate_AST = (TokenAST)currentAST.root;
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
		returnAST = qqTemplate_AST;
	}
	
	public final void simpleDatum() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST simpleDatum_AST = null;
		Token id;
		
		try {      // for error handling
			switch ( LA(1)) {
			case BOOLEAN:
			case NUMBER:
			case CHARACTER:
			case STRING:
			{
				{
				switch ( LA(1)) {
				case BOOLEAN:
				{
					TokenAST tmp17_AST = null;
					if (inputState.guessing==0) {
						tmp17_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp17_AST);
					}
					match(BOOLEAN);
					break;
				}
				case NUMBER:
				{
					TokenAST tmp18_AST = null;
					if (inputState.guessing==0) {
						tmp18_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp18_AST);
					}
					match(NUMBER);
					break;
				}
				case CHARACTER:
				{
					TokenAST tmp19_AST = null;
					if (inputState.guessing==0) {
						tmp19_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp19_AST);
					}
					match(CHARACTER);
					break;
				}
				case STRING:
				{
					TokenAST tmp20_AST = null;
					if (inputState.guessing==0) {
						tmp20_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp20_AST);
					}
					match(STRING);
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				if ( inputState.guessing==0 ) {
					simpleDatum_AST = (TokenAST)currentAST.root;
					simpleDatum_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_CONSTANT,"Constant")).add(simpleDatum_AST));
					currentAST.root = simpleDatum_AST;
					currentAST.child = simpleDatum_AST!=null &&simpleDatum_AST.getFirstChild()!=null ?
						simpleDatum_AST.getFirstChild() : simpleDatum_AST;
					currentAST.advanceChildToEnd();
				}
				simpleDatum_AST = (TokenAST)currentAST.root;
				break;
			}
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			case IDENTIFIER:
			{
				id=identifier();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				simpleDatum_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_7);
			} else {
			  throw ex;
			}
		}
		returnAST = simpleDatum_AST;
	}
	
	public final void unquotation(
		int d
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST unquotation_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case 71:
			{
				TokenAST tmp21_AST = null;
				if (inputState.guessing==0) {
					tmp21_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp21_AST);
				}
				match(71);
				qqTemplate(d-1);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LPAREN:
			{
				TokenAST tmp22_AST = null;
				if (inputState.guessing==0) {
					tmp22_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp22_AST);
				}
				match(LPAREN);
				TokenAST tmp23_AST = null;
				if (inputState.guessing==0) {
					tmp23_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp23_AST);
				}
				match(UNQUOTE);
				qqTemplate(d-1);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp24_AST = null;
				if (inputState.guessing==0) {
					tmp24_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp24_AST);
				}
				match(RPAREN);
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				unquotation_AST = (TokenAST)currentAST.root;
				unquotation_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_UNQUOTE,"Unquotation")).add(unquotation_AST));
				currentAST.root = unquotation_AST;
				currentAST.child = unquotation_AST!=null &&unquotation_AST.getFirstChild()!=null ?
					unquotation_AST.getFirstChild() : unquotation_AST;
				currentAST.advanceChildToEnd();
			}
			unquotation_AST = (TokenAST)currentAST.root;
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
		returnAST = unquotation_AST;
	}
	
	public final void listQqTemplate(
		int d
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST listQqTemplate_AST = null;
		
		try {      // for error handling
			boolean synPredMatched31 = false;
			if (((LA(1)==LPAREN||LA(1)==68) && (_tokenSet_8.member(LA(2))))) {
				int _m31 = mark();
				synPredMatched31 = true;
				inputState.guessing++;
				try {
					{
					switch ( LA(1)) {
					case 68:
					{
						match(68);
						break;
					}
					case LPAREN:
					{
						match(LPAREN);
						match(QUASIQUOTE);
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
					synPredMatched31 = false;
				}
				rewind(_m31);
				inputState.guessing--;
			}
			if ( synPredMatched31 ) {
				quasiquotation2(d+1);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				listQqTemplate_AST = (TokenAST)currentAST.root;
			}
			else if ((LA(1)==LPAREN) && (_tokenSet_11.member(LA(2)))) {
				TokenAST tmp25_AST = null;
				if (inputState.guessing==0) {
					tmp25_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp25_AST);
				}
				match(LPAREN);
				{
				switch ( LA(1)) {
				case ELSE:
				case ARROW:
				case DEFINE:
				case UNQUOTE:
				case UNQUOTE_SPLICING:
				case QUOTE:
				case LAMBDA:
				case IF:
				case SET:
				case BEGIN:
				case COND:
				case AND:
				case OR:
				case CASE:
				case LET:
				case LETREC:
				case LETSTAR:
				case DO:
				case DELAY:
				case QUASIQUOTE:
				case LPAREN:
				case 68:
				case 69:
				case 70:
				case 71:
				case BOOLEAN:
				case NUMBER:
				case CHARACTER:
				case STRING:
				case IDENTIFIER:
				{
					{
					int _cnt34=0;
					_loop34:
					do {
						if ((_tokenSet_8.member(LA(1)))) {
							qqTemplateOrSplice(d);
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							if ( _cnt34>=1 ) { break _loop34; } else {throw new NoViableAltException(LT(1), getFilename());}
						}
						
						_cnt34++;
					} while (true);
					}
					{
					switch ( LA(1)) {
					case 67:
					{
						TokenAST tmp26_AST = null;
						if (inputState.guessing==0) {
							tmp26_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp26_AST);
						}
						match(67);
						qqTemplate(d);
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
				TokenAST tmp27_AST = null;
				if (inputState.guessing==0) {
					tmp27_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp27_AST);
				}
				match(RPAREN);
				listQqTemplate_AST = (TokenAST)currentAST.root;
			}
			else if ((LA(1)==69)) {
				TokenAST tmp28_AST = null;
				if (inputState.guessing==0) {
					tmp28_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp28_AST);
				}
				match(69);
				qqTemplate(d);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				listQqTemplate_AST = (TokenAST)currentAST.root;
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
		returnAST = listQqTemplate_AST;
	}
	
	public final void vectorQqTemplate(
		int d
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST vectorQqTemplate_AST = null;
		
		try {      // for error handling
			TokenAST tmp29_AST = null;
			if (inputState.guessing==0) {
				tmp29_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp29_AST);
			}
			match(70);
			{
			_loop38:
			do {
				if ((_tokenSet_8.member(LA(1)))) {
					qqTemplateOrSplice(d);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop38;
				}
				
			} while (true);
			}
			TokenAST tmp30_AST = null;
			if (inputState.guessing==0) {
				tmp30_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp30_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				vectorQqTemplate_AST = (TokenAST)currentAST.root;
				vectorQqTemplate_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_VECTOR,"Vector (in Quasiquote)")).add(vectorQqTemplate_AST));
				currentAST.root = vectorQqTemplate_AST;
				currentAST.child = vectorQqTemplate_AST!=null &&vectorQqTemplate_AST.getFirstChild()!=null ?
					vectorQqTemplate_AST.getFirstChild() : vectorQqTemplate_AST;
				currentAST.advanceChildToEnd();
			}
			vectorQqTemplate_AST = (TokenAST)currentAST.root;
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
		returnAST = vectorQqTemplate_AST;
	}
	
	public final void qqTemplateOrSplice(
		int d
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST qqTemplateOrSplice_AST = null;
		
		try {      // for error handling
			boolean synPredMatched43 = false;
			if (((LA(1)==LPAREN||LA(1)==71) && (LA(2)==UNQUOTE_SPLICING||LA(2)==72))) {
				int _m43 = mark();
				synPredMatched43 = true;
				inputState.guessing++;
				try {
					{
					switch ( LA(1)) {
					case 71:
					{
						match(71);
						match(72);
						break;
					}
					case LPAREN:
					{
						match(LPAREN);
						match(UNQUOTE_SPLICING);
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
					synPredMatched43 = false;
				}
				rewind(_m43);
				inputState.guessing--;
			}
			if ( synPredMatched43 ) {
				splicingUnquotation(d);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				qqTemplateOrSplice_AST = (TokenAST)currentAST.root;
			}
			else if ((_tokenSet_8.member(LA(1))) && (_tokenSet_12.member(LA(2)))) {
				qqTemplate(d);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				qqTemplateOrSplice_AST = (TokenAST)currentAST.root;
			}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			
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
		returnAST = qqTemplateOrSplice_AST;
	}
	
	public final void splicingUnquotation(
		int d
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST splicingUnquotation_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case 71:
			{
				TokenAST tmp31_AST = null;
				if (inputState.guessing==0) {
					tmp31_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp31_AST);
				}
				match(71);
				TokenAST tmp32_AST = null;
				if (inputState.guessing==0) {
					tmp32_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp32_AST);
				}
				match(72);
				qqTemplate(d-1);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LPAREN:
			{
				TokenAST tmp33_AST = null;
				if (inputState.guessing==0) {
					tmp33_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp33_AST);
				}
				match(LPAREN);
				TokenAST tmp34_AST = null;
				if (inputState.guessing==0) {
					tmp34_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp34_AST);
				}
				match(UNQUOTE_SPLICING);
				qqTemplate(d-1);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp35_AST = null;
				if (inputState.guessing==0) {
					tmp35_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp35_AST);
				}
				match(RPAREN);
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				splicingUnquotation_AST = (TokenAST)currentAST.root;
				splicingUnquotation_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_UNQUOTE_SPLICING,"Unquote Splicing")).add(splicingUnquotation_AST));
				currentAST.root = splicingUnquotation_AST;
				currentAST.child = splicingUnquotation_AST!=null &&splicingUnquotation_AST.getFirstChild()!=null ?
					splicingUnquotation_AST.getFirstChild() : splicingUnquotation_AST;
				currentAST.advanceChildToEnd();
			}
			splicingUnquotation_AST = (TokenAST)currentAST.root;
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
		returnAST = splicingUnquotation_AST;
	}
	
	public final void literal() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST literal_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LPAREN:
			case 69:
			{
				quotation();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				literal_AST = (TokenAST)currentAST.root;
				break;
			}
			case BOOLEAN:
			case NUMBER:
			case CHARACTER:
			case STRING:
			{
				selfEvaluating();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				literal_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_7);
			} else {
			  throw ex;
			}
		}
		returnAST = literal_AST;
	}
	
	public final void derivedExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST derivedExpression_AST = null;
		Token  let = null;
		TokenAST let_AST = null;
		TokenAST b1_AST = null;
		Token  lp1 = null;
		TokenAST lp1_AST = null;
		TokenAST b2_AST = null;
		Token  lp2 = null;
		TokenAST lp2_AST = null;
		TokenAST b3_AST = null;
		Token  lp3 = null;
		TokenAST lp3_AST = null;
		TokenAST c1_AST = null;
		int type = -1;
		String name = null;
		int depth = 0; 
		Token id = null;
		
		try {      // for error handling
			boolean synPredMatched93 = false;
			if (((LA(1)==LPAREN) && ((LA(2) >= BEGIN && LA(2) <= DELAY)))) {
				int _m93 = mark();
				synPredMatched93 = true;
				inputState.guessing++;
				try {
					{
					match(LPAREN);
					{
					switch ( LA(1)) {
					case COND:
					{
						match(COND);
						break;
					}
					case CASE:
					{
						match(CASE);
						break;
					}
					case AND:
					{
						match(AND);
						break;
					}
					case OR:
					{
						match(OR);
						break;
					}
					case LET:
					{
						match(LET);
						break;
					}
					case LETSTAR:
					{
						match(LETSTAR);
						break;
					}
					case LETREC:
					{
						match(LETREC);
						break;
					}
					case BEGIN:
					{
						match(BEGIN);
						break;
					}
					case DO:
					{
						match(DO);
						break;
					}
					case DELAY:
					{
						match(DELAY);
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					}
				}
				catch (RecognitionException pe) {
					synPredMatched93 = false;
				}
				rewind(_m93);
				inputState.guessing--;
			}
			if ( synPredMatched93 ) {
				TokenAST tmp36_AST = null;
				if (inputState.guessing==0) {
					tmp36_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp36_AST);
				}
				match(LPAREN);
				{
				switch ( LA(1)) {
				case COND:
				{
					TokenAST tmp37_AST = null;
					if (inputState.guessing==0) {
						tmp37_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp37_AST);
					}
					match(COND);
					{
					int _cnt98=0;
					_loop98:
					do {
						boolean synPredMatched97 = false;
						if (((LA(1)==LPAREN) && (LA(2)==ELSE))) {
							int _m97 = mark();
							synPredMatched97 = true;
							inputState.guessing++;
							try {
								{
								match(LPAREN);
								match(ELSE);
								}
							}
							catch (RecognitionException pe) {
								synPredMatched97 = false;
							}
							rewind(_m97);
							inputState.guessing--;
						}
						if ( synPredMatched97 ) {
							TokenAST tmp38_AST = null;
							if (inputState.guessing==0) {
								tmp38_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp38_AST);
							}
							match(LPAREN);
							TokenAST tmp39_AST = null;
							if (inputState.guessing==0) {
								tmp39_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp39_AST);
							}
							match(ELSE);
							sequence();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
							TokenAST tmp40_AST = null;
							if (inputState.guessing==0) {
								tmp40_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp40_AST);
							}
							match(RPAREN);
						}
						else if ((LA(1)==LPAREN) && (_tokenSet_0.member(LA(2)))) {
							condClause();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							if ( _cnt98>=1 ) { break _loop98; } else {throw new NoViableAltException(LT(1), getFilename());}
						}
						
						_cnt98++;
					} while (true);
					}
					if ( inputState.guessing==0 ) {
						type = INODE_COND; name = "Cond Conditional";
					}
					break;
				}
				case CASE:
				{
					TokenAST tmp41_AST = null;
					if (inputState.guessing==0) {
						tmp41_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp41_AST);
					}
					match(CASE);
					expression(null);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					{
					int _cnt100=0;
					_loop100:
					do {
						if ((LA(1)==LPAREN) && (LA(2)==LPAREN)) {
							caseClause();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else if ((LA(1)==LPAREN) && (LA(2)==ELSE)) {
							TokenAST tmp42_AST = null;
							if (inputState.guessing==0) {
								tmp42_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp42_AST);
							}
							match(LPAREN);
							TokenAST tmp43_AST = null;
							if (inputState.guessing==0) {
								tmp43_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp43_AST);
							}
							match(ELSE);
							sequence();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
							TokenAST tmp44_AST = null;
							if (inputState.guessing==0) {
								tmp44_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp44_AST);
							}
							match(RPAREN);
						}
						else {
							if ( _cnt100>=1 ) { break _loop100; } else {throw new NoViableAltException(LT(1), getFilename());}
						}
						
						_cnt100++;
					} while (true);
					}
					if ( inputState.guessing==0 ) {
						type = INODE_COND; name = "Case Conditional";
					}
					break;
				}
				case AND:
				{
					TokenAST tmp45_AST = null;
					if (inputState.guessing==0) {
						tmp45_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp45_AST);
					}
					match(AND);
					{
					_loop102:
					do {
						if ((_tokenSet_0.member(LA(1)))) {
							test();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							break _loop102;
						}
						
					} while (true);
					}
					break;
				}
				case OR:
				{
					TokenAST tmp46_AST = null;
					if (inputState.guessing==0) {
						tmp46_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp46_AST);
					}
					match(OR);
					{
					_loop104:
					do {
						if ((_tokenSet_0.member(LA(1)))) {
							test();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							break _loop104;
						}
						
					} while (true);
					}
					break;
				}
				case LET:
				{
					let = LT(1);
					if (inputState.guessing==0) {
						let_AST = (TokenAST)astFactory.create(let);
						astFactory.addASTChild(currentAST, let_AST);
					}
					match(LET);
					{
					switch ( LA(1)) {
					case ELSE:
					case ARROW:
					case DEFINE:
					case UNQUOTE:
					case UNQUOTE_SPLICING:
					case QUOTE:
					case LAMBDA:
					case IF:
					case SET:
					case BEGIN:
					case COND:
					case AND:
					case OR:
					case CASE:
					case LET:
					case LETREC:
					case LETSTAR:
					case DO:
					case DELAY:
					case QUASIQUOTE:
					case IDENTIFIER:
					{
						id=identifier();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						if ( inputState.guessing==0 ) {
							defineInNextScope(id);
						}
						break;
					}
					case LPAREN:
					{
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					TokenAST tmp47_AST = null;
					if (inputState.guessing==0) {
						tmp47_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp47_AST);
					}
					match(LPAREN);
					{
					_loop107:
					do {
						if ((LA(1)==LPAREN)) {
							bindingSpec(LET);
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							break _loop107;
						}
						
					} while (true);
					}
					TokenAST tmp48_AST = null;
					if (inputState.guessing==0) {
						tmp48_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp48_AST);
					}
					match(RPAREN);
					if ( inputState.guessing==0 ) {
						pushScope(let_AST);
					}
					body();
					if (inputState.guessing==0) {
						b1_AST = (TokenAST)returnAST;
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						popScope(findEnd(b1_AST));
					}
					if ( inputState.guessing==0 ) {
						type = INODE_LET; name = "Let";
					}
					break;
				}
				case LETSTAR:
				{
					TokenAST tmp49_AST = null;
					if (inputState.guessing==0) {
						tmp49_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp49_AST);
					}
					match(LETSTAR);
					if ( inputState.guessing==0 ) {
						depth = 0;
					}
					lp1 = LT(1);
					if (inputState.guessing==0) {
						lp1_AST = (TokenAST)astFactory.create(lp1);
						astFactory.addASTChild(currentAST, lp1_AST);
					}
					match(LPAREN);
					{
					_loop109:
					do {
						if ((LA(1)==LPAREN)) {
							bindingSpec(LETSTAR);
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
							if ( inputState.guessing==0 ) {
								pushScope(lp1_AST); depth++;
							}
						}
						else {
							break _loop109;
						}
						
					} while (true);
					}
					TokenAST tmp50_AST = null;
					if (inputState.guessing==0) {
						tmp50_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp50_AST);
					}
					match(RPAREN);
					body();
					if (inputState.guessing==0) {
						b2_AST = (TokenAST)returnAST;
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						for (; depth>0; depth--) popScope(findEnd(b2_AST));
					}
					if ( inputState.guessing==0 ) {
						type = INODE_LETSTAR; name = "Let*";
					}
					break;
				}
				case LETREC:
				{
					TokenAST tmp51_AST = null;
					if (inputState.guessing==0) {
						tmp51_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp51_AST);
					}
					match(LETREC);
					lp2 = LT(1);
					if (inputState.guessing==0) {
						lp2_AST = (TokenAST)astFactory.create(lp2);
						astFactory.addASTChild(currentAST, lp2_AST);
					}
					match(LPAREN);
					if ( inputState.guessing==0 ) {
						pushScope(lp2_AST);
					}
					{
					_loop111:
					do {
						if ((LA(1)==LPAREN)) {
							bindingSpec(LETREC);
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							break _loop111;
						}
						
					} while (true);
					}
					TokenAST tmp52_AST = null;
					if (inputState.guessing==0) {
						tmp52_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp52_AST);
					}
					match(RPAREN);
					body();
					if (inputState.guessing==0) {
						b3_AST = (TokenAST)returnAST;
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						popScope(findEnd(b3_AST));
					}
					if ( inputState.guessing==0 ) {
						type = INODE_LETREC; name = "Letrec";
					}
					break;
				}
				case BEGIN:
				{
					TokenAST tmp53_AST = null;
					if (inputState.guessing==0) {
						tmp53_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp53_AST);
					}
					match(BEGIN);
					sequence();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						type = INODE_BLOCK; name = "Begin";
					}
					break;
				}
				case DO:
				{
					TokenAST tmp54_AST = null;
					if (inputState.guessing==0) {
						tmp54_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp54_AST);
					}
					match(DO);
					lp3 = LT(1);
					if (inputState.guessing==0) {
						lp3_AST = (TokenAST)astFactory.create(lp3);
						astFactory.addASTChild(currentAST, lp3_AST);
					}
					match(LPAREN);
					if ( inputState.guessing==0 ) {
						pushScope(lp3_AST);
					}
					{
					_loop113:
					do {
						if ((LA(1)==LPAREN)) {
							iterationSpec();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							break _loop113;
						}
						
					} while (true);
					}
					TokenAST tmp55_AST = null;
					if (inputState.guessing==0) {
						tmp55_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp55_AST);
					}
					match(RPAREN);
					TokenAST tmp56_AST = null;
					if (inputState.guessing==0) {
						tmp56_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp56_AST);
					}
					match(LPAREN);
					test();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					doResult();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp57_AST = null;
					if (inputState.guessing==0) {
						tmp57_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp57_AST);
					}
					match(RPAREN);
					{
					_loop115:
					do {
						if ((_tokenSet_0.member(LA(1)))) {
							command();
							if (inputState.guessing==0) {
								c1_AST = (TokenAST)returnAST;
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							break _loop115;
						}
						
					} while (true);
					}
					if ( inputState.guessing==0 ) {
						popScope(findEnd(c1_AST));
					}
					if ( inputState.guessing==0 ) {
						type = INODE_DO; name = "Do Iteration";
					}
					break;
				}
				case DELAY:
				{
					TokenAST tmp58_AST = null;
					if (inputState.guessing==0) {
						tmp58_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp58_AST);
					}
					match(DELAY);
					expression(null);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						type = INODE_DELAY; name = "Delay";
					}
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
				match(RPAREN);
				if ( inputState.guessing==0 ) {
					derivedExpression_AST = (TokenAST)currentAST.root;
					derivedExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(type,name)).add(derivedExpression_AST));
					currentAST.root = derivedExpression_AST;
					currentAST.child = derivedExpression_AST!=null &&derivedExpression_AST.getFirstChild()!=null ?
						derivedExpression_AST.getFirstChild() : derivedExpression_AST;
					currentAST.advanceChildToEnd();
				}
				derivedExpression_AST = (TokenAST)currentAST.root;
			}
			else if ((LA(1)==LPAREN||LA(1)==68) && (_tokenSet_8.member(LA(2)))) {
				quasiquotation();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				derivedExpression_AST = (TokenAST)currentAST.root;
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
		returnAST = derivedExpression_AST;
	}
	
	public final void lambdaExpression(
		Token name
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST lambdaExpression_AST = null;
		Token  begin = null;
		TokenAST begin_AST = null;
		Token  lam = null;
		TokenAST lam_AST = null;
		TokenAST b_AST = null;
		Token  end = null;
		TokenAST end_AST = null;
		
		try {      // for error handling
			begin = LT(1);
			if (inputState.guessing==0) {
				begin_AST = (TokenAST)astFactory.create(begin);
				astFactory.addASTChild(currentAST, begin_AST);
			}
			match(LPAREN);
			lam = LT(1);
			if (inputState.guessing==0) {
				lam_AST = (TokenAST)astFactory.create(lam);
				astFactory.addASTChild(currentAST, lam_AST);
			}
			match(LAMBDA);
			if ( inputState.guessing==0 ) {
				pushScope(lam_AST);
			}
			formals();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			body();
			if (inputState.guessing==0) {
				b_AST = (TokenAST)returnAST;
				astFactory.addASTChild(currentAST, returnAST);
			}
			end = LT(1);
			if (inputState.guessing==0) {
				end_AST = (TokenAST)astFactory.create(end);
				astFactory.addASTChild(currentAST, end_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				popScope(end_AST);
			}
			if ( inputState.guessing==0 ) {
				lambdaExpression_AST = (TokenAST)currentAST.root;
				lambdaExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_LAMBDA,"Lambda Expression")).add(lambdaExpression_AST));
					  if (name != null) defineBlock(name, begin, end);
				currentAST.root = lambdaExpression_AST;
				currentAST.child = lambdaExpression_AST!=null &&lambdaExpression_AST.getFirstChild()!=null ?
					lambdaExpression_AST.getFirstChild() : lambdaExpression_AST;
				currentAST.advanceChildToEnd();
			}
			lambdaExpression_AST = (TokenAST)currentAST.root;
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
		returnAST = lambdaExpression_AST;
	}
	
	public final void conditional() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST conditional_AST = null;
		
		try {      // for error handling
			TokenAST tmp60_AST = null;
			if (inputState.guessing==0) {
				tmp60_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp60_AST);
			}
			match(LPAREN);
			TokenAST tmp61_AST = null;
			if (inputState.guessing==0) {
				tmp61_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp61_AST);
			}
			match(IF);
			test();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			consequent();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			alternate();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			TokenAST tmp62_AST = null;
			if (inputState.guessing==0) {
				tmp62_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp62_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				conditional_AST = (TokenAST)currentAST.root;
				conditional_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_COND,"If Conditional")).add(conditional_AST));
				currentAST.root = conditional_AST;
				currentAST.child = conditional_AST!=null &&conditional_AST.getFirstChild()!=null ?
					conditional_AST.getFirstChild() : conditional_AST;
				currentAST.advanceChildToEnd();
			}
			conditional_AST = (TokenAST)currentAST.root;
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
		returnAST = conditional_AST;
	}
	
	public final void assignment() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST assignment_AST = null;
		Token id = null;
		
		try {      // for error handling
			TokenAST tmp63_AST = null;
			if (inputState.guessing==0) {
				tmp63_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp63_AST);
			}
			match(LPAREN);
			TokenAST tmp64_AST = null;
			if (inputState.guessing==0) {
				tmp64_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp64_AST);
			}
			match(SET);
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				reference(id);
			}
			expression(null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			TokenAST tmp65_AST = null;
			if (inputState.guessing==0) {
				tmp65_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp65_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				assignment_AST = (TokenAST)currentAST.root;
				assignment_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_SET,"Assignment")).add(assignment_AST));
				currentAST.root = assignment_AST;
				currentAST.child = assignment_AST!=null &&assignment_AST.getFirstChild()!=null ?
					assignment_AST.getFirstChild() : assignment_AST;
				currentAST.advanceChildToEnd();
			}
			assignment_AST = (TokenAST)currentAST.root;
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
		returnAST = assignment_AST;
	}
	
	public final void macroBlock() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST macroBlock_AST = null;
		Token  rp = null;
		TokenAST rp_AST = null;
		Token  rp1 = null;
		TokenAST rp1_AST = null;
		Token  lp = null;
		TokenAST lp_AST = null;
		Token  rp2 = null;
		TokenAST rp2_AST = null;
		
		try {      // for error handling
			{
			if ((LA(1)==LPAREN) && (LA(2)==LET_SYNTAX)) {
				TokenAST tmp66_AST = null;
				if (inputState.guessing==0) {
					tmp66_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp66_AST);
				}
				match(LPAREN);
				TokenAST tmp67_AST = null;
				if (inputState.guessing==0) {
					tmp67_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp67_AST);
				}
				match(LET_SYNTAX);
				TokenAST tmp68_AST = null;
				if (inputState.guessing==0) {
					tmp68_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp68_AST);
				}
				match(LPAREN);
				{
				_loop134:
				do {
					if ((LA(1)==LPAREN)) {
						syntaxSpec();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						break _loop134;
					}
					
				} while (true);
				}
				rp = LT(1);
				if (inputState.guessing==0) {
					rp_AST = (TokenAST)astFactory.create(rp);
					astFactory.addASTChild(currentAST, rp_AST);
				}
				match(RPAREN);
				if ( inputState.guessing==0 ) {
					pushScope(rp_AST);
				}
				body();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				rp1 = LT(1);
				if (inputState.guessing==0) {
					rp1_AST = (TokenAST)astFactory.create(rp1);
					astFactory.addASTChild(currentAST, rp1_AST);
				}
				match(RPAREN);
				if ( inputState.guessing==0 ) {
					popScope(rp1_AST);
				}
			}
			else if ((LA(1)==LPAREN) && (LA(2)==LETREC_SYNTAX)) {
				TokenAST tmp69_AST = null;
				if (inputState.guessing==0) {
					tmp69_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp69_AST);
				}
				match(LPAREN);
				TokenAST tmp70_AST = null;
				if (inputState.guessing==0) {
					tmp70_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp70_AST);
				}
				match(LETREC_SYNTAX);
				lp = LT(1);
				if (inputState.guessing==0) {
					lp_AST = (TokenAST)astFactory.create(lp);
					astFactory.addASTChild(currentAST, lp_AST);
				}
				match(LPAREN);
				if ( inputState.guessing==0 ) {
					pushScope(lp_AST);
				}
				{
				_loop136:
				do {
					if ((LA(1)==LPAREN)) {
						syntaxSpecRec();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						break _loop136;
					}
					
				} while (true);
				}
				TokenAST tmp71_AST = null;
				if (inputState.guessing==0) {
					tmp71_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp71_AST);
				}
				match(RPAREN);
				body();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				rp2 = LT(1);
				if (inputState.guessing==0) {
					rp2_AST = (TokenAST)astFactory.create(rp2);
					astFactory.addASTChild(currentAST, rp2_AST);
				}
				match(RPAREN);
				if ( inputState.guessing==0 ) {
					popScope(rp2_AST);
				}
			}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			
			}
			if ( inputState.guessing==0 ) {
				macroBlock_AST = (TokenAST)currentAST.root;
				macroBlock_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_MACRO_BLOCK,"LET_SYNTAX")).add(macroBlock_AST));
				currentAST.root = macroBlock_AST;
				currentAST.child = macroBlock_AST!=null &&macroBlock_AST.getFirstChild()!=null ?
					macroBlock_AST.getFirstChild() : macroBlock_AST;
				currentAST.advanceChildToEnd();
			}
			macroBlock_AST = (TokenAST)currentAST.root;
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
		returnAST = macroBlock_AST;
	}
	
	public final void procedureCall() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST procedureCall_AST = null;
		
		try {      // for error handling
			TokenAST tmp72_AST = null;
			if (inputState.guessing==0) {
				tmp72_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp72_AST);
			}
			match(LPAREN);
			operator();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop68:
			do {
				if ((_tokenSet_0.member(LA(1)))) {
					operand();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop68;
				}
				
			} while (true);
			}
			TokenAST tmp73_AST = null;
			if (inputState.guessing==0) {
				tmp73_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp73_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				procedureCall_AST = (TokenAST)currentAST.root;
				procedureCall_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_CALL,"Procedure Call")).add(procedureCall_AST));
				currentAST.root = procedureCall_AST;
				currentAST.child = procedureCall_AST!=null &&procedureCall_AST.getFirstChild()!=null ?
					procedureCall_AST.getFirstChild() : procedureCall_AST;
				currentAST.advanceChildToEnd();
			}
			procedureCall_AST = (TokenAST)currentAST.root;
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
		returnAST = procedureCall_AST;
	}
	
	public final void quotation() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST quotation_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case 69:
			{
				TokenAST tmp74_AST = null;
				if (inputState.guessing==0) {
					tmp74_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp74_AST);
				}
				match(69);
				datum();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LPAREN:
			{
				TokenAST tmp75_AST = null;
				if (inputState.guessing==0) {
					tmp75_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp75_AST);
				}
				match(LPAREN);
				TokenAST tmp76_AST = null;
				if (inputState.guessing==0) {
					tmp76_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp76_AST);
				}
				match(QUOTE);
				datum();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp77_AST = null;
				if (inputState.guessing==0) {
					tmp77_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp77_AST);
				}
				match(RPAREN);
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				quotation_AST = (TokenAST)currentAST.root;
				quotation_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_QUOTATION,"Quotation")).add(quotation_AST));
				currentAST.root = quotation_AST;
				currentAST.child = quotation_AST!=null &&quotation_AST.getFirstChild()!=null ?
					quotation_AST.getFirstChild() : quotation_AST;
				currentAST.advanceChildToEnd();
			}
			quotation_AST = (TokenAST)currentAST.root;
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
		returnAST = quotation_AST;
	}
	
	public final void selfEvaluating() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST selfEvaluating_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case BOOLEAN:
			{
				TokenAST tmp78_AST = null;
				if (inputState.guessing==0) {
					tmp78_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp78_AST);
				}
				match(BOOLEAN);
				break;
			}
			case NUMBER:
			{
				TokenAST tmp79_AST = null;
				if (inputState.guessing==0) {
					tmp79_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp79_AST);
				}
				match(NUMBER);
				break;
			}
			case CHARACTER:
			{
				TokenAST tmp80_AST = null;
				if (inputState.guessing==0) {
					tmp80_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp80_AST);
				}
				match(CHARACTER);
				break;
			}
			case STRING:
			{
				TokenAST tmp81_AST = null;
				if (inputState.guessing==0) {
					tmp81_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp81_AST);
				}
				match(STRING);
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				selfEvaluating_AST = (TokenAST)currentAST.root;
				selfEvaluating_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_CONSTANT,"Constant")).add(selfEvaluating_AST));
				currentAST.root = selfEvaluating_AST;
				currentAST.child = selfEvaluating_AST!=null &&selfEvaluating_AST.getFirstChild()!=null ?
					selfEvaluating_AST.getFirstChild() : selfEvaluating_AST;
				currentAST.advanceChildToEnd();
			}
			selfEvaluating_AST = (TokenAST)currentAST.root;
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
		returnAST = selfEvaluating_AST;
	}
	
	public final void datum() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST datum_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			case BOOLEAN:
			case NUMBER:
			case CHARACTER:
			case STRING:
			case IDENTIFIER:
			{
				simpleDatum();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				datum_AST = (TokenAST)currentAST.root;
				break;
			}
			case LPAREN:
			case 68:
			case 69:
			case 70:
			case 71:
			{
				compoundDatum();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				datum_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_7);
			} else {
			  throw ex;
			}
		}
		returnAST = datum_AST;
	}
	
	public final void operator() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST operator_AST = null;
		
		try {      // for error handling
			expression(null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			operator_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_14);
			} else {
			  throw ex;
			}
		}
		returnAST = operator_AST;
	}
	
	public final void operand() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST operand_AST = null;
		
		try {      // for error handling
			expression(null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			operand_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_14);
			} else {
			  throw ex;
			}
		}
		returnAST = operand_AST;
	}
	
	public final void formals() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST formals_AST = null;
		Token id = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LPAREN:
			{
				TokenAST tmp82_AST = null;
				if (inputState.guessing==0) {
					tmp82_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp82_AST);
				}
				match(LPAREN);
				{
				switch ( LA(1)) {
				case ELSE:
				case ARROW:
				case DEFINE:
				case UNQUOTE:
				case UNQUOTE_SPLICING:
				case QUOTE:
				case LAMBDA:
				case IF:
				case SET:
				case BEGIN:
				case COND:
				case AND:
				case OR:
				case CASE:
				case LET:
				case LETREC:
				case LETSTAR:
				case DO:
				case DELAY:
				case QUASIQUOTE:
				case IDENTIFIER:
				{
					{
					int _cnt75=0;
					_loop75:
					do {
						if ((_tokenSet_5.member(LA(1)))) {
							id=identifier();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
							if ( inputState.guessing==0 ) {
								defineVariable(id);
							}
						}
						else {
							if ( _cnt75>=1 ) { break _loop75; } else {throw new NoViableAltException(LT(1), getFilename());}
						}
						
						_cnt75++;
					} while (true);
					}
					{
					switch ( LA(1)) {
					case 67:
					{
						TokenAST tmp83_AST = null;
						if (inputState.guessing==0) {
							tmp83_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp83_AST);
						}
						match(67);
						id=identifier();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						if ( inputState.guessing==0 ) {
							defineVariable(id);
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
				TokenAST tmp84_AST = null;
				if (inputState.guessing==0) {
					tmp84_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp84_AST);
				}
				match(RPAREN);
				formals_AST = (TokenAST)currentAST.root;
				break;
			}
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			case IDENTIFIER:
			{
				id=identifier();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					defineVariable(id);
				}
				formals_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_0);
			} else {
			  throw ex;
			}
		}
		returnAST = formals_AST;
	}
	
	public final void sequence() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST sequence_AST = null;
		
		try {      // for error handling
			{
			int _cnt82=0;
			_loop82:
			do {
				boolean synPredMatched81 = false;
				if (((LA(1)==LPAREN) && (LA(2)==DEFINE))) {
					int _m81 = mark();
					synPredMatched81 = true;
					inputState.guessing++;
					try {
						{
						match(LPAREN);
						match(DEFINE);
						}
					}
					catch (RecognitionException pe) {
						synPredMatched81 = false;
					}
					rewind(_m81);
					inputState.guessing--;
				}
				if ( synPredMatched81 ) {
					definition();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else if ((_tokenSet_0.member(LA(1))) && (_tokenSet_15.member(LA(2)))) {
					command();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					if ( _cnt82>=1 ) { break _loop82; } else {throw new NoViableAltException(LT(1), getFilename());}
				}
				
				_cnt82++;
			} while (true);
			}
			sequence_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_9);
			} else {
			  throw ex;
			}
		}
		returnAST = sequence_AST;
	}
	
	public final void test() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST test_AST = null;
		
		try {      // for error handling
			expression(null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			test_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_14);
			} else {
			  throw ex;
			}
		}
		returnAST = test_AST;
	}
	
	public final void consequent() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST consequent_AST = null;
		
		try {      // for error handling
			expression(null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			consequent_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_14);
			} else {
			  throw ex;
			}
		}
		returnAST = consequent_AST;
	}
	
	public final void alternate() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST alternate_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			case LPAREN:
			case 68:
			case 69:
			case BOOLEAN:
			case NUMBER:
			case CHARACTER:
			case STRING:
			case IDENTIFIER:
			{
				expression(null);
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
			alternate_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_9);
			} else {
			  throw ex;
			}
		}
		returnAST = alternate_AST;
	}
	
	public final void condClause() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST condClause_AST = null;
		
		try {      // for error handling
			TokenAST tmp85_AST = null;
			if (inputState.guessing==0) {
				tmp85_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp85_AST);
			}
			match(LPAREN);
			test();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			boolean synPredMatched119 = false;
			if (((LA(1)==ARROW) && (_tokenSet_0.member(LA(2))))) {
				int _m119 = mark();
				synPredMatched119 = true;
				inputState.guessing++;
				try {
					{
					match(ARROW);
					}
				}
				catch (RecognitionException pe) {
					synPredMatched119 = false;
				}
				rewind(_m119);
				inputState.guessing--;
			}
			if ( synPredMatched119 ) {
				TokenAST tmp86_AST = null;
				if (inputState.guessing==0) {
					tmp86_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp86_AST);
				}
				match(ARROW);
				recipient();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
			}
			else if ((_tokenSet_0.member(LA(1))) && (_tokenSet_15.member(LA(2)))) {
				sequence();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
			}
			else if ((LA(1)==RPAREN)) {
			}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			
			}
			TokenAST tmp87_AST = null;
			if (inputState.guessing==0) {
				tmp87_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp87_AST);
			}
			match(RPAREN);
			condClause_AST = (TokenAST)currentAST.root;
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
		returnAST = condClause_AST;
	}
	
	public final void caseClause() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST caseClause_AST = null;
		
		try {      // for error handling
			TokenAST tmp88_AST = null;
			if (inputState.guessing==0) {
				tmp88_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp88_AST);
			}
			match(LPAREN);
			TokenAST tmp89_AST = null;
			if (inputState.guessing==0) {
				tmp89_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp89_AST);
			}
			match(LPAREN);
			{
			_loop123:
			do {
				if ((_tokenSet_8.member(LA(1)))) {
					datum();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop123;
				}
				
			} while (true);
			}
			TokenAST tmp90_AST = null;
			if (inputState.guessing==0) {
				tmp90_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp90_AST);
			}
			match(RPAREN);
			sequence();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			TokenAST tmp91_AST = null;
			if (inputState.guessing==0) {
				tmp91_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp91_AST);
			}
			match(RPAREN);
			caseClause_AST = (TokenAST)currentAST.root;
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
		returnAST = caseClause_AST;
	}
	
	public final void bindingSpec(
		int letType
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST bindingSpec_AST = null;
		Token  begin = null;
		TokenAST begin_AST = null;
		TokenAST ex_AST = null;
		Token  end = null;
		TokenAST end_AST = null;
		Token id = null;
		
		try {      // for error handling
			begin = LT(1);
			if (inputState.guessing==0) {
				begin_AST = (TokenAST)astFactory.create(begin);
				astFactory.addASTChild(currentAST, begin_AST);
			}
			match(LPAREN);
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			expression(null);
			if (inputState.guessing==0) {
				ex_AST = (TokenAST)returnAST;
				astFactory.addASTChild(currentAST, returnAST);
			}
			end = LT(1);
			if (inputState.guessing==0) {
				end_AST = (TokenAST)astFactory.create(end);
				astFactory.addASTChild(currentAST, end_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				if (letType != LETREC) defineInNextScope(id);
					  else defineVariable(id);
					  defineBlock(id , begin, end);
					
			}
			bindingSpec_AST = (TokenAST)currentAST.root;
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
		returnAST = bindingSpec_AST;
	}
	
	public final void iterationSpec() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST iterationSpec_AST = null;
		Token id = null;
		
		try {      // for error handling
			TokenAST tmp92_AST = null;
			if (inputState.guessing==0) {
				tmp92_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp92_AST);
			}
			match(LPAREN);
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				defineVariable(id);
			}
			init();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			switch ( LA(1)) {
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			case LPAREN:
			case 68:
			case 69:
			case BOOLEAN:
			case NUMBER:
			case CHARACTER:
			case STRING:
			case IDENTIFIER:
			{
				step();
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
			TokenAST tmp93_AST = null;
			if (inputState.guessing==0) {
				tmp93_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp93_AST);
			}
			match(RPAREN);
			iterationSpec_AST = (TokenAST)currentAST.root;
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
		returnAST = iterationSpec_AST;
	}
	
	public final void doResult() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST doResult_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			case LPAREN:
			case 68:
			case 69:
			case BOOLEAN:
			case NUMBER:
			case CHARACTER:
			case STRING:
			case IDENTIFIER:
			{
				sequence();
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
			doResult_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_9);
			} else {
			  throw ex;
			}
		}
		returnAST = doResult_AST;
	}
	
	public final void recipient() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST recipient_AST = null;
		
		try {      // for error handling
			expression(null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			recipient_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_9);
			} else {
			  throw ex;
			}
		}
		returnAST = recipient_AST;
	}
	
	public final void init() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST init_AST = null;
		
		try {      // for error handling
			expression(null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			init_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_14);
			} else {
			  throw ex;
			}
		}
		returnAST = init_AST;
	}
	
	public final void step() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST step_AST = null;
		
		try {      // for error handling
			expression(null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			step_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_9);
			} else {
			  throw ex;
			}
		}
		returnAST = step_AST;
	}
	
	public final void syntaxSpec() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST syntaxSpec_AST = null;
		Token  begin = null;
		TokenAST begin_AST = null;
		TokenAST b_AST = null;
		Token  end = null;
		TokenAST end_AST = null;
		Token id = null;
		
		try {      // for error handling
			begin = LT(1);
			if (inputState.guessing==0) {
				begin_AST = (TokenAST)astFactory.create(begin);
				astFactory.addASTChild(currentAST, begin_AST);
			}
			match(LPAREN);
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				defineInNextScope(id);
			}
			transformerSpec(null);
			if (inputState.guessing==0) {
				b_AST = (TokenAST)returnAST;
				astFactory.addASTChild(currentAST, returnAST);
			}
			end = LT(1);
			if (inputState.guessing==0) {
				end_AST = (TokenAST)astFactory.create(end);
				astFactory.addASTChild(currentAST, end_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				defineBlock(id, begin, end);
			}
			syntaxSpec_AST = (TokenAST)currentAST.root;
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
		returnAST = syntaxSpec_AST;
	}
	
	public final void syntaxSpecRec() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST syntaxSpecRec_AST = null;
		Token  begin = null;
		TokenAST begin_AST = null;
		TokenAST b_AST = null;
		Token  end = null;
		TokenAST end_AST = null;
		Token id = null;
		
		try {      // for error handling
			begin = LT(1);
			if (inputState.guessing==0) {
				begin_AST = (TokenAST)astFactory.create(begin);
				astFactory.addASTChild(currentAST, begin_AST);
			}
			match(LPAREN);
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				defineVariable(id);
			}
			transformerSpec(null);
			if (inputState.guessing==0) {
				b_AST = (TokenAST)returnAST;
				astFactory.addASTChild(currentAST, returnAST);
			}
			end = LT(1);
			if (inputState.guessing==0) {
				end_AST = (TokenAST)astFactory.create(end);
				astFactory.addASTChild(currentAST, end_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				defineBlock(id, begin, end);
			}
			syntaxSpecRec_AST = (TokenAST)currentAST.root;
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
		returnAST = syntaxSpecRec_AST;
	}
	
	public final void syntaxRule() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST syntaxRule_AST = null;
		Token  lp = null;
		TokenAST lp_AST = null;
		Token  rp = null;
		TokenAST rp_AST = null;
		
		try {      // for error handling
			lp = LT(1);
			if (inputState.guessing==0) {
				lp_AST = (TokenAST)astFactory.create(lp);
				astFactory.addASTChild(currentAST, lp_AST);
			}
			match(LPAREN);
			if ( inputState.guessing==0 ) {
				pushScope(lp_AST);
			}
			pattern();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			template();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			rp = LT(1);
			if (inputState.guessing==0) {
				rp_AST = (TokenAST)astFactory.create(rp);
				astFactory.addASTChild(currentAST, rp_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				popScope(rp_AST);
			}
			if ( inputState.guessing==0 ) {
				syntaxRule_AST = (TokenAST)currentAST.root;
				syntaxRule_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_SYNTAX_RULE,"SyntaxRule")).add(syntaxRule_AST));
				currentAST.root = syntaxRule_AST;
				currentAST.child = syntaxRule_AST!=null &&syntaxRule_AST.getFirstChild()!=null ?
					syntaxRule_AST.getFirstChild() : syntaxRule_AST;
				currentAST.advanceChildToEnd();
			}
			syntaxRule_AST = (TokenAST)currentAST.root;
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
		returnAST = syntaxRule_AST;
	}
	
	public final void pattern() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST pattern_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			case IDENTIFIER:
			{
				patternIdentifier(true);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				pattern_AST = (TokenAST)currentAST.root;
				break;
			}
			case LPAREN:
			{
				TokenAST tmp94_AST = null;
				if (inputState.guessing==0) {
					tmp94_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp94_AST);
				}
				match(LPAREN);
				{
				switch ( LA(1)) {
				case ELSE:
				case ARROW:
				case DEFINE:
				case UNQUOTE:
				case UNQUOTE_SPLICING:
				case QUOTE:
				case LAMBDA:
				case IF:
				case SET:
				case BEGIN:
				case COND:
				case AND:
				case OR:
				case CASE:
				case LET:
				case LETREC:
				case LETSTAR:
				case DO:
				case DELAY:
				case QUASIQUOTE:
				case LPAREN:
				case 70:
				case BOOLEAN:
				case NUMBER:
				case CHARACTER:
				case STRING:
				case IDENTIFIER:
				{
					{
					int _cnt148=0;
					_loop148:
					do {
						if ((_tokenSet_17.member(LA(1)))) {
							pattern();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							if ( _cnt148>=1 ) { break _loop148; } else {throw new NoViableAltException(LT(1), getFilename());}
						}
						
						_cnt148++;
					} while (true);
					}
					{
					switch ( LA(1)) {
					case 67:
					{
						TokenAST tmp95_AST = null;
						if (inputState.guessing==0) {
							tmp95_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp95_AST);
						}
						match(67);
						pattern();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						break;
					}
					case ELLIPSIS:
					{
						TokenAST tmp96_AST = null;
						if (inputState.guessing==0) {
							tmp96_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp96_AST);
						}
						match(ELLIPSIS);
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
				TokenAST tmp97_AST = null;
				if (inputState.guessing==0) {
					tmp97_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp97_AST);
				}
				match(RPAREN);
				pattern_AST = (TokenAST)currentAST.root;
				break;
			}
			case 70:
			{
				TokenAST tmp98_AST = null;
				if (inputState.guessing==0) {
					tmp98_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp98_AST);
				}
				match(70);
				{
				switch ( LA(1)) {
				case ELSE:
				case ARROW:
				case DEFINE:
				case UNQUOTE:
				case UNQUOTE_SPLICING:
				case QUOTE:
				case LAMBDA:
				case IF:
				case SET:
				case BEGIN:
				case COND:
				case AND:
				case OR:
				case CASE:
				case LET:
				case LETREC:
				case LETSTAR:
				case DO:
				case DELAY:
				case QUASIQUOTE:
				case LPAREN:
				case 70:
				case BOOLEAN:
				case NUMBER:
				case CHARACTER:
				case STRING:
				case IDENTIFIER:
				{
					{
					int _cnt152=0;
					_loop152:
					do {
						if ((_tokenSet_17.member(LA(1)))) {
							pattern();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							if ( _cnt152>=1 ) { break _loop152; } else {throw new NoViableAltException(LT(1), getFilename());}
						}
						
						_cnt152++;
					} while (true);
					}
					{
					switch ( LA(1)) {
					case ELLIPSIS:
					{
						TokenAST tmp99_AST = null;
						if (inputState.guessing==0) {
							tmp99_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp99_AST);
						}
						match(ELLIPSIS);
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
				TokenAST tmp100_AST = null;
				if (inputState.guessing==0) {
					tmp100_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp100_AST);
				}
				match(RPAREN);
				pattern_AST = (TokenAST)currentAST.root;
				break;
			}
			case BOOLEAN:
			case NUMBER:
			case CHARACTER:
			case STRING:
			{
				patternDatum();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				pattern_AST = (TokenAST)currentAST.root;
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
		returnAST = pattern_AST;
	}
	
	public final void template() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST template_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			case IDENTIFIER:
			{
				patternIdentifier(false);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				template_AST = (TokenAST)currentAST.root;
				break;
			}
			case LPAREN:
			{
				TokenAST tmp101_AST = null;
				if (inputState.guessing==0) {
					tmp101_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp101_AST);
				}
				match(LPAREN);
				{
				switch ( LA(1)) {
				case ELSE:
				case ARROW:
				case DEFINE:
				case UNQUOTE:
				case UNQUOTE_SPLICING:
				case QUOTE:
				case LAMBDA:
				case IF:
				case SET:
				case BEGIN:
				case COND:
				case AND:
				case OR:
				case CASE:
				case LET:
				case LETREC:
				case LETSTAR:
				case DO:
				case DELAY:
				case QUASIQUOTE:
				case LPAREN:
				case 69:
				case 70:
				case BOOLEAN:
				case NUMBER:
				case CHARACTER:
				case STRING:
				case IDENTIFIER:
				{
					{
					int _cnt158=0;
					_loop158:
					do {
						if ((_tokenSet_19.member(LA(1)))) {
							templateElement();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							if ( _cnt158>=1 ) { break _loop158; } else {throw new NoViableAltException(LT(1), getFilename());}
						}
						
						_cnt158++;
					} while (true);
					}
					{
					switch ( LA(1)) {
					case 67:
					{
						TokenAST tmp102_AST = null;
						if (inputState.guessing==0) {
							tmp102_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp102_AST);
						}
						match(67);
						template();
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
				TokenAST tmp103_AST = null;
				if (inputState.guessing==0) {
					tmp103_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp103_AST);
				}
				match(RPAREN);
				template_AST = (TokenAST)currentAST.root;
				break;
			}
			case 69:
			{
				TokenAST tmp104_AST = null;
				if (inputState.guessing==0) {
					tmp104_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp104_AST);
				}
				match(69);
				TokenAST tmp105_AST = null;
				if (inputState.guessing==0) {
					tmp105_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp105_AST);
				}
				match(LPAREN);
				{
				switch ( LA(1)) {
				case ELSE:
				case ARROW:
				case DEFINE:
				case UNQUOTE:
				case UNQUOTE_SPLICING:
				case QUOTE:
				case LAMBDA:
				case IF:
				case SET:
				case BEGIN:
				case COND:
				case AND:
				case OR:
				case CASE:
				case LET:
				case LETREC:
				case LETSTAR:
				case DO:
				case DELAY:
				case QUASIQUOTE:
				case LPAREN:
				case 69:
				case 70:
				case BOOLEAN:
				case NUMBER:
				case CHARACTER:
				case STRING:
				case IDENTIFIER:
				{
					{
					int _cnt162=0;
					_loop162:
					do {
						if ((_tokenSet_19.member(LA(1)))) {
							templateElement();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							if ( _cnt162>=1 ) { break _loop162; } else {throw new NoViableAltException(LT(1), getFilename());}
						}
						
						_cnt162++;
					} while (true);
					}
					{
					switch ( LA(1)) {
					case 67:
					{
						TokenAST tmp106_AST = null;
						if (inputState.guessing==0) {
							tmp106_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp106_AST);
						}
						match(67);
						template();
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
				TokenAST tmp107_AST = null;
				if (inputState.guessing==0) {
					tmp107_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp107_AST);
				}
				match(RPAREN);
				template_AST = (TokenAST)currentAST.root;
				break;
			}
			case 70:
			{
				TokenAST tmp108_AST = null;
				if (inputState.guessing==0) {
					tmp108_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp108_AST);
				}
				match(70);
				{
				_loop165:
				do {
					if ((_tokenSet_19.member(LA(1)))) {
						templateElement();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						break _loop165;
					}
					
				} while (true);
				}
				TokenAST tmp109_AST = null;
				if (inputState.guessing==0) {
					tmp109_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp109_AST);
				}
				match(RPAREN);
				template_AST = (TokenAST)currentAST.root;
				break;
			}
			case BOOLEAN:
			case NUMBER:
			case CHARACTER:
			case STRING:
			{
				templateDatum();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				template_AST = (TokenAST)currentAST.root;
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
		returnAST = template_AST;
	}
	
	public final void patternIdentifier(
		boolean defining
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST patternIdentifier_AST = null;
		Token id = null;
		
		try {      // for error handling
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				if (defining) defineVariable(id); else reference(id);
			}
			patternIdentifier_AST = (TokenAST)currentAST.root;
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
		returnAST = patternIdentifier_AST;
	}
	
	public final void patternDatum() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST patternDatum_AST = null;
		
		try {      // for error handling
			selfEvaluating();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			patternDatum_AST = (TokenAST)currentAST.root;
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
		returnAST = patternDatum_AST;
	}
	
	public final void templateElement() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST templateElement_AST = null;
		
		try {      // for error handling
			template();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			switch ( LA(1)) {
			case ELLIPSIS:
			{
				TokenAST tmp110_AST = null;
				if (inputState.guessing==0) {
					tmp110_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp110_AST);
				}
				match(ELLIPSIS);
				break;
			}
			case ELSE:
			case ARROW:
			case DEFINE:
			case UNQUOTE:
			case UNQUOTE_SPLICING:
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			case LPAREN:
			case RPAREN:
			case 67:
			case 69:
			case 70:
			case BOOLEAN:
			case NUMBER:
			case CHARACTER:
			case STRING:
			case IDENTIFIER:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			templateElement_AST = (TokenAST)currentAST.root;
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
		returnAST = templateElement_AST;
	}
	
	public final void templateDatum() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST templateDatum_AST = null;
		
		try {      // for error handling
			patternDatum();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			templateDatum_AST = (TokenAST)currentAST.root;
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
		returnAST = templateDatum_AST;
	}
	
	public final void compoundDatum() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST compoundDatum_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LPAREN:
			case 68:
			case 69:
			case 71:
			{
				list();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				compoundDatum_AST = (TokenAST)currentAST.root;
				break;
			}
			case 70:
			{
				vector();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				compoundDatum_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_7);
			} else {
			  throw ex;
			}
		}
		returnAST = compoundDatum_AST;
	}
	
	public final void list() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST list_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LPAREN:
			{
				TokenAST tmp111_AST = null;
				if (inputState.guessing==0) {
					tmp111_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp111_AST);
				}
				match(LPAREN);
				{
				switch ( LA(1)) {
				case ELSE:
				case ARROW:
				case DEFINE:
				case UNQUOTE:
				case UNQUOTE_SPLICING:
				case QUOTE:
				case LAMBDA:
				case IF:
				case SET:
				case BEGIN:
				case COND:
				case AND:
				case OR:
				case CASE:
				case LET:
				case LETREC:
				case LETSTAR:
				case DO:
				case DELAY:
				case QUASIQUOTE:
				case LPAREN:
				case 68:
				case 69:
				case 70:
				case 71:
				case BOOLEAN:
				case NUMBER:
				case CHARACTER:
				case STRING:
				case IDENTIFIER:
				{
					{
					int _cnt177=0;
					_loop177:
					do {
						if ((_tokenSet_8.member(LA(1)))) {
							datum();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
						}
						else {
							if ( _cnt177>=1 ) { break _loop177; } else {throw new NoViableAltException(LT(1), getFilename());}
						}
						
						_cnt177++;
					} while (true);
					}
					{
					switch ( LA(1)) {
					case 67:
					{
						TokenAST tmp112_AST = null;
						if (inputState.guessing==0) {
							tmp112_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp112_AST);
						}
						match(67);
						datum();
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
				TokenAST tmp113_AST = null;
				if (inputState.guessing==0) {
					tmp113_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp113_AST);
				}
				match(RPAREN);
				if ( inputState.guessing==0 ) {
					list_AST = (TokenAST)currentAST.root;
					list_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_LIST,"List")).add(list_AST));
					currentAST.root = list_AST;
					currentAST.child = list_AST!=null &&list_AST.getFirstChild()!=null ?
						list_AST.getFirstChild() : list_AST;
					currentAST.advanceChildToEnd();
				}
				list_AST = (TokenAST)currentAST.root;
				break;
			}
			case 68:
			case 69:
			case 71:
			{
				abbrevPrefix();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				datum();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				list_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_7);
			} else {
			  throw ex;
			}
		}
		returnAST = list_AST;
	}
	
	public final void vector() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST vector_AST = null;
		
		try {      // for error handling
			TokenAST tmp114_AST = null;
			if (inputState.guessing==0) {
				tmp114_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp114_AST);
			}
			match(70);
			{
			_loop182:
			do {
				if ((_tokenSet_8.member(LA(1)))) {
					datum();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop182;
				}
				
			} while (true);
			}
			TokenAST tmp115_AST = null;
			if (inputState.guessing==0) {
				tmp115_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp115_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				vector_AST = (TokenAST)currentAST.root;
				vector_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_VECTOR,"Vector")).add(vector_AST));
				currentAST.root = vector_AST;
				currentAST.child = vector_AST!=null &&vector_AST.getFirstChild()!=null ?
					vector_AST.getFirstChild() : vector_AST;
				currentAST.advanceChildToEnd();
			}
			vector_AST = (TokenAST)currentAST.root;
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
		returnAST = vector_AST;
	}
	
	public final void abbrevPrefix() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST abbrevPrefix_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case 69:
			{
				TokenAST tmp116_AST = null;
				if (inputState.guessing==0) {
					tmp116_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp116_AST);
				}
				match(69);
				abbrevPrefix_AST = (TokenAST)currentAST.root;
				break;
			}
			case 68:
			{
				TokenAST tmp117_AST = null;
				if (inputState.guessing==0) {
					tmp117_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp117_AST);
				}
				match(68);
				abbrevPrefix_AST = (TokenAST)currentAST.root;
				break;
			}
			default:
				if ((LA(1)==71) && (_tokenSet_8.member(LA(2)))) {
					TokenAST tmp118_AST = null;
					if (inputState.guessing==0) {
						tmp118_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp118_AST);
					}
					match(71);
					abbrevPrefix_AST = (TokenAST)currentAST.root;
				}
				else if ((LA(1)==71) && (LA(2)==72)) {
					TokenAST tmp119_AST = null;
					if (inputState.guessing==0) {
						tmp119_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp119_AST);
					}
					match(71);
					TokenAST tmp120_AST = null;
					if (inputState.guessing==0) {
						tmp120_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp120_AST);
					}
					match(72);
					abbrevPrefix_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_8);
			} else {
			  throw ex;
			}
		}
		returnAST = abbrevPrefix_AST;
	}
	
	public final Token  syntacticKeyword() throws RecognitionException, TokenStreamException {
		Token t;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST syntacticKeyword_AST = null;
		Token  e = null;
		TokenAST e_AST = null;
		Token  a = null;
		TokenAST a_AST = null;
		Token  d = null;
		TokenAST d_AST = null;
		Token  u1 = null;
		TokenAST u1_AST = null;
		Token  u2 = null;
		TokenAST u2_AST = null;
		t = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case QUOTE:
			case LAMBDA:
			case IF:
			case SET:
			case BEGIN:
			case COND:
			case AND:
			case OR:
			case CASE:
			case LET:
			case LETREC:
			case LETSTAR:
			case DO:
			case DELAY:
			case QUASIQUOTE:
			{
				t=expressionKeyword();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				syntacticKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case ELSE:
			{
				e = LT(1);
				if (inputState.guessing==0) {
					e_AST = (TokenAST)astFactory.create(e);
					astFactory.addASTChild(currentAST, e_AST);
				}
				match(ELSE);
				if ( inputState.guessing==0 ) {
					t = e;
				}
				syntacticKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case ARROW:
			{
				a = LT(1);
				if (inputState.guessing==0) {
					a_AST = (TokenAST)astFactory.create(a);
					astFactory.addASTChild(currentAST, a_AST);
				}
				match(ARROW);
				if ( inputState.guessing==0 ) {
					t = a;
				}
				syntacticKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case DEFINE:
			{
				d = LT(1);
				if (inputState.guessing==0) {
					d_AST = (TokenAST)astFactory.create(d);
					astFactory.addASTChild(currentAST, d_AST);
				}
				match(DEFINE);
				if ( inputState.guessing==0 ) {
					t = d;
				}
				syntacticKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case UNQUOTE:
			{
				u1 = LT(1);
				if (inputState.guessing==0) {
					u1_AST = (TokenAST)astFactory.create(u1);
					astFactory.addASTChild(currentAST, u1_AST);
				}
				match(UNQUOTE);
				if ( inputState.guessing==0 ) {
					t = u1;
				}
				syntacticKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case UNQUOTE_SPLICING:
			{
				u2 = LT(1);
				if (inputState.guessing==0) {
					u2_AST = (TokenAST)astFactory.create(u2);
					astFactory.addASTChild(currentAST, u2_AST);
				}
				match(UNQUOTE_SPLICING);
				if ( inputState.guessing==0 ) {
					t = u2;
				}
				syntacticKeyword_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_4);
			} else {
			  throw ex;
			}
		}
		returnAST = syntacticKeyword_AST;
		return t;
	}
	
	public final Token  expressionKeyword() throws RecognitionException, TokenStreamException {
		Token t;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST expressionKeyword_AST = null;
		Token  q = null;
		TokenAST q_AST = null;
		Token  l = null;
		TokenAST l_AST = null;
		Token  i = null;
		TokenAST i_AST = null;
		Token  s = null;
		TokenAST s_AST = null;
		Token  b = null;
		TokenAST b_AST = null;
		Token  c = null;
		TokenAST c_AST = null;
		Token  a = null;
		TokenAST a_AST = null;
		Token  o = null;
		TokenAST o_AST = null;
		Token  c2 = null;
		TokenAST c2_AST = null;
		Token  l1 = null;
		TokenAST l1_AST = null;
		Token  l2 = null;
		TokenAST l2_AST = null;
		Token  l3 = null;
		TokenAST l3_AST = null;
		Token  d = null;
		TokenAST d_AST = null;
		Token  d2 = null;
		TokenAST d2_AST = null;
		Token  q2 = null;
		TokenAST q2_AST = null;
		t = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case QUOTE:
			{
				q = LT(1);
				if (inputState.guessing==0) {
					q_AST = (TokenAST)astFactory.create(q);
					astFactory.addASTChild(currentAST, q_AST);
				}
				match(QUOTE);
				if ( inputState.guessing==0 ) {
					t = q;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case LAMBDA:
			{
				l = LT(1);
				if (inputState.guessing==0) {
					l_AST = (TokenAST)astFactory.create(l);
					astFactory.addASTChild(currentAST, l_AST);
				}
				match(LAMBDA);
				if ( inputState.guessing==0 ) {
					t = l;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case IF:
			{
				i = LT(1);
				if (inputState.guessing==0) {
					i_AST = (TokenAST)astFactory.create(i);
					astFactory.addASTChild(currentAST, i_AST);
				}
				match(IF);
				if ( inputState.guessing==0 ) {
					t = i;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case SET:
			{
				s = LT(1);
				if (inputState.guessing==0) {
					s_AST = (TokenAST)astFactory.create(s);
					astFactory.addASTChild(currentAST, s_AST);
				}
				match(SET);
				if ( inputState.guessing==0 ) {
					t = s;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case BEGIN:
			{
				b = LT(1);
				if (inputState.guessing==0) {
					b_AST = (TokenAST)astFactory.create(b);
					astFactory.addASTChild(currentAST, b_AST);
				}
				match(BEGIN);
				if ( inputState.guessing==0 ) {
					t = b;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case COND:
			{
				c = LT(1);
				if (inputState.guessing==0) {
					c_AST = (TokenAST)astFactory.create(c);
					astFactory.addASTChild(currentAST, c_AST);
				}
				match(COND);
				if ( inputState.guessing==0 ) {
					t = c;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case AND:
			{
				a = LT(1);
				if (inputState.guessing==0) {
					a_AST = (TokenAST)astFactory.create(a);
					astFactory.addASTChild(currentAST, a_AST);
				}
				match(AND);
				if ( inputState.guessing==0 ) {
					t = a;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case OR:
			{
				o = LT(1);
				if (inputState.guessing==0) {
					o_AST = (TokenAST)astFactory.create(o);
					astFactory.addASTChild(currentAST, o_AST);
				}
				match(OR);
				if ( inputState.guessing==0 ) {
					t = o;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case CASE:
			{
				c2 = LT(1);
				if (inputState.guessing==0) {
					c2_AST = (TokenAST)astFactory.create(c2);
					astFactory.addASTChild(currentAST, c2_AST);
				}
				match(CASE);
				if ( inputState.guessing==0 ) {
					t = c2;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case LET:
			{
				l1 = LT(1);
				if (inputState.guessing==0) {
					l1_AST = (TokenAST)astFactory.create(l1);
					astFactory.addASTChild(currentAST, l1_AST);
				}
				match(LET);
				if ( inputState.guessing==0 ) {
					t = l1;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case LETSTAR:
			{
				l2 = LT(1);
				if (inputState.guessing==0) {
					l2_AST = (TokenAST)astFactory.create(l2);
					astFactory.addASTChild(currentAST, l2_AST);
				}
				match(LETSTAR);
				if ( inputState.guessing==0 ) {
					t = l2;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case LETREC:
			{
				l3 = LT(1);
				if (inputState.guessing==0) {
					l3_AST = (TokenAST)astFactory.create(l3);
					astFactory.addASTChild(currentAST, l3_AST);
				}
				match(LETREC);
				if ( inputState.guessing==0 ) {
					t = l3;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case DO:
			{
				d = LT(1);
				if (inputState.guessing==0) {
					d_AST = (TokenAST)astFactory.create(d);
					astFactory.addASTChild(currentAST, d_AST);
				}
				match(DO);
				if ( inputState.guessing==0 ) {
					t = d;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case DELAY:
			{
				d2 = LT(1);
				if (inputState.guessing==0) {
					d2_AST = (TokenAST)astFactory.create(d2);
					astFactory.addASTChild(currentAST, d2_AST);
				}
				match(DELAY);
				if ( inputState.guessing==0 ) {
					t = d2;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
				break;
			}
			case QUASIQUOTE:
			{
				q2 = LT(1);
				if (inputState.guessing==0) {
					q2_AST = (TokenAST)astFactory.create(q2);
					astFactory.addASTChild(currentAST, q2_AST);
				}
				match(QUASIQUOTE);
				if ( inputState.guessing==0 ) {
					t = q2;
				}
				expressionKeyword_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_4);
			} else {
			  throw ex;
			}
		}
		returnAST = expressionKeyword_AST;
		return t;
	}
	
	
	public static final String[] _tokenNames = {
		"<0>",
		"EOF",
		"<2>",
		"NULL_TREE_LOOKAHEAD",
		"SEMI",
		"WORD",
		"PUNCTUATION",
		"SPECIALS",
		"NEWLINE",
		"SPACE",
		"ELLIPSIS",
		"DOT",
		"<12>",
		"<13>",
		"<14>",
		"INODE_COMMENT",
		"INODE_FILE",
		"INODE_BLOCK",
		"INODE_DEFINE",
		"INODE_DEFINE_SYNTAX",
		"INODE_VECTOR",
		"INODE_LIST",
		"INODE_IDENTIFIER",
		"INODE_CONSTANT",
		"INODE_QUOTATION",
		"INODE_CALL",
		"INODE_LAMBDA",
		"INODE_COND",
		"INODE_BODY",
		"INODE_SET",
		"INODE_LET",
		"INODE_LETSTAR",
		"INODE_LETREC",
		"INODE_DO",
		"INODE_DELAY",
		"INODE_MACRO_BLOCK",
		"INODE_QUASIQUOTE",
		"INODE_UNQUOTE",
		"INODE_UNQUOTE_SPLICING",
		"INODE_SYNTAX_RULES",
		"INODE_SYNTAX_RULE",
		"\"else\"",
		"\"=>\"",
		"\"define\"",
		"\"unquote\"",
		"\"unquote-splicing\"",
		"\"quote\"",
		"\"lambda\"",
		"\"if\"",
		"\"set!\"",
		"\"begin\"",
		"\"cond\"",
		"\"and\"",
		"\"or\"",
		"\"case\"",
		"\"let\"",
		"\"letrec\"",
		"\"let*\"",
		"\"do\"",
		"\"delay\"",
		"\"quasiquote\"",
		"\"let-syntax\"",
		"\"letrec-syntax\"",
		"\"syntax-rules\"",
		"\"define-syntax\"",
		"\"(\"",
		"\")\"",
		"\".\"",
		"\"`\"",
		"\"'\"",
		"\"#(\"",
		"\",\"",
		"\"@\"",
		"BOOLEAN",
		"NUMBER",
		"CHARACTER",
		"STRING",
		"IDENTIFIER",
		"WS",
		"COMMENT",
		"CHARACTER_NAME",
		"STRING_ELEMENT",
		"NUM_2",
		"NUM_8",
		"NUM_10",
		"NUM_16",
		"COMPLEX_2",
		"COMPLEX_2B",
		"COMPLEX_8",
		"COMPLEX_8B",
		"COMPLEX_10",
		"COMPLEX_10B",
		"COMPLEX_16",
		"COMPLEX_16B",
		"REAL_2",
		"REAL_8",
		"REAL_10",
		"REAL_16",
		"UREAL_2",
		"UREAL_8",
		"UREAL_10",
		"UREAL_16",
		"DECIMAL_10",
		"UINTEGER_2",
		"UINTEGER_8",
		"UINTEGER_10",
		"UINTEGER_16",
		"PREFIX_2",
		"PREFIX_8",
		"PREFIX_10",
		"PREFIX_16",
		"SUFFIX",
		"EXPONENT_MARKER",
		"SIGN",
		"EXACTNESS",
		"RADIX_2",
		"RADIX_8",
		"RADIX_10",
		"RADIX_16",
		"DIGIT_2",
		"DIGIT_8",
		"DIGIT_10",
		"DIGIT_16",
		"VECTOR_START",
		"INITIAL",
		"LETTER",
		"SPECIAL_INITIAL",
		"SUBSEQUENT",
		"DIGIT",
		"SPECIAL_SUBSEQUENT"
	};
	
	private static final long _tokenSet_0_data_[] = { 2305840810190438400L, 15922L, 0L, 0L };
	public static final BitSet _tokenSet_0 = new BitSet(_tokenSet_0_data_);
	private static final long _tokenSet_1_data_[] = { 2L, 0L, 0L };
	public static final BitSet _tokenSet_1 = new BitSet(_tokenSet_1_data_);
	private static final long _tokenSet_2_data_[] = { 9223369837831520258L, 16118L, 0L, 0L };
	public static final BitSet _tokenSet_2 = new BitSet(_tokenSet_2_data_);
	private static final long _tokenSet_3_data_[] = { 2305840810190438402L, 15926L, 0L, 0L };
	public static final BitSet _tokenSet_3 = new BitSet(_tokenSet_3_data_);
	private static final long _tokenSet_4_data_[] = { 2305840810190439426L, 16126L, 0L, 0L };
	public static final BitSet _tokenSet_4 = new BitSet(_tokenSet_4_data_);
	private static final long _tokenSet_5_data_[] = { 2305840810190438400L, 8192L, 0L, 0L };
	public static final BitSet _tokenSet_5 = new BitSet(_tokenSet_5_data_);
	private static final long _tokenSet_6_data_[] = { 0L, 7714L, 0L, 0L };
	public static final BitSet _tokenSet_6 = new BitSet(_tokenSet_6_data_);
	private static final long _tokenSet_7_data_[] = { 2305840810190438402L, 16126L, 0L, 0L };
	public static final BitSet _tokenSet_7 = new BitSet(_tokenSet_7_data_);
	private static final long _tokenSet_8_data_[] = { 2305840810190438400L, 16114L, 0L, 0L };
	public static final BitSet _tokenSet_8 = new BitSet(_tokenSet_8_data_);
	private static final long _tokenSet_9_data_[] = { 0L, 4L, 0L, 0L };
	public static final BitSet _tokenSet_9 = new BitSet(_tokenSet_9_data_);
	private static final long _tokenSet_10_data_[] = { 9223369837831520258L, 16126L, 0L, 0L };
	public static final BitSet _tokenSet_10 = new BitSet(_tokenSet_10_data_);
	private static final long _tokenSet_11_data_[] = { 2305840810190438400L, 16118L, 0L, 0L };
	public static final BitSet _tokenSet_11 = new BitSet(_tokenSet_11_data_);
	private static final long _tokenSet_12_data_[] = { 9223369837831520256L, 16126L, 0L, 0L };
	public static final BitSet _tokenSet_12 = new BitSet(_tokenSet_12_data_);
	private static final long _tokenSet_13_data_[] = { 2305840810190438400L, 16126L, 0L, 0L };
	public static final BitSet _tokenSet_13 = new BitSet(_tokenSet_13_data_);
	private static final long _tokenSet_14_data_[] = { 2305840810190438400L, 15926L, 0L, 0L };
	public static final BitSet _tokenSet_14 = new BitSet(_tokenSet_14_data_);
	private static final long _tokenSet_15_data_[] = { 9223369837831520256L, 16118L, 0L, 0L };
	public static final BitSet _tokenSet_15 = new BitSet(_tokenSet_15_data_);
	private static final long _tokenSet_16_data_[] = { 0L, 6L, 0L, 0L };
	public static final BitSet _tokenSet_16 = new BitSet(_tokenSet_16_data_);
	private static final long _tokenSet_17_data_[] = { 2305840810190438400L, 15938L, 0L, 0L };
	public static final BitSet _tokenSet_17 = new BitSet(_tokenSet_17_data_);
	private static final long _tokenSet_18_data_[] = { 2305840810190439424L, 15982L, 0L, 0L };
	public static final BitSet _tokenSet_18 = new BitSet(_tokenSet_18_data_);
	private static final long _tokenSet_19_data_[] = { 2305840810190438400L, 15970L, 0L, 0L };
	public static final BitSet _tokenSet_19 = new BitSet(_tokenSet_19_data_);
	private static final long _tokenSet_20_data_[] = { 2305840810190438400L, 15982L, 0L, 0L };
	public static final BitSet _tokenSet_20 = new BitSet(_tokenSet_20_data_);
	
	}
