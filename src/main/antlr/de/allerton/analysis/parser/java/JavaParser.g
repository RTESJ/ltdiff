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

/* Java 1.1 Recognizer Grammar
 *
 * changed to: Java 1.3 Grammar!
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
 */

parser grammar JavaParser;

options
{
  tokenVocab = JavaLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
}

@header
{
  package de.allerton.analysis.parser.java;

  import static de.allerton.analysis.parser.java.symtab.Constants.*;

  import de.allerton.analysis.parser.Block;
  import de.allerton.analysis.parser.SourceStream;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenAdaptor;
  import de.allerton.analysis.parser.TokenParser;
  import de.allerton.analysis.parser.java.symtab.*;
  import de.allerton.analysis.suffix.Atom;

  import java.io.IOException;
  import java.io.InputStream;
  import java.util.Vector;
}

@members
{
  private SymbolTable _symbolTable;
  private boolean _savingExpression = false;

  public SymbolTable getSymbolTable() { return _symbolTable; }
  public void setSymbolTable(SymbolTable value) { _symbolTable = value; }

  /**
   * This routine parses an input stream and returns the created AST.
   */
  public static TokenAST makeAST(InputStream s, SymbolTable sym)
    throws IOException, RecognitionException
  {
    JavaLexer lexer = new JavaLexer(new SourceStream(s, false));
    s.close();

    // Create a parser that reads from the scanner
    JavaParser parser = new JavaParser(new CommonTokenStream(lexer));
    parser.setTreeAdaptor(new TokenAdaptor(lexer.getComments()));
    parser.setSymbolTable(sym);

    // start parsing at the compilationUnit rule
    return siblings(parser.compilationUnit().getTree());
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

  // After a syntax error in it, a rule goes on without the name it lacks:
  // the name is null, and so nothing is defined or referenced.

  public void defineVariable(Token name, Reference type, Modifiers mods) {
    if (name == null) return;
    _symbolTable.defineVariable((Atom)name, type, mods);
    //System.err.println("Variable: "+name.getText()+" type: "+
    //		 type.getText());
  }

  public Definition defineParameter(Token name, Reference type,
				    boolean isFinal) {
    return _symbolTable.defineParameter((Atom)name, type, isFinal);
  }

  public void defineLabel(Token tok) {
    if (tok == null) return;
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
  }

  public void labelReference(Token tok) {
    if (tok == null) return;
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

// The tree of a rule is built as in ANTLR 2: an action that puts a new
// root above it, root_0 = TokenAST.tree(TYPE, "text", root_0), stands
// for #rule = #([TYPE, "text"], #rule).  The children the rule adds after
// such an action become children of the new root.


// Compilation Unit: In Java, this is a single file.  This is the start
//   rule for this parser
compilationUnit
  :	//A compilation unit starts with an optional package definition
	( packageDefinition )?

	// Next we have a series of zero or more import statements
	( importDefinition )*

	// Wrapping things up with any number of class or interface
	//    definitions
	( objectDefinition )*

	EOF
	{ root_0 = TokenAST.tree(INODE_FILE, "compilationUnit", root_0); }
  ;


// Package statement: "package" followed by an identifier.
packageDefinition
  :	LITERAL_package id=identifier SEMI
	{ root_0 = TokenAST.tree(INODE_MODULE, "packageDef", root_0);
	  definePackage($id.ref);
	}
  ;


// Import statement: import followed by a package or class name
importDefinition
  :	LITERAL_import id=identifierStar SEMI
	{ root_0 = TokenAST.tree(INODE_IMPORT, "importDefinition", root_0);
	  addImport($id.ref);
	}
  ;

// A type definition in a file is either a class or interface definition.
objectDefinition
  :	m=modifiers
	( classDefinition[$m.mods]
	| interfaceDefinition[$m.mods]
	)
	{ root_0 = TokenAST.tree(INODE_CLASS, "objectDef", root_0); }
  |	SEMI
  ;

// A declaration is the creation of a reference or primitive-type variable
//  Create a separate Type/Var tree for each var in the var list.
declaration
  :	m=modifiers t=typeSpec variableDefinitions[null, $t.ref]
	{ root_0 = TokenAST.tree(INODE_VARIABLE, "declaration", root_0); }
  ;

// A list of zero or more modifiers.  We could have used (modifier)* in
//   place of a call to modifiers, but I thought it was a good idea to keep
//   this rule separate so they can easily be collected in a Vector if
//   someone so desires
modifiers returns [Modifiers mods]
@init { $mods = new Modifiers(); }
  :
	(       ( modifier[$mods] )+
	  { root_0 = TokenAST.tree(INODE_QUALIFIERS, "modifiers", root_0); }
	)?
  ;


// modifiers for Java classes, interfaces, class/instance vars and methods
modifier [Modifiers mods]
  :	LITERAL_private          { mods.setModifier(MOD_PRIVATE); }
  |	LITERAL_public           { mods.setModifier(MOD_PUBLIC); }
  |	LITERAL_protected        { mods.setModifier(MOD_PROTECTED); }
  |	LITERAL_static           { mods.setModifier(MOD_STATIC); }
  |	LITERAL_transient
  |	LITERAL_final            { mods.setModifier(MOD_FINAL); }
  |	LITERAL_abstract
  |	LITERAL_native
  |	LITERAL_threadsafe
  |	LITERAL_synchronized
    //	|	"const"			// reserved word; leave out
  |	LITERAL_volatile
  |	LITERAL_strictfp
  ;


// A type specification is a type name with possible brackets afterwards
//   (which would make it an array type).
typeSpec returns [Reference ref]
  :	(       c=classTypeSpec { $ref = $c.ref; }
	|       b=builtInTypeSpec { $ref = $b.ref; } )
	{ root_0 = TokenAST.tree(INODE_TYPE, "typeSpec", root_0); }
  ;

// A class type specification is a class type with possible brackets afterwards
//   (which would make it an array type).
classTypeSpec returns [Reference ref]
  :	i=identifier { $ref = $i.ref; } (LBRACK RBRACK { $ref.increaseDim(); } )*
  ;

// A builtin type specification is a builtin type with possible brackets
// afterwards (which would make it an array type).
builtInTypeSpec returns [Reference ref]
  :	b=builtInType { $ref = $b.ref; } (LBRACK RBRACK { $ref.increaseDim(); } )*
  ;

// A type name. which is either a (possibly qualified) class name or
//   a primitive (builtin) type
type returns [Reference ref]
  :	i=identifier { $ref = $i.ref; }
  |	b=builtInType { $ref = $b.ref; }
  ;

// The primitive types.
builtInType returns [Reference ref]
  :	v=LITERAL_void       { $ref = (Reference)_symbolTable.getRef((Atom)$v); }
  |     bo=LITERAL_boolean { $ref = (Reference)_symbolTable.getRef((Atom)$bo); }
  |     by=LITERAL_byte    { $ref = (Reference)_symbolTable.getRef((Atom)$by); }
  |     c=LITERAL_char     { $ref = (Reference)_symbolTable.getRef((Atom)$c); }
  |     s=LITERAL_short    { $ref = (Reference)_symbolTable.getRef((Atom)$s); }
  |     i=LITERAL_int      { $ref = (Reference)_symbolTable.getRef((Atom)$i); }
  |     f=LITERAL_float    { $ref = (Reference)_symbolTable.getRef((Atom)$f); }
  |     l=LITERAL_long     { $ref = (Reference)_symbolTable.getRef((Atom)$l); }
  |     d=LITERAL_double   { $ref = (Reference)_symbolTable.getRef((Atom)$d); }
  ;

// A (possibly-qualified) java identifier.  We start with the first IDENT
//   and expand its name by adding dots and following IDENTS
identifier returns [Reference ref]
  :	id1=IDENT       { $ref = (Reference)_symbolTable.getRef((Atom)$id1); }
	( DOT id2=IDENT { $ref.addScope((Reference)_symbolTable.
			  getRef((Atom)$id2)); }                 )*
	{ root_0 = TokenAST.tree(INODE_NAME, "identifier", root_0); }
  ;

identifierStar returns [Reference ref]
  : id1=IDENT       { $ref = (Reference)_symbolTable.getRef((Atom)$id1); }
	( DOT id2=IDENT { $ref.addScope((Reference)_symbolTable.getRef((Atom)$id2));}
	)*
	( DOT st=STAR   { $ref.addScope((Reference)_symbolTable.getRef((Atom)$st));}
	)?
  ;


// Definition of a Java class
classDefinition [Modifiers mods]
@init
{ Reference superClass = null;
  Vector interfaces = null;
  Token name = null; }
  :	LITERAL_class n=ident { name = $n.t; }
	// it _might_ have a superclass...
	( LITERAL_extends s=identifier { superClass = $s.ref; } )?
	// it might implement some interfaces...
	( i=implementsClause { interfaces = $i.interfaces; } )?
	{ defineClass(name, superClass, interfaces, mods); }
	// now parse the body of the class
	classBlock[name]
	{ root_0 = TokenAST.tree(INODE_BLOCK, "classDef", root_0);
	  popScope();
	}
  ;

// A class can implement several interfaces...
implementsClause returns [Vector interfaces]
  :       LITERAL_implements        { $interfaces = new Vector(); }
	id=identifier             { $interfaces.addElement($id.ref); }
	( COMMA id2=identifier    { $interfaces.addElement($id2.ref); }  )*
	{ root_0 = TokenAST.tree(INODE_INHERIT, "implementsClause", root_0); }
  ;


// Definition of a Java Interface
interfaceDefinition[Modifiers mods]
@init
{ Vector ext = null;
  Token name = null; }
  :	LITERAL_interface n=ident { name = $n.t; }
	// it might extend some other interfaces
	( e=extendsClause { ext = $e.ext; } )?
	{ defineInterface(name, ext, mods); }
	// now parse the body of the interface (looks like a class...)
	classBlock[name]
	{ root_0 = TokenAST.tree(INODE_BLOCK, "interfaceDef", root_0);
	  popScope();
	}
  ;


// An interface can extend several interfaces...
extendsClause returns [Vector ext]
  :       LITERAL_extends           { $ext = new Vector(); }
	id=identifier             { $ext.addElement($id.ref); }
	( COMMA id2=identifier    { $ext.addElement($id2.ref); }  )*
	{ root_0 = TokenAST.tree(INODE_INHERIT, "interfaceExtends", root_0); }
  ;


// This is the body of a class.  You can have fields and extra semicolons,
// That's about it (until you see what a field is...)
classBlock[Token name]
  :	begin=LCURLY
	( field | SEMI )*
	end=RCURLY
	{ root_0 = TokenAST.tree(INODE_BLOCK, "classBlock", root_0);
	  if (name != null) // no annonymous classes...
	    saveBlock(name, $begin, $end, 0);
	}
  ;

// Now the various things that can be defined inside a class or interface...
// Note that not all of these are really valid in an interface (constructors,
// for example), and if this grammar were used for a compiler there would
// need to be some semantic checks to make sure we're doing the right thing...
field
@init
{ Reference type = null;
  Token name = null;
  Vector param = null;
  Vector except = null; }
  :	// method, constructor, or variable declaration
	(	m=modifiers
	  (	c=ctorHead[$m.mods] compoundStatement[false, $c.name]
		{ popScope(); }
		// constructor
	  |	classDefinition[$m.mods]       // inner class
	  |	interfaceDefinition[$m.mods]   // inner interface
	  |	t=typeSpec { type = $t.ref; } // method or variable declaration(s)
		(	n=ident { name = $n.t; } // the name of the method

		  // parse the formal parameter declarations.
		  p=parameterDeclarationList { param = $p.param; }

		  (LBRACK RBRACK { type.increaseDim(); } )*

		  // get the list of exceptions
		  ( x=throwsClause { except = $x.except; } )?
		  { defineMethod(name, type, param, except, $m.mods); }
		  ( compoundStatement[false, name]
		  | SEMI
		  )
		  { popScope(); }
		| variableDefinitions[$m.mods, type] SEMI
		)
	  )

	  // "static { ... }" class initializer
	|	LITERAL_static { defineMethod(null, null, null, null,
		  new Modifiers(MOD_STATIC)); }
	  compoundStatement[false, null]
	  { popScope(); }

	  // "{ ... }" instance initializer
	|       { defineMethod(null, null, null, null, new Modifiers()); }
	  compoundStatement[false, null]
	  { popScope(); }
	)
	{ root_0 = TokenAST.tree(INODE_STATEMENT, "field", root_0); }
  ;


variableDefinitions[Modifiers mods, Reference typeRef]
  :	variableDeclarator[mods, typeRef]
	(	COMMA
	  variableDeclarator[mods, typeRef]
	)*
  ;


// Declaration of a variable.  This can be a class/instance variable,
//  or a local variable in a method
//  It can also include possible initialization.
variableDeclarator[Modifiers mods, Reference typeRef]
@init { int dim=0; }
  :	id=ident { dim = typeRef.getDimension(); }
	(LBRACK RBRACK { typeRef.increaseDim(); } )*
	{ defineVariable($id.t, typeRef, mods); typeRef.setDimension(dim); }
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
		COMMA initializer
	  )*
	  (COMMA)?
	)?
	RCURLY
	{ root_0 = TokenAST.tree(INODE_ARRAY_INITIALIZER, "arrayInit", root_0); }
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
@init
{ Vector param = null;
  Vector except = null; }
  :	n=ident { $name = $n.t; } // the name of the method

	// parse the formal parameter declarations.
	p=parameterDeclarationList { param = $p.param; }

	// get the list of exceptions
	( x=throwsClause { except = $x.except; } )?

	{ defineMethod($name, null, param, except, mods); }
  ;

// This is a list of exception classes that the method is declared to throw
throwsClause returns [Vector except]
  :	LITERAL_throws id=identifier { $except = new Vector();
	  $except.addElement($id.ref); }
	( COMMA id2=identifier  { $except.addElement($id2.ref); }  )*
  ;


// A list of formal parameters
parameterDeclarationList returns [Vector param]
  :
	LPAREN
	( p=parameterDeclaration          { $param = new Vector();
					    $param.addElement($p.param); }
	  ( COMMA p2=parameterDeclaration { $param.addElement($p2.param); }  )*
	)?
	RPAREN
	{ root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS, "parameterDeclList",
				  root_0);
	}
  ;

