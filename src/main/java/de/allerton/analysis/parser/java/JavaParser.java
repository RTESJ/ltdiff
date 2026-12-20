// $ANTLR 2.7.1: "java.g" -> "JavaParser.java"$

  /**********************************************************************
   *                                                                    *
   * This file is part of James J. Hunt's Doctoral Thesis.		*
   *									*
   * Any usage without the permission of the author is prohibitted.     *
   *									*
   * Copyright 1997--2009 by James J. Hunt				*
   * Neue Straße 33, D-76297 Stutensee, Germany    			*
   *									*
   **********************************************************************/
  /*
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/java.g.rca $
   * $Revision: 1.54 $
   * $Aliases: Release_5.0_beta_1 $
   * $Author: jjh $
   * $Date: Wed Jul 26 14:46:06 2006 $
   * $State: Stable $
   */
  
  package de.allerton.analysis.parser.java;
  
  import de.allerton.analysis.parser.Block;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.InputState;
  import de.allerton.analysis.parser.TokenASTFactory;
  import de.allerton.analysis.parser.PushbackLexer;
  import de.allerton.analysis.parser.java.symtab.*;
  import de.allerton.analysis.VersionSet;
  import de.allerton.analysis.VersionEntry;
  import de.allerton.analysis.suffix.Atom;
  
  //import antlr.DumpASTVisitor;
  import java.io.IOException;
  import java.io.InputStream;
  import java.io.FileInputStream;
  import java.io.Reader;
  import java.io.File;
  import java.util.*;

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

/** Java 1.1 Recognizer Grammar
 *
 * changed to: Java 1.3 Grammar!
 *
 * Run 'java Main <directory full of java files>'
 *
 * Contributing authors:
 *		John Mitchell		johnm@non.net
 *		Terence Parr		parrt@magelang.com
 *		John Lilley			jlilley@empathy.com
 *		Scott Stanchfield	thetick@magelang.com
 *		Markus Mohnen       mohnen@informatik.rwth-aachen.de
 *		Peter Williams		pwilliams@netdynamics.com
 *
 * Version 1.00 December 9, 1997 -- initial release
 * Version 1.01 December 10, 1997
 *		fixed bug in octal def (0..7 not 0..8)
 * Version 1.10 August 1998 (parrt)
 *		added tree construction
 *		fixed definition of WS,comments for mac,pc,unix newlines
 *		added unary plus
 * Version 1.11 (Nov 20, 1998)
 *		Added "shutup" option to turn off last ambig warning.
 *		Fixed inner class def to allow named class defs as statements
 *		synchronized requires compound not simple statement
 *		add [] after builtInType DOT class in primaryExpression
 *		"const" is reserved but not valid..removed from modifiers
 *
 * Version 1.12 (Feb 2, 1999)
 *		Changed LITERAL_xxx to xxx in tree grammar.
 *		Updated java.g to use tokens {...} now for 2.6.0 (new feature).
 *
 * Version 1.13 (Apr 23, 1999)
 *		Didn't have (stat)? for else clause in tree parser.
 *		Didn't gen ASTs for interface extends.  Updated tree parser too.
 *		Updated to 2.6.0.
 * Version 1.14 (Jun 20, 1999)
 *		Allowed final/abstract on local classes.
 *		Removed local interfaces from methods
 *		Put instanceof precedence where it belongs...in relationalExpr
 *			It also had expr not type as arg; fixed it.
 *		Missing ! on SEMI in classBlock
 *		fixed: (expr)+"string" was parsed incorrectly (+as unary plus).
 *		fixed: didn't like Object[].class in parser or tree parser
 *
 * This grammar is in the PUBLIC DOMAIN
 *
 * BUGS
 *
 */
public class JavaParser extends antlr.LLkParser
       implements JavaTokenTypes
, Constants {

  private SymbolTable _symbolTable;
  private boolean _savingExpression = false;
  
  public SymbolTable getSymbolTable() { return _symbolTable; }
  public void setSymbolTable(SymbolTable value) { _symbolTable = value; }
  
  /**
   * This routine parses an input stream and returns the created AST.
   */
  public static TokenAST makeAST(InputStream s, SymbolTable sym) throws
  		IOException, antlr.TokenStreamException, antlr.RecognitionException {
    InputState inputState = new InputState(s);
    JavaLexer lexer = new JavaLexer(inputState);
    lexer.setTokenObjectClass("de.allerton.analysis.parser.TokenAST");
	
    // Create a parser that reads from the scanner
    JavaParser parser = new JavaParser(lexer);
    lexer.setParser(parser);
    parser.setASTFactory(new de.allerton.analysis.parser.TokenASTFactory());
    parser.setASTNodeType("de.allerton.analysis.parser.TokenAST");    
    parser.setSymbolTable(sym);
    // start parsing at the compilationUnit rule
    parser.compilationUnit();
	
    s.close();
    return (TokenAST)parser.getAST();
  }
  
  /**
   * The main routine is just for testing.
   */
  public static void main(String[] args) throws Exception {
    try {
	  //System.err.println("Building VersionSet:");
	  VersionSet versionSet = new VersionSet();
	  for (int i = 0; i < args.length; i += 2) {
	    File source = new File(args[i]);
	    File summary = new File(args[i + 1]);
	    //System.err.println("  " + source + ", " + summary);
	    versionSet.addEntry(source, source, summary);
	  }
	  
	  if (args.length > 2)
	  for (Enumeration e = versionSet.elements(); e.hasMoreElements();) {
		File file = (File)((VersionEntry)e.nextElement()).getAlias();
		System.err.println("File: " + file);
		InputStream in = new FileInputStream(file);
		SymbolTable table = new SymbolTable(file, versionSet);
		System.err.print("parsing... ");
		makeAST(in, table);
		
		System.err.println("finished.");
		System.err.print("resolving... ");
		table.resolve();
		System.err.println("finished.");
	  }
	  
	  System.err.println("\nFile: "+args[0]);
	  InputStream in = new FileInputStream(new File(args[0]));
	  SymbolTable table = new SymbolTable(new File(args[0]), versionSet);
	  //System.err.print("parsing... ");
	  TokenAST	 ast = makeAST(in, table);
	  
	  //System.err.println("finished.");
	  //System.err.print("resolving... ");
	  table.resolve();
	  //System.err.println("finished.");
	  
	  de.allerton.analysis.Language.getLanguage("java").
	  	tokenize((TokenAST)ast);

	  //antlr.debug.misc.ASTFrame frame =
	  //	new antlr.debug.misc.ASTFrame(args[0], ast);
      //frame.setVisible(true);

	  de.allerton.analysis.parser.java.symtab.ASTVisitor visitor =
	    new de.allerton.analysis.parser.java.symtab.ASTVisitor(table,
		  System.err);
	  visitor.visit(ast);
	  System.err.println();
	} catch(Exception e) {
	  System.err.println("exception: " + e);
	  throw e;   // so we can get stack trace
	}
	System.exit(0);
  }
  
  ///////////////////////////
  // SymbolTable Gateways: //
  ///////////////////////////
  
  public void definePackage(Reference ref) {
    _symbolTable.definePackage(ref);
    // System.err.println("Package: "+ref.getText());
  }
  
  public void addImport(Reference ref) {
    _symbolTable.addImport(ref);
    //System.err.println("Import: "+ref.getText());
  }
  
  public void defineClass(Token name, Reference superClass,
						  Vector interfacesV, Modifiers mods) {	
    Object[] interfaces=null;
    if (interfacesV != null)
	{
	  interfaces = new Object[interfacesV.size()];
	  interfacesV.copyInto(interfaces);
	}
    _symbolTable.defineClass((Atom)name, superClass, interfaces, mods);
    //System.err.println("CLASS: " + name.getText() +
    //			 (superClass != null ? ", sup: " + superClass:"") +
    //		 (interfaces != null ? ", int: " + interfaces:""));
  }
  
  public void defineInterface(Token name, Vector extV, Modifiers mods) {
    Object[] ext = null;
    if (extV!=null) {
	  ext = new Object[extV.size()];
	  extV.copyInto(ext);
	}	
    _symbolTable.defineInterface((Atom)name, ext, mods);
    //System.err.println("Interface: "+name.getText());
  }
  
  public void defineMethod(Token name, Reference type, Vector paramV,
						   Vector exceptV, Modifiers mods) {
    Object[] param = null;
    if (paramV!=null) {
	  param = new Object[paramV.size()];
	  paramV.copyInto(param);
	}
    Object[] except = null;
    if (exceptV != null) {
	  except = new Object[exceptV.size()];
	  exceptV.copyInto(except);
	}
    _symbolTable.defineMethod((Atom)name, type, param, except,mods);
    //System.err.println("Method: "+name.getText()+"(type:"+
    //		 (type==null?"null":type.toString())+
    //		 ",param:"+param+",except:"+except+")");
  }
  
  public void defineBlock(Token tok) {
    _symbolTable.defineBlock((Atom)tok);
    //System.err.println("Block");
  }
  
  public void defineVariable(Token name, Reference type, Modifiers mods) {
    _symbolTable.defineVariable((Atom)name, type, mods);
    //System.err.println("Variable: "+name.getText()+" type: "+
    //		 type.getText());
  }
  
  public Definition defineParameter(Token name, Reference type,
									boolean isFinal) {
    return _symbolTable.defineParameter((Atom)name, type, isFinal);
  }
  
  public void defineLabel(Token tok) {
    _symbolTable.defineLabel((Atom)tok);
    //System.err.println("Label: "+tok.getText());
  }
  
  public void defineCatch(Token cat, Definition param) {
    _symbolTable.defineCatch((Atom)cat, param);
    //System.err.println("Catch: param:"+param);
  }
  
  public void reference(TokenAST ref) {
    _symbolTable.reference(ref);
    //System.err.println("Reference: ");
    //DumpASTVisitor visi = new DumpASTVisitor();	    
    //visi.visit(ref);
  }
  
  public void labelReference(Token tok) {
    Reference ref = (Reference)_symbolTable.getRef((Atom)tok);
    ref.setLabel();
    _symbolTable.reference(ref);
    //System.err.println("LabelReference: "+ref.getText());
  }
  
  public void popScope() {
    _symbolTable.popScope();
    //System.err.println("POP");
  }
  
  public void saveBlock(Token name, Token begin, Token end, int type) {
    Block block =
	new Block(_symbolTable, (Atom)name, (Atom)begin, (Atom)end, type);
    _symbolTable.saveBlock(block);
  }
  
  ///////////////////////////

protected JavaParser(TokenBuffer tokenBuf, int k) {
  super(tokenBuf,k);
  tokenNames = _tokenNames;
}

public JavaParser(TokenBuffer tokenBuf) {
  this(tokenBuf,2);
}

protected JavaParser(TokenStream lexer, int k) {
  super(lexer,k);
  tokenNames = _tokenNames;
}

public JavaParser(TokenStream lexer) {
  this(lexer,2);
}

public JavaParser(ParserSharedInputState state) {
  super(state,2);
  tokenNames = _tokenNames;
}

	public final void compilationUnit() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST compilationUnit_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case LITERAL_package:
			{
				packageDefinition();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case EOF:
			case SEMI:
			case LITERAL_import:
			case LITERAL_private:
			case LITERAL_public:
			case LITERAL_protected:
			case LITERAL_static:
			case LITERAL_transient:
			case LITERAL_final:
			case LITERAL_abstract:
			case LITERAL_native:
			case LITERAL_threadsafe:
			case LITERAL_synchronized:
			case LITERAL_volatile:
			case LITERAL_strictfp:
			case LITERAL_class:
			case LITERAL_interface:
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
			_loop4:
			do {
				if ((LA(1)==LITERAL_import)) {
					importDefinition();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop4;
				}
				
			} while (true);
			}
			{
			_loop6:
			do {
				if ((_tokenSet_0.member(LA(1)))) {
					objectDefinition();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop6;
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
				consumeUntil(_tokenSet_1);
			} else {
			  throw ex;
			}
		}
		returnAST = compilationUnit_AST;
	}
	
	public final void packageDefinition() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST packageDefinition_AST = null;
		Reference id = null;
		
		try {      // for error handling
			TokenAST tmp2_AST = null;
			if (inputState.guessing==0) {
				tmp2_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp2_AST);
			}
			match(LITERAL_package);
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			TokenAST tmp3_AST = null;
			if (inputState.guessing==0) {
				tmp3_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp3_AST);
			}
			match(SEMI);
			if ( inputState.guessing==0 ) {
				packageDefinition_AST = (TokenAST)currentAST.root;
				packageDefinition_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_MODULE,"packageDef")).add(packageDefinition_AST));
					  definePackage(id);
					
				currentAST.root = packageDefinition_AST;
				currentAST.child = packageDefinition_AST!=null &&packageDefinition_AST.getFirstChild()!=null ?
					packageDefinition_AST.getFirstChild() : packageDefinition_AST;
				currentAST.advanceChildToEnd();
			}
			packageDefinition_AST = (TokenAST)currentAST.root;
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
		returnAST = packageDefinition_AST;
	}
	
	public final void importDefinition() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST importDefinition_AST = null;
		Reference id = null;
		
		try {      // for error handling
			TokenAST tmp4_AST = null;
			if (inputState.guessing==0) {
				tmp4_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp4_AST);
			}
			match(LITERAL_import);
			id=identifierStar();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			TokenAST tmp5_AST = null;
			if (inputState.guessing==0) {
				tmp5_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp5_AST);
			}
			match(SEMI);
			if ( inputState.guessing==0 ) {
				importDefinition_AST = (TokenAST)currentAST.root;
				importDefinition_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_IMPORT,"importDefinition")).add(importDefinition_AST));
					  addImport(id);
					
				currentAST.root = importDefinition_AST;
				currentAST.child = importDefinition_AST!=null &&importDefinition_AST.getFirstChild()!=null ?
					importDefinition_AST.getFirstChild() : importDefinition_AST;
				currentAST.advanceChildToEnd();
			}
			importDefinition_AST = (TokenAST)currentAST.root;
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
		returnAST = importDefinition_AST;
	}
	
	public final void objectDefinition() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST objectDefinition_AST = null;
		Modifiers mods;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LITERAL_private:
			case LITERAL_public:
			case LITERAL_protected:
			case LITERAL_static:
			case LITERAL_transient:
			case LITERAL_final:
			case LITERAL_abstract:
			case LITERAL_native:
			case LITERAL_threadsafe:
			case LITERAL_synchronized:
			case LITERAL_volatile:
			case LITERAL_strictfp:
			case LITERAL_class:
			case LITERAL_interface:
			{
				mods=modifiers();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				switch ( LA(1)) {
				case LITERAL_class:
				{
					classDefinition(mods);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case LITERAL_interface:
				{
					interfaceDefinition(mods);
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
				if ( inputState.guessing==0 ) {
					objectDefinition_AST = (TokenAST)currentAST.root;
					objectDefinition_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_CLASS,"objectDef")).add(objectDefinition_AST));
					currentAST.root = objectDefinition_AST;
					currentAST.child = objectDefinition_AST!=null &&objectDefinition_AST.getFirstChild()!=null ?
						objectDefinition_AST.getFirstChild() : objectDefinition_AST;
					currentAST.advanceChildToEnd();
				}
				objectDefinition_AST = (TokenAST)currentAST.root;
				break;
			}
			case SEMI:
			{
				TokenAST tmp6_AST = null;
				if (inputState.guessing==0) {
					tmp6_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp6_AST);
				}
				match(SEMI);
				objectDefinition_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_3);
			} else {
			  throw ex;
			}
		}
		returnAST = objectDefinition_AST;
	}
	
	public final Reference  identifier() throws RecognitionException, TokenStreamException {
		Reference id;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST identifier_AST = null;
		Token  id1 = null;
		TokenAST id1_AST = null;
		Token  id2 = null;
		TokenAST id2_AST = null;
		id = null;
		
		try {      // for error handling
			id1 = LT(1);
			if (inputState.guessing==0) {
				id1_AST = (TokenAST)astFactory.create(id1);
				astFactory.addASTChild(currentAST, id1_AST);
			}
			match(IDENT);
			if ( inputState.guessing==0 ) {
				id = (Reference)_symbolTable.getRef((Atom)id1);
			}
			{
			_loop29:
			do {
				if ((LA(1)==DOT)) {
					TokenAST tmp7_AST = null;
					if (inputState.guessing==0) {
						tmp7_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp7_AST);
					}
					match(DOT);
					id2 = LT(1);
					if (inputState.guessing==0) {
						id2_AST = (TokenAST)astFactory.create(id2);
						astFactory.addASTChild(currentAST, id2_AST);
					}
					match(IDENT);
					if ( inputState.guessing==0 ) {
						id.addScope((Reference)_symbolTable.
								  getRef((Atom)id2));
					}
				}
				else {
					break _loop29;
				}
				
			} while (true);
			}
			if ( inputState.guessing==0 ) {
				identifier_AST = (TokenAST)currentAST.root;
				identifier_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_NAME,"identifier")).add(identifier_AST));
				currentAST.root = identifier_AST;
				currentAST.child = identifier_AST!=null &&identifier_AST.getFirstChild()!=null ?
					identifier_AST.getFirstChild() : identifier_AST;
				currentAST.advanceChildToEnd();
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
		return id;
	}
	
	public final Reference  identifierStar() throws RecognitionException, TokenStreamException {
		Reference id;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST identifierStar_AST = null;
		Token  id1 = null;
		TokenAST id1_AST = null;
		Token  id2 = null;
		TokenAST id2_AST = null;
		Token  st = null;
		TokenAST st_AST = null;
		id = null;
		
		try {      // for error handling
			id1 = LT(1);
			if (inputState.guessing==0) {
				id1_AST = (TokenAST)astFactory.create(id1);
				astFactory.addASTChild(currentAST, id1_AST);
			}
			match(IDENT);
			if ( inputState.guessing==0 ) {
				id = (Reference)_symbolTable.getRef((Atom)id1);
			}
			{
			_loop32:
			do {
				if ((LA(1)==DOT) && (LA(2)==IDENT)) {
					TokenAST tmp8_AST = null;
					if (inputState.guessing==0) {
						tmp8_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp8_AST);
					}
					match(DOT);
					id2 = LT(1);
					if (inputState.guessing==0) {
						id2_AST = (TokenAST)astFactory.create(id2);
						astFactory.addASTChild(currentAST, id2_AST);
					}
					match(IDENT);
					if ( inputState.guessing==0 ) {
						id.addScope((Reference)_symbolTable.getRef((Atom)id2));
					}
				}
				else {
					break _loop32;
				}
				
			} while (true);
			}
			{
			switch ( LA(1)) {
			case DOT:
			{
				TokenAST tmp9_AST = null;
				if (inputState.guessing==0) {
					tmp9_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp9_AST);
				}
				match(DOT);
				st = LT(1);
				if (inputState.guessing==0) {
					st_AST = (TokenAST)astFactory.create(st);
					astFactory.addASTChild(currentAST, st_AST);
				}
				match(STAR);
				if ( inputState.guessing==0 ) {
					id.addScope((Reference)_symbolTable.getRef((Atom)st));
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
			identifierStar_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_5);
			} else {
			  throw ex;
			}
		}
		returnAST = identifierStar_AST;
		return id;
	}
	
	public final Modifiers  modifiers() throws RecognitionException, TokenStreamException {
		Modifiers mods;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST modifiers_AST = null;
		mods = new Modifiers();
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case LITERAL_private:
			case LITERAL_public:
			case LITERAL_protected:
			case LITERAL_static:
			case LITERAL_transient:
			case LITERAL_final:
			case LITERAL_abstract:
			case LITERAL_native:
			case LITERAL_threadsafe:
			case LITERAL_synchronized:
			case LITERAL_volatile:
			case LITERAL_strictfp:
			{
				{
				int _cnt15=0;
				_loop15:
				do {
					if (((LA(1) >= LITERAL_private && LA(1) <= LITERAL_strictfp))) {
						modifier(mods);
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						if ( _cnt15>=1 ) { break _loop15; } else {throw new NoViableAltException(LT(1), getFilename());}
					}
					
					_cnt15++;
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
				break;
			}
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			case IDENT:
			case LITERAL_class:
			case LITERAL_interface:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			modifiers_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_6);
			} else {
			  throw ex;
			}
		}
		returnAST = modifiers_AST;
		return mods;
	}
	
	public final void classDefinition(
		Modifiers mods
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST classDefinition_AST = null;
		Reference superClass = null;
		Vector interfaces = null;
		Token name = null;
		
		try {      // for error handling
			TokenAST tmp10_AST = null;
			if (inputState.guessing==0) {
				tmp10_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp10_AST);
			}
			match(LITERAL_class);
			name=ident();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			switch ( LA(1)) {
			case LITERAL_extends:
			{
				TokenAST tmp11_AST = null;
				if (inputState.guessing==0) {
					tmp11_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp11_AST);
				}
				match(LITERAL_extends);
				superClass=identifier();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LITERAL_implements:
			case LCURLY:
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
			case LITERAL_implements:
			{
				interfaces=implementsClause();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LCURLY:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				defineClass(name, superClass, interfaces, mods);
			}
			classBlock(name);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				classDefinition_AST = (TokenAST)currentAST.root;
				classDefinition_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_BLOCK,"classDef")).add(classDefinition_AST));
					  popScope();
					
				currentAST.root = classDefinition_AST;
				currentAST.child = classDefinition_AST!=null &&classDefinition_AST.getFirstChild()!=null ?
					classDefinition_AST.getFirstChild() : classDefinition_AST;
				currentAST.advanceChildToEnd();
			}
			classDefinition_AST = (TokenAST)currentAST.root;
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
		returnAST = classDefinition_AST;
	}
	
	public final void interfaceDefinition(
		Modifiers mods
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST interfaceDefinition_AST = null;
		Vector ext = null;
		Token name;
		
		try {      // for error handling
			TokenAST tmp12_AST = null;
			if (inputState.guessing==0) {
				tmp12_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp12_AST);
			}
			match(LITERAL_interface);
			name=ident();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			switch ( LA(1)) {
			case LITERAL_extends:
			{
				ext=extendsClause();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LCURLY:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				defineInterface(name, ext, mods);
			}
			classBlock(name);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				interfaceDefinition_AST = (TokenAST)currentAST.root;
				interfaceDefinition_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_BLOCK,"interfaceDef")).add(interfaceDefinition_AST));
					  popScope();
					
				currentAST.root = interfaceDefinition_AST;
				currentAST.child = interfaceDefinition_AST!=null &&interfaceDefinition_AST.getFirstChild()!=null ?
					interfaceDefinition_AST.getFirstChild() : interfaceDefinition_AST;
				currentAST.advanceChildToEnd();
			}
			interfaceDefinition_AST = (TokenAST)currentAST.root;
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
		returnAST = interfaceDefinition_AST;
	}
	
