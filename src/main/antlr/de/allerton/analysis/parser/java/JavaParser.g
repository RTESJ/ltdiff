/**********************************************************************
 *                                                                    *
 * This file is part of James J. Hunt's Doctoral Thesis.                *
 *                                                                      *
 * Any usage without the permission of the author is prohibitted.     *
 *                                                                      *
 * Copyright 1997--2001 by James J. Hunt                                *
 * Hallesche Allee 11, D-76139 Karlsruhe, Germany                       *
 *                                                                      *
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
 * changed to: Java 25 Grammar, with what came since Java 1.4: assert,
 * generics, enums, annotations, the enhanced for, varargs, static and
 * module imports, try with resources, multi-catch, lambdas, method
 * references, modules, var, switch expressions and rules, yield, text
 * blocks, records, sealed classes, patterns and compact source files.
 *
 * Contributing authors:
 *              John Mitchell           johnm@non.net
 *              Terence Parr            parrt@magelang.com
 *              John Lilley                     jlilley@empathy.com
 *              Scott Stanchfield       thetick@magelang.com
 *              Markus Mohnen       mohnen@informatik.rwth-aachen.de
 *              Peter Williams          pwilliams@netdynamics.com
 *
 * Version 1.00 December 9, 1997 -- initial release
 * Version 1.01 December 10, 1997
 *              fixed bug in octal def (0..7 not 0..8)
 * Version 1.10 August 1998 (parrt)
 *              added tree construction
 *              fixed definition of WS,comments for mac,pc,unix newlines
 *              added unary plus
 * Version 1.11 (Nov 20, 1998)
 *              Added "shutup" option to turn off last ambig warning.
 *              Fixed inner class def to allow named class defs as statements
 *              synchronized requires compound not simple statement
 *              add [] after builtInType DOT class in primaryExpression
 *              "const" is reserved but not valid..removed from modifiers
 *
 * Version 1.12 (Feb 2, 1999)
 *              Changed LITERAL_xxx to xxx in tree grammar.
 *              Updated java.g to use tokens {...} now for 2.6.0 (new feature).
 *
 * Version 1.13 (Apr 23, 1999)
 *              Didn't have (stat)? for else clause in tree parser.
 *              Didn't gen ASTs for interface extends.  Updated tree parser too.
 *              Updated to 2.6.0.
 * Version 1.14 (Jun 20, 1999)
 *              Allowed final/abstract on local classes.
 *              Removed local interfaces from methods
 *              Put instanceof precedence where it belongs...in relationalExpr
 *                      It also had expr not type as arg; fixed it.
 *              Missing ! on SEMI in classBlock
 *              fixed: (expr)+"string" was parsed incorrectly (+as unary plus).
 *              fixed: didn't like Object[].class in parser or tree parser
 *
 * This grammar is in the PUBLIC DOMAIN
 */

parser grammar JavaParser;

// Every token the lexer passes on is in the tree, in the order of the
// source, brackets and parentheses included: the tree is what the
// differencer compares.  The only tokens the parser makes are those of a
// shift, ">>" or ">>>", and of their assignments, which the lexer passes on
// as one GT for every '>', so that a '>' of a shift can also close type
// arguments, as in List<List<String>>.
//
// The parser backtracks where a decision needs more than LL(*), as the
// many contextual keywords since Java 9 do.  Actions are not run while it
// backtracks, so only predicates may look at the input there.

options
{
  tokenVocab = JavaLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
  backtrack = true;
  memoize = true;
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
  import de.allerton.analysis.parser.java.lexer.JavaLexer;
  import de.allerton.analysis.parser.java.symtab.*;
  import de.allerton.analysis.suffix.Atom;

  import java.io.IOException;
  import java.io.InputStream;
  import java.util.ArrayList;
}

