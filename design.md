# The design of ltdiff

The *linearized tree differencer* (ltdiff) compares two versions of a
file by its tokens rather than by its lines.  It simulates the comparison
of parse trees with the comparison of token strings: each file is parsed,
its tree is linearized into the string of its tokens, the brackets that
give the tree its shape included, and the strings are compared with a
suffix tree in near linear time; the trees then decide where a change
begins and ends.  It finds which blocks of tokens were kept, moved, copied,
inserted, or deleted and, where possible, which names were
renamed, so that a renamed variable is shown as a renaming rather than as
a change at every place it is used.  The current design supports Java,
Scheme, C, and Meson, as well as simple text formats. There is a README.md,
which describes how to build and run it, as well as a limitations.md
describing what is not yet handled.

## Requirements

The main requirement is to make a better trade-off of accuracy versus
applicability and performance[^thesis]. Ltdiff should know as much
of the structure of a program as helps, without becoming a program for
a single language.  Language handling should be separated from the
difference computation.

### What a comparison shows

1. **Changes, not layout.**  A difference is a change of the tokens of a
   file.  White space, indentation, and line ends are not compared, so a
   file that was only reformatted or pretty-printed shows no change.
   A change within a line shows just the tokens that changed.  Only Byte
   compares every byte.
2. **Accuracy.** No difference is missed and none is invented.  Every
   token of both files is shown as kept in place, moved, copied,
   inserted, deleted, or renamed.
3. **Both comments and code.** Changes to comments are as important as
   changes to code, since they tell what the code does. A change to them
   matters to a reader.  The parser can distinguish between the two.
4. **Intentional.** Moves and copies are found as such, not as a deletion
   at one place and an insertion at another.  A single token, such as an
   operator or a keyword, is no move or copy: it shows as inserted.
5. **Change boundaries follow the syntax.**  Bracketed groups and the
   blocks that keywords such as `if` … `endif` delimit are compared as a
   whole: the brackets of base and variant are paired the same way, so a
   method inserted after another shows as one insertion, not as the end
   of one method and most of the next.[^boundary]
6. **Renaming.** A name changed consistently, at its
   definition and its uses, is shown as one renaming, not as a delete and
   an add at each place it occurs.  A pair of definitions is recognized
   as renaming by how well their references correspond, how similar their
   definitions are, and how similar their bodies are.  With a symbol table
   (Java, Scheme), a renaming follows the scopes of the language and can
   span files; without one (C, Meson), it is found from the difference.
7. **The same change shows the same way.**  Against one base, a change
   is placed the same way in every difference, so that a merge sees one
   change, not two.

### What can be compared

8. **Language-aware, not language-dependent.**  The difference itself
   uses no knowledge of a language: a language supplies a parser,
   generated from a grammar, and, for renamings and merging, a symbol
   table, renaming rules, and the compatibility of its constructs.  Adding
   a language touches only these.
9. **Language support.** Java up to 25, R5RS Scheme, C without expanding
   the preprocessor, Meson build files, any text by words, and any file
   by bytes.  The full analysis (renamings and merging) is meant for
   lexically scoped languages without a preprocessor that works apart
   from the syntax; C and Meson are compared by their tokens and
   structure only.  The language follows from the file names unless it
   is given.
10. **Malformed input.** Code that does not compile is compared in full:
    work in progress, a file with a syntax error, or code for another
    version of the language.  A syntax error may cost structure but never
    text, and is reported.
11. **The file can be rebuilt from its tree.** The parser keeps every
    token, in leaves, in the order of the file, so that a token and its
    place in the tree map to each other, and a merge can write out its
    result.
12. **Unicode.** Text is UTF-8, and identifiers and words may contain any
    letter of the Unicode version of the Java that builds the lexers.
13. **Input flexibility.** Two files or two directories are compared; for
    two directories, each pair of differing files opens a tab of its own.
    A file on one side only is compared with an empty file, as
    `git difftool` and `git difftool --dir-diff` use `/dev/null` for the
    missing file.  Several files of one program can
    also be compared together, so that renaming detection can be followed
    across multiple files.

### Merging

14. **Three-way merge.** Two variants of one base merge into a version
    that holds the changes of both, from the command line.
