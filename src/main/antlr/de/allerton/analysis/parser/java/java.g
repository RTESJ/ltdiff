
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
    InputState inputState =
      new InputState(new java.io.InputStreamReader(s,
                       java.nio.charset.StandardCharsets.UTF_8));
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
  charVocabulary = '\u0003'..'\uFFFE';  // all of UTF-16 but EOF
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
		|	U_SPACE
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
VOCAB : '\u0003'..'\uFFFE' ;


// an identifier.  Note that testLiterals is set to true!  This means
// that after we match the rule, we look in the literals table to see
// if it's a literal or really an identifer.  Besides ASCII, any Unicode
// letter may start or continue it, and combining marks and digits may
// continue it.
IDENT
options { testLiterals = true; }
  : ('a'..'z'|'A'..'Z'|'_'|'$'|U_LETTER)
    ('a'..'z'|'A'..'Z'|'_'|'0'..'9'|'$'|U_LETTER|U_MARK)* ;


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

// BEGIN generated Unicode classes: Unicode tables of Java 21, from
// src/build/java/UnicodeClasses.java, which explains them; do not edit.

protected
U_LETTER
  : '\u00AA' | '\u00B5' | '\u00BA' | '\u00C0'..'\u00D6' | '\u00D8'..'\u00F6'
   | '\u00F8'..'\u02C1' | '\u02C6'..'\u02D1' | '\u02E0'..'\u02E4' | '\u02EC'
   | '\u02EE' | '\u0370'..'\u0374' | '\u0376'..'\u0377' | '\u037A'..'\u037D'
   | '\u037F' | '\u0386' | '\u0388'..'\u038A' | '\u038C'
   | '\u038E'..'\u03A1' | '\u03A3'..'\u03F5' | '\u03F7'..'\u0481'
   | '\u048A'..'\u052F' | '\u0531'..'\u0556' | '\u0559' | '\u0560'..'\u0588'
   | '\u05D0'..'\u05EA' | '\u05EF'..'\u05F2' | '\u0620'..'\u064A'
   | '\u066E'..'\u066F' | '\u0671'..'\u06D3' | '\u06D5' | '\u06E5'..'\u06E6'
   | '\u06EE'..'\u06EF' | '\u06FA'..'\u06FC' | '\u06FF' | '\u0710'
   | '\u0712'..'\u072F' | '\u074D'..'\u07A5' | '\u07B1' | '\u07CA'..'\u07EA'
   | '\u07F4'..'\u07F5' | '\u07FA' | '\u0800'..'\u0815' | '\u081A'
   | '\u0824' | '\u0828' | '\u0840'..'\u0858' | '\u0860'..'\u086A'
   | '\u0870'..'\u0887' | '\u0889'..'\u088E' | '\u08A0'..'\u08C9'
   | '\u0904'..'\u0939' | '\u093D' | '\u0950' | '\u0958'..'\u0961'
   | '\u0971'..'\u0980' | '\u0985'..'\u098C' | '\u098F'..'\u0990'
   | '\u0993'..'\u09A8' | '\u09AA'..'\u09B0' | '\u09B2' | '\u09B6'..'\u09B9'
   | '\u09BD' | '\u09CE' | '\u09DC'..'\u09DD' | '\u09DF'..'\u09E1'
   | '\u09F0'..'\u09F1' | '\u09FC' | '\u0A05'..'\u0A0A' | '\u0A0F'..'\u0A10'
   | '\u0A13'..'\u0A28' | '\u0A2A'..'\u0A30' | '\u0A32'..'\u0A33'
   | '\u0A35'..'\u0A36' | '\u0A38'..'\u0A39' | '\u0A59'..'\u0A5C' | '\u0A5E'
   | '\u0A72'..'\u0A74' | '\u0A85'..'\u0A8D' | '\u0A8F'..'\u0A91'
   | '\u0A93'..'\u0AA8' | '\u0AAA'..'\u0AB0' | '\u0AB2'..'\u0AB3'
   | '\u0AB5'..'\u0AB9' | '\u0ABD' | '\u0AD0' | '\u0AE0'..'\u0AE1'
   | '\u0AF9' | '\u0B05'..'\u0B0C' | '\u0B0F'..'\u0B10' | '\u0B13'..'\u0B28'
   | '\u0B2A'..'\u0B30' | '\u0B32'..'\u0B33' | '\u0B35'..'\u0B39' | '\u0B3D'
   | '\u0B5C'..'\u0B5D' | '\u0B5F'..'\u0B61' | '\u0B71' | '\u0B83'
   | '\u0B85'..'\u0B8A' | '\u0B8E'..'\u0B90' | '\u0B92'..'\u0B95'
   | '\u0B99'..'\u0B9A' | '\u0B9C' | '\u0B9E'..'\u0B9F' | '\u0BA3'..'\u0BA4'
   | '\u0BA8'..'\u0BAA' | '\u0BAE'..'\u0BB9' | '\u0BD0' | '\u0C05'..'\u0C0C'
   | '\u0C0E'..'\u0C10' | '\u0C12'..'\u0C28' | '\u0C2A'..'\u0C39' | '\u0C3D'
   | '\u0C58'..'\u0C5A' | '\u0C5D' | '\u0C60'..'\u0C61' | '\u0C80'
   | '\u0C85'..'\u0C8C' | '\u0C8E'..'\u0C90' | '\u0C92'..'\u0CA8'
   | '\u0CAA'..'\u0CB3' | '\u0CB5'..'\u0CB9' | '\u0CBD' | '\u0CDD'..'\u0CDE'
   | '\u0CE0'..'\u0CE1' | '\u0CF1'..'\u0CF2' | '\u0D04'..'\u0D0C'
   | '\u0D0E'..'\u0D10' | '\u0D12'..'\u0D3A' | '\u0D3D' | '\u0D4E'
   | '\u0D54'..'\u0D56' | '\u0D5F'..'\u0D61' | '\u0D7A'..'\u0D7F'
   | '\u0D85'..'\u0D96' | '\u0D9A'..'\u0DB1' | '\u0DB3'..'\u0DBB' | '\u0DBD'
   | '\u0DC0'..'\u0DC6' | '\u0E01'..'\u0E30' | '\u0E32'..'\u0E33'
   | '\u0E40'..'\u0E46' | '\u0E81'..'\u0E82' | '\u0E84' | '\u0E86'..'\u0E8A'
   | '\u0E8C'..'\u0EA3' | '\u0EA5' | '\u0EA7'..'\u0EB0' | '\u0EB2'..'\u0EB3'
   | '\u0EBD' | '\u0EC0'..'\u0EC4' | '\u0EC6' | '\u0EDC'..'\u0EDF'
   | '\u0F00' | '\u0F40'..'\u0F47' | '\u0F49'..'\u0F6C' | '\u0F88'..'\u0F8C'
   | '\u1000'..'\u102A' | '\u103F' | '\u1050'..'\u1055' | '\u105A'..'\u105D'
   | '\u1061' | '\u1065'..'\u1066' | '\u106E'..'\u1070' | '\u1075'..'\u1081'
   | '\u108E' | '\u10A0'..'\u10C5' | '\u10C7' | '\u10CD'
   | '\u10D0'..'\u10FA' | '\u10FC'..'\u1248' | '\u124A'..'\u124D'
   | '\u1250'..'\u1256' | '\u1258' | '\u125A'..'\u125D' | '\u1260'..'\u1288'
   | '\u128A'..'\u128D' | '\u1290'..'\u12B0' | '\u12B2'..'\u12B5'
   | '\u12B8'..'\u12BE' | '\u12C0' | '\u12C2'..'\u12C5' | '\u12C8'..'\u12D6'
   | '\u12D8'..'\u1310' | '\u1312'..'\u1315' | '\u1318'..'\u135A'
   | '\u1380'..'\u138F' | '\u13A0'..'\u13F5' | '\u13F8'..'\u13FD'
   | '\u1401'..'\u166C' | '\u166F'..'\u167F' | '\u1681'..'\u169A'
   | '\u16A0'..'\u16EA' | '\u16EE'..'\u16F8' | '\u1700'..'\u1711'
   | '\u171F'..'\u1731' | '\u1740'..'\u1751' | '\u1760'..'\u176C'
   | '\u176E'..'\u1770' | '\u1780'..'\u17B3' | '\u17D7' | '\u17DC'
   | '\u1820'..'\u1878' | '\u1880'..'\u1884' | '\u1887'..'\u18A8' | '\u18AA'
   | '\u18B0'..'\u18F5' | '\u1900'..'\u191E' | '\u1950'..'\u196D'
   | '\u1970'..'\u1974' | '\u1980'..'\u19AB' | '\u19B0'..'\u19C9'
   | '\u1A00'..'\u1A16' | '\u1A20'..'\u1A54' | '\u1AA7' | '\u1B05'..'\u1B33'
   | '\u1B45'..'\u1B4C' | '\u1B83'..'\u1BA0' | '\u1BAE'..'\u1BAF'
   | '\u1BBA'..'\u1BE5' | '\u1C00'..'\u1C23' | '\u1C4D'..'\u1C4F'
   | '\u1C5A'..'\u1C7D' | '\u1C80'..'\u1C88' | '\u1C90'..'\u1CBA'
   | '\u1CBD'..'\u1CBF' | '\u1CE9'..'\u1CEC' | '\u1CEE'..'\u1CF3'
   | '\u1CF5'..'\u1CF6' | '\u1CFA' | '\u1D00'..'\u1DBF' | '\u1E00'..'\u1F15'
   | '\u1F18'..'\u1F1D' | '\u1F20'..'\u1F45' | '\u1F48'..'\u1F4D'
   | '\u1F50'..'\u1F57' | '\u1F59' | '\u1F5B' | '\u1F5D'
   | '\u1F5F'..'\u1F7D' | '\u1F80'..'\u1FB4' | '\u1FB6'..'\u1FBC' | '\u1FBE'
   | '\u1FC2'..'\u1FC4' | '\u1FC6'..'\u1FCC' | '\u1FD0'..'\u1FD3'
   | '\u1FD6'..'\u1FDB' | '\u1FE0'..'\u1FEC' | '\u1FF2'..'\u1FF4'
   | '\u1FF6'..'\u1FFC' | '\u2071' | '\u207F' | '\u2090'..'\u209C'
   | '\u2102' | '\u2107' | '\u210A'..'\u2113' | '\u2115'
   | '\u2119'..'\u211D' | '\u2124' | '\u2126' | '\u2128'
   | '\u212A'..'\u212D' | '\u212F'..'\u2139' | '\u213C'..'\u213F'
   | '\u2145'..'\u2149' | '\u214E' | '\u2160'..'\u2188' | '\u2C00'..'\u2CE4'
   | '\u2CEB'..'\u2CEE' | '\u2CF2'..'\u2CF3' | '\u2D00'..'\u2D25' | '\u2D27'
   | '\u2D2D' | '\u2D30'..'\u2D67' | '\u2D6F' | '\u2D80'..'\u2D96'
   | '\u2DA0'..'\u2DA6' | '\u2DA8'..'\u2DAE' | '\u2DB0'..'\u2DB6'
   | '\u2DB8'..'\u2DBE' | '\u2DC0'..'\u2DC6' | '\u2DC8'..'\u2DCE'
   | '\u2DD0'..'\u2DD6' | '\u2DD8'..'\u2DDE' | '\u2E2F' | '\u3005'..'\u3007'
   | '\u3021'..'\u3029' | '\u3031'..'\u3035' | '\u3038'..'\u303C'
   | '\u3041'..'\u3096' | '\u309D'..'\u309F' | '\u30A1'..'\u30FA'
   | '\u30FC'..'\u30FF' | '\u3105'..'\u312F' | '\u3131'..'\u318E'
   | '\u31A0'..'\u31BF' | '\u31F0'..'\u31FF' | '\u3400'..'\u4DBF'
   | '\u4E00'..'\uA48C' | '\uA4D0'..'\uA4FD' | '\uA500'..'\uA60C'
   | '\uA610'..'\uA61F' | '\uA62A'..'\uA62B' | '\uA640'..'\uA66E'
   | '\uA67F'..'\uA69D' | '\uA6A0'..'\uA6EF' | '\uA717'..'\uA71F'
   | '\uA722'..'\uA788' | '\uA78B'..'\uA7CA' | '\uA7D0'..'\uA7D1' | '\uA7D3'
   | '\uA7D5'..'\uA7D9' | '\uA7F2'..'\uA801' | '\uA803'..'\uA805'
   | '\uA807'..'\uA80A' | '\uA80C'..'\uA822' | '\uA840'..'\uA873'
   | '\uA882'..'\uA8B3' | '\uA8F2'..'\uA8F7' | '\uA8FB' | '\uA8FD'..'\uA8FE'
   | '\uA90A'..'\uA925' | '\uA930'..'\uA946' | '\uA960'..'\uA97C'
   | '\uA984'..'\uA9B2' | '\uA9CF' | '\uA9E0'..'\uA9E4' | '\uA9E6'..'\uA9EF'
   | '\uA9FA'..'\uA9FE' | '\uAA00'..'\uAA28' | '\uAA40'..'\uAA42'
   | '\uAA44'..'\uAA4B' | '\uAA60'..'\uAA76' | '\uAA7A' | '\uAA7E'..'\uAAAF'
   | '\uAAB1' | '\uAAB5'..'\uAAB6' | '\uAAB9'..'\uAABD' | '\uAAC0'
   | '\uAAC2' | '\uAADB'..'\uAADD' | '\uAAE0'..'\uAAEA' | '\uAAF2'..'\uAAF4'
   | '\uAB01'..'\uAB06' | '\uAB09'..'\uAB0E' | '\uAB11'..'\uAB16'
   | '\uAB20'..'\uAB26' | '\uAB28'..'\uAB2E' | '\uAB30'..'\uAB5A'
   | '\uAB5C'..'\uAB69' | '\uAB70'..'\uABE2' | '\uAC00'..'\uD7A3'
   | '\uD7B0'..'\uD7C6' | '\uD7CB'..'\uD7FB' | '\uF900'..'\uFA6D'
   | '\uFA70'..'\uFAD9' | '\uFB00'..'\uFB06' | '\uFB13'..'\uFB17' | '\uFB1D'
   | '\uFB1F'..'\uFB28' | '\uFB2A'..'\uFB36' | '\uFB38'..'\uFB3C' | '\uFB3E'
   | '\uFB40'..'\uFB41' | '\uFB43'..'\uFB44' | '\uFB46'..'\uFBB1'
   | '\uFBD3'..'\uFD3D' | '\uFD50'..'\uFD8F' | '\uFD92'..'\uFDC7'
   | '\uFDF0'..'\uFDFB' | '\uFE70'..'\uFE74' | '\uFE76'..'\uFEFC'
   | '\uFF21'..'\uFF3A' | '\uFF41'..'\uFF5A' | '\uFF66'..'\uFFBE'
   | '\uFFC2'..'\uFFC7' | '\uFFCA'..'\uFFCF' | '\uFFD2'..'\uFFD7'
   | '\uFFDA'..'\uFFDC'
  ;

