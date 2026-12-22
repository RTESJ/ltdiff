/*
 * The parser for a Meson comment: the tree of its tokens.
 */
parser grammar MesonCommentParser;

options
{
  tokenVocab = MesonCommentLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
}

@header
{
  package de.allerton.analysis.parser.meson;

  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenParser;
}

// The comment ends before the end of its line, unless a backslash
// continues the line.
comment
  : hash=HASH
    ( HASH | WORD | PUNCTUATION | SPECIALS )* (NEWLINE!)?
        { root_0 = TokenAST.tree(INODE_COMMENT, "comment", root_0);
          root_0.setComment(true);
          root_0.setPosition(((TokenAST)$hash).getPosition()); }
  ;
