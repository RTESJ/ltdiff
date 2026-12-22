# The design of ltdiff

ltdiff compares two versions of a file by its tokens rather than by its
lines.  It finds which blocks of tokens were kept, moved, copied,
inserted or deleted, and in Java, Scheme and C, which names were
renamed, so that a renamed variable is shown as a renaming rather than as
a change at every place it is used.  This document describes how it does
that.  README.md describes how to build and run it.

## Overview

A comparison runs through these stages:

    base file ──┐                                   ┌── variant file
                ▼                                   ▼
           Language.parse                      Language.parse
           (tree, symbol table)                (tree, symbol table)
                │                                   │
           Language.tokenize                   Language.tokenize
           (chunk list of atoms)               (chunk list of atoms)
                │                                   │
                ▼                                   │
           suffix Tree ── Tree.difference ◄─────────┘
                              │
                              ▼
                          Difference  (blocks: in order, moved, inserted)
                              │
           SymbolTable.resolve (both)   Language.findRenaming
                              │         (Renaming + Drools rules)
                              ▼
                     Mapping.insertRenamed
                              │
                              ▼
               DifferenceMapper ──► compare.Differencer (display)

`DifferencerEngine` drives the stages for a pair of files;
`de.allerton.ltdiff.Differencer` runs it in the background for each tab
and displays the result.  `MergeEngine` runs the same stages for two
variants of one base and merges them (see "Three-way merge").

## Source layout

| Package | Contents |
|---|---|
| `de.allerton.analysis` | `Language`, `DifferencerEngine`, `MergeEngine`, `VersionSet`, `TokenMapper` |
| `….analysis.language` | one `Language` per language: `Java`, `C`, `Scheme`, `Word`, `Byte`; `Template` is a fill-in for new ones and is not compiled |
| `….analysis.parser` | tokens and trees shared by all languages (`TokenAST`, `TokenAdaptor`, `SourceStream`), their `SyntaxError`s, and the generic `SymbolTable`, `Definition`, `Reference` |
| `….analysis.parser.java.symtab` | the Java symbol table |
| `….analysis.parser.scheme.symtab` | the Scheme symbol table |
| `….analysis.parser.c` | an old C symbol table, which the C language does not use |
| `….analysis.suffix` | the token difference: `ChunkList`, `Atom`, the suffix `Tree`, `MatchMatrix`, `Difference`, `Merge` |
| `de.allerton.util` | `Chain`, a linked list, and the `Walker` interface for tree walks |
| `….analysis.renaming` | the renaming framework: `Renaming`, `Comparison`, `DefinitionFact`, `Mapping`, `TokenRenaming`; the Java and Scheme rules are in `src/main/resources/…/renaming` |
| `de.allerton.ltdiff` | the application: `Differencer` (main class), `DiffWindow`, `Configuration`, `ColorsDialog`, `ButtonBar`, `Help` |
| `….ltdiff.compare` | the comparison display: `Differencer` bean, `DifferenceMapper`, the range and connection bars |
| `….ltdiff.util` | file listing, sorting, `ForkUpdate` for background work |
| `de.allerton.s_expression` | `SExpression`, which reads and writes Lisp S-expressions, for `~/.ltdiff` |
| `src/main/antlr` | the ANTLR 3 grammars |
| `src/build/java` | `UnicodeClasses`, which writes the Unicode character classes into the grammars |

## Tokens and trees

Each language parses a file into a tree of `TokenAST` nodes.  The leaves
are the tokens of the file; the inner nodes, whose types are the
`INODE_…` tokens of a grammar, group them into the syntax of the
language: a class, a method, a statement, an expression.

* **Every token is kept.**  The grammars do not drop the brackets,
  parentheses, semicolons or keywords that a compiler's tree would leave
  out, since the difference is computed on the tokens and has to show
  every one of them; a syntax error does not drop any either (see
  "Limitations of the parsers").
* **Comments are tokens too.**  A separate comment lexer and parser for
  each language split a comment into tokens, and `TokenAdaptor` puts them
  into the tree in the order of the file, so that `getNextSiblingOrComment`
  and `getFirstChildOrComment` walk the tokens and comments in order.
