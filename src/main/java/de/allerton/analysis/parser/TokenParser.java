package de.allerton.analysis.parser;

import org.antlr.runtime.BitSet;
import org.antlr.runtime.IntStream;
import org.antlr.runtime.MismatchedTokenException;
import org.antlr.runtime.Parser;
import org.antlr.runtime.RecognitionException;
import org.antlr.runtime.RecognizerSharedState;
import org.antlr.runtime.TokenStream;

/**
 * The superclass of the ANTLR 3 parsers, which build trees of TokenAST
 * nodes with a TokenAdaptor.
 *
 * On a syntax error, a rule reports it, skips tokens and adds no tree,
 * as in ANTLR 2: it does not make up a missing token, which would have
 * no place in the source.
 */
public abstract class TokenParser extends Parser
{
  protected TokenParser(TokenStream input, RecognizerSharedState state)
  {
    super(input, state);
  }

  /**
   * The nodes of tree, for the tree a parser returns: the children of a
   * list, linked as siblings, without parent, as ANTLR 2 returned them.
   */
  public static TokenAST siblings(Object tree)
  {
    TokenAST root = (TokenAST)tree;
    if (root == null || !root.isNil()) return root;
    TokenAST first = (TokenAST)root.getFirstChildOrComment();
    for (TokenAST node = first; node != null;
         node = (TokenAST)node.getNextSiblingOrComment())
      node.setParent(null);
    return first;
  }

  protected Object recoverFromMismatchedToken(IntStream input, int type,
                                              BitSet follow)
    throws RecognitionException
  {
    throw new MismatchedTokenException(type, input);
  }

  public Object recoverFromMismatchedSet(IntStream input,
                                         RecognitionException e,
                                         BitSet follow)
    throws RecognitionException
  {
    throw e;
  }

  /** Lines count from 0 in the tokens, from 1 in messages. */
  public String getErrorHeader(RecognitionException e)
  {
    String header = "line " + (e.line + 1) + ":" + e.charPositionInLine;
    String source = getSourceName();
    return (source == null) ? header : source + " " + header;
  }
}
