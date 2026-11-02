/- Generated from Ordering by vdm2lean. -/

import Vdm.Prelude

-- MyInner = nat1  [in 'Ordering' (corpus/Ordering.vdmsl) at line 6:5]
abbrev MyInner := Int

@[vdm]
def inv_MyInner (t : MyInner) : Prop :=
  Vdm.inv_nat1 t

-- Wrapper = compose Wrapper of inner:MyInner end  [in 'Ordering' (corpus/Ordering.vdmsl) at line 4:5]
structure Wrapper where
  inner : MyInner
  deriving DecidableEq

@[vdm]
def inv_Wrapper (t : Wrapper) : Prop :=
  inv_MyInner t.inner

-- Use: Wrapper -> nat1 	Use(w) == (w.inner)  [in 'Ordering' (corpus/Ordering.vdmsl) at line 9:5]
@[vdm]
def Use (w : Wrapper) : Int :=
  w.inner

