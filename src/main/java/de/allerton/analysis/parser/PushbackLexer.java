package de.allerton.analysis.parser;
/**
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/PushbackLexer.java.rca $
 * $Revision: 1.8 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:22 2009 $
 * $State: Released $
 */
import de.allerton.analysis.parser.TokenAST;
import antlr.TokenStream;
import antlr.TokenStreamException;
import antlr.CharScanner;
import antlr.Token;
import java.io.IOException;

public class PushbackLexer implements TokenStream {
    private TokenAST token = null;
    private CharScanner scanner = null;
    
    public PushbackLexer(CharScanner scanner) {
	this.scanner = scanner;
	setup();
    }

    public CharScanner getScanner() { return scanner; }

    private void setup() {
	scanner.setTokenObjectClass("de.allerton.analysis.parser.TokenAST");
    }

    public void pushback(TokenAST token) {
	this.token = token;
    }
    
    public Token nextToken() throws TokenStreamException {
	if (token == null) return scanner.nextToken();
	TokenAST tmp = token;
	token = null;
	return tmp;
    }
}
