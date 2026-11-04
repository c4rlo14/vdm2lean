package vdm2lean.ln.expressions;

import java.util.ArrayList;
import java.util.List;

import com.fujitsu.vdmj.tc.expressions.TCExpression;

public class Facts
{
    public enum Kind
    {
        /** The sequence is not empty: the argument Vdm.hd takes. */
        NON_EMPTY,

        /** The optional holds a value: the argument Vdm.the takes. */
        PRESENT
    }

    private static final class Fact
    {
        final Kind kind;
        final String subject;
        final String hypothesis;

        Fact(Kind kind, String subject, String hypothesis)
        {
            this.kind = kind;
            this.subject = subject;
            this.hypothesis = hypothesis;
        }
    }

    public static final Facts NONE = new Facts(new ArrayList<Fact>());

    private final List<Fact> facts;

    private Facts(List<Fact> facts)
    {
        this.facts = facts;
    }

    public Facts with(Kind kind, TCExpression subject, String hypothesis)
    {
        List<Fact> grown = new ArrayList<Fact>(facts);
        grown.add(new Fact(kind, key(subject), hypothesis));

        return new Facts(grown);
    }

    public String find(Kind kind, TCExpression subject)
    {
        String wanted = key(subject);

        for (int i = facts.size() - 1; i >= 0; i--)
        {
            Fact f = facts.get(i);

            if (f.kind == kind && f.subject.equals(wanted))
            {
                return f.hypothesis;
            }
        }

        return null;
    }

    private static String key(TCExpression e)
    {
        return e.toString();
    }
}
