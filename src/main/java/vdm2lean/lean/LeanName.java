package vdm2lean.lean;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class LeanName
{
    private static final Set<String> RESERVED = new HashSet<String>(Arrays.asList(
        "abbrev", "at", "attribute", "axiom", "by", "calc", "catch", "class",
        "deriving", "def", "do", "else", "end", "example", "exists", "extends",
        "finally", "for", "forall", "from", "fun", "have", "if", "import", "in",
        "inductive", "instance", "let", "macro", "match", "mut", "mutual",
        "namespace", "noncomputable", "nomatch", "opaque", "open", "partial",
        "private", "protected", "rec", "return", "section", "set_option", "show",
        "sorry", "structure", "suffices", "then", "theorem", "this", "try",
        "universe", "unless", "variable", "where", "while", "with"
    ));

    private LeanName() {}

    public static String of(String vdmName)
    {
        return RESERVED.contains(vdmName) ? "\u00ab" + vdmName + "\u00bb" : vdmName;
    }
}
