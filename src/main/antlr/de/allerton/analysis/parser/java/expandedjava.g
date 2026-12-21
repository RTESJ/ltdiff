header
{
/************************************************************************
 *									*
 * This file is part of James J. Hunt's Doctoral Thesis.		*
 *									*
 * Any usage without the permission of the authors is prohibitted.	*
 *									*
 * Copyright 1997 by James J. Hunt					*
 * Hallesche Allee 11, D-76139 Karlsruhe, Germany			*
 *									*
 ************************************************************************/

/*
 * $Source: /home/i41s28/rce/archive/src/java/durasoft/analysis/parser/java/java.g.rca $
 * $Revision: 1.23 $
 * $Aliases:  $
 * $Author: malpohl $
 * $Date: Fri Aug  6 17:10:40 1999 $
 * $State: Experimental $
 */

package de.allerton.analysis.parser.java;

// Include classes used by all parsers and lexers in this file.

import de.allerton.analysis.parser.SlaveTokenizer;
import de.allerton.analysis.parser.ChameleonTokenizer;
import de.allerton.analysis.parser.PlaceKeeper;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.File;
}

options { language="Java"; }

{
import antlr.CharBuffer;
import antlr.collections.AST;
import antlr.ParserException;
import de.allerton.analysis.parser.DifferenceParser;
import de.allerton.analysis.parser.DumpASTVisitor;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.VersionSet;

import de.allerton.analysis.parser.java.symtab.*;
import java.util.Vector;
import java.util.Stack;

/**
 * This is the main class for parsing Java code.
 * @author James J. Hunt (jjh@ira.uka.de)
 */
}

class JavaParser extends Parser;

options {
	k=2;
	exportVocab = Java;
	codeGenMakeSwitchThreshold=2;
	codeGenBitsetTestThreshold=3;
	defaultErrorHandler=true;
	buildAST=true;
	classHeaderSuffix="DifferenceParser, Constants";
	ASTLabelType="TokenAST";
}

