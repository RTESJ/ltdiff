package de.allerton.analysis.parser.java.symtab;

/**
 *
 */
import java.io.*;
import java.util.*;
import de.allerton.analysis.parser.TokenAST;
import de.allerton.analysis.suffix.Atom;
import de.allerton.analysis.parser.SymbolTable;
import de.allerton.analysis.parser.Reference;
import de.allerton.analysis.parser.Definition;

/**
 * Simple class to dump the contents of a TokenAST to the output
 */
public class ASTVisitor extends de.allerton.analysis.parser.ASTVisitor {
  private SymbolTable table;

  public ASTVisitor(SymbolTable table, PrintStream out) {
    super(out);
    this.table = table;
  }
    
  public void visit(TokenAST startNode) {
    line = column = 0;
    refs = new Vector();
    visitNode(startNode);
  }

  private int line, column;
  private Vector refs;

  private void print(TokenAST token) {
    int targetLine = ((de.allerton.analysis.parser.Token)token).getLine();
    int targetColumn = ((de.allerton.analysis.parser.Token)token).getColumn();
    for (; line<targetLine; line++) {
      out.println();
      annotateLastLine();
      column = 0;
    }

    Reference ref = (Reference)table.lookupRef((Atom)token);
    if (ref != null)
      refs.addElement(ref);

    for (; column<targetColumn; column++)
      out.print(" ");
    out.print(token.getText());
    column += token.getText().length();
  }

  private void annotateLastLine()
  {
    for (Enumeration elements = refs.elements(); elements.hasMoreElements(); ) {
      Reference ref = (Reference)elements.nextElement();
      out.print("\t\t> "+ ref.getName() +
                        (ref.isPureReference() ? " (TRUE)" : " (FALSE)"));
      Definition def = (ref != null ? (Definition)ref.getDefinition():null);
      if (def != null /*&& 
                        !(def instanceof DummyVariable ||
                        def instanceof DummyClass ||
                        def instanceof DummyMethod)*/)
        out.println(" [resolved]"); //"+def.getQualifiedName()+"]");
      else
        out.println();
    }
    refs.clear();
  }
  
  private void visitNode(TokenAST startNode) {
    TokenAST node;
        
    for (node = startNode; node != null;
         node = ((TokenAST)node).getNextSiblingOrComment()) {
            
      if (((TokenAST)node).getFirstChildOrComment() == null) {
//      Definition def = (ref != null ? (Definition)ref.getDefinition():null);
//      if (def != null /*&& 
//                        !(def instanceof DummyVariable ||
//                        def instanceof DummyClass ||
//                        def instanceof DummyMethod)*/)
//        out.println(def+" ["+def.getQualifiedName()+"]");

        print(node);
      } else {
        visitNode(((TokenAST)node).getFirstChildOrComment());
      }
    }
  }
}