// A formal parameter.
parameterDeclaration returns [Definition param]
@init { boolean isFinal = false; }
  :
	( LITERAL_final { isFinal = true; } )?
	t=typeSpec id=ident
	( LBRACK RBRACK { $t.ref.increaseDim(); } )*
	{ root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS, "parameterDecl", root_0);
	  $param = defineParameter($id.t, $t.ref, isFinal);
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
  :	begin=LCURLY                  { if (unnamedBlock) defineBlock($begin); }
	// include the (possibly-empty) list of statements
	(statement)*
	end=RCURLY                    { if (unnamedBlock) popScope(); }
	{ root_0 = TokenAST.tree(INODE_STATEMENT, "compoundStatement", root_0);
	  if (name != null) saveBlock(name, $begin, $end, 1); }
  ;


statement
// A list of statements in curly braces -- start a new scope!
  :	(compoundStatement[true, null]

	  // declarations are ambiguous with "ID DOT" relative to expression
	  // statements.  Must backtrack to be sure.  Could use a semantic
	  // predicate to test symbol table to see what the type was coming
	  // up, but that's pretty hard without a symbol table ;)
	|	(declaration)=> declaration SEMI

	  // class definition
	|	m=modifiers classDefinition[$m.mods]

	  // An expression statement.  This could be a method call,
	  // assignment statement, or any other expression evaluated for
	  // side-effects.
	|	expression SEMI

	  // Attach a label to the front of a statement
	|	id=ident COLON { defineLabel($id.t); } statement

	  // If-else statement
	|	LITERAL_if LPAREN expression RPAREN statement
	  (
		// CONFLICT: the old "dangling-else" problem...
		//           ANTLR generates proper code matching
		//	      as soon as possible.  Hush warning.
		options {
		  greedy = true;
		}
	  :
		LITERAL_else statement
	  )?

	  // For statement
	|	t=LITERAL_for
	  LPAREN                      { defineBlock($t); }
	  forInit         SEMI   // initializer
	  (expression)?	SEMI   // condition test
	  (expressionList)?      // updater
	  RPAREN
	  // statement to loop over
	  statement                   { popScope(); }

	  // While statement
	|	LITERAL_while LPAREN expression RPAREN statement

	  // do-while statement
	|	LITERAL_do statement LITERAL_while LPAREN expression RPAREN SEMI

	  // get out of a loop (or switch)
	|	LITERAL_break (id2=ident { labelReference($id2.t); } )? SEMI

	  // do next iteration of a loop
	|	LITERAL_continue (id3=ident { labelReference($id3.t); } )? SEMI

	  // Return an expression
	|	LITERAL_return (expression)? SEMI

	  // switch/case statement
	|	LITERAL_switch LPAREN expression RPAREN LCURLY
	  ( casesGroup )*
	  RCURLY

	  // exception try-catch block
	|	tryBlock

	  // throw an exception
	|	LITERAL_throw expression SEMI

	  // synchronize a statement
	|	LITERAL_synchronized LPAREN expression RPAREN
	  compoundStatement[true, null]

	  // empty statement
	|	SEMI)
	{ root_0 = TokenAST.tree(INODE_STATEMENT, "statement", root_0); }
  ;