/** A declaration is the creation of a reference or primitive-type variable
 *  Create a separate Type/Var tree for each var in the var list.
 */
	public final void declaration() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST declaration_AST = null;
		Modifiers mods;
		Reference type;
		
		try {      // for error handling
			mods=modifiers();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			type=typeSpec();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			variableDefinitions(null,type);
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
				consumeUntil(_tokenSet_5);
			} else {
			  throw ex;
			}
		}
		returnAST = declaration_AST;
	}
	
	public final Reference  typeSpec() throws RecognitionException, TokenStreamException {
		Reference type;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST typeSpec_AST = null;
		type = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case IDENT:
			{
				type=classTypeSpec();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			{
				type=builtInTypeSpec();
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
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_9);
			} else {
			  throw ex;
			}
		}
		returnAST = typeSpec_AST;
		return type;
	}
	
	public final void variableDefinitions(
		Modifiers mods, Reference type
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST variableDefinitions_AST = null;
		
		try {      // for error handling
			variableDeclarator(mods,type);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop58:
			do {
				if ((LA(1)==COMMA)) {
					TokenAST tmp13_AST = null;
					if (inputState.guessing==0) {
						tmp13_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp13_AST);
					}
					match(COMMA);
					variableDeclarator(mods,type);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop58;
				}
				
			} while (true);
			}
			variableDefinitions_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_5);
			} else {
			  throw ex;
			}
		}
		returnAST = variableDefinitions_AST;
	}
	
	public final void modifier(
		Modifiers mods
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST modifier_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LITERAL_private:
			{
				TokenAST tmp14_AST = null;
				if (inputState.guessing==0) {
					tmp14_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp14_AST);
				}
				match(LITERAL_private);
				if ( inputState.guessing==0 ) {
					mods.setModifier(MOD_PRIVATE);
				}
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_public:
			{
				TokenAST tmp15_AST = null;
				if (inputState.guessing==0) {
					tmp15_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp15_AST);
				}
				match(LITERAL_public);
				if ( inputState.guessing==0 ) {
					mods.setModifier(MOD_PUBLIC);
				}
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_protected:
			{
				TokenAST tmp16_AST = null;
				if (inputState.guessing==0) {
					tmp16_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp16_AST);
				}
				match(LITERAL_protected);
				if ( inputState.guessing==0 ) {
					mods.setModifier(MOD_PROTECTED);
				}
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_static:
			{
				TokenAST tmp17_AST = null;
				if (inputState.guessing==0) {
					tmp17_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp17_AST);
				}
				match(LITERAL_static);
				if ( inputState.guessing==0 ) {
					mods.setModifier(MOD_STATIC);
				}
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_transient:
			{
				TokenAST tmp18_AST = null;
				if (inputState.guessing==0) {
					tmp18_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp18_AST);
				}
				match(LITERAL_transient);
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_final:
			{
				TokenAST tmp19_AST = null;
				if (inputState.guessing==0) {
					tmp19_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp19_AST);
				}
				match(LITERAL_final);
				if ( inputState.guessing==0 ) {
					mods.setModifier(MOD_FINAL);
				}
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_abstract:
			{
				TokenAST tmp20_AST = null;
				if (inputState.guessing==0) {
					tmp20_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp20_AST);
				}
				match(LITERAL_abstract);
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_native:
			{
				TokenAST tmp21_AST = null;
				if (inputState.guessing==0) {
					tmp21_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp21_AST);
				}
				match(LITERAL_native);
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_threadsafe:
			{
				TokenAST tmp22_AST = null;
				if (inputState.guessing==0) {
					tmp22_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp22_AST);
				}
				match(LITERAL_threadsafe);
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_synchronized:
			{
				TokenAST tmp23_AST = null;
				if (inputState.guessing==0) {
					tmp23_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp23_AST);
				}
				match(LITERAL_synchronized);
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_volatile:
			{
				TokenAST tmp24_AST = null;
				if (inputState.guessing==0) {
					tmp24_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp24_AST);
				}
				match(LITERAL_volatile);
				modifier_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_strictfp:
			{
				TokenAST tmp25_AST = null;
				if (inputState.guessing==0) {
					tmp25_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp25_AST);
				}
				match(LITERAL_strictfp);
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
				consumeUntil(_tokenSet_10);
			} else {
			  throw ex;
			}
		}
		returnAST = modifier_AST;
	}
	
	public final Reference  classTypeSpec() throws RecognitionException, TokenStreamException {
		Reference type;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST classTypeSpec_AST = null;
		type = null;
		
		try {      // for error handling
			type=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop21:
			do {
				if ((LA(1)==LBRACK)) {
					TokenAST tmp26_AST = null;
					if (inputState.guessing==0) {
						tmp26_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp26_AST);
					}
					match(LBRACK);
					TokenAST tmp27_AST = null;
					if (inputState.guessing==0) {
						tmp27_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp27_AST);
					}
					match(RBRACK);
					if ( inputState.guessing==0 ) {
						type.increaseDim();
					}
				}
				else {
					break _loop21;
				}
				
			} while (true);
			}
			classTypeSpec_AST = (TokenAST)currentAST.root;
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
		returnAST = classTypeSpec_AST;
		return type;
	}
	
	public final Reference  builtInTypeSpec() throws RecognitionException, TokenStreamException {
		Reference type;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST builtInTypeSpec_AST = null;
		type = null;
		
		try {      // for error handling
			type=builtInType();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop24:
			do {
				if ((LA(1)==LBRACK)) {
					TokenAST tmp28_AST = null;
					if (inputState.guessing==0) {
						tmp28_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp28_AST);
					}
					match(LBRACK);
					TokenAST tmp29_AST = null;
					if (inputState.guessing==0) {
						tmp29_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp29_AST);
					}
					match(RBRACK);
					if ( inputState.guessing==0 ) {
						type.increaseDim();
					}
				}
				else {
					break _loop24;
				}
				
			} while (true);
			}
			builtInTypeSpec_AST = (TokenAST)currentAST.root;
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
		returnAST = builtInTypeSpec_AST;
		return type;
	}
	
	public final Reference  builtInType() throws RecognitionException, TokenStreamException {
		Reference type;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST builtInType_AST = null;
		Token  v = null;
		TokenAST v_AST = null;
		Token  bo = null;
		TokenAST bo_AST = null;
		Token  by = null;
		TokenAST by_AST = null;
		Token  c = null;
		TokenAST c_AST = null;
		Token  s = null;
		TokenAST s_AST = null;
		Token  i = null;
		TokenAST i_AST = null;
		Token  f = null;
		TokenAST f_AST = null;
		Token  l = null;
		TokenAST l_AST = null;
		Token  d = null;
		TokenAST d_AST = null;
		type = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LITERAL_void:
			{
				v = LT(1);
				if (inputState.guessing==0) {
					v_AST = (TokenAST)astFactory.create(v);
					astFactory.addASTChild(currentAST, v_AST);
				}
				match(LITERAL_void);
				if ( inputState.guessing==0 ) {
					type = (Reference)_symbolTable.getRef((Atom)v);
				}
				builtInType_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_boolean:
			{
				bo = LT(1);
				if (inputState.guessing==0) {
					bo_AST = (TokenAST)astFactory.create(bo);
					astFactory.addASTChild(currentAST, bo_AST);
				}
				match(LITERAL_boolean);
				if ( inputState.guessing==0 ) {
					type = (Reference)_symbolTable.getRef((Atom)bo);
				}
				builtInType_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_byte:
			{
				by = LT(1);
				if (inputState.guessing==0) {
					by_AST = (TokenAST)astFactory.create(by);
					astFactory.addASTChild(currentAST, by_AST);
				}
				match(LITERAL_byte);
				if ( inputState.guessing==0 ) {
					type = (Reference)_symbolTable.getRef((Atom)by);
				}
				builtInType_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_char:
			{
				c = LT(1);
				if (inputState.guessing==0) {
					c_AST = (TokenAST)astFactory.create(c);
					astFactory.addASTChild(currentAST, c_AST);
				}
				match(LITERAL_char);
				if ( inputState.guessing==0 ) {
					type = (Reference)_symbolTable.getRef((Atom)c);
				}
				builtInType_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_short:
			{
				s = LT(1);
				if (inputState.guessing==0) {
					s_AST = (TokenAST)astFactory.create(s);
					astFactory.addASTChild(currentAST, s_AST);
				}
				match(LITERAL_short);
				if ( inputState.guessing==0 ) {
					type = (Reference)_symbolTable.getRef((Atom)s);
				}
				builtInType_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_int:
			{
				i = LT(1);
				if (inputState.guessing==0) {
					i_AST = (TokenAST)astFactory.create(i);
					astFactory.addASTChild(currentAST, i_AST);
				}
				match(LITERAL_int);
				if ( inputState.guessing==0 ) {
					type = (Reference)_symbolTable.getRef((Atom)i);
				}
				builtInType_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_float:
			{
				f = LT(1);
				if (inputState.guessing==0) {
					f_AST = (TokenAST)astFactory.create(f);
					astFactory.addASTChild(currentAST, f_AST);
				}
				match(LITERAL_float);
				if ( inputState.guessing==0 ) {
					type = (Reference)_symbolTable.getRef((Atom)f);
				}
				builtInType_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_long:
			{
				l = LT(1);
				if (inputState.guessing==0) {
					l_AST = (TokenAST)astFactory.create(l);
					astFactory.addASTChild(currentAST, l_AST);
				}
				match(LITERAL_long);
				if ( inputState.guessing==0 ) {
					type = (Reference)_symbolTable.getRef((Atom)l);
				}
				builtInType_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_double:
			{
				d = LT(1);
				if (inputState.guessing==0) {
					d_AST = (TokenAST)astFactory.create(d);
					astFactory.addASTChild(currentAST, d_AST);
				}
				match(LITERAL_double);
				if ( inputState.guessing==0 ) {
					type = (Reference)_symbolTable.getRef((Atom)d);
				}
				builtInType_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_11);
			} else {
			  throw ex;
			}
		}
		returnAST = builtInType_AST;
		return type;
	}
	
	public final Reference  type() throws RecognitionException, TokenStreamException {
		Reference type;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST type_AST = null;
		type = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case IDENT:
			{
				type=identifier();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				type_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			{
				type=builtInType();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				type_AST = (TokenAST)currentAST.root;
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
				consumeUntil(_tokenSet_12);
			} else {
			  throw ex;
			}
		}
		returnAST = type_AST;
		return type;
	}
	
	public final Token  ident() throws RecognitionException, TokenStreamException {
		Token t;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST ident_AST = null;
		Token  id = null;
		TokenAST id_AST = null;
		t=null;
		
		try {      // for error handling
			id = LT(1);
			if (inputState.guessing==0) {
				id_AST = (TokenAST)astFactory.create(id);
				astFactory.addASTChild(currentAST, id_AST);
			}
			match(IDENT);
			if ( inputState.guessing==0 ) {
				ident_AST = (TokenAST)currentAST.root;
				t=id; ident_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_NAME,"name")).add(ident_AST));
				currentAST.root = ident_AST;
				currentAST.child = ident_AST!=null &&ident_AST.getFirstChild()!=null ?
					ident_AST.getFirstChild() : ident_AST;
				currentAST.advanceChildToEnd();
			}
			ident_AST = (TokenAST)currentAST.root;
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
		returnAST = ident_AST;
		return t;
	}
	
	public final Vector  implementsClause() throws RecognitionException, TokenStreamException {
		Vector interfaces;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST implementsClause_AST = null;
		interfaces = null;
		Reference id;
		
		try {      // for error handling
			TokenAST tmp30_AST = null;
			if (inputState.guessing==0) {
				tmp30_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp30_AST);
			}
			match(LITERAL_implements);
			if ( inputState.guessing==0 ) {
				interfaces = new Vector();
			}
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				interfaces.addElement(id);
			}
			{
			_loop39:
			do {
				if ((LA(1)==COMMA)) {
					TokenAST tmp31_AST = null;
					if (inputState.guessing==0) {
						tmp31_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp31_AST);
					}
					match(COMMA);
					id=identifier();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						interfaces.addElement(id);
					}
				}
				else {
					break _loop39;
				}
				
			} while (true);
			}
			if ( inputState.guessing==0 ) {
				implementsClause_AST = (TokenAST)currentAST.root;
				implementsClause_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_INHERIT,"implementsClause")).add(implementsClause_AST));
				currentAST.root = implementsClause_AST;
				currentAST.child = implementsClause_AST!=null &&implementsClause_AST.getFirstChild()!=null ?
					implementsClause_AST.getFirstChild() : implementsClause_AST;
				currentAST.advanceChildToEnd();
			}
			implementsClause_AST = (TokenAST)currentAST.root;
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
		returnAST = implementsClause_AST;
		return interfaces;
	}
	
	public final void classBlock(
		Token name
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST classBlock_AST = null;
		Token  begin = null;
		TokenAST begin_AST = null;
		Token  end = null;
		TokenAST end_AST = null;
		
		try {      // for error handling
			begin = LT(1);
			if (inputState.guessing==0) {
				begin_AST = (TokenAST)astFactory.create(begin);
				astFactory.addASTChild(currentAST, begin_AST);
			}
			match(LCURLY);
			{
			_loop47:
			do {
				switch ( LA(1)) {
				case LITERAL_private:
				case LITERAL_public:
				case LITERAL_protected:
				case LITERAL_static:
				case LITERAL_transient:
				case LITERAL_final:
				case LITERAL_abstract:
				case LITERAL_native:
				case LITERAL_threadsafe:
				case LITERAL_synchronized:
				case LITERAL_volatile:
				case LITERAL_strictfp:
				case LITERAL_void:
				case LITERAL_boolean:
				case LITERAL_byte:
				case LITERAL_char:
				case LITERAL_short:
				case LITERAL_int:
				case LITERAL_float:
				case LITERAL_long:
				case LITERAL_double:
				case IDENT:
				case LITERAL_class:
				case LITERAL_interface:
				case LCURLY:
				{
					field();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case SEMI:
				{
					TokenAST tmp32_AST = null;
					if (inputState.guessing==0) {
						tmp32_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp32_AST);
					}
					match(SEMI);
					break;
				}
				default:
				{
					break _loop47;
				}
				}
			} while (true);
			}
			end = LT(1);
			if (inputState.guessing==0) {
				end_AST = (TokenAST)astFactory.create(end);
				astFactory.addASTChild(currentAST, end_AST);
			}
			match(RCURLY);
			if ( inputState.guessing==0 ) {
				classBlock_AST = (TokenAST)currentAST.root;
				classBlock_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_BLOCK,"classBlock")).add(classBlock_AST));
					  if (name != null) // no annonymous classes...
					saveBlock(name, begin, end, 0);
					
				currentAST.root = classBlock_AST;
				currentAST.child = classBlock_AST!=null &&classBlock_AST.getFirstChild()!=null ?
					classBlock_AST.getFirstChild() : classBlock_AST;
				currentAST.advanceChildToEnd();
			}
			classBlock_AST = (TokenAST)currentAST.root;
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
		returnAST = classBlock_AST;
	}
	
	public final Vector  extendsClause() throws RecognitionException, TokenStreamException {
		Vector ext;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST extendsClause_AST = null;
		ext = null;
		Reference id;
		
		try {      // for error handling
			TokenAST tmp33_AST = null;
			if (inputState.guessing==0) {
				tmp33_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp33_AST);
			}
			match(LITERAL_extends);
			if ( inputState.guessing==0 ) {
				ext = new Vector();
			}
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				ext.addElement(id);
			}
			{
			_loop44:
			do {
				if ((LA(1)==COMMA)) {
					TokenAST tmp34_AST = null;
					if (inputState.guessing==0) {
						tmp34_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp34_AST);
					}
					match(COMMA);
					id=identifier();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						ext.addElement(id);
					}
				}
				else {
					break _loop44;
				}
				
			} while (true);
			}
			if ( inputState.guessing==0 ) {
				extendsClause_AST = (TokenAST)currentAST.root;
				extendsClause_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_INHERIT,"interfaceExtends")).add(extendsClause_AST));
				currentAST.root = extendsClause_AST;
				currentAST.child = extendsClause_AST!=null &&extendsClause_AST.getFirstChild()!=null ?
					extendsClause_AST.getFirstChild() : extendsClause_AST;
				currentAST.advanceChildToEnd();
			}
			extendsClause_AST = (TokenAST)currentAST.root;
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
		returnAST = extendsClause_AST;
		return ext;
	}
	
	public final void field() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST field_AST = null;
		Token  semi = null;
		TokenAST semi_AST = null;
		Modifiers mods;
		Reference type;
		Token name;
		Vector param;
		Vector except = null;
		
		try {      // for error handling
			{
			if ((_tokenSet_10.member(LA(1))) && (_tokenSet_16.member(LA(2)))) {
				mods=modifiers();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				switch ( LA(1)) {
				case LITERAL_class:
				{
					classDefinition(mods);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case LITERAL_interface:
				{
					interfaceDefinition(mods);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				default:
					if ((LA(1)==IDENT) && (LA(2)==LPAREN)) {
						name=ctorHead(mods);
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						compoundStatement(false,name);
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						if ( inputState.guessing==0 ) {
							popScope();
						}
					}
					else if (((LA(1) >= LITERAL_void && LA(1) <= IDENT)) && (_tokenSet_17.member(LA(2)))) {
						type=typeSpec();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						{
						if ((LA(1)==IDENT) && (LA(2)==LPAREN)) {
							name=ident();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
							param=parameterDeclarationList();
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
							{
							_loop53:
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
									if ( inputState.guessing==0 ) {
										type.increaseDim();
									}
								}
								else {
									break _loop53;
								}
								
							} while (true);
							}
							{
							switch ( LA(1)) {
							case LITERAL_throws:
							{
								except=throwsClause();
								if (inputState.guessing==0) {
									astFactory.addASTChild(currentAST, returnAST);
								}
								break;
							}
							case SEMI:
							case LCURLY:
							{
								break;
							}
							default:
							{
								throw new NoViableAltException(LT(1), getFilename());
							}
							}
							}
							if ( inputState.guessing==0 ) {
								defineMethod(name, type, param,except,mods);
							}
							{
							switch ( LA(1)) {
							case LCURLY:
							{
								compoundStatement(false, name);
								if (inputState.guessing==0) {
									astFactory.addASTChild(currentAST, returnAST);
								}
								break;
							}
							case SEMI:
							{
								semi = LT(1);
								if (inputState.guessing==0) {
									semi_AST = (TokenAST)astFactory.create(semi);
									astFactory.addASTChild(currentAST, semi_AST);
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
							if ( inputState.guessing==0 ) {
								popScope();
							}
						}
						else if ((LA(1)==IDENT) && (_tokenSet_18.member(LA(2)))) {
							variableDefinitions(mods,type);
							if (inputState.guessing==0) {
								astFactory.addASTChild(currentAST, returnAST);
							}
							TokenAST tmp37_AST = null;
							if (inputState.guessing==0) {
								tmp37_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp37_AST);
							}
							match(SEMI);
						}
						else {
							throw new NoViableAltException(LT(1), getFilename());
						}
						
						}
					}
				else {
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
			}
			else if ((LA(1)==LITERAL_static) && (LA(2)==LCURLY)) {
				TokenAST tmp38_AST = null;
				if (inputState.guessing==0) {
					tmp38_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp38_AST);
				}
				match(LITERAL_static);
				if ( inputState.guessing==0 ) {
					defineMethod(null, null, null, null,
							  new Modifiers(MOD_STATIC));
				}
				compoundStatement(false, null);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					popScope();
				}
			}
			else if ((LA(1)==LCURLY)) {
				if ( inputState.guessing==0 ) {
					defineMethod(null, null, null, null, new Modifiers());
				}
				compoundStatement(false, null);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					popScope();
				}
			}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			
			}
			if ( inputState.guessing==0 ) {
				field_AST = (TokenAST)currentAST.root;
				field_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_STATEMENT,"field")).add(field_AST));
				currentAST.root = field_AST;
				currentAST.child = field_AST!=null &&field_AST.getFirstChild()!=null ?
					field_AST.getFirstChild() : field_AST;
				currentAST.advanceChildToEnd();
			}
			field_AST = (TokenAST)currentAST.root;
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
		returnAST = field_AST;
	}
	
	public final Token  ctorHead(
		Modifiers mods
	) throws RecognitionException, TokenStreamException {
		Token name;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST ctorHead_AST = null;
		Vector param;
		Vector except = null;
		name = null;
		
		try {      // for error handling
			name=ident();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			param=parameterDeclarationList();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			switch ( LA(1)) {
			case LITERAL_throws:
			{
				except=throwsClause();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LCURLY:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				defineMethod(name, null, param, except, mods);
					
			}
			ctorHead_AST = (TokenAST)currentAST.root;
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
		returnAST = ctorHead_AST;
		return name;
	}
	
	public final void compoundStatement(
		boolean unnamedBlock, Token name
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST compoundStatement_AST = null;
		Token  begin = null;
		TokenAST begin_AST = null;
		Token  end = null;
		TokenAST end_AST = null;
		
		try {      // for error handling
			begin = LT(1);
			if (inputState.guessing==0) {
				begin_AST = (TokenAST)astFactory.create(begin);
				astFactory.addASTChild(currentAST, begin_AST);
			}
			match(LCURLY);
			if ( inputState.guessing==0 ) {
				if (unnamedBlock) defineBlock(begin);
			}
			{
			_loop84:
			do {
				if ((_tokenSet_20.member(LA(1)))) {
					statement();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop84;
				}
				
			} while (true);
			}
			end = LT(1);
			if (inputState.guessing==0) {
				end_AST = (TokenAST)astFactory.create(end);
				astFactory.addASTChild(currentAST, end_AST);
			}
			match(RCURLY);
			if ( inputState.guessing==0 ) {
				if (unnamedBlock) popScope();
			}
			if ( inputState.guessing==0 ) {
				compoundStatement_AST = (TokenAST)currentAST.root;
				compoundStatement_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_STATEMENT,"compoundStatement")).add(compoundStatement_AST));
					  if (name != null) saveBlock(name, begin, end, 1);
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
				consumeUntil(_tokenSet_21);
			} else {
			  throw ex;
			}
		}
		returnAST = compoundStatement_AST;
	}
	
	public final Vector  parameterDeclarationList() throws RecognitionException, TokenStreamException {
		Vector param;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST parameterDeclarationList_AST = null;
		param = null;
		Definition par;
		
		try {      // for error handling
			TokenAST tmp39_AST = null;
			if (inputState.guessing==0) {
				tmp39_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp39_AST);
			}
			match(LPAREN);
			{
			switch ( LA(1)) {
			case LITERAL_final:
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			case IDENT:
			{
				par=parameterDeclaration();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					param = new Vector();
							                                 param.addElement(par);
				}
				{
				_loop77:
				do {
					if ((LA(1)==COMMA)) {
						TokenAST tmp40_AST = null;
						if (inputState.guessing==0) {
							tmp40_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp40_AST);
						}
						match(COMMA);
						par=parameterDeclaration();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						if ( inputState.guessing==0 ) {
							param.addElement(par);
						}
					}
					else {
						break _loop77;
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
			TokenAST tmp41_AST = null;
			if (inputState.guessing==0) {
				tmp41_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp41_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				parameterDeclarationList_AST = (TokenAST)currentAST.root;
				parameterDeclarationList_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_DEFINE_ARGUMENTS,"parameterDeclList")).add(parameterDeclarationList_AST));
					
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
				consumeUntil(_tokenSet_22);
			} else {
			  throw ex;
			}
		}
		returnAST = parameterDeclarationList_AST;
		return param;
	}
	
	public final Vector  throwsClause() throws RecognitionException, TokenStreamException {
		Vector except;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST throwsClause_AST = null;
		except = null;
		Reference id;
		
		try {      // for error handling
			TokenAST tmp42_AST = null;
			if (inputState.guessing==0) {
				tmp42_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp42_AST);
			}
			match(LITERAL_throws);
			id=identifier();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				except = new Vector();
					  except.addElement(id);
			}
			{
			_loop73:
			do {
				if ((LA(1)==COMMA)) {
					TokenAST tmp43_AST = null;
					if (inputState.guessing==0) {
						tmp43_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp43_AST);
					}
					match(COMMA);
					id=identifier();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						except.addElement(id);
					}
				}
				else {
					break _loop73;
				}
				
			} while (true);
			}
			throwsClause_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_23);
			} else {
			  throw ex;
			}
		}
		returnAST = throwsClause_AST;
		return except;
	}
	
