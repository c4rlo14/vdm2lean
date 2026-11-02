package vdm2lean.lean;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;

public class LeanRatLit extends LeanExpr
{
    public final BigInteger numerator;
    public final BigInteger denominator;
    
    public LeanRatLit(double value)
    {
        BigDecimal exact = BigDecimal.valueOf(value);
        int scale = exact.scale();

        if (scale <= 0)
        {
            this.numerator = exact.toBigIntegerExact();
            this.denominator = BigInteger.ONE;
        }
        else
        {
            this.numerator = exact.unscaledValue();
            this.denominator = BigInteger.TEN.pow(scale);
        }
    }

    @Override
    public boolean compound()
    {
        return !denominator.equals(BigInteger.ONE);
    }

    @Override
    public void references(Set<String> into, Set<String> bound) {}

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("(").append(numerator).append(" : Rat)");

        if (!denominator.equals(BigInteger.ONE))
        {
            sb.append(" / ").append(denominator);
        }
    }
}
