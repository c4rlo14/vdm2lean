package vdm2lean.ln.passes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanDef;

/**
 * What a module actually emitted.
 * A function whose body did not translate is still emitted, with its signature
 * and a sorry body, so its name exists while its meaning does not. A claim that
 * depends on the meaning, may only be made about a function emitted with its body.
 */
public class Environment {

    private final Set<String> defined = new HashSet<String>();
    private final Set<String> stubbed = new HashSet<String>();

    public Environment(List<LeanDecl> decls)
    {
        for (LeanDecl d: decls)
        {
            String name = d.declaredName();

            if (name == null)
            {
                continue;
            }

            if (d instanceof LeanDef && !((LeanDef)d).attributes.contains("vdm"))
            {
                stubbed.add(name);
            }
            else
            {
                defined.add(name);
            }
        }
    }

    public boolean isDefined(String name)
    {
        return defined.contains(name);
    }
    
    public boolean isStubbed(String name)
    {
        return stubbed.contains(name);
    }

    public Set<String> names()
    {
        Set<String> all = new HashSet<String>(defined);
        all.addAll(stubbed);
        return all;
    }
}