* **Text is UTF-8,** read by `SourceStream`.  Identifiers, symbols and
  words may contain any Unicode letter.  The lexers share character
  classes (`U_LETTER`, `U_MARK`, `U_PUNCT`, `U_SPACE`, `U_OTHER`) that
  `src/build/java/UnicodeClasses.java` writes into the grammars between
  the `BEGIN`/`END generated Unicode classes` lines, from the Unicode
  tables of the Java that runs it.

`Language.tokenize` walks the tree, sets the depth and parent of each
node, and appends each leaf to a `ChunkList`.  `Atom` is the interface
through which the difference sees a token (text, type, position, line,
column, depth, parent); `TokenAST` implements it.  Each atom is owned by a
`ChunkList.Chunk`, which gives its index in the list.

## Languages

| Language | Tokens | Symbol table | Renamings |
|---|---|---|---|
| Java | `JavaLexer`, `JavaParser` (Java up to 25) | `parser.java.symtab` | Drools rules, `rename-java.drl` |
| Scheme | `SchemeLexer`, `SchemeParser` (R5RS) | `parser.scheme.symtab` | Drools rules, `rename-scheme.drl` |
| C | `CLexer`, `CTokenParser` (flat token list) | none | `TokenRenaming`, from the difference |
| Word | `WordLexer`, `WordParser` | none | none |
| Byte | each byte of the file | none | none |

`Language.getLanguage(name)` loads `de.allerton.analysis.language.Name`
by name; an unknown name gives Word.  The application picks the language
from `--language` or the file extension.

C is not parsed: a C file is the list of its tokens and comments, so the
preprocessor need not be expanded.  `CParser.g` is a full C grammar; it
is still generated, but the C language does not use it.

## Limitations of the parsers

What each language does not handle, as found by trying it.

### In every language

* **A syntax error costs structure, not text.**  The lexer makes a
  token of text that no rule matches, and puts it in the tree like a
  comment, where the parser does not see it (`TokenLexer.nextToken`).  A
  parser rule that fails keeps what it took, the tokens it skipped to
  recover included: the trees that the rules within it completed, and
  its other tokens and comments as a flat list (`TokenAdaptor.errorNode`).
  So every token is compared.  Around an error, though, the tree is
  flatter, and the symbol table may lack the definitions and references
  of the code there, so fewer renamings are found.  How far an error
  reaches depends on the language and on where it is (see below).
* **The errors are shown** in the header of each text: how many syntax
  errors its file has; the tip lists them, and a click selects the next
  one.  They are also printed on standard error.
* **Line ends and white space are not compared.**  `SourceStream` turns
  `\r\n` and `\r` into `\n`, and white space only separates tokens.  Two
  files that differ only in line ends or indentation compare as equal.
  Only Byte sees such changes.
* **Text must be UTF-8.**  A byte that is not valid UTF-8 becomes
  U+FFFD, which the Java lexer rejects: it is an error, and a token of
  its own.  So is a byte order mark at the start of a Java file.
* **Characters above U+FFFF** reach the lexers as two surrogates, which
  are in `U_OTHER`: they are never part of an identifier or a word, and
  in Word each surrogate is a token of its own.  The other Unicode
  classes are those of the Java that last ran `UnicodeClasses` (now Java
  21, Unicode 15.0).
* **Merging needs compatibility rules,** which only Java has.  In the
  other languages every conflict remains a conflict.

### Java

* **Syntax** is that of Java 25; all 4411 source files of the JDK parse
  without error.  Preview features that were withdrawn, such as the
  string templates of Java 21 and 22 (`STR."\{x}"`), are not covered.
* **Errors** can reach far.  A missing `}` at the end of a class leaves
  its body flat, and an extra `}` after the last class the whole file.
  An unclosed string or character literal ends with its line; an
  unclosed comment takes in the rest of the file.
* **Incomplete trees** of expressions are resolved as far as they go.
  For a reference that it cannot resolve, the symbol table prints
  "Cannot resolve", "Cannot walk" or "Error in Tree-Walker" on standard
  error, and goes on.