casesGroup
  :	(    // CONFLICT: to which case group do the statements bind?
	  //           ANTLR generates proper code: it groups the
	  //           many "case"/"default" labels together then
	  //           follows them with the statements
	  options { greedy = true; }:
	  aCase
	)+
	(statement)*
  ;

aCase
  :	(LITERAL_case expression | LITERAL_default) COLON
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
  :	LITERAL_try compoundStatement[true, null]
	(handler)*
	( LITERAL_finally compoundStatement[true, null] )?
  ;


// an exception handler
handler
  :	c=LITERAL_catch LPAREN p=parameterDeclaration RPAREN
	{ defineCatch($c, $p.param); }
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
@init { boolean save=false; }
  :	{ save = !_savingExpression;
	  _savingExpression = true;
	}
	assignmentExpression
	{ root_0 = TokenAST.tree(INODE_EXPRESSION, "Expression", root_0);
	  if (save) {
	    reference(root_0);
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
	  { root_0 = TokenAST.tree(INODE_PARAMETER_LIST, "ParameterList",
				    root_0); }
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
	  { root_0 = TokenAST.tree(INODE_ASSIGNMENT_EXPR, "AssignmentExpr",
				    root_0); }
	)?
  ;


// conditional test (level 12)
conditionalExpression
  :
    logicalOrExpression
    ( QUESTION conditionalExpression COLON conditionalExpression
	  { root_0 = TokenAST.tree(INODE_COND_TEST_EXPR, "ConditionalExpr",
				    root_0); }
	)?
  ;


// logical or (||)  (level 11)
logicalOrExpression
  :	logicalAndExpression
    ( { root_0 = TokenAST.tree(INODE_LOGICAL_EXPR, "logicalOrExpr", root_0); }
	  LOR logicalAndExpression)*
  ;


// logical and (&&)  (level 10)
logicalAndExpression
  :	inclusiveOrExpression
    ( { root_0 = TokenAST.tree(INODE_LOGICAL_EXPR, "logicalAndExpr", root_0); }
	  LAND inclusiveOrExpression)*
  ;


// bitwise or non-short-circuiting or (|)  (level 9)
inclusiveOrExpression
  :	exclusiveOrExpression
    ( { root_0 = TokenAST.tree(INODE_INCL_OR_EXPR, "InclusiveOrExpr",
				root_0); }
	  BOR exclusiveOrExpression)*
  ;


// exclusive or (^)  (level 8)
exclusiveOrExpression
  :	andExpression
    ( { root_0 = TokenAST.tree(INODE_EXCL_OR_EXPR, "ExclusiveOrExpr",
				root_0); }
	  BXOR andExpression)*
  ;


// bitwise or non-short-circuiting and (&)  (level 7)
andExpression
  :	equalityExpression
    ( { root_0 = TokenAST.tree(INODE_AND_EXPR, "AndExpr", root_0); }
	  BAND equalityExpression)*
  ;


// equality/inequality (==/!=) (level 6)
equalityExpression
  :	relationalExpression
    ( { root_0 = TokenAST.tree(INODE_EQUAL_EXPR, "EqualityExpr", root_0); }
	  (NOT_EQUAL | EQUAL) relationalExpression)*
  ;


// boolean relational expressions (level 5)
relationalExpression
  :	shiftExpression
	(       ({ root_0 = TokenAST.tree(INODE_REL_EXPR, "RelationalExpr",
					   root_0); }
		(	LT
		|	GT
		|	LE
		|	GE
		)
		shiftExpression
	  )*
	|	LITERAL_instanceof typeSpec
	  { root_0 = TokenAST.tree(INODE_INSTANCE_EXPR, "InstanceExpr",
				    root_0); }
	)
  ;


// bit shift expressions (level 4)
shiftExpression
  :	additiveExpression
    ( { root_0 = TokenAST.tree(INODE_SHIFT_EXPR, "ShiftExpr", root_0); }
	  (SL | SR | BSR) additiveExpression)*
  ;


// binary addition/subtraction (level 3)
additiveExpression
  :	multiplicativeExpression
    ( { root_0 = TokenAST.tree(INODE_ADD_EXPR, "AddExpr", root_0); }
	  (PLUS | MINUS) multiplicativeExpression)*
  ;


// multiplication/division/modulo (level 2)
multiplicativeExpression
  :	unaryExpression
    ( { root_0 = TokenAST.tree(INODE_MULT_EXPR, "MultiplicativeExpr",
				root_0); }
	  (STAR | DIV | MOD ) unaryExpression)*
  ;

unaryExpression
  :
	(       (       INC unaryExpression
	  |	DEC unaryExpression
	  |	MINUS unaryExpression
	  |	PLUS unaryExpression
	  )       { root_0 = TokenAST.tree(INODE_UNARY_EXPR, "UnaryExpr",
					    root_0); }
	|	unaryExpressionNotPlusMinus
	)
  ;

unaryExpressionNotPlusMinus
  :	BNOT unaryExpression
  |	LNOT unaryExpression

  |	(	// If typecast is built in type, must be numeric
		// operand.  Also, no reason to backtrack if type
		// keyword like int, float...  The predicate decides as
		// two tokens of lookahead did in ANTLR 2.
		(LPAREN builtInType)=>
		LPAREN builtInTypeSpec RPAREN
		unaryExpression
		{ root_0 = TokenAST.tree(INODE_CAST_EXPR, "CastExpr", root_0); }

		// Have to backtrack to see if operator follows.  If
		// no operator follows, it's a typecast.  No semantic
		// checking needed to parse.
		// if it _looks_ like a cast, it _is_ a cast;
		// else it's a "(expr)"
	|	(LPAREN classTypeSpec RPAREN
		 unaryExpressionNotPlusMinus)=>
		LPAREN classTypeSpec RPAREN
		unaryExpressionNotPlusMinus
		{ root_0 = TokenAST.tree(INODE_CAST_EXPR, "CastExpr", root_0); }
	|	postfixExpression
	)
  ;

// qualified names, array expressions, method invocation, post inc/dec
postfixExpression
@init { boolean makeNode = false; }
  :
	(       primaryExpression // start with a primary

	  (	// qualified id (id.id.id.id...) -- build the name
		DOT ( IDENT
		| LITERAL_this
		| LITERAL_class
		| newExpression
		| LITERAL_super
		) { makeNode = true; }
		// the above line needs a semantic check to make sure
		// "class" is the _last_ qualifier.

		// allow ClassName[].class
	  |	( LBRACK RBRACK )+
		DOT LITERAL_class

		// an array indexing operation
	  |	LBRACK
		{ makeNode = true; }
		expression RBRACK

		// method invocation
		// The next line is not strictly proper; it allows
		// x(3)(4) or x[2](4) which are not valid in Java.  If
		// this grammar were used to validate a Java program a
		// semantic check would be needed, or this rule would
		// get really ugly...
	  |	LPAREN
		{ makeNode = true; }
		parameterList
		RPAREN
	  )*

	  // possibly add on a post-increment or post-decrement.
	  // allows INC/DEC on too much, but semantics can check
	  (	( INC | DEC ) { makeNode=true; } | /*nothing*/
	  )
	)
	{ if (makeNode)
	    root_0 = TokenAST.tree(INODE_POSTFIX_EXPR, "PostfixExpr", root_0);
	}
  ;

// the basic element of an expression
primaryExpression
@init { boolean makeNode = false; }
  :
    ( ident
    | newExpression
    | constant
    | LITERAL_super
    | LITERAL_this
    | LITERAL_null
    | LPAREN expression RPAREN { makeNode = true; }
    | builtInType ( LBRACK RBRACK )* DOT LITERAL_class { makeNode = true; }
    )
	{ if (makeNode)
	    root_0 = TokenAST.tree(INODE_PRIMARY_EXPR, "PrimaryExpr", root_0);
	}
  ;

newExpression
@init { boolean savingBackup = false; }
  :	LITERAL_new s=type
	(	LPAREN parameterList RPAREN
	  (       { defineClass(null, $s.ref, null, new Modifiers());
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
	{ root_0 = TokenAST.tree(INODE_NEW_EXPR, "NewExpr", root_0); }
  ;

newArrayDeclarator
  :	(
	  // CONFLICT:
	  // newExpression is a primaryExpression which can be
	  // followed by an array index reference.  This is ok,
	  // as the generated code will stay in this loop as
	  // long as it sees an LBRACK (proper behavior); the predicate
	  // says so to ANTLR 3.
	  (LBRACK)=>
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
	|	LITERAL_true
	|	LITERAL_false
	)
	{ root_0 = TokenAST.tree(INODE_CONSTANT, "Constant", root_0); }
  ;


ident returns [Token t]  // == IDENT + node
  : id=IDENT
	{ $t = $id; root_0 = TokenAST.tree(INODE_NAME, "name", root_0); }
  ;
