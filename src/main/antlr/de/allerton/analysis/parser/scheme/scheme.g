header
{
  /************************************************************************
   *									*
   * This file is part of James J. Hunt's Doctoral Thesis.		*
   *									*
   * Any usage without the permission of the author is prohibitted.	*
   *									*
   * Copyright 1997--2001 by James J. Hunt				*
   * Hallesche Allee 11, D-76139 Karlsruhe, Germany			*
   *									*
   ************************************************************************/
  /*
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/scheme/scheme.g.rca $
   * $Revision: 1.26 $
   * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
   * $Author: jjh $
   * $Date: Sun Oct  4 00:04:26 2009 $
   * $State: Released $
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
}

{
  /**
   * This is the parser for Scheme code.
   * @author Guido Malpohl (malpohl@gmx.de)
   */
}

class SchemeParser extends Parser;
options
{
  k = 2;                           // three token lookahead
  importVocab = Common;
  exportVocab = Scheme;
  buildAST = true;
  defaultErrorHandler = true;      // let ANTLR handle errors
  ASTLabelType = "TokenAST";
}

tokens
{
  ELSE = "else";
  ARROW = "=>";
  DEFINE = "define";
  UNQUOTE = "unquote";
  UNQUOTE_SPLICING = "unquote-splicing";


  QUOTE = "quote";
  LAMBDA = "lambda";
  IF = "if";
  SET = "set!";
  BEGIN = "begin";
  COND = "cond";
  AND = "and";
  OR = "or";
  CASE = "case";
  LET = "let";
  LETREC = "letrec";
  LETSTAR = "let*";
  DO = "do";
  DELAY = "delay";
  QUASIQUOTE = "quasiquote";

  LET_SYNTAX = "let-syntax";
  LETREC_SYNTAX = "letrec-syntax";
  SYNTAX_RULES = "syntax-rules";
  DEFINE_SYNTAX = "define-syntax";

  LPAREN = "(";
  RPAREN = ")";
}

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
    parser.setASTFactory(new de.allerton.analysis.parser.TokenASTFactory(parser));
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
}

//  Programs and definitions
//  ########################

//  <program> --> <command or definition>*
//  <command or definition> --> <command>
//      | <definition>
//      | <syntax definition>
//      | (begin <command or definition>+)
//  <definition> --> (define <variable> <expression>)
//        | (define (<variable> <def formals>) <body>)
//        | (begin <definition>*)
//  <def formals> --> <variable>*
//        | <variable>* . <variable>
//  <syntax definition> -->
//       (define-syntax <keyword> <transformer spec>)

