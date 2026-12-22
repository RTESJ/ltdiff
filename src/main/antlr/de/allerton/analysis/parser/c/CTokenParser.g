//----------------------------------------------------------------------------
// The token parser of C: a file is the list of the tokens of CLexer, with
// its comments, as the Word parser makes a list of words.  Since nothing
// is parsed, it takes any C, including the lines of the preprocessor.
//----------------------------------------------------------------------------

parser grammar CTokenParser;

options
{
  tokenVocab = CLexer;
  output = AST;
  ASTLabelType = TokenAST;
  superClass = TokenParser;
}

@header
{
  package de.allerton.analysis.parser.c;

  import de.allerton.analysis.parser.SourceStream;
  import de.allerton.analysis.parser.SymbolTable;
  import de.allerton.analysis.parser.TokenAST;
  import de.allerton.analysis.parser.TokenAdaptor;
  import de.allerton.analysis.parser.TokenParser;
  import de.allerton.analysis.parser.c.lexer.CLexer;
  import java.io.IOException;
  import java.io.InputStream;
}

@members
{
  /** The list of the tokens and comments of the C source s. */
  public static TokenAST makeAST(InputStream s, SymbolTable sym)
    throws IOException, RecognitionException
  {
    CLexer lexer = new CLexer(new SourceStream(s, false));
    CTokenParser parser = new CTokenParser(new CommonTokenStream(lexer));
    parser.setTreeAdaptor(new TokenAdaptor(lexer.getComments()));
    return siblings(parser.file().getTree());
  }
}

file : ( ~EOF )* EOF ;