/** Declaration of a variable.  This can be a class/instance variable,
 *  or a local variable in a method
 *  It can also include possible initialization.
 */
	public final void variableDeclarator(
		Modifiers mods, Reference type
	) throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST variableDeclarator_AST = null;
		Token id; int dim=0;
		
		try {      // for error handling
			id=ident();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				dim = type.getDimension();
			}
			{
			_loop61:
			do {
				if ((LA(1)==LBRACK)) {
					TokenAST tmp44_AST = null;
					if (inputState.guessing==0) {
						tmp44_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp44_AST);
					}
					match(LBRACK);
					TokenAST tmp45_AST = null;
					if (inputState.guessing==0) {
						tmp45_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp45_AST);
					}
					match(RBRACK);
					if ( inputState.guessing==0 ) {
						type.increaseDim();
					}
				}
				else {
					break _loop61;
				}
				
			} while (true);
			}
			if ( inputState.guessing==0 ) {
				defineVariable(id, type, mods); type.setDimension(dim);
			}
			{
			switch ( LA(1)) {
			case ASSIGN:
			{
				TokenAST tmp46_AST = null;
				if (inputState.guessing==0) {
					tmp46_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp46_AST);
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
				consumeUntil(_tokenSet_24);
			} else {
			  throw ex;
			}
		}
		returnAST = variableDeclarator_AST;
	}
	
	public final void initializer() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST initializer_AST = null;
		
		try {      // for error handling
			switch ( LA(1)) {
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			case IDENT:
			case LPAREN:
			case PLUS:
			case MINUS:
			case INC:
			case DEC:
			case BNOT:
			case LNOT:
			case LITERAL_this:
			case LITERAL_super:
			case LITERAL_null:
			case LITERAL_new:
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			case LITERAL_true:
			case LITERAL_false:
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
				consumeUntil(_tokenSet_25);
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
			TokenAST tmp47_AST = null;
			if (inputState.guessing==0) {
				tmp47_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp47_AST);
			}
			match(LCURLY);
			{
			switch ( LA(1)) {
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			case IDENT:
			case LCURLY:
			case LPAREN:
			case PLUS:
			case MINUS:
			case INC:
			case DEC:
			case BNOT:
			case LNOT:
			case LITERAL_this:
			case LITERAL_super:
			case LITERAL_null:
			case LITERAL_new:
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			case LITERAL_true:
			case LITERAL_false:
			{
				initializer();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				_loop66:
				do {
					if ((LA(1)==COMMA) && (_tokenSet_26.member(LA(2)))) {
						TokenAST tmp48_AST = null;
						if (inputState.guessing==0) {
							tmp48_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp48_AST);
						}
						match(COMMA);
						initializer();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						break _loop66;
					}
					
				} while (true);
				}
				{
				switch ( LA(1)) {
				case COMMA:
				{
					TokenAST tmp49_AST = null;
					if (inputState.guessing==0) {
						tmp49_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp49_AST);
					}
					match(COMMA);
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
			TokenAST tmp50_AST = null;
			if (inputState.guessing==0) {
				tmp50_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp50_AST);
			}
			match(RCURLY);
			if ( inputState.guessing==0 ) {
				arrayInitializer_AST = (TokenAST)currentAST.root;
				arrayInitializer_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_ARRAY_INITIALIZER,"arrayInit")).add(arrayInitializer_AST));
				currentAST.root = arrayInitializer_AST;
				currentAST.child = arrayInitializer_AST!=null &&arrayInitializer_AST.getFirstChild()!=null ?
					arrayInitializer_AST.getFirstChild() : arrayInitializer_AST;
				currentAST.advanceChildToEnd();
			}
			arrayInitializer_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_27);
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
		boolean save=false;
		
		try {      // for error handling
			if ( inputState.guessing==0 ) {
				save = !_savingExpression;
					  _savingExpression = true;
					
			}
			assignmentExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				expression_AST = (TokenAST)currentAST.root;
				expression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_EXPRESSION,"Expression")).add(expression_AST));
					  if (save) {
						reference(expression_AST);
						_savingExpression = false;
					  }
					
				currentAST.root = expression_AST;
				currentAST.child = expression_AST!=null &&expression_AST.getFirstChild()!=null ?
					expression_AST.getFirstChild() : expression_AST;
				currentAST.advanceChildToEnd();
			}
			expression_AST = (TokenAST)currentAST.root;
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
		returnAST = expression_AST;
	}
	
	public final Definition  parameterDeclaration() throws RecognitionException, TokenStreamException {
		Definition param;
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST parameterDeclaration_AST = null;
		Reference type;
		Token id = null;
		param = null;
		boolean isFinal = false;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case LITERAL_final:
			{
				TokenAST tmp51_AST = null;
				if (inputState.guessing==0) {
					tmp51_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp51_AST);
				}
				match(LITERAL_final);
				if ( inputState.guessing==0 ) {
					isFinal = true;
				}
				break;
			}
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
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
			type=typeSpec();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			id=ident();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop81:
			do {
				if ((LA(1)==LBRACK)) {
					TokenAST tmp52_AST = null;
					if (inputState.guessing==0) {
						tmp52_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp52_AST);
					}
					match(LBRACK);
					TokenAST tmp53_AST = null;
					if (inputState.guessing==0) {
						tmp53_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp53_AST);
					}
					match(RBRACK);
					if ( inputState.guessing==0 ) {
						type.increaseDim();
					}
				}
				else {
					break _loop81;
				}
				
			} while (true);
			}
			if ( inputState.guessing==0 ) {
				parameterDeclaration_AST = (TokenAST)currentAST.root;
				parameterDeclaration_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_DEFINE_ARGUMENTS,"parameterDecl")).add(parameterDeclaration_AST));
					  param = defineParameter(id, type, isFinal);
					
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
				consumeUntil(_tokenSet_29);
			} else {
			  throw ex;
			}
		}
		returnAST = parameterDeclaration_AST;
		return param;
	}
	
	public final void statement() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST statement_AST = null;
		Token  t = null;
		TokenAST t_AST = null;
		Modifiers mods;
		Token id = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case LCURLY:
			{
				compoundStatement(true, null);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LITERAL_if:
			{
				TokenAST tmp54_AST = null;
				if (inputState.guessing==0) {
					tmp54_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp54_AST);
				}
				match(LITERAL_if);
				TokenAST tmp55_AST = null;
				if (inputState.guessing==0) {
					tmp55_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp55_AST);
				}
				match(LPAREN);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp56_AST = null;
				if (inputState.guessing==0) {
					tmp56_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp56_AST);
				}
				match(RPAREN);
				statement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				if ((LA(1)==LITERAL_else) && (_tokenSet_20.member(LA(2)))) {
					TokenAST tmp57_AST = null;
					if (inputState.guessing==0) {
						tmp57_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp57_AST);
					}
					match(LITERAL_else);
					statement();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else if ((_tokenSet_30.member(LA(1))) && (_tokenSet_31.member(LA(2)))) {
				}
				else {
					throw new NoViableAltException(LT(1), getFilename());
				}
				
				}
				break;
			}
			case LITERAL_for:
			{
				t = LT(1);
				if (inputState.guessing==0) {
					t_AST = (TokenAST)astFactory.create(t);
					astFactory.addASTChild(currentAST, t_AST);
				}
				match(LITERAL_for);
				TokenAST tmp58_AST = null;
				if (inputState.guessing==0) {
					tmp58_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp58_AST);
				}
				match(LPAREN);
				if ( inputState.guessing==0 ) {
					defineBlock(t);
				}
				forInit();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp59_AST = null;
				if (inputState.guessing==0) {
					tmp59_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp59_AST);
				}
				match(SEMI);
				{
				switch ( LA(1)) {
				case LITERAL_void:
				case LITERAL_boolean:
				case LITERAL_byte:
				case LITERAL_char:
				case LITERAL_short:
				case LITERAL_int:
				case LITERAL_float:
				case LITERAL_long:
				case LITERAL_double:
				case IDENT:
				case LPAREN:
				case PLUS:
				case MINUS:
				case INC:
				case DEC:
				case BNOT:
				case LNOT:
				case LITERAL_this:
				case LITERAL_super:
				case LITERAL_null:
				case LITERAL_new:
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				case LITERAL_true:
				case LITERAL_false:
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
				TokenAST tmp60_AST = null;
				if (inputState.guessing==0) {
					tmp60_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp60_AST);
				}
				match(SEMI);
				{
				switch ( LA(1)) {
				case LITERAL_void:
				case LITERAL_boolean:
				case LITERAL_byte:
				case LITERAL_char:
				case LITERAL_short:
				case LITERAL_int:
				case LITERAL_float:
				case LITERAL_long:
				case LITERAL_double:
				case IDENT:
				case LPAREN:
				case PLUS:
				case MINUS:
				case INC:
				case DEC:
				case BNOT:
				case LNOT:
				case LITERAL_this:
				case LITERAL_super:
				case LITERAL_null:
				case LITERAL_new:
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				case LITERAL_true:
				case LITERAL_false:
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
				TokenAST tmp61_AST = null;
				if (inputState.guessing==0) {
					tmp61_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp61_AST);
				}
				match(RPAREN);
				statement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					popScope();
				}
				break;
			}
			case LITERAL_while:
			{
				TokenAST tmp62_AST = null;
				if (inputState.guessing==0) {
					tmp62_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp62_AST);
				}
				match(LITERAL_while);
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
				statement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LITERAL_do:
			{
				TokenAST tmp65_AST = null;
				if (inputState.guessing==0) {
					tmp65_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp65_AST);
				}
				match(LITERAL_do);
				statement();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp66_AST = null;
				if (inputState.guessing==0) {
					tmp66_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp66_AST);
				}
				match(LITERAL_while);
				TokenAST tmp67_AST = null;
				if (inputState.guessing==0) {
					tmp67_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp67_AST);
				}
				match(LPAREN);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp68_AST = null;
				if (inputState.guessing==0) {
					tmp68_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp68_AST);
				}
				match(RPAREN);
				TokenAST tmp69_AST = null;
				if (inputState.guessing==0) {
					tmp69_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp69_AST);
				}
				match(SEMI);
				break;
			}
			case LITERAL_break:
			{
				TokenAST tmp70_AST = null;
				if (inputState.guessing==0) {
					tmp70_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp70_AST);
				}
				match(LITERAL_break);
				{
				switch ( LA(1)) {
				case IDENT:
				{
					id=ident();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						labelReference(id);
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
				TokenAST tmp71_AST = null;
				if (inputState.guessing==0) {
					tmp71_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp71_AST);
				}
				match(SEMI);
				break;
			}
			case LITERAL_continue:
			{
				TokenAST tmp72_AST = null;
				if (inputState.guessing==0) {
					tmp72_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp72_AST);
				}
				match(LITERAL_continue);
				{
				switch ( LA(1)) {
				case IDENT:
				{
					id=ident();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						labelReference(id);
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
				TokenAST tmp73_AST = null;
				if (inputState.guessing==0) {
					tmp73_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp73_AST);
				}
				match(SEMI);
				break;
			}
			case LITERAL_return:
			{
				TokenAST tmp74_AST = null;
				if (inputState.guessing==0) {
					tmp74_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp74_AST);
				}
				match(LITERAL_return);
				{
				switch ( LA(1)) {
				case LITERAL_void:
				case LITERAL_boolean:
				case LITERAL_byte:
				case LITERAL_char:
				case LITERAL_short:
				case LITERAL_int:
				case LITERAL_float:
				case LITERAL_long:
				case LITERAL_double:
				case IDENT:
				case LPAREN:
				case PLUS:
				case MINUS:
				case INC:
				case DEC:
				case BNOT:
				case LNOT:
				case LITERAL_this:
				case LITERAL_super:
				case LITERAL_null:
				case LITERAL_new:
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				case LITERAL_true:
				case LITERAL_false:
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
				TokenAST tmp75_AST = null;
				if (inputState.guessing==0) {
					tmp75_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp75_AST);
				}
				match(SEMI);
				break;
			}
			case LITERAL_switch:
			{
				TokenAST tmp76_AST = null;
				if (inputState.guessing==0) {
					tmp76_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp76_AST);
				}
				match(LITERAL_switch);
				TokenAST tmp77_AST = null;
				if (inputState.guessing==0) {
					tmp77_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp77_AST);
				}
				match(LPAREN);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp78_AST = null;
				if (inputState.guessing==0) {
					tmp78_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp78_AST);
				}
				match(RPAREN);
				TokenAST tmp79_AST = null;
				if (inputState.guessing==0) {
					tmp79_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp79_AST);
				}
				match(LCURLY);
				{
				_loop96:
				do {
					if ((LA(1)==LITERAL_case||LA(1)==LITERAL_default)) {
						casesGroup();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						break _loop96;
					}
					
				} while (true);
				}
				TokenAST tmp80_AST = null;
				if (inputState.guessing==0) {
					tmp80_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp80_AST);
				}
				match(RCURLY);
				break;
			}
			case LITERAL_try:
			{
				tryBlock();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LITERAL_throw:
			{
				TokenAST tmp81_AST = null;
				if (inputState.guessing==0) {
					tmp81_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp81_AST);
				}
				match(LITERAL_throw);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp82_AST = null;
				if (inputState.guessing==0) {
					tmp82_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp82_AST);
				}
				match(SEMI);
				break;
			}
			case SEMI:
			{
				TokenAST tmp83_AST = null;
				if (inputState.guessing==0) {
					tmp83_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp83_AST);
				}
				match(SEMI);
				break;
			}
			default:
				boolean synPredMatched88 = false;
				if (((_tokenSet_32.member(LA(1))) && (_tokenSet_33.member(LA(2))))) {
					int _m88 = mark();
					synPredMatched88 = true;
					inputState.guessing++;
					try {
						{
						declaration();
						}
					}
					catch (RecognitionException pe) {
						synPredMatched88 = false;
					}
					rewind(_m88);
					inputState.guessing--;
				}
				if ( synPredMatched88 ) {
					declaration();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp84_AST = null;
					if (inputState.guessing==0) {
						tmp84_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp84_AST);
					}
					match(SEMI);
				}
				else if ((_tokenSet_34.member(LA(1))) && (_tokenSet_35.member(LA(2)))) {
					mods=modifiers();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					classDefinition(mods);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else if ((_tokenSet_36.member(LA(1))) && (_tokenSet_37.member(LA(2)))) {
					expression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp85_AST = null;
					if (inputState.guessing==0) {
						tmp85_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp85_AST);
					}
					match(SEMI);
				}
				else if ((LA(1)==IDENT) && (LA(2)==COLON)) {
					id=ident();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp86_AST = null;
					if (inputState.guessing==0) {
						tmp86_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp86_AST);
					}
					match(COLON);
					if ( inputState.guessing==0 ) {
						defineLabel(id);
					}
					statement();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else if ((LA(1)==LITERAL_synchronized) && (LA(2)==LPAREN)) {
					TokenAST tmp87_AST = null;
					if (inputState.guessing==0) {
						tmp87_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp87_AST);
					}
					match(LITERAL_synchronized);
					TokenAST tmp88_AST = null;
					if (inputState.guessing==0) {
						tmp88_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp88_AST);
					}
					match(LPAREN);
					expression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp89_AST = null;
					if (inputState.guessing==0) {
						tmp89_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp89_AST);
					}
					match(RPAREN);
					compoundStatement(true, null);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				statement_AST = (TokenAST)currentAST.root;
				statement_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_STATEMENT,"statement")).add(statement_AST));
				currentAST.root = statement_AST;
				currentAST.child = statement_AST!=null &&statement_AST.getFirstChild()!=null ?
					statement_AST.getFirstChild() : statement_AST;
				currentAST.advanceChildToEnd();
			}
			statement_AST = (TokenAST)currentAST.root;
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
		returnAST = statement_AST;
	}
	
	public final void forInit() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST forInit_AST = null;
		
		try {      // for error handling
			{
			boolean synPredMatched107 = false;
			if (((_tokenSet_32.member(LA(1))) && (_tokenSet_33.member(LA(2))))) {
				int _m107 = mark();
				synPredMatched107 = true;
				inputState.guessing++;
				try {
					{
					declaration();
					}
				}
				catch (RecognitionException pe) {
					synPredMatched107 = false;
				}
				rewind(_m107);
				inputState.guessing--;
			}
			if ( synPredMatched107 ) {
				declaration();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
			}
			else if ((_tokenSet_36.member(LA(1))) && (_tokenSet_38.member(LA(2)))) {
				expressionList();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
			}
			else if ((LA(1)==SEMI)) {
			}
			else {
				throw new NoViableAltException(LT(1), getFilename());
			}
			
			}
			forInit_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_5);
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
			_loop116:
			do {
				if ((LA(1)==COMMA)) {
					TokenAST tmp90_AST = null;
					if (inputState.guessing==0) {
						tmp90_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp90_AST);
					}
					match(COMMA);
					expression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop116;
				}
				
			} while (true);
			}
			expressionList_AST = (TokenAST)currentAST.root;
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
		returnAST = expressionList_AST;
	}
	
	public final void casesGroup() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST casesGroup_AST = null;
		
		try {      // for error handling
			{
			int _cnt99=0;
			_loop99:
			do {
				if ((LA(1)==LITERAL_case||LA(1)==LITERAL_default) && (_tokenSet_40.member(LA(2)))) {
					aCase();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					if ( _cnt99>=1 ) { break _loop99; } else {throw new NoViableAltException(LT(1), getFilename());}
				}
				
				_cnt99++;
			} while (true);
			}
			{
			_loop101:
			do {
				if ((_tokenSet_20.member(LA(1)))) {
					statement();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop101;
				}
				
			} while (true);
			}
			casesGroup_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_41);
			} else {
			  throw ex;
			}
		}
		returnAST = casesGroup_AST;
	}
	
	public final void tryBlock() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST tryBlock_AST = null;
		
		try {      // for error handling
			TokenAST tmp91_AST = null;
			if (inputState.guessing==0) {
				tmp91_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp91_AST);
			}
			match(LITERAL_try);
			compoundStatement(true, null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop110:
			do {
				if ((LA(1)==LITERAL_catch)) {
					handler();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop110;
				}
				
			} while (true);
			}
			{
			switch ( LA(1)) {
			case LITERAL_finally:
			{
				TokenAST tmp92_AST = null;
				if (inputState.guessing==0) {
					tmp92_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp92_AST);
				}
				match(LITERAL_finally);
				compoundStatement(true, null);
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case SEMI:
			case LITERAL_private:
			case LITERAL_public:
			case LITERAL_protected:
			case LITERAL_static:
			case LITERAL_transient:
			case LITERAL_final:
			case LITERAL_abstract:
			case LITERAL_native:
			case LITERAL_threadsafe:
			case LITERAL_synchronized:
			case LITERAL_volatile:
			case LITERAL_strictfp:
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			case IDENT:
			case LITERAL_class:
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
			case LITERAL_throw:
			case LITERAL_case:
			case LITERAL_default:
			case LITERAL_try:
			case PLUS:
			case MINUS:
			case INC:
			case DEC:
			case BNOT:
			case LNOT:
			case LITERAL_this:
			case LITERAL_super:
			case LITERAL_null:
			case LITERAL_new:
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			case LITERAL_true:
			case LITERAL_false:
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
				consumeUntil(_tokenSet_30);
			} else {
			  throw ex;
			}
		}
		returnAST = tryBlock_AST;
	}
	
	public final void aCase() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST aCase_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case LITERAL_case:
			{
				TokenAST tmp93_AST = null;
				if (inputState.guessing==0) {
					tmp93_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp93_AST);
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
				TokenAST tmp94_AST = null;
				if (inputState.guessing==0) {
					tmp94_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp94_AST);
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
			TokenAST tmp95_AST = null;
			if (inputState.guessing==0) {
				tmp95_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp95_AST);
			}
			match(COLON);
			aCase_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_42);
			} else {
			  throw ex;
			}
		}
		returnAST = aCase_AST;
	}
	
	public final void handler() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST handler_AST = null;
		Token  c = null;
		TokenAST c_AST = null;
		Definition param=null;
		
		try {      // for error handling
			c = LT(1);
			if (inputState.guessing==0) {
				c_AST = (TokenAST)astFactory.create(c);
				astFactory.addASTChild(currentAST, c_AST);
			}
			match(LITERAL_catch);
			TokenAST tmp96_AST = null;
			if (inputState.guessing==0) {
				tmp96_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp96_AST);
			}
			match(LPAREN);
			param=parameterDeclaration();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			TokenAST tmp97_AST = null;
			if (inputState.guessing==0) {
				tmp97_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp97_AST);
			}
			match(RPAREN);
			if ( inputState.guessing==0 ) {
				defineCatch(c, param);
			}
			compoundStatement(false, null);
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			if ( inputState.guessing==0 ) {
				popScope();
			}
			handler_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_43);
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
					TokenAST tmp98_AST = null;
					if (inputState.guessing==0) {
						tmp98_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp98_AST);
					}
					match(ASSIGN);
					break;
				}
				case PLUS_ASSIGN:
				{
					TokenAST tmp99_AST = null;
					if (inputState.guessing==0) {
						tmp99_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp99_AST);
					}
					match(PLUS_ASSIGN);
					break;
				}
				case MINUS_ASSIGN:
				{
					TokenAST tmp100_AST = null;
					if (inputState.guessing==0) {
						tmp100_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp100_AST);
					}
					match(MINUS_ASSIGN);
					break;
				}
				case STAR_ASSIGN:
				{
					TokenAST tmp101_AST = null;
					if (inputState.guessing==0) {
						tmp101_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp101_AST);
					}
					match(STAR_ASSIGN);
					break;
				}
				case DIV_ASSIGN:
				{
					TokenAST tmp102_AST = null;
					if (inputState.guessing==0) {
						tmp102_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp102_AST);
					}
					match(DIV_ASSIGN);
					break;
				}
				case MOD_ASSIGN:
				{
					TokenAST tmp103_AST = null;
					if (inputState.guessing==0) {
						tmp103_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp103_AST);
					}
					match(MOD_ASSIGN);
					break;
				}
				case SR_ASSIGN:
				{
					TokenAST tmp104_AST = null;
					if (inputState.guessing==0) {
						tmp104_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp104_AST);
					}
					match(SR_ASSIGN);
					break;
				}
				case BSR_ASSIGN:
				{
					TokenAST tmp105_AST = null;
					if (inputState.guessing==0) {
						tmp105_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp105_AST);
					}
					match(BSR_ASSIGN);
					break;
				}
				case SL_ASSIGN:
				{
					TokenAST tmp106_AST = null;
					if (inputState.guessing==0) {
						tmp106_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp106_AST);
					}
					match(SL_ASSIGN);
					break;
				}
				case BAND_ASSIGN:
				{
					TokenAST tmp107_AST = null;
					if (inputState.guessing==0) {
						tmp107_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp107_AST);
					}
					match(BAND_ASSIGN);
					break;
				}
				case BXOR_ASSIGN:
				{
					TokenAST tmp108_AST = null;
					if (inputState.guessing==0) {
						tmp108_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp108_AST);
					}
					match(BXOR_ASSIGN);
					break;
				}
				case BOR_ASSIGN:
				{
					TokenAST tmp109_AST = null;
					if (inputState.guessing==0) {
						tmp109_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp109_AST);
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
				if ( inputState.guessing==0 ) {
					assignmentExpression_AST = (TokenAST)currentAST.root;
					assignmentExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_ASSIGNMENT_EXPR,"AssignmentExpr")).add(assignmentExpression_AST));
					currentAST.root = assignmentExpression_AST;
					currentAST.child = assignmentExpression_AST!=null &&assignmentExpression_AST.getFirstChild()!=null ?
						assignmentExpression_AST.getFirstChild() : assignmentExpression_AST;
					currentAST.advanceChildToEnd();
				}
				break;
			}
			case SEMI:
			case RBRACK:
			case COMMA:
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
				consumeUntil(_tokenSet_28);
			} else {
			  throw ex;
			}
		}
		returnAST = assignmentExpression_AST;
	}
	
	public final void parameterList() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST parameterList_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			case IDENT:
			case LPAREN:
			case PLUS:
			case MINUS:
			case INC:
			case DEC:
			case BNOT:
			case LNOT:
			case LITERAL_this:
			case LITERAL_super:
			case LITERAL_null:
			case LITERAL_new:
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			case LITERAL_true:
			case LITERAL_false:
			{
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				_loop120:
				do {
					if ((LA(1)==COMMA)) {
						TokenAST tmp110_AST = null;
						if (inputState.guessing==0) {
							tmp110_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp110_AST);
						}
						match(COMMA);
						expression();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						break _loop120;
					}
					
				} while (true);
				}
				if ( inputState.guessing==0 ) {
					parameterList_AST = (TokenAST)currentAST.root;
					parameterList_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_PARAMETER_LIST,"ParameterList")).add(parameterList_AST));
					currentAST.root = parameterList_AST;
					currentAST.child = parameterList_AST!=null &&parameterList_AST.getFirstChild()!=null ?
						parameterList_AST.getFirstChild() : parameterList_AST;
					currentAST.advanceChildToEnd();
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
			parameterList_AST = (TokenAST)currentAST.root;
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
		returnAST = parameterList_AST;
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
				TokenAST tmp111_AST = null;
				if (inputState.guessing==0) {
					tmp111_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp111_AST);
				}
				match(QUESTION);
				conditionalExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp112_AST = null;
				if (inputState.guessing==0) {
					tmp112_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp112_AST);
				}
				match(COLON);
				conditionalExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					conditionalExpression_AST = (TokenAST)currentAST.root;
					conditionalExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_COND_TEST_EXPR,"ConditionalExpr")).add(conditionalExpression_AST));
					currentAST.root = conditionalExpression_AST;
					currentAST.child = conditionalExpression_AST!=null &&conditionalExpression_AST.getFirstChild()!=null ?
						conditionalExpression_AST.getFirstChild() : conditionalExpression_AST;
					currentAST.advanceChildToEnd();
				}
				break;
			}
			case SEMI:
			case RBRACK:
			case COMMA:
			case RCURLY:
			case ASSIGN:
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
				consumeUntil(_tokenSet_45);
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
			_loop128:
			do {
				if ((LA(1)==LOR)) {
					if ( inputState.guessing==0 ) {
						logicalOrExpression_AST = (TokenAST)currentAST.root;
						logicalOrExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_LOGICAL_EXPR,"logicalOrExpr")).add(logicalOrExpression_AST));
						currentAST.root = logicalOrExpression_AST;
						currentAST.child = logicalOrExpression_AST!=null &&logicalOrExpression_AST.getFirstChild()!=null ?
							logicalOrExpression_AST.getFirstChild() : logicalOrExpression_AST;
						currentAST.advanceChildToEnd();
					}
					TokenAST tmp113_AST = null;
					if (inputState.guessing==0) {
						tmp113_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp113_AST);
					}
					match(LOR);
					logicalAndExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop128;
				}
				
			} while (true);
			}
			logicalOrExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_46);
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
			_loop131:
			do {
				if ((LA(1)==LAND)) {
					if ( inputState.guessing==0 ) {
						logicalAndExpression_AST = (TokenAST)currentAST.root;
						logicalAndExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_LOGICAL_EXPR,"logicalAndExpr")).add(logicalAndExpression_AST));
						currentAST.root = logicalAndExpression_AST;
						currentAST.child = logicalAndExpression_AST!=null &&logicalAndExpression_AST.getFirstChild()!=null ?
							logicalAndExpression_AST.getFirstChild() : logicalAndExpression_AST;
						currentAST.advanceChildToEnd();
					}
					TokenAST tmp114_AST = null;
					if (inputState.guessing==0) {
						tmp114_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp114_AST);
					}
					match(LAND);
					inclusiveOrExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop131;
				}
				
			} while (true);
			}
			logicalAndExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_47);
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
			_loop134:
			do {
				if ((LA(1)==BOR)) {
					if ( inputState.guessing==0 ) {
						inclusiveOrExpression_AST = (TokenAST)currentAST.root;
						inclusiveOrExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_INCL_OR_EXPR,"InclusiveOrExpr")).add(inclusiveOrExpression_AST));
						currentAST.root = inclusiveOrExpression_AST;
						currentAST.child = inclusiveOrExpression_AST!=null &&inclusiveOrExpression_AST.getFirstChild()!=null ?
							inclusiveOrExpression_AST.getFirstChild() : inclusiveOrExpression_AST;
						currentAST.advanceChildToEnd();
					}
					TokenAST tmp115_AST = null;
					if (inputState.guessing==0) {
						tmp115_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp115_AST);
					}
					match(BOR);
					exclusiveOrExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop134;
				}
				
			} while (true);
			}
			inclusiveOrExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_48);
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
			_loop137:
			do {
				if ((LA(1)==BXOR)) {
					if ( inputState.guessing==0 ) {
						exclusiveOrExpression_AST = (TokenAST)currentAST.root;
						exclusiveOrExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_EXCL_OR_EXPR,"ExclusiveOrExpr")).add(exclusiveOrExpression_AST));
						currentAST.root = exclusiveOrExpression_AST;
						currentAST.child = exclusiveOrExpression_AST!=null &&exclusiveOrExpression_AST.getFirstChild()!=null ?
							exclusiveOrExpression_AST.getFirstChild() : exclusiveOrExpression_AST;
						currentAST.advanceChildToEnd();
					}
					TokenAST tmp116_AST = null;
					if (inputState.guessing==0) {
						tmp116_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp116_AST);
					}
					match(BXOR);
					andExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop137;
				}
				
			} while (true);
			}
			exclusiveOrExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_49);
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
			_loop140:
			do {
				if ((LA(1)==BAND)) {
					if ( inputState.guessing==0 ) {
						andExpression_AST = (TokenAST)currentAST.root;
						andExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_AND_EXPR,"AndExpr")).add(andExpression_AST));
						currentAST.root = andExpression_AST;
						currentAST.child = andExpression_AST!=null &&andExpression_AST.getFirstChild()!=null ?
							andExpression_AST.getFirstChild() : andExpression_AST;
						currentAST.advanceChildToEnd();
					}
					TokenAST tmp117_AST = null;
					if (inputState.guessing==0) {
						tmp117_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp117_AST);
					}
					match(BAND);
					equalityExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop140;
				}
				
			} while (true);
			}
			andExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_50);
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
			_loop144:
			do {
				if ((LA(1)==NOT_EQUAL||LA(1)==EQUAL)) {
					if ( inputState.guessing==0 ) {
						equalityExpression_AST = (TokenAST)currentAST.root;
						equalityExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_EQUAL_EXPR,"EqualityExpr")).add(equalityExpression_AST));
						currentAST.root = equalityExpression_AST;
						currentAST.child = equalityExpression_AST!=null &&equalityExpression_AST.getFirstChild()!=null ?
							equalityExpression_AST.getFirstChild() : equalityExpression_AST;
						currentAST.advanceChildToEnd();
					}
					{
					switch ( LA(1)) {
					case NOT_EQUAL:
					{
						TokenAST tmp118_AST = null;
						if (inputState.guessing==0) {
							tmp118_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp118_AST);
						}
						match(NOT_EQUAL);
						break;
					}
					case EQUAL:
					{
						TokenAST tmp119_AST = null;
						if (inputState.guessing==0) {
							tmp119_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp119_AST);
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
					break _loop144;
				}
				
			} while (true);
			}
			equalityExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_51);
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
		Reference ref;
		
		try {      // for error handling
			shiftExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			switch ( LA(1)) {
			case SEMI:
			case RBRACK:
			case COMMA:
			case RCURLY:
			case ASSIGN:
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
			{
				{
				_loop149:
				do {
					if (((LA(1) >= LT && LA(1) <= GE))) {
						if ( inputState.guessing==0 ) {
							relationalExpression_AST = (TokenAST)currentAST.root;
							relationalExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_REL_EXPR,"RelationalExpr")).add(relationalExpression_AST));
							currentAST.root = relationalExpression_AST;
							currentAST.child = relationalExpression_AST!=null &&relationalExpression_AST.getFirstChild()!=null ?
								relationalExpression_AST.getFirstChild() : relationalExpression_AST;
							currentAST.advanceChildToEnd();
						}
						{
						switch ( LA(1)) {
						case LT:
						{
							TokenAST tmp120_AST = null;
							if (inputState.guessing==0) {
								tmp120_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp120_AST);
							}
							match(LT);
							break;
						}
						case GT:
						{
							TokenAST tmp121_AST = null;
							if (inputState.guessing==0) {
								tmp121_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp121_AST);
							}
							match(GT);
							break;
						}
						case LE:
						{
							TokenAST tmp122_AST = null;
							if (inputState.guessing==0) {
								tmp122_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp122_AST);
							}
							match(LE);
							break;
						}
						case GE:
						{
							TokenAST tmp123_AST = null;
							if (inputState.guessing==0) {
								tmp123_AST = (TokenAST)astFactory.create(LT(1));
								astFactory.addASTChild(currentAST, tmp123_AST);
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
						break _loop149;
					}
					
				} while (true);
				}
				break;
			}
			case LITERAL_instanceof:
			{
				TokenAST tmp124_AST = null;
				if (inputState.guessing==0) {
					tmp124_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp124_AST);
				}
				match(LITERAL_instanceof);
				ref=typeSpec();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				if ( inputState.guessing==0 ) {
					relationalExpression_AST = (TokenAST)currentAST.root;
					relationalExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_INSTANCE_EXPR,"InstanceExpr")).add(relationalExpression_AST));
					currentAST.root = relationalExpression_AST;
					currentAST.child = relationalExpression_AST!=null &&relationalExpression_AST.getFirstChild()!=null ?
						relationalExpression_AST.getFirstChild() : relationalExpression_AST;
					currentAST.advanceChildToEnd();
				}
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			relationalExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_52);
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
			_loop153:
			do {
				if (((LA(1) >= SL && LA(1) <= BSR))) {
					if ( inputState.guessing==0 ) {
						shiftExpression_AST = (TokenAST)currentAST.root;
						shiftExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_SHIFT_EXPR,"ShiftExpr")).add(shiftExpression_AST));
						currentAST.root = shiftExpression_AST;
						currentAST.child = shiftExpression_AST!=null &&shiftExpression_AST.getFirstChild()!=null ?
							shiftExpression_AST.getFirstChild() : shiftExpression_AST;
						currentAST.advanceChildToEnd();
					}
					{
					switch ( LA(1)) {
					case SL:
					{
						TokenAST tmp125_AST = null;
						if (inputState.guessing==0) {
							tmp125_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp125_AST);
						}
						match(SL);
						break;
					}
					case SR:
					{
						TokenAST tmp126_AST = null;
						if (inputState.guessing==0) {
							tmp126_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp126_AST);
						}
						match(SR);
						break;
					}
					case BSR:
					{
						TokenAST tmp127_AST = null;
						if (inputState.guessing==0) {
							tmp127_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp127_AST);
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
					break _loop153;
				}
				
			} while (true);
			}
			shiftExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_53);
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
			_loop157:
			do {
				if ((LA(1)==PLUS||LA(1)==MINUS)) {
					if ( inputState.guessing==0 ) {
						additiveExpression_AST = (TokenAST)currentAST.root;
						additiveExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_ADD_EXPR,"AddExpr")).add(additiveExpression_AST));
						currentAST.root = additiveExpression_AST;
						currentAST.child = additiveExpression_AST!=null &&additiveExpression_AST.getFirstChild()!=null ?
							additiveExpression_AST.getFirstChild() : additiveExpression_AST;
						currentAST.advanceChildToEnd();
					}
					{
					switch ( LA(1)) {
					case PLUS:
					{
						TokenAST tmp128_AST = null;
						if (inputState.guessing==0) {
							tmp128_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp128_AST);
						}
						match(PLUS);
						break;
					}
					case MINUS:
					{
						TokenAST tmp129_AST = null;
						if (inputState.guessing==0) {
							tmp129_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp129_AST);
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
					break _loop157;
				}
				
			} while (true);
			}
			additiveExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_54);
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
			unaryExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop161:
			do {
				if ((_tokenSet_55.member(LA(1)))) {
					if ( inputState.guessing==0 ) {
						multiplicativeExpression_AST = (TokenAST)currentAST.root;
						multiplicativeExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_MULT_EXPR,"MultiplicativeExpr")).add(multiplicativeExpression_AST));
						currentAST.root = multiplicativeExpression_AST;
						currentAST.child = multiplicativeExpression_AST!=null &&multiplicativeExpression_AST.getFirstChild()!=null ?
							multiplicativeExpression_AST.getFirstChild() : multiplicativeExpression_AST;
						currentAST.advanceChildToEnd();
					}
					{
					switch ( LA(1)) {
					case STAR:
					{
						TokenAST tmp130_AST = null;
						if (inputState.guessing==0) {
							tmp130_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp130_AST);
						}
						match(STAR);
						break;
					}
					case DIV:
					{
						TokenAST tmp131_AST = null;
						if (inputState.guessing==0) {
							tmp131_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp131_AST);
						}
						match(DIV);
						break;
					}
					case MOD:
					{
						TokenAST tmp132_AST = null;
						if (inputState.guessing==0) {
							tmp132_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp132_AST);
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
					unaryExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
				}
				else {
					break _loop161;
				}
				
			} while (true);
			}
			multiplicativeExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_56);
			} else {
			  throw ex;
			}
		}
		returnAST = multiplicativeExpression_AST;
	}
	
	public final void unaryExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST unaryExpression_AST = null;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case PLUS:
			case MINUS:
			case INC:
			case DEC:
			{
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
					unaryExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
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
					unaryExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case MINUS:
				{
					TokenAST tmp135_AST = null;
					if (inputState.guessing==0) {
						tmp135_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp135_AST);
					}
					match(MINUS);
					unaryExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					break;
				}
				case PLUS:
				{
					TokenAST tmp136_AST = null;
					if (inputState.guessing==0) {
						tmp136_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp136_AST);
					}
					match(PLUS);
					unaryExpression();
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
				if ( inputState.guessing==0 ) {
					unaryExpression_AST = (TokenAST)currentAST.root;
					unaryExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_UNARY_EXPR,"UnaryExpr")).add(unaryExpression_AST));
					currentAST.root = unaryExpression_AST;
					currentAST.child = unaryExpression_AST!=null &&unaryExpression_AST.getFirstChild()!=null ?
						unaryExpression_AST.getFirstChild() : unaryExpression_AST;
					currentAST.advanceChildToEnd();
				}
				break;
			}
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			case IDENT:
			case LPAREN:
			case BNOT:
			case LNOT:
			case LITERAL_this:
			case LITERAL_super:
			case LITERAL_null:
			case LITERAL_new:
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			case LITERAL_true:
			case LITERAL_false:
			{
				unaryExpressionNotPlusMinus();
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
			unaryExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_57);
			} else {
			  throw ex;
			}
		}
		returnAST = unaryExpression_AST;
	}
	
	public final void unaryExpressionNotPlusMinus() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST unaryExpressionNotPlusMinus_AST = null;
		Reference ref;
		//boolean saveRef = false;
		
		
		try {      // for error handling
			switch ( LA(1)) {
			case BNOT:
			{
				TokenAST tmp137_AST = null;
				if (inputState.guessing==0) {
					tmp137_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp137_AST);
				}
				match(BNOT);
				unaryExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				unaryExpressionNotPlusMinus_AST = (TokenAST)currentAST.root;
				break;
			}
			case LNOT:
			{
				TokenAST tmp138_AST = null;
				if (inputState.guessing==0) {
					tmp138_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp138_AST);
				}
				match(LNOT);
				unaryExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				unaryExpressionNotPlusMinus_AST = (TokenAST)currentAST.root;
				break;
			}
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			case IDENT:
			case LPAREN:
			case LITERAL_this:
			case LITERAL_super:
			case LITERAL_null:
			case LITERAL_new:
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			case LITERAL_true:
			case LITERAL_false:
			{
				{
				if ((LA(1)==LPAREN) && ((LA(2) >= LITERAL_void && LA(2) <= LITERAL_double))) {
					TokenAST tmp139_AST = null;
					if (inputState.guessing==0) {
						tmp139_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp139_AST);
					}
					match(LPAREN);
					ref=builtInTypeSpec();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp140_AST = null;
					if (inputState.guessing==0) {
						tmp140_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp140_AST);
					}
					match(RPAREN);
					unaryExpression();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						unaryExpressionNotPlusMinus_AST = (TokenAST)currentAST.root;
						unaryExpressionNotPlusMinus_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_CAST_EXPR,"CastExpr")).add(unaryExpressionNotPlusMinus_AST));
						currentAST.root = unaryExpressionNotPlusMinus_AST;
						currentAST.child = unaryExpressionNotPlusMinus_AST!=null &&unaryExpressionNotPlusMinus_AST.getFirstChild()!=null ?
							unaryExpressionNotPlusMinus_AST.getFirstChild() : unaryExpressionNotPlusMinus_AST;
						currentAST.advanceChildToEnd();
					}
				}
				else {
					boolean synPredMatched168 = false;
					if (((LA(1)==LPAREN) && (LA(2)==IDENT))) {
						int _m168 = mark();
						synPredMatched168 = true;
						inputState.guessing++;
						try {
							{
							match(LPAREN);
							classTypeSpec();
							match(RPAREN);
							unaryExpressionNotPlusMinus();
							}
						}
						catch (RecognitionException pe) {
							synPredMatched168 = false;
						}
						rewind(_m168);
						inputState.guessing--;
					}
					if ( synPredMatched168 ) {
						TokenAST tmp141_AST = null;
						if (inputState.guessing==0) {
							tmp141_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp141_AST);
						}
						match(LPAREN);
						ref=classTypeSpec();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						TokenAST tmp142_AST = null;
						if (inputState.guessing==0) {
							tmp142_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp142_AST);
						}
						match(RPAREN);
						unaryExpressionNotPlusMinus();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						if ( inputState.guessing==0 ) {
							unaryExpressionNotPlusMinus_AST = (TokenAST)currentAST.root;
							unaryExpressionNotPlusMinus_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_CAST_EXPR,"CastExpr")).add(unaryExpressionNotPlusMinus_AST));
									//if (saveRef) {
									  //reference(#unaryExpressionNotPlusMinus);
									  //_savingExpression = false;
									//}
								
							currentAST.root = unaryExpressionNotPlusMinus_AST;
							currentAST.child = unaryExpressionNotPlusMinus_AST!=null &&unaryExpressionNotPlusMinus_AST.getFirstChild()!=null ?
								unaryExpressionNotPlusMinus_AST.getFirstChild() : unaryExpressionNotPlusMinus_AST;
							currentAST.advanceChildToEnd();
						}
					}
					else if ((_tokenSet_58.member(LA(1))) && (_tokenSet_59.member(LA(2)))) {
						postfixExpression();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
					}
					else {
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					unaryExpressionNotPlusMinus_AST = (TokenAST)currentAST.root;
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
					consumeUntil(_tokenSet_57);
				} else {
				  throw ex;
				}
			}
			returnAST = unaryExpressionNotPlusMinus_AST;
		}
		
	public final void postfixExpression() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST postfixExpression_AST = null;
		Token tok;
		boolean saveRef = false;
		boolean makeNode = false;
		
		try {      // for error handling
			{
			primaryExpression();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			_loop175:
			do {
				switch ( LA(1)) {
				case DOT:
				{
					TokenAST tmp143_AST = null;
					if (inputState.guessing==0) {
						tmp143_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp143_AST);
					}
					match(DOT);
					{
					switch ( LA(1)) {
					case IDENT:
					{
						TokenAST tmp144_AST = null;
						if (inputState.guessing==0) {
							tmp144_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp144_AST);
						}
						match(IDENT);
						break;
					}
					case LITERAL_this:
					{
						TokenAST tmp145_AST = null;
						if (inputState.guessing==0) {
							tmp145_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp145_AST);
						}
						match(LITERAL_this);
						break;
					}
					case LITERAL_class:
					{
						TokenAST tmp146_AST = null;
						if (inputState.guessing==0) {
							tmp146_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp146_AST);
						}
						match(LITERAL_class);
						break;
					}
					case LITERAL_new:
					{
						newExpression();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						break;
					}
					case LITERAL_super:
					{
						TokenAST tmp147_AST = null;
						if (inputState.guessing==0) {
							tmp147_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp147_AST);
						}
						match(LITERAL_super);
						break;
					}
					default:
					{
						throw new NoViableAltException(LT(1), getFilename());
					}
					}
					}
					if ( inputState.guessing==0 ) {
						makeNode = true;
								  //if (!_savingExpression) _savingExpression=saveRef=true;
								
					}
					break;
				}
				case LPAREN:
				{
					TokenAST tmp148_AST = null;
					if (inputState.guessing==0) {
						tmp148_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp148_AST);
					}
					match(LPAREN);
					if ( inputState.guessing==0 ) {
						makeNode = true;
								  //if (!_savingExpression) _savingExpression=saveRef=true;
								
					}
					parameterList();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					TokenAST tmp149_AST = null;
					if (inputState.guessing==0) {
						tmp149_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp149_AST);
					}
					match(RPAREN);
					break;
				}
				default:
					if ((LA(1)==LBRACK) && (LA(2)==RBRACK)) {
						{
						int _cnt174=0;
						_loop174:
						do {
							if ((LA(1)==LBRACK)) {
								TokenAST tmp150_AST = null;
								if (inputState.guessing==0) {
									tmp150_AST = (TokenAST)astFactory.create(LT(1));
									astFactory.addASTChild(currentAST, tmp150_AST);
								}
								match(LBRACK);
								TokenAST tmp151_AST = null;
								if (inputState.guessing==0) {
									tmp151_AST = (TokenAST)astFactory.create(LT(1));
									astFactory.addASTChild(currentAST, tmp151_AST);
								}
								match(RBRACK);
							}
							else {
								if ( _cnt174>=1 ) { break _loop174; } else {throw new NoViableAltException(LT(1), getFilename());}
							}
							
							_cnt174++;
						} while (true);
						}
						TokenAST tmp152_AST = null;
						if (inputState.guessing==0) {
							tmp152_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp152_AST);
						}
						match(DOT);
						TokenAST tmp153_AST = null;
						if (inputState.guessing==0) {
							tmp153_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp153_AST);
						}
						match(LITERAL_class);
					}
					else if ((LA(1)==LBRACK) && (_tokenSet_36.member(LA(2)))) {
						TokenAST tmp154_AST = null;
						if (inputState.guessing==0) {
							tmp154_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp154_AST);
						}
						match(LBRACK);
						if ( inputState.guessing==0 ) {
							makeNode = true;
									  //if (!_savingExpression) _savingExpression=saveRef=true;
									
						}
						expression();
						if (inputState.guessing==0) {
							astFactory.addASTChild(currentAST, returnAST);
						}
						TokenAST tmp155_AST = null;
						if (inputState.guessing==0) {
							tmp155_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp155_AST);
						}
						match(RBRACK);
					}
				else {
					break _loop175;
				}
				}
			} while (true);
			}
			{
			switch ( LA(1)) {
			case INC:
			case DEC:
			{
				{
				switch ( LA(1)) {
				case INC:
				{
					TokenAST tmp156_AST = null;
					if (inputState.guessing==0) {
						tmp156_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp156_AST);
					}
					match(INC);
					break;
				}
				case DEC:
				{
					TokenAST tmp157_AST = null;
					if (inputState.guessing==0) {
						tmp157_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp157_AST);
					}
					match(DEC);
					break;
				}
				default:
				{
					throw new NoViableAltException(LT(1), getFilename());
				}
				}
				}
				if ( inputState.guessing==0 ) {
					makeNode=true;
				}
				break;
			}
			case SEMI:
			case RBRACK:
			case STAR:
			case COMMA:
			case RCURLY:
			case ASSIGN:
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
			case LITERAL_instanceof:
			case SL:
			case SR:
			case BSR:
			case PLUS:
			case MINUS:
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
			}
			if ( inputState.guessing==0 ) {
				postfixExpression_AST = (TokenAST)currentAST.root;
				if (makeNode || saveRef)
					  postfixExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_POSTFIX_EXPR,"PostfixExpr")).add(postfixExpression_AST));
					  //if (saveRef) {
						//reference(#postfixExpression);
						//_savingExpression = false;
					  //}
					
				currentAST.root = postfixExpression_AST;
				currentAST.child = postfixExpression_AST!=null &&postfixExpression_AST.getFirstChild()!=null ?
					postfixExpression_AST.getFirstChild() : postfixExpression_AST;
				currentAST.advanceChildToEnd();
			}
			postfixExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_57);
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
		boolean makeNode = false;
		//saveRef = false;
		Reference ref; Token tok;
		
		try {      // for error handling
			{
			switch ( LA(1)) {
			case IDENT:
			{
				tok=ident();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LITERAL_new:
			{
				newExpression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case NUM_INT:
			case CHAR_LITERAL:
			case STRING_LITERAL:
			case NUM_FLOAT:
			case LITERAL_true:
			case LITERAL_false:
			{
				constant();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				break;
			}
			case LITERAL_super:
			{
				TokenAST tmp158_AST = null;
				if (inputState.guessing==0) {
					tmp158_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp158_AST);
				}
				match(LITERAL_super);
				break;
			}
			case LITERAL_this:
			{
				TokenAST tmp159_AST = null;
				if (inputState.guessing==0) {
					tmp159_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp159_AST);
				}
				match(LITERAL_this);
				break;
			}
			case LITERAL_null:
			{
				TokenAST tmp160_AST = null;
				if (inputState.guessing==0) {
					tmp160_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp160_AST);
				}
				match(LITERAL_null);
				break;
			}
			case LPAREN:
			{
				TokenAST tmp161_AST = null;
				if (inputState.guessing==0) {
					tmp161_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp161_AST);
				}
				match(LPAREN);
				expression();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp162_AST = null;
				if (inputState.guessing==0) {
					tmp162_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp162_AST);
				}
				match(RPAREN);
				if ( inputState.guessing==0 ) {
					makeNode = true;
				}
				break;
			}
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			{
				ref=builtInType();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				_loop181:
				do {
					if ((LA(1)==LBRACK)) {
						TokenAST tmp163_AST = null;
						if (inputState.guessing==0) {
							tmp163_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp163_AST);
						}
						match(LBRACK);
						TokenAST tmp164_AST = null;
						if (inputState.guessing==0) {
							tmp164_AST = (TokenAST)astFactory.create(LT(1));
							astFactory.addASTChild(currentAST, tmp164_AST);
						}
						match(RBRACK);
					}
					else {
						break _loop181;
					}
					
				} while (true);
				}
				TokenAST tmp165_AST = null;
				if (inputState.guessing==0) {
					tmp165_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp165_AST);
				}
				match(DOT);
				TokenAST tmp166_AST = null;
				if (inputState.guessing==0) {
					tmp166_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp166_AST);
				}
				match(LITERAL_class);
				if ( inputState.guessing==0 ) {
					makeNode = true;
				}
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				primaryExpression_AST = (TokenAST)currentAST.root;
				if (makeNode) { primaryExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_PRIMARY_EXPR,"PrimaryExpr")).add(primaryExpression_AST)); }
					
				currentAST.root = primaryExpression_AST;
				currentAST.child = primaryExpression_AST!=null &&primaryExpression_AST.getFirstChild()!=null ?
					primaryExpression_AST.getFirstChild() : primaryExpression_AST;
				currentAST.advanceChildToEnd();
			}
			primaryExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_27);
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
		Reference superClass = null;
		boolean savingBackup = false;
		
		try {      // for error handling
			TokenAST tmp167_AST = null;
			if (inputState.guessing==0) {
				tmp167_AST = (TokenAST)astFactory.create(LT(1));
				astFactory.addASTChild(currentAST, tmp167_AST);
			}
			match(LITERAL_new);
			superClass=type();
			if (inputState.guessing==0) {
				astFactory.addASTChild(currentAST, returnAST);
			}
			{
			switch ( LA(1)) {
			case LPAREN:
			{
				TokenAST tmp168_AST = null;
				if (inputState.guessing==0) {
					tmp168_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp168_AST);
				}
				match(LPAREN);
				parameterList();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				TokenAST tmp169_AST = null;
				if (inputState.guessing==0) {
					tmp169_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp169_AST);
				}
				match(RPAREN);
				{
				switch ( LA(1)) {
				case LCURLY:
				{
					if ( inputState.guessing==0 ) {
						defineClass(null, superClass, null,
									new Modifiers());
								  savingBackup = _savingExpression;
								  _savingExpression = false;
					}
					classBlock(null);
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						popScope();
								  _savingExpression = savingBackup;
					}
					break;
				}
				case SEMI:
				case LBRACK:
				case RBRACK:
				case DOT:
				case STAR:
				case COMMA:
				case RCURLY:
				case ASSIGN:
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
				case LITERAL_instanceof:
				case SL:
				case SR:
				case BSR:
				case PLUS:
				case MINUS:
				case DIV:
				case MOD:
				case INC:
				case DEC:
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
			case LBRACK:
			{
				newArrayDeclarator();
				if (inputState.guessing==0) {
					astFactory.addASTChild(currentAST, returnAST);
				}
				{
				switch ( LA(1)) {
				case LCURLY:
				{
					if ( inputState.guessing==0 ) {
						savingBackup = _savingExpression;
								  _savingExpression = false;
					}
					arrayInitializer();
					if (inputState.guessing==0) {
						astFactory.addASTChild(currentAST, returnAST);
					}
					if ( inputState.guessing==0 ) {
						_savingExpression = savingBackup;
					}
					break;
				}
				case SEMI:
				case LBRACK:
				case RBRACK:
				case DOT:
				case STAR:
				case COMMA:
				case RCURLY:
				case ASSIGN:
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
				case LITERAL_instanceof:
				case SL:
				case SR:
				case BSR:
				case PLUS:
				case MINUS:
				case DIV:
				case MOD:
				case INC:
				case DEC:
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
			if ( inputState.guessing==0 ) {
				newExpression_AST = (TokenAST)currentAST.root;
				newExpression_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_NEW_EXPR,"NewExpr")).add(newExpression_AST));
				currentAST.root = newExpression_AST;
				currentAST.child = newExpression_AST!=null &&newExpression_AST.getFirstChild()!=null ?
					newExpression_AST.getFirstChild() : newExpression_AST;
				currentAST.advanceChildToEnd();
			}
			newExpression_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_27);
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
			{
			switch ( LA(1)) {
			case NUM_INT:
			{
				TokenAST tmp170_AST = null;
				if (inputState.guessing==0) {
					tmp170_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp170_AST);
				}
				match(NUM_INT);
				break;
			}
			case CHAR_LITERAL:
			{
				TokenAST tmp171_AST = null;
				if (inputState.guessing==0) {
					tmp171_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp171_AST);
				}
				match(CHAR_LITERAL);
				break;
			}
			case STRING_LITERAL:
			{
				TokenAST tmp172_AST = null;
				if (inputState.guessing==0) {
					tmp172_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp172_AST);
				}
				match(STRING_LITERAL);
				break;
			}
			case NUM_FLOAT:
			{
				TokenAST tmp173_AST = null;
				if (inputState.guessing==0) {
					tmp173_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp173_AST);
				}
				match(NUM_FLOAT);
				break;
			}
			case LITERAL_true:
			{
				TokenAST tmp174_AST = null;
				if (inputState.guessing==0) {
					tmp174_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp174_AST);
				}
				match(LITERAL_true);
				break;
			}
			case LITERAL_false:
			{
				TokenAST tmp175_AST = null;
				if (inputState.guessing==0) {
					tmp175_AST = (TokenAST)astFactory.create(LT(1));
					astFactory.addASTChild(currentAST, tmp175_AST);
				}
				match(LITERAL_false);
				break;
			}
			default:
			{
				throw new NoViableAltException(LT(1), getFilename());
			}
			}
			}
			if ( inputState.guessing==0 ) {
				constant_AST = (TokenAST)currentAST.root;
				constant_AST = (TokenAST)astFactory.make( (new ASTArray(2)).add((TokenAST)astFactory.create(INODE_CONSTANT,"Constant")).add(constant_AST));
				currentAST.root = constant_AST;
				currentAST.child = constant_AST!=null &&constant_AST.getFirstChild()!=null ?
					constant_AST.getFirstChild() : constant_AST;
				currentAST.advanceChildToEnd();
			}
			constant_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_27);
			} else {
			  throw ex;
			}
		}
		returnAST = constant_AST;
	}
	
	public final void newArrayDeclarator() throws RecognitionException, TokenStreamException {
		
		returnAST = null;
		ASTPair currentAST = new ASTPair();
		TokenAST newArrayDeclarator_AST = null;
		
		try {      // for error handling
			{
			int _cnt189=0;
			_loop189:
			do {
				if ((LA(1)==LBRACK) && (_tokenSet_60.member(LA(2)))) {
					TokenAST tmp176_AST = null;
					if (inputState.guessing==0) {
						tmp176_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp176_AST);
					}
					match(LBRACK);
					{
					switch ( LA(1)) {
					case LITERAL_void:
					case LITERAL_boolean:
					case LITERAL_byte:
					case LITERAL_char:
					case LITERAL_short:
					case LITERAL_int:
					case LITERAL_float:
					case LITERAL_long:
					case LITERAL_double:
					case IDENT:
					case LPAREN:
					case PLUS:
					case MINUS:
					case INC:
					case DEC:
					case BNOT:
					case LNOT:
					case LITERAL_this:
					case LITERAL_super:
					case LITERAL_null:
					case LITERAL_new:
					case NUM_INT:
					case CHAR_LITERAL:
					case STRING_LITERAL:
					case NUM_FLOAT:
					case LITERAL_true:
					case LITERAL_false:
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
					TokenAST tmp177_AST = null;
					if (inputState.guessing==0) {
						tmp177_AST = (TokenAST)astFactory.create(LT(1));
						astFactory.addASTChild(currentAST, tmp177_AST);
					}
					match(RBRACK);
				}
				else {
					if ( _cnt189>=1 ) { break _loop189; } else {throw new NoViableAltException(LT(1), getFilename());}
				}
				
				_cnt189++;
			} while (true);
			}
			newArrayDeclarator_AST = (TokenAST)currentAST.root;
		}
		catch (RecognitionException ex) {
			if (inputState.guessing==0) {
				reportError(ex);
				consume();
				consumeUntil(_tokenSet_61);
			} else {
			  throw ex;
			}
		}
		returnAST = newArrayDeclarator_AST;
	}
	
	
	public static final String[] _tokenNames = {
		"<0>",
		"EOF",
		"<2>",
		"NULL_TREE_LOOKAHEAD",
		"INODE_SPECIAL",
		"INODE_FILE",
		"INODE_MODULE",
		"INODE_IMPORT",
		"INODE_BLOCK",
		"INODE_CALL_ARGUMENTS",
		"INODE_DEFINE_ARGUMENTS",
		"INODE_CLASS",
		"INODE_METHOD",
		"INODE_ROUTINE",
		"INODE_VARIABLE",
		"INODE_QUALIFIERS",
		"INODE_NAME",
		"INODE_INHERIT",
		"INODE_COMMENT",
		"INODE_TYPE",
		"INODE_STATEMENT",
		"INODE_ARRAY_INITIALIZER",
		"INODE_EXPRESSION",
		"INODE_ASSIGNMENT_EXPR",
		"INODE_COND_TEST_EXPR",
		"INODE_LOGICAL_EXPR",
		"INODE_INCL_OR_EXPR",
		"INODE_EXCL_OR_EXPR",
		"INODE_AND_EXPR",
		"INODE_EQUAL_EXPR",
		"INODE_REL_EXPR",
		"INODE_SHIFT_EXPR",
		"INODE_ADD_EXPR",
		"INODE_MULT_EXPR",
		"INODE_CAST_EXPR",
		"INODE_POSTFIX_EXPR",
		"INODE_PRIMARY_EXPR",
		"INODE_NEW_EXPR",
		"INODE_UNARY_EXPR",
		"INODE_INSTANCE_EXPR",
		"INODE_PARAMETER_LIST",
		"INODE_CONSTANT",
		"DOC_COMMENT_BEGIN",
		"ML_COMMENT_BEGIN",
		"SL_COMMENT_BEGIN",
		"WORD",
		"PUNCTUATION",
		"SPECIALS",
		"NEWLINE",
		"P_STAR",
		"ML_COMMENT_END",
		"SPACE",
		"\"package\"",
		"SEMI",
		"\"import\"",
		"\"private\"",
		"\"public\"",
		"\"protected\"",
		"\"static\"",
		"\"transient\"",
		"\"final\"",
		"\"abstract\"",
		"\"native\"",
		"\"threadsafe\"",
		"\"synchronized\"",
		"\"volatile\"",
		"\"strictfp\"",
		"LBRACK",
		"RBRACK",
		"\"void\"",
		"\"boolean\"",
		"\"byte\"",
		"\"char\"",
		"\"short\"",
		"\"int\"",
		"\"float\"",
		"\"long\"",
		"\"double\"",
		"IDENT",
		"DOT",
		"STAR",
		"\"class\"",
		"\"extends\"",
		"\"implements\"",
		"COMMA",
		"\"interface\"",
		"LCURLY",
		"RCURLY",
		"ASSIGN",
		"\"throws\"",
		"LPAREN",
		"RPAREN",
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
		"\"throw\"",
		"\"case\"",
		"\"default\"",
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
		"\"instanceof\"",
		"SL",
		"SR",
		"BSR",
		"PLUS",
		"MINUS",
		"DIV",
		"MOD",
		"INC",
		"DEC",
		"BNOT",
		"LNOT",
		"\"this\"",
		"\"super\"",
		"\"null\"",
		"\"new\"",
		"NUM_INT",
		"CHAR_LITERAL",
		"STRING_LITERAL",
		"NUM_FLOAT",
		"\"true\"",
		"\"false\"",
		"WS",
		"ESC",
		"HEX_DIGIT",
		"VOCAB",
		"EXPONENT",
		"FLOAT_SUFFIX"
	};
	
	private static final long _tokenSet_0_data_[] = { -27021597764222976L, 2228231L, 0L, 0L };
	public static final BitSet _tokenSet_0 = new BitSet(_tokenSet_0_data_);
	private static final long _tokenSet_1_data_[] = { 2L, 0L, 0L };
	public static final BitSet _tokenSet_1 = new BitSet(_tokenSet_1_data_);
	private static final long _tokenSet_2_data_[] = { -9007199254740990L, 2228231L, 0L, 0L };
	public static final BitSet _tokenSet_2 = new BitSet(_tokenSet_2_data_);
	private static final long _tokenSet_3_data_[] = { -27021597764222974L, 2228231L, 0L, 0L };
	public static final BitSet _tokenSet_3 = new BitSet(_tokenSet_3_data_);
	private static final long _tokenSet_4_data_[] = { 9007199254740992L, 9223354445169442840L, 0L, 0L };
	public static final BitSet _tokenSet_4 = new BitSet(_tokenSet_4_data_);
	private static final long _tokenSet_5_data_[] = { 9007199254740992L, 0L, 0L };
	public static final BitSet _tokenSet_5 = new BitSet(_tokenSet_5_data_);
	private static final long _tokenSet_6_data_[] = { 0L, 2260960L, 0L, 0L };
	public static final BitSet _tokenSet_6 = new BitSet(_tokenSet_6_data_);
	private static final long _tokenSet_7_data_[] = { -27021597764222974L, 4397591592935L, 33552768L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_7 = new BitSet(_tokenSet_7_data_);
	private static final long _tokenSet_8_data_[] = { -27021597764222974L, 14843879L, 0L, 0L };
	public static final BitSet _tokenSet_8 = new BitSet(_tokenSet_8_data_);
	private static final long _tokenSet_9_data_[] = { 9007199254740992L, 9223354445097615376L, 0L, 0L };
	public static final BitSet _tokenSet_9 = new BitSet(_tokenSet_9_data_);
	private static final long _tokenSet_10_data_[] = { -36028797018963968L, 2260967L, 0L, 0L };
	public static final BitSet _tokenSet_10 = new BitSet(_tokenSet_10_data_);
	private static final long _tokenSet_11_data_[] = { 9007199254740992L, 9223354445164757016L, 0L, 0L };
	public static final BitSet _tokenSet_11 = new BitSet(_tokenSet_11_data_);
	private static final long _tokenSet_12_data_[] = { 0L, 67108872L, 0L, 0L };
	public static final BitSet _tokenSet_12 = new BitSet(_tokenSet_12_data_);
	private static final long _tokenSet_13_data_[] = { 9007199254740992L, -17591684988904L, 8191L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_13 = new BitSet(_tokenSet_13_data_);
	private static final long _tokenSet_14_data_[] = { 0L, 4194304L, 0L, 0L };
	public static final BitSet _tokenSet_14 = new BitSet(_tokenSet_14_data_);
	private static final long _tokenSet_15_data_[] = { -27021597764222974L, -13194173874177L, 33554431L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_15 = new BitSet(_tokenSet_15_data_);
	private static final long _tokenSet_16_data_[] = { -36028797018963968L, 69402607L, 0L, 0L };
	public static final BitSet _tokenSet_16 = new BitSet(_tokenSet_16_data_);
	private static final long _tokenSet_17_data_[] = { 0L, 49160L, 0L, 0L };
	public static final BitSet _tokenSet_17 = new BitSet(_tokenSet_17_data_);
	private static final long _tokenSet_18_data_[] = { 9007199254740992L, 17825800L, 0L, 0L };
	public static final BitSet _tokenSet_18 = new BitSet(_tokenSet_18_data_);
	private static final long _tokenSet_19_data_[] = { -27021597764222976L, 14843879L, 0L, 0L };
	public static final BitSet _tokenSet_19 = new BitSet(_tokenSet_19_data_);
	private static final long _tokenSet_20_data_[] = { -27021597764222976L, 2747239923687L, 33552768L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_20 = new BitSet(_tokenSet_20_data_);
	private static final long _tokenSet_21_data_[] = { -27021597764222976L, 17591731126247L, 33552768L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_21 = new BitSet(_tokenSet_21_data_);
	private static final long _tokenSet_22_data_[] = { 9007199254740992L, 37748744L, 0L, 0L };
	public static final BitSet _tokenSet_22 = new BitSet(_tokenSet_22_data_);
	private static final long _tokenSet_23_data_[] = { 9007199254740992L, 4194304L, 0L, 0L };
	public static final BitSet _tokenSet_23 = new BitSet(_tokenSet_23_data_);
	private static final long _tokenSet_24_data_[] = { 9007199254740992L, 1048576L, 0L, 0L };
	public static final BitSet _tokenSet_24 = new BitSet(_tokenSet_24_data_);
	private static final long _tokenSet_25_data_[] = { 9007199254740992L, 9437184L, 0L, 0L };
	public static final BitSet _tokenSet_25 = new BitSet(_tokenSet_25_data_);
	private static final long _tokenSet_26_data_[] = { 0L, 71335904L, 33552768L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_26 = new BitSet(_tokenSet_26_data_);
	private static final long _tokenSet_27_data_[] = { 9007199254740992L, -17591689969640L, 8191L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_27 = new BitSet(_tokenSet_27_data_);
	private static final long _tokenSet_28_data_[] = { 9007199254740992L, 412090384L, 0L, 0L };
	public static final BitSet _tokenSet_28 = new BitSet(_tokenSet_28_data_);
	private static final long _tokenSet_29_data_[] = { 0L, 135266304L, 0L, 0L };
	public static final BitSet _tokenSet_29 = new BitSet(_tokenSet_29_data_);
	private static final long _tokenSet_30_data_[] = { -27021597764222976L, 4397589495783L, 33552768L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_30 = new BitSet(_tokenSet_30_data_);
	private static final long _tokenSet_31_data_[] = { -27021597764222976L, -169607185L, 33554431L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_31 = new BitSet(_tokenSet_31_data_);
	private static final long _tokenSet_32_data_[] = { -36028797018963968L, 32743L, 0L, 0L };
	public static final BitSet _tokenSet_32 = new BitSet(_tokenSet_32_data_);
	private static final long _tokenSet_33_data_[] = { -36028797018963968L, 65519L, 0L, 0L };
	public static final BitSet _tokenSet_33 = new BitSet(_tokenSet_33_data_);
	private static final long _tokenSet_34_data_[] = { -36028797018963968L, 131079L, 0L, 0L };
	public static final BitSet _tokenSet_34 = new BitSet(_tokenSet_34_data_);
	private static final long _tokenSet_35_data_[] = { -36028797018963968L, 147463L, 0L, 0L };
	public static final BitSet _tokenSet_35 = new BitSet(_tokenSet_35_data_);
	private static final long _tokenSet_36_data_[] = { 0L, 67141600L, 33552768L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_36 = new BitSet(_tokenSet_36_data_);
	private static final long _tokenSet_37_data_[] = { 9007199254740992L, -17592102027288L, 33554431L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_37 = new BitSet(_tokenSet_37_data_);
	private static final long _tokenSet_38_data_[] = { 9007199254740992L, -17592100978712L, 33554431L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_38 = new BitSet(_tokenSet_38_data_);
	private static final long _tokenSet_39_data_[] = { 9007199254740992L, 134217728L, 0L, 0L };
	public static final BitSet _tokenSet_39 = new BitSet(_tokenSet_39_data_);
	private static final long _tokenSet_40_data_[] = { 0L, 335577056L, 33552768L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_40 = new BitSet(_tokenSet_40_data_);
	private static final long _tokenSet_41_data_[] = { 0L, 1649275830272L, 0L, 0L };
	public static final BitSet _tokenSet_41 = new BitSet(_tokenSet_41_data_);
	private static final long _tokenSet_42_data_[] = { -27021597764222976L, 4396515753959L, 33552768L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_42 = new BitSet(_tokenSet_42_data_);
	private static final long _tokenSet_43_data_[] = { -27021597764222976L, 17591729029095L, 33552768L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_43 = new BitSet(_tokenSet_43_data_);
	private static final long _tokenSet_44_data_[] = { 0L, 134217728L, 0L, 0L };
	public static final BitSet _tokenSet_44 = new BitSet(_tokenSet_44_data_);
	private static final long _tokenSet_45_data_[] = { 9007199254740992L, 36011205261787152L, 0L, 0L };
	public static final BitSet _tokenSet_45 = new BitSet(_tokenSet_45_data_);
	private static final long _tokenSet_46_data_[] = { 9007199254740992L, 72040002280751120L, 0L, 0L };
	public static final BitSet _tokenSet_46 = new BitSet(_tokenSet_46_data_);
	private static final long _tokenSet_47_data_[] = { 9007199254740992L, 144097596318679056L, 0L, 0L };
	public static final BitSet _tokenSet_47 = new BitSet(_tokenSet_47_data_);
	private static final long _tokenSet_48_data_[] = { 9007199254740992L, 288212784394534928L, 0L, 0L };
	public static final BitSet _tokenSet_48 = new BitSet(_tokenSet_48_data_);
	private static final long _tokenSet_49_data_[] = { 9007199254740992L, 576443160546246672L, 0L, 0L };
	public static final BitSet _tokenSet_49 = new BitSet(_tokenSet_49_data_);
	private static final long _tokenSet_50_data_[] = { 9007199254740992L, 1152903912849670160L, 0L, 0L };
	public static final BitSet _tokenSet_50 = new BitSet(_tokenSet_50_data_);
	private static final long _tokenSet_51_data_[] = { 9007199254740992L, 2305825417456517136L, 0L, 0L };
	public static final BitSet _tokenSet_51 = new BitSet(_tokenSet_51_data_);
	private static final long _tokenSet_52_data_[] = { 9007199254740992L, 9223354445097598992L, 0L, 0L };
	public static final BitSet _tokenSet_52 = new BitSet(_tokenSet_52_data_);
	private static final long _tokenSet_53_data_[] = { 9007199254740992L, -17591757176816L, 15L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_53 = new BitSet(_tokenSet_53_data_);
	private static final long _tokenSet_54_data_[] = { 9007199254740992L, -17591757176816L, 127L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_54 = new BitSet(_tokenSet_54_data_);
	private static final long _tokenSet_55_data_[] = { 0L, 65536L, 1536L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_55 = new BitSet(_tokenSet_55_data_);
	private static final long _tokenSet_56_data_[] = { 9007199254740992L, -17591757176816L, 511L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_56 = new BitSet(_tokenSet_56_data_);
	private static final long _tokenSet_57_data_[] = { 9007199254740992L, -17591757111280L, 2047L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_57 = new BitSet(_tokenSet_57_data_);
	private static final long _tokenSet_58_data_[] = { 0L, 67141600L, 33521664L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_58 = new BitSet(_tokenSet_58_data_);
	private static final long _tokenSet_59_data_[] = { 9007199254740992L, -17591689936904L, 33554431L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_59 = new BitSet(_tokenSet_59_data_);
	private static final long _tokenSet_60_data_[] = { 0L, 67141616L, 33552768L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_60 = new BitSet(_tokenSet_60_data_);
	private static final long _tokenSet_61_data_[] = { 9007199254740992L, -17591685775336L, 8191L, 0L, 0L, 0L };
	public static final BitSet _tokenSet_61 = new BitSet(_tokenSet_61_data_);
	
	}
