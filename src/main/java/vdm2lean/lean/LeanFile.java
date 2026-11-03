package vdm2lean.lean;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LeanFile extends LeanNode
{
    public final String header;
    public final List<String> imports = new ArrayList<String>();    
    public final List<LeanDecl> decls = new ArrayList<LeanDecl>();
    public final List<String> options = new ArrayList<String>();  

    public LeanFile(String header)
    {
        this.header = header;
        imports.add("Vdm.Prelude");
        options.add("linter.unreachableTactic false");
        options.add("linter.unusedTactic false");
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        if (header != null)
        {
            sb.append("/- ").append(header).append(" -/\n\n");
        }

        for (String name: imports)
        {
            sb.append("import ").append(name).append("\n");
        }

        for (String o: options)
        {
            sb.append("set_option ").append(o).append("\n");
        }

        sb.append("\n");

        for (LeanDecl d: decls)
        {
            d.print(sb, level);
            sb.append("\n");
        }
    }

    public List<Unsupported> ledger()
    {
        List<Unsupported> result = new ArrayList<Unsupported>();

        for (LeanDecl d: decls)
        {
            if (d instanceof Unsupported)
            {
                result.add((Unsupported)d);
            }
        }

        return result;
    }

    public List<Inexpressible> inexpressible()
    {
        List<Inexpressible> result = new ArrayList<Inexpressible>();

        for (LeanDecl d: decls)
        {
            if (d instanceof Inexpressible)
            {
                result.add((Inexpressible)d);
            }
        }

        return result;
    }

    public List<Absorbed> absorbed()
    {
        List<Absorbed> result = new ArrayList<Absorbed>();

        for (LeanDecl d: decls)
        {
            if (d instanceof Absorbed)
            {
                result.add((Absorbed)d);
            }
        }

        return result;
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        for (LeanDecl d: decls)
        {
            d.references(into, bound);
        }
    }
}
