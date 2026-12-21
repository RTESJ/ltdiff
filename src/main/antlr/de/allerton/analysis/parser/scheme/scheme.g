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
    InputState inputState =
      new InputState(new java.io.InputStreamReader(s,
                       java.nio.charset.StandardCharsets.UTF_8));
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
  charVocabulary = '\u0003'..'\uFFFE' ;  // all of UTF-16 but EOF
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

// Any Unicode letter may start or continue an identifier, combining marks
// and digits may continue it.
protected INITIAL : LETTER | SPECIAL_INITIAL | U_LETTER;
protected LETTER : 'a'..'z';
protected SPECIAL_INITIAL :
    ('!'|'$'|'%'|'&'|'*'|'/'|':'|'<'|'='|'>'|'?'|'^'|'_'|'~');
protected SUBSEQUENT : INITIAL | DIGIT | SPECIAL_SUBSEQUENT | U_MARK;
protected DIGIT : '0'..'9';
protected SPECIAL_SUBSEQUENT : ('.'|'+'|'-'|'@');
//protected PECULIAR_IDENTIFIER : ('+'|'-');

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
