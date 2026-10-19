/- Generated from Slice0 by vdm2lean. -/

import Vdm.Prelude

-- T = nat 	inv t == (t < 100)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 6:5]
abbrev T := Int

@[vdm]
def inv_T (t : T) : Prop :=
  (Vdm.inv_nat t) ∧ (t < 100)

-- MySmall: nat -> bool 	MySmall(n) == (n < 100)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 10:5]
@[vdm]
def MySmall (n : Int) : Prop :=
  n < 100

@[vdm]
def pre_Capped (n : Int) : Prop :=
  n < 50

-- Capped: nat -> bool 	Capped(n) == (n < 100) 	pre (n < 50)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 13:5]
@[vdm]
def Capped (n : Int) : Prop :=
  n < 100

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall t:T! &   is_(inv_T(t), bool))  [PO 1, in 'Slice0' (corpus/Slice0.vdmsl) at line 7:9]
  TOTAL_FUNCTION -- is_(f(x), bool) asks whether an application is well typed. The generated inv_T is a total function by construction, so the obligation has no content in Lean -/

-- exists t : nat & (t < 100)  [PO 2, in 'Slice0' (corpus/Slice0.vdmsl) at line 7:9]
theorem po2_t_inv_satisfiability :
  ∃ t : Int, (Vdm.inv_nat t) ∧ (t < 100) := by
  sorry

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall n:nat &   is_(pre_Capped(n), bool))  [PO 3, in 'Slice0' (corpus/Slice0.vdmsl) at line 15:11]
  TOTAL_FUNCTION -- is_(f(x), bool) asks whether an application is well typed. The generated inv_T is a total function by construction, so the obligation has no content in Lean -/

