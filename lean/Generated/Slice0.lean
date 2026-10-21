/- Generated from Slice0 by vdm2lean. -/

import Vdm.Prelude

-- T = nat 	inv t == (t < 100)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 6:5]
abbrev T := Int

@[vdm]
def inv_T (t : T) : Prop :=
  (Vdm.inv_nat t) ∧ (t < 100)

-- Name = seq1 of (char)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 9:5]
abbrev Name := List Char

@[vdm]
def inv_Name (t : Name) : Prop :=
  Vdm.inv_seq1 t

-- MySmall: nat -> bool 	MySmall(n) == (n < 100)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 12:5]
@[vdm]
def MySmall (n : Int) : Prop :=
  n < 100

@[vdm]
def pre_Capped (n : Int) : Prop :=
  n < 50

-- Capped: nat -> bool 	Capped(n) == (n < 100) 	pre (n < 50)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 15:5]
@[vdm]
def Capped (n : Int) : Prop :=
  n < 100

@[vdm]
def pre_Instalment (amount : Rat) (months : Int) : Prop :=
  (amount > 0) ∧ (months > 0)

-- Instalment: real * nat1 -> real 	Instalment(amount, months) == (amount / months) 	pre ((amount > 0) and (months > 0))  [in 'Slice0' (corpus/Slice0.vdmsl) at line 19:5]
@[vdm]
def Instalment (amount : Rat) (months : Int) : Rat :=
  amount / (months : Rat)

-- Longer: seq of (char) * seq of (char) -> bool 	Longer(a, b) == ((len a) > (len b))  [in 'Slice0' (corpus/Slice0.vdmsl) at line 23:5]
@[vdm]
def Longer (a : List Char) (b : List Char) : Prop :=
  (Vdm.len a) > (Vdm.len b)

-- Letters: set of (char) -> nat 	Letters(s) == (card s)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 26:5]
@[vdm]
def Letters (s : Finset Char) : Int :=
  Vdm.card s

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall t:T! &   is_(inv_T(t), bool))  [PO 1, in 'Slice0' (corpus/Slice0.vdmsl) at line 7:9]
  TOTAL_FUNCTION -- is_(f(x), bool) asks whether an application is well typed. The generated inv_T is a total function by construction, so the obligation has no content in Lean -/

-- exists t : nat & (t < 100)  [PO 2, in 'Slice0' (corpus/Slice0.vdmsl) at line 7:9]
theorem po2_t_inv_satisfiability :
  ∃ t : Int, (Vdm.inv_nat t) ∧ (t < 100) := by
  sorry

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall n:nat &   is_(pre_Capped(n), bool))  [PO 3, in 'Slice0' (corpus/Slice0.vdmsl) at line 17:11]
  TOTAL_FUNCTION -- is_(f(x), bool) asks whether an application is well typed. The generated inv_T is a total function by construction, so the obligation has no content in Lean -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall amount:real, months:nat1 &   is_(pre_Instalment(amount, months), bool))  [PO 4, in 'Slice0' (corpus/Slice0.vdmsl) at line 21:20]
  TOTAL_FUNCTION -- is_(f(x), bool) asks whether an application is well typed. The generated inv_T is a total function by construction, so the obligation has no content in Lean -/