protected
U_MARK
  : '\u0300'..'\u036F' | '\u0483'..'\u0489' | '\u0591'..'\u05BD' | '\u05BF'
   | '\u05C1'..'\u05C2' | '\u05C4'..'\u05C5' | '\u05C7' | '\u0610'..'\u061A'
   | '\u064B'..'\u0669' | '\u0670' | '\u06D6'..'\u06DC' | '\u06DF'..'\u06E4'
   | '\u06E7'..'\u06E8' | '\u06EA'..'\u06ED' | '\u06F0'..'\u06F9' | '\u0711'
   | '\u0730'..'\u074A' | '\u07A6'..'\u07B0' | '\u07C0'..'\u07C9'
   | '\u07EB'..'\u07F3' | '\u07FD' | '\u0816'..'\u0819' | '\u081B'..'\u0823'
   | '\u0825'..'\u0827' | '\u0829'..'\u082D' | '\u0859'..'\u085B'
   | '\u0898'..'\u089F' | '\u08CA'..'\u08E1' | '\u08E3'..'\u0903'
   | '\u093A'..'\u093C' | '\u093E'..'\u094F' | '\u0951'..'\u0957'
   | '\u0962'..'\u0963' | '\u0966'..'\u096F' | '\u0981'..'\u0983' | '\u09BC'
   | '\u09BE'..'\u09C4' | '\u09C7'..'\u09C8' | '\u09CB'..'\u09CD' | '\u09D7'
   | '\u09E2'..'\u09E3' | '\u09E6'..'\u09EF' | '\u09FE' | '\u0A01'..'\u0A03'
   | '\u0A3C' | '\u0A3E'..'\u0A42' | '\u0A47'..'\u0A48' | '\u0A4B'..'\u0A4D'
   | '\u0A51' | '\u0A66'..'\u0A71' | '\u0A75' | '\u0A81'..'\u0A83'
   | '\u0ABC' | '\u0ABE'..'\u0AC5' | '\u0AC7'..'\u0AC9' | '\u0ACB'..'\u0ACD'
   | '\u0AE2'..'\u0AE3' | '\u0AE6'..'\u0AEF' | '\u0AFA'..'\u0AFF'
   | '\u0B01'..'\u0B03' | '\u0B3C' | '\u0B3E'..'\u0B44' | '\u0B47'..'\u0B48'
   | '\u0B4B'..'\u0B4D' | '\u0B55'..'\u0B57' | '\u0B62'..'\u0B63'
   | '\u0B66'..'\u0B6F' | '\u0B82' | '\u0BBE'..'\u0BC2' | '\u0BC6'..'\u0BC8'
   | '\u0BCA'..'\u0BCD' | '\u0BD7' | '\u0BE6'..'\u0BEF' | '\u0C00'..'\u0C04'
   | '\u0C3C' | '\u0C3E'..'\u0C44' | '\u0C46'..'\u0C48' | '\u0C4A'..'\u0C4D'
   | '\u0C55'..'\u0C56' | '\u0C62'..'\u0C63' | '\u0C66'..'\u0C6F'
   | '\u0C81'..'\u0C83' | '\u0CBC' | '\u0CBE'..'\u0CC4' | '\u0CC6'..'\u0CC8'
   | '\u0CCA'..'\u0CCD' | '\u0CD5'..'\u0CD6' | '\u0CE2'..'\u0CE3'
   | '\u0CE6'..'\u0CEF' | '\u0CF3' | '\u0D00'..'\u0D03' | '\u0D3B'..'\u0D3C'
   | '\u0D3E'..'\u0D44' | '\u0D46'..'\u0D48' | '\u0D4A'..'\u0D4D' | '\u0D57'
   | '\u0D62'..'\u0D63' | '\u0D66'..'\u0D6F' | '\u0D81'..'\u0D83' | '\u0DCA'
   | '\u0DCF'..'\u0DD4' | '\u0DD6' | '\u0DD8'..'\u0DDF' | '\u0DE6'..'\u0DEF'
   | '\u0DF2'..'\u0DF3' | '\u0E31' | '\u0E34'..'\u0E3A' | '\u0E47'..'\u0E4E'
   | '\u0E50'..'\u0E59' | '\u0EB1' | '\u0EB4'..'\u0EBC' | '\u0EC8'..'\u0ECE'
   | '\u0ED0'..'\u0ED9' | '\u0F18'..'\u0F19' | '\u0F20'..'\u0F29' | '\u0F35'
   | '\u0F37' | '\u0F39' | '\u0F3E'..'\u0F3F' | '\u0F71'..'\u0F84'
   | '\u0F86'..'\u0F87' | '\u0F8D'..'\u0F97' | '\u0F99'..'\u0FBC' | '\u0FC6'
   | '\u102B'..'\u103E' | '\u1040'..'\u1049' | '\u1056'..'\u1059'
   | '\u105E'..'\u1060' | '\u1062'..'\u1064' | '\u1067'..'\u106D'
   | '\u1071'..'\u1074' | '\u1082'..'\u108D' | '\u108F'..'\u109D'
   | '\u135D'..'\u135F' | '\u1712'..'\u1715' | '\u1732'..'\u1734'
   | '\u1752'..'\u1753' | '\u1772'..'\u1773' | '\u17B4'..'\u17D3' | '\u17DD'
   | '\u17E0'..'\u17E9' | '\u180B'..'\u180D' | '\u180F'..'\u1819'
   | '\u1885'..'\u1886' | '\u18A9' | '\u1920'..'\u192B' | '\u1930'..'\u193B'
   | '\u1946'..'\u194F' | '\u19D0'..'\u19D9' | '\u1A17'..'\u1A1B'
   | '\u1A55'..'\u1A5E' | '\u1A60'..'\u1A7C' | '\u1A7F'..'\u1A89'
   | '\u1A90'..'\u1A99' | '\u1AB0'..'\u1ACE' | '\u1B00'..'\u1B04'
   | '\u1B34'..'\u1B44' | '\u1B50'..'\u1B59' | '\u1B6B'..'\u1B73'
   | '\u1B80'..'\u1B82' | '\u1BA1'..'\u1BAD' | '\u1BB0'..'\u1BB9'
   | '\u1BE6'..'\u1BF3' | '\u1C24'..'\u1C37' | '\u1C40'..'\u1C49'
   | '\u1C50'..'\u1C59' | '\u1CD0'..'\u1CD2' | '\u1CD4'..'\u1CE8' | '\u1CED'
   | '\u1CF4' | '\u1CF7'..'\u1CF9' | '\u1DC0'..'\u1DFF' | '\u20D0'..'\u20F0'
   | '\u2CEF'..'\u2CF1' | '\u2D7F' | '\u2DE0'..'\u2DFF' | '\u302A'..'\u302F'
   | '\u3099'..'\u309A' | '\uA620'..'\uA629' | '\uA66F'..'\uA672'
   | '\uA674'..'\uA67D' | '\uA69E'..'\uA69F' | '\uA6F0'..'\uA6F1' | '\uA802'
   | '\uA806' | '\uA80B' | '\uA823'..'\uA827' | '\uA82C'
   | '\uA880'..'\uA881' | '\uA8B4'..'\uA8C5' | '\uA8D0'..'\uA8D9'
   | '\uA8E0'..'\uA8F1' | '\uA8FF'..'\uA909' | '\uA926'..'\uA92D'
   | '\uA947'..'\uA953' | '\uA980'..'\uA983' | '\uA9B3'..'\uA9C0'
   | '\uA9D0'..'\uA9D9' | '\uA9E5' | '\uA9F0'..'\uA9F9' | '\uAA29'..'\uAA36'
   | '\uAA43' | '\uAA4C'..'\uAA4D' | '\uAA50'..'\uAA59' | '\uAA7B'..'\uAA7D'
   | '\uAAB0' | '\uAAB2'..'\uAAB4' | '\uAAB7'..'\uAAB8' | '\uAABE'..'\uAABF'
   | '\uAAC1' | '\uAAEB'..'\uAAEF' | '\uAAF5'..'\uAAF6' | '\uABE3'..'\uABEA'
   | '\uABEC'..'\uABED' | '\uABF0'..'\uABF9' | '\uFB1E' | '\uFE00'..'\uFE0F'
   | '\uFE20'..'\uFE2F' | '\uFF10'..'\uFF19'
  ;

