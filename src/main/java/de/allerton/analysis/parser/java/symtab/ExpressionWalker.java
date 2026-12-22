package de.allerton.analysis.parser.java.symtab;

import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.parser.java.expression.ExpressionTreeParser;

/**
 * The walker of the expressions of a symbol table: the generated
 * ExpressionTreeParser, given what it asks of the table.
 */
class ExpressionWalker extends ExpressionTreeParser
{
  private final SymbolTable table;

  ExpressionWalker(SymbolTable table) { this.table = table; }

  /** The method that token calls, or null. */
  private MethodDef lookupMethod(TokenAST token)
  {
    Reference ref = (Reference)table.lookupRef(token);
    Definition def;
    if (ref != null &&
        (def = (Definition)ref.getDefinition()) instanceof MethodDef)
      return (MethodDef)def;
    return null;
  }

  @Override
  protected boolean[] finalParameters(TokenAST token)
  {
    MethodDef method = lookupMethod(token);
    if (method == null) return null;
    Object[] params = method.getParameters(table);
    if (params == null) return null;
    boolean[] declFinal = new boolean[params.length];
    for (int i = params.length - 1; i >= 0; i--)
      if (params[i] instanceof VariableDef)
        {
          VariableDef param = (VariableDef)params[i];
          Modifiers mods = param.getModifiers();
          if (mods != null) declFinal[i] = mods.isFinal();
          // special rule for primitive parameters:
          if (param.getType() instanceof PrimitiveDef) declFinal[i] = true;
        }
    return declFinal;
  }

  @Override
  protected void setPureReference(TokenAST token)
  {
    Reference ref = (Reference)table.lookupRef(token);
    if (ref != null) ref.setPureReference(true);
  }
}
