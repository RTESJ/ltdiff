# Limitations of the parsers

Ltdiff does not support everything.  Here is a list of what each
language does not currently handle.  What ltdiff leaves out on purpose,
such as white space and line ends, which are not compared, is described
in design.md.

## In all languages

* **Syntax errors flatten the tree.**  Every token is still compared
  (see design.md), but around an error the tree is flatter, and the
  symbol table may lack the definitions and references of the code
  there, so fewer renamings are found.  How far an error reaches depends
  on the language and on where it is (see below).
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
  "Cannot resolve", "Cannot walk", or "Error in Tree-Walker" on standard
  error, and goes on.
* **Unicode escapes** (`\u0062`) are understood only in character and
  string literals.  Anywhere else they are a lexer error: `a\u0062c` is
  lexed as `a`, `\`, and `u0062c`.
* **Identifier characters:** besides letters, digits, and combining marks,
  Java allows currency symbols (`€`), connector punctuation (`‿`), and
  ignorable format characters in identifiers.  The lexer reports these
  as errors and splits the identifier there.
* **Module directives** are read as words, names, and commas, and their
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
  `|a b|`, bytevectors `#u8(…)`, string escapes other than `\"`, `\\`,
  and `\n`, and character names other than `#\space` and `#\newline`
  (`#\tab` is read as `#\t` and `ab`).
* **Errors often reach the whole file:** one unbalanced parenthesis, a
  square bracket, or a bytevector anywhere leaves the whole file a flat
  list of tokens.
* **Identifiers** follow R5RS: `->string` is read as `-` and `>string`.
* **Macro uses** are parsed as procedure calls.  So forms that newer
  standards or libraries define as macros, such as `let-values`,
  `define-record-type`, or `case-lambda`, define nothing: the names they
  bind are references.
* **No cross-file references:** the symbol table resolves names within a
  file only.  It records no external definitions, and nothing reads the
  summaries it saves, so several files compared at once are not related
  at all, and `DifferencerEngine` skips both of its passes for them.

## C

* **An unclosed comment** takes in the rest of the file.
* **Renamings are guessed** from the difference, without scopes: a name
  renamed in one function and kept in another is found only if the new
  name was not used in the base.
* **C++** is not recognized by its extensions: only `.c` and `.h` choose
  C.  As C, it mostly lexes,
  but a raw string `R"(…)"` is split into `R` and a string.

## Meson

* **`name = value` as an argument** is a syntax error, which Meson
  parses and then reports.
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
* **`subdir()` is not followed:** each file is compared by itself.
