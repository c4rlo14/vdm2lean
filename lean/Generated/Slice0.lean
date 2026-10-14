/- Generated from Slice0 by vdm2lean. -/

import Vdm.Prelude

-- T = nat 	inv t == (t < 100)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 6:5]
abbrev T := Int

@[vdm]
def inv_T (t : T) : Prop :=
  (Vdm.inv_nat t) ∧ (t < 100)
