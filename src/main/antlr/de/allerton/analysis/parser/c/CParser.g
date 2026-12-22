/************************************************************************
 *                                                                      *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any usage without the permission of the author is prohibitted.       *
 *                                                                      *
 * Copyright 1997--2001 by James J. Hunt                                *
 * Hallesche Allee 11, D-76139 Karlsruhe, Germany                       *
 *                                                                      *
 ************************************************************************/
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/c/c.g.rca $
 * $Revision: 1.15 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:23 2009 $
 * $State: Released $
 */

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
// Each of these conflicts are noted in the grammar where they occur.
//
// This is the main class for parsing C code.
// author James J. Hunt (jjh@ira.uka.de), Guido Malpohl (malpohl@gmx.de)
//
// Since C programmers alway use the C preprocessor, several special cases
// have to be considered:
//
// 1. #include  (handle like import in Java)
// 2. #if ... #elif ... #else ... #endif
// 3. #define   (save tokens and feed back to parser later)
//
// The grammar is unfinished: it still has much of the Java grammar it came
// from, and no language uses it.

parser grammar CParser;

options
{
  tokenVocab = CLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
}

@header
{
  package de.allerton.analysis.parser.c;

  import de.allerton.analysis.parser.SourceStream;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenAdaptor;
  import de.allerton.analysis.parser.TokenParser;
  import de.allerton.analysis.parser.c.lexer.CLexer;
  import de.allerton.analysis.parser.c.symtab.Scope;
  import de.allerton.analysis.parser.c.symtab.SymbolTable;
  import java.io.InputStream;
  import java.io.IOException;
}

// Define some methods and variables to use in the generated parser.

@members
{
  Scope _scope = new Scope();
  SymbolTable _symbols;

  /**
   * This routine parses an input stream and returns the created AST.
   */
  public static TokenAST makeAST(InputStream s, SymbolTable sym)
    throws IOException, RecognitionException
  {
    CLexer lexer = new CLexer(new SourceStream(s, false));

    // Create a parser that reads from the scanner
    CParser parser = new CParser(new CommonTokenStream(lexer));
    parser.setTreeAdaptor(new TokenAdaptor(lexer.getComments()));
    parser._symbols = sym;

    // start parsing at the compilationUnit rule
    return siblings(parser.compilationUnit().getTree());
  }

  protected void enterNamedScope(TokenAST ast)
  {
    _scope = _scope.getNewNamedScope(ast);
    _symbols.defineSymbol(_scope.toString(), SymbolTable.GLOBAL_VISIBILITY);
  }

  protected void leaveScope() { _scope = _scope.getOldScope(); }

  protected void defineSymbol(TokenAST ast)
  {
    _symbols.defineSymbol(_scope.getFullName(ast),
                          SymbolTable.GLOBAL_VISIBILITY);
  }
}

// The tree of a rule is built as in ANTLR 2: an action that puts a new
// root above it, root_0 = TokenAST.tree(TYPE, "text", root_0), stands
// for #rule = #([TYPE, "text"], #rule).


// Compilation Unit: In C, this is a single file.  This is the start
//   rule for this parser
compilationUnit :
        // any number of variable and procedure definitions
        ( definition )*

        EOF
        { root_0 = TokenAST.tree(INODE_FILE, "compilationUnit", root_0); } ;

// A declaration is the creation of a reference or primitive-type variable
declaration :
        modifiers typeSpec variableDefinitions
        { root_0 = TokenAST.tree(INODE_VARIABLE, "declaration", root_0); } ;


// A list of zero or more modifiers.  We could have used (modifier)* in
//   place of a call to modifiers, but I thought it was a good idea to keep
//   this rule separate so they can easily be collected in a ArrayList if
//   someone so desires
modifiers :
        ( modifier )*
        { root_0 = TokenAST.tree(INODE_QUALIFIERS, "modifiers", root_0); } ;


// The primitive types.
builtInType
  :     LITERAL_void
  |     (LITERAL_long | LITERAL_long LITERAL_double)=>
        (LITERAL_long)? LITERAL_double
  |     ( LITERAL_signed | LITERAL_unsigned )?
        (     LITERAL_char
        |     ( LITERAL_short | LITERAL_long )? (LITERAL_int)?
        )
  |     LITERAL_float
  ;


// A type specification is a type name; only a name gets a node.
typeSpec
  :    (LITERAL_void | LITERAL_signed | LITERAL_unsigned | LITERAL_char |
        LITERAL_short | LITERAL_int | LITERAL_float | LITERAL_long |
        LITERAL_double)=> builtInType
  |    IDENT
        { root_0 = TokenAST.tree(INODE_TYPE, "typeSpec", root_0); } ;


// modifiers for C procedures and variables
modifier : LITERAL_static | LITERAL_inline | LITERAL_const | LITERAL_volatile ;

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
        { root_0 = TokenAST.tree(INODE_STATEMENT, "Definition", root_0); } ;

variableDefinitions : variableDeclarator (COMMA variableDeclarator )* ;

// Declaration of a variable.  This can be a class/instance variable,
//   or a local variable in a method
// It can also include possible initialization.
variableDeclarator :
        n=name { defineSymbol($n.tree); } (LBRACK RBRACK)* ( ASSIGN initializer )? ;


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
        n=name  { enterNamedScope($n.tree); } // the name of the method

        // parse the formal parameter declarations.
        parameterDeclarationList

        // again, the array specification is skipped...
        (LBRACK RBRACK)* ;

// A list of formal parameters
parameterDeclarationList :
        LPAREN (parameterDeclaration ( COMMA parameterDeclaration )*)? RPAREN
        { root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS,
                                  "parameterDeclarationList", root_0); } ;