15. **Fewer false conflicts.**  Two changes conflict when one can affect
    the result of the other, not merely because they are at the same
    place.  Changes at the same place that cannot affect each other, such
    as two methods of different names, are both kept.
16. **Disjointness.** Conflicts that do not share a place are found and
    resolved where the renamings tell how: when one variant renames a name
    and the other adds a use of the old name, the merge renames the use.
    Resolution is heuristic; finding and isolating conflicts comes first.

### Usage

17. **Interactively, also for large files.** The difference takes near
    linear time in the length of the files in practice, though quadratic
    at worst, and each tab is computed in the background, as many at once
    as there are processors.
18. **Side by side.** Base at the left, variant at the right, each pane 80
    columns wide at least, the window as high as the screen; it does not
    change its size when tabs open.  A bar for each file gives an overview
    of its changes, and lines between the bars link the matching ranges.
    The display is a Java Bean, so that other tools, such as a revision
    control front end, can embed it.
19. **Tabs as in a web browser.** Tabs can be reordered, dragged to
    another window or out into a new one, and closed singly; all windows
    can be closed at once.  Without
    files, the window opens empty, and files or directories are chosen
    into new tabs.
20. **Navigation.** Each pane counts its changes of each kind, moves to
    the next and previous one, searches its text incrementally, and
    shows its syntax errors.  A tab can be reloaded on its own, or all
    tabs of a window at once.
21. **Configurable colors.** Each kind of change has its own color, kept
    in `~/.ltdiff` as a Lisp S-expression, which a user may also edit by
    hand.
22. **Messages.** Messages are available in English, German, Portuguese,
    and Italian.
23. **Build and run.** `mvn package` builds one executable jar; it runs on
    Java 17 or later.  It also packs the jar, the scripts, and the manual
    page into a distribution, `target/ltdiff-*.tar.gz`, by
    `src/assembly/dist.xml`.

## Overview

Each file pair comparison runs through several steps as depicted below.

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

A package is either written by hand or generated, never both.  The
packages written by hand are in `src/main/java`; the table ends with the
other sources written by hand:

| Package | Contents |
|---|---|
| `de.allerton.analysis.difference` | `DifferencerEngine`, which computes the difference of a pair of files |
| `….analysis.merge` | the three-way merge: `MergeEngine`, and `Merge`, which combines two differences and resolves their conflicts |
| `….analysis.language` | `Language`, which loads a language by name, and one subclass per language: `Java`, `C`, `Scheme`, `Meson`, `Word`, and `Byte`; `Template` is a fill-in for new ones and is not compiled |
| `….analysis.parser` | tokens and trees shared by all languages (`TokenAST`, `TokenAdaptor`, `SourceStream`), their `SyntaxError`s, the generic `SymbolTable`, `Definition`, and `Reference`, and the sets of files to compare (`VersionSet`, `VersionEntry`) |
| `….analysis.parser.java.symtab` | the Java symbol table, with `ExpressionWalker`, which gives `ExpressionTreeParser` what it asks of the table |
| `….analysis.parser.scheme.symtab` | the Scheme symbol table |
| `….analysis.parser.c.symtab` | an old C symbol table (`SymbolTable`, `Scope`), which only `CParser` uses |
| `….analysis.parser.bytes` | `ByteToken`, the token of the Byte language |
| `….analysis.suffix` | the token difference: `ChunkList`, `Atom`, the suffix `Tree`, `MatchMatrix`, and `Difference` |
| `de.allerton.util` | `Chain`, a linked list, and the `Walker` interface for tree walks |
| `….analysis.renaming` | the renaming framework: `Renaming`, `Comparison`, `DefinitionFact`, `Mapping`, `TokenMapper`, `TokenRenaming`, and `RenamingStatistics`; the Java and Scheme rules are in `src/main/resources/…/renaming` |
| `de.allerton.ltdiff` | the application: `Differencer` (main class), `DiffWindow`, `Configuration`, `ColorsDialog`, `ButtonBar`, `Help` |
| `….ltdiff.compare` | the comparison display: `Differencer` bean, `DifferenceMapper`, and the range and connection bars |
| `….ltdiff.util` | file listing, sorting, `ForkUpdate` for background work, `Constrain` for grid bag layouts, and `ResourceHelper`, which loads the images of the application |
| `….ltdiff.doc` | `ResourceHelper`, which finds the help page that the bundle of the help names; the pages are in `src/main/resources/…/ltdiff/doc` |
| `de.allerton.s_expression` | `SExpression`, which reads and writes Lisp S-expressions, for `~/.ltdiff` |
| `de.allerton.lamerge` | `LanguageAwareMerge`, the three-way merge on the command line (`bin/lamerge`), shaped for git mergetool and, through `bin/lamerge-driver`, for a git merge driver |
| `src/main/antlr` | the ANTLR 3 grammars |
| `src/build/java` | `UnicodeClasses`, which writes the Unicode character classes into the grammars |
| `src/assembly` | `dist.xml`, which lays out the distribution: `bin`, `lib/ltdiff.jar`, and `man` under `ltdiff` |
| `src/test/java` | the JUnit tests: `DifferenceTest`, the difference of two versions of a Java file, on the versions in `src/test/resources/de/allerton/analysis/difference`, among them `SymbolTable` before and after its reformatting; `LanguageAwareMergeTest`, the three-way merge through lamerge, on the variants in `src/test/resources/de/allerton/lamerge`; and `OsgiMergeTest`, on merges from the history of the OSGi specification project in `src/test/resources/osgi`, under the Apache License 2.0 |
| `eltdiff/src` | `de.allerton.eltdiff`, the Eclipse plug-in: `LtdiffViewer`, a content merge viewer of the compare editor that embeds a `Differencer` through SWT_AWT, and its `LtdiffViewerCreator`; Maven does not build it, as it needs Eclipse's bundles |

