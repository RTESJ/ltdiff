# Limitations of the parsers

Ltdiff does not support everything.  Here is a list of what each
language does not currenly handle.

## In all languages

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

## Java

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

## Scheme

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

## C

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

## Meson

* **The grammar is looser than Meson's.**  It accepts what Meson
  rejects only after parsing, or as a matter of style: two statements on
  one line, `or` and `and` at the start of a continued line, a nested
  `?:`, `+=` to an index, a positional argument after a keyword
  argument, a number with a leading zero, and a byte order mark.  It
  rejects `name = value` as an argument, which Meson parses and then
  reports.
* **A string ends with its line** unless it is in triple quotes.  Meson
  lets a string in single quotes go on to the next line, with a warning.
  A string in double quotes is an error in both, here as text that no
  rule matches.
* **Format strings are single tokens:** the `@name@` in `f'…'` is not a
  reference to `name`, so a renaming that changes it is not found there.
* **`testcase` and `endtestcase`,** the blocks of Meson's own tests, are
  keywords only where they open and close such a block: `testcase`
  followed by an identifier, and `endtestcase` at the start of a
  statement, where no variable of that name can then be assigned.
* **There are no scopes,** as in Meson, so renamings are guessed from
  the difference (`TokenRenaming`), as for C.  `subdir()` is not
  followed: each file is compared by itself.
* **Only the file names choose Meson:** `meson.build`, `meson.options`
  and `meson_options.txt`, or a name that ends in one of them.

## Word

* A word is a run of letters, digits, `_` and combining marks.  Every punctuation mark and symbol is a token of its
  own, so `3.14` and `e-mail` are three tokens each.
* Renaming is not recognized.

## Byte

* Each byte is a token, so the bytes of a multi-byte UTF-8 character
  are separate tokens.  A line ends only at `\n`.
* Renaming is not recognized.