@members
{
  private SymbolTable _symbolTable;
  private boolean _savingExpression = false;
  /** Whether the members of a compact source file have a class. */
  private boolean _implicitClass = false;

  // The arguments of a rule that its caller parsed, such as the modifiers
  // of a definition.  The predicates of a backtracking parser call rules
  // as their alternatives do, but cannot refer to the labels and local
  // variables of these, so their arguments are passed in these.
  private Modifiers _mods;
  private Reference _type;
  private Token _name;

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
  // Input Tests:          //
  ///////////////////////////

  /** Whether the k-th token ahead is the identifier word. */
  private boolean isWord(int k, String word)
  {
    return input.LA(k) == IDENT && word.equals(input.LT(k).getText());
  }

  /** Whether a record declaration starts at the k-th token ahead. */
  private boolean isRecord(int k)
  {
    return isWord(k, "record") && input.LA(k + 1) == IDENT &&
      (input.LA(k + 2) == LPAREN || input.LA(k + 2) == LT);
  }

  /**
   * Whether a yield statement comes next, rather than an expression of a
   * variable named yield.
   */
  private boolean isYield()
  {
    if (!isWord(1, "yield")) return false;
    switch (input.LA(2))
      {
      case ASSIGN: case PLUS_ASSIGN: case MINUS_ASSIGN: case STAR_ASSIGN:
      case DIV_ASSIGN: case MOD_ASSIGN: case SL_ASSIGN: case BAND_ASSIGN:
      case BXOR_ASSIGN: case BOR_ASSIGN: case GT: case DOT: case LBRACK:
      case SEMI: case COLON: case COLONCOLON: case ARROW: case INC: case DEC:
        return false;
      default:
        return true;
      }
  }

  /**
   * Whether a module declaration comes next: annotations, then "open
   * module" or "module" and a name.
   */
  private boolean isModuleStart()
  {
    int k = 1;
    while (input.LA(k) == AT)           // skip an annotation
      {
        k++;
        while (input.LA(k) == IDENT && input.LA(k + 1) == DOT) k += 2;
        if (input.LA(k) != IDENT) return false;
        k++;
        if (input.LA(k) == LPAREN)
          {
            int depth = 0;
            do
              {
                int type = input.LA(k++);
                if (type == LPAREN) depth++;
                else if (type == RPAREN) depth--;
                else if (type == Token.EOF) return false;
              }
            while (depth > 0);
          }
      }
    if (isWord(k, "open")) k++;
    return isWord(k, "module") && input.LA(k + 1) == IDENT;
  }

  /** Whether a modifier, or an annotation, comes next. */
  private boolean isModifier()
  {
    switch (input.LA(1))
      {
      case LITERAL_private: case LITERAL_public: case LITERAL_protected:
      case LITERAL_static: case LITERAL_transient: case LITERAL_final:
      case LITERAL_abstract: case LITERAL_native: case LITERAL_threadsafe:
      case LITERAL_synchronized: case LITERAL_volatile: case LITERAL_strictfp:
      case LITERAL_non_sealed:
        return true;
      case LITERAL_default:     // not a label of a switch
        return input.LA(2) != COLON && input.LA(2) != ARROW;
      case IDENT:
        return isWord(1, "sealed");
      case AT:                  // not an annotation type definition
        return input.LA(2) != LITERAL_interface;
      default:
        return false;
      }
  }

  ///////////////////////////
  // Tree Building:        //
  ///////////////////////////

  /** One token of type for the tokens of an operator, such as ">>". */
  private TokenAST merge(int type, Token... parts)
  {
    StringBuilder text = new StringBuilder();
    for (Token part : parts) text.append(part.getText());
    TokenAST first = (TokenAST)parts[0];
    TokenAST token = new TokenAST(type, text.toString());
    token.setPosition(first.getPosition());
    token.setLine(first.getLine());
    token.setColumn(first.getColumn());
    // The parts are not in the tree, but lead to it, so that a rule that
    // fails keeps the token for them; see TokenAdaptor.errorNode.
    for (Token part : parts) ((TokenAST)part).setParent(token);
    return token;
  }

  /** The type ref, or null for the "var" of an inferred type. */
  private static Reference typeRef(Reference ref)
  {
    if (ref != null && ref.getNextScope() == null &&
        ref.getDimension() == 0 && "var".equals(ref.getName()))
      return null;
    return ref;
  }

  /** list with param, a parameter, or with nothing for null. */
  private static ArrayList<Definition> addParameter(ArrayList<Definition> list,
                                                    Definition param)
  {
    if (param == null) return list;
    if (list == null) list = new ArrayList<>();
    list.add(param);
    return list;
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

  /** The names of a static or module import are pure references. */
  public void pureReference(Reference ref) {
    for (Reference scope = ref; scope != null; scope = scope.getNextScope())
      scope.setPureReference(true);
  }

  public void defineClass(Token name, Reference superClass,
                          ArrayList<Reference> interfacesV, Modifiers mods) {
    Object[] interfaces = (interfacesV != null) ? interfacesV.toArray() : null;
    _symbolTable.defineClass((Atom)name, superClass, interfaces, mods);
    //System.err.println("CLASS: " + name.getText() +
    //                   (superClass != null ? ", sup: " + superClass:"") +
    //           (interfaces != null ? ", int: " + interfaces:""));
  }

  /**
   * The fields and methods of a compact source file, of Java 25, are
   * members of a class without name.
   */
  public void implicitClass() {
    if (_implicitClass) return;
    _implicitClass = true;
    defineClass(null, null, null, new Modifiers());
  }

  public void defineInterface(Token name, ArrayList<Reference> extV,
                              Modifiers mods) {
    if (name == null) return;
    Object[] ext = (extV != null) ? extV.toArray() : null;
    _symbolTable.defineInterface((Atom)name, ext, mods);
    //System.err.println("Interface: "+name.getText());
  }

  public void defineMethod(Token name, Reference type,
                           ArrayList<Definition> paramV,
                           ArrayList<Reference> exceptV, Modifiers mods) {
    Object[] param = (paramV != null) ? paramV.toArray() : null;
    Object[] except = (exceptV != null) ? exceptV.toArray() : null;
    _symbolTable.defineMethod((Atom)name, type, param, except,mods);
    //System.err.println("Method: "+name.getText()+"(type:"+
    //           (type==null?"null":type.toString())+
    //           ",param:"+param+",except:"+except+")");
  }

  public void defineBlock(Token tok) {
    _symbolTable.defineBlock((Atom)tok);
    //System.err.println("Block");
  }

  // After a syntax error in it, a rule goes on without the name it lacks:
  // the name is null, and so nothing is defined or referenced.  The
  // unnamed variable "_" of Java 22 is not defined either.

  public void defineVariable(Token name, Reference type, Modifiers mods) {
    if (name == null || name.getText().equals("_")) return;
    _symbolTable.defineVariable((Atom)name, type, mods);
    //System.err.println("Variable: "+name.getText()+" type: "+
    //           type.getText());
  }

  /** A component of a record: its name and type. */
  record Component(Token name, Reference type) { }

  /** The components of a record, which are its fields. */
  public void defineComponents(ArrayList<Component> components) {
    if (components == null) return;
    for (Component component : components)
      {
        defineVariable(component.name(), component.type(),
                       new Modifiers(MOD_PRIVATE | MOD_FINAL));
      }
  }

  /** The implicit accessor methods of the components of a record. */
  public void defineAccessors() {
    _symbolTable.defineAccessors();
  }

  public Definition defineParameter(Token name, Reference type,
                                    boolean isFinal) {
    if (name != null && name.getText().equals("_")) return null;
    return _symbolTable.defineParameter((Atom)name, type, isFinal);
  }

  /**
   * The scopes of the variables of patterns, innermost first: the token
   * of the statement or switch label they are in, the scope current at it,
   * and whether a block for them was opened.  The block is only opened for
   * a pattern, so that other statements keep their scopes.
   */
  private final java.util.ArrayDeque<Object[]> _patternScopes =
    new java.util.ArrayDeque<>();

  public void openPatternScope(Token owner) {
    _patternScopes.push(new Object[] { owner, _symbolTable.currentScope(),
                                       Boolean.FALSE });
  }

  public void closePatternScope() {
    Object[] scope = _patternScopes.poll();
    if (scope != null && scope[2] == Boolean.TRUE) popScope();
  }

  /** The variable of a pattern is in the scope of its statement. */
  public void definePatternVariable(Token name, Reference type,
                                    Modifiers mods) {
    Object[] scope = _patternScopes.peek();
    if (name != null && scope != null && scope[2] == Boolean.FALSE &&
        scope[1] == _symbolTable.currentScope())
      {
        defineBlock((Token)scope[0]);
        scope[2] = Boolean.TRUE;
      }
    defineVariable(name, type, mods);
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

  /**
   * The type parameters of a generic class, interface, record, method or
   * constructor are defined in its scope, and so are the references in
   * its header, though they come before it is defined.
   */
  public void beginTypeParameters() {
    _symbolTable.beginTypeParameters();
  }

  public void defineTypeParameter(Token name, ArrayList<Reference> bounds) {
    if (name == null) return;
    _symbolTable.defineTypeParameter((Atom)name,
                                     bounds != null ? bounds.toArray() : null);
  }

  /** bounds with bound, a bound of a type parameter, if there is one. */
  private static ArrayList<Reference> addBound(ArrayList<Reference> bounds,
                                              Reference bound) {
    if (bound == null) return bounds;
    if (bounds == null) bounds = new ArrayList<>();
    bounds.add(bound);
    return bounds;
  }

  public void reference(TokenAST ref) {
    if (ref == null) return;
    _symbolTable.reference(ref);
    //System.err.println("Reference: ");
  }

  /**
   * The type tree of a type nothing else resolves, such as a type
   * argument, is resolved as an expression is.
   */
  public void typeReference(TokenAST type) {
    reference(type);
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
  :     //A compilation unit starts with an optional package definition
        ( (packageStart)=> packageDefinition )?

        // Next we have a series of zero or more import statements
        ( importDefinition )*

        // Wrapping things up with a module declaration, or any number of
        // class or interface definitions, or the fields and methods of a
        // compact source file
        (       {isModuleStart()}?=> moduleDeclaration
        |       ( topLevelDefinition )*
        )

        EOF
        { if (_implicitClass) popScope();
          root_0 = TokenAST.tree(INODE_FILE, "compilationUnit", root_0);
        }
  ;

// The start of a package statement, which may be annotated
packageStart
  :     ( annotation )* LITERAL_package
  ;

// Package statement: "package" followed by an identifier.
packageDefinition
  :     ( annotation )* LITERAL_package id=identifier SEMI
        { root_0 = TokenAST.tree(INODE_MODULE, "packageDef", root_0);
          definePackage($id.ref);
        }
  ;


// Import statement: import followed by a package or class name, or since
// Java 5 a static import of members, or since Java 25 a module import
importDefinition
@init { boolean members = false; }
  :     LITERAL_import
        (       LITERAL_static { members = true; }
        |       {isWord(1, "module") && input.LA(2) == IDENT}?=> IDENT
                { members = true; }
        )?
        id=identifierStar SEMI
        { root_0 = TokenAST.tree(INODE_IMPORT, "importDefinition", root_0);
          if (members) pureReference($id.ref);
          else addImport($id.ref);
        }
  ;

// A definition in a file is a type definition, or a field or method of a
// compact source file.
topLevelDefinition
  :     (modifiers typeDefinitionStart)=> objectDefinition
  |     SEMI
  |     { implicitClass(); } field
  ;

// A type definition in a file is a class, interface, enum, record or
// annotation type definition.
objectDefinition
  :     m=modifiers { _mods = $m.mods; } typeDefinition[_mods]
        { root_0 = TokenAST.tree(INODE_CLASS, "objectDef", root_0); }
  ;

// The token after the modifiers of a type definition
typeDefinitionStart
  :     LITERAL_class
  |     LITERAL_interface
  |     LITERAL_enum
  |     AT LITERAL_interface
  |     {isRecord(1)}? IDENT
  ;

typeDefinition [Modifiers mods]
  :     classDefinition[mods]
  |     interfaceDefinition[mods]
  |     enumDefinition[mods]
  |     annotationTypeDefinition[mods]
  |     {isRecord(1)}?=> recordDefinition[mods]
  ;


// A module declaration, of Java 9, is all of a module-info.java:
// "open module" or "module", which isModuleStart() tells, and its name.
// Its directives, such as "requires transitive a.b;" or "provides a.B
// with c.D;", are words, names and commas.
moduleDeclaration
  :     ( annotation )* IDENT ( IDENT )? identifier
        LCURLY ( moduleDirective )* RCURLY
        { root_0 = TokenAST.tree(INODE_MODULE, "moduleDef", root_0); }
  ;

moduleDirective
  :     IDENT ( IDENT | LITERAL_static | DOT | COMMA )* SEMI
        { root_0 = TokenAST.tree(INODE_STATEMENT, "moduleDirective", root_0); }
  ;


// A declaration is the creation of a reference or primitive-type variable
//  Create a separate Type/Var tree for each var in the var list.
declaration
  :     m=modifiers t=typeSpec
        { _type = typeRef($t.ref); }
        variableDefinitions[null, _type]
        { root_0 = TokenAST.tree(INODE_VARIABLE, "declaration", root_0); }
  ;

// A list of zero or more modifiers.  We could have used (modifier)* in
//   place of a call to modifiers, but I thought it was a good idea to keep
//   this rule separate so they can easily be collected in a list if
//   someone so desires
modifiers returns [Modifiers mods]
@init { $mods = new Modifiers(); }
  :
        (       ( {isModifier()}?=> f=modifier { $mods.setModifier($f.flag); } )+
          { root_0 = TokenAST.tree(INODE_QUALIFIERS, "modifiers", root_0); }
        )?
  ;


// modifiers for Java classes, interfaces, class/instance vars and methods,
// and annotations, which are modifiers too.  Whether one comes next,
// isModifier() decides, which the loop of modifiers asks: the predicates
// of a backtracking parser would not ask modifier.
modifier returns [int flag]
@init { $flag = MOD_DEFAULT; }
  :     LITERAL_private          { $flag = MOD_PRIVATE; }
  |     LITERAL_public           { $flag = MOD_PUBLIC; }
  |     LITERAL_protected        { $flag = MOD_PROTECTED; }
  |     LITERAL_static           { $flag = MOD_STATIC; }
  |     LITERAL_transient
  |     LITERAL_final            { $flag = MOD_FINAL; }
  |     LITERAL_abstract
  |     LITERAL_native
  |     LITERAL_threadsafe
  |     LITERAL_synchronized
    //  |       "const"                 // reserved word; leave out
  |     LITERAL_volatile
  |     LITERAL_strictfp
  |     LITERAL_default         // a default method of an interface
  |     IDENT                   // sealed
  |     LITERAL_non_sealed
  |     annotation
  ;


// An annotation, of Java 5.  Its name is that of an annotation type.
annotation
  :     AT annotationName
        (       LPAREN
                (       (IDENT ASSIGN)=> elementValuePair ( COMMA elementValuePair )*
                |       elementValue
                )?
                RPAREN
        )?
        { root_0 = TokenAST.tree(INODE_ANNOTATION, "annotation", root_0); }
  ;

annotationName
  :     identifier
        { root_0 = TokenAST.tree(INODE_TYPE, "typeSpec", root_0);
          typeReference(root_0);
        }
  ;

elementValuePair
  :     IDENT ASSIGN elementValue
  ;

elementValue
  :     annotation
  |     elementValueArrayInitializer
  |     constantExpression
  ;

elementValueArrayInitializer
  :     LCURLY
        ( elementValue ( (COMMA elementValue)=> COMMA elementValue )* )?
        ( COMMA )?
        RCURLY
        { root_0 = TokenAST.tree(INODE_ARRAY_INITIALIZER, "arrayInit", root_0); }
  ;


// A type specification is a type name with possible brackets afterwards
//   (which would make it an array type).  Since Java 8, types may be
//   annotated.
typeSpec returns [Reference ref]
  :     ( annotation )*
        (       c=classTypeSpec { $ref = $c.ref; }
        |       b=builtInTypeSpec { $ref = $b.ref; } )
        { root_0 = TokenAST.tree(INODE_TYPE, "typeSpec", root_0); }
  ;

// A class type specification is a class type with possible brackets afterwards
//   (which would make it an array type).
classTypeSpec returns [Reference ref]
  :     c=classType { $ref = $c.ref; }
        ( ( annotation )* LBRACK RBRACK { if ($ref != null) $ref.increaseDim(); } )*
  ;

// A class type is a (possibly qualified) class name, with the type
//   arguments of a generic class; each name may be annotated.
classType returns [Reference ref]
  :     i=identifier { $ref = $i.ref; }
        (       a=typeArguments
                { if ($ref != null) $ref.getLastScope().setTypeArguments($a.args); }
        |       DOT ( annotation )* id=IDENT
                { if ($ref != null)
                    $ref.addScope((Reference)_symbolTable.getRef((Atom)$id));
                }
        )*
  ;

// A builtin type specification is a builtin type with possible brackets
// afterwards (which would make it an array type).
builtInTypeSpec returns [Reference ref]
  :     b=builtInType { $ref = $b.ref; }
        ( ( annotation )* LBRACK RBRACK { if ($ref != null) $ref.increaseDim(); } )*
  ;

// A type name. which is either a (possibly qualified) class name or
//   a primitive (builtin) type
type returns [Reference ref]
  :     i=identifier { $ref = $i.ref; }
  |     b=builtInType { $ref = $b.ref; }
  ;

// The primitive types.
builtInType returns [Reference ref]
  :     v=LITERAL_void       { $ref = (Reference)_symbolTable.getRef((Atom)$v); }
  |     bo=LITERAL_boolean { $ref = (Reference)_symbolTable.getRef((Atom)$bo); }
  |     by=LITERAL_byte    { $ref = (Reference)_symbolTable.getRef((Atom)$by); }
  |     c=LITERAL_char     { $ref = (Reference)_symbolTable.getRef((Atom)$c); }
  |     s=LITERAL_short    { $ref = (Reference)_symbolTable.getRef((Atom)$s); }
  |     i=LITERAL_int      { $ref = (Reference)_symbolTable.getRef((Atom)$i); }
  |     f=LITERAL_float    { $ref = (Reference)_symbolTable.getRef((Atom)$f); }
  |     l=LITERAL_long     { $ref = (Reference)_symbolTable.getRef((Atom)$l); }
  |     d=LITERAL_double   { $ref = (Reference)_symbolTable.getRef((Atom)$d); }
  ;

// The type arguments of a generic type or method, of Java 5; they are
//   empty for the diamond of Java 7.
typeArguments returns [ArrayList<Reference> args]
@init { $args = new ArrayList<>(); }
  :     LT
        (       a=typeArgument { $args.add($a.ref); }
                ( COMMA a2=typeArgument { $args.add($a2.ref); } )*
        )?
        GT
        { root_0 = TokenAST.tree(INODE_TYPE_ARGUMENTS, "typeArguments", root_0); }
  ;

// A type argument; its type is that of a type or of the upper bound of a
//   wildcard, and null for a wildcard without one.
typeArgument returns [Reference ref]
  :     (( annotation )* QUESTION)=>
        ( annotation )* QUESTION
        (       LITERAL_extends t=typeSpec
                { typeReference($t.tree);
                  $ref = $t.ref;
                }
        |       LITERAL_super t3=typeSpec { typeReference($t3.tree); }
        )?
  |     t2=typeSpec { typeReference($t2.tree); $ref = $t2.ref; }
  ;

// The type parameters of a generic class or method, of Java 5.  They are
//   defined in the scope of the class or method, as are the references
//   in the rest of its header.
typeParameters
  :     LT { beginTypeParameters(); }
        typeParameter ( COMMA typeParameter )* GT
        { root_0 = TokenAST.tree(INODE_TYPE_PARAMETERS, "typeParameters",
                                  root_0);
        }
  ;

// A type parameter with its bounds, which its definition resolves
typeParameter
@init { ArrayList<Reference> bounds = null; }
  :     ( annotation )* id=IDENT
        (       LITERAL_extends t=typeSpec { bounds = addBound(bounds, $t.ref); }
                ( BAND t2=typeSpec { bounds = addBound(bounds, $t2.ref); } )*
        )?
        { defineTypeParameter($id, bounds); }
  ;

// A (possibly-qualified) java identifier.  We start with the first IDENT
//   and expand its name by adding dots and following IDENTS
identifier returns [Reference ref]
  :     id1=IDENT       { $ref = (Reference)_symbolTable.getRef((Atom)$id1); }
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
  ArrayList<Reference> interfaces = null;
  Token name = null; }
  :     LITERAL_class n=ident { name = $n.t; }
        ( typeParameters )?
        // it _might_ have a superclass...
        ( LITERAL_extends s=classType { superClass = $s.ref; } )?
        // it might implement some interfaces...
        ( i=implementsClause { interfaces = $i.interfaces; } )?
        // it might permit some subclasses
        ( permitsClause )?
        { defineClass(name, superClass, interfaces, mods); }
        // now parse the body of the class
        classBlock[name]
        { root_0 = TokenAST.tree(INODE_BLOCK, "classDef", root_0);
          popScope();
        }
  ;

// A class can implement several interfaces...
implementsClause returns [ArrayList<Reference> interfaces]
  :       LITERAL_implements        { $interfaces = new ArrayList<>(); }
        id=classType              { $interfaces.add($id.ref); }
        ( COMMA id2=classType     { $interfaces.add($id2.ref); }  )*
        { root_0 = TokenAST.tree(INODE_INHERIT, "implementsClause", root_0); }
  ;

// A sealed class or interface, of Java 17, permits its subclasses.
permitsClause
  :     {isWord(1, "permits")}?=> IDENT
        t=typeSpec { typeReference($t.tree); }
        ( COMMA t2=typeSpec { typeReference($t2.tree); } )*
        { root_0 = TokenAST.tree(INODE_INHERIT, "permitsClause", root_0); }
  ;


// Definition of a Java Interface
interfaceDefinition[Modifiers mods]
@init
{ ArrayList<Reference> ext = null;
  Token name = null; }
  :     LITERAL_interface n=ident { name = $n.t; }
        ( typeParameters )?
        // it might extend some other interfaces
        ( e=extendsClause { ext = $e.ext; } )?
        ( permitsClause )?
        { defineInterface(name, ext, mods); }
        // now parse the body of the interface (looks like a class...)
        classBlock[name]
        { root_0 = TokenAST.tree(INODE_BLOCK, "interfaceDef", root_0);
          if (name != null) popScope();
        }
  ;


// An interface can extend several interfaces...
extendsClause returns [ArrayList<Reference> ext]
  :       LITERAL_extends           { $ext = new ArrayList<>(); }
        id=classType              { $ext.add($id.ref); }
        ( COMMA id2=classType     { $ext.add($id2.ref); }  )*
        { root_0 = TokenAST.tree(INODE_INHERIT, "interfaceExtends", root_0); }
  ;


// Definition of an enum, of Java 5: a class with its instances
enumDefinition [Modifiers mods]
@init
{ ArrayList<Reference> interfaces = null;
  Token name = null; }
  :     LITERAL_enum n=ident { name = $n.t; }
        ( i=implementsClause { interfaces = $i.interfaces; } )?
        { defineClass(name, null, interfaces, mods); }
        enumBlock[name]
        { root_0 = TokenAST.tree(INODE_BLOCK, "enumDef", root_0);
          popScope();
        }
  ;

// The constants of an enum, then the fields of a class
enumBlock [Token name]
  :     begin=LCURLY
        ( enumConstant ( (COMMA enumConstant)=> COMMA enumConstant )* )?
        ( COMMA )?
        ( SEMI ( field | SEMI )* )?
        end=RCURLY
        { root_0 = TokenAST.tree(INODE_BLOCK, "classBlock", root_0);
          if (name != null) saveBlock(name, $begin, $end, 0);
        }
  ;

enumConstant
  :     ( annotation )* id=ident
        { defineVariable($id.t, null,
                         new Modifiers(MOD_PUBLIC | MOD_STATIC | MOD_FINAL));
        }
        ( LPAREN parameterList RPAREN )?
        (       { defineClass(null, null, null, new Modifiers()); }
                classBlock[null]
                { popScope(); }
        )?
        { root_0 = TokenAST.tree(INODE_STATEMENT, "enumConstant", root_0); }
  ;


// Definition of a record, of Java 16: a class with its fields in its
// header
recordDefinition [Modifiers mods]
@init
{ ArrayList<Reference> interfaces = null;
  Token name = null; }
  :     IDENT n=ident { name = $n.t; }
        ( typeParameters )?
        c=recordHeader
        ( i=implementsClause { interfaces = $i.interfaces; } )?
        { defineClass(name, null, interfaces, mods);
          defineComponents($c.components);
        }
        classBlock[name]
        { root_0 = TokenAST.tree(INODE_BLOCK, "recordDef", root_0);
          defineAccessors();
          popScope();
        }
  ;

recordHeader returns [ArrayList<Component> components]
@init { $components = new ArrayList<>(); }
  :     LPAREN
        (       c=recordComponent
                { $components.add(new Component($c.componentName, $c.componentType)); }
                ( COMMA c2=recordComponent
                  { $components.add(new Component($c2.componentName, $c2.componentType)); }
                )*
        )?
        RPAREN
        { root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS, "recordHeader",
                                  root_0);
        }
  ;

recordComponent returns [Token componentName, Reference componentType]
  :     ( annotation )* t=typeSpec
        ( ( annotation )* ELLIPSIS { if ($t.ref != null) $t.ref.increaseDim(); } )?
        id=ident
        { $componentName = $id.t;
          $componentType = $t.ref;
          root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS, "recordComponent",
                                  root_0);
        }
  ;


// Definition of an annotation type, of Java 5: an interface with
// elements, which are methods with defaults
annotationTypeDefinition [Modifiers mods]
@init { Token name = null; }
  :     AT LITERAL_interface n=ident { name = $n.t; }
        { defineInterface(name, null, mods); }
        classBlock[name]
        { root_0 = TokenAST.tree(INODE_BLOCK, "annotationDef", root_0);
          if (name != null) popScope();
        }
  ;


// This is the body of a class.  You can have fields and extra semicolons,
// That's about it (until you see what a field is...)
classBlock[Token name]
  :     begin=LCURLY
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
// The tree of a member type is an INODE_CLASS, as that of a type in a
// file, and that of a method or constructor an INODE_METHOD, so that a
// merge may keep the ones both sides add; that of the others is an
// INODE_STATEMENT.
field
@init
{ Reference type = null;
  Token name = null;
  ArrayList<Definition> param = null;
  ArrayList<Reference> except = null;
  int nodeType = INODE_STATEMENT;
  String nodeText = "field"; }
  :     // method, constructor, or variable declaration
        (       m=modifiers
          (     (typeDefinitionStart)=>
                { _mods = $m.mods; } typeDefinition[_mods]
                // inner class, interface, enum, record or annotation type
                { nodeType = INODE_CLASS; nodeText = "objectDef"; }
          |     ( typeParameters )?     // of a generic method or constructor
                (       (IDENT LPAREN)=>
                        { nodeType = INODE_METHOD; nodeText = "methodDef"; }
                        { _mods = $m.mods; } c=ctorHead[_mods]
                        { _name = $c.name; } compoundStatement[false, _name]
                        { popScope(); }
                        // constructor
                |       (IDENT LCURLY)=> n=ident
                        // compact canonical constructor of a record
                        { nodeType = INODE_METHOD; nodeText = "methodDef";
                          defineMethod($n.t, null, null, null, $m.mods);
                          _name = $n.t; }
                        compoundStatement[false, _name]
                        { popScope(); }
                |       t=typeSpec { type = $t.ref; } // method or variable declaration(s)
                        (       (IDENT LPAREN)=> n=ident { name = $n.t; } // the name of the method

                                // parse the formal parameter declarations.
                                p=parameterDeclarationList { param = $p.param; }

                                ( ( annotation )* LBRACK RBRACK
                                  { if (type != null) type.increaseDim(); } )*

                                // get the list of exceptions
                                ( x=throwsClause { except = $x.except; } )?
                                { nodeType = INODE_METHOD; nodeText = "methodDef";
                                  defineMethod(name, type, param, except, $m.mods); }
                                // the default of an element of an annotation type
                                ( LITERAL_default elementValue )?
                                ( { _name = name; } compoundStatement[false, _name]
                                | SEMI
                                )
                                { popScope(); }
                        |       { _mods = $m.mods; _type = type; }
                                variableDefinitions[_mods, _type] SEMI
                        )
                )
          )

          // "static { ... }" class initializer
        |       LITERAL_static { defineMethod(null, null, null, null,
                  new Modifiers(MOD_STATIC)); }
          compoundStatement[false, null]
          { popScope(); }

          // "{ ... }" instance initializer
        |       { defineMethod(null, null, null, null, new Modifiers()); }
          compoundStatement[false, null]
          { popScope(); }
        )
        { root_0 = TokenAST.tree(nodeType, nodeText, root_0); }
  ;


variableDefinitions[Modifiers mods, Reference typeRef]
  :     variableDeclarator[mods, typeRef]
        (       COMMA
          variableDeclarator[mods, typeRef]
        )*
  ;


// Declaration of a variable.  This can be a class/instance variable,
//  or a local variable in a method
//  It can also include possible initialization.
variableDeclarator[Modifiers mods, Reference typeRef]
@init { int dim=0; }
  :     id=ident { if (typeRef != null) dim = typeRef.getDimension(); }
        ( ( annotation )* LBRACK RBRACK
          { if (typeRef != null) typeRef.increaseDim(); } )*
        { defineVariable($id.t, typeRef, mods);
          if (typeRef != null) typeRef.setDimension(dim);
        }
        ( ASSIGN initializer )?
  ;


// This is an initializer used to set up an array.
arrayInitializer
  :     LCURLY
        (       initializer
          (
                // CONFLICT: does a COMMA after an initializer
                // start a new initializer or start the option
                // ',' at end?  ANTLR generates proper code by
                // matching the comma as soon as possible.
                (COMMA initializer)=> COMMA initializer
          )*
          (COMMA)?
        )?
        RCURLY
        { root_0 = TokenAST.tree(INODE_ARRAY_INITIALIZER, "arrayInit", root_0); }
  ;


// The two "things" that can initialize an array element are an expression
//   and another (nested) array initializer.
initializer
  :     expression
  |     arrayInitializer
  ;

// This is the header of a method.  It includes the name and parameters
//   for the method.
//   This also watches for a list of exception classes in a "throws" clause.
ctorHead [Modifiers mods] returns [Token name]
@init
{ ArrayList<Definition> param = null;
  ArrayList<Reference> except = null; }
  :     n=ident { $name = $n.t; } // the name of the method

        // parse the formal parameter declarations.
        p=parameterDeclarationList { param = $p.param; }

        // get the list of exceptions
        ( x=throwsClause { except = $x.except; } )?

        { defineMethod($name, null, param, except, mods); }
  ;

// This is a list of exception classes that the method is declared to throw
throwsClause returns [ArrayList<Reference> except]
  :     LITERAL_throws id=classType { $except = new ArrayList<>();
          $except.add($id.ref); }
        ( COMMA id2=classType  { $except.add($id2.ref); }  )*
  ;


// A list of formal parameters
parameterDeclarationList returns [ArrayList<Definition> param]
  :
        LPAREN
        ( p=parameterDeclaration          { $param = addParameter($param, $p.param); }
          ( COMMA p2=parameterDeclaration { $param = addParameter($param, $p2.param); }  )*
        )?
        RPAREN
        { root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS, "parameterDeclList",
                                  root_0);
        }
  ;

