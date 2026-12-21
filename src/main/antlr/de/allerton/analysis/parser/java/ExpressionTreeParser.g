/** An expression parser for the "special" Java Grammar.
 * @author Guido Malpohl (malpohl@gmx.de)
 */

/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/expressionTree.g.rca $
 * $Revision: 1.10 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:24 2009 $
 * $State: Released $
 */

// It walks the expression trees the JavaParser makes, to mark the
// references whose value is used.  Errors are not reported: they end the
// walk with a RecognitionException.

tree grammar ExpressionTreeParser;

options
{
  tokenVocab = JavaLexer;
  ASTLabelType = TokenAST;
}

@header
{
  package de.allerton.analysis.parser.java;

  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenAdaptor;
  import de.allerton.analysis.parser.java.symtab.*;

  import java.util.Enumeration;
  import java.util.NoSuchElementException;
  import java.util.Vector;
}

@members
{
  private SymbolTable table;

  /** A walker for the expressions of the table. */
  public ExpressionTreeParser(SymbolTable table)
  {
    this((TreeNodeStream)null);
    this.table = table;
  }

  /** Walk the expression tree. */
  public void walk(TokenAST tree, boolean rhs) throws RecognitionException
  {
    setTreeNodeStream(new BufferedTreeNodeStream(new TokenAdaptor(), tree));
    expression(rhs);
  }

  /** No recovery: an error ends the walk. */
  public Object recoverFromMismatchedSet(IntStream input,
                                         RecognitionException e,
                                         BitSet follow)
    throws RecognitionException
  {
    throw e;
  }

  // additional methods:

  private MethodDef lookupMethod(TokenAST token) {
    Reference ref = (Reference)table.lookupRef(token);
    Definition def = null;
    if (ref != null &&
        (def=(Definition)ref.getDefinition()) instanceof MethodDef)
      return (MethodDef)def;
    else
      return null;
  }

  private boolean[] finalParameters(TokenAST token) {
    MethodDef method = lookupMethod(token);
    if (method == null) return null;
    Object[] params = method.getParameters(table);
    if (params == null) return null;
    else
      {
        boolean[] declFinal = new boolean[params.length];
        for (int i=params.length-1; i>=0; i--) {
          if (params[i] instanceof VariableDef) {
            Modifiers mods;
            if ((mods=((VariableDef)params[i]).getModifiers()) != null) {
              declFinal[i] = mods.isFinal();
            }
            // special rule for primitive parameters:
            if (((VariableDef)params[i]).getType()
                instanceof PrimitiveDef) {
              declFinal[i] = true;
            }
          } else
            declFinal[i] = false;
        }
        return declFinal;
      }
  }

  private boolean getFinal(boolean[] declFinal, int index) {
    return ((declFinal == null || declFinal.length <= index) ?
            false : declFinal[index]);
  }

  private void setPureReference(TokenAST token) {
    Reference ref = (Reference)table.lookupRef(token);
    if (ref == null) return;
    ref.setPureReference(true);
  }
}

@rulecatch
{
  catch (RecognitionException e)
    {
      throw e;
    }
}

//
expression [boolean rhs]
        :       ^(INODE_EXPRESSION expression_content[rhs])
        |       expression_content[rhs]
        ;

parameterList [TokenAST method]
@init
{ boolean[] declFinal = null;
  int i = 0;
}
        :       ^(INODE_PARAMETER_LIST
                { declFinal = finalParameters(method); i=0; }
                expression[getFinal(declFinal,i)]
                (COMMA {i++;} expression[getFinal(declFinal,i)])* )
        |       /* nothing */
        ;

expression_content [boolean rhs]
        :       ^(INODE_ASSIGNMENT_EXPR assignmentExpression[rhs])
        |       ^(INODE_COND_TEST_EXPR conditionalExpression)
        |       ^(INODE_LOGICAL_EXPR logicalExpression)
        |       ^(INODE_INCL_OR_EXPR inclusiveOrExpression)
        |       ^(INODE_EXCL_OR_EXPR exclusiveOrExpression)
        |       ^(INODE_AND_EXPR andExpression)
        |       ^(INODE_EQUAL_EXPR equalityExpression)
        |       ^(INODE_REL_EXPR relationalExpression)
        |       ^(INODE_INSTANCE_EXPR instanceExpression)
        |       ^(INODE_SHIFT_EXPR shiftExpression[rhs])
        |       ^(INODE_ADD_EXPR additiveExpression)
        |       ^(INODE_MULT_EXPR multiplicativeExpression)
        |       ^(INODE_UNARY_EXPR unaryExpression)
        |       unaryExpressionNotPlusMinus
        |       ^(INODE_POSTFIX_EXPR postfixExpression[rhs])
        |       ^(INODE_NEW_EXPR newExpression)
        |       ^(INODE_CONSTANT constant)
        |       identifier[rhs]

        |       LITERAL_this | LITERAL_null | LITERAL_super | constant
        |       ^(INODE_PRIMARY_EXPR primaryExpression[rhs])

                // The expressions of the body of a lambda or of a switch
                // expression are walked on their own.
        |       ^(INODE_LAMBDA .*)
        |       ^(INODE_SWITCH_EXPR .*)
        |       ^(INODE_METHOD_REF .*)

                // a type the parser refers to, such as a type argument
        |       typeSpec
        ;

