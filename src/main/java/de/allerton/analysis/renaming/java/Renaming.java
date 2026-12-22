package de.allerton.analysis.renaming.java; 
/*
 * $Source: /home/rce/archive/src/java/de/allerton/analysis/renaming/java/Renaming.java.rca $
 * $Revision: 1.19 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:04:27 2009 $
 * $State: Released $
 */
import de.allerton.analysis.parser.ParserResult;
import de.allerton.analysis.parser.java.symtab.HasImports;
import de.allerton.analysis.parser.java.symtab.LabelDef;
import de.allerton.analysis.parser.java.symtab.MethodDef;
import de.allerton.analysis.parser.java.symtab.VariableDef;
import de.allerton.analysis.renaming.DefinitionFact;
import de.allerton.analysis.renaming.RenamingStatistics;
import de.allerton.analysis.suffix.Difference;

/** Java renaming detection; the rules are in rename-java.drl. */
public class Renaming extends de.allerton.analysis.renaming.Renaming {
    /** We have Method blocks and Class/Interface blocks in Java. */
    public int numberOfBlockTypes() { return 2; }

    public Renaming(Difference diff, ParserResult base_parse,
                    ParserResult variant_parse,
                    RenamingStatistics statistics) {
        super(diff, base_parse, variant_parse, statistics);
        mapping.setLanguage("java");
    }

    public java.net.URL getRuleFile() {
        return Renaming.class.getResource("rename-java.drl");
    }

    /** Only variables, methods, classes and labels take part. */
    protected DefinitionFact
        createDefinitionFact(de.allerton.analysis.parser.Definition def) {
        String type = getType(def);
        if (type == null) return null;
        getStatistics().countDefinition();
        return new DefinitionFact(def, type, false);
    }

    /** The rule type of a definition, or null if the rules ignore it. */
    private String getType(Object o) {
        if (isVariable(o)) return "variable";
        if (isMethod(o)) return "method";
        if (isClass(o)) return "class";
        if (isLabel(o)) return "label";
        return null;
    }

    /// language dependent types:
    public boolean isClass(Object o) {
        return (o instanceof HasImports);
    }
    public boolean isVariable(Object o) {
        return (o instanceof VariableDef);
    }
    public boolean isMethod(Object o) {
        return (o instanceof MethodDef);
    }
    public boolean isLabel(Object o) {
        return (o instanceof LabelDef);
    }
}