// A formal parameter, which may be variable arity since Java 5, or the
// receiver parameter "this" of Java 8, which is not a variable.
parameterDeclaration returns [Definition param]
@init { boolean isFinal = false; }
  :
        ( LITERAL_final { isFinal = true; } | annotation )*
        t=typeSpec
        (       ( IDENT DOT )? LITERAL_this
        |       ( ( annotation )* ELLIPSIS
                  { if ($t.ref != null) $t.ref.increaseDim(); } )?
                id=ident
                ( LBRACK RBRACK { if ($t.ref != null) $t.ref.increaseDim(); } )*
                { $param = defineParameter($id.t, $t.ref, isFinal); }
        )
        { root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS, "parameterDecl", root_0); }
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
  :     begin=LCURLY                  { if (unnamedBlock) defineBlock($begin); }
        // include the (possibly-empty) list of statements
        (statement)*
        end=RCURLY                    { if (unnamedBlock) popScope(); }
        { root_0 = TokenAST.tree(INODE_STATEMENT, "compoundStatement", root_0);
          if (name != null) saveBlock(name, $begin, $end, 1); }
  ;


statement
// A list of statements in curly braces -- start a new scope!
  :     (compoundStatement[true, null]

          // class, interface, enum or record definition
        |       (modifiers typeDefinitionStart)=>
                m=modifiers { _mods = $m.mods; } typeDefinition[_mods]

          // yield the value of a switch expression, of Java 14
        |       {isYield()}?=> IDENT expression SEMI

          // declarations are ambiguous with "ID DOT" relative to expression
          // statements.  Must backtrack to be sure.  Could use a semantic
          // predicate to test symbol table to see what the type was coming
          // up, but that's pretty hard without a symbol table ;)
        |       (declaration)=> declaration SEMI

          // An expression statement.  This could be a method call,
          // assignment statement, or any other expression evaluated for
          // side-effects.
        |       expression SEMI

          // Attach a label to the front of a statement
        |       id=ident COLON { defineLabel($id.t); } statement

          // If-else statement
        |       i=LITERAL_if { openPatternScope($i); }
          LPAREN expression RPAREN statement
          (
                // CONFLICT: the old "dangling-else" problem...
                //           ANTLR generates proper code matching
                //            as soon as possible.  Hush warning.
                options {
                  greedy = true;
                }
          :
                LITERAL_else statement
          )?
          { closePatternScope(); }

          // For statement, which may be an enhanced for of Java 5
        |       t=LITERAL_for
          LPAREN                      { defineBlock($t); }
          (     (forEachVariable COLON)=>
                forEachVariable COLON expression
          |     forInit         SEMI   // initializer
                (expression)?   SEMI   // condition test
                (expressionList)?      // updater
          )
          RPAREN
          // statement to loop over
          statement                   { popScope(); }

          // While statement
        |       w=LITERAL_while { openPatternScope($w); }
          LPAREN expression RPAREN statement
          { closePatternScope(); }

          // do-while statement
        |       LITERAL_do statement LITERAL_while LPAREN expression RPAREN SEMI

          // get out of a loop (or switch)
        |       LITERAL_break (id2=ident { labelReference($id2.t); } )? SEMI

          // do next iteration of a loop
        |       LITERAL_continue (id3=ident { labelReference($id3.t); } )? SEMI

          // Return an expression
        |       LITERAL_return (expression)? SEMI

          // switch/case statement
        |       LITERAL_switch LPAREN expression RPAREN switchBlock

          // exception try-catch block
        |       tryBlock

          // throw an exception
        |       LITERAL_throw expression SEMI

          // synchronize a statement
        |       LITERAL_synchronized LPAREN expression RPAREN
          compoundStatement[true, null]

          // check an assertion, of Java 1.4
        |       LITERAL_assert expression ( COLON expression )? SEMI

          // empty statement
        |       SEMI)
        { root_0 = TokenAST.tree(INODE_STATEMENT, "statement", root_0); }
  ;