// assignment expression (level 13)
assignmentExpression [boolean rhs]
        :       expression[false]
                (       ASSIGN
                |       PLUS_ASSIGN
                |       MINUS_ASSIGN
                |       STAR_ASSIGN
                |       DIV_ASSIGN
                |       MOD_ASSIGN
                |       SR_ASSIGN
                |       BSR_ASSIGN
                |       SL_ASSIGN
                |       BAND_ASSIGN
                |       BXOR_ASSIGN
                |       BOR_ASSIGN
                )
                expression[rhs]
        ;


// conditional test (level 12)
conditionalExpression
        :       expression[true] QUESTION expression[true] COLON expression[true]
        ;


// logical or (||)  (level 11)
// logical and (&&)  (level 10)
logicalExpression
        :       expression[true] ((LOR | LAND) expression[true])*
        ;


// bitwise or non-short-circuiting or (|)  (level 9)
inclusiveOrExpression
        :       expression[true] (BOR expression[true])*
        ;


// exclusive or (^)  (level 8)
exclusiveOrExpression
        :       expression[true] (BXOR expression[true])*
        ;


// bitwise or non-short-circuiting and (&)  (level 7)
andExpression
        :       expression[true] (BAND equalityExpression)*
        ;


// equality/inequality (==/!=) (level 6)
equalityExpression
        :       expression[true] ( (NOT_EQUAL | EQUAL) expression[true])*
        ;


// boolean relational expressions (level 5)
relationalExpression
        :       expression[true] ( ( LT | GT | LE | GE ) expression[true] )*
        ;
instanceExpression
        :       expression[true] LITERAL_instanceof
                ( typeSpec | ^(INODE_PATTERN .*) )
        ;


// A type specification is a type name with possible brackets afterwards
//   (which would make it an array type).  The type arguments and
//   annotations in it are walked on their own.
typeSpec
        :       ^(INODE_TYPE typePart+)
        ;

typePart
        :       identifier[true]
        |       builtInType
        |       ^(INODE_TYPE_ARGUMENTS .*)
        |       ^(INODE_ANNOTATION .*)
        |       DOT | IDENT | LBRACK | RBRACK
        ;

// A type name. which is either a (possibly qualified) class name or
// a primitive (builtin) type
type returns [TokenAST lastID]
        :       i=identifier[true] { $lastID = $i.lastID; }
        |       builtInType
        ;

// A class type specification is a class type with possible brackets afterwards
//   (which would make it an array type).
classTypeSpec
        :       identifier[true] (LBRACK RBRACK)*
        ;

// A builtin type specification is a builtin type with possible brackets
// afterwards (which would make it an array type).
builtInTypeSpec
        :       builtInType (LBRACK RBRACK)*
        ;

// The primitive types.
builtInType
        :       LITERAL_void | LITERAL_boolean | LITERAL_byte | LITERAL_char
        |       LITERAL_short | LITERAL_int | LITERAL_float | LITERAL_long
        |       LITERAL_double
        ;

// A (possibly-qualified) java identifier.  We start with the first IDENT
// and expand its name by adding dots and following IDENTS
identifier [boolean rhs] returns [TokenAST lastID]
@init
{ Vector names = new Vector();
}
        :       ^(INODE_NAME id1=IDENT { names.addElement($id1); $lastID=$id1; }
                        (DOT id2=IDENT     { names.addElement($id2); $lastID=$id2; }
                        )*
                )
                { for (Enumeration elements = names.elements(); elements.hasMoreElements();) {
                    TokenAST token = (TokenAST)elements.nextElement();
                    if (elements.hasMoreElements() || rhs)
                      setPureReference(token);
                  }
                }
        ;



