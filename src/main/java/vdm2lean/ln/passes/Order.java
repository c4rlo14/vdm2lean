package vdm2lean.ln.passes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanUnsupportedDecl;

public final class Order
{
    private Order() {}

    public static void sort(List<LeanDecl> decls)
    {
        Map<String, Integer> declaredBy = new HashMap<String, Integer>();

        for (int i = 0; i < decls.size(); i++)
        {
            String name = decls.get(i).declaredName();

            if (name != null)
            {
                declaredBy.put(name, i);
            }
        }

        List<Set<Integer>> needs = new ArrayList<Set<Integer>>();

        for (int i = 0; i < decls.size(); i++)
        {
            Set<String> refs = new TreeSet<String>();
            decls.get(i).references(refs, new HashSet<String>());

            Set<Integer> mine = new HashSet<Integer>();

            for (String r: refs)
            {
                Integer at = declaredBy.get(r);

                if (at != null && at.intValue() != i)
                {
                    mine.add(at);
                }
            }

            needs.add(mine);
        }

        List<LeanDecl> out = new ArrayList<LeanDecl>();
        Set<Integer> done = new HashSet<Integer>();

        while (done.size() < decls.size())
        {
            boolean progress = false;

            for (int i = 0; i < decls.size(); i++)
            {
                if (done.contains(i) || !done.containsAll(needs.get(i)))
                {
                    continue;
                }

                out.add(decls.get(i));
                done.add(i);
                progress = true;
            }

            if (!progress)
            {
                List<String> stuck = new ArrayList<String>();

                for (int i = 0; i < decls.size(); i++)
                {
                    if (!done.contains(i))
                    {
                        String name = decls.get(i).declaredName();

                        if (name != null)
                        {
                            stuck.add(name);
                        }

                        out.add(decls.get(i));
                        done.add(i);
                    }
                }

                out.add(new LeanUnsupportedDecl(
                    "dependency cycle, so these are emitted in source order and "
                        + "Lean will reject them: " + String.join(", ", stuck), "(whole module)"));
            }
        }

        decls.clear();
        decls.addAll(out);
    }
}