* **Unicode escapes** (`\u0062`) are understood only in character and
  string literals.  Anywhere else they are a lexer error: `a\u0062c` is
  lexed as `a`, `\` and `u0062c`.
* **Identifier characters:** besides letters, digits and combining marks,
  Java allows currency symbols (`€`), connector punctuation (`‿`) and
  ignorable format characters in identifiers.  The lexer reports these
  as errors and splits the identifier there.
* **The grammar is lenient.**  It accepts some code that javac rejects,
  such as `x(3)(4)` or `new int[4][][3] {…}`; that does no harm when
  comparing.
* **Module directives** are read as words, names and commas, and their
  names are not resolved.
* **The symbol table** resolves less than a compiler:
  * Classes that it does not parse, it loads by reflection from ltdiff's
    own class path: the JDK of the Java that runs ltdiff, and ltdiff's
    libraries.  Other classes of the project are known only from
    summaries, which are made only when several files are compared at
    once, never in the application.  So in the application, the members
    of classes in other files of a project stay unresolved, and the
    renaming has fewer references to compare.
  * The type arguments of a generic method call are not inferred: the
    method's type parameters are erased.
  * A `var` variable has no type, and casts and lambda parameters carry
    no type arguments.  Members accessed through them stay unresolved.
  * Summaries keep no type arguments.
  * The unnamed variable `_` is not defined.
  * `lookupLabel` tests the wrong variable in a `MultiDef`, so a label
    that shares its name with another definition in its scope is not
    found.
  * Some binary operations on types it cannot combine print "Cannot find
    binary operation" on standard error.

### Scheme

* **Syntax** is that of R5RS.  These are not covered: square brackets,
  block comments `#| … |#`, datum comments `#;`, symbols in bars
  `|a b|`, bytevectors `#u8(…)`, string escapes other than `\"`, `\\`
  and `\n`, and character names other than `#\space` and `#\newline`
  (`#\tab` is read as `#\t` and `ab`).
  Keywords are recognized in any case, as in R5RS.
* **Errors often reach the whole file:** one unbalanced parenthesis, a
  square bracket or a bytevector anywhere leaves the whole file a flat
  list of tokens.
* **Identifiers** follow R5RS: `->string` is read as `-` and `>string`.
* **Macro uses** are parsed as procedure calls.  So forms that newer
  standards or libraries define as macros, such as `let-values`,
  `define-record-type` or `case-lambda`, define nothing: the names they
  bind are references.
* **No types:** every definition is a variable.
* **No cross-file references:** `Scheme.saveXReferences` is empty, so
  several files are related only by their summaries.

### C

* **Nothing is parsed,** so there are no syntax errors.  Only the lexer
  can fail, and it accepts nearly anything: `$` in identifiers, `@`, the
  numbers of C23 with digit separators and any suffix, and unclosed
  character and string literals, which end with their line.  An unclosed
  comment takes in the rest of the file.
* **The preprocessor is not expanded:** directives and macro bodies are
  tokens like any others, and the names in them are matched as such.
* **There are no scopes,** so renamings are guessed from the difference
  (`TokenRenaming`).  A name renamed in one function and kept in another
  is found only if the new name was not used in the base.
* **C++** is not recognized by its extensions: only `.c` and `.h` choose
  C.  As C, it mostly lexes,
  but a raw string `R"(…)"` is split into `R` and a string.

### Word

* A word is a run of letters, digits, `_` and combining marks.  Every punctuation mark and symbol is a token of its
  own, so `3.14` and `e-mail` are three tokens each.
* There are no renamings.

### Byte

* Each byte is a token, so the bytes of a multi-byte UTF-8 character
  are separate tokens.  A line ends only at `\n`.
* There are no renamings.

## The difference

`Tree` builds a suffix tree of the base's chunks with McCreight's
algorithm, in time linear in the length of the base.  `Tree.difference`
covers the variant's chunks with the fewest blocks taken from the base,
in time linear in the length of the variant; `MatchMatrix` holds the
candidate matches as tiles in the plane of base and variant positions.

The longest chain of matches that are in the same order in both files is
marked as the *up sequence*: that is the text that stayed where it was.
The result is a `Difference`, a chain of blocks:

* `MatchBlock`: variant tokens copied from the base, either in order
  (`isUpBlock`) or moved or copied from elsewhere (`isCopyBlock`);
* `InsertBlock`: variant tokens not in the base;
* `RenameBlock` and `RenameInsertBlock`, which the renaming adds (see
  below).

Base tokens that no block covers were deleted.  `TokenMapper` maps each
base token to the variant tokens that match it; the renaming uses it to
find a base token's counterpart.

### The bracket rule