program
  : (commandOrDefinition)* EOF
	{ #program = #([INODE_FILE, "File"], #program); }
  ;

commandOrDefinition
  : ( (LPAREN BEGIN)=> LPAREN BEGIN (commandOrDefinition)* RPAREN
	  { #commandOrDefinition = #([INODE_BLOCK, "Block"],
		  #commandOrDefinition); }
	| (LPAREN DEFINE)=> definition
	| (LPAREN DEFINE_SYNTAX)=> syntaxDefinition
	| command
	)
  ;

definition
{ Token id = null;
  Token id2 = null; }
  : LPAREN DEFINE
	( id = identifier {defineVariable(id); } ex:expression[id]
	| begin:LPAREN id2 = identifier {defineVariable(id2);} defFormals rp:RPAREN
	  { pushScope(#rp); }  b:body  { popScope(findEnd(#b)); }
	)
	end:RPAREN
	{ #definition = #([INODE_DEFINE, "Define"], #definition);
	  if (id2 != null) defineBlock(id2, begin, end); }
  ;

defFormals
{ Token id = null; }
  : (id = identifier {defineInNextScope(id);} )*
	("." id = identifier {defineInNextScope(id);} )?    // variable???
  ;

syntaxDefinition
{ Token id = null; }
  : LPAREN DEFINE_SYNTAX id = identifier {defineVariable(id);} transformerSpec[id]
	RPAREN
	{ #syntaxDefinition = #([INODE_DEFINE_SYNTAX, "Define Syntax"],
		#syntaxDefinition); }
  ;


//  Quasiquotations
//  ###############

//  The following grammar for quasiquote expressions is not context-free. It is
//  presented as a recipe for generating an infinite number of production
//  rules.
//  Imagine a copy of the following rules for D = 1, 2,3, .... D keeps track of
//  the nesting depth.

//  <quasiquotation> --> <quasiquotation 1>
//  <qq template 0> --> <expression>
//  <quasiquotation D> --> `<qq template D>
//         | (quasiquote <qq template D>)
//  <qq template D> --> <simple datum>
//         | <list qq template D>
//         | <vector qq template D>
//         | <unquotation D>
//  <list qq template D> --> (<qq template or splice D>*)
//         | (<qq template or splice D>+ . <qq template D>)
//         | '<qq template D>
//         | <quasiquotation D+1>
//  <vector qq template D> --> #(<qq template or splice D>*)
//  <unquotation D> --> ,<qq template D-1>
//         | (unquote <qq template D-1>)
//  <qq template or splice D> --> <qq template D>
//         | <splicing unquotation D>
//  <splicing unquotation D> --> ,@<qq template D-1>
//         | (unquote-splicing <qq template D-1>)

//  In <quasiquotation>s, a <list qq template D> can sometimes be confused with
//  either an <unquotation D> or a <splicing unquotation D>. The interpretation
//  as an <unquotation> or <splicing unquotation D> takes precedence.

quasiquotation : quasiquotation2[1] ;

qqTemplate [int d]
  : ( { d == 0 }? expression[null]
	| ( simpleDatum
	  | (unquotation[d])=> unquotation[d]
	  | listQqTemplate[d]
	  | vectorQqTemplate[d]
	  )
	)
  ;

quasiquotation2 [int d] :
    ( "`" qqTemplate[d] | LPAREN QUASIQUOTE qqTemplate[d] RPAREN)
	{ #quasiquotation2 = #([INODE_QUASIQUOTE, "Quasiquotation"],
		#quasiquotation2); }
  ;

listQqTemplate [int d]
  : ("`" | LPAREN QUASIQUOTE)=> quasiquotation2[d+1]
  | LPAREN ((qqTemplateOrSplice[d])+ ("." qqTemplate[d])? )? RPAREN
  | "'" qqTemplate[d]
  ;

vectorQqTemplate [int d]
  : "#(" (qqTemplateOrSplice[d])* RPAREN
	{ #vectorQqTemplate = #([INODE_VECTOR, "Vector (in Quasiquote)"], 
		#vectorQqTemplate); }
  ;

unquotation [int d] :
    ( "," qqTemplate[d-1] | LPAREN UNQUOTE qqTemplate[d-1] RPAREN )
	{ #unquotation = #([INODE_UNQUOTE, "Unquotation"], #unquotation); }
  ;

qqTemplateOrSplice [int d] :
    ("," "@" | LPAREN UNQUOTE_SPLICING)=> splicingUnquotation[d]
  | qqTemplate[d]
  ;

splicingUnquotation [int d] :
    ( "," "@" qqTemplate[d-1] | LPAREN UNQUOTE_SPLICING qqTemplate[d-1] RPAREN )
	{ #splicingUnquotation = #([INODE_UNQUOTE_SPLICING, "Unquote Splicing"], 
		#splicingUnquotation); }
  ;


//  Expressions
//  ###########

//  <expression> --> <variable>
//       | <literal>
//       | <procedure call>
//       | <lambda expression>
//       | <conditional>
//       | <assignment>
//       | <derived expression>
//       | <macro use>
//       | <macro block>

//  <literal> --> <quotation> | <self-evaluating>
//  <self-evaluating> --> <boolean> | <number>
//       | <character> | <string>
//  <quotation> --> '<datum> | (quote <datum>)
//  <procedure call> --> (<operator> <operand>*)
//  <operator> --> <expression>
//  <operand> --> <expression>

//  <lambda expression> --> (lambda <formals> <body>)
//  <formals> --> (<variable>*) | <variable>
//       | (<variable>+ . <variable>)
//  <body> --> <definition>* <sequence>
//  <sequence> --> <command>* <expression>
//  <command> --> <expression>

//  <conditional> --> (if <test> <consequent> <alternate>)
//  <test> --> <expression>
//  <consequent> --> <expression>
//  <alternate> --> <expression> | <empty>

//  <assignment> --> (set! <variable> <expression>)

//  <derived expression> -->
//         (cond <cond clause>+)
//       | (cond <cond clause>* (else <sequence>))
//       | (case <expression>
//           <case clause>+)
//       | (case <expression>
//           <case clause>*
//           (else <sequence>))
//       | (and <test>*)
//       | (or <test>*)
//       | (let (<binding spec>*) <body>)
//       | (let <variable> (<binding spec>*) <body>)
//       | (let* (<binding spec>*) <body>)
//       | (letrec (<binding spec>*) <body>)
//       | (begin <sequence>)
//       | (do (<iteration spec>*)
//             (<test> <do result>)
//           <command>*)
//       | (delay <expression>)
//       | <quasiquotation>

//  <cond clause> --> (<test> <sequence>)
//        | (<test>)
//        | (<test> => <recipient>)
//  <recipient> --> <expression>
//  <case clause> --> ((<datum>*) <sequence>)
//  <binding spec> --> (<variable> <expression>)
//  <iteration spec> --> (<variable> <init> <step>)
//      | (<variable> <init>)
//  <init> --> <expression>
//  <step> --> <expression>
//  <do result> --> <sequence> | <empty>

//  <macro use> --> (<keyword> <datum>*)
//  <keyword> --> <identifier>

//  <macro block> -->
//       (let-syntax (<syntax spec>*) <body>)
//       | (letrec-syntax (<syntax spec>*) <body>)
//  <syntax spec> --> (<keyword> <transformer spec>)

expression[Token name]
{ Token id = null; }
  : id = identifier       {reference(id);} // 1
  | (literal)=> literal   // 2
  | (LPAREN (COND | CASE | AND | OR | LET | LETSTAR | LETREC | BEGIN | DO |
	    DELAY | QUASIQUOTE)
	| "`" )=>
	derivedExpression                    // 3
  | (LPAREN LAMBDA)=> lambdaExpression[name]// 4
  | (LPAREN IF)=> conditional               // 5
  | (LPAREN SET)=> assignment               // 6
  | (LPAREN (LET_SYNTAX | LETREC_SYNTAX))=> 
	macroBlock                           // 7
  | procedureCall                        // 8
    // | macroUse                 == procedureCall  (!?)
  ;

literal : quotation | selfEvaluating ;

selfEvaluating : (BOOLEAN | NUMBER | CHARACTER | STRING)
	{ #selfEvaluating = #([INODE_CONSTANT, "Constant"], #selfEvaluating); }
  ;

quotation : ("'" datum | LPAREN QUOTE datum RPAREN)
	{ #quotation = #([INODE_QUOTATION, "Quotation"], #quotation); }
  ;

procedureCall : LPAREN operator (operand)* RPAREN
	{ #procedureCall = #([INODE_CALL, "Procedure Call"], #procedureCall); }
  ;
operator : expression[null] ;
operand : expression[null] ;

lambdaExpression[Token name]
  : begin:LPAREN lam:LAMBDA {pushScope(#lam);} formals
	b:body end:RPAREN {popScope(#end);}
	{ #lambdaExpression = #([INODE_LAMBDA, "Lambda Expression"],
		#lambdaExpression);
	  if (name != null) defineBlock(name, begin, end); }
  ;
formals
{ Token id = null; }
  :
    LPAREN ((id = identifier { defineVariable(id); })+
	  ("." id = identifier { defineVariable(id); })? )? RPAREN
  | id = identifier { defineVariable(id); }
  ;
body : /* (definition)* */ sequence
	{ #body = #([INODE_BODY, "Body"], #body); }
  ;

sequence : ((LPAREN DEFINE)=> definition | command)+ ;
command : expression[null] ;

conditional : LPAREN IF test consequent alternate RPAREN
	{ #conditional = #([INODE_COND, "If Conditional"], #conditional); }
  ;
test : expression[null];
consequent : expression[null];
alternate : (expression[null])?;

assignment
{ Token id = null; }
  : LPAREN SET id = identifier {reference(id);} expression[null] RPAREN
	{ #assignment = #([INODE_SET, "Assignment"], #assignment); }
  ;

derivedExpression
{ int type = -1;
  String name = null;
  int depth = 0; 
  Token id = null; }
  :
	(LPAREN (COND | CASE | AND | OR | LET | LETSTAR | LETREC | BEGIN | DO |
	    DELAY))=>
	LPAREN ( COND ((LPAREN ELSE)=> LPAREN ELSE sequence RPAREN | condClause)+
	  { type = INODE_COND; name = "Cond Conditional"; }
	| CASE expression[null] (caseClause | LPAREN ELSE sequence RPAREN)+
	  { type = INODE_COND; name = "Case Conditional"; }
	| AND (test)*
	| OR (test)*
	| let:LET (id = identifier {defineInNextScope(#id);} )?
	  LPAREN (bindingSpec[LET])* RPAREN {pushScope(#let);}
	  b1:body {popScope(findEnd(#b1));}
	  { type = INODE_LET; name = "Let"; }
	| LETSTAR {depth = 0;} lp1:LPAREN
	  ( bindingSpec[LETSTAR] {pushScope(#lp1); depth++;} )* RPAREN b2:body
	  { for (; depth>0; depth--) popScope(findEnd(#b2)); }
	  { type = INODE_LETSTAR; name = "Let*"; }
	| LETREC lp2:LPAREN {pushScope(#lp2);}
	  (bindingSpec[LETREC])* RPAREN b3:body  {popScope(findEnd(#b3));}
	  { type = INODE_LETREC; name = "Letrec"; }
	| BEGIN sequence
	  { type = INODE_BLOCK; name = "Begin"; }
	| DO lp3:LPAREN {pushScope(#lp3);} (iterationSpec)* RPAREN
	  LPAREN test doResult RPAREN (c1:command)*  {popScope(findEnd(#c1));}
	  { type = INODE_DO; name = "Do Iteration"; }
	| DELAY expression[null]
	  { type = INODE_DELAY; name = "Delay"; }
	)
	RPAREN          { #derivedExpression = #([type, name],#derivedExpression); }
  | quasiquotation
  ;

condClause
  : LPAREN test ((ARROW)=> ARROW recipient | sequence)? RPAREN;
recipient : expression[null];
caseClause : LPAREN LPAREN (datum)* RPAREN sequence RPAREN;

bindingSpec [int letType]
{ Token id = null; }
  : begin:LPAREN id = identifier ex:expression[null] end:RPAREN
	{ if (letType != LETREC) defineInNextScope(id);
	  else defineVariable(id);
	  defineBlock(id , begin, end);
	}
  ;

iterationSpec
{ Token id = null; }:
    LPAREN id = identifier {defineVariable(id);} init (step)? RPAREN; // TODO!!!
init : expression[null];
step : expression[null];
doResult : (sequence)?;

macroBlock :
	( LPAREN LET_SYNTAX LPAREN (syntaxSpec)* rp:RPAREN
      {pushScope(#rp);} body rp1:RPAREN {popScope(#rp1);}
	| LPAREN LETREC_SYNTAX lp:LPAREN {pushScope(#lp);} (syntaxSpecRec)* RPAREN
      body rp2:RPAREN {popScope(#rp2);}
	)
	{ #macroBlock = #([INODE_MACRO_BLOCK, "LET_SYNTAX"],#macroBlock); }
  ;

syntaxSpec
{ Token id = null; }
  : begin:LPAREN id = identifier {defineInNextScope(id);} b:transformerSpec[null]
	end:RPAREN
	{ defineBlock(id, begin, end); };

syntaxSpecRec
{ Token id = null; }
  : begin:LPAREN id = identifier {defineVariable(id);} b:transformerSpec[null]
	end:RPAREN
	{ defineBlock(id, begin, end); };

//  Transformers
//  ############

//  <transformer spec> -->
//      (syntax-rules (<identifier>*) <syntax rule>*)
//  <syntax rule> --> (<pattern> <template>)
//  <pattern> --> <pattern identifier>
//       | (<pattern>*)
//       | (<pattern>+ . <pattern>)
//       | (<pattern>* <pattern> <ellipsis>)
//       | #(<pattern>*)
//       | #(<pattern>* <pattern> <ellipsis>)
//       | <pattern datum>
//  <pattern datum> --> <string>
//       | <character>
//       | <boolean>
//       | <number>
//  <template> --> <pattern identifier>
//       | (<template element>*)
//       | (<template element>+ . <template>)
//       | #(<template element>*)
//       | <template datum>
//  <template element> --> <template>
//       | <template> <ellipsis>
//  <template datum> --> <pattern datum>
//  <pattern identifier> --> <any identifier except `...'>
//  <ellipsis> --> <the identifier `...'>

transformerSpec[Token name]
{ Token id = null; }
  : begin:LPAREN syn:SYNTAX_RULES {pushScope(#syn);}
	LPAREN (id = identifier {defineVariable(id);})* RPAREN (syntaxRule)*
	end:RPAREN
	{popScope(#end);}
	{ #transformerSpec = #([INODE_SYNTAX_RULES, "SyntaxRules"], #transformerSpec);
	  if (name != null) defineBlock(name, begin, end); }
  ;

syntaxRule
  : lp:LPAREN {pushScope(#lp);} pattern template rp:RPAREN {popScope(#rp);}
	{ #syntaxRule = #([INODE_SYNTAX_RULE, "SyntaxRule"], #syntaxRule); }
  ;

pattern
  : patternIdentifier[true]
  | LPAREN ( (pattern)+ ("." pattern | ELLIPSIS)? )? RPAREN
  | "#(" ( (pattern)+ (ELLIPSIS)? )? RPAREN
  | patternDatum
  ;

patternDatum : selfEvaluating
	//    : STRING
	//    | CHARACTER
	//    | BOOLEAN
	//    | NUMBER
  ;

template
  : patternIdentifier[false]
  | LPAREN ( (templateElement)+ ("." template)? )? RPAREN
  | "'" LPAREN ( (templateElement)+ ("." template)? )? RPAREN
  | "#(" (templateElement)* RPAREN
  | templateDatum
  ;

templateElement
  : template (ELLIPSIS)?
  ;

templateDatum
  : patternDatum
  ;

patternIdentifier [boolean defining]
{ Token id = null; }
  : id=identifier       {if (defining) defineVariable(id); else reference(id);}
  ;




//  External representations
//  ########################

//  <Datum> is what the read procedure (section see section Input) successfully
//  parses. Note that any string that parses as an <expression> will also parse
//  as a <datum>.

//  <datum> --> <simple datum> | <compound datum>
//  <simple datum> --> <boolean> | <number>
//       | <character> | <string> |  <symbol>
//  <symbol> --> <identifier>
//  <compound datum> --> <list> | <vector>
//  <list> --> (<datum>*) | (<datum>+ . <datum>)
//         | <abbreviation>
//  <abbreviation> --> <abbrev prefix> <datum>
//  <abbrev prefix> --> ' | ` | , | ,@
//  <vector> --> #(<datum>*)

datum : simpleDatum | compoundDatum ;

simpleDatum
{ Token id; }
  : ( BOOLEAN | NUMBER | CHARACTER | STRING)
	{ #simpleDatum = #([INODE_CONSTANT, "Constant"], #simpleDatum); }
  | id = identifier  // aka symbol
  ;

compoundDatum : list | vector;

list
  : LPAREN ( (datum)+ ("." datum)? )? RPAREN
	{ #list = #([INODE_LIST, "List"], #list); }
  | abbrevPrefix datum
  ;

abbrevPrefix : "'" | "`" | "," | "," "@";

vector
  : "#(" (datum)* RPAREN
	{ #vector = #([INODE_VECTOR, "Vector"], #vector); }
  ;

///////////////////////////////////////////

syntacticKeyword returns [Token t]
{ t = null; }
  : t = expressionKeyword
  | e:ELSE                   { t = e; }
  | a:ARROW                  { t = a; }
  | d:DEFINE                 { t = d; }
  | u1:UNQUOTE               { t = u1; }
  | u2:UNQUOTE_SPLICING      { t = u2; }
  ;

expressionKeyword returns [Token t]
{ t = null; }
  : q:QUOTE               { t = q; }
  | l:LAMBDA              { t = l; }
  | i:IF                  { t = i; }
  | s:SET                 { t = s; }
  | b:BEGIN               { t = b; }
  | c:COND                { t = c; }
  | a:AND                 { t = a; }
  | o:OR                  { t = o; }
  | c2:CASE               { t = c2; }
  | l1:LET                { t = l1; }
  | l2:LETSTAR            { t = l2; }
  | l3:LETREC             { t = l3; }
  | d:DO                  { t = d; }
  | d2:DELAY              { t = d2; }
  | q2:QUASIQUOTE         { t = q2; }
  ;

identifier returns [Token t]
{ t = null; }
  : ( id:IDENTIFIER { t = id; } | t = syntacticKeyword)
    //{ System.err.println("TEST: "+t); }
	// { #identifier = #([INODE_IDENTIFIER, "Identifier"], #identifier); }
  ;
//    | ELSE | DEFINE | UNQUOTE | UNQUOTE_SPLICING | QUOTE | LAMBDA | IF | SET
//    | BEGIN | COND | AND | OR | CASE | LET | LETSTAR | LETREC | DO | DELAY
//    | QUASIQUOTE | LET_SYNTAX | LETREC_SYNTAX | SYNTAX_RULES | DEFINE_SYNTAX;

//////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////


class SchemeLexer extends Lexer;
options {
  k = 3;
  caseSensitive = false;
  caseSensitiveLiterals = false;
  //testLiterals = false;
  charVocabulary = '\3'..'\377' ;
}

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
}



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

/* comment */
COMMENT
  : ';'
	{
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
  ;

/* syntactic keywords
ELSE :             "else";
ARROW :            "=>";
DEFINE :           "define";
UNQUOTE :          "unquote";
UNQUOTE_SPLICING : "unquote-splicing";
*/

/* expression keywords 
QUOTE :            "quote";
LAMBDA :           "lambda";
IF :               "if";
SET :              "set!";
BEGIN :            "begin";
COND :             "cond";
AND :              "and";
OR :               "or";
CASE :             "case";
LET :              "let";
LETSTAR :          "let*";
LETREC :           "letrec";
DO :               "do";
DELAY :            "delay";
QUASIQUOTE :       "quasiquote";
*/

/* macro keywords 
LET_SYNTAX :       "let-syntax";
LETREC_SYNTAX :    "letrec-syntax";
SYNTAX_RULES :     "syntax-rules";
DEFINE_SYNTAX :    "define-syntax";
*/

/* boolean */
BOOLEAN : '#' ('t'|'f');

/* character */
CHARACTER : "#\\" ( ~(' '|'\n') | CHARACTER_NAME);
protected CHARACTER_NAME : "space" | "newline";

/* string */
STRING : "\"" ( STRING_ELEMENT )* "\"";
protected STRING_ELEMENT : ~('"'|'\\') | '\\' ('"'|'\\'|'n');

/* number (and more) */
NUMBER
  : ( "#b" | "#i#b" | "#e#b")=> NUM_2
  | ( "#o" | "#i#o" | "#e#o")=> NUM_8
  | ( "#x" | "#i#x" | "#e#x")=> NUM_16
  | (('+'|'-') (WS|'('|')'))=> ('+'|'-')   { $setType(IDENTIFIER); }
  | ('.' WS)=> '.'                         { $setType(DOT); }
  | ("...")=> "..."                        { $setType(ELLIPSIS); }
  | NUM_10
  ;
protected NUM_2 : PREFIX_2 COMPLEX_2;
protected NUM_8 : PREFIX_8 COMPLEX_8;
protected NUM_10 : PREFIX_10 COMPLEX_10;
protected NUM_16 : PREFIX_16 COMPLEX_16;
protected COMPLEX_2
  : ('+'|'-')=> ('+'|'-') COMPLEX_2B
  |                       COMPLEX_2B
  ;
protected COMPLEX_2B
  : ((UREAL_2)? ('+'|'-'))=> (UREAL_2)? ('+'|'-') (UREAL_2)? 'i'
  |                           UREAL_2 ( '@' REAL_2 )?
  ;
protected COMPLEX_8
  : ('+'|'-')=> ('+'|'-') COMPLEX_8B
  |                       COMPLEX_8B
  ;
protected COMPLEX_8B
  : ((UREAL_8)? ('+'|'-'))=> (UREAL_8)? ('+'|'-') (UREAL_8)? 'i'
  |                           UREAL_8 ( '@' REAL_8 )?
  ;
protected COMPLEX_10
  : ('+'|'-')=> ('+'|'-') COMPLEX_10B
  |                       COMPLEX_10B
  ;
protected COMPLEX_10B
  : ((UREAL_10)? ('+'|'-'))=> (UREAL_10)? ('+'|'-') (UREAL_10)? 'i'
  |                            UREAL_10 ( '@' REAL_10 )?
  ;
protected COMPLEX_16
  : ('+'|'-')=> ('+'|'-') COMPLEX_16B
  |                       COMPLEX_16B
  ;
protected COMPLEX_16B
  : ((UREAL_16)? ('+'|'-'))=> (UREAL_16)? ('+'|'-') (UREAL_16)? 'i'
  |                            UREAL_16 ( '@' REAL_16 )?
  ;

protected REAL_2 : SIGN UREAL_2;
protected REAL_8 : SIGN UREAL_8;
protected REAL_10 : SIGN UREAL_10;
protected REAL_16 : SIGN UREAL_16;
protected UREAL_2 : UINTEGER_2 ( '/' UINTEGER_2 )?;
protected UREAL_8 : UINTEGER_8 ( '/' UINTEGER_8 )?;
protected UREAL_10
  : ('.' DIGIT_10 | ((DIGIT_10)+ ('.'| '#')))=> DECIMAL_10
  | UINTEGER_10 ( '/' UINTEGER_10)?
  ;
protected UREAL_16 : UINTEGER_16 ( '/' UINTEGER_16 )?;
protected DECIMAL_10
  : ( '.' UINTEGER_10
	| (DIGIT_10)+ 
	  ( '.' (DIGIT_10)* ('#')*
	  | ('#')+ '.' ('#')*
	  )
	) SUFFIX
  ;
protected UINTEGER_2 : ( DIGIT_2 )+ ( '#' )*;
protected UINTEGER_8 : ( DIGIT_8 )+ ( '#' )*;
protected UINTEGER_10 : ( DIGIT_10 )+ ( '#' )*;
protected UINTEGER_16 : ( DIGIT_16 )+ ( '#' )*;
protected PREFIX_2
  : ("#b")=> RADIX_2 EXACTNESS
  | ("#i" | "#e")=> EXACTNESS RADIX_2
  ;
protected PREFIX_8
  : ("#o")=> RADIX_8 EXACTNESS
  | ("#i" | "#e")=> EXACTNESS RADIX_8
  ;
protected PREFIX_10
  : ("#i" | "#e")=> EXACTNESS RADIX_10
  | RADIX_10 EXACTNESS
  ;
protected PREFIX_16
  : ("#x")=> RADIX_16 EXACTNESS
  | ("#i" | "#e")=> EXACTNESS RADIX_16
  ;
protected SUFFIX : ( EXPONENT_MARKER SIGN (DIGIT)+ )?;
protected EXPONENT_MARKER : ('e'|'s'|'f'|'d'|'l');
protected SIGN : ( ('+'|'-') )?;
protected EXACTNESS : (('#')=>("#i"|"#e")|);
protected RADIX_2 : "#b";
protected RADIX_8 : "#o";
protected RADIX_10 : ("#d")?;
protected RADIX_16 : "#x";
protected DIGIT_2 : ('0'|'1');
protected DIGIT_8 : ('0'..'7');
protected DIGIT_10 : ('0'..'9');
protected DIGIT_16 : DIGIT_10 | ('a'..'f');


/* identifier */
IDENTIFIER
options {testLiterals = true;}
  : INITIAL (SUBSEQUENT)*;// | PECULIAR_IDENTIFIER;
LPAREN	:	'('	{ ((InputState)inputState).balance(RPAREN, true); } ;
RPAREN	:	')'	{ ((InputState)inputState).terminate(LPAREN); } ;
VECTOR_START :	"#("	{ ((InputState)inputState).balance(RPAREN, true); } ;
QUOTE : "'";
QUASIQUOTE : "`";
UNQUOTE : ",";
UNQUOTE_SPLICING : "@";

protected INITIAL : LETTER | SPECIAL_INITIAL;
protected LETTER : 'a'..'z';
protected SPECIAL_INITIAL :
    ('!'|'$'|'%'|'&'|'*'|'/'|':'|'<'|'='|'>'|'?'|'^'|'_'|'~');
protected SUBSEQUENT : INITIAL | DIGIT | SPECIAL_SUBSEQUENT;
protected DIGIT : '0'..'9';
protected SPECIAL_SUBSEQUENT : ('.'|'+'|'-'|'@');
//protected PECULIAR_IDENTIFIER : ('+'|'-');