// The body of a switch: groups of statements after labels, or since
// Java 14, rules after labels with arrows
switchBlock
  :     LCURLY
        (       (switchLabel ARROW)=> ( switchRule )*
        |       ( casesGroup )*
        )
        RCURLY
  ;

switchRule
  :     { openPatternScope(input.LT(1)); }
        switchLabel ARROW
        (       expression SEMI
        |       compoundStatement[true, null]
        |       LITERAL_throw expression SEMI
        )
        { closePatternScope();
          root_0 = TokenAST.tree(INODE_STATEMENT, "switchRule", root_0); }
  ;

casesGroup
  :     { openPatternScope(input.LT(1)); }
        (    // CONFLICT: to which case group do the statements bind?
          //           ANTLR generates proper code: it groups the
          //           many "case"/"default" labels together then
          //           follows them with the statements
          options { greedy = true; }:
          aCase
        )+
        (statement)*
        { closePatternScope(); }
  ;

aCase
  :     switchLabel COLON
  ;

// A label of a switch: constants, or patterns of Java 21, possibly with a
// guard
switchLabel
  :     LITERAL_case caseLabel ( COMMA caseLabel )*
        ( {isWord(1, "when")}?=> IDENT constantExpression )?
  |     LITERAL_default
  ;

caseLabel
  :     (pattern)=> pattern
  |     LITERAL_default         // of case null, default
  |     constantExpression
  ;


