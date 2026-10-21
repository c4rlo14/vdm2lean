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

-- Tags = set of (nat)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 10:5]
abbrev Tags := Finset Int

@[vdm]
def inv_Tags (t : Tags) : Prop :=
  ∀ t1 ∈ t, Vdm.inv_nat t1

-- Scores = seq1 of (nat)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 11:5]
abbrev Scores := List Int

@[vdm]
def inv_Scores (t : Scores) : Prop :=
  (Vdm.inv_seq1 t) ∧ (∀ t1 ∈ t, Vdm.inv_nat t1)

-- MySmall: nat -> bool 	MySmall(n) == (n < 100)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 14:5]
@[vdm]
def MySmall (n : Int) : Prop :=
  n < 100

@[vdm]
def pre_Capped (n : Int) : Prop :=
  n < 50

-- Capped: nat -> bool 	Capped(n) == (n < 100) 	pre (n < 50)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 17:5]
@[vdm]
def Capped (n : Int) : Prop :=
  n < 100

@[vdm]
def pre_Instalment (amount : Rat) (months : Int) : Prop :=
  (amount > 0) ∧ (months > 0)

-- Instalment: real * nat1 -> real 	Instalment(amount, months) == (amount / months) 	pre ((amount > 0) and (months > 0))  [in 'Slice0' (corpus/Slice0.vdmsl) at line 21:5]
@[vdm]
def Instalment (amount : Rat) (months : Int) : Rat :=
  amount / (months : Rat)

-- Longer: seq of (char) * seq of (char) -> bool 	Longer(a, b) == ((len a) > (len b))  [in 'Slice0' (corpus/Slice0.vdmsl) at line 25:5]
@[vdm]
def Longer (a : List Char) (b : List Char) : Prop :=
  (Vdm.len a) > (Vdm.len b)

-- Letters: set of (char) -> nat 	Letters(s) == (card s)  [in 'Slice0' (corpus/Slice0.vdmsl) at line 28:5]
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
  (forall n:nat &   is_(pre_Capped(n), bool))  [PO 3, in 'Slice0' (corpus/Slice0.vdmsl) at line 19:11]
  TOTAL_FUNCTION -- is_(f(x), bool) asks whether an application is well typed. The generated inv_T is a total function by construction, so the obligation has no content in Lean -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall amount:real, months:nat1 &   is_(pre_Instalment(amount, months), bool))  [PO 4, in 'Slice0' (corpus/Slice0.vdmsl) at line 23:20]
  TOTAL_FUNCTION -- is_(f(x), bool) asks whether an application is well typed. The generated inv_T is a total function by construction, so the obligation has no content in Lean -/

