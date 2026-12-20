// $ANTLR 2.7.1: "expressionTree.g" -> "ExpressionTreeParser.java"$

  /** An expression parser for the "special" Java Grammar.
   * @author Guido Malpohl (malpohl@gmx.de)
   */

  /*
   * $Source: /home/rce/archive/src/java/de/allerton/analysis/parser/java/expressionTree.g.rca $
   * $Revision: 1.7 $
   * $Aliases: Release_5.0_beta_1 $
   * $Author: jjh $
   * $Date: Wed Jul 26 14:46:05 2006 $
   * $State: Stable $
   */
  
	package de.allerton.analysis.parser.java;
	
	import de.allerton.analysis.parser.TokenAST;
	import java.util.*;
	import de.allerton.analysis.parser.java.symtab.*;

import antlr.TreeParser;
import antlr.Token;
import antlr.collections.AST;
import antlr.RecognitionException;
import antlr.ANTLRException;
import antlr.NoViableAltException;
import antlr.MismatchedTokenException;
import antlr.SemanticException;
import antlr.collections.impl.BitSet;
import antlr.ASTPair;
import antlr.collections.impl.ASTArray;


public class ExpressionTreeParser extends antlr.TreeParser
       implements ExpressionTreeParserTokenTypes
 {

	private SymbolTable table;

	// additional methods:

	public void setSymbolTable(SymbolTable value) {
		table = value;
	}

	private MethodDef lookupMethod(TokenAST token) {
  		Reference ref = (Reference)table.lookupRef(token);
		Definition def = null;
		if (ref != null &&
			(def=(Definition)ref.getDefinition()) instanceof MethodDef)
			return (MethodDef)def;
		else
			return null;
	}

  	private boolean[] finalParameters(TokenAST token) {
		//System.err.println("***********************************");
		//System.err.println("METHOD-token: "+token);
		MethodDef method = lookupMethod(token);
		//System.err.println("METHOD-def.:  "+method);
		if (method == null) return null;
		Object[] params = method.getParameters(table);
		//System.err.println("METHOD-par.:  "+params.length);
	if (params == null) return null;
	else
      {
		boolean[] declFinal = new boolean[params.length];
		for (int i=params.length-1; i>=0; i--) {
			//System.err.print("Parameter "+i+":  ");
	  		if (params[i] instanceof VariableDef) {
				Modifiers mods;
  				if ((mods=((VariableDef)params[i]).getModifiers()) != null) {
					declFinal[i] = mods.isFinal();
				} 
				// special rule for primitive parameters:
				if (((VariableDef)params[i]).getType()
						instanceof PrimitiveDef) {
					//System.err.print("PRIMITIVE ");
					declFinal[i] = true;
				}
			} else
				declFinal[i] = false;
			//System.err.println(declFinal[i]);
		}
		return declFinal;
      }
  	}

  	private boolean getFinal(boolean[] declFinal, int index) {
		return ((declFinal == null || declFinal.length <= index) ?
				false : declFinal[index]);
  	}
  
  	private void setPureReference(TokenAST token) {
	    //System.err.println(":::::::::::::::::::::::::::::::::");
		//System.err.println("PURE: "+token);
  		Reference ref = (Reference)table.lookupRef(token);
		if (ref == null) return;
		//System.err.println("found: "+ref);
		ref.setPureReference(true);
  	}
public ExpressionTreeParser() {
	tokenNames = _tokenNames;
}

	public final void expression(AST _t,
		boolean rhs
	) throws RecognitionException {
		
		TokenAST expression_AST_in = (TokenAST)_t;
		
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case INODE_EXPRESSION:
		{
			AST __t2 = _t;
			TokenAST tmp1_AST_in = (TokenAST)_t;
			match(_t,INODE_EXPRESSION);
			_t = _t.getFirstChild();
			expression_content(_t,rhs);
			_t = _retTree;
			_t = __t2;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_NAME:
		case INODE_ASSIGNMENT_EXPR:
		case INODE_COND_TEST_EXPR:
		case INODE_LOGICAL_EXPR:
		case INODE_INCL_OR_EXPR:
		case INODE_EXCL_OR_EXPR:
		case INODE_AND_EXPR:
		case INODE_EQUAL_EXPR:
		case INODE_REL_EXPR:
		case INODE_SHIFT_EXPR:
		case INODE_ADD_EXPR:
		case INODE_MULT_EXPR:
		case INODE_CAST_EXPR:
		case INODE_POSTFIX_EXPR:
		case INODE_PRIMARY_EXPR:
		case INODE_NEW_EXPR:
		case INODE_UNARY_EXPR:
		case INODE_INSTANCE_EXPR:
		case INODE_CONSTANT:
		case BNOT:
		case LNOT:
		case LITERAL_this:
		case LITERAL_super:
		case LITERAL_null:
		case NUM_INT:
		case CHAR_LITERAL:
		case STRING_LITERAL:
		case NUM_FLOAT:
		case LITERAL_true:
		case LITERAL_false:
		{
			expression_content(_t,rhs);
			_t = _retTree;
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		_retTree = _t;
	}
	
	public final void expression_content(AST _t,
		boolean rhs
	) throws RecognitionException {
		
		TokenAST expression_content_AST_in = (TokenAST)_t;
		TokenAST dump=null;
		
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case INODE_ASSIGNMENT_EXPR:
		{
			AST __t8 = _t;
			TokenAST tmp2_AST_in = (TokenAST)_t;
			match(_t,INODE_ASSIGNMENT_EXPR);
			_t = _t.getFirstChild();
			assignmentExpression(_t,rhs);
			_t = _retTree;
			_t = __t8;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_COND_TEST_EXPR:
		{
			AST __t9 = _t;
			TokenAST tmp3_AST_in = (TokenAST)_t;
			match(_t,INODE_COND_TEST_EXPR);
			_t = _t.getFirstChild();
			conditionalExpression(_t);
			_t = _retTree;
			_t = __t9;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_LOGICAL_EXPR:
		{
			AST __t10 = _t;
			TokenAST tmp4_AST_in = (TokenAST)_t;
			match(_t,INODE_LOGICAL_EXPR);
			_t = _t.getFirstChild();
			logicalExpression(_t);
			_t = _retTree;
			_t = __t10;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_INCL_OR_EXPR:
		{
			AST __t11 = _t;
			TokenAST tmp5_AST_in = (TokenAST)_t;
			match(_t,INODE_INCL_OR_EXPR);
			_t = _t.getFirstChild();
			inclusiveOrExpression(_t);
			_t = _retTree;
			_t = __t11;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_EXCL_OR_EXPR:
		{
			AST __t12 = _t;
			TokenAST tmp6_AST_in = (TokenAST)_t;
			match(_t,INODE_EXCL_OR_EXPR);
			_t = _t.getFirstChild();
			exclusiveOrExpression(_t);
			_t = _retTree;
			_t = __t12;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_AND_EXPR:
		{
			AST __t13 = _t;
			TokenAST tmp7_AST_in = (TokenAST)_t;
			match(_t,INODE_AND_EXPR);
			_t = _t.getFirstChild();
			andExpression(_t);
			_t = _retTree;
			_t = __t13;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_EQUAL_EXPR:
		{
			AST __t14 = _t;
			TokenAST tmp8_AST_in = (TokenAST)_t;
			match(_t,INODE_EQUAL_EXPR);
			_t = _t.getFirstChild();
			equalityExpression(_t);
			_t = _retTree;
			_t = __t14;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_REL_EXPR:
		{
			AST __t15 = _t;
			TokenAST tmp9_AST_in = (TokenAST)_t;
			match(_t,INODE_REL_EXPR);
			_t = _t.getFirstChild();
			relationalExpression(_t);
			_t = _retTree;
			_t = __t15;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_INSTANCE_EXPR:
		{
			AST __t16 = _t;
			TokenAST tmp10_AST_in = (TokenAST)_t;
			match(_t,INODE_INSTANCE_EXPR);
			_t = _t.getFirstChild();
			instanceExpression(_t);
			_t = _retTree;
			_t = __t16;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_SHIFT_EXPR:
		{
			AST __t17 = _t;
			TokenAST tmp11_AST_in = (TokenAST)_t;
			match(_t,INODE_SHIFT_EXPR);
			_t = _t.getFirstChild();
			shiftExpression(_t,rhs);
			_t = _retTree;
			_t = __t17;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_ADD_EXPR:
		{
			AST __t18 = _t;
			TokenAST tmp12_AST_in = (TokenAST)_t;
			match(_t,INODE_ADD_EXPR);
			_t = _t.getFirstChild();
			additiveExpression(_t);
			_t = _retTree;
			_t = __t18;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_MULT_EXPR:
		{
			AST __t19 = _t;
			TokenAST tmp13_AST_in = (TokenAST)_t;
			match(_t,INODE_MULT_EXPR);
			_t = _t.getFirstChild();
			multiplicativeExpression(_t);
			_t = _retTree;
			_t = __t19;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_UNARY_EXPR:
		{
			AST __t20 = _t;
			TokenAST tmp14_AST_in = (TokenAST)_t;
			match(_t,INODE_UNARY_EXPR);
			_t = _t.getFirstChild();
			unaryExpression(_t);
			_t = _retTree;
			_t = __t20;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_CAST_EXPR:
		case BNOT:
		case LNOT:
		{
			unaryExpressionNotPlusMinus(_t);
			_t = _retTree;
			break;
		}
		case INODE_POSTFIX_EXPR:
		{
			AST __t21 = _t;
			TokenAST tmp15_AST_in = (TokenAST)_t;
			match(_t,INODE_POSTFIX_EXPR);
			_t = _t.getFirstChild();
			postfixExpression(_t,rhs);
			_t = _retTree;
			_t = __t21;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_NEW_EXPR:
		{
			AST __t22 = _t;
			TokenAST tmp16_AST_in = (TokenAST)_t;
			match(_t,INODE_NEW_EXPR);
			_t = _t.getFirstChild();
			newExpression(_t);
			_t = _retTree;
			_t = __t22;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_CONSTANT:
		{
			AST __t23 = _t;
			TokenAST tmp17_AST_in = (TokenAST)_t;
			match(_t,INODE_CONSTANT);
			_t = _t.getFirstChild();
			constant(_t);
			_t = _retTree;
			_t = __t23;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_NAME:
		{
			dump=identifier(_t,rhs);
			_t = _retTree;
			break;
		}
		case LITERAL_this:
		{
			TokenAST tmp18_AST_in = (TokenAST)_t;
			match(_t,LITERAL_this);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_null:
		{
			TokenAST tmp19_AST_in = (TokenAST)_t;
			match(_t,LITERAL_null);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_super:
		{
			TokenAST tmp20_AST_in = (TokenAST)_t;
			match(_t,LITERAL_super);
			_t = _t.getNextSibling();
			break;
		}
		case NUM_INT:
		case CHAR_LITERAL:
		case STRING_LITERAL:
		case NUM_FLOAT:
		case LITERAL_true:
		case LITERAL_false:
		{
			constant(_t);
			_t = _retTree;
			break;
		}
		case INODE_PRIMARY_EXPR:
		{
			AST __t24 = _t;
			TokenAST tmp21_AST_in = (TokenAST)_t;
			match(_t,INODE_PRIMARY_EXPR);
			_t = _t.getFirstChild();
			primaryExpression(_t,rhs);
			_t = _retTree;
			_t = __t24;
			_t = _t.getNextSibling();
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		_retTree = _t;
	}
	
	public final void parameterList(AST _t,
		TokenAST method
	) throws RecognitionException {
		
		TokenAST parameterList_AST_in = (TokenAST)_t;
		boolean[] declFinal = null;
		int i = 0;
		
		
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case INODE_PARAMETER_LIST:
		{
			AST __t4 = _t;
			TokenAST tmp22_AST_in = (TokenAST)_t;
			match(_t,INODE_PARAMETER_LIST);
			_t = _t.getFirstChild();
			declFinal = finalParameters(method); i=0;
			expression(_t,getFinal(declFinal,i));
			_t = _retTree;
			{
			_loop6:
			do {
				if (_t==null) _t=ASTNULL;
				if ((_t.getType()==COMMA)) {
					TokenAST tmp23_AST_in = (TokenAST)_t;
					match(_t,COMMA);
					_t = _t.getNextSibling();
					i++;
					expression(_t,getFinal(declFinal,i));
					_t = _retTree;
				}
				else {
					break _loop6;
				}
				
			} while (true);
			}
			_t = __t4;
			_t = _t.getNextSibling();
			break;
		}
		case RPAREN:
		{
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		_retTree = _t;
	}
	
	public final void assignmentExpression(AST _t,
		boolean rhs
	) throws RecognitionException {
		
		TokenAST assignmentExpression_AST_in = (TokenAST)_t;
		
		expression(_t,false);
		_t = _retTree;
		{
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case ASSIGN:
		{
			TokenAST tmp24_AST_in = (TokenAST)_t;
			match(_t,ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case PLUS_ASSIGN:
		{
			TokenAST tmp25_AST_in = (TokenAST)_t;
			match(_t,PLUS_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case MINUS_ASSIGN:
		{
			TokenAST tmp26_AST_in = (TokenAST)_t;
			match(_t,MINUS_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case STAR_ASSIGN:
		{
			TokenAST tmp27_AST_in = (TokenAST)_t;
			match(_t,STAR_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case DIV_ASSIGN:
		{
			TokenAST tmp28_AST_in = (TokenAST)_t;
			match(_t,DIV_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case MOD_ASSIGN:
		{
			TokenAST tmp29_AST_in = (TokenAST)_t;
			match(_t,MOD_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case SR_ASSIGN:
		{
			TokenAST tmp30_AST_in = (TokenAST)_t;
			match(_t,SR_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case BSR_ASSIGN:
		{
			TokenAST tmp31_AST_in = (TokenAST)_t;
			match(_t,BSR_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case SL_ASSIGN:
		{
			TokenAST tmp32_AST_in = (TokenAST)_t;
			match(_t,SL_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case BAND_ASSIGN:
		{
			TokenAST tmp33_AST_in = (TokenAST)_t;
			match(_t,BAND_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case BXOR_ASSIGN:
		{
			TokenAST tmp34_AST_in = (TokenAST)_t;
			match(_t,BXOR_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		case BOR_ASSIGN:
		{
			TokenAST tmp35_AST_in = (TokenAST)_t;
			match(_t,BOR_ASSIGN);
			_t = _t.getNextSibling();
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		}
		expression(_t,rhs);
		_t = _retTree;
		_retTree = _t;
	}
	
	public final void conditionalExpression(AST _t) throws RecognitionException {
		
		TokenAST conditionalExpression_AST_in = (TokenAST)_t;
		
		expression(_t,true);
		_t = _retTree;
		TokenAST tmp36_AST_in = (TokenAST)_t;
		match(_t,QUESTION);
		_t = _t.getNextSibling();
		expression(_t,true);
		_t = _retTree;
		TokenAST tmp37_AST_in = (TokenAST)_t;
		match(_t,COLON);
		_t = _t.getNextSibling();
		expression(_t,true);
		_t = _retTree;
		_retTree = _t;
	}
	
	public final void logicalExpression(AST _t) throws RecognitionException {
		
		TokenAST logicalExpression_AST_in = (TokenAST)_t;
		
		expression(_t,true);
		_t = _retTree;
		{
		_loop31:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==LOR||_t.getType()==LAND)) {
				{
				if (_t==null) _t=ASTNULL;
				switch ( _t.getType()) {
				case LOR:
				{
					TokenAST tmp38_AST_in = (TokenAST)_t;
					match(_t,LOR);
					_t = _t.getNextSibling();
					break;
				}
				case LAND:
				{
					TokenAST tmp39_AST_in = (TokenAST)_t;
					match(_t,LAND);
					_t = _t.getNextSibling();
					break;
				}
				default:
				{
					throw new NoViableAltException(_t);
				}
				}
				}
				expression(_t,true);
				_t = _retTree;
			}
			else {
				break _loop31;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void inclusiveOrExpression(AST _t) throws RecognitionException {
		
		TokenAST inclusiveOrExpression_AST_in = (TokenAST)_t;
		
		expression(_t,true);
		_t = _retTree;
		{
		_loop34:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==BOR)) {
				TokenAST tmp40_AST_in = (TokenAST)_t;
				match(_t,BOR);
				_t = _t.getNextSibling();
				expression(_t,true);
				_t = _retTree;
			}
			else {
				break _loop34;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void exclusiveOrExpression(AST _t) throws RecognitionException {
		
		TokenAST exclusiveOrExpression_AST_in = (TokenAST)_t;
		
		expression(_t,true);
		_t = _retTree;
		{
		_loop37:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==BXOR)) {
				TokenAST tmp41_AST_in = (TokenAST)_t;
				match(_t,BXOR);
				_t = _t.getNextSibling();
				expression(_t,true);
				_t = _retTree;
			}
			else {
				break _loop37;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void andExpression(AST _t) throws RecognitionException {
		
		TokenAST andExpression_AST_in = (TokenAST)_t;
		
		expression(_t,true);
		_t = _retTree;
		{
		_loop40:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==BAND)) {
				TokenAST tmp42_AST_in = (TokenAST)_t;
				match(_t,BAND);
				_t = _t.getNextSibling();
				equalityExpression(_t);
				_t = _retTree;
			}
			else {
				break _loop40;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void equalityExpression(AST _t) throws RecognitionException {
		
		TokenAST equalityExpression_AST_in = (TokenAST)_t;
		
		expression(_t,true);
		_t = _retTree;
		{
		_loop44:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==NOT_EQUAL||_t.getType()==EQUAL)) {
				{
				if (_t==null) _t=ASTNULL;
				switch ( _t.getType()) {
				case NOT_EQUAL:
				{
					TokenAST tmp43_AST_in = (TokenAST)_t;
					match(_t,NOT_EQUAL);
					_t = _t.getNextSibling();
					break;
				}
				case EQUAL:
				{
					TokenAST tmp44_AST_in = (TokenAST)_t;
					match(_t,EQUAL);
					_t = _t.getNextSibling();
					break;
				}
				default:
				{
					throw new NoViableAltException(_t);
				}
				}
				}
				expression(_t,true);
				_t = _retTree;
			}
			else {
				break _loop44;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void relationalExpression(AST _t) throws RecognitionException {
		
		TokenAST relationalExpression_AST_in = (TokenAST)_t;
		
		expression(_t,true);
		_t = _retTree;
		{
		_loop48:
		do {
			if (_t==null) _t=ASTNULL;
			if (((_t.getType() >= LT && _t.getType() <= GE))) {
				{
				if (_t==null) _t=ASTNULL;
				switch ( _t.getType()) {
				case LT:
				{
					TokenAST tmp45_AST_in = (TokenAST)_t;
					match(_t,LT);
					_t = _t.getNextSibling();
					break;
				}
				case GT:
				{
					TokenAST tmp46_AST_in = (TokenAST)_t;
					match(_t,GT);
					_t = _t.getNextSibling();
					break;
				}
				case LE:
				{
					TokenAST tmp47_AST_in = (TokenAST)_t;
					match(_t,LE);
					_t = _t.getNextSibling();
					break;
				}
				case GE:
				{
					TokenAST tmp48_AST_in = (TokenAST)_t;
					match(_t,GE);
					_t = _t.getNextSibling();
					break;
				}
				default:
				{
					throw new NoViableAltException(_t);
				}
				}
				}
				expression(_t,true);
				_t = _retTree;
			}
			else {
				break _loop48;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void instanceExpression(AST _t) throws RecognitionException {
		
		TokenAST instanceExpression_AST_in = (TokenAST)_t;
		
		expression(_t,true);
		_t = _retTree;
		TokenAST tmp49_AST_in = (TokenAST)_t;
		match(_t,LITERAL_instanceof);
		_t = _t.getNextSibling();
		typeSpec(_t);
		_t = _retTree;
		_retTree = _t;
	}
	
	public final void shiftExpression(AST _t,
		boolean rhs
	) throws RecognitionException {
		
		TokenAST shiftExpression_AST_in = (TokenAST)_t;
		
		expression(_t,false);
		_t = _retTree;
		{
		_loop67:
		do {
			if (_t==null) _t=ASTNULL;
			if (((_t.getType() >= SL && _t.getType() <= BSR))) {
				{
				if (_t==null) _t=ASTNULL;
				switch ( _t.getType()) {
				case SL:
				{
					TokenAST tmp50_AST_in = (TokenAST)_t;
					match(_t,SL);
					_t = _t.getNextSibling();
					break;
				}
				case SR:
				{
					TokenAST tmp51_AST_in = (TokenAST)_t;
					match(_t,SR);
					_t = _t.getNextSibling();
					break;
				}
				case BSR:
				{
					TokenAST tmp52_AST_in = (TokenAST)_t;
					match(_t,BSR);
					_t = _t.getNextSibling();
					break;
				}
				default:
				{
					throw new NoViableAltException(_t);
				}
				}
				}
				expression(_t,true);
				_t = _retTree;
			}
			else {
				break _loop67;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void additiveExpression(AST _t) throws RecognitionException {
		
		TokenAST additiveExpression_AST_in = (TokenAST)_t;
		
		expression(_t,true);
		_t = _retTree;
		{
		_loop71:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==PLUS||_t.getType()==MINUS)) {
				{
				if (_t==null) _t=ASTNULL;
				switch ( _t.getType()) {
				case PLUS:
				{
					TokenAST tmp53_AST_in = (TokenAST)_t;
					match(_t,PLUS);
					_t = _t.getNextSibling();
					break;
				}
				case MINUS:
				{
					TokenAST tmp54_AST_in = (TokenAST)_t;
					match(_t,MINUS);
					_t = _t.getNextSibling();
					break;
				}
				default:
				{
					throw new NoViableAltException(_t);
				}
				}
				}
				expression(_t,true);
				_t = _retTree;
			}
			else {
				break _loop71;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void multiplicativeExpression(AST _t) throws RecognitionException {
		
		TokenAST multiplicativeExpression_AST_in = (TokenAST)_t;
		
		expression(_t,true);
		_t = _retTree;
		{
		_loop75:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==STAR||_t.getType()==DIV||_t.getType()==MOD)) {
				{
				if (_t==null) _t=ASTNULL;
				switch ( _t.getType()) {
				case STAR:
				{
					TokenAST tmp55_AST_in = (TokenAST)_t;
					match(_t,STAR);
					_t = _t.getNextSibling();
					break;
				}
				case DIV:
				{
					TokenAST tmp56_AST_in = (TokenAST)_t;
					match(_t,DIV);
					_t = _t.getNextSibling();
					break;
				}
				case MOD:
				{
					TokenAST tmp57_AST_in = (TokenAST)_t;
					match(_t,MOD);
					_t = _t.getNextSibling();
					break;
				}
				default:
				{
					throw new NoViableAltException(_t);
				}
				}
				}
				expression(_t,true);
				_t = _retTree;
			}
			else {
				break _loop75;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void unaryExpression(AST _t) throws RecognitionException {
		
		TokenAST unaryExpression_AST_in = (TokenAST)_t;
		
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case INC:
		{
			TokenAST tmp58_AST_in = (TokenAST)_t;
			match(_t,INC);
			_t = _t.getNextSibling();
			expression(_t,false);
			_t = _retTree;
			break;
		}
		case DEC:
		{
			TokenAST tmp59_AST_in = (TokenAST)_t;
			match(_t,DEC);
			_t = _t.getNextSibling();
			expression(_t,false);
			_t = _retTree;
			break;
		}
		case MINUS:
		{
			TokenAST tmp60_AST_in = (TokenAST)_t;
			match(_t,MINUS);
			_t = _t.getNextSibling();
			expression(_t,true);
			_t = _retTree;
			break;
		}
		case PLUS:
		{
			TokenAST tmp61_AST_in = (TokenAST)_t;
			match(_t,PLUS);
			_t = _t.getNextSibling();
			expression(_t,true);
			_t = _retTree;
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		_retTree = _t;
	}
	
	public final void unaryExpressionNotPlusMinus(AST _t) throws RecognitionException {
		
		TokenAST unaryExpressionNotPlusMinus_AST_in = (TokenAST)_t;
		
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case BNOT:
		{
			TokenAST tmp62_AST_in = (TokenAST)_t;
			match(_t,BNOT);
			_t = _t.getNextSibling();
			expression(_t,true);
			_t = _retTree;
			break;
		}
		case LNOT:
		{
			TokenAST tmp63_AST_in = (TokenAST)_t;
			match(_t,LNOT);
			_t = _t.getNextSibling();
			expression(_t,true);
			_t = _retTree;
			break;
		}
		case INODE_CAST_EXPR:
		{
			AST __t78 = _t;
			TokenAST tmp64_AST_in = (TokenAST)_t;
			match(_t,INODE_CAST_EXPR);
			_t = _t.getFirstChild();
			TokenAST tmp65_AST_in = (TokenAST)_t;
			match(_t,LPAREN);
			_t = _t.getNextSibling();
			{
			if (_t==null) _t=ASTNULL;
			switch ( _t.getType()) {
			case INODE_NAME:
			{
				classTypeSpec(_t);
				_t = _retTree;
				break;
			}
			case LITERAL_void:
			case LITERAL_boolean:
			case LITERAL_byte:
			case LITERAL_char:
			case LITERAL_short:
			case LITERAL_int:
			case LITERAL_float:
			case LITERAL_long:
			case LITERAL_double:
			{
				builtInTypeSpec(_t);
				_t = _retTree;
				break;
			}
			default:
			{
				throw new NoViableAltException(_t);
			}
			}
			}
			TokenAST tmp66_AST_in = (TokenAST)_t;
			match(_t,RPAREN);
			_t = _t.getNextSibling();
			expression(_t,true);
			_t = _retTree;
			_t = __t78;
			_t = _t.getNextSibling();
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		_retTree = _t;
	}
	
	public final void postfixExpression(AST _t,
		boolean rhs
	) throws RecognitionException {
		
		TokenAST postfixExpression_AST_in = (TokenAST)_t;
		TokenAST id1 = null;
		TokenAST id2 = null;
		Vector names = new Vector();
		boolean method = false;
		TokenAST tmp = null;
		
		
		{
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case INODE_PRIMARY_EXPR:
		{
			AST __t82 = _t;
			TokenAST tmp67_AST_in = (TokenAST)_t;
			match(_t,INODE_PRIMARY_EXPR);
			_t = _t.getFirstChild();
			primaryExpression(_t,rhs);
			_t = _retTree;
			_t = __t82;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_NEW_EXPR:
		case INODE_CONSTANT:
		case LITERAL_void:
		case LITERAL_boolean:
		case LITERAL_byte:
		case LITERAL_char:
		case LITERAL_short:
		case LITERAL_int:
		case LITERAL_float:
		case LITERAL_long:
		case LITERAL_double:
		case LPAREN:
		case LITERAL_this:
		case LITERAL_super:
		case LITERAL_null:
		{
			primaryExpression(_t,rhs);
			_t = _retTree;
			break;
		}
		case INODE_NAME:
		{
			AST __t83 = _t;
			TokenAST tmp68_AST_in = (TokenAST)_t;
			match(_t,INODE_NAME);
			_t = _t.getFirstChild();
			id1 = (TokenAST)_t;
			match(_t,IDENT);
			_t = _t.getNextSibling();
			_t = __t83;
			_t = _t.getNextSibling();
			names.addElement(id1);
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		}
		{
		method = false;
		{
		_loop90:
		do {
			if (_t==null) _t=ASTNULL;
			switch ( _t.getType()) {
			case DOT:
			{
				TokenAST tmp69_AST_in = (TokenAST)_t;
				match(_t,DOT);
				_t = _t.getNextSibling();
				{
				if (_t==null) _t=ASTNULL;
				switch ( _t.getType()) {
				case IDENT:
				{
					id2 = (TokenAST)_t;
					match(_t,IDENT);
					_t = _t.getNextSibling();
					names.addElement(id2);
					break;
				}
				case LITERAL_this:
				{
					TokenAST tmp70_AST_in = (TokenAST)_t;
					match(_t,LITERAL_this);
					_t = _t.getNextSibling();
					names.addElement(null);
					break;
				}
				case LITERAL_class:
				{
					TokenAST tmp71_AST_in = (TokenAST)_t;
					match(_t,LITERAL_class);
					_t = _t.getNextSibling();
					names.addElement(null);
					break;
				}
				case INODE_NEW_EXPR:
				{
					AST __t87 = _t;
					TokenAST tmp72_AST_in = (TokenAST)_t;
					match(_t,INODE_NEW_EXPR);
					_t = _t.getFirstChild();
					newExpression(_t);
					_t = _retTree;
					_t = __t87;
					_t = _t.getNextSibling();
					names.addElement(null);
					break;
				}
				case LITERAL_super:
				{
					TokenAST tmp73_AST_in = (TokenAST)_t;
					match(_t,LITERAL_super);
					_t = _t.getNextSibling();
					names.addElement(null);
					break;
				}
				default:
				{
					throw new NoViableAltException(_t);
				}
				}
				}
				break;
			}
			case LBRACK:
			{
				{
				TokenAST tmp74_AST_in = (TokenAST)_t;
				match(_t,LBRACK);
				_t = _t.getNextSibling();
				{
				if (_t==null) _t=ASTNULL;
				switch ( _t.getType()) {
				case INODE_NAME:
				case INODE_EXPRESSION:
				case INODE_ASSIGNMENT_EXPR:
				case INODE_COND_TEST_EXPR:
				case INODE_LOGICAL_EXPR:
				case INODE_INCL_OR_EXPR:
				case INODE_EXCL_OR_EXPR:
				case INODE_AND_EXPR:
				case INODE_EQUAL_EXPR:
				case INODE_REL_EXPR:
				case INODE_SHIFT_EXPR:
				case INODE_ADD_EXPR:
				case INODE_MULT_EXPR:
				case INODE_CAST_EXPR:
				case INODE_POSTFIX_EXPR:
				case INODE_PRIMARY_EXPR:
				case INODE_NEW_EXPR:
				case INODE_UNARY_EXPR:
				case INODE_INSTANCE_EXPR:
				case INODE_CONSTANT:
				case BNOT:
				case LNOT:
				case LITERAL_this:
				case LITERAL_super:
				case LITERAL_null:
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				case LITERAL_true:
				case LITERAL_false:
				{
					expression(_t,false);
					_t = _retTree;
					break;
				}
				case RBRACK:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(_t);
				}
				}
				}
				TokenAST tmp75_AST_in = (TokenAST)_t;
				match(_t,RBRACK);
				_t = _t.getNextSibling();
				}
				break;
			}
			case LPAREN:
			{
				try { tmp = (TokenAST)names.lastElement(); }
						  catch(NoSuchElementException e) {}
						
				TokenAST tmp76_AST_in = (TokenAST)_t;
				match(_t,LPAREN);
				_t = _t.getNextSibling();
				parameterList(_t,tmp);
				_t = _retTree;
				TokenAST tmp77_AST_in = (TokenAST)_t;
				match(_t,RPAREN);
				_t = _t.getNextSibling();
				method = true;
				break;
			}
			default:
			{
				break _loop90;
			}
			}
		} while (true);
		}
		}
		{
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case INC:
		case DEC:
		{
			{
			if (_t==null) _t=ASTNULL;
			switch ( _t.getType()) {
			case INC:
			{
				TokenAST tmp78_AST_in = (TokenAST)_t;
				match(_t,INC);
				_t = _t.getNextSibling();
				break;
			}
			case DEC:
			{
				TokenAST tmp79_AST_in = (TokenAST)_t;
				match(_t,DEC);
				_t = _t.getNextSibling();
				break;
			}
			default:
			{
				throw new NoViableAltException(_t);
			}
			}
			}
			rhs = false;
			break;
		}
		case 3:
		{
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		}
		for (Enumeration elements = names.elements(); elements.hasMoreElements();) {
				TokenAST token = (TokenAST)elements.nextElement();
				if (token!= null && (elements.hasMoreElements() || rhs || method))
				  setPureReference(token);
			  }
			
		_retTree = _t;
	}
	
	public final void newExpression(AST _t) throws RecognitionException {
		
		TokenAST newExpression_AST_in = (TokenAST)_t;
		TokenAST lastID = null;
		
		TokenAST tmp80_AST_in = (TokenAST)_t;
		match(_t,LITERAL_new);
		_t = _t.getNextSibling();
		lastID=type(_t);
		_t = _retTree;
		{
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case LPAREN:
		{
			TokenAST tmp81_AST_in = (TokenAST)_t;
			match(_t,LPAREN);
			_t = _t.getNextSibling();
			parameterList(_t,lastID);
			_t = _retTree;
			TokenAST tmp82_AST_in = (TokenAST)_t;
			match(_t,RPAREN);
			_t = _t.getNextSibling();
			{
			if (_t==null) _t=ASTNULL;
			switch ( _t.getType()) {
			case INODE_BLOCK:
			{
				AST __t101 = _t;
				TokenAST tmp83_AST_in = (TokenAST)_t;
				match(_t,INODE_BLOCK);
				_t = _t.getFirstChild();
				TokenAST tmp84_AST_in = (TokenAST)_t;
				if ( _t==null ) throw new MismatchedTokenException();
				_t = _t.getNextSibling();
				_t = __t101;
				_t = _t.getNextSibling();
				break;
			}
			case 3:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(_t);
			}
			}
			}
			break;
		}
		case LBRACK:
		{
			newArrayDeclarator(_t);
			_t = _retTree;
			{
			if (_t==null) _t=ASTNULL;
			switch ( _t.getType()) {
			case INODE_ARRAY_INITIALIZER:
			{
				AST __t103 = _t;
				TokenAST tmp85_AST_in = (TokenAST)_t;
				match(_t,INODE_ARRAY_INITIALIZER);
				_t = _t.getFirstChild();
				arrayInitializer(_t);
				_t = _retTree;
				_t = __t103;
				_t = _t.getNextSibling();
				break;
			}
			case 3:
			{
				break;
			}
			default:
			{
				throw new NoViableAltException(_t);
			}
			}
			}
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		}
		_retTree = _t;
	}
	
	public final void constant(AST _t) throws RecognitionException {
		
		TokenAST constant_AST_in = (TokenAST)_t;
		
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case NUM_INT:
		{
			TokenAST tmp86_AST_in = (TokenAST)_t;
			match(_t,NUM_INT);
			_t = _t.getNextSibling();
			break;
		}
		case CHAR_LITERAL:
		{
			TokenAST tmp87_AST_in = (TokenAST)_t;
			match(_t,CHAR_LITERAL);
			_t = _t.getNextSibling();
			break;
		}
		case STRING_LITERAL:
		{
			TokenAST tmp88_AST_in = (TokenAST)_t;
			match(_t,STRING_LITERAL);
			_t = _t.getNextSibling();
			break;
		}
		case NUM_FLOAT:
		{
			TokenAST tmp89_AST_in = (TokenAST)_t;
			match(_t,NUM_FLOAT);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_true:
		{
			TokenAST tmp90_AST_in = (TokenAST)_t;
			match(_t,LITERAL_true);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_false:
		{
			TokenAST tmp91_AST_in = (TokenAST)_t;
			match(_t,LITERAL_false);
			_t = _t.getNextSibling();
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		_retTree = _t;
	}
	
	public final TokenAST  identifier(AST _t,
		boolean rhs
	) throws RecognitionException {
		TokenAST lastID;
		
		TokenAST identifier_AST_in = (TokenAST)_t;
		TokenAST id1 = null;
		TokenAST id2 = null;
		Vector names = new Vector();
		lastID = null;
		
		
		AST __t61 = _t;
		TokenAST tmp92_AST_in = (TokenAST)_t;
		match(_t,INODE_NAME);
		_t = _t.getFirstChild();
		id1 = (TokenAST)_t;
		match(_t,IDENT);
		_t = _t.getNextSibling();
		names.addElement(id1); lastID=id1;
		{
		_loop63:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==DOT)) {
				TokenAST tmp93_AST_in = (TokenAST)_t;
				match(_t,DOT);
				_t = _t.getNextSibling();
				id2 = (TokenAST)_t;
				match(_t,IDENT);
				_t = _t.getNextSibling();
				names.addElement(id2); lastID=id2;
			}
			else {
				break _loop63;
			}
			
		} while (true);
		}
		_t = __t61;
		_t = _t.getNextSibling();
		for (Enumeration elements = names.elements(); elements.hasMoreElements();) {
					TokenAST token = (TokenAST)elements.nextElement();
					if (elements.hasMoreElements() || rhs)
					  setPureReference(token);
			  	  }
				
		_retTree = _t;
		return lastID;
	}
	
	public final void primaryExpression(AST _t,
		boolean rhs
	) throws RecognitionException {
		
		TokenAST primaryExpression_AST_in = (TokenAST)_t;
		
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case INODE_NEW_EXPR:
		{
			AST __t94 = _t;
			TokenAST tmp94_AST_in = (TokenAST)_t;
			match(_t,INODE_NEW_EXPR);
			_t = _t.getFirstChild();
			newExpression(_t);
			_t = _retTree;
			_t = __t94;
			_t = _t.getNextSibling();
			break;
		}
		case INODE_CONSTANT:
		{
			AST __t95 = _t;
			TokenAST tmp95_AST_in = (TokenAST)_t;
			match(_t,INODE_CONSTANT);
			_t = _t.getFirstChild();
			constant(_t);
			_t = _retTree;
			_t = __t95;
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_super:
		{
			TokenAST tmp96_AST_in = (TokenAST)_t;
			match(_t,LITERAL_super);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_this:
		{
			TokenAST tmp97_AST_in = (TokenAST)_t;
			match(_t,LITERAL_this);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_null:
		{
			TokenAST tmp98_AST_in = (TokenAST)_t;
			match(_t,LITERAL_null);
			_t = _t.getNextSibling();
			break;
		}
		case LPAREN:
		{
			TokenAST tmp99_AST_in = (TokenAST)_t;
			match(_t,LPAREN);
			_t = _t.getNextSibling();
			expression(_t,rhs);
			_t = _retTree;
			TokenAST tmp100_AST_in = (TokenAST)_t;
			match(_t,RPAREN);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_void:
		case LITERAL_boolean:
		case LITERAL_byte:
		case LITERAL_char:
		case LITERAL_short:
		case LITERAL_int:
		case LITERAL_float:
		case LITERAL_long:
		case LITERAL_double:
		{
			builtInType(_t);
			_t = _retTree;
			{
			_loop97:
			do {
				if (_t==null) _t=ASTNULL;
				if ((_t.getType()==LBRACK)) {
					TokenAST tmp101_AST_in = (TokenAST)_t;
					match(_t,LBRACK);
					_t = _t.getNextSibling();
					TokenAST tmp102_AST_in = (TokenAST)_t;
					match(_t,RBRACK);
					_t = _t.getNextSibling();
				}
				else {
					break _loop97;
				}
				
			} while (true);
			}
			TokenAST tmp103_AST_in = (TokenAST)_t;
			match(_t,DOT);
			_t = _t.getNextSibling();
			TokenAST tmp104_AST_in = (TokenAST)_t;
			match(_t,LITERAL_class);
			_t = _t.getNextSibling();
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		_retTree = _t;
	}
	
	public final void typeSpec(AST _t) throws RecognitionException {
		
		TokenAST typeSpec_AST_in = (TokenAST)_t;
		TokenAST dump = null;
		
		AST __t51 = _t;
		TokenAST tmp105_AST_in = (TokenAST)_t;
		match(_t,INODE_TYPE);
		_t = _t.getFirstChild();
		dump=type(_t);
		_t = _retTree;
		_t = __t51;
		_t = _t.getNextSibling();
		_retTree = _t;
	}
	
	public final TokenAST  type(AST _t) throws RecognitionException {
		TokenAST lastID;
		
		TokenAST type_AST_in = (TokenAST)_t;
		lastID = null;
		
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case INODE_NAME:
		{
			lastID=identifier(_t,true);
			_t = _retTree;
			break;
		}
		case LITERAL_void:
		case LITERAL_boolean:
		case LITERAL_byte:
		case LITERAL_char:
		case LITERAL_short:
		case LITERAL_int:
		case LITERAL_float:
		case LITERAL_long:
		case LITERAL_double:
		{
			builtInType(_t);
			_t = _retTree;
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		_retTree = _t;
		return lastID;
	}
	
	public final void builtInType(AST _t) throws RecognitionException {
		
		TokenAST builtInType_AST_in = (TokenAST)_t;
		
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case LITERAL_void:
		{
			TokenAST tmp106_AST_in = (TokenAST)_t;
			match(_t,LITERAL_void);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_boolean:
		{
			TokenAST tmp107_AST_in = (TokenAST)_t;
			match(_t,LITERAL_boolean);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_byte:
		{
			TokenAST tmp108_AST_in = (TokenAST)_t;
			match(_t,LITERAL_byte);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_char:
		{
			TokenAST tmp109_AST_in = (TokenAST)_t;
			match(_t,LITERAL_char);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_short:
		{
			TokenAST tmp110_AST_in = (TokenAST)_t;
			match(_t,LITERAL_short);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_int:
		{
			TokenAST tmp111_AST_in = (TokenAST)_t;
			match(_t,LITERAL_int);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_float:
		{
			TokenAST tmp112_AST_in = (TokenAST)_t;
			match(_t,LITERAL_float);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_long:
		{
			TokenAST tmp113_AST_in = (TokenAST)_t;
			match(_t,LITERAL_long);
			_t = _t.getNextSibling();
			break;
		}
		case LITERAL_double:
		{
			TokenAST tmp114_AST_in = (TokenAST)_t;
			match(_t,LITERAL_double);
			_t = _t.getNextSibling();
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		_retTree = _t;
	}
	
	public final void classTypeSpec(AST _t) throws RecognitionException {
		
		TokenAST classTypeSpec_AST_in = (TokenAST)_t;
		TokenAST dump = null;
		
		dump=identifier(_t,true);
		_t = _retTree;
		{
		_loop55:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==LBRACK)) {
				TokenAST tmp115_AST_in = (TokenAST)_t;
				match(_t,LBRACK);
				_t = _t.getNextSibling();
				TokenAST tmp116_AST_in = (TokenAST)_t;
				match(_t,RBRACK);
				_t = _t.getNextSibling();
			}
			else {
				break _loop55;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void builtInTypeSpec(AST _t) throws RecognitionException {
		
		TokenAST builtInTypeSpec_AST_in = (TokenAST)_t;
		
		builtInType(_t);
		_t = _retTree;
		{
		_loop58:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==LBRACK)) {
				TokenAST tmp117_AST_in = (TokenAST)_t;
				match(_t,LBRACK);
				_t = _t.getNextSibling();
				TokenAST tmp118_AST_in = (TokenAST)_t;
				match(_t,RBRACK);
				_t = _t.getNextSibling();
			}
			else {
				break _loop58;
			}
			
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void newArrayDeclarator(AST _t) throws RecognitionException {
		
		TokenAST newArrayDeclarator_AST_in = (TokenAST)_t;
		
		{
		int _cnt107=0;
		_loop107:
		do {
			if (_t==null) _t=ASTNULL;
			if ((_t.getType()==LBRACK)) {
				TokenAST tmp119_AST_in = (TokenAST)_t;
				match(_t,LBRACK);
				_t = _t.getNextSibling();
				{
				if (_t==null) _t=ASTNULL;
				switch ( _t.getType()) {
				case INODE_NAME:
				case INODE_EXPRESSION:
				case INODE_ASSIGNMENT_EXPR:
				case INODE_COND_TEST_EXPR:
				case INODE_LOGICAL_EXPR:
				case INODE_INCL_OR_EXPR:
				case INODE_EXCL_OR_EXPR:
				case INODE_AND_EXPR:
				case INODE_EQUAL_EXPR:
				case INODE_REL_EXPR:
				case INODE_SHIFT_EXPR:
				case INODE_ADD_EXPR:
				case INODE_MULT_EXPR:
				case INODE_CAST_EXPR:
				case INODE_POSTFIX_EXPR:
				case INODE_PRIMARY_EXPR:
				case INODE_NEW_EXPR:
				case INODE_UNARY_EXPR:
				case INODE_INSTANCE_EXPR:
				case INODE_CONSTANT:
				case BNOT:
				case LNOT:
				case LITERAL_this:
				case LITERAL_super:
				case LITERAL_null:
				case NUM_INT:
				case CHAR_LITERAL:
				case STRING_LITERAL:
				case NUM_FLOAT:
				case LITERAL_true:
				case LITERAL_false:
				{
					expression(_t,true);
					_t = _retTree;
					break;
				}
				case RBRACK:
				{
					break;
				}
				default:
				{
					throw new NoViableAltException(_t);
				}
				}
				}
				TokenAST tmp120_AST_in = (TokenAST)_t;
				match(_t,RBRACK);
				_t = _t.getNextSibling();
			}
			else {
				if ( _cnt107>=1 ) { break _loop107; } else {throw new NoViableAltException(_t);}
			}
			
			_cnt107++;
		} while (true);
		}
		_retTree = _t;
	}
	
	public final void arrayInitializer(AST _t) throws RecognitionException {
		
		TokenAST arrayInitializer_AST_in = (TokenAST)_t;
		
		TokenAST tmp121_AST_in = (TokenAST)_t;
		match(_t,LCURLY);
		_t = _t.getNextSibling();
		{
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case INODE_NAME:
		case INODE_ARRAY_INITIALIZER:
		case INODE_EXPRESSION:
		case INODE_ASSIGNMENT_EXPR:
		case INODE_COND_TEST_EXPR:
		case INODE_LOGICAL_EXPR:
		case INODE_INCL_OR_EXPR:
		case INODE_EXCL_OR_EXPR:
		case INODE_AND_EXPR:
		case INODE_EQUAL_EXPR:
		case INODE_REL_EXPR:
		case INODE_SHIFT_EXPR:
		case INODE_ADD_EXPR:
		case INODE_MULT_EXPR:
		case INODE_CAST_EXPR:
		case INODE_POSTFIX_EXPR:
		case INODE_PRIMARY_EXPR:
		case INODE_NEW_EXPR:
		case INODE_UNARY_EXPR:
		case INODE_INSTANCE_EXPR:
		case INODE_CONSTANT:
		case BNOT:
		case LNOT:
		case LITERAL_this:
		case LITERAL_super:
		case LITERAL_null:
		case NUM_INT:
		case CHAR_LITERAL:
		case STRING_LITERAL:
		case NUM_FLOAT:
		case LITERAL_true:
		case LITERAL_false:
		{
			initializer(_t);
			_t = _retTree;
			{
			_loop112:
			do {
				if (_t==null) _t=ASTNULL;
				if ((_t.getType()==COMMA)) {
					TokenAST tmp122_AST_in = (TokenAST)_t;
					match(_t,COMMA);
					_t = _t.getNextSibling();
					{
					if (_t==null) _t=ASTNULL;
					switch ( _t.getType()) {
					case INODE_NAME:
					case INODE_ARRAY_INITIALIZER:
					case INODE_EXPRESSION:
					case INODE_ASSIGNMENT_EXPR:
					case INODE_COND_TEST_EXPR:
					case INODE_LOGICAL_EXPR:
					case INODE_INCL_OR_EXPR:
					case INODE_EXCL_OR_EXPR:
					case INODE_AND_EXPR:
					case INODE_EQUAL_EXPR:
					case INODE_REL_EXPR:
					case INODE_SHIFT_EXPR:
					case INODE_ADD_EXPR:
					case INODE_MULT_EXPR:
					case INODE_CAST_EXPR:
					case INODE_POSTFIX_EXPR:
					case INODE_PRIMARY_EXPR:
					case INODE_NEW_EXPR:
					case INODE_UNARY_EXPR:
					case INODE_INSTANCE_EXPR:
					case INODE_CONSTANT:
					case BNOT:
					case LNOT:
					case LITERAL_this:
					case LITERAL_super:
					case LITERAL_null:
					case NUM_INT:
					case CHAR_LITERAL:
					case STRING_LITERAL:
					case NUM_FLOAT:
					case LITERAL_true:
					case LITERAL_false:
					{
						initializer(_t);
						_t = _retTree;
						break;
					}
					case COMMA:
					case RCURLY:
					{
						break;
					}
					default:
					{
						throw new NoViableAltException(_t);
					}
					}
					}
				}
				else {
					break _loop112;
				}
				
			} while (true);
			}
			break;
		}
		case RCURLY:
		{
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		}
		TokenAST tmp123_AST_in = (TokenAST)_t;
		match(_t,RCURLY);
		_t = _t.getNextSibling();
		_retTree = _t;
	}
	
	public final void initializer(AST _t) throws RecognitionException {
		
		TokenAST initializer_AST_in = (TokenAST)_t;
		
		if (_t==null) _t=ASTNULL;
		switch ( _t.getType()) {
		case INODE_NAME:
		case INODE_EXPRESSION:
		case INODE_ASSIGNMENT_EXPR:
		case INODE_COND_TEST_EXPR:
		case INODE_LOGICAL_EXPR:
		case INODE_INCL_OR_EXPR:
		case INODE_EXCL_OR_EXPR:
		case INODE_AND_EXPR:
		case INODE_EQUAL_EXPR:
		case INODE_REL_EXPR:
		case INODE_SHIFT_EXPR:
		case INODE_ADD_EXPR:
		case INODE_MULT_EXPR:
		case INODE_CAST_EXPR:
		case INODE_POSTFIX_EXPR:
		case INODE_PRIMARY_EXPR:
		case INODE_NEW_EXPR:
		case INODE_UNARY_EXPR:
		case INODE_INSTANCE_EXPR:
		case INODE_CONSTANT:
		case BNOT:
		case LNOT:
		case LITERAL_this:
		case LITERAL_super:
		case LITERAL_null:
		case NUM_INT:
		case CHAR_LITERAL:
		case STRING_LITERAL:
		case NUM_FLOAT:
		case LITERAL_true:
		case LITERAL_false:
		{
			expression(_t,true);
			_t = _retTree;
			break;
		}
		case INODE_ARRAY_INITIALIZER:
		{
			AST __t114 = _t;
			TokenAST tmp124_AST_in = (TokenAST)_t;
			match(_t,INODE_ARRAY_INITIALIZER);
			_t = _t.getFirstChild();
			arrayInitializer(_t);
			_t = _retTree;
			_t = __t114;
			_t = _t.getNextSibling();
			break;
		}
		default:
		{
			throw new NoViableAltException(_t);
		}
		}
		_retTree = _t;
	}
	
	
	public static final String[] _tokenNames = {
		"<0>",
		"EOF",
		"<2>",
		"NULL_TREE_LOOKAHEAD",
		"INODE_SPECIAL",
		"INODE_FILE",
		"INODE_MODULE",
		"INODE_IMPORT",
		"INODE_BLOCK",
		"INODE_CALL_ARGUMENTS",
		"INODE_DEFINE_ARGUMENTS",
		"INODE_CLASS",
		"INODE_METHOD",
		"INODE_ROUTINE",
		"INODE_VARIABLE",
		"INODE_QUALIFIERS",
		"INODE_NAME",
		"INODE_INHERIT",
		"INODE_COMMENT",
		"INODE_TYPE",
		"INODE_STATEMENT",
		"INODE_ARRAY_INITIALIZER",
		"INODE_EXPRESSION",
		"INODE_ASSIGNMENT_EXPR",
		"INODE_COND_TEST_EXPR",
		"INODE_LOGICAL_EXPR",
		"INODE_INCL_OR_EXPR",
		"INODE_EXCL_OR_EXPR",
		"INODE_AND_EXPR",
		"INODE_EQUAL_EXPR",
		"INODE_REL_EXPR",
		"INODE_SHIFT_EXPR",
		"INODE_ADD_EXPR",
		"INODE_MULT_EXPR",
		"INODE_CAST_EXPR",
		"INODE_POSTFIX_EXPR",
		"INODE_PRIMARY_EXPR",
		"INODE_NEW_EXPR",
		"INODE_UNARY_EXPR",
		"INODE_INSTANCE_EXPR",
		"INODE_PARAMETER_LIST",
		"INODE_CONSTANT",
		"DOC_COMMENT_BEGIN",
		"ML_COMMENT_BEGIN",
		"SL_COMMENT_BEGIN",
		"WORD",
		"PUNCTUATION",
		"SPECIALS",
		"NEWLINE",
		"P_STAR",
		"ML_COMMENT_END",
		"SPACE",
		"\"package\"",
		"SEMI",
		"\"import\"",
		"\"private\"",
		"\"public\"",
		"\"protected\"",
		"\"static\"",
		"\"transient\"",
		"\"final\"",
		"\"abstract\"",
		"\"native\"",
		"\"threadsafe\"",
		"\"synchronized\"",
		"\"volatile\"",
		"\"strictfp\"",
		"LBRACK",
		"RBRACK",
		"\"void\"",
		"\"boolean\"",
		"\"byte\"",
		"\"char\"",
		"\"short\"",
		"\"int\"",
		"\"float\"",
		"\"long\"",
		"\"double\"",
		"IDENT",
		"DOT",
		"STAR",
		"\"class\"",
		"\"extends\"",
		"\"implements\"",
		"COMMA",
		"\"interface\"",
		"LCURLY",
		"RCURLY",
		"ASSIGN",
		"\"throws\"",
		"LPAREN",
		"RPAREN",
		"COLON",
		"\"if\"",
		"\"else\"",
		"\"for\"",
		"\"while\"",
		"\"do\"",
		"\"break\"",
		"\"continue\"",
		"\"return\"",
		"\"switch\"",
		"\"throw\"",
		"\"case\"",
		"\"default\"",
		"\"try\"",
		"\"finally\"",
		"\"catch\"",
		"PLUS_ASSIGN",
		"MINUS_ASSIGN",
		"STAR_ASSIGN",
		"DIV_ASSIGN",
		"MOD_ASSIGN",
		"SR_ASSIGN",
		"BSR_ASSIGN",
		"SL_ASSIGN",
		"BAND_ASSIGN",
		"BXOR_ASSIGN",
		"BOR_ASSIGN",
		"QUESTION",
		"LOR",
		"LAND",
		"BOR",
		"BXOR",
		"BAND",
		"NOT_EQUAL",
		"EQUAL",
		"LT",
		"GT",
		"LE",
		"GE",
		"\"instanceof\"",
		"SL",
		"SR",
		"BSR",
		"PLUS",
		"MINUS",
		"DIV",
		"MOD",
		"INC",
		"DEC",
		"BNOT",
		"LNOT",
		"\"this\"",
		"\"super\"",
		"\"null\"",
		"\"new\"",
		"NUM_INT",
		"CHAR_LITERAL",
		"STRING_LITERAL",
		"NUM_FLOAT",
		"\"true\"",
		"\"false\"",
		"WS",
		"ESC",
		"HEX_DIGIT",
		"VOCAB",
		"EXPONENT",
		"FLOAT_SUFFIX"
	};
	
	}
	