// A pattern, of Java 16 and 21: a type with a variable, or a record type
// with patterns of its components
pattern
  :     (typeSpec LPAREN)=> recordPattern
  |     typePattern
  ;

typePattern
  :     m=modifiers t=typeSpec id=ident
        { definePatternVariable($id.t, typeRef($t.ref), null);
          root_0 = TokenAST.tree(INODE_PATTERN, "typePattern", root_0);
        }
  ;

recordPattern
  :     t=typeSpec { typeReference($t.tree); }
        LPAREN ( componentPattern ( COMMA componentPattern )* )? RPAREN
        { root_0 = TokenAST.tree(INODE_PATTERN, "recordPattern", root_0); }
  ;

componentPattern
  :     (pattern)=> pattern
  |     IDENT                   // the unnamed pattern _ of Java 22
  ;


// The initializer for a for loop
forInit
// if it looks like a declaration, it is
  :     (       (declaration)=> declaration
          // otherwise it could be an expression list...
        |       expressionList
        )?
  ;

// The variable of an enhanced for loop
forEachVariable
  :     m=modifiers t=typeSpec id=ident
        { defineVariable($id.t, typeRef($t.ref), null);
          root_0 = TokenAST.tree(INODE_VARIABLE, "declaration", root_0);
        }
  ;

