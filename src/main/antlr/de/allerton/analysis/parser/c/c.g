header
{
  /************************************************************************
   *									                                  *
   * This file is part of James J. Hunt's Doctoral Thesis.		          *
   *									                                  *
   * Any usage without the permission of the author is prohibitted.	      *
   *									                                  *
   * Copyright 1997--2001 by James J. Hunt				                  *
   * Hallesche Allee 11, D-76139 Karlsruhe, Germany			              *
   *									                                  *
   ************************************************************************/
  
  /*
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/c/c.g.rca $
   * $Revision: 1.15 $
   * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
   * $Author: jjh $
   * $Date: Sun Oct  4 00:04:23 2009 $
   * $State: Released $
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
}

// Ansi C Parser Grammar
//
// A note about conflicts.  There are four points in this grammar where
//   two tokens of lookahead cannot predict which alternative to select.  These
//   points are:
//   1) standard "else" ambiguity
//   2) index reference after array creation:
//        new int[1][2][3]  // is the "3" an index or dim spec?
//   3) {1,2,3,}    // does the last comma start a new init or is it garbage?
//   4) ((caseLabel|"default")+ (statement)* )*
//      nasty conflict, but proper code is generated
//
// Each of these conflicts are noted in the grammar where they occur, and these
//   are no worry as long as these are the only conflicts reported by ANTLR

// tell ANTLR that we want to generate Java source code

options {
  language="Java";
}

// Import the necessary classes
{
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
}

//-----------------------------------------------------------------------------
// Define a Parser, calling it CParser
//-----------------------------------------------------------------------------
class CParser extends Parser;
options
{
  importVocab = Common;
  exportVocab = C;
  k = 2;			  // two token lookahead
  codeGenMakeSwitchThreshold = 2; // Some optimizations
  codeGenBitsetTestThreshold = 3;
  buildAST = true;
  ASTLabelType = "TokenAST";
}

// Define some methods and variables to use in the generated parser.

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
    parser.setASTFactory(new de.allerton.analysis.parser.TokenASTFactory(parser));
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
}


// Compilation Unit: In C, this is a single file.  This is the start
//   rule for this parser
compilationUnit	:
	// any number of variable and procedure definitions
	( definition )*

	EOF 
	{
	  #compilationUnit = #([INODE_FILE, "compilationUnit"], compilationUnit);
	  antlr.ASTVisitor visitor = new antlr.DumpASTVisitor();
	  visitor.visit(#compilationUnit);
	} ;

// A declaration is the creation of a reference or primitive-type variable
declaration :
	modifiers typeSpec variableDefinitions
	{ #declaration = #([INODE_VARIABLE, "declaration"], declaration); } ;


// A list of zero or more modifiers.  We could have used (modifier)* in
//   place of a call to modifiers, but I thought it was a good idea to keep
//   this rule separate so they can easily be collected in a Vector if
//   someone so desires
modifiers :
	( modifier )*
	{ #modifiers = #([INODE_QUALIFIERS, "modifiers"], modifiers); } ;


// The primitive types.
builtInType
  :     "void"
  |     ("long" | "long" "double")=> ("long")? "double"
  |     ( "signed" | "unsigned" )?
	(     "char"
	|     ( "short" | "long" )? ("int")?
	)
  |     "float"
  ;


// A type specification is a type name
typeSpec
  :    ("void" | "signed" | "unsigned" | "char" | "short" | "int" |
	  "float" | "long" | "double")=> builtInType
  |    IDENT 
	{ #typeSpec = #([INODE_TYPE, "typeSpec"], typeSpec); } ;


// modifiers for C procedures and variables
modifier : "static" | "inline" | "const" | "volatile" ;

// Now the various things that can be defined inside a class or interface...
// Note that not all of these are really valid in an interface (constructors,
//   for example), and if this grammar were used for a compiler there would
//   need to be some semantic checks to make sure we're doing the right
//   thing...
definition :
	// procedure or variable declaration
	modifiers (// method or variable declaration(s)
	  typeSpec
	  ( procedureHead ( compoundStatement | SEMI ) |
		variableDefinitions SEMI ) { leaveScope(); } )
	{ #definition = #([INODE_STATEMENT, "Definition"], definition); } ;

variableDefinitions : variableDeclarator (COMMA variableDeclarator )* ;

// Declaration of a variable.  This can be a class/instance variable,
//   or a local variable in a method
// It can also include possible initialization.
variableDeclarator :
	name:name { defineSymbol(#name); } (LBRACK RBRACK)* ( ASSIGN initializer )? ;


// This is an initializer used to set up an array.
// CONFLICT: does a COMMA after an initializer start a new
//           (...)* or start the (...)?
//           ANTLR generates proper code due to LA(2)
arrayInitializer :
	LCURLY ( initializer ( COMMA (initializer)? )* )? RCURLY ;


// The two "things" that can initialize an array element are an expression
//   and another (nested) array initializer.
initializer : expression | arrayInitializer ;


// This is the header of a method.  It includes the name and parameters
//   for the method.
//   This also watches for a list of exception classes in a "throws" clause.
procedureHead :
	name:name  { enterNamedScope(#name); } // the name of the method

	// parse the formal parameter declarations.
	parameterDeclarationList

	// again, the array specification is skipped...
	(LBRACK RBRACK)* ;

// A list of formal parameters
parameterDeclarationList :
	LPAREN (parameterDeclaration ( COMMA parameterDeclaration )*)? RPAREN
	{
	  #parameterDeclarationList =
      #([INODE_DEFINE_ARGUMENTS, "parameterDeclarationList"],
		parameterDeclarationList);
	} ;


// A formal parameter.
parameterDeclaration :
	("final")? typeSpec name:IDENT
	{ defineSymbol(#name); }
	(LBRACK RBRACK)*
	{
	  #parameterDeclaration = #([INODE_DEFINE_ARGUMENTS, "parameterDeclaration"],
		parameterDeclaration);
	} ;

// Compound statement.  This is used in many contexts:
//   Inside a class definition prefixed with "static":
//      it is a class initializer
//   Inside a class definition without "static":
//      it is an instance initializer
//   As the body of a method
//   As a completely indepdent braced block of code inside a method
//      it starts a new scope for variable definitions

// include the (possibly-empty) list of statements
compoundStatement :
	LCURLY (statement)* RCURLY
	{
	  #compoundStatement = #([INODE_STATEMENT, "compoundStatement"],
		compoundStatement);
	} ;

// Here are all the wonderful C statements...
statement :
	// A list of statements in curly braces -- start a new scope!
	compoundStatement |

	// If it _looks_ like a decl, it's a decl...
	(declaration)=> declaration SEMI |

	// Attach a label to the front of a statement
	name COLON statement |

	// An expression statement.  This could be a method call, assignment
	//   statement, or any other expression evaluated for side-effects.
	expression SEMI |

	// If-else statement
	// CONFLICT: the old "dangling-else" problem...
	//           ANTLR generates proper code by just making the "else"
	//           optional!
	"if" LPAREN expression RPAREN statement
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

	// the "else" part above is ambiguous.  The intent
	// is to keep it as close to the corresponding "if"
	// as possible.  The generated code will do this,
	// so we can live with the ambiguity.  We could do
	//		(	("else")=> "else" statement 
	//		|	// no else clause
	//		)
	// instead, but that's less efficient...

	// For statement
	"for" LPAREN
    (forInit)?        SEMI	// initializer
    (expression)?     SEMI	// condition test
    (expressionList)?		// updater
	RPAREN statement |		// statement to loop over

	// While statement
	"while" LPAREN expression RPAREN statement |

	// do-while statement
	"do" statement
	"while" LPAREN expression RPAREN SEMI |

	// get out of a loop (or switch)
	"break" (IDENT)? SEMI |

	// do next iteration of a loop
	"continue" (IDENT)? SEMI |

	// Return an expression
	"return" (expression)? SEMI |

	// switch/case statement
	// CONFLICT: to which "cases" does the statement bind?
	//           ANTLR generates proper code as it groups as
	//           many "case"/"default" labels together then
	//           follows them with the statements
	"switch" LPAREN expression RPAREN
	LCURLY 
	// CONFLICT: to which case group do the statements bind?
	//           ANTLR generates proper code: it groups the
	//           many "case"/"default" labels together then
	//           follows them with the statements
	( (options { warnWhenFollowAmbig = false; }: 
		("case" expression | "default") COLON
	  )+   (statement)*
	  // ambiguous but proper code will be generated...
	)* RCURLY |

	// exception try-catch block
	tryBlock |

	// throw an exception
	"throw" expression SEMI |

	// synchronize a statement
	"synchronized" LPAREN expression RPAREN statement                     |

	// empty statement
	SEMI
	{ #statement = #([INODE_STATEMENT, "statement"], statement); } ;


// The initializer for a for loop
forInit :
	// if it looks like a declaration, it is
	(declaration)=> declaration |
	// otherwise it could be an expression list...
	expressionList ;


// an exception handler try/catch block
tryBlock :
	"try" compoundStatement (handler)*
	( "finally"  compoundStatement )? ;


// an exception handler
handler :
	"catch"
	LPAREN parameterDeclaration RPAREN compoundStatement ;


// expressions -- the FUN stuff!
// Note that most of these expressions follow the pattern
//   thisLevelExpression :
//       nextHigherPrecedenceExpression
//           (OPERATOR nextHigherPrecedenceExpression)*
// which is a standard recursive definition for a parsing an expression.
// The operators in c have the following precedences:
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
//            ( 1)  ++ -- +(unary) -(unary)  ~  !  (typeSpec)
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
expression : assignmentExpression ;

// This is a list of expressions.
expressionList : expression (COMMA expression)* ;


// assignment expression (level 13)
assignmentExpression :
	conditionalExpression
	( ( ASSIGN		|
		PLUS_ASSIGN	|
		MINUS_ASSIGN	|
		STAR_ASSIGN	|
		DIV_ASSIGN		|
		MOD_ASSIGN		|
		SR_ASSIGN		|
		BSR_ASSIGN		|
		SL_ASSIGN		|
		BAND_ASSIGN	|
		BXOR_ASSIGN	|
		BOR_ASSIGN )
	  assignmentExpression )? ;


// conditional test (level 12)
conditionalExpression :
	logicalOrExpression
	( QUESTION
	  conditionalExpression COLON conditionalExpression )? ;


// logical or (||)  (level 11)
logicalOrExpression :
	logicalAndExpression
	(LOR logicalAndExpression)* ;

// logical and (&&)  (level 10)
logicalAndExpression :
	inclusiveOrExpression
	(LAND inclusiveOrExpression)* ;

// bitwise or non-short-circuiting or (|)  (level 9)
inclusiveOrExpression :
	exclusiveOrExpression
	(BOR exclusiveOrExpression)* ;

// exclusive or (^)  (level 8)
exclusiveOrExpression :
	andExpression
	(BXOR andExpression)* ;

// bitwise or non-short-circuiting and (&)  (level 7)
andExpression :
	equalityExpression
	(BAND equalityExpression)* ;

// equality/inequality (==/!=) (level 6)
equalityExpression :
	relationalExpression
	((NOT_EQUAL | EQUAL) relationalExpression)* ;

// boolean relational expressions (level 5)
relationalExpression : 
	shiftExpression
	( ( LT | GT | LE | GE ) shiftExpression )* ;

// bit shift expressions (level 4)
shiftExpression :
	additiveExpression
	((SL | SR | BSR) additiveExpression)* ;

// binary addition/subtraction (level 3)
additiveExpression :
	multiplicativeExpression
	((PLUS | MINUS) multiplicativeExpression)* ;

// multiplication/division/modulo (level 2)
multiplicativeExpression :
	castExpression
	((STAR | DIV | MOD ) castExpression)* ;


// cast/unary (level 1)
castExpression :
	// if it _looks_ like a cast, it _is_ a cast
	( LPAREN typeSpec RPAREN castExpression )=>
    LPAREN typeSpec RPAREN c:castExpression

	// otherwise it's a unary expression
  |	INC castExpression
  |	DEC castExpression
  |	MINUS castExpression
  |	BNOT castExpression
  |	LNOT castExpression
  |	postfixExpression
	( "instanceof" typeSpec )?
	// instanceof should not allow just primitives (x instanceof int)
	// need a semantic check if we're compiling...
  ;

// qualified names, array expressions, method invocation, post inc/dec
postfixExpression :
	primaryExpression // start with a primary
	( // qualified id (id.id.id.id...) -- buid the name
	  DOT ( name | "this" | "class" )	|
	  // the above line needs a semantic check to make sure "class"
	  //   is the _last_ qualifier.

	  // an array indexing operation
	  LBRACK expression RBRACK						|

	  // method invocation
	  // The next line is not strictly proper; it allows x(3)(4) or
	  //   x[2](4) which are not valid in C.  If this grammar were used
	  //   to validate a C program a semantic check would be needed, or
	  //   this rule would get really ugly...
	  LPAREN ( expressionList | /*nothing*/ ) RPAREN )*

	// possibly add on a post-increment or post-decrement
	( INC | DEC | /* nothing */ ) ;