// A formal parameter.
parameterDeclaration :
        (LITERAL_final)? typeSpec n=IDENT
        { defineSymbol((TokenAST)$n); }
        (LBRACK RBRACK)*
        { root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS, "parameterDeclaration",
                                  root_0); } ;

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
        { root_0 = TokenAST.tree(INODE_STATEMENT, "compoundStatement", root_0); } ;

// Here are all the wonderful C statements...  Only the empty statement
// gets a node of its own.
statement :
        // A list of statements in curly braces -- start a new scope!
        compoundStatement |

        // If it _looks_ like a decl, it's a decl...
        (declaration)=> declaration SEMI |

        // Attach a label to the front of a statement; the predicate decides as
        // two tokens of lookahead did in ANTLR 2.
        (IDENT COLON)=> name COLON statement |

        // An expression statement.  This could be a method call, assignment
        //   statement, or any other expression evaluated for side-effects.
        expression SEMI |

        // If-else statement
        LITERAL_if LPAREN expression RPAREN statement
        (
          // CONFLICT: the old "dangling-else" problem...
          //           ANTLR generates proper code matching
          //          as soon as possible.
          options {
                greedy = true;
          }
        :
          LITERAL_else statement
        )? |

        // For statement
        LITERAL_for LPAREN
        (forInit)?        SEMI  // initializer
        (expression)?     SEMI  // condition test
        (expressionList)?               // updater
        RPAREN statement |              // statement to loop over

        // While statement
        LITERAL_while LPAREN expression RPAREN statement |

        // do-while statement
        LITERAL_do statement
        LITERAL_while LPAREN expression RPAREN SEMI |

        // get out of a loop (or switch)
        LITERAL_break (IDENT)? SEMI |

        // do next iteration of a loop
        LITERAL_continue (IDENT)? SEMI |

        // Return an expression
        LITERAL_return (expression)? SEMI |

        // switch/case statement
        // CONFLICT: to which case group do the statements bind?
        //           ANTLR generates proper code: it groups the
        //           many "case"/"default" labels together then
        //           follows them with the statements
        LITERAL_switch LPAREN expression RPAREN
        LCURLY
        ( (options { greedy = true; }:
                (LITERAL_case expression | LITERAL_default) COLON
          )+   (statement)*
        )* RCURLY |

        // exception try-catch block
        tryBlock |

        // throw an exception
        LITERAL_throw expression SEMI |

        // synchronize a statement
        LITERAL_synchronized LPAREN expression RPAREN statement |

        // empty statement
        SEMI
        { root_0 = TokenAST.tree(INODE_STATEMENT, "statement", root_0); } ;


// The initializer for a for loop
forInit :
        // if it looks like a declaration, it is
        (declaration)=> declaration |
        // otherwise it could be an expression list...
        expressionList ;


// an exception handler try/catch block
tryBlock :
        LITERAL_try compoundStatement (handler)*
        ( LITERAL_finally  compoundStatement )? ;


// an exception handler
handler :
        LITERAL_catch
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
        ( ( ASSIGN              |
                PLUS_ASSIGN     |
                MINUS_ASSIGN    |
                STAR_ASSIGN     |
                DIV_ASSIGN              |
                MOD_ASSIGN              |
                SR_ASSIGN               |
                BSR_ASSIGN              |
                SL_ASSIGN               |
                BAND_ASSIGN     |
                BXOR_ASSIGN     |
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
        LPAREN typeSpec RPAREN castExpression

        // otherwise it's a unary expression
  |     INC castExpression
  |     DEC castExpression
  |     MINUS castExpression
  |     BNOT castExpression
  |     LNOT castExpression
  |     postfixExpression
        ( LITERAL_instanceof typeSpec )?
        // instanceof should not allow just primitives (x instanceof int)
        // need a semantic check if we're compiling...
  ;

// qualified names, array expressions, method invocation, post inc/dec
postfixExpression :
        primaryExpression // start with a primary
        ( // qualified id (id.id.id.id...) -- buid the name
          DOT ( name | LITERAL_this | LITERAL_class )   |
          // the above line needs a semantic check to make sure "class"
          //   is the _last_ qualifier.

          // an array indexing operation
          LBRACK expression RBRACK                                              |

          // method invocation
          // The next line is not strictly proper; it allows x(3)(4) or
          //   x[2](4) which are not valid in C.  If this grammar were used
          //   to validate a C program a semantic check would be needed, or
          //   this rule would get really ugly...
          LPAREN ( expressionList | /*nothing*/ ) RPAREN )*

        // possibly add on a post-increment or post-decrement
        ( INC | DEC | /* nothing */ ) ;


// the basic element of an expression
primaryExpression :
        IDENT                           |
        newExpression                   |
        ( builtInType DOT LITERAL_class |
          constant              |
          LITERAL_null )                |
        LPAREN expression RPAREN ;


// object instantiation.
newExpression :
        LITERAL_new typeSpec
        ( LPAREN ( expressionList | /*nothing*/ ) RPAREN |
          (     // CONFLICT:
                // newExpression is a primaryExpression which can be
                // followed by an array index reference.  This is ok,
                // as the generated code will stay in this loop as
                // long as it sees an LBRACK (proper behavior); the
                // predicate says so to ANTLR 3.
                (LBRACK)=>
                LBRACK
                (expression)?
                RBRACK
          )+
          (arrayInitializer)?
        ) ;


constant : NUM_INT | CHAR_LITERAL | STRING_LITERAL | NUM_FLOAT ;

name : IDENT { root_0 = TokenAST.tree(INODE_NAME, "name", root_0); } ;