{
  // This is used in the compoundStatement rule...
  final static int NEW_SCOPE = 1;
  final static int CLASS_INIT = 2;
  final static int INST_INIT = 3;
  final static int METHOD_BLOCK = 4;

  private SymbolTable _symbolTable;
  private boolean _savingExpression = false;

  public SymbolTable getSymbolTable() { return _symbolTable; }

  public void setSymbolTable(SymbolTable value) { _symbolTable = value; }

  public JavaParser(InputStream in)
  {
    this(new CharBuffer(new InputStreamReader(in)), new PlaceKeeper());
  }

  protected JavaParser(CharBuffer buffer, PlaceKeeper position)
  {
    this(new ChameleonTokenizer(new JavaLexer(buffer,position),
				new CommentLexer(buffer,position),
				new LineCommentLexer(buffer,position)));
  }

  /**
   * This routine parses an input stream and returns the created AST.
   */
  public TokenAST makeAST() throws ParserException, IOException
  {
    setASTFactory(new de.allerton.analysis.parser.TokenASTFactory());
    //setASTNodeType("de.allerton.analysis.parser.TokenAST");
    compilationUnit();
    //System.err.println(_symbols);
    return (TokenAST)getAST();
  }

  /**
   * The main routine is just for testing.
   */
  public static void main(String[] args) throws Exception
    {
      try
	{
	  System.err.println("Building VersionSet:");
	  VersionSet versionSet = new VersionSet();
	  for (int i=0; i<args.length; i+=2) {
	      File source = new File(args[i]);
	      File summary = new File(args[i+1]);
	      System.err.println("  "+source+", "+summary);
	      versionSet.addEntry(source, source, summary);
	  }

	  System.err.println("File: "+args[0]);
	  SymbolTable s1,s2;
	  InputStream in = new FileInputStream(args[0]);
	  JavaParser parser = new JavaParser(in);
	  s1=parser._symbolTable = new SymbolTable(null, new File(args[0]),
						   versionSet);
	  AST ast = parser.makeAST();
	  parser._symbolTable.resolve();

	  /*in = new FileInputStream(args[1]);
	  parser = new JavaParser(in);
	  s2=parser._symbolTable = new SymbolTable(s1);
	  parser._symbolTable.setFile(new File(args[1]));
	  ast = parser.makeAST();
	  parser._symbolTable.resolve();

	  s2.compareSiblings();*/

	  de.allerton.analysis.parser.java.symtab.DumpASTVisitor visitor =
	      new de.allerton.analysis.parser.java.symtab.
		  DumpASTVisitor(System.err);
	  visitor.visit(ast);
	}
      catch(Exception e)
        {
	  System.err.println("exception: " + e);
	  throw e;   // so we can get stack trace
        }      
    }

  ///////////////////////////
  // SymbolTable Gateways: //
  ///////////////////////////

  public void definePackage(Reference ref) {
      _symbolTable.definePackage(ref);
      //System.err.println("Package: "+ref.getText());
  }

  public void addImport(Reference ref) {
      _symbolTable.addImport(ref);
      //System.err.println("Import: "+ref.getText());
  }

  public void defineClass(Token name, Reference superClass,
			  Vector interfacesV, Modifiers mods) {
      Object[] interfaces=null;
      if (interfacesV!=null) {
	  interfaces = new Object[interfacesV.size()];
	  interfacesV.copyInto(interfaces);
      }
      _symbolTable.defineClass(name,superClass,interfaces,mods);
      //System.err.println("CLASS: "+name.getText()+
      //			 (superClass!=null?", sup: "+superClass:"")+
      //		 (interfaces!=null?", int: "+interfaces:""));
  }

  public void defineInterface(Token name, Vector extV, Modifiers mods) {
      Object[] ext=null;
      if (extV!=null) {
	  ext = new Object[extV.size()];
	  extV.copyInto(ext);
      }
      _symbolTable.defineInterface(name,ext,mods);
      //System.err.println("Interface: "+name.getText());
  }

  public void defineMethod(Token name, Reference type,
			   Vector paramV, Vector exceptV, Modifiers mods) {
      Object[] param=null;
      if (paramV!=null) {
	  param = new Object[paramV.size()];
	  paramV.copyInto(param);
      }
      Object[] except=null;
      if (exceptV!=null) {
	  except = new Object[exceptV.size()];
	  exceptV.copyInto(except);
      }
      _symbolTable.defineMethod(name, type, param, except,mods);
      //System.err.println("Method: "+name.getText()+"(type:"+
      //		 (type==null?"null":type.toString())+
      //		 ",param:"+param+",except:"+except+")");
  }

  public void defineBlock(Token tok) {
      _symbolTable.defineBlock(tok);
      //System.err.println("Block");
  }
  public void defineVariable(Token name, Reference type, Modifiers mods) {
      _symbolTable.defineVariable(name,type,mods);
      //System.err.println("Variable: "+name.getText()+" type: "+
      //		 type.getText());
  }
  public Definition defineParameter(Token name, Reference type) {
      return _symbolTable.defineParameter(name,type);
  }
  public void defineLabel(Token tok) {
      _symbolTable.defineLabel(tok);
      //System.err.println("Label: "+tok.getText());
  }
  public void defineCatch(Token cat, Definition param) {
      _symbolTable.defineCatch(cat,param);
      //System.err.println("Catch: param:"+param);
  }

  public void reference(TokenAST ref) {
      _symbolTable.reference(ref);
      //System.err.println("Reference: "+ref.getText());
  }
  public void labelReference(Token tok) {
      Reference ref = new Reference(tok);
      ref.setLabel();
      _symbolTable.reference(ref);
      //System.err.println("Reference: "+ref.getText());
  }

  public void popScope() {
      _symbolTable.popScope();
      //System.err.println("POP");
  }

  public void saveBlock(TokenAST block) {
      _symbolTable.saveBlock(block);
  }
  
  ///////////////////////////
}
compilationUnit :( comment )*

  // starts with an optional package definition
  ( packageDefinition )?

  // Next we have a series of zero or more import statements
  ( importDefinition )*

  // Wrapping things up with any number of class or interface definitions
  ( objectDefinition )*

  EOF 
  {
    #compilationUnit = #([INODE_FILE, "compilationUnit"], compilationUnit);
    // antlr.ASTVisitor visitor = new antlr.DumpASTVisitor();
    // visitor.visit(#compilationUnit);
    // System.err.println($FIRST(compilationUnit));
    // System.err.println($FOLLOW(compilationUnit));
  };

packageDefinition { Reference ref=null;}
:"package" ( comment )* ref=identifier semi
  {
    definePackage(ref);
    #packageDefinition = #([INODE_MODULE, "packageDefinition"],
			   packageDefinition);
  } ;