// qualified names, array expressions, method invocation, post inc/dec
// postfixExpression :
//  primaryExpression // start with a primary
//  ( // qualified id (id.id.id.id...) -- buid the name
//   DOT ( "this"  | "class" ) (( startComment )=> commentList | )

// the above line needs a semantic check to make sure "class" is the
// _last_ qualifier.

// an array indexing operation
//   |	lbrack expression rbrack

// method invocation
// The next line is not strictly proper; it allows x(3)(4) or
//   x[2](4) which are not valid in C.  If this grammar were used
//   to validate a C program a semantic check would be needed, or
//   this rule would get really ugly...
//   |	lparen ( expressionList | /*nothing*/ ) rparen )*

// possibly add on a post-increment or post-decrement
//   ( INC | DEC | /* nothing */) (( startComment )=> commentList | ) ;


// the basic element of an expression
primaryExpression :
	IDENT				|
	newExpression			|
	( builtInType DOT "class" 	|
	  constant 		|
	  "null" )				|
	LPAREN expression RPAREN ;


// object instantiation.
newExpression :
	"new" typeSpec
	( LPAREN ( expressionList | /*nothing*/ ) RPAREN |
	  (    // CONFLICT:
		// newExpression is a primaryExpression which can be
		// followed by an array index reference.  This is ok,
		// as the generated code will stay in this loop as
		// long as it sees an LBRACK (proper behavior)
		options { warnWhenFollowAmbig = false; } :
		LBRACK
		(expression)?
		RBRACK
	  )+
	  (arrayInitializer)?
	) ;


