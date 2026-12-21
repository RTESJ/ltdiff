
header
{
  /**********************************************************************
   *                                                                    *
   * This file is part of James J. Hunt's Doctoral Thesis.		*
   *									*
   * Any usage without the permission of the author is prohibitted.     *
   *									*
   * Copyright 1997--2001 by James J. Hunt				*
   * Hallesche Allee 11, D-76139 Karlsruhe, Germany			*
   *									*
   **********************************************************************/
  /*
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/java.g.rca $
   * $Revision: 1.57 $
   * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
   * $Author: jjh $
   * $Date: Sun Oct  4 00:04:24 2009 $
   * $State: Released $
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
}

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


class JavaParser extends Parser;
options {
  k = 2;                           // two token lookahead
  importVocab = Common;
  exportVocab = Java;              // Call its vocabulary "Java"
  codeGenMakeSwitchThreshold = 2;  // Some optimizations
  codeGenBitsetTestThreshold = 3;
  defaultErrorHandler = false;     // Don't generate parser error handlers
  buildAST = true;
  defaultErrorHandler = true;      // let ANTLR handle errors
  ASTLabelType = "TokenAST";
  classHeaderSuffix = "Constants";
}

{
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
    parser.setASTFactory(new de.allerton.analysis.parser.TokenASTFactory(parser));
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
}


// Compilation Unit: In Java, this is a single file.  This is the start
//   rule for this parser
compilationUnit
  :	//A compilation unit starts with an optional package definition
	(	packageDefinition |	/* nothing */ )
	
	// Next we have a series of zero or more import statements
	( importDefinition )*
	
	// Wrapping things up with any number of class or interface
	//    definitions
	( objectDefinition )*
	
	EOF
	{ #compilationUnit = #([INODE_FILE, "compilationUnit"],
		#compilationUnit); }
  ;


// Package statement: "package" followed by an identifier.
packageDefinition
{ Reference id = null; }
  :	"package" id=identifier SEMI
	{ #packageDefinition = #([INODE_MODULE, "packageDef"], #packageDefinition);
	  definePackage(id);
	}
  ;


// Import statement: import followed by a package or class name
importDefinition
{ Reference id = null; }
  :	"import" id=identifierStar SEMI
	{ #importDefinition = #([INODE_IMPORT,"importDefinition"],
		#importDefinition);
	  addImport(id);
	}
  ;

// A type definition in a file is either a class or interface definition.
objectDefinition
{ Modifiers mods; }
  :	mods=modifiers
	( classDefinition[mods]
	| interfaceDefinition[mods]
	)
	{ #objectDefinition = #([INODE_CLASS, "objectDef"], #objectDefinition); }
  |	SEMI
  ;

/** A declaration is the creation of a reference or primitive-type variable
 *  Create a separate Type/Var tree for each var in the var list.
 */
declaration
{ Modifiers mods;
  Reference type; } 
  :	mods = modifiers type = typeSpec variableDefinitions[null,type]
	{ #declaration = #([INODE_VARIABLE, "declaration"], #declaration); }
  ;

// A list of zero or more modifiers.  We could have used (modifier)* in
//   place of a call to modifiers, but I thought it was a good idea to keep
//   this rule separate so they can easily be collected in a Vector if
//   someone so desires
modifiers returns [Modifiers mods]
{ mods = new Modifiers(); }
  :
	(       ( modifier[mods] )+
	  { #modifiers = #([INODE_QUALIFIERS, "modifiers"], #modifiers);}
	)?
  ;


// modifiers for Java classes, interfaces, class/instance vars and methods
modifier [Modifiers mods]
  :	"private"          { mods.setModifier(MOD_PRIVATE); }
  |	"public"           { mods.setModifier(MOD_PUBLIC); }
  |	"protected"        { mods.setModifier(MOD_PROTECTED); }
  |	"static"           { mods.setModifier(MOD_STATIC); }
  |	"transient"
  |	"final"            { mods.setModifier(MOD_FINAL); }
  |	"abstract"
  |	"native"
  |	"threadsafe"
  |	"synchronized"
    //	|	"const"			// reserved word; leave out
  |	"volatile"
  | "strictfp"
  ;


// A type specification is a type name with possible brackets afterwards
//   (which would make it an array type).
typeSpec returns [Reference type]
{ type = null; }
  :	(       type = classTypeSpec
	|       type = builtInTypeSpec )
	{ #typeSpec = #([INODE_TYPE, "typeSpec"], #typeSpec); }
  ;

// A class type specification is a class type with possible brackets afterwards
//   (which would make it an array type).
classTypeSpec returns [Reference type]
{ type = null; }
  :	type = identifier (LBRACK RBRACK { type.increaseDim(); } )*
  ;

// A builtin type specification is a builtin type with possible brackets
// afterwards (which would make it an array type).
builtInTypeSpec returns [Reference type]
{ type = null; }
  :	type=builtInType (LBRACK RBRACK { type.increaseDim(); } )*
  ;

// A type name. which is either a (possibly qualified) class name or
//   a primitive (builtin) type
type returns [Reference type]
{ type = null; }
  :	type=identifier
  |	type=builtInType
  ;

// The primitive types.
builtInType returns [Reference type]
{ type = null; }
  :		v:"void"     { type = (Reference)_symbolTable.getRef((Atom)v); }
  |     bo:"boolean" { type = (Reference)_symbolTable.getRef((Atom)bo); }
  |     by:"byte"    { type = (Reference)_symbolTable.getRef((Atom)by); }
  |     c:"char"     { type = (Reference)_symbolTable.getRef((Atom)c); }
  |     s:"short"    { type = (Reference)_symbolTable.getRef((Atom)s); }
  |     i:"int"      { type = (Reference)_symbolTable.getRef((Atom)i); }
  |     f:"float"    { type = (Reference)_symbolTable.getRef((Atom)f); }
  |     l:"long"     { type = (Reference)_symbolTable.getRef((Atom)l); }
  |     d:"double"   { type = (Reference)_symbolTable.getRef((Atom)d); }
  ;

// A (possibly-qualified) java identifier.  We start with the first IDENT
//   and expand its name by adding dots and following IDENTS
identifier returns [Reference id]
{ id = null; }
  :	id1:IDENT       { id = (Reference)_symbolTable.getRef((Atom)id1); }
	( DOT id2:IDENT { id.addScope((Reference)_symbolTable.
		  getRef((Atom)id2)); }                 )*
	{ #identifier = #([INODE_NAME, "identifier"], #identifier); }
  ;

identifierStar returns [Reference id]
{ id = null; }
  : id1:IDENT       { id = (Reference)_symbolTable.getRef((Atom)id1); } 
	( DOT id2:IDENT { id.addScope((Reference)_symbolTable.getRef((Atom)id2));}
	)*
	( DOT st:STAR   { id.addScope((Reference)_symbolTable.getRef((Atom)st));}
	)?
  ;


// Definition of a Java class
classDefinition [Modifiers mods]
{ Reference superClass = null;
  Vector interfaces = null;
  Token name = null; }
  :	"class" name=ident
	// it _might_ have a superclass...
	( "extends" superClass=identifier )?
	// it might implement some interfaces...
	( interfaces=implementsClause )?
	{ defineClass(name, superClass, interfaces, mods); }
	// now parse the body of the class
	classBlock[name]
	{ #classDefinition = #([INODE_BLOCK, "classDef"], #classDefinition);
	  popScope();
	}
  ;

// A class can implement several interfaces...
implementsClause returns [Vector interfaces]
{ interfaces = null;
  Reference id; }
  :       "implements"            { interfaces = new Vector(); }
	id=identifier           { interfaces.addElement(id); }
	( COMMA id=identifier   { interfaces.addElement(id); }  )*
	{ #implementsClause = #([INODE_INHERIT,"implementsClause"],
		#implementsClause);}
  ;


// Definition of a Java Interface
interfaceDefinition[Modifiers mods]
{ Vector ext = null;
  Token name; }
  :	"interface" name=ident
	// it might extend some other interfaces
	( ext=extendsClause )?
	{ defineInterface(name, ext, mods); }
	// now parse the body of the interface (looks like a class...)
	classBlock[name]
	{ #interfaceDefinition = #([INODE_BLOCK, "interfaceDef"],
		#interfaceDefinition);
	  popScope();
	}
  ;


// An interface can extend several interfaces...
extendsClause returns [Vector ext]
{ ext = null;
  Reference id; }
  :       "extends"               { ext = new Vector(); }
	id=identifier           { ext.addElement(id); }
	( COMMA id=identifier   { ext.addElement(id); }  )*
	{ #extendsClause = #([INODE_INHERIT,"interfaceExtends"], extendsClause);}
  ;


// This is the body of a class.  You can have fields and extra semicolons,
// That's about it (until you see what a field is...)
classBlock[Token name]
  :	begin:LCURLY
	( field | SEMI )*
	end:RCURLY
	{ #classBlock = #([INODE_BLOCK, "classBlock"], #classBlock);
	  if (name != null) // no annonymous classes...
      	saveBlock(name, begin, end, 0);
	}
  ;

// Now the various things that can be defined inside a class or interface...
// Note that not all of these are really valid in an interface (constructors,
// for example), and if this grammar were used for a compiler there would
// need to be some semantic checks to make sure we're doing the right thing...
field
{ Modifiers mods;
  Reference type;
  Token name;
  Vector param;
  Vector except = null; }
  :	// method, constructor, or variable declaration
	(	mods=modifiers
	  (	name=ctorHead[mods] compoundStatement[false,name]
		{ popScope(); }
		// constructor
	  |	classDefinition[mods]       // inner class
	  |	interfaceDefinition[mods]   // inner interface
	  |	type=typeSpec  // method or variable declaration(s)
		(	name=ident  // the name of the method

		  // parse the formal parameter declarations.
		  param=parameterDeclarationList

		  (LBRACK RBRACK { type.increaseDim(); } )*

		  // get the list of exceptions
		  ( except=throwsClause )?
		  { defineMethod(name, type, param,except,mods);}
		  ( compoundStatement[false, name]
		  | semi:SEMI//{saveBlock(name,semi,semi,1);}
		  )
		  { popScope(); }
		| variableDefinitions[mods,type] SEMI
		)
	  )

	  // "static { ... }" class initializer
	|	"static" { defineMethod(null, null, null, null,
		  new Modifiers(MOD_STATIC)); }
	  compoundStatement[false, null]
	  { popScope(); }

	  // "{ ... }" instance initializer
	|       { defineMethod(null, null, null, null, new Modifiers()); }
	  compoundStatement[false, null]
	  { popScope(); }
	)
	{ #field = #([INODE_STATEMENT, "field"], #field); }
  ;


variableDefinitions[Modifiers mods, Reference type]
  :	variableDeclarator[mods,type]
	(	COMMA
	  variableDeclarator[mods,type]
	)*
  ;


/** Declaration of a variable.  This can be a class/instance variable,
 *  or a local variable in a method
 *  It can also include possible initialization.
 */
variableDeclarator[Modifiers mods, Reference type]
{ Token id; int dim=0; }
  :	id=ident { dim = type.getDimension(); }
	(LBRACK RBRACK {type.increaseDim(); } )*
	{ defineVariable(id, type, mods); type.setDimension(dim); }
	( ASSIGN initializer )?
  ;


// This is an initializer used to set up an array.
arrayInitializer
  :	LCURLY
	(	initializer
	  (
		// CONFLICT: does a COMMA after an initializer
		// start a new initializer or start the option
		// ',' at end?  ANTLR generates proper code by
		// matching the comma as soon as possible.
		options { warnWhenFollowAmbig = false; }:
		COMMA initializer
	  )*
	  (COMMA)?
	)?
	RCURLY
	{ #arrayInitializer = #([INODE_ARRAY_INITIALIZER, "arrayInit"], 
		#arrayInitializer); }
  ;


// The two "things" that can initialize an array element are an expression
//   and another (nested) array initializer.
initializer
  :	expression
  |	arrayInitializer
  ;

// This is the header of a method.  It includes the name and parameters
//   for the method.
//   This also watches for a list of exception classes in a "throws" clause.
ctorHead [Modifiers mods] returns [Token name]
{ Vector param;
  Vector except = null;
  name = null; }
  :	name=ident  // the name of the method

	// parse the formal parameter declarations.
	param=parameterDeclarationList

	// get the list of exceptions
	( except=throwsClause )?
	
	{ defineMethod(name, null, param, except, mods);
	  }
  ;

// This is a list of exception classes that the method is declared to throw
throwsClause returns [Vector except]
{ except = null;
  Reference id; } 
  :	"throws" id=identifier { except = new Vector();
	  except.addElement(id); }
	( COMMA id=identifier  { except.addElement(id); }  )*
  ;


// A list of formal parameters
parameterDeclarationList returns [Vector param]
{ param = null;
  Definition par; }
  :
	LPAREN
	( par=parameterDeclaration         { param = new Vector();
		                                 param.addElement(par); }
	  ( COMMA par=parameterDeclaration { param.addElement(par); }  )*
	)?
	RPAREN
	{ #parameterDeclarationList = #([INODE_DEFINE_ARGUMENTS,
		  "parameterDeclList"], #parameterDeclarationList);
	}
  ;

// A formal parameter.
parameterDeclaration returns [Definition param]
{ Reference type;
  Token id = null;
  param = null;
  boolean isFinal = false; }
  :
	( "final" { isFinal = true; } )?
	type=typeSpec id=ident
	( LBRACK RBRACK { type.increaseDim(); } )*
	{ #parameterDeclaration = #([INODE_DEFINE_ARGUMENTS, "parameterDecl"],
		#parameterDeclaration);
	  param = defineParameter(id, type, isFinal);
	}
  ;


// Compound statement.  This is used in many contexts:
//   Inside a class definition prefixed with "static":
//      it is a class initializer
//   Inside a class definition without "static":
//      it is an instance initializer
//   As the body of a method
//   As a completely indepdent braced block of code inside a method
//      it starts a new scope for variable definitions

compoundStatement [boolean unnamedBlock, Token name]
  :	begin:LCURLY                  { if (unnamedBlock) defineBlock(begin); }
	// include the (possibly-empty) list of statements
	(statement)*
	end:RCURLY                    { if (unnamedBlock) popScope(); }
	{ #compoundStatement = #([INODE_STATEMENT, "compoundStatement"],
		#compoundStatement);
	  if (name != null) saveBlock(name, begin, end, 1); }
  ;


statement
{ Modifiers mods;
  Token id = null; }
// A list of statements in curly braces -- start a new scope!
  :	(compoundStatement[true, null]

	  // declarations are ambiguous with "ID DOT" relative to expression
	  // statements.  Must backtrack to be sure.  Could use a semantic
	  // predicate to test symbol table to see what the type was coming
	  // up, but that's pretty hard without a symbol table ;)
	|	(declaration)=> declaration SEMI

	  // class definition
	|	mods=modifiers classDefinition[mods]

	  // An expression statement.  This could be a method call,
	  // assignment statement, or any other expression evaluated for
	  // side-effects.
	|	expression SEMI

	  // Attach a label to the front of a statement
	|	id=ident COLON { defineLabel(id); } statement

	  // If-else statement
	|	"if" LPAREN expression RPAREN statement
	  (
		// CONFLICT: the old "dangling-else" problem...
		//           ANTLR generates proper code matching
		//	      as soon as possible.  Hush warning.
		options {
		  warnWhenFollowAmbig = false;
		}
	  :
		"else" statement
	  )?

	  // For statement
	|	t:"for"
	  LPAREN                      { defineBlock(t); }
	  forInit         SEMI   // initializer
	  (expression)?	SEMI   // condition test
	  (expressionList)?      // updater
	  RPAREN
	  // statement to loop over
	  statement                   { popScope(); }
	  
	  // While statement
	|	"while" LPAREN expression RPAREN statement

	  // do-while statement
	|	"do" statement "while" LPAREN expression RPAREN SEMI

	  // get out of a loop (or switch)
	|	"break" (id=ident { labelReference(id); } )? SEMI

	  // do next iteration of a loop
	|	"continue" (id=ident { labelReference(id); } )? SEMI

	  // Return an expression
	|	"return" (expression)? SEMI

	  // switch/case statement
	|	"switch" LPAREN expression RPAREN LCURLY
	  ( casesGroup )*
	  RCURLY

	  // exception try-catch block
	|	tryBlock

	  // throw an exception
	|	"throw" expression SEMI

	  // synchronize a statement
	|	"synchronized" LPAREN expression RPAREN
	  compoundStatement[true, null]

	  // empty statement
	|	SEMI)
	{ #statement = #([INODE_STATEMENT, "statement"], #statement); }
  ;


casesGroup
  :	(    // CONFLICT: to which case group do the statements bind?
	  //           ANTLR generates proper code: it groups the
	  //           many "case"/"default" labels together then
	  //           follows them with the statements
	  options { warnWhenFollowAmbig = false; }:
	  aCase
	)+
	(statement)*
  ;

aCase
  :	("case" expression | "default") COLON
  ;


// The initializer for a for loop
forInit
// if it looks like a declaration, it is
  :	(	(declaration)=> declaration
	  // otherwise it could be an expression list...
	|	expressionList
	)?
  ;

// an exception handler try/catch block
tryBlock
  :	"try" compoundStatement[true, null]
	(handler)*
	( "finally" compoundStatement[true, null] )?
  ;


// an exception handler
handler
{ Definition param=null; }
  :	c:"catch" LPAREN param=parameterDeclaration RPAREN
	{ defineCatch(c, param); }
	compoundStatement[false, null]
	{ popScope(); }
  ;


// expressions
// Note that most of these expressions follow the pattern
//   thisLevelExpression :
//       nextHigherPrecedenceExpression
//           (OPERATOR nextHigherPrecedenceExpression)*
// which is a standard recursive definition for a parsing an expression.
// The operators in java have the following precedences:
//    lowest  (13)  = *= /= %= += -= <<= >>= >>>= &= ^= |=
//            (12)  ?:
//            (11)  ||
//            (10)  &&
//            ( 9)  |
//            ( 8)  ^
//            ( 7)  &
//            ( 6)  == !=
//            ( 5)  < <= > >=
//            ( 4)  << >>
//            ( 3)  +(binary) -(binary)
//            ( 2)  * / %
//            ( 1)  ++ -- +(unary) -(unary)  ~  !  (type)
//                  []   () (method call)  . (dot -- identifier qualification)
//                  new   ()  (explicit parenthesis)
//
// the last two are not usually on a precedence chart; I put them in
// to point out that new has a higher precedence than '.', so you
// can validy use
//     new Frame().show()
// 
// Note that the above precedence levels map to the rules below...
// Once you have a precedence chart, writing the appropriate rules as below
//   is usually very straightfoward



// the mother of all expressions
expression
{ boolean save=false; }
  :	{ save = !_savingExpression;
	  _savingExpression = true;
	}
	assignmentExpression
	{ #expression = #([INODE_EXPRESSION, "Expression"], #expression);
	  if (save) {
		reference(#expression);
		_savingExpression = false;
	  }
	}
  ;


// This is a list of expressions.
expressionList
  :	expression (COMMA expression)*
  ;

parameterList
  :      
	(       expression (COMMA expression)*
	  { #parameterList = #([INODE_PARAMETER_LIST, "ParameterList"],
		  #parameterList); }
	|       /* nothing */
	)
  ;


// assignment expression (level 13)
assignmentExpression
  :	conditionalExpression
	(	(	ASSIGN
	  |   PLUS_ASSIGN
	  |   MINUS_ASSIGN
	  |   STAR_ASSIGN
	  |   DIV_ASSIGN
	  |   MOD_ASSIGN
	  |   SR_ASSIGN
	  |   BSR_ASSIGN
	  |   SL_ASSIGN
	  |   BAND_ASSIGN
	  |   BXOR_ASSIGN
	  |   BOR_ASSIGN
	  )
	  assignmentExpression
	  { #assignmentExpression = #([INODE_ASSIGNMENT_EXPR, "AssignmentExpr"],
		  #assignmentExpression); }
	)?
  ;


// conditional test (level 12)
conditionalExpression
  :
    logicalOrExpression
    ( QUESTION conditionalExpression COLON conditionalExpression
	  { #conditionalExpression = #([INODE_COND_TEST_EXPR, "ConditionalExpr"],
		  #conditionalExpression); }
	)?
  ;


// logical or (||)  (level 11)
logicalOrExpression
  :	logicalAndExpression
    ( { #logicalOrExpression = #([INODE_LOGICAL_EXPR, "logicalOrExpr"],
		  #logicalOrExpression); }
	  LOR logicalAndExpression)*
  ;


// logical and (&&)  (level 10)
logicalAndExpression
  :	inclusiveOrExpression
    ( { #logicalAndExpression = #([INODE_LOGICAL_EXPR, "logicalAndExpr"],
		  #logicalAndExpression); }
	  LAND inclusiveOrExpression)*
  ;


// bitwise or non-short-circuiting or (|)  (level 9)
inclusiveOrExpression
  :	exclusiveOrExpression
    ( { #inclusiveOrExpression = #([INODE_INCL_OR_EXPR, "InclusiveOrExpr"],
		  #inclusiveOrExpression); }
	  BOR exclusiveOrExpression)*
  ;


// exclusive or (^)  (level 8)
exclusiveOrExpression
  :	andExpression
    ( { #exclusiveOrExpression = #([INODE_EXCL_OR_EXPR, "ExclusiveOrExpr"],
		  #exclusiveOrExpression); }
	  BXOR andExpression)*
  ;


// bitwise or non-short-circuiting and (&)  (level 7)
andExpression
  :	equalityExpression
    ( { #andExpression = #([INODE_AND_EXPR, "AndExpr"], #andExpression); }
	  BAND equalityExpression)*
  ;


// equality/inequality (==/!=) (level 6)
equalityExpression
  :	relationalExpression 
    ( { #equalityExpression = #([INODE_EQUAL_EXPR, "EqualityExpr"],
		  #equalityExpression); }
	  (NOT_EQUAL | EQUAL) relationalExpression)*
  ;


// boolean relational expressions (level 5)
relationalExpression
{ Reference ref; }
  :	shiftExpression
	(       ({ #relationalExpression = #([INODE_REL_EXPR,"RelationalExpr"],
			#relationalExpression); }
		(	LT
		|	GT
		|	LE
		|	GE
		)
		shiftExpression
	  )*
	|	"instanceof" ref=typeSpec
	  { #relationalExpression = #([INODE_INSTANCE_EXPR, "InstanceExpr"],
		  #relationalExpression); }
	)
  ;


// bit shift expressions (level 4)
shiftExpression
  :	additiveExpression
    ( { #shiftExpression = #([INODE_SHIFT_EXPR,"ShiftExpr"],#shiftExpression);}
	  (SL | SR | BSR) additiveExpression)*
  ;


// binary addition/subtraction (level 3)
additiveExpression
  :	multiplicativeExpression 
    ( { #additiveExpression = #([INODE_ADD_EXPR, "AddExpr"],
		  #additiveExpression);}
	  (PLUS | MINUS) multiplicativeExpression)*
  ;


// multiplication/division/modulo (level 2)
multiplicativeExpression
  :	unaryExpression
    ( { #multiplicativeExpression = #([INODE_MULT_EXPR, "MultiplicativeExpr"],
		  #multiplicativeExpression); }
	  (STAR | DIV | MOD ) unaryExpression)*
  ;

unaryExpression
  :
	(       (       INC unaryExpression
	  |	DEC unaryExpression
	  |	MINUS unaryExpression
	  |	PLUS unaryExpression
	  )       { #unaryExpression = #([INODE_UNARY_EXPR, "UnaryExpr"],
		  #unaryExpression); }
	|	unaryExpressionNotPlusMinus
	)
  ;

unaryExpressionNotPlusMinus
{ Reference ref;
  //boolean saveRef = false;
} :	BNOT unaryExpression
  |	LNOT unaryExpression

  |	(	// subrule allows option to shut off warnings
	  options {
		// "(int" ambig with postfixExpr due to lack of
		// sequence info in linear approximate LL(k).
		// It's ok.  Shut up.
		generateAmbigWarnings=false;
	  }
	:	// If typecast is built in type, must be numeric
	  // operand.  Also, no reason to backtrack if type
	  // keyword like int, float...
	  LPAREN ref=builtInTypeSpec RPAREN
	  unaryExpression
	  { #unaryExpressionNotPlusMinus = #([INODE_CAST_EXPR,
			"CastExpr"], #unaryExpressionNotPlusMinus); }

	  // Have to backtrack to see if operator follows.  If
	  // no operator follows, it's a typecast.  No semantic
	  // checking needed to parse.
	  // if it _looks_ like a cast, it _is_ a cast;
	  // else it's a "(expr)"
	|	(LPAREN classTypeSpec RPAREN
		unaryExpressionNotPlusMinus)=>
	  LPAREN ref=classTypeSpec RPAREN
	  //{ if (!_savingExpression)
		//_savingExpression=saveRef=true; }
	  unaryExpressionNotPlusMinus
	  { #unaryExpressionNotPlusMinus = #([INODE_CAST_EXPR,
			"CastExpr"], #unaryExpressionNotPlusMinus);
		//if (saveRef) {
		  //reference(#unaryExpressionNotPlusMinus);
		  //_savingExpression = false;
		//}
	  }
	|	postfixExpression
	)
  ;

// qualified names, array expressions, method invocation, post inc/dec
postfixExpression
{ Token tok;
  boolean saveRef = false;
  boolean makeNode = false; }
  :
	(       /*saveRef=*/primaryExpression // start with a primary

	  (	// qualified id (id.id.id.id...) -- build the name
		DOT ( IDENT
		| "this"
		| "class"
		| newExpression
		| "super" //LPAREN ( expressionList )? RPAREN
		) { makeNode = true;
		  //if (!_savingExpression) _savingExpression=saveRef=true;
		}
		// the above line needs a semantic check to make sure
		// "class" is the _last_ qualifier.

		// allow ClassName[].class
	  |	( LBRACK RBRACK )+
		DOT "class"

		// an array indexing operation
	  |	LBRACK
		{ makeNode = true;
		  //if (!_savingExpression) _savingExpression=saveRef=true;
		}
		expression RBRACK

		// method invocation
		// The next line is not strictly proper; it allows
		// x(3)(4) or x[2](4) which are not valid in Java.  If
		// this grammar were used to validate a Java program a
		// semantic check would be needed, or this rule would
		// get really ugly...
	  |	LPAREN
		{ makeNode = true;
		  //if (!_savingExpression) _savingExpression=saveRef=true;
		}
		parameterList
		RPAREN
	  )*

	  // possibly add on a post-increment or post-decrement.
	  // allows INC/DEC on too much, but semantics can check
	  (	( INC | DEC ) { makeNode=true; } | /*nothing*/
	  )

	  // look for int.class and int[].class
	)
	{ if (makeNode || saveRef)
	  #postfixExpression = #([INODE_POSTFIX_EXPR, "PostfixExpr"],
		#postfixExpression);
	  //if (saveRef) {
		//reference(#postfixExpression);
		//_savingExpression = false;
	  //}
	}
  ;

// the basic element of an expression
primaryExpression //returns [boolean saveRef]
{ boolean makeNode = false;
  //saveRef = false;
  Reference ref; Token tok; }
  :
    ( tok=ident //{ if (!_savingExpression) _savingExpression=saveRef=true; }
    | //{ if (!_savingExpression) _savingExpression=saveRef=true; }
	  newExpression
    | constant
    | "super"
    | "this"
    | "null"
    | LPAREN
		//{ if (!_savingExpression) _savingExpression=saveRef=true; }
      expression RPAREN { makeNode = true; }
    | ref=builtInType ( LBRACK RBRACK )* DOT "class" { makeNode = true; }
    )
	{ if (makeNode) { #primaryExpression = #([INODE_PRIMARY_EXPR, "PrimaryExpr"],
		  #primaryExpression); }
	}
  ;

newExpression
{ Reference superClass = null;
  boolean savingBackup = false; }
  :	"new" superClass=type
	(	LPAREN parameterList RPAREN
	  (       { defineClass(null, superClass, null,
			new Modifiers());
		  savingBackup = _savingExpression;
		  _savingExpression = false; }
		classBlock[null]
		{ popScope();
		  _savingExpression = savingBackup; }
	  )?

	  //java 1.1
	  // Note: This will allow bad constructs like
	  //    new int[4][][3] {exp,exp}.
	  //    There needs to be a semantic check here...
	  // to make sure:
	  //   a) [ expr ] and [ ] are not mixed
	  //   b) [ expr ] and an init are not used together

	|	newArrayDeclarator
	  ( { savingBackup = _savingExpression;
		  _savingExpression = false; }
		arrayInitializer
		{ _savingExpression = savingBackup; }
	  )?
	)
	{ #newExpression = #([INODE_NEW_EXPR, "NewExpr"], #newExpression); }
  ;

newArrayDeclarator
  :	(
	  // CONFLICT:
	  // newExpression is a primaryExpression which can be
	  // followed by an array index reference.  This is ok,
	  // as the generated code will stay in this loop as
	  // long as it sees an LBRACK (proper behavior)
	  options {
		warnWhenFollowAmbig = false;
	  }
	:
	  LBRACK
	  (expression)?
	  RBRACK
	)+
  ;

constant
  : (NUM_INT
	|	CHAR_LITERAL
	|	STRING_LITERAL
	|	NUM_FLOAT
	|	"true"
	|	"false"
	)
	{ #constant = #([INODE_CONSTANT, "Constant"], #constant); }
  ;


ident returns [Token t]  // == IDENT + node
{ t=null; }
  : id:IDENT
	{ t=id; #ident = #([INODE_NAME, "name"], #ident); }
  ;

//----------------------------------------------------------------------------
// The Java scanner
//----------------------------------------------------------------------------
class JavaLexer extends Lexer;
options
{
  exportVocab = Java;      // call the vocabulary "Java"
  testLiterals = false;    // don't automatically test for literals
  k = 4;                   // four characters of lookahead
}

{
  private JavaParser parser;
  public void setParser(JavaParser parser) { this.parser = parser; }
  public JavaParser getParser() { return parser; }

  public void newline()
  {
    super.newline();
    ((InputState)inputState).newline();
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
}


// OPERATORS
QUESTION	:	'?'	;
LPAREN		:	'(' { ((InputState)inputState).balance(RPAREN, true); } ;
RPAREN		:	')'	{ ((InputState)inputState).terminate(LPAREN); } ;
LBRACK		:	'['	{ ((InputState)inputState).balance(RBRACK, true); } ;
RBRACK		:	']'	{ ((InputState)inputState).terminate(LBRACK); } ;
LCURLY		:	'{'	{ ((InputState)inputState).balance(RCURLY, true); } ;
RCURLY		:	'}' { ((InputState)inputState).terminate(LCURLY); } ;
COLON		:	':'	;
COMMA		:	','	;
//DOT		:	'.'	;
ASSIGN		:	'='	;
EQUAL		:	"=="	;
LNOT		:	'!'	;
BNOT		:	'~'	;
NOT_EQUAL	:	"!="	;
DIV		:	'/'	;
DIV_ASSIGN	:	"/="	;
PLUS		:	'+'	;
PLUS_ASSIGN	:	"+="	;
INC		:	"++"	;
MINUS		:	'-'	;
MINUS_ASSIGN	:	"-="	;

DEC		:	"--"	;
STAR		:	'*'	;
STAR_ASSIGN	:	"*="	;
MOD		:	'%'	;
MOD_ASSIGN	:	"%="	;
SR		:	">>"	;
SR_ASSIGN	:	">>="	;
BSR		:	">>>"	;
BSR_ASSIGN	:	">>>="	;
GE		:	">="	;
GT		:	">"	;
SL		:	"<<"	;
SL_ASSIGN	:	"<<="	;
LE		:	"<="	;
LT		:	'<'	;
BXOR		:	'^'	;
BXOR_ASSIGN	:	"^="	;
BOR		:	'|'	;
BOR_ASSIGN	:	"|="	;
LOR		:	"||"	;
BAND		:	'&'	;
BAND_ASSIGN	:	"&="	;
LAND		:	"&&"	;
SEMI		:	';'	 { ((InputState)inputState).terminate(); } ;

// Whitespace -- ignored
WS	:	(	' '
		|	'\t'
			{ ((InputState)inputState).column +=
		               7 - ((((InputState)inputState).column-1) % 8);
			}
		|	'\f'
			// handle newlines
		|	(	options {generateAmbigWarnings=false;}
			:	"\r\n"  // Evil DOS
			{ ((InputState)inputState).position--; }
			|	'\r'    // Macintosh
			|	'\n'    // Unix (the right way)
			)
			{ newline(); }
		)+
		{ _ttype = Token.SKIP; }
	;



// Single-line comments
SL_COMMENT_BEGIN
  : "//"
	{
	  PushbackLexer lexer =
	  	new PushbackLexer(new CommentLexer(getInputState()));
	  _token = makeToken(_ttype);
	  _token.setText(new String(text.getBuffer(), _begin,
				    text.length() - _begin));
	  ((TokenAST)_token).setComment(true);
	  lexer.pushback((TokenAST)_token);
	  _token = null;
	  _ttype = Token.SKIP;
	  CommentParser parser = new CommentParser(lexer);
	  parser.setup();
	  parser.lineComment();
	  ((TokenASTFactory)getParser().getASTFactory()).insert(parser.getAST());
	}
  ;

// multiple-line comments
ML_COMMENT_BEGIN
  : "/*"
	{
	  PushbackLexer lexer = new PushbackLexer(new CommentLexer(getInputState()));
	  _token = makeToken(_ttype);
	  _token.setText(new String(text.getBuffer(), _begin, text.length() - _begin));
	  ((TokenAST)_token).setComment(true);
	  lexer.pushback((TokenAST)_token);
	  _token = null;
	  _ttype = Token.SKIP;
	  CommentParser parser = new CommentParser(lexer);
	  parser.setup();
	  parser.mlComment();
	  ((TokenASTFactory)getParser().getASTFactory()).insert(parser.getAST());
	}
  ;

// multiple-line comments
DOC_COMMENT_BEGIN
  : "/**"
	{
	  PushbackLexer lexer = new PushbackLexer(new CommentLexer(getInputState()));
	  _token = makeToken(_ttype);
	  _token.setText(new String(text.getBuffer(), _begin, text.length() - _begin));
	  ((TokenAST)_token).setComment(true);
	  lexer.pushback((TokenAST)_token);
	  _token = null;
	  _ttype = Token.SKIP;
	  CommentParser parser = new CommentParser(lexer);
	  parser.setup();
	  parser.docComment();
	  ((TokenASTFactory)getParser().getASTFactory()).insert(parser.getAST());
	}
  ;

// character literals
CHAR_LITERAL
  :	'\'' ( ESC | ~'\'' ) '\''
  ;

// string literals
STRING_LITERAL
  :	'"' (ESC|~('"'|'\\'))* '"'
  ;


// escape sequence -- note that this is protected; it can only be called
//   from another lexer rule -- it will not ever directly return a token to
//   the parser
// There are various ambiguities hushed in this rule.  The optional
// '0'...'9' digit matches should be matched here rather than letting
// them go back to STRING_LITERAL to be matched.  ANTLR does the
// right thing by matching immediately; hence, it's ok to shut off
// the FOLLOW ambig warnings.
protected
ESC
  :	'\\'
	(	'n'
	|	'r'
	|	't'
	|	'b'
	|	'f'
	|	'"'
	|	'\''
	|	'\\'
	|	('u')+ HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT 
	|	('0'..'3')
	  (
		options { warnWhenFollowAmbig = false; }:
			('0'..'7')
		( options { warnWhenFollowAmbig = false; }:
		  '0'..'7'
		)?
	  )?
	|	('4'..'7')
	  (
		options { warnWhenFollowAmbig = false; }:
		('0'..'7')
	  )?
	)
  ;


// hexadecimal digit (again, note it's protected!)
protected
HEX_DIGIT : ('0'..'9'|'A'..'F'|'a'..'f') ;


// a dummy rule to force vocabulary to be all characters (except special
//   ones that ANTLR uses internally (0 to 2)
protected
VOCAB : '\3'..'\377' ;


// an identifier.  Note that testLiterals is set to true!  This means
// that after we match the rule, we look in the literals table to see
// if it's a literal or really an identifer
IDENT
options { testLiterals = true; }
  : ('a'..'z'|'A'..'Z'|'_'|'$') ('a'..'z'|'A'..'Z'|'_'|'0'..'9'|'$')* ;


// a numeric literal
NUM_INT { boolean isDecimal = false; }
  :	'.' { _ttype = DOT; }
	(('0'..'9')+ (EXPONENT)? (FLOAT_SUFFIX)? { _ttype = NUM_FLOAT; })? |
	( '0' { isDecimal = true; } // special case for just '0'
	  ( ('x'|'X')
		(				// hex
		  // the 'e'|'E' and float suffix stuff look
		  // like hex digits, hence the (...)+ doesn't
		  // know when to stop: ambig.  ANTLR resolves
		  // it correctly by matching immediately.  It
		  // is therefor ok to hush warning.
		  options { warnWhenFollowAmbig = false; } :
		  HEX_DIGIT )+ |
		('0'..'7')+			// octal
	  )? |
	  ('1'..'9') ('0'..'9')*  { isDecimal = true; } // non-zero decimal
	)
	(	('l'|'L')
	  // only check to see if it's a float if looks like decimal so far
	|	{isDecimal}?
	  (	'.' ('0'..'9')* (EXPONENT)? (FLOAT_SUFFIX)?
	  |	EXPONENT (FLOAT_SUFFIX)?
	  |	FLOAT_SUFFIX
	  )
	  { _ttype = NUM_FLOAT; }
	)?
  ;


// a couple protected methods to assist in matching floating point numbers
protected
EXPONENT : ('e'|'E') ('+'|'-')? ('0'..'9')+ ;


protected
FLOAT_SUFFIX : 'f'|'F'|'d'|'D' ;
