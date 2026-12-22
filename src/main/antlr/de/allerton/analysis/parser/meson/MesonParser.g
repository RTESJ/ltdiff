/*
 * The parser for Meson build files, after the grammar in Meson's manual
 * (Syntax.md), as Meson 1.12 reads them.
 *
 * Blocks are delimited by keywords: if ... elif ... else ... endif,
 * foreach ... endforeach, and in Meson's own tests testcase ...
 * endtestcase.  The keyword that opens a block and the one that closes it
 * are children of the same node, as brackets are, so the difference
 * matches them as a pair (see MesonLexer).
 *
 * A statement ends at the end of its line, which is no token: the lexer
 * marks the last token of the line instead (lineEnded()).  Where a line
 * end decides, the parser asks for it: foo then (bar) on the next line are
 * two statements, not a call.  Elsewhere it takes a line end as white
 * space, so two statements on one line are no error here.
 */
parser grammar MesonParser;

options
{
  tokenVocab = MesonLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
}

@header
{
  package de.allerton.analysis.parser.meson;

  import de.allerton.analysis.parser.SourceStream;
  import de.allerton.analysis.parser.SymbolTable;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenAdaptor;
  import de.allerton.analysis.parser.TokenParser;
  import java.io.IOException;
  import java.io.InputStream;
}

@members
{
  /** The tree of the Meson build file s. */
  public static TokenAST makeAST(InputStream s, SymbolTable sym)
    throws IOException, RecognitionException
  {
    MesonLexer lexer = new MesonLexer(new SourceStream(s, false));
    MesonParser parser = new MesonParser(new CommonTokenStream(lexer));
    parser.setTreeAdaptor(new TokenAdaptor(lexer.getComments()));
    return siblings(parser.file().getTree());
  }

  /** Whether the last token ended its line, and so its statement. */
  private boolean lineEnded()
  {
    org.antlr.runtime.Token last = input.LT(-1);
    return last instanceof TokenAST && ((TokenAST)last).isTerminator();
  }

  /** Whether the next token is the identifier text. */
  private boolean isWord(String text)
  {
    return input.LA(1) == IDENT && text.equals(input.LT(1).getText());
  }

  /**
   * Whether a testcase block starts: testcase, and an identifier after it,
   * which cannot follow a variable called testcase.
   */
  private boolean isTestcase()
  {
    return isWord("testcase") && input.LA(2) == IDENT;
  }

  /**
   * Make the identifier token a keyword of type, which a closer token
   * balances, if it is not 0.
   */
  private static void keyword(org.antlr.runtime.Token token, int type,
                              int closer)
  {
    TokenAST keyword = (TokenAST)token;
    keyword.setType(type);
    if (closer != 0)
      {
        keyword.setBalanceType(closer);
        keyword.setGroupStart(true);
      }
  }

  /** Whether tree, the root of a rule, holds any token. */
  private boolean holdsTokens(TokenAST tree)
  {
    return adaptor.getChildCount(tree) > 0;
  }
}

// The tree of a rule is built as in ANTLR 2: an action that puts a new
// root above it, root_0 = TokenAST.tree(TYPE, "text", root_0), stands
// for #rule = #([TYPE, "text"], #rule).  The children the rule adds after
// such an action become children of the new root.

file
  :     ( statement )* EOF
        { if (holdsTokens(root_0))
            root_0 = TokenAST.tree(INODE_FILE, "file", root_0); }
  ;

// the statements of a block, up to the keyword that continues or ends it
block
  :     ( {!isWord("endtestcase")}?=> statement )*
        { if (holdsTokens(root_0))
            root_0 = TokenAST.tree(INODE_BLOCK, "block", root_0); }
  ;

statement
  :     ifStatement
  |     foreachStatement
  |     {isTestcase()}?=> testcaseStatement
  |     BREAK
  |     CONTINUE
  |     expressionStatement
  ;

ifStatement
  :     IF expression block
        ( elifClause )*
        ( elseClause )?
        ENDIF
        { root_0 = TokenAST.tree(INODE_IF, "if", root_0); }
  ;

elifClause
  :     ELIF expression block
        { root_0 = TokenAST.tree(INODE_ELIF, "elif", root_0); }
  ;

elseClause
  :     ELSE block
        { root_0 = TokenAST.tree(INODE_ELSE, "else", root_0); }
  ;

// foreach over an array, or over the keys and values of a dictionary
foreachStatement
  :     FOREACH IDENT ( COMMA IDENT )? COLON expression block ENDFOREACH
        { root_0 = TokenAST.tree(INODE_FOREACH, "foreach", root_0); }
  ;