importDefinition { Token tok=null; Reference ref=null; }
:"import" ( comment )* ref=identifier
    ( DOT st:STAR { ref.addScope(new Reference(st)); } )? semi
  { addImport(ref);
    #importDefinition = #([INODE_IMPORT, "importDefinition"],
			  importDefinition); }
  ;

objectDefinition { Modifiers mods; }
:mods=modifiers ( classDefinition[mods] | interfaceDefinition[mods] )
  {
    #objectDefinition = #([INODE_CLASS, "objectDefinition"], objectDefinition);
    
  } ;

declaration { Reference type; }
:( "final" )? type=typeSpec localDeclarator[type]
      (comma localDeclarator[type] )*
  { #declaration = #([INODE_VARIABLE, "declaration"], declaration); } ;

localDeclarator[Reference type] { Token name=null; int dim=0; }
:{ dim = type.getDimension(); }
  name=name (lbrack rbrack {type.increaseDim();})*
                                 { defineVariable(name,type,null);
				   type.setDimension(dim); }
( ASSIGN initializer )? ;

modifiers returns [Modifiers mods]{ mods = new Modifiers(); }
:( modifier[mods] ( comment )* )*
  { #modifiers = #([INODE_QUALIFIERS, "modifiers"], modifiers); } ;

typeSpec returns [Reference type]{ type=null; }
:type=type (lbrack rbrack { type.increaseDim(); } )*
  { #typeSpec = #([INODE_TYPE, "typeSpec"], typeSpec); }
;

type returns [Reference type]{ type=null; }
:type=identifier |
    type=builtInType ;

builtInType returns [Reference ref]{ ref=null; }
:v:"void"          { ref = new Reference(v); }
    | bo:"boolean"    { ref = new Reference(bo); }
    | by:"byte"       { ref = new Reference(by); }
    | c:"char"        { ref = new Reference(c); }
    | s:"short"       { ref = new Reference(s); }
    | i:"int"         { ref = new Reference(i); }
    | l:"long"        { ref = new Reference(l); }
    | f:"float"       { ref = new Reference(f); }
    | d:"double"      { ref = new Reference(d); }
;

identifier returns [Reference ident]{ ident=null; }
:id1:IDENT         { ident = new Reference(id1); }
  ( DOT id2:IDENT     { ident.addScope(new Reference(id2)); }    )*
  { #identifier = #([INODE_NAME, "identifier"], #identifier); }
;

modifier[Modifiers mods] :generalModifier[mods] | classMethodModifier | methodModifier |
  variableModifier | methodVariableModifiers[mods] ;

generalModifier[Modifiers mods] :"final" | visibilityModifier[mods] ;

classMethodModifier :"abstract" ;

methodModifier :"native" ;

methodVariableModifiers[Modifiers mods] :"static" { mods.setModifier(MOD_STATIC); } |
    "synchronized";

variableModifier :"transient" | "volatile" ;

visibilityModifier[Modifiers mods] :"private"   { mods.setModifier(MOD_PRIVATE); }    |
  "public"    { mods.setModifier(MOD_PUBLIC); }     |
  "protected" { mods.setModifier(MOD_PROTECTED); }
;

classDefinition[Modifiers mods] { Reference superClass=null; Vector interfaces=null; 
  Token name=null; }
:// aha! a class!
    "class" ( comment )* name=ident

  // it _might_ have a superclass..
  ( "extends" ( comment )* 
    superClass=identifier 
    )?

  // it might implement some interfaces...
  ( interfaces=implementsClause )?

  { defineClass(name,superClass,interfaces,mods); }
  // now parse the body of the class
  classBlock ( semi )?
  {
    popScope();
    #classDefinition = #([INODE_BLOCK, "classDefinition"], classDefinition);
    saveBlock(#classDefinition);
  } ;

interfaceDefinition[Modifiers mods] { Vector ext=null; Token id;}
:"interface" ( comment )* id=ident
			
  // it might extend some other interfaces
  ( ext=interfaceExtends )?
  { defineInterface(id,ext,mods); }
  
  // now parse the body of the interface (looks like a class...)
  classBlock
  {
    popScope();
    #interfaceDefinition =
      #([INODE_BLOCK, "interfaceDefinition"], interfaceDefinition);
  } ;

classBlock :lcurly ( field | semi )* rcurly  
  { #classBlock = #([INODE_BLOCK, "classBlock"], classBlock); } ;

interfaceExtends returns [Vector ext]{ ext = null; Reference id; }
:"extends" ( comment )*
  { ext = new Vector(); }
  id=identifier                 { ext.addElement(id); }
  ( comma id=identifier         { ext.addElement(id); }
    )*
  {
    #interfaceExtends = #([INODE_INHERIT, "interfaceExtends"],
			  interfaceExtends);
  } ;

implementsClause returns [ Vector interfaces ]{ interfaces=null; Reference id; }
:"implements" (( startComment )=> commentList |)
 { interfaces = new Vector(); }
 id=identifier        { interfaces.addElement(id); }
  ( comma 
    id=identifier     { interfaces.addElement(id); }
  )*
 {
   #implementsClause = #([INODE_INHERIT, "implementsClause"],
			 implementsClause);
 } ;

field { Reference type; Modifiers mods; boolean saveBlock = false; }
:// "static { ... }" class initializer
  "static" compoundStatement[CLASS_INIT]
  { #field = #([INODE_STATEMENT, "classInitializer"], field); } |
  // method, constructor, or variable declaration
    mods=modifiers (
	     methodHead[null,mods] compoundStatement[METHOD_BLOCK]
	                    { saveBlock = true; } |// constr.
	     classDefinition[mods]		| // inner class
	     interfaceDefinition[mods]		| // inner interface
	     // method or variable declaration(s)
	     type=typeSpec
	     ( methodHead[type,mods]
	           ( compoundStatement[METHOD_BLOCK] | 
		     semi {popScope();} )    { saveBlock = true; } |
	       variableDefinitions[type,mods] semi )
	     )
  {
    #field = #([INODE_STATEMENT, "innerDefinition"], field);
    if (saveBlock) saveBlock(#field);
  } |
  // "{ ... }" instance initializer
  compoundStatement[INST_INIT]
  { #field = #([INODE_STATEMENT, "instanceInitializer"], field); } ;

variableDefinitions[Reference type, Modifiers mods] :variableDeclarator[type,mods] (comma variableDeclarator[type,mods] )* ;

variableDeclarator[Reference type, Modifiers mods] { Token name=null; int dim=0; }
:{ dim=type.getDimension(); }
  name=name (lbrack rbrack {type.increaseDim();})* ( ASSIGN initializer )?
  { defineVariable(name,type,mods);
    type.setDimension(dim); }
;

arrayInitializer :lcurly ( initializer ( comma initializer )* (comma)? )? rcurly
  { #arrayInitializer = #([INODE_ARRAY_INITIALIZER, "arrayInitializer"],
			  arrayInitializer); } ;

initializer :expression | arrayInitializer ;

methodHead[Reference type, Modifiers mods] { Vector param=null; Vector except=null; Token tok=null; }
:tok=name // name of the method

  // parse the formal parameter declarations.
  param=parameterDeclarationList

  // again, the array specification is skipped...
      (lbrack rbrack)*  // ????? what is this good for???   GM

  // get the list of exceptions that this method is declared to throw
  (except=throwsClause)?
  ( comment )*
{ defineMethod(tok,type,param,except,mods); }
;

throwsClause returns [Vector except]{ except=null; Reference id;}
:"throws" ( comment )*
                            { except=new Vector(); }
  id=identifier             { except.addElement(id); }
  ( comma
    id=identifier           { except.addElement(id); }
  )* ;

parameterDeclarationList returns [Vector param]{ param=null; Definition par; }
:lparen 
      (par=parameterDeclaration  { param=new Vector(); param.addElement(par); }
       ( comma par=parameterDeclaration       { param.addElement(par); } )*)?
  rparen
  {
    #parameterDeclarationList =
      #([INODE_DEFINE_ARGUMENTS, "parameterDeclarationList"],
         parameterDeclarationList);
  } ;

parameterDeclaration returns [Definition param]{ Reference type; Token id=null; param=null; }
:("final" ( comment )* )? type=typeSpec id=ident
      (lbrack rbrack { type.increaseDim(); } )*
  {
    param = defineParameter(id,type);
    #parameterDeclaration = #([INODE_DEFINE_ARGUMENTS, "parameterDeclaration"],
			      parameterDeclaration);
  } ;

compoundStatement[int type] { Token t; }
:t=lcurly
       {
	   switch (type) {
	       case INST_INIT: //t.setText("~instance.init~");
	       defineMethod(t,null,null,null,new Modifiers(MOD_STATIC));
	       break;
	       case CLASS_INIT: //t.setText("~class.init~");
	       defineMethod(t,null,null,null,new Modifiers());
	       break;
	       case NEW_SCOPE: defineBlock(t);
	       break;
	   }
       }
    (statement)*
    rcurly         { popScope(); }
  {
    #compoundStatement = #([INODE_STATEMENT, "compoundStatement"],
			   compoundStatement);
  } ;

statement { Token lab=null; Token id=null; }
:// A list of statements in curly braces -- start a new scope!
  compoundStatement[NEW_SCOPE] |

  // If it _looks_ like a decl, it's a decl...
  (declaration)=> declaration semi |

  // Attach a label to the front of a statement
  lab=name colon { defineLabel(lab); } statement |

  // An expression statement.  This could be a method call, assignment
  //   statement, or any other expression evaluated for side-effects.
  expression semi |

  // If-else statement
  // CONFLICT: the old "dangling-else" problem...
  //           ANTLR generates proper code by just making the "else"
  //           optional!
  "if" ( comment )* lparen expression rparen statement
  ( "else" ( comment )* statement )? |

  // the "else" part above is ambiguous.  The intent
  // is to keep it as close to the corresponding "if"
  // as possible.  The generated code will do this,
  // so we can live with the ambiguity.  We could do
  //		(	("else")=> "else" statement 
  //		|	// no else clause
  //		)
  // instead, but that's less efficient...

  // For statement
  t:"for" ( comment )* lparen { defineBlock(t); }
    (forInit)?        semi	// initializer
    (expression)?     semi	// condition test
    (expressionList)?		// updater
      rparen statement 		// statement to loop over
        { popScope(); } |

  // While statement
  "while" ( comment )* lparen expression rparen statement |

  // do-while statement
  "do" ( comment )* statement
  "while" ( comment )* lparen expression rparen semi |

  // get out of a loop (or switch)
  "break" ( comment )* (id=ident {labelReference(id);})? semi |

  // do next iteration of a loop
  "continue" ( comment )* (id=ident {labelReference(id);})? semi |

  // Return an expression
  "return" ( comment )* (expression)? semi |

  // switch/case statement
  // CONFLICT: to which "cases" does the statement bind?
  //           ANTLR generates proper code as it groups as
  //           many "case"/"default" labels together then
  //           follows them with the statements
  "switch" ( comment )* lparen expression rparen
   lcurly ( (("case" expression | "default")
             ( comment )* colon)+ (statement)*
	    // ambiguous but proper code will be generated...
	    )* rcurly |

  // exception try-catch block
  tryBlock |

  // throw an exception
  "throw" ( comment )* expression semi |

  // synchronize a statement
  "synchronized" ( comment )*
   lparen expression rparen statement                     |

  // empty statement
  semi
  { #statement = #([INODE_STATEMENT, "statement"], statement); }
;

forInit :// if it looks like a declaration, it is
  (declaration)=> declaration  |
  // otherwise it could be an expression list...
  expressionList ;

tryBlock :"try" ( comment )* compoundStatement[NEW_SCOPE] (handler)*
  ( "finally" ( comment )* compoundStatement[NEW_SCOPE] )? ;

handler { Definition param=null;}
:c:"catch" ( comment )*
  lparen param=parameterDeclaration rparen      { defineCatch(c,param); }
  compoundStatement[METHOD_BLOCK] ;

expression :assignmentExpression 
  { #expression = #([INODE_EXPRESSION, "Expression"],expression); }
;

expressionList :expression (comma expression )* ;

parameterList :expression
    (comma expression)*
{     #parameterList = #([INODE_PARAMETER_LIST, "ParameterList"],
			 parameterList); }
;

assignmentExpression :conditionalExpression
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
   ( comment )*
   assignmentExpression 
{ #assignmentExpression = #([INODE_ASSIGNMENT_EXPR, "AssignmentExpr"],
			    assignmentExpression); }    )?
;

conditionalExpression :logicalOrExpression
  ( QUESTION ( comment )*
    conditionalExpression colon conditionalExpression 
{ #conditionalExpression = #([INODE_COND_TEST_EXPR, "ConditionalExpr"],
			     conditionalExpression); }   )?
;

logicalOrExpression :logicalAndExpression
  ( { #logicalOrExpression = #([INODE_LOGICAL_EXPR, "LogicalOrExpr"],
                               logicalOrExpression); }    
    LOR ( comment )* logicalAndExpression )*