protected
U_PUNCT
  : '\u00A1' | '\u00A7' | '\u00AB' | '\u00B6'..'\u00B7' | '\u00BB'
   | '\u00BF' | '\u037E' | '\u0387' | '\u055A'..'\u055F'
   | '\u0589'..'\u058A' | '\u05BE' | '\u05C0' | '\u05C3' | '\u05C6'
   | '\u05F3'..'\u05F4' | '\u0609'..'\u060A' | '\u060C'..'\u060D' | '\u061B'
   | '\u061D'..'\u061F' | '\u066A'..'\u066D' | '\u06D4' | '\u0700'..'\u070D'
   | '\u07F7'..'\u07F9' | '\u0830'..'\u083E' | '\u085E' | '\u0964'..'\u0965'
   | '\u0970' | '\u09FD' | '\u0A76' | '\u0AF0' | '\u0C77' | '\u0C84'
   | '\u0DF4' | '\u0E4F' | '\u0E5A'..'\u0E5B' | '\u0F04'..'\u0F12'
   | '\u0F14' | '\u0F3A'..'\u0F3D' | '\u0F85' | '\u0FD0'..'\u0FD4'
   | '\u0FD9'..'\u0FDA' | '\u104A'..'\u104F' | '\u10FB' | '\u1360'..'\u1368'
   | '\u1400' | '\u166E' | '\u169B'..'\u169C' | '\u16EB'..'\u16ED'
   | '\u1735'..'\u1736' | '\u17D4'..'\u17D6' | '\u17D8'..'\u17DA'
   | '\u1800'..'\u180A' | '\u1944'..'\u1945' | '\u1A1E'..'\u1A1F'
   | '\u1AA0'..'\u1AA6' | '\u1AA8'..'\u1AAD' | '\u1B5A'..'\u1B60'
   | '\u1B7D'..'\u1B7E' | '\u1BFC'..'\u1BFF' | '\u1C3B'..'\u1C3F'
   | '\u1C7E'..'\u1C7F' | '\u1CC0'..'\u1CC7' | '\u1CD3' | '\u2010'..'\u2027'
   | '\u2030'..'\u2043' | '\u2045'..'\u2051' | '\u2053'..'\u205E'
   | '\u207D'..'\u207E' | '\u208D'..'\u208E' | '\u2308'..'\u230B'
   | '\u2329'..'\u232A' | '\u2768'..'\u2775' | '\u27C5'..'\u27C6'
   | '\u27E6'..'\u27EF' | '\u2983'..'\u2998' | '\u29D8'..'\u29DB'
   | '\u29FC'..'\u29FD' | '\u2CF9'..'\u2CFC' | '\u2CFE'..'\u2CFF' | '\u2D70'
   | '\u2E00'..'\u2E2E' | '\u2E30'..'\u2E4F' | '\u2E52'..'\u2E5D'
   | '\u3001'..'\u3003' | '\u3008'..'\u3011' | '\u3014'..'\u301F' | '\u3030'
   | '\u303D' | '\u30A0' | '\u30FB' | '\uA4FE'..'\uA4FF'
   | '\uA60D'..'\uA60F' | '\uA673' | '\uA67E' | '\uA6F2'..'\uA6F7'
   | '\uA874'..'\uA877' | '\uA8CE'..'\uA8CF' | '\uA8F8'..'\uA8FA' | '\uA8FC'
   | '\uA92E'..'\uA92F' | '\uA95F' | '\uA9C1'..'\uA9CD' | '\uA9DE'..'\uA9DF'
   | '\uAA5C'..'\uAA5F' | '\uAADE'..'\uAADF' | '\uAAF0'..'\uAAF1' | '\uABEB'
   | '\uFD3E'..'\uFD3F' | '\uFE10'..'\uFE19' | '\uFE30'..'\uFE52'
   | '\uFE54'..'\uFE61' | '\uFE63' | '\uFE68' | '\uFE6A'..'\uFE6B'
   | '\uFF01'..'\uFF03' | '\uFF05'..'\uFF0A' | '\uFF0C'..'\uFF0F'
   | '\uFF1A'..'\uFF1B' | '\uFF1F'..'\uFF20' | '\uFF3B'..'\uFF3D' | '\uFF3F'
   | '\uFF5B' | '\uFF5D' | '\uFF5F'..'\uFF65'
  ;