A difference must not pair brackets differently in base and variant:
when a bracket is matched, its partner must be matched to the partner of
its counterpart, or else neither partner is matched.  An opening bracket
at depths A and B in base and variant thus has its closing bracket
matched at depths A and B as well.  Within one block the rule holds by
itself, as both sides are the same tokens; it can break only between
blocks.

The partners come from `MatchMatrix.Brackets`.  It pairs the brackets of
each sequence by their nesting in the token sequence, a closing bracket
closing the innermost open bracket of its type; the trees tell only
which type closes which, through `findBalanceChunk`.  The trees cannot
pair them themselves: the C tree is flat, and a Scheme `()` lies as two
siblings among the brackets of its list.

`MatchMatrix.getDifference` keeps the rule in three steps:

* **Both ends.**  `anchorEnds` matches the common start and the common
  end of base and variant directly and diffs only the middle, in a plane
  of its own; this recurses into the middle, and into every gap the
  plane later rematches.  An end stops at a bracket that would break the
  rule: a closing bracket in the start that does not close the last open
  one, a bracket whose partner lies outside the plane, and an opening
  bracket left open by the start whose partner is neither at the same
  place of the end in both sequences nor in the middle in both (the
  closing brackets of the end likewise).
* **The final check.**  `enforceBrackets` checks every matched bracket of
  the finished difference.  When a bracket of an up block has its
  partner inserted, the partner is matched to the partner of the
  counterpart instead, if that keeps the up blocks in order and that
  base bracket is free or held by a bracket that breaks the rule itself.
  This moves the closing bracket that an inserted method or block shifted
  onto the wrong group back to its own.  Any other bracket that breaks
  the rule becomes an insertion of its own.
* **Canonical gaps.**  `slideGaps` moves each insertion and each deletion
  between two up blocks to a canonical place among those that the
  repeating tokens next to it allow: first one whose brackets pair among
  themselves, then one that ends with a terminator, then one after a
  terminator.  The plane places such a gap wherever its splitting into
  matches happened to end, so without this two differences against one
  base could place the same change differently, and a merge took it for
  two changes.  The rule is checked again after sliding.

The rule is checked on the finished difference rather than in the
search of the plane, since `Tile.mark` and `TreeTrimmer` still move the
ends of the blocks after the search.  The result keeps the rule
completely, but is not the best difference that does: finding that is a
form of the arc-preserving longest common subsequence, which is hard for
nested arcs.  A bracket left unmatched by the rule shows as deleted and
inserted.

## Renaming detection

### The framework

`Language.findRenaming` returns a `Mapping` from base definitions to
variant definitions.  For Java and Scheme, a subclass of
`renaming.Renaming` does the work with Drools rules (formerly Jess; the
`.drl` files are ports of `rename.clp`):

1. For each base definition the language cares about (`createDefinitionFact`;
   for Java variables, methods, classes, type parameters and labels), a
   `DefinitionFact` is inserted into a Drools session.
2. The `facts-for-…` rules call back into `Renaming` to collect evidence,
   which comes as `Comparison` facts between a base definition and a
   variant definition, each with a similarity and a relevance:
   * `compareDefinition`: the variant token where the base definition's
     name is, if the tokens on either side of it matched
     (`findInVariant`);
   * `compareReferences`: for each reference to the base definition, the
     definition of the variant reference at the matching place; the
     similarity is the share of references that agree;
   * `compareBlock`: for a class or method, the variant block that most of
     its body matched.
3. The rename rules combine the evidence with the weights and bounds of
   `Thresholds` and pick the best counterpart of each definition.  Their
   names say which evidence they use (D definition, R references, B
   block; `renameDN` keeps a definition of the same name that has no
   references), and their salience gives the rules with more evidence
   precedence: `renameDRB`, `renameRB`, `renameDB`, `renameB`, `renameR`,
   `renameDR`, `renameDN`.  (`renameDR` matches comparisons of type
   `reference`, which are never made, so it never fires.)  `checkout-all`
   puts the result in the `Mapping`.

`Mapping.insertRenamed` then turns each renamed definition and its
references into `RenameBlock`s in the `Difference`, which the display
colours as renamings rather than as changes.

### C

Without scopes, `TokenRenaming` finds renamings in the difference itself.
A base name that aligns with a different variant name, where the tokens
before and after them align as well, is a candidate.  `old => new` is a
renaming when most changed places of `old` align with `new`, most of those
of `new` align with `old`, and either `old` is gone from the variant or
`new` was not in the base.

