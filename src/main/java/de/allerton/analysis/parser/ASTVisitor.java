package de.allerton.analysis.parser;

/**
 *
 */
import java.io.PrintStream;

/**
 * Simple class to dump the contents of a TokenAST to the output
 */
public class ASTVisitor
{
  protected int level = 0;
  protected PrintStream out;

  public ASTVisitor(PrintStream out)
  {
    this.out = out;
  }

  private void tabs()
  {
    for (int i = 0; i < level; i++) out.print("   ");
  }

  public void visit(TokenAST node)
  {
    // Flatten this level of the tree if it has no children
    boolean flatten = /* false */ true;
    TokenAST node2;
    for (node2 = node; node2 != null ; node2 = node2.getNextSibling())
      {
        if (node2.getFirstChild() != null)
          {
            flatten = false;
            break;
          }
      }

    for (node2 = node; node2 != null; node2 = node2.getNextSibling())
      {
        if (!flatten || node2 == node) tabs();

        if (node2.getText() == null) out.print("nil");
        else out.print(node2.getText());

        out.print(" [" + node2.getType() + "] ");

        if (flatten) out.print(" ");
        else out.println("");

        if ( node2.getFirstChild() != null )
          {
            level++;
            visit(node2.getFirstChild());
            level--;
          }
      }

    if (flatten) out.println("");
  }
}
