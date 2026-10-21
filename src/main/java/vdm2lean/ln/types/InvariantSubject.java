package vdm2lean.ln.types;

import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanVar;

public class InvariantSubject
{
    public final LeanExpr term;
    public final String stem;

    public InvariantSubject(String var)
    {
        this(new LeanVar(var), var);
    }

    public InvariantSubject(LeanExpr term, String stem)
    {
        this.term = term;
        this.stem = stem;
    }

    public InvariantSubject element()
    {
        return new InvariantSubject(stem + "1");
    }
}