;

logicalAndExpression :inclusiveOrExpression
  ( { #logicalAndExpression = #([INODE_LOGICAL_EXPR, "LogicaAndExpr"],
                                 logicalAndExpression); }       
    LAND ( comment )* inclusiveOrExpression )*
;

inclusiveOrExpression :exclusiveOrExpression
  ( { #inclusiveOrExpression = #([INODE_INCL_OR_EXPR, "InclusiveOrExpr"],
                                 inclusiveOrExpression); }
    BOR ( comment )* exclusiveOrExpression )*
;

exclusiveOrExpression :andExpression
  ( { #exclusiveOrExpression = #([INODE_EXCL_OR_EXPR, "ExclusiveOrExpr"],
                                 exclusiveOrExpression); }
    BXOR ( comment )* andExpression )*
;

andExpression :equalityExpression
  ( { #andExpression = #([INODE_AND_EXPR, "AndExpr"], andExpression); }
    BAND ( comment )* equalityExpression )*
;

equalityExpression :relationalExpression
  ( { #equalityExpression = #([INODE_EQUAL_EXPR, "EqualityExpr"],
                              equalityExpression); }
    (NOT_EQUAL | EQUAL) ( comment )* relationalExpression )*
;

relationalExpression :shiftExpression
  ( { #relationalExpression = #([INODE_REL_EXPR, "RealtionalExpr"],
                                relationalExpression); }
    ( LT | GT | LE | GE ) ( comment )* shiftExpression )*