// an exception handler try/catch block, which may have resources since
// Java 7
tryBlock
  :     t=LITERAL_try
        (       { defineBlock($t); }
                resourceSpecification compoundStatement[true, null]
                { popScope(); }
        |       compoundStatement[true, null]
        )
        (handler)*
        ( LITERAL_finally compoundStatement[true, null] )?
  ;

resourceSpecification
  :     LPAREN resource ( (SEMI resource)=> SEMI resource )* ( SEMI )? RPAREN
  ;

// A resource is a declaration, or since Java 9 a variable
resource
  :     (declaration)=> declaration
  |     expression
  ;


// an exception handler, which may catch several types since Java 7
handler
  :     c=LITERAL_catch LPAREN p=catchParameter RPAREN
        { defineCatch($c, $p.param); }
        compoundStatement[false, null]
        { popScope(); }
  ;

catchParameter returns [Definition param]
@init { boolean isFinal = false; }
  :     ( LITERAL_final { isFinal = true; } | annotation )*
        t=typeSpec ( BOR t2=typeSpec { typeReference($t2.tree); } )*
        id=ident
        { root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS, "parameterDecl", root_0);
          $param = defineParameter($id.t, $t.ref, isFinal);
        }
  ;


// expressions
// Note that most of these expressions follow the pattern
//   thisLevelExpression :
//       nextHigherPrecedenceExpression
//           (OPERATOR nextHigherPrecedenceExpression)*
// which is a standard recursive definition for a parsing an expression.
// The operators in java have the following precedences:
//    lowest  (14)  ->  (lambda)
//            (13)  = *= /= %= += -= <<= >>= >>>= &= ^= |=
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
//                  ::  (method reference)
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
  :     { save = !_savingExpression;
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

// An expression without assignment or lambda, as a label of a switch or
// an element of an annotation
constantExpression
@init { boolean save=false; }
  :     { save = !_savingExpression;
          _savingExpression = true;
        }
        conditionalExpression
        { root_0 = TokenAST.tree(INODE_EXPRESSION, "Expression", root_0);
          if (save) {
            reference(root_0);
            _savingExpression = false;
          }
        }
  ;


// This is a list of expressions.
expressionList
  :     expression (COMMA expression)*
  ;

parameterList
  :
        (       expression (COMMA expression)*
          { root_0 = TokenAST.tree(INODE_PARAMETER_LIST, "ParameterList",
                                    root_0); }
        |       /* nothing */
        )
  ;


// assignment expression (level 13), or a lambda (level 14)
assignmentExpression
  :     (lambdaStart)=> lambdaExpression
  |     conditionalExpression
        (       assignmentOperator
          assignmentExpression
          { root_0 = TokenAST.tree(INODE_ASSIGNMENT_EXPR, "AssignmentExpr",
                                    root_0); }
        )?
  ;

assignmentOperator
  :     ASSIGN
  |   PLUS_ASSIGN
  |   MINUS_ASSIGN
  |   STAR_ASSIGN
  |   DIV_ASSIGN
  |   MOD_ASSIGN
  |   SL_ASSIGN
  |   BAND_ASSIGN
  |   BXOR_ASSIGN
  |   BOR_ASSIGN
  |     (GT GT GE)=> g1=GT! g2=GT! g3=GE!
        { adaptor.addChild(root_0, merge(BSR_ASSIGN, $g1, $g2, $g3)); }
  |     (GT GE)=> g4=GT! g5=GE!
        { adaptor.addChild(root_0, merge(SR_ASSIGN, $g4, $g5)); }
  ;


// A lambda, of Java 8: its parameters are variables of its own scope,
// and the expressions of its body are references of their own.
lambdaStart
  :     lambdaParameters ARROW
  ;

lambdaExpression
@init { boolean saved = false; }
  :     { defineBlock(input.LT(1));
          saved = _savingExpression;
          _savingExpression = false;
        }
        lambdaParameters ARROW
        (       expression
        |       compoundStatement[false, null]
        )
        { _savingExpression = saved;
          popScope();
          root_0 = TokenAST.tree(INODE_LAMBDA, "lambda", root_0);
        }
  ;

lambdaParameters
  :     id=ident { defineVariable($id.t, null, null); }
  |     LPAREN
        (       (ident (COMMA ident)* RPAREN)=>
                id2=ident { defineVariable($id2.t, null, null); }
                ( COMMA id3=ident { defineVariable($id3.t, null, null); } )*
        |       lambdaParameter ( COMMA lambdaParameter )*
        )?
        RPAREN
        { root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS, "parameterDeclList",
                                  root_0);
        }
  ;