### Several files

When a `VersionSet` has more than one file, `DifferencerEngine` first
parses all of them and saves a *summary* of each file's visible
definitions (a serialized part of its symbol table), so that a file can
resolve the classes of the others.  It then computes, for each pair,
which external definitions the references of one file map to in the
other (`ExternalReferences`), and uses these as further evidence for
`compareReferences`.  The application compares one pair of files at a
time, so it does not use these passes.

## The Java symbol table

`parser.java.symtab.SymbolTable` is built in two phases.

**Parsing.**  The actions of `JavaParser.g` call gateway methods
(`defineClass`, `defineMethod`, `defineVariable`, `reference`, …) that
create definitions in a stack of scopes:

| Definition | For |
|---|---|
| `PackageDef` | a package |
| `ClassDef`, `InterfaceDef` | a class, enum, record; an interface or annotation type |
| `MethodDef` | a method or constructor; also a catch clause and initializers |
| `BlockDef` | a block that opens a scope |
| `VariableDef` | a field, record component, parameter, local or pattern variable |
| `LabelDef` | a statement label |
| `TypeParameterDef` | a type parameter of a class, interface, record, method or constructor |
| `AccessorDef` | the implicit accessor method of a record component |
| `MultiDef` | several definitions of the same name in one scope, such as overloads |

Each definition records the token of its name (`saveDefinition`), so
the renaming can find a definition from a token.  A use of a name becomes
a `Reference` (one per token, `getRef`), and the expression or type tree
it is in is queued, unresolved, in its scope.

The header of a generic declaration comes before its scope exists: in
`class Box<T> extends Base<T>` or `<R> List<R> map(Function<T, R> f)`,
the type parameters and the references in the rest of the header are
held back (`beginTypeParameters`) and put into the scope of the class or
method when it is defined (`adoptTypeParameters`).

**Resolution** (`resolve`) walks the scopes twice:

1. `resolveTypes` resolves the declared types: super classes and
   interfaces, field, parameter and return types, bounds.  Type parameters
   are resolved first in each scope, since the method signatures use
   their erasures.  Each definition gets its signature (`getSignature`),
   such as `Box.add(java.lang.Object)` for `add(T)`.
2. `resolveReferences` resolves each queued expression with
   `ExpressionTreeParser` and `expressionType`, which computes the type of
   each subexpression and resolves the names in it: a name in a postfix
   expression (`a.b(c).d`) is looked up in the type of what comes before
   it (`postfixLookup`), with `variableLookup` and `methodLookup`, which
   follow super classes and interfaces and choose among overloads by
   applicability.

`resolveType` finds the type a name means: a primitive type; a type
declared around its use (`findLocalType`): a type parameter of the
innermost generic declaration, or a local class, interface or record
declared earlier in a method or block; a member class, also inherited;
a class of the package or an import; and otherwise a class that the
symbol table loads.

**Classes that are not parsed** come from summaries of other files or by
reflection from the class path of ltdiff itself: `DummyClass`,
`DummyMethod` and `DummyVariable` read a class's members lazily.  The
JDK's classes are found this way.

### Generic types

A declared type with type arguments, such as `Map<String, List<Point>>`,
is a `ParameterizedDef`: its generic type with an argument for each type
parameter (null for one that is not known, such as `?`).

* The parser records the type arguments of each type name on its
  `Reference`; `parameterize` resolves them when the declared type is
  resolved.  Super types keep their arguments too (`getGenericSupertypes`),
  so `class Names extends ArrayList<String>` knows that its `E` is
  `String`.
* For classes loaded by reflection, `DummyClass` reads the type
  parameters and generic super types, and `DummyMethod` and
  `DummyVariable` the generic return and field types, with
  `reflectedType`.
* A lookup always uses the generic type (`ParameterizedDef.raw`), so all
  lookup code works on plain classes.  When a member is accessed,
  `memberType` takes its declared type and substitutes the receiver's
  type arguments for the type parameters of the class that declares it.
  `bindings` carries the arguments up through the generic super types, so
  `list.stream()`, which `Collection<E>` declares, still binds `E`.
  `list.get(0).length()` and `named.value().x()` thus resolve.
* A type parameter without argument stays itself, and behaves as its
  bounds: inside `class Box<T extends Comparable<T>>`, `item.compareTo`
  is found in `Comparable`.