The generated packages are written by ANTLR, from the grammars in
`src/main/antlr`, into `target/generated-sources/antlr3`.  To change one
of their classes, change its grammar.

| Package | Contents |
|---|---|
| `….analysis.parser.java` | `JavaParser`, the Java grammar |
| `….analysis.parser.java.lexer` | `JavaLexer`, with `JavaCommentLexer` and `JavaCommentParser`, which split its comments |
| `….analysis.parser.java.expression` | `ExpressionTreeParser`, the tree grammar that walks the expressions of the symbol table to mark its pure references |
| `….analysis.parser.scheme` | `SchemeParser`, the R5RS grammar |
| `….analysis.parser.scheme.lexer` | `SchemeLexer`, with `SchemeCommentLexer` and `SchemeCommentParser` |
| `….analysis.parser.c` | `CTokenParser`, which makes the token list of C, and `CParser`, a full C grammar, which the C language does not use |
| `….analysis.parser.c.lexer` | `CLexer`, with `CCommentLexer` and `CCommentParser` |
| `….analysis.parser.meson` | `MesonLexer` and `MesonParser`, with `MesonCommentLexer` and `MesonCommentParser` |
| `….analysis.parser.word` | `WordLexer` and `WordParser` |

### Package dependencies

The packages under `de.allerton.analysis` form layers, each using only
those below it:

1. `difference` and `merge`, the engines, use `language`, `renaming`,
   `parser`, and `suffix`.
2. `language` plugs a language together: it uses its parser package
   (`parser.java`, `parser.scheme`, `parser.c`, `parser.meson`,
   `parser.word`, or `parser.bytes`), its lexer and symbol table, its
   renaming rules (`renaming.java` or `renaming.scheme`), `renaming`,
   and `suffix`.
3. `renaming.java` and `renaming.scheme` use `renaming`, their symbol
   table, `parser`, and `suffix`; `renaming` uses `parser`, `suffix`,
   and `de.allerton.util`.
4. The Java, Scheme, and C parsers have three layers each: the grammar
   (`parser.java`, `parser.scheme`, `parser.c`) uses the symbol table
   (`parser.java.symtab`, `parser.scheme.symtab`, `parser.c.symtab`),
   and both use the lexer (`parser.java.lexer`, `parser.scheme.lexer`,
   `parser.c.lexer`) for its token types.  The Java symbol table also
   runs a tree grammar, `parser.java.expression`, which uses only
   `parser`: it asks the table through methods that `ExpressionWalker`,
   in the symbol table, overrides.  The other parser packages and all of
   these use `parser`, and some of them use `suffix`.
