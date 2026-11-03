package vdm2lean.ln.passes;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanUnsupportedDecl;

/** Replaces the declarations that refer to names the module did not emit. */
public class Resolve
{
    private static final Set<String> EXTERNAL = new HashSet<String>(Arrays.asList(
        "Int", "Rat", "Prop", "Bool", "Char", "List", "Finset", "Option", "True", "False", "sorry"
    ));

    private Resolve() {}

    public static void prune(List<LeanDecl> decls)
    {
        boolean changed = true;

        while (changed)
        {
            changed = false;

            Set<String> available = new Environment(decls).names();

            for (int i = 0; i < decls.size(); i++)
            {
                LeanDecl d = decls.get(i);
                Set<String> missing = missing(d, available);

                if (!missing.isEmpty())
                {
                    decls.set(i, new LeanUnsupportedDecl(
                        "refers to names this module did not emit: "
                            + String.join(", ", missing),
                        source(d)));

                    changed = true;
                }
            }
        }
    }

    private static Set<String> missing(LeanDecl d, Set<String> available)
    {
        Set<String> refs = new TreeSet<String>();
        d.references(refs, new HashSet<String>());

        Set<String> result = new TreeSet<String>();

        for (String r: refs)
        {
            if (!available.contains(r)
                && !EXTERNAL.contains(r)
                && r.indexOf('.') < 0)
            {
                result.add(r);
            }
        }

        return result;
    }

    private static String source(LeanDecl d)
    {
        if (d.source() != null)
        {
            return d.source();
        }

        return d.declaredName() != null ? d.declaredName() : "(unnamed declaration)";
    }
}