// a test of Meson's own: testcase expect_error(...) ... endtestcase
testcaseStatement
  :     t=IDENT { keyword($t, TESTCASE, ENDTESTCASE); }
        expression block
        {isWord("endtestcase")}? e=IDENT { keyword($e, ENDTESTCASE, 0); }
        { root_0 = TokenAST.tree(INODE_TESTCASE, "testcase", root_0); }
  ;

expressionStatement
@init { boolean assignment = false; }
  :     expression
        ( ( ASSIGN | PLUS_ASSIGN ) expression { assignment = true; } )?
        { root_0 = assignment
            ? TokenAST.tree(INODE_ASSIGNMENT, "assignment", root_0)
            : TokenAST.tree(INODE_STATEMENT, "statement", root_0); }
  ;

expression
  :     conditionalExpression
  ;

conditionalExpression
  :     orExpression
        ( { root_0 = TokenAST.tree(INODE_CONDITIONAL, "conditional",
                                    root_0); }
          QUESTION expression COLON expression )?
  ;

orExpression
  :     andExpression
        ( { root_0 = TokenAST.tree(INODE_OR_EXPR, "or", root_0); }
          OR andExpression )*
  ;

andExpression
  :     equalityExpression
        ( { root_0 = TokenAST.tree(INODE_AND_EXPR, "and", root_0); }
          AND equalityExpression )*
  ;

equalityExpression
  :     relationalExpression
        ( { root_0 = TokenAST.tree(INODE_EQUALITY_EXPR, "equality",
                                    root_0); }
          ( EQUAL | NOT_EQUAL ) relationalExpression )*
  ;

// A not on the next line starts a statement of its own.
relationalExpression
  :     additiveExpression
        ( {!lineEnded()}?=>
          { root_0 = TokenAST.tree(INODE_RELATIONAL_EXPR, "relation",
                                    root_0); }
          ( LT | LE | GT | GE | IN | NOT IN ) additiveExpression )*
  ;

// A - on the next line starts a statement of its own.
additiveExpression
  :     multiplicativeExpression
        ( {!lineEnded()}?=>
          { root_0 = TokenAST.tree(INODE_ADD_EXPR, "add", root_0); }
          ( PLUS | MINUS ) multiplicativeExpression )*
  ;

multiplicativeExpression
  :     unaryExpression
        ( { root_0 = TokenAST.tree(INODE_MULT_EXPR, "multiply", root_0); }
          ( STAR | SLASH | PERCENT ) unaryExpression )*
  ;

unaryExpression
  :     ( NOT | MINUS ) unaryExpression
        { root_0 = TokenAST.tree(INODE_UNARY_EXPR, "unary", root_0); }
  |     postfixExpression
  ;

// A ( or [ on the next line starts a statement of its own.
postfixExpression
  :     primaryExpression
        ( {!lineEnded()}?=>
          { root_0 = TokenAST.tree(INODE_CALL, "call", root_0); }
          arguments
        | {!lineEnded()}?=>
          { root_0 = TokenAST.tree(INODE_INDEX, "index", root_0); }
          LBRACK expression RBRACK
        | { root_0 = TokenAST.tree(INODE_METHOD, "method", root_0); }
          DOT IDENT
        )*
  ;

primaryExpression
@init { boolean parenthesized = false; }
  :     ( IDENT
        | NUMBER
        | STRING
        | TRUE
        | FALSE
        | array
        | dictionary
        | LPAREN expression RPAREN { parenthesized = true; }
        )
        { if (parenthesized)
            root_0 = TokenAST.tree(INODE_PAREN_EXPR, "parentheses", root_0); }
  ;

// the arguments of a call, positional and then keyword ones; a comma may
// follow the last
arguments
  :     LPAREN
        ( argument ( COMMA argument )* ( COMMA )? )?
        RPAREN
        { root_0 = TokenAST.tree(INODE_ARGUMENTS, "arguments", root_0); }
  ;

argument
  :     ( IDENT COLON )=> IDENT COLON expression
        { root_0 = TokenAST.tree(INODE_KEYWORD_ARGUMENT, "keyword", root_0); }
  |     expression
  ;

array
  :     LBRACK
        ( expression ( COMMA expression )* ( COMMA )? )?
        RBRACK
        { root_0 = TokenAST.tree(INODE_ARRAY, "array", root_0); }
  ;

dictionary
  :     LCURLY
        ( keyValue ( COMMA keyValue )* ( COMMA )? )?
        RCURLY
        { root_0 = TokenAST.tree(INODE_DICTIONARY, "dictionary", root_0); }
  ;

keyValue
  :     expression COLON expression
        { root_0 = TokenAST.tree(INODE_KEY_VALUE, "entry", root_0); }
  ;