* Overload resolution ignores type arguments; a type parameter as a
  formal parameter accepts any argument within its bounds, primitives
  boxed.  Signatures use erasures, as Java does.

What is not covered is listed under "Limitations of the parsers".

### Records

A record's components are its fields, and each component without an
accessor that the record declares gets an implicit `AccessorDef`.  A use
of the accessor is a reference to the component, so renaming a component
renames its `x()` calls as well.

## Three-way merge

`MergeEngine` compares a base with two variants, finds the renamings of
each, carries each side's renamings over into the other's difference, and
lets `Merge.calculate` combine the two differences into one sequence of
blocks.  Where both sides changed the same place, the result is a
`ConflictBlock`, which `resolveConflictBlock` tries to resolve by the
compatibility that `Language.compatibility` gives the tree nodes in the
conflict:

| Level | Java nodes | Resolved when |
|---|---|---|
| `COMPATIBLE` | comments | always |
| `SIGNATURE_COMPATIBLE` | a class or member type (`INODE_CLASS`), a method or constructor (`INODE_METHOD`) | the two sides add no definitions of the same signature |
| `NAME_COMPATIBLE` | (none in Java) | the two sides add no definitions of the same name |
| `REFERENCE_COMPATIBLE` | statements and fields (`INODE_STATEMENT`) | names both sides refer to are only pure references |
| `INCOMPATIBLE` | everything else | never |

The nodes of a conflict are the largest trees its tokens cover.
`Merge.NodeList` finds them by climbing the tree from the first and the
last token in step; where the tree is not as deep after the first token
as before the last, as when the tokens start with the end of one group
and end with the end of another, it takes the largest trees token by
token instead.

A conflict is as compatible as its least compatible node.  The signature
and name checks compare only the definitions that the conflicting nodes
add, not the parameters and locals inside them.  So two methods added at
the same place are both kept, overloads included, while two methods of
the same signature remain a conflict.  `MergeEngine` is used from the
command line; the application only compares.

## The user interface

* `de.allerton.ltdiff.Differencer` is the main class.  It reads the
  arguments, opens a tab for a pair of files or for each differing file
  of two directories, and puts the tabs in a `DiffWindow`, which may
  start empty.  The window's folder button adds tabs the same way.  A
  window's tabs can be reordered, dragged to another window or out into
  a new one.
* Each tab computes its difference in the background (`ForkUpdate`); a
  semaphore limits how many are computed at once.  The result is a
  `DifferenceMapper`, which turns the blocks into ranges of characters on
  each side with a kind: deleted, inserted, in order, moved, copied more
  than once, renamed.
* Each tab, a `Differencer` itself, shows the two texts with a painter
  per kind, and between them a `LineDifferenceBar`: a `LineRangeBar` for
  each text and a `LineConnectBar` that links the matching ranges.  (The
  `compare.Differencer` bean, with `RangeBar`s and a `ConnectBar`, does
  the same on its own; the application does not use it.)
* The header of each text counts its changes of each kind and moves
  between them, searches the text incrementally, and shows how many
  syntax errors its file has.  The tool bar reloads a tab, opens new
  ones, or sets the colors.  A comparison that fails with an exception
  says so instead of counting.
* `Configuration` holds the highlight colors and keeps them in
  `~/.ltdiff`, a Lisp S-expression that `de.allerton.s_expression`
  reads and writes; saving keeps the parts of the file it does not know.
  `ColorsDialog` changes them, and `DiffWindow.recolorAll` repaints every
  tab: the painters read their color when they paint, but the bar keeps
  its colors in its ranges and is displayed again.

## Build

`mvn package` runs ANTLR 3.5.2 on every grammar listed in `pom.xml` (a new
grammar must be added there), compiles the generated parsers with the
sources, and builds an executable jar with all dependencies (Drools,
ANTLR runtime, slf4j-simple) whose main class is
`de.allerton.ltdiff.Differencer`.  `bin/ltdiff` starts it.
`checkstyle.xml` holds the code style, which Eclipse checks through
`.checkstyle`: two-space indentation, no tabs, lines of at most 100
characters.

After a Java release with a new Unicode version, update the character
classes of the lexers with

    java src/build/java/UnicodeClasses.java \
      $(grep -rl "BEGIN generated Unicode classes" src/main/antlr)