5. `parser` uses `suffix`: tokens implement `suffix.Atom`, and `Token`,
   `Block`, and `ParserResult` hold a `ChunkList`.
6. `suffix`, the token difference, uses only `de.allerton.util`.

`Merge` belongs to `merge` rather than to `suffix`, since it judges
conflicts by the trees and symbol tables of the parser and by
`Language.compatibility`.

There are no cycles among them.

The application forms layers as well:

1. `de.allerton.ltdiff` uses `ltdiff.compare`, `ltdiff.doc`,
   `ltdiff.util`, and `de.allerton.s_expression`, and of the analysis
   `difference`, `language`, `parser`, and `suffix`.
2. Its comparison display, `ltdiff.compare`, uses `ltdiff.util` and
   `de.allerton.util`, and of the analysis `language`, `renaming`,
   `parser`, and `suffix`.
3. `ltdiff.util` and `ltdiff.doc` use no other package of ltdiff.

Above both stand the two front ends that nothing uses: `lamerge` uses
the analysis `merge`, `language`, and `parser`, and the plug-in
`eltdiff` uses `de.allerton.ltdiff` and the analysis `language`.

So no package of ltdiff is part of a cycle.

## Tokens and trees

Each language parses a file into a tree of `TokenAST` nodes.  The leaves
are the tokens of the file; the inner nodes, whose types are the
`INODE_…` tokens of a grammar, group them into the syntax of the
language: a class, a method, a statement, an expression.

* **Every token is kept.**  The grammars do not drop the brackets,
  parentheses, semicolons, or keywords that a compiler's tree would leave
  out, since the difference is computed on the tokens and has to show
  every one of them.
* **A syntax error costs structure, not text.**  The lexer makes a
  token of text that no rule matches, and puts it in the tree like a
  comment, where the parser does not see it (`TokenLexer.nextToken`).  A
  parser rule that fails keeps what it took, the tokens it skipped to
  recover included: the trees that the rules within it completed, and
  its other tokens and comments as a flat list (`TokenAdaptor.errorNode`).
  So every token is compared, though around an error the tree is flatter
  and the symbol table may lack the definitions and references of the
  code there (see limitations.md for how far an error reaches in each
  language).  The errors are shown in the header of each text: how many
  syntax errors its file has; the tip lists them, and a click selects the
  next one.  They are also printed on standard error.
* **Line ends and white space are not compared.**  `SourceStream` turns
  `\r\n` and `\r` into `\n`, and white space only separates tokens, so
  two files that differ only in line ends or indentation compare as
  equal.  Only Byte sees such changes.
* **Comments are tokens too.**  A separate comment lexer and parser for
  each language split a comment into tokens, and `TokenAdaptor` puts them
  into the tree in the order of the file, so that `getNextSiblingOrComment`
  and `getFirstChildOrComment` walk the tokens and comments in order.
* **Text is UTF-8,** read by `SourceStream`.  Identifiers, symbols,
  and words may contain any Unicode letter.  The lexers share character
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
| Meson | `MesonLexer`, `MesonParser` (Meson 1.12) | none | `TokenRenaming`, from the difference |
| Word | `WordLexer`, `WordParser` | none | none |
| Byte | each byte of the file | none | none |

`Language.getLanguage(name)` loads `de.allerton.analysis.language.Name`
by name; an unknown name gives Word.  The application picks the language
from `--language` or the file name.

The grammars are lenient on purpose: they accept code that a compiler
rejects as long as its tokens fall into the right structure, since a
difference has no use for the compiler's checks.  Java accepts `x(3)(4)`
or `new int[4][][3] {…}`; Meson accepts what Meson rejects only after
parsing or as a matter of style, such as two statements on one line,
`or` at the start of a continued line, a nested `?:`, `+=` to an index,
a positional argument after a keyword argument, a number with a leading
zero, or a byte order mark.

Scheme has no static types, so every definition in its symbol table is
a variable; its keywords are recognized in any case, as R5RS has it.