// bit shift expressions (level 4)
shiftExpression [boolean rhs]
        :       expression[false] ( (SL | SR | BSR) expression[true])*
        ;


// binary addition/subtraction (level 3)
additiveExpression
        :       expression[true] ( (PLUS | MINUS) expression[true])*
        ;


// multiplication/division/modulo (level 2)
multiplicativeExpression
        :       expression[true] ( (STAR | DIV | MOD ) expression[true])*
        ;

unaryExpression
        :       INC expression[false]
        |       DEC expression[false]
        |       MINUS expression[true]
        |       PLUS expression[true]
        ;

unaryExpressionNotPlusMinus
        :       BNOT expression[true]
        |       LNOT expression[true]
        |       ^(INODE_CAST_EXPR LPAREN ( typePart | BAND )+ RPAREN
                        expression[true])
        ;

// qualified names, array expressions, method invocation, post inc/dec
postfixExpression [boolean rhs]
@init
{ Vector names = new Vector();
  boolean method = false;
  TokenAST tmp = null;
}
  :     ( ^(INODE_PRIMARY_EXPR primaryExpression[rhs])
        | primaryExpression[rhs]
        | ^(INODE_NAME id1=IDENT)               { names.addElement($id1); }
        )
        // start with a primary
        (                                       { method = false; }
          (     // qualified id (id.id.id.id...) -- build the name
                DOT
                ( ( ^(INODE_TYPE_ARGUMENTS .*) )?
                  id2=IDENT                         { names.addElement($id2); }
                | LITERAL_this                      { names.addElement(null); }
                | LITERAL_class                     { names.addElement(null); }
                | ^(INODE_NEW_EXPR newExpression)   { names.addElement(null); }
                | LITERAL_super                     { names.addElement(null); }
                )

                // an array indexing operation
          |     (LBRACK (expression[false])? RBRACK)
          |     { try { tmp = (TokenAST)names.lastElement(); }
                  catch(NoSuchElementException e) {}
                }
                LPAREN parameterList[tmp] RPAREN         { method = true; }
          )
        )*

        // possibly add on a post-increment or post-decrement.
        // allows INC/DEC on too much, but semantics can check
        ( (INC | DEC)                           { rhs = false; }
          )?

        { for (Enumeration elements = names.elements(); elements.hasMoreElements();) {
            TokenAST token = (TokenAST)elements.nextElement();
            if (token!= null && (elements.hasMoreElements() || rhs || method))
              setPureReference(token);
          }
        }
  ;

// the basic element of an expression
primaryExpression [boolean rhs]
        :       ^(INODE_NEW_EXPR newExpression)
        |       ^(INODE_CONSTANT constant)
        |       LITERAL_super
        |       LITERAL_this
        |       LITERAL_null
        |       LPAREN expression[rhs] RPAREN
        |       builtInType ( LBRACK RBRACK )* DOT LITERAL_class
        |       ^(INODE_SWITCH_EXPR .*)
        ;

// The class block of an anonymous class is not walked, nor are type
// arguments and annotations.
newExpression
        :       LITERAL_new ( ^(INODE_TYPE_ARGUMENTS .*) )?
                ( ^(INODE_ANNOTATION .*) )* t=type
                ( ^(INODE_TYPE_ARGUMENTS .*) | ^(INODE_ANNOTATION .*) | DOT | IDENT )*
                (       LPAREN parameterList[$t.lastID] RPAREN
                        ( ^(INODE_BLOCK .*) )?

                        //java 1.1
                        // Note: This will allow bad constructs like
                        //    new int[4][][3] {exp,exp}.
                        //    There needs to be a semantic check here...
                        // to make sure:
                        //   a) [ expr ] and [ ] are not mixed
                        //   b) [ expr ] and an init are not used together

                |       newArrayDeclarator ( ^(INODE_ARRAY_INITIALIZER arrayInitializer) )?
                )
        ;

newArrayDeclarator
        :       ( ( ^(INODE_ANNOTATION .*) )* LBRACK (expression[true])? RBRACK )+
        ;

// This is an initializer used to set up an array.
arrayInitializer
        :       LCURLY
                (initializer ( COMMA (initializer)? )* )?
                RCURLY
        ;


// The two "things" that can initialize an array element are an expression
//   and another (nested) array initializer.
initializer
        :       expression[true]
        |       ^(INODE_ARRAY_INITIALIZER arrayInitializer)
        ;

constant
        :       NUM_INT | CHAR_LITERAL | STRING_LITERAL | NUM_FLOAT | LITERAL_true
        |       LITERAL_false
        ;


////// THE END //////////////////
