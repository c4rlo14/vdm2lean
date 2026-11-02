/- Generated from Ordering by vdm2lean. -/

import Vdm.Prelude

-- Inner = nat1  [in 'Ordering' (corpus/Ordering.vdmsl) at line 6:5]
abbrev Inner := Int

@[vdm]
def inv_Inner (t : Inner) : Prop :=
  Vdm.inv_nat1 t

-- Wrapper = compose Wrapper of inner:Inner end  [in 'Ordering' (corpus/Ordering.vdmsl) at line 4:5]
structure Wrapper where
  inner : Inner
  deriving DecidableEq

@[vdm]
def inv_Wrapper (t : Wrapper) : Prop :=
  inv_Inner t.inner

-- Use: Wrapper -> nat1 	Use(w) == (w.inner)  [in 'Ordering' (corpus/Ordering.vdmsl) at line 9:5]
@[vdm]
def Use (w : Wrapper) : Int :=
  w.inner