protected
U_SPACE
  : '\u00A0' | '\u1680' | '\u2000'..'\u200A' | '\u2028'..'\u2029' | '\u202F'
   | '\u205F' | '\u3000'
  ;

protected
U_OTHER
  : '\u0080'..'\u009F' | '\u00A2'..'\u00A6' | '\u00A8'..'\u00A9'
   | '\u00AC'..'\u00B4' | '\u00B8'..'\u00B9' | '\u00BC'..'\u00BE' | '\u00D7'
   | '\u00F7' | '\u02C2'..'\u02C5' | '\u02D2'..'\u02DF' | '\u02E5'..'\u02EB'
   | '\u02ED' | '\u02EF'..'\u02FF' | '\u0375' | '\u0378'..'\u0379'
   | '\u0380'..'\u0385' | '\u038B' | '\u038D' | '\u03A2' | '\u03F6'
   | '\u0482' | '\u0530' | '\u0557'..'\u0558' | '\u058B'..'\u0590'
   | '\u05C8'..'\u05CF' | '\u05EB'..'\u05EE' | '\u05F5'..'\u0608' | '\u060B'
   | '\u060E'..'\u060F' | '\u061C' | '\u06DD'..'\u06DE' | '\u06E9'
   | '\u06FD'..'\u06FE' | '\u070E'..'\u070F' | '\u074B'..'\u074C'
   | '\u07B2'..'\u07BF' | '\u07F6' | '\u07FB'..'\u07FC' | '\u07FE'..'\u07FF'
   | '\u082E'..'\u082F' | '\u083F' | '\u085C'..'\u085D' | '\u085F'
   | '\u086B'..'\u086F' | '\u0888' | '\u088F'..'\u0897' | '\u08E2'
   | '\u0984' | '\u098D'..'\u098E' | '\u0991'..'\u0992' | '\u09A9'
   | '\u09B1' | '\u09B3'..'\u09B5' | '\u09BA'..'\u09BB' | '\u09C5'..'\u09C6'
   | '\u09C9'..'\u09CA' | '\u09CF'..'\u09D6' | '\u09D8'..'\u09DB' | '\u09DE'
   | '\u09E4'..'\u09E5' | '\u09F2'..'\u09FB' | '\u09FF'..'\u0A00' | '\u0A04'
   | '\u0A0B'..'\u0A0E' | '\u0A11'..'\u0A12' | '\u0A29' | '\u0A31'
   | '\u0A34' | '\u0A37' | '\u0A3A'..'\u0A3B' | '\u0A3D'
   | '\u0A43'..'\u0A46' | '\u0A49'..'\u0A4A' | '\u0A4E'..'\u0A50'
   | '\u0A52'..'\u0A58' | '\u0A5D' | '\u0A5F'..'\u0A65' | '\u0A77'..'\u0A80'
   | '\u0A84' | '\u0A8E' | '\u0A92' | '\u0AA9' | '\u0AB1' | '\u0AB4'
   | '\u0ABA'..'\u0ABB' | '\u0AC6' | '\u0ACA' | '\u0ACE'..'\u0ACF'
   | '\u0AD1'..'\u0ADF' | '\u0AE4'..'\u0AE5' | '\u0AF1'..'\u0AF8' | '\u0B00'
   | '\u0B04' | '\u0B0D'..'\u0B0E' | '\u0B11'..'\u0B12' | '\u0B29'
   | '\u0B31' | '\u0B34' | '\u0B3A'..'\u0B3B' | '\u0B45'..'\u0B46'
   | '\u0B49'..'\u0B4A' | '\u0B4E'..'\u0B54' | '\u0B58'..'\u0B5B' | '\u0B5E'
   | '\u0B64'..'\u0B65' | '\u0B70' | '\u0B72'..'\u0B81' | '\u0B84'
   | '\u0B8B'..'\u0B8D' | '\u0B91' | '\u0B96'..'\u0B98' | '\u0B9B'
   | '\u0B9D' | '\u0BA0'..'\u0BA2' | '\u0BA5'..'\u0BA7' | '\u0BAB'..'\u0BAD'
   | '\u0BBA'..'\u0BBD' | '\u0BC3'..'\u0BC5' | '\u0BC9' | '\u0BCE'..'\u0BCF'
   | '\u0BD1'..'\u0BD6' | '\u0BD8'..'\u0BE5' | '\u0BF0'..'\u0BFF' | '\u0C0D'
   | '\u0C11' | '\u0C29' | '\u0C3A'..'\u0C3B' | '\u0C45' | '\u0C49'
   | '\u0C4E'..'\u0C54' | '\u0C57' | '\u0C5B'..'\u0C5C' | '\u0C5E'..'\u0C5F'
   | '\u0C64'..'\u0C65' | '\u0C70'..'\u0C76' | '\u0C78'..'\u0C7F' | '\u0C8D'
   | '\u0C91' | '\u0CA9' | '\u0CB4' | '\u0CBA'..'\u0CBB' | '\u0CC5'
   | '\u0CC9' | '\u0CCE'..'\u0CD4' | '\u0CD7'..'\u0CDC' | '\u0CDF'
   | '\u0CE4'..'\u0CE5' | '\u0CF0' | '\u0CF4'..'\u0CFF' | '\u0D0D'
   | '\u0D11' | '\u0D45' | '\u0D49' | '\u0D4F'..'\u0D53'
   | '\u0D58'..'\u0D5E' | '\u0D64'..'\u0D65' | '\u0D70'..'\u0D79' | '\u0D80'
   | '\u0D84' | '\u0D97'..'\u0D99' | '\u0DB2' | '\u0DBC'
   | '\u0DBE'..'\u0DBF' | '\u0DC7'..'\u0DC9' | '\u0DCB'..'\u0DCE' | '\u0DD5'
   | '\u0DD7' | '\u0DE0'..'\u0DE5' | '\u0DF0'..'\u0DF1' | '\u0DF5'..'\u0E00'
   | '\u0E3B'..'\u0E3F' | '\u0E5C'..'\u0E80' | '\u0E83' | '\u0E85'
   | '\u0E8B' | '\u0EA4' | '\u0EA6' | '\u0EBE'..'\u0EBF' | '\u0EC5'
   | '\u0EC7' | '\u0ECF' | '\u0EDA'..'\u0EDB' | '\u0EE0'..'\u0EFF'
   | '\u0F01'..'\u0F03' | '\u0F13' | '\u0F15'..'\u0F17' | '\u0F1A'..'\u0F1F'
   | '\u0F2A'..'\u0F34' | '\u0F36' | '\u0F38' | '\u0F48'
   | '\u0F6D'..'\u0F70' | '\u0F98' | '\u0FBD'..'\u0FC5' | '\u0FC7'..'\u0FCF'
   | '\u0FD5'..'\u0FD8' | '\u0FDB'..'\u0FFF' | '\u109E'..'\u109F' | '\u10C6'
   | '\u10C8'..'\u10CC' | '\u10CE'..'\u10CF' | '\u1249' | '\u124E'..'\u124F'
   | '\u1257' | '\u1259' | '\u125E'..'\u125F' | '\u1289'
   | '\u128E'..'\u128F' | '\u12B1' | '\u12B6'..'\u12B7' | '\u12BF'
   | '\u12C1' | '\u12C6'..'\u12C7' | '\u12D7' | '\u1311'
   | '\u1316'..'\u1317' | '\u135B'..'\u135C' | '\u1369'..'\u137F'
   | '\u1390'..'\u139F' | '\u13F6'..'\u13F7' | '\u13FE'..'\u13FF' | '\u166D'
   | '\u169D'..'\u169F' | '\u16F9'..'\u16FF' | '\u1716'..'\u171E'
   | '\u1737'..'\u173F' | '\u1754'..'\u175F' | '\u176D' | '\u1771'
   | '\u1774'..'\u177F' | '\u17DB' | '\u17DE'..'\u17DF' | '\u17EA'..'\u17FF'
   | '\u180E' | '\u181A'..'\u181F' | '\u1879'..'\u187F' | '\u18AB'..'\u18AF'
   | '\u18F6'..'\u18FF' | '\u191F' | '\u192C'..'\u192F' | '\u193C'..'\u1943'
   | '\u196E'..'\u196F' | '\u1975'..'\u197F' | '\u19AC'..'\u19AF'
   | '\u19CA'..'\u19CF' | '\u19DA'..'\u19FF' | '\u1A1C'..'\u1A1D' | '\u1A5F'
   | '\u1A7D'..'\u1A7E' | '\u1A8A'..'\u1A8F' | '\u1A9A'..'\u1A9F'
   | '\u1AAE'..'\u1AAF' | '\u1ACF'..'\u1AFF' | '\u1B4D'..'\u1B4F'
   | '\u1B61'..'\u1B6A' | '\u1B74'..'\u1B7C' | '\u1B7F' | '\u1BF4'..'\u1BFB'
   | '\u1C38'..'\u1C3A' | '\u1C4A'..'\u1C4C' | '\u1C89'..'\u1C8F'
   | '\u1CBB'..'\u1CBC' | '\u1CC8'..'\u1CCF' | '\u1CFB'..'\u1CFF'
   | '\u1F16'..'\u1F17' | '\u1F1E'..'\u1F1F' | '\u1F46'..'\u1F47'
   | '\u1F4E'..'\u1F4F' | '\u1F58' | '\u1F5A' | '\u1F5C' | '\u1F5E'
   | '\u1F7E'..'\u1F7F' | '\u1FB5' | '\u1FBD' | '\u1FBF'..'\u1FC1'
   | '\u1FC5' | '\u1FCD'..'\u1FCF' | '\u1FD4'..'\u1FD5' | '\u1FDC'..'\u1FDF'
   | '\u1FED'..'\u1FF1' | '\u1FF5' | '\u1FFD'..'\u1FFF' | '\u200B'..'\u200F'
   | '\u202A'..'\u202E' | '\u2044' | '\u2052' | '\u2060'..'\u2070'
   | '\u2072'..'\u207C' | '\u2080'..'\u208C' | '\u208F' | '\u209D'..'\u20CF'
   | '\u20F1'..'\u2101' | '\u2103'..'\u2106' | '\u2108'..'\u2109' | '\u2114'
   | '\u2116'..'\u2118' | '\u211E'..'\u2123' | '\u2125' | '\u2127'
   | '\u2129' | '\u212E' | '\u213A'..'\u213B' | '\u2140'..'\u2144'
   | '\u214A'..'\u214D' | '\u214F'..'\u215F' | '\u2189'..'\u2307'
   | '\u230C'..'\u2328' | '\u232B'..'\u2767' | '\u2776'..'\u27C4'
   | '\u27C7'..'\u27E5' | '\u27F0'..'\u2982' | '\u2999'..'\u29D7'
   | '\u29DC'..'\u29FB' | '\u29FE'..'\u2BFF' | '\u2CE5'..'\u2CEA'
   | '\u2CF4'..'\u2CF8' | '\u2CFD' | '\u2D26' | '\u2D28'..'\u2D2C'
   | '\u2D2E'..'\u2D2F' | '\u2D68'..'\u2D6E' | '\u2D71'..'\u2D7E'
   | '\u2D97'..'\u2D9F' | '\u2DA7' | '\u2DAF' | '\u2DB7' | '\u2DBF'
   | '\u2DC7' | '\u2DCF' | '\u2DD7' | '\u2DDF' | '\u2E50'..'\u2E51'
   | '\u2E5E'..'\u2FFF' | '\u3004' | '\u3012'..'\u3013' | '\u3020'
   | '\u3036'..'\u3037' | '\u303E'..'\u3040' | '\u3097'..'\u3098'
   | '\u309B'..'\u309C' | '\u3100'..'\u3104' | '\u3130' | '\u318F'..'\u319F'
   | '\u31C0'..'\u31EF' | '\u3200'..'\u33FF' | '\u4DC0'..'\u4DFF'
   | '\uA48D'..'\uA4CF' | '\uA62C'..'\uA63F' | '\uA6F8'..'\uA716'
   | '\uA720'..'\uA721' | '\uA789'..'\uA78A' | '\uA7CB'..'\uA7CF' | '\uA7D2'
   | '\uA7D4' | '\uA7DA'..'\uA7F1' | '\uA828'..'\uA82B' | '\uA82D'..'\uA83F'
   | '\uA878'..'\uA87F' | '\uA8C6'..'\uA8CD' | '\uA8DA'..'\uA8DF'
   | '\uA954'..'\uA95E' | '\uA97D'..'\uA97F' | '\uA9CE' | '\uA9DA'..'\uA9DD'
   | '\uA9FF' | '\uAA37'..'\uAA3F' | '\uAA4E'..'\uAA4F' | '\uAA5A'..'\uAA5B'
   | '\uAA77'..'\uAA79' | '\uAAC3'..'\uAADA' | '\uAAF7'..'\uAB00'
   | '\uAB07'..'\uAB08' | '\uAB0F'..'\uAB10' | '\uAB17'..'\uAB1F' | '\uAB27'
   | '\uAB2F' | '\uAB5B' | '\uAB6A'..'\uAB6F' | '\uABEE'..'\uABEF'
   | '\uABFA'..'\uABFF' | '\uD7A4'..'\uD7AF' | '\uD7C7'..'\uD7CA'
   | '\uD7FC'..'\uF8FF' | '\uFA6E'..'\uFA6F' | '\uFADA'..'\uFAFF'
   | '\uFB07'..'\uFB12' | '\uFB18'..'\uFB1C' | '\uFB29' | '\uFB37'
   | '\uFB3D' | '\uFB3F' | '\uFB42' | '\uFB45' | '\uFBB2'..'\uFBD2'
   | '\uFD40'..'\uFD4F' | '\uFD90'..'\uFD91' | '\uFDC8'..'\uFDEF'
   | '\uFDFC'..'\uFDFF' | '\uFE1A'..'\uFE1F' | '\uFE53' | '\uFE62'
   | '\uFE64'..'\uFE67' | '\uFE69' | '\uFE6C'..'\uFE6F' | '\uFE75'
   | '\uFEFD'..'\uFF00' | '\uFF04' | '\uFF0B' | '\uFF1C'..'\uFF1E'
   | '\uFF3E' | '\uFF40' | '\uFF5C' | '\uFF5E' | '\uFFBF'..'\uFFC1'
   | '\uFFC8'..'\uFFC9' | '\uFFD0'..'\uFFD1' | '\uFFD8'..'\uFFD9'
   | '\uFFDD'..'\uFFFE'
  ;

// END generated Unicode classes