C is not parsed: a C file is the list of its tokens and comments, so the
preprocessor need not be expanded.  Directives and macro bodies are
tokens like any others, and the names in them are matched as such.
Without a parser there are no syntax errors; the lexer accepts nearly
anything, such as `$` in identifiers, `@`, the numbers of C23 with digit
separators and any suffix, and unclosed character and string literals,
which end with their line.  `CParser.g` is a full C grammar; it is still
generated, but the C language does not use it.  As there are no scopes,
renamings are found from the difference by `TokenRenaming`.

Meson nests blocks with keywords instead of brackets: `if` … `endif`,
`foreach` … `endforeach`, and `testcase` … `endtestcase` in Meson's own
tests.  The lexer marks `if` and `foreach` as group starts balanced by
their closers, as it marks an opening bracket (`balance`), and the
parser makes `testcase` one when it sees an identifier after it.  The
parser puts each opening keyword and its closer under the same node,
with any `elif` and `else` in a node of its own between them, so the
bracket rule (below) matches them as a pair.  A new line ends a
statement except within brackets; it is no token, so the lexer marks
the last token of the line as a terminator, and the parser asks for it
where a line end decides, as between `foo` and a `(…)` on the next
line.  Meson has no scopes, so renamings are found from the difference
by `TokenRenaming`, as for C.  A file is Meson by its name: `meson.build`,
`meson.options` or `meson_options.txt`, or a name that ends in one of
them, as git difftool's temporary copies do.

Word and Byte know no names, so they find no renamings.  A word is a run
of letters, digits, `_`, and combining marks, and every other character
but white space is a token of its own, so `3.14` and `e-mail` are three
tokens each.  In Byte each byte is a token, so the bytes of a multi-byte
UTF-8 character are separate tokens, and a line ends only at `\n`.

## The difference

`Tree` builds a suffix tree of the base's chunks with McCreight's
algorithm, in time linear in the length of the base.  `Tree.difference`
covers the variant's chunks with the fewest blocks taken from the base,
in time linear in the length of the variant; `MatchMatrix` holds the
candidate matches as tiles in the plane of base and variant positions.
Two tokens are equal when their type and text are, and so are the types
of their parents (`TokenAST.equals`).  After a syntax error the parser's
recovery can give the following tokens other parents, and they then
match nothing in the other file.

The longest chain of matches that are in the same order in both files is
marked as the *up sequence*: that is the text that stayed where it was.
Its length counts each token four and each match three less
(`Tile.getMaxLength`, with `TOKEN_SCORE` and `MATCH_COST`), so a single
token counts a quarter of a token in a longer match, and of two chains
with as many tokens the one of fewer, longer matches wins.  Otherwise
single dots, commas, and words scattered through a rewritten comment
outweigh a statement that stayed, which then shows as moved.  The result is a `Difference`, a chain of
blocks:

* `MatchBlock`: variant tokens copied from the base, either in order
  (`isUpBlock`) or moved or copied from elsewhere (`isCopyBlock`); a
  copy block shorter than `MatchMatrix.MIN_COPY`, two tokens, becomes an
  insertion (`demoteShortCopies`), before the gaps are slid and again
  whenever the bracket rule cuts a copy short;
* `InsertBlock`: variant tokens not in the base;
* `RenameBlock` and `RenameInsertBlock`, which the renaming adds (see
  below).

Base tokens that no block covers were deleted.  `TokenMapper` maps each
base token to the variant tokens that match it; the renaming uses it to
find a base token's counterpart.

The covering is greedy: each match is as long as the base allows, and
the next one starts where it ends, so a shorter match that lies in place
inside a longer one from elsewhere is no tile of the plane.
`realignCopyBlocks` therefore diffs each run of copies again against the
base between the up blocks around it.  When the copies end on text that
the base holds right after the match of the short up block that follows
them, that block joins the run (`isTransposed`).  This happens when a
reformatting adds a brace before a block: the added brace matches the
old one, and the block between them would show as deleted and inserted.

A common start can also take the first tokens of a moved block, such as
`public int`, for the same tokens of what follows it, and the move then
shows as two adjacent copies from different places.  After the bracket
rule, `joinCopies` joins two adjacent copies into one where the base
holds the tokens of one right next to the source of the other.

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
  closing brackets of the end likewise).  The middle is diffed on its
  own, so a bracket kept for a partner in the middle needs the middle to
  match that partner to the partner of its counterpart; where it does
  not, the end stops before the bracket and the middle is diffed again
  (`keptEnds`).  Otherwise a method moved to the end of a class would
  have its end matched to the end of the method that was last.