constant : NUM_INT | CHAR_LITERAL | STRING_LITERAL | NUM_FLOAT ;

name : IDENT { #name = #([INODE_NAME, "name"], name); } ;

//----------------------------------------------------------------------------
// The C scanner
//----------------------------------------------------------------------------
class CLexer extends Lexer;

options
{
  //longestPossible = true;  // gobble characters to find the longest match
  testLiterals = false;    // don't automatically test for literals
  k = 4;                   // four characters of lookahead
  charVocabulary = '\3'..'\377' ;
}

{
  private CParser parser;
  public void setParser(CParser parser) { this.parser = parser; }
  public CParser getParser() { return parser; }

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
LPAREN		:	'('	;
RPAREN		:	')'	;
LBRACK		:	'['	;
RBRACK		:	']'	;
LCURLY		:	'{'	;
RCURLY		:	'}'	;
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
SEMI		:	';'	;


// Whitespace -- ignored
WS : (		' '
		|	'\t' { ((InputState)inputState).column += 7; }
		|  '\f'
		// handle newlines
		| ( "\r\n"  // Evil DOS
		{ ((InputState)inputState).position--; }
		| '\r'    // Macintosh
		| '\n'    // Unix (the right way)
		) { newline(); }
	) { _ttype = Token.SKIP; }
  ;

// Single-line comments
SL_COMMENT_BEGIN : "//"
	{
	  PushbackLexer lexer = new PushbackLexer(new CommentLexer(getInputState()));
	  _token = makeToken(_ttype);
	  _token.setText(new String(text.getBuffer(), _begin, text.length() - _begin));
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
ML_COMMENT_BEGIN : "/*"
	{
	  PushbackLexer lexer = new PushbackLexer(new CommentLexer(getInputState()));
	  _token = makeToken(_ttype);
	  _token.setText(new String(text.getBuffer(), _begin, text.length() - _begin));
	  lexer.pushback((TokenAST)_token);
	  _token = null;
	  _ttype = Token.SKIP;
	  CommentParser parser = new CommentParser(lexer);
	  parser.setup();
	  parser.mlComment();
	  ((TokenASTFactory)getParser().getASTFactory()).insert(parser.getAST());
	}
  ;

// character literals
CHAR_LITERAL :	'\'' ( ESC | ~'\'' ) '\'' ;

// string literals
STRING_LITERAL : '"' (ESC|~'"')* '"' ;


// escape sequence -- note that this is protected; it can only be called
//   from another lexer rule -- it will not ever directly return a token to
//   the parser
protected
ESC :
	'\\' ( 'n'	|
	  'r'	|
	  't'	|
	  'b'	|
	  'f'	|
	  '"'	|
	  '\''	|
	  '\\'	|
	  ('u')+ HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT	|
	  ('0'..'3') ( ('0'..'9')=>('0'..'9') (('0'..'9')=>'0'..'9')? )?	|
	  ('4'..'7') (('0'..'9')=>('0'..'9'))?	) ;


// hexadecimal digit (again, note it's protected!)
protected
HEX_DIGIT : ('0'..'9'|'A'..'F'|'a'..'f') ;


// a dummy rule to force vocabulary to be all characters (except special
//   ones that ANTLR uses internally (0 to 2)
// protected
// VOCAB : '\3'..'\377' ;

// ANY_IDENT options { testLiterals = true; } { _ttype = IDENT; } :
//  ('a'..'z'|'A'..'Z'|'_'|'$') ('a'..'z'|'A'..'Z'|'_'|'0'..'9'|'$')*
//  ('.' { _ttype = LONG_IDENT; }
//    ( ('a'..'z'|'A'..'Z'|'_'|'$') ('a'..'z'|'A'..'Z'|'_'|'0'..'9'|'$')* |
//      '*'  { _ttype = STAR_IDENT; } ) )* ;

// an identifier.  Note that testLiterals is set to true!  This means
// that after we match the rule, we look in the literals table to see
// if it's a literal or really an identifer

IDENT options {testLiterals=true;} :
	('a'..'z'|'A'..'Z'|'_'|'$') ('a'..'z'|'A'..'Z'|'_'|'0'..'9'|'$')* ;

// a numeric literal
NUM_INT
  :  '.' {_ttype = DOT;}
	(('0'..'9')+ (EXPONENT)? (FLOAT_SUFFIX)? { _ttype = NUM_FLOAT; })?
  |  (  '0' // special case for just '0'
	  (  ('x'|'X') (HEX_DIGIT)+       //hex
	  |  ('0'..'8')+                  // octal
	  |  FLOAT_EXTEND
	  )
	|  ('1'..'9') ('0'..'9')* FLOAT_EXTEND    // non-zero decimal
	)
	('l'|'L')?
  ;


protected FLOAT_EXTEND :
	(    (  '.' ('0'..'9')* (EXPONENT)? (FLOAT_SUFFIX)?
	  |  EXPONENT (FLOAT_SUFFIX)?
	  |  FLOAT_SUFFIX
	  )                      { _ttype = NUM_FLOAT; }
	)?
  ;

// a couple protected methods to assist in matching floating point numbers
protected
EXPONENT : ('e'|'E') ('+'|'-')? ('0'..'9')+ ;

protected
FLOAT_SUFFIX : ('f'|'F'|'d'|'D') ;