;

shiftExpression :additiveExpression
  ( { #shiftExpression = #([INODE_SHIFT_EXPR, "ShiftExpr"], shiftExpression); }
    (SL | SR | BSR) ( comment )* additiveExpression )*
;

additiveExpression :multiplicativeExpression
  ( { #additiveExpression = #([INODE_ADD_EXPR, "AdditiveExpr"],
                              additiveExpression); }
    (PLUS | MINUS) ( comment )* multiplicativeExpression  )*
;

multiplicativeExpression :castExpression
  ( { #multiplicativeExpression = #([INODE_MULT_EXPR, "MultiplicativeExpr"],
                                    multiplicativeExpression); }
    (STAR | DIV | MOD ) ( comment )* castExpression )*
;

castExpression { boolean save_ref = false; }
:(
  // if it _looks_ like a cast, it _is_ a cast
  ( lparen typeSpec rparen castExpression )=>
      lparen typeSpec rparen
      castExpression
  { #castExpression = #([INODE_CAST_EXPR, "CastExpr"], castExpression);
    if (!_savingExpression) _savingExpression = save_ref = true; }

  // otherwise it's a unary expression
  | (	INC ( comment )* castExpression
      |	DEC ( comment )* castExpression
      |	MINUS ( comment )* castExpression
      |	PLUS ( comment )* castExpression
      |	BNOT ( comment )* castExpression
      |	LNOT ( comment )* castExpression)
      { #castExpression = #([INODE_UNARY_EXPR, "UnaryExpr"], castExpression); }
  |	postfixExpression
        ( "instanceof" ( comment )* typeSpec { 
  { #castExpression = #([INODE_INSTANCE_EXPR,"InstanceExpr"],castExpression); }
    if (!_savingExpression) _savingExpression = save_ref = true; } )?
  // instanceof should not allow just primitives (x instanceof int)
  // need a semantic check if we're compiling...
  ) { if (save_ref) {
         reference(#castExpression);
         _savingExpression = false;
    }}
  ;

postfixExpression { boolean make_node = false;
  boolean saveRef = false;
}
:saveRef=primaryExpression // start with a primary
  ( // qualified id (id.id.id.id...) -- build the name
   DOT ( name
	 | "this"
	 | "class"
       ) (( startComment )=> commentList | )   
      { make_node=true;
        if (!_savingExpression) _savingExpression = saveRef = true; }    |
  // the above line needs a semantic check to make sure "class"
  //   is the _last_ qualifier.

  // an array indexing operation
 LBRACK
      { make_node=true;
	if (!_savingExpression) _savingExpression = saveRef = true;} 
   expression
 RBRACK                                                                  |

 // method invocation
 // The next line is not strictly proper; it allows x(3)(4) or
 //   x[2](4) which are not valid in Java.  If this grammar were used
 //   to validate a Java program a semantic check would be needed, or
 //   this rule would get really ugly...
 lparen
      { make_node=true;
	if (!_savingExpression) _savingExpression = saveRef = true; }
   ( parameterList | /*nothing*/ ) 
 rparen                                                                    )*

   // possibly add on a post-increment or post-decrement
( (INC | DEC) { make_node=true; }
  | /* nothing */ ) (( startComment )=> commentList | )
{ if (make_node || saveRef) {
       #postfixExpression = #([INODE_POSTFIX_EXPR, "PostfixExpr"],
			      postfixExpression);
       if (saveRef) {
	   reference(#postfixExpression);
	   _savingExpression = false;
       }
  }
}
;

primaryExpression returns [boolean setRef]{ setRef=false;
  boolean make_node=false;}
:( identifier    { if (!_savingExpression) _savingExpression=setRef=true;}
     | newExpression { if (!_savingExpression) _savingExpression=setRef=true;}
     | ( builtInType DOT "class"        { make_node=true;}
	 | constant
	 | "super"
	 | "this"
	 | "null" (( startComment )=> commentList | )
       )
     | lparen 
                { make_node = true;
                  if (!_savingExpression) _savingExpression=setRef=true; }
		  expression rparen                               )
  { if (make_node) #primaryExpression = #([INODE_PRIMARY_EXPR, "PrimaryExpr"],
					  primaryExpression);
  }
;

newExpression { Vector params = null;
  Reference superClass=null;
}
:"new" ( comment )* superClass=type
  (
   lparen
     ( parameterList | /*nothing*/ ) 
   rparen
		// java 1.1       still a bit ToDo with anon.classes! sure?
		(
		{ defineClass(null,superClass,null,new Modifiers()); }
		 classBlock
		{ popScope(); }
		)?

		//java 1.1
		// Note: This will allow bad constructs like
		//    new int[4][][3] {exp,exp}.
		//    There needs to be a semantic check here...
		// to make sure:
		//   a) [ expr ] and [ ] are not mixed
		//   b) [ expr ] and an init are not used together
		| (
		   // CONFLICT:
		   // newExpression is a primaryExpression which can be
		   // followed by an array index reference.  This is ok,
		   // as the generated code will stay in this loop as
		   // long as it sees an lbrack (proper behavior)
		   lbrack (expression)? rbrack )+
		(arrayInitializer)?
	       )
{ #newExpression = #([INODE_NEW_EXPR, "NewExpr"],newExpression); }
	;

constant :( NUM_INT
      | CHAR_LITERAL
      | STRING_LITERAL
      | NUM_FLOAT
      | "true"
      | "false" )
{ #constant = #([INODE_CONSTANT, "Constant"],constant); }
;

startComment :DOC_COMMENT_BEGIN | ML_COMMENT_BEGIN | SL_COMMENT_BEGIN ;

commentList :comment (( startComment )=> commentList | ) ;

comment :( ( DOC_COMMENT_BEGIN | ML_COMMENT_BEGIN )
    ( WORD | PUNCTUATION | SPECIALS | NEWLINE | P_STAR | ML_COMMENT_BEGIN |
      DOC_COMMENT_BEGIN)*
    ML_COMMENT_END						|
    SL_COMMENT_BEGIN
    ( WORD | PUNCTUATION | SPECIALS | P_STAR)*
    ! NEWLINE )
  { #comment = #([INODE_COMMENT, "comment"], comment); } ;

semi :SEMI ( comment )* ;

lbrack :LBRACK (( startComment )=> commentList | ) ;

rbrack :RBRACK (( startComment )=> commentList | ) ;

ident returns [Token t]{ t=null; }
:t=name (( startComment )=> commentList | ) ;

comma :COMMA (( startComment )=> commentList | ) ;

lcurly returns [Token t]{ t=null; }
:id:LCURLY {t=id;} (( startComment )=> commentList | ) ;

rcurly :RCURLY (( startComment )=> commentList | ) ;

lparen :LPAREN (( startComment )=> commentList | ) ;

rparen :RPAREN (( startComment )=> commentList | ) ;

colon :COLON ( comment )* ;

name returns [Token t]{ t=null; }
:id:IDENT { t=id; #name = #([INODE_NAME, "name"], name); } ;

class JavaLexer extends Lexer;

options {
	exportVocab=Java;
	testLiterals=false;
	k=4;
	classHeaderSuffix=SlaveTokenizer;
	charVocabulary='\3'..'\377' ;
}

{
  // These must agree with ChameleonTokenizer initialization!
  protected final int COMMENT_SCANNER = 1;
  protected final int LINE_COMMENT_SCANNER = 2;

  ChameleonTokenizer _master;
  PlaceKeeper _position;

  public JavaLexer(CharBuffer buffer, PlaceKeeper position) {
      this(buffer);
      _position = position;
  }

  public void consume() throws IOException {
      _position.consume(text.length());
      super.consume();
  }

  protected Token makeToken(int type) {
      return _position.makeToken(type, getText());
  }
 
  public void newline() { line = _position.newline(); }
  
  public void setControlTokenizer(ChameleonTokenizer master)
  {
    _master = master;
  }

  public void selectTokenizer(int index)
  {
    _master.selectTokenizer(index);
  }
}
QUESTION :'?'	;

LPAREN :'('	;

RPAREN :')'	;

LBRACK :'['	;

RBRACK :']'	;

LCURLY :'{'	;

RCURLY :'}'	;

COLON :':'	;

COMMA :','	;

ASSIGN :'='	;

EQUAL :"=="	;

LNOT :'!'	;

BNOT :'~'	;

NOT_EQUAL :"!="	;

DIV :'/'	;

DIV_ASSIGN :"/="	;

PLUS :'+'	;

PLUS_ASSIGN :"+="	;

INC :"++"	;

MINUS :'-'	;

MINUS_ASSIGN :"-="	;

DEC :"--"	;

STAR :'*'	;

STAR_ASSIGN :"*="	;

MOD :'%'	;

MOD_ASSIGN :"%="	;

SR :">>"	;

SR_ASSIGN :">>="	;

BSR :">>>"	;

BSR_ASSIGN :">>>="	;

GE :">="	;

GT :">"	;

SL :"<<"	;

SL_ASSIGN :"<<="	;

LE :"<="	;

LT :'<'	;

BXOR :'^'	;

BXOR_ASSIGN :"^="	;

BOR :'|'	;

BOR_ASSIGN :"|="	;

LOR :"||"	;

BAND :'&'	;

BAND_ASSIGN :"&="	;

LAND :"&&"	;

SEMI :';'	;

WS :(	' ' |	'\t' |	'\f'
	// handle newlines
	| ( "\r\n"  // Evil DOS
	    |	'\r'    // Macintosh
	    |	'\n'    // Unix (the right way)
	    )
	{ newline(); }
       )
{ _ttype = Token.SKIP; } ;

SL_COMMENT_BEGIN :"//" { selectTokenizer(LINE_COMMENT_SCANNER); } ;

ML_COMMENT_BEGIN :"/*" { selectTokenizer(COMMENT_SCANNER); } ;

DOC_COMMENT_BEGIN :"/**" { selectTokenizer(COMMENT_SCANNER); } ;

CHAR_LITERAL :'\'' ( ESC | ~'\'' ) '\'' ;

STRING_LITERAL :'"' (ESC|~'"')* '"' ;

protected ESC :'\\' ( 'n'	|
	 'r'	|
	 't'	|
	 'b'	|
	 'f'	|
	 '"'	|
	 '\''	|
	 '\\'	|
	 ('u')+ HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT	|
	 ('0'..'3') ( ('0'..'9') ('0'..'9')? )?		|
	 ('4'..'7') ('0'..'9')?	) ;

protected HEX_DIGIT :('0'..'9'|'A'..'F'|'a'..'f') ;

IDENT 
options {
	testLiterals=true;
}
:('a'..'z'|'A'..'Z'|'_'|'$') ('a'..'z'|'A'..'Z'|'_'|'0'..'9'|'$')* ;

NUM_INT { boolean isDecimal = false; }
:'.' {_ttype = DOT;}
      (('0'..'9')+ (EXPONENT)? (FLOAT_SUFFIX)? { _ttype = NUM_FLOAT; })?
  |  (  '0' {isDecimal = true;} // special case for just '0'
      (  ('x'|'X') (HEX_DIGIT)+            // hex
      |  ('0'..'8')+                  // octal
      )?
    |  ('1'..'9') ('0'..'9')*  {isDecimal=true;}    // non-zero decimal
    )
    (  ('l'|'L')
    
    // only check to see if it's a float if looks like decimal so far
    |  {isDecimal}?
      (  '.' ('0'..'9')* (EXPONENT)? (FLOAT_SUFFIX)?
      |  EXPONENT (FLOAT_SUFFIX)?
      |  FLOAT_SUFFIX
      )
      { _ttype = NUM_FLOAT; }
    )?
  ;

protected EXPONENT :('e'|'E') ('+'|'-')? ('0'..'9')+ ;

protected FLOAT_SUFFIX :'f'|'F'|'d'|'D' ;