* **Canonical gaps.**  `slideGaps` moves each insertion and each deletion
  between two up blocks to a canonical place among those that the
  repeating tokens next to it allow.  The preferences, in falling order,
  are these: the gap's brackets pair among themselves, it ends with a
  token that ends a unit, it follows such a token, it does not start
  with one, it ends with a terminator, and it follows one.  A token ends
  a unit when it is a terminator but no bracket, such as a semicolon or
  the last token of a line; every closing bracket is a terminator too.
  So a gap breaks after a semicolon rather than before it.  A place
  whose brackets do not pair is not taken when moving there would move a
  bracket into the gap or out of it, as that bracket was matched to its
  own group.  The plane places such a gap wherever its splitting into
  matches happened to end, so without this two differences against one
  base could place the same change differently, and a merge took it for
  two changes.  Adjacent insertions are joined first, so that a gap is
  one block.
* **The final check.**  `enforceBrackets` checks every matched bracket of
  the slid difference.  When a bracket of an up block has its partner
  inserted, the partner is matched to the partner of the counterpart
  instead, if that keeps the up blocks in order and that base bracket is
  free or held by a bracket that breaks the rule itself.  This moves the
  closing bracket that an inserted method or block shifted onto the
  wrong group back to its own.  Any other bracket that breaks the rule
  becomes an insertion of its own.  Sliding comes first because the
  plane can shift an inserted block by a few tokens onto the brackets
  around it, such as `) ; } if (…) { …` for `if (…) { … ) ; }`: the
  check would unmatch those brackets, while sliding puts the gap back on
  its own group.  The gaps the check makes are slid in turn, and the
  rule is checked again after that.

The rule is checked on the finished difference rather than in the
search of the plane, since `Tile.mark` and `TreeTrimmer` still move the
ends of the blocks after the search.  `TreeTrimmer` moves the token
before a block into it only where the base token before the block's
match is the same, so that a block never matches different tokens.  It
takes the last token of the block before only where that block ends
right before the token: across a gap, an equal token is another one.
`Tile.mark` extends the next match of the up sequence back over equal
tokens, but not past the end of the last block in either sequence, so
that no two up blocks match the same base token, even where a short
match lies between them.  `TreeTrimmer` can shorten an up block to
nothing; the empty block keeps its place in the base, which can lie
after the matches that follow it, and a merge aligning by base
positions would follow it.  `removeEmptyBlocks` deletes such blocks
last, as `mapCopyBlocks` walks the blocks in step with the tiles.  The
result keeps the rule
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
   for Java variables, methods, classes, type parameters, and labels), a
   `DefinitionFact` is inserted into a Drools session.
2. The `facts-for-…` rules call back into `Renaming` to collect evidence,
   which comes as `Comparison` facts between a base definition and a
   variant definition, each with a similarity and a relevance:
   * `compareDefinition`: the variant token where the base definition's
     name is (`findInVariant`).  The nearest matched tokens on either side
     of the name must enclose as many changed tokens in the variant as in
     the base, each of the same type, since a renaming changes the text of
     tokens, not their kinds.  The run is usually the name alone, but can
     be longer, as for both uses of a renamed variable in Scheme's
     `(* r r)`;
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
`compareReferences`.  A language asks for these passes with
`isSummaryNeeded` and `isXReferenceNeeded`; only Java does.  The
references go to temporary files, deleted when ltdiff ends, and a file
that cannot be read is skipped.  The application compares one pair of
files at a time, so it does not use these passes.

## The Java symbol table

`parser.java.symtab.SymbolTable` is built in two phases.

**Parsing.**  The actions of `JavaParser.g` call gateway methods
(`defineClass`, `defineMethod`, `defineVariable`, `reference`, …) that
create definitions in a stack of scopes:

