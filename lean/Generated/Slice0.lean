/- Generated from Slice0 by vdm2lean. -/

import Vdm.Prelude

-- T = nat 	inv t == (t < 100)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 6:5]
abbrev T := Int

@[vdm]
def inv_T (t : T) : Prop :=
  (Vdm.inv_nat t) ∧ (t < 100)

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall t:T! &   is_(inv_T(t), bool))  [PO 1, in 'Slice0' (corpus/Slice0.vdmsl) at line 7:9]
  TOTAL_FUNCTION -- is_(f(x), bool) asks whether an application is well typed. The generated inv_T is a total function by construction, so the obligation has no content in Lean -/

-- exists t : nat & (t < 100)  [PO 2, in 'Slice0' (corpus/Slice0.vdmsl) at line 7:9]
theorem po2_t_inv_satisfiability :
  ∃ t : Int, (Vdm.inv_nat t) ∧ (t < 100) := by
  sorry