lambdaParameter
  :     m=modifiers t=typeSpec
        ( ( annotation )* ELLIPSIS { if ($t.ref != null) $t.ref.increaseDim(); } )?
        id=ident
        ( LBRACK RBRACK { if ($t.ref != null) $t.ref.increaseDim(); } )*
        { defineVariable($id.t, typeRef($t.ref), null);
          root_0 = TokenAST.tree(INODE_DEFINE_ARGUMENTS, "parameterDecl", root_0);
        }
  ;


// conditional test (level 12); the first result may be any expression,
// the second a lambda
conditionalExpression
  :
    logicalOrExpression
    ( QUESTION assignmentExpression COLON conditionalOperand
          { root_0 = TokenAST.tree(INODE_COND_TEST_EXPR, "ConditionalExpr",
                                    root_0); }
        )?
  ;

conditionalOperand
  :     (lambdaStart)=> lambdaExpression
  |     conditionalExpression
  ;


// logical or (||)  (level 11)
logicalOrExpression
  :     logicalAndExpression
    ( { root_0 = TokenAST.tree(INODE_LOGICAL_EXPR, "logicalOrExpr", root_0); }
          LOR logicalAndExpression)*
  ;


// logical and (&&)  (level 10)
logicalAndExpression
  :     inclusiveOrExpression
    ( { root_0 = TokenAST.tree(INODE_LOGICAL_EXPR, "logicalAndExpr", root_0); }
          LAND inclusiveOrExpression)*
  ;


// bitwise or non-short-circuiting or (|)  (level 9)
inclusiveOrExpression
  :     exclusiveOrExpression
    ( { root_0 = TokenAST.tree(INODE_INCL_OR_EXPR, "InclusiveOrExpr",
                                root_0); }
          BOR exclusiveOrExpression)*
  ;


// exclusive or (^)  (level 8)
exclusiveOrExpression
  :     andExpression
    ( { root_0 = TokenAST.tree(INODE_EXCL_OR_EXPR, "ExclusiveOrExpr",
                                root_0); }
          BXOR andExpression)*
  ;


// bitwise or non-short-circuiting and (&)  (level 7)
andExpression
  :     equalityExpression
    ( { root_0 = TokenAST.tree(INODE_AND_EXPR, "AndExpr", root_0); }
          BAND equalityExpression)*
  ;


// equality/inequality (==/!=) (level 6)
equalityExpression
  :     relationalExpression
    ( { root_0 = TokenAST.tree(INODE_EQUAL_EXPR, "EqualityExpr", root_0); }
          (NOT_EQUAL | EQUAL) relationalExpression)*
  ;


// boolean relational expressions (level 5); instanceof may test a
// pattern since Java 16
// The alternatives may not be empty: a backtracking parser would always
// take an empty one.
relationalExpression
  :     shiftExpression
        (       LITERAL_instanceof
          (     (pattern)=> pattern
          |     typeSpec
          )
          { root_0 = TokenAST.tree(INODE_INSTANCE_EXPR, "InstanceExpr",
                                    root_0); }
        |       ({ root_0 = TokenAST.tree(INODE_REL_EXPR, "RelationalExpr",
                                           root_0); }
                (       LT
                |       GT
                |       LE
                |       GE
                )
                shiftExpression
          )+
        )?
  ;