| Definition | For |
|---|---|
| `PackageDef` | a package |
| `ClassDef`, `InterfaceDef` | a class, enum, or record; an interface or annotation type |
| `MethodDef` | a method or constructor; also a catch clause and initializers |
| `BlockDef` | a block that opens a scope |
| `VariableDef` | a field, record component, parameter, local, or pattern variable |
| `LabelDef` | a statement label |
| `TypeParameterDef` | a type parameter of a class, interface, record, method, or constructor |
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
   interfaces; field, parameter, and return types; and bounds.  Type parameters
   are resolved first in each scope, since the method signatures use
   their erasures.  Each definition gets its signature (`getSignature`),
   such as `Box.add(java.lang.Object)` for `add(T)`.
2. `resolveReferences` resolves each queued expression with
   `ExpressionWalker` and `expressionType`, which computes the type of
   each subexpression and resolves the names in it: a name in a postfix
   expression (`a.b(c).d`) is looked up in the type of what comes before
   it (`postfixLookup`), with `variableLookup` and `methodLookup`, which
   follow super classes and interfaces and choose among overloads by
   applicability.

`resolveType` finds the type a name means: a primitive type; a type
declared around its use (`findLocalType`): a type parameter of the
innermost generic declaration, or a local class, interface, or record
declared earlier in a method or block; a member class, also inherited;
a class of the package or an import; and otherwise a class that the
symbol table loads.

**Classes that are not parsed** come from summaries of other files or by
reflection from the class path of ltdiff itself: `DummyClass`,
`DummyMethod`, and `DummyVariable` read a class's members lazily.  The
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

What is not covered is listed in limitations.md.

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

`Merge.print` writes a conflict that remains as git writes one in its
diff3 style, so that git and the tools that know its conflicts find it:
markers of seven characters, or as many as `Merge.setMarkerSize` sets,
`<<<<<<<` before the left text, `|||||||` before the base text,
`=======` before the right text, and `>>>>>>>` after it, each followed
by the label that `Merge.setLabels` gives, if any.  lamerge takes both
from its options, which `bin/lamerge-driver` fills from the `%L`, `%X`,
`%S`, and `%Y` that git gives a merge driver, and the language from
`%P`, since the files git gives it have no extension.  A
`DeleteConflictBlock`, where one side deleted text that the
other changed, has the same form, with no text on the side that deleted
it.  Deletions on both sides are taken together where they are equal or
apart; where they overlap otherwise, what each side kept is a conflict.
A side only deletes where it has nothing but matches in order: a
renaming is a change, even where it matches a token of the base
elsewhere.
Unlike git's, a conflict begins and ends with its tokens rather
than with whole lines.

Between the tokens, `Merge.print` copies the text of their sources, which
`MergeEngine` gives through `Merge.setSources`, so tabs, trailing blanks,
and empty lines stay as they were.  Between two tokens that follow each
other in a source, it copies what lies between them there; for two
tokens of the base, it merges that text in three ways with what lies
between the tokens that stand for them in the variants, so that a
variant that only indented keeps its change, and the left variant wins
where both changed it.  Where the merge goes from one source to another,
it copies what lies before or after the token of the variant.  The first
token after a marker is indented as on its line.  Without sources, or
where the positions of the tokens do not index them, as for the bytes of
a file that is not ASCII,
`Merge.print` lays the tokens out by their lines and columns instead,
with spaces for tabs.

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
  syntax errors its file has.  A button between the two headers, just
  above the bar, reloads the pair of the tab.  The tool bar reloads all
  tabs of its window, opens new ones, or sets the colors.  A comparison
  that fails with an exception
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
the ANTLR runtime, and slf4j-simple) whose main class is
`de.allerton.ltdiff.Differencer`.  `bin/ltdiff` starts it.
`checkstyle.xml` holds the code style, which Eclipse checks through
`.checkstyle`: two-space indentation, no tabs, lines of at most 100
characters.

After a Java release with a new Unicode version, update the character
classes of the lexers with

    java src/build/java/UnicodeClasses.java \
      $(grep -rl "BEGIN generated Unicode classes" src/main/antlr)

[^thesis]: J. J. Hunt, *Extensible, Language-Aware Differencing and
    Merging*, doctoral thesis, University of Karlsruhe, aicas GmbH,
    Karlsruhe 2002, chapters 2 and 6 to 8.

[^boundary]: The thesis shows this match boundary problem in its figure
    2.1: `getHeight()` inserted between `getWidth()` and `getLength()`.
