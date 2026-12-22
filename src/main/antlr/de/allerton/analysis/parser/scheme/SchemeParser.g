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
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/scheme/scheme.g.rca $
 * $Revision: 1.26 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:26 2009 $
 * $State: Released $
 */

/*
 * This is the parser for Scheme code.
 * @author Guido Malpohl (malpohl@gmx.de)
 */
parser grammar SchemeParser;

options
{
  tokenVocab = SchemeLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
}

@header
{
  package de.allerton.analysis.parser.scheme;

  import de.allerton.analysis.parser.scheme.lexer.SchemeLexer;
  import de.allerton.analysis.parser.scheme.symtab.*;
  import de.allerton.analysis.parser.Block;
  import de.allerton.analysis.parser.SourceStream;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenAdaptor;
  import de.allerton.analysis.parser.TokenParser;
  import de.allerton.analysis.suffix.Atom;

  import java.util.ArrayList;
  import java.io.InputStream;
  import java.io.IOException;
}

@members
{
  /**
   * The parser program.
   */
  SymbolTable _symbolTable;

  /**
   * This routine parses an input stream and returns the created AST.
   */
  public static TokenAST makeAST(InputStream s, SymbolTable sym)
    throws IOException, RecognitionException
  {
    SchemeLexer lexer = new SchemeLexer(new SourceStream(s, true));

    // Create a parser that reads from the scanner
    SchemeParser parser = new SchemeParser(new CommonTokenStream(lexer));
    parser.setTreeAdaptor(new TokenAdaptor(lexer.getComments()));
    parser.setSymbolTable(sym);

    // start parsing at the program rule
    TokenAST root = siblings(parser.program().getTree());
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

  private ArrayList<Token> definesForNextScope = new ArrayList<>();
  protected void defineInNextScope(Token token)
  {
    definesForNextScope.add(token);
  }

  protected void pushScope(Token token)
  {
    _symbolTable.pushScope((Atom)token);
    // System.err.println("newScope");
    if (definesForNextScope != null && definesForNextScope.size() > 0)
      {
        // System.err.println("Variables:");
        for (int i = 0, l = definesForNextScope.size(); i < l; i++)
          defineVariable(definesForNextScope.get(i));
        definesForNextScope.clear();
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

  protected Token findEnd(TokenAST token)
  {
    TokenAST tmp = null;
    if (token.getNextSibling() == null &&
        (tmp=(TokenAST)token.getFirstChild()) != null) token = tmp;
    while ((tmp=(TokenAST)token.getNextSibling()) != null) token=tmp;
    return token;
  }

  /**
   * The nesting depth of quasiquotations, for the syntactic predicate
   * of qqTemplate, which cannot see the parameter.
   */
  private int qqDepth;
}

// The tree of a rule is built as in ANTLR 2: an action that puts a new
// root above it, root_0 = TokenAST.tree(TYPE, "text", root_0), stands
// for #rule = #([TYPE, "text"], #rule).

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
        { root_0 = TokenAST.tree(INODE_FILE, "File", root_0); }
  ;

commandOrDefinition
  : ( (LPAREN BEGIN)=> LPAREN BEGIN (commandOrDefinition)* RPAREN
          { root_0 = TokenAST.tree(INODE_BLOCK, "Block", root_0); }
        | (LPAREN DEFINE)=> definition
        | (LPAREN DEFINE_SYNTAX)=> syntaxDefinition
        | command
        )
  ;

definition
@init
{ Token id = null;
  Token id2 = null; }
  : LPAREN DEFINE
        ( i=identifier { id = $i.t; defineVariable(id); } ex=expression[id]
        | begin=LPAREN i2=identifier { id2 = $i2.t; defineVariable(id2); }
          defFormals rp=RPAREN
          { pushScope($rp); }  b=body  { popScope(findEnd($b.tree)); }
        )
        end=RPAREN
        { root_0 = TokenAST.tree(INODE_DEFINE, "Define", root_0);
          if (id2 != null) defineBlock(id2, $begin, $end); }
  ;

defFormals
  : (i=identifier {defineInNextScope($i.t);} )*
        (DOT i2=identifier {defineInNextScope($i2.t);} )?    // variable???
  ;

syntaxDefinition
  : LPAREN DEFINE_SYNTAX i=identifier {defineVariable($i.t);}
        transformerSpec[$i.t] RPAREN
        { root_0 = TokenAST.tree(INODE_DEFINE_SYNTAX, "Define Syntax", root_0); }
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
@init { int saved = qqDepth; qqDepth = d; }
  : ( { qqDepth == 0 }? expression[null]
        | ( simpleDatum
          | (unquotation[qqDepth])=> unquotation[d]
          | listQqTemplate[d]
          | vectorQqTemplate[d]
          )
        )
  ;
  finally { qqDepth = saved; }

quasiquotation2 [int d] :
    ( BACKQUOTE qqTemplate[d] | LPAREN QUASIQUOTE qqTemplate[d] RPAREN)
        { root_0 = TokenAST.tree(INODE_QUASIQUOTE, "Quasiquotation", root_0); }
  ;

listQqTemplate [int d]
  : (BACKQUOTE | LPAREN QUASIQUOTE)=> quasiquotation2[d+1]
  | LPAREN ((qqTemplateOrSplice[d])+ (DOT qqTemplate[d])? )? RPAREN
  | TICK qqTemplate[d]
  ;

vectorQqTemplate [int d]
  : VECTOR_START (qqTemplateOrSplice[d])* RPAREN
        { root_0 = TokenAST.tree(INODE_VECTOR, "Vector (in Quasiquote)",
                                  root_0); }
  ;

unquotation [int d] :
    ( COMMA qqTemplate[d-1] | LPAREN UNQUOTE qqTemplate[d-1] RPAREN )
        { root_0 = TokenAST.tree(INODE_UNQUOTE, "Unquotation", root_0); }
  ;

qqTemplateOrSplice [int d] :
    (COMMA AT | LPAREN UNQUOTE_SPLICING)=> splicingUnquotation[d]
  | qqTemplate[d]
  ;

splicingUnquotation [int d] :
    ( COMMA AT qqTemplate[d-1] | LPAREN UNQUOTE_SPLICING qqTemplate[d-1] RPAREN )
        { root_0 = TokenAST.tree(INODE_UNQUOTE_SPLICING, "Unquote Splicing",
                                  root_0); }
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
  : i=identifier          {reference($i.t);} // 1
  | (literal)=> literal   // 2
  | (LPAREN (COND | CASE | AND | OR | LET | LETSTAR | LETREC | BEGIN | DO |
            DELAY | QUASIQUOTE)
        | BACKQUOTE )=>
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
        { root_0 = TokenAST.tree(INODE_CONSTANT, "Constant", root_0); }
  ;

quotation : (TICK datum | LPAREN QUOTE datum RPAREN)
        { root_0 = TokenAST.tree(INODE_QUOTATION, "Quotation", root_0); }
  ;

procedureCall : LPAREN operator (operand)* RPAREN
        { root_0 = TokenAST.tree(INODE_CALL, "Procedure Call", root_0); }
  ;
operator : expression[null] ;
operand : expression[null] ;

lambdaExpression[Token name]
  : begin=LPAREN lam=LAMBDA {pushScope($lam);} formals
        b=body end=RPAREN {popScope($end);}
        { root_0 = TokenAST.tree(INODE_LAMBDA, "Lambda Expression", root_0);
          if (name != null) defineBlock(name, $begin, $end); }
  ;
formals
  :
    LPAREN ((i=identifier { defineVariable($i.t); })+
          (DOT i2=identifier { defineVariable($i2.t); })? )? RPAREN
  | i3=identifier { defineVariable($i3.t); }
  ;
body : /* (definition)* */ sequence
        { root_0 = TokenAST.tree(INODE_BODY, "Body", root_0); }
  ;

sequence : ((LPAREN DEFINE)=> definition | command)+ ;
command : expression[null] ;

conditional : LPAREN IF test consequent alternate RPAREN
        { root_0 = TokenAST.tree(INODE_COND, "If Conditional", root_0); }
  ;
test : expression[null];
consequent : expression[null];
alternate : (expression[null])?;

assignment
  : LPAREN SET i=identifier {reference($i.t);} expression[null] RPAREN
        { root_0 = TokenAST.tree(INODE_SET, "Assignment", root_0); }
  ;

derivedExpression
@init
{ int type = -1;
  String name = null;
  int depth = 0; }
  :
        (LPAREN (COND | CASE | AND | OR | LET | LETSTAR | LETREC | BEGIN | DO |
            DELAY))=>
        LPAREN ( COND ((LPAREN ELSE)=> LPAREN ELSE sequence RPAREN | condClause)+
          { type = INODE_COND; name = "Cond Conditional"; }
        | CASE expression[null] (caseClause | LPAREN ELSE sequence RPAREN)+
          { type = INODE_COND; name = "Case Conditional"; }
        | AND (test)*
        | OR (test)*
        | let=LET (i=identifier {defineInNextScope($i.t);} )?
          LPAREN (bindingSpec[LET])* RPAREN {pushScope($let);}
          b1=body {popScope(findEnd($b1.tree));}
          { type = INODE_LET; name = "Let"; }
        | LETSTAR {depth = 0;} lp1=LPAREN
          ( bindingSpec[LETSTAR] {pushScope($lp1); depth++;} )* RPAREN b2=body
          { for (; depth>0; depth--) popScope(findEnd($b2.tree)); }
          { type = INODE_LETSTAR; name = "Let*"; }
        | LETREC lp2=LPAREN {pushScope($lp2);}
          (bindingSpec[LETREC])* RPAREN b3=body  {popScope(findEnd($b3.tree));}
          { type = INODE_LETREC; name = "Letrec"; }
        | BEGIN sequence
          { type = INODE_BLOCK; name = "Begin"; }
        | DO lp3=LPAREN {pushScope($lp3);} (iterationSpec)* RPAREN
          LPAREN test doResult rp3=RPAREN (c1=command)*
          // <command>* may be empty: then the scope ends with the test clause.
          { popScope($c1.tree != null ? findEnd($c1.tree) : $rp3); }
          { type = INODE_DO; name = "Do Iteration"; }
        | DELAY expression[null]
          { type = INODE_DELAY; name = "Delay"; }
        )
        RPAREN          { root_0 = TokenAST.tree(type, name, root_0); }
  | quasiquotation
  ;

condClause
  : LPAREN test ((ARROW)=> ARROW recipient | sequence)? RPAREN;
recipient : expression[null];
caseClause : LPAREN LPAREN (datum)* RPAREN sequence RPAREN;

bindingSpec [int letType]
  : begin=LPAREN i=identifier ex=expression[null] end=RPAREN
        { if (letType != LETREC) defineInNextScope($i.t);
          else defineVariable($i.t);
          defineBlock($i.t, $begin, $end);
        }
  ;

iterationSpec :
    LPAREN i=identifier {defineVariable($i.t);} init (step)? RPAREN; // TODO!!!
init : expression[null];
step : expression[null];
doResult : (sequence)?;

macroBlock :
        ( LPAREN LET_SYNTAX LPAREN (syntaxSpec)* rp=RPAREN
      {pushScope($rp);} body rp1=RPAREN {popScope($rp1);}
        | LPAREN LETREC_SYNTAX lp=LPAREN {pushScope($lp);} (syntaxSpecRec)* RPAREN
      body rp2=RPAREN {popScope($rp2);}
        )
        { root_0 = TokenAST.tree(INODE_MACRO_BLOCK, "LET_SYNTAX", root_0); }
  ;

syntaxSpec
  : begin=LPAREN i=identifier {defineInNextScope($i.t);} b=transformerSpec[null]
        end=RPAREN
        { defineBlock($i.t, $begin, $end); };

syntaxSpecRec
  : begin=LPAREN i=identifier {defineVariable($i.t);} b=transformerSpec[null]
        end=RPAREN
        { defineBlock($i.t, $begin, $end); };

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
  : begin=LPAREN syn=SYNTAX_RULES {pushScope($syn);}
        LPAREN (i=identifier {defineVariable($i.t);})* RPAREN (syntaxRule)*
        end=RPAREN
        {popScope($end);}
        { root_0 = TokenAST.tree(INODE_SYNTAX_RULES, "SyntaxRules", root_0);
          if (name != null) defineBlock(name, $begin, $end); }
  ;

syntaxRule
  : lp=LPAREN {pushScope($lp);} pattern template rp=RPAREN {popScope($rp);}
        { root_0 = TokenAST.tree(INODE_SYNTAX_RULE, "SyntaxRule", root_0); }
  ;

pattern
  : patternIdentifier[true]
  | LPAREN ( (pattern)+ (DOT pattern | ELLIPSIS)? )? RPAREN
  | VECTOR_START ( (pattern)+ (ELLIPSIS)? )? RPAREN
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
  | LPAREN ( (templateElement)+ (DOT template)? )? RPAREN
  | TICK LPAREN ( (templateElement)+ (DOT template)? )? RPAREN
  | VECTOR_START (templateElement)* RPAREN
  | templateDatum
  ;

templateElement
  : template (ELLIPSIS)?
  ;

templateDatum
  : patternDatum
  ;

patternIdentifier [boolean defining]
  : i=identifier {if (defining) defineVariable($i.t); else reference($i.t);}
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
  : ( BOOLEAN | NUMBER | CHARACTER | STRING)
        { root_0 = TokenAST.tree(INODE_CONSTANT, "Constant", root_0); }
  | identifier  // aka symbol
  ;

compoundDatum : list | vector;

list
  : LPAREN ( (datum)+ (DOT datum)? )? RPAREN
        { root_0 = TokenAST.tree(INODE_LIST, "List", root_0); }
  | abbrevPrefix datum
  ;

abbrevPrefix : TICK | BACKQUOTE | COMMA | COMMA AT;

vector
  : VECTOR_START (datum)* RPAREN
        { root_0 = TokenAST.tree(INODE_VECTOR, "Vector", root_0); }
  ;

///////////////////////////////////////////

syntacticKeyword returns [Token t]
  : k=expressionKeyword    { $t = $k.t; }
  | e=ELSE                 { $t = $e; }
  | a=ARROW                { $t = $a; }
  | d=DEFINE               { $t = $d; }
  | u1=UNQUOTE             { $t = $u1; }
  | u2=UNQUOTE_SPLICING    { $t = $u2; }
  ;

expressionKeyword returns [Token t]
  : q=QUOTE               { $t = $q; }
  | l=LAMBDA              { $t = $l; }
  | i=IF                  { $t = $i; }
  | s=SET                 { $t = $s; }
  | b=BEGIN               { $t = $b; }
  | c=COND                { $t = $c; }
  | a=AND                 { $t = $a; }
  | o=OR                  { $t = $o; }
  | c2=CASE               { $t = $c2; }
  | l1=LET                { $t = $l1; }
  | l2=LETSTAR            { $t = $l2; }
  | l3=LETREC             { $t = $l3; }
  | d=DO                  { $t = $d; }
  | d2=DELAY              { $t = $d2; }
  | q2=QUASIQUOTE         { $t = $q2; }
  ;

identifier returns [Token t]
  : ( id=IDENTIFIER { $t = $id; } | k=syntacticKeyword { $t = $k.t; } )
  ;
//    | ELSE | DEFINE | UNQUOTE | UNQUOTE_SPLICING | QUOTE | LAMBDA | IF | SET
//    | BEGIN | COND | AND | OR | CASE | LET | LETSTAR | LETREC | DO | DELAY
//    | QUASIQUOTE | LET_SYNTAX | LETREC_SYNTAX | SYNTAX_RULES | DEFINE_SYNTAX;