// bit shift expressions (level 4)
shiftExpression
  :     additiveExpression
    ( { root_0 = TokenAST.tree(INODE_SHIFT_EXPR, "ShiftExpr", root_0); }
          shiftOperator additiveExpression)*
  ;

// The GTs of ">>" and ">>>" make one token.
shiftOperator
  :     SL
  |     (GT GT GT)=> g1=GT! g2=GT! g3=GT!
        { adaptor.addChild(root_0, merge(BSR, $g1, $g2, $g3)); }
  |     (GT GT)=> g4=GT! g5=GT!
        { adaptor.addChild(root_0, merge(SR, $g4, $g5)); }
  ;


// binary addition/subtraction (level 3)
additiveExpression
  :     multiplicativeExpression
    ( { root_0 = TokenAST.tree(INODE_ADD_EXPR, "AddExpr", root_0); }
          (PLUS | MINUS) multiplicativeExpression)*
  ;


// multiplication/division/modulo (level 2)
multiplicativeExpression
  :     unaryExpression
    ( { root_0 = TokenAST.tree(INODE_MULT_EXPR, "MultiplicativeExpr",
                                root_0); }
          (STAR | DIV | MOD ) unaryExpression)*
  ;

unaryExpression
  :
        (       (       INC unaryExpression
          |     DEC unaryExpression
          |     MINUS unaryExpression
          |     PLUS unaryExpression
          )       { root_0 = TokenAST.tree(INODE_UNARY_EXPR, "UnaryExpr",
                                            root_0); }
        |       unaryExpressionNotPlusMinus
        )
  ;

unaryExpressionNotPlusMinus
  :     BNOT unaryExpression
  |     LNOT unaryExpression

  |     (       // If typecast is built in type, must be numeric
                // operand.  Also, no reason to backtrack if type
                // keyword like int, float...  The predicate decides as
                // two tokens of lookahead did in ANTLR 2.
                (LPAREN builtInTypeSpec RPAREN)=>
                LPAREN builtInTypeSpec RPAREN
                unaryExpression
                { root_0 = TokenAST.tree(INODE_CAST_EXPR, "CastExpr", root_0); }

                // Have to backtrack to see if operator follows.  If
                // no operator follows, it's a typecast.  No semantic
                // checking needed to parse.
                // if it _looks_ like a cast, it _is_ a cast;
                // else it's a "(expr)"
                // Since Java 8, the type may be an intersection, and a lambda
                // may be cast.
        |       (LPAREN castType RPAREN castOperand)=>
                LPAREN castType RPAREN
                castOperand
                { root_0 = TokenAST.tree(INODE_CAST_EXPR, "CastExpr", root_0); }

                // a reference to a method or constructor of a type with type
                // arguments or brackets, of Java 8
        |       (typeMethodReferenceStart)=>
                t=typeSpec { typeReference($t.tree); }
                COLONCOLON ( typeArguments )? ( IDENT | LITERAL_new )
                { root_0 = TokenAST.tree(INODE_METHOD_REF, "MethodRef", root_0); }

        |       postfixExpression
                // a reference to a method or constructor, of Java 8
                (       COLONCOLON ( typeArguments )? ( IDENT | LITERAL_new )
                        { root_0 = TokenAST.tree(INODE_METHOD_REF, "MethodRef",
                                                  root_0);
                        }
                )?
        )
  ;

castType
  :     ( annotation )* classTypeSpec ( BAND classType )*
  ;

castOperand
  :     (lambdaStart)=> lambdaExpression
  |     unaryExpressionNotPlusMinus
  ;

typeMethodReferenceStart
  :     ( annotation )* builtInType ( ( annotation )* LBRACK RBRACK )* COLONCOLON
  |     ( annotation )* identifier typeArguments
        ( DOT ( annotation )* IDENT ( typeArguments )? )*
        ( ( annotation )* LBRACK RBRACK )* COLONCOLON
  |     ( annotation )* identifier ( ( annotation )* LBRACK RBRACK )+ COLONCOLON
  ;

// qualified names, array expressions, method invocation, post inc/dec
postfixExpression
@init { boolean makeNode = false; }
  :
        (       primaryExpression // start with a primary

          (     // qualified id (id.id.id.id...) -- build the name
                DOT ( ( typeArguments )? IDENT
                | LITERAL_this
                | LITERAL_class
                | newExpression
                | LITERAL_super
                ) { makeNode = true; }
                // the above line needs a semantic check to make sure
                // "class" is the _last_ qualifier.

                // allow ClassName[].class
          |     ( LBRACK RBRACK )+
                DOT LITERAL_class { makeNode = true; }

                // an array indexing operation
          |     LBRACK
                { makeNode = true; }
                expression RBRACK

                // method invocation
                // The next line is not strictly proper; it allows
                // x(3)(4) or x[2](4) which are not valid in Java.  If
                // this grammar were used to validate a Java program a
                // semantic check would be needed, or this rule would
                // get really ugly...
          |     LPAREN
                { makeNode = true; }
                parameterList
                RPAREN
          )*

          // possibly add on a post-increment or post-decrement.
          // allows INC/DEC on too much, but semantics can check
          (     ( INC | DEC ) { makeNode=true; } | /*nothing*/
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
    | switchExpression
    )
        { if (makeNode)
            root_0 = TokenAST.tree(INODE_PRIMARY_EXPR, "PrimaryExpr", root_0);
        }
  ;

// A switch expression, of Java 14: the expressions in it are references
// of their own.
switchExpression
@init { boolean saved = false; }
  :     { saved = _savingExpression;
          _savingExpression = false;
        }
        LITERAL_switch LPAREN expression RPAREN switchBlock
        { _savingExpression = saved;
          root_0 = TokenAST.tree(INODE_SWITCH_EXPR, "SwitchExpr", root_0);
        }
  ;

newExpression
@init { boolean savingBackup = false; }
  :     LITERAL_new ( typeArguments )? ( annotation )* s=type
        (       typeArguments
                ( DOT ( annotation )* IDENT ( typeArguments )? )*
        )?
        (       LPAREN parameterList RPAREN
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

        |       newArrayDeclarator
          ( { savingBackup = _savingExpression;
              _savingExpression = false; }
                arrayInitializer
                { _savingExpression = savingBackup; }
          )?
        )
        { root_0 = TokenAST.tree(INODE_NEW_EXPR, "NewExpr", root_0); }
  ;

newArrayDeclarator
  :     (
          // CONFLICT:
          // newExpression is a primaryExpression which can be
          // followed by an array index reference.  This is ok,
          // as the generated code will stay in this loop as
          // long as it sees an LBRACK (proper behavior); the predicate
          // says so to ANTLR 3.
          (( annotation )* LBRACK)=>
          ( annotation )* LBRACK
          (expression)?
          RBRACK
        )+
  ;

constant
  : (NUM_INT
        |       CHAR_LITERAL
        |       STRING_LITERAL
        |       NUM_FLOAT
        |       LITERAL_true
        |       LITERAL_false
        )
        { root_0 = TokenAST.tree(INODE_CONSTANT, "Constant", root_0); }
  ;


ident returns [Token t]  // == IDENT + node
  : id=IDENT
        { $t = $id; root_0 = TokenAST.tree(INODE_NAME, "name", root_0); }
  ;
