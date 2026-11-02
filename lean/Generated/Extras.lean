/- Generated from Extras by vdm2lean. -/

import Vdm.Prelude

-- Code = token  [in 'Extras' (corpus/Extras.vdmsl) at line 4:5]
abbrev Code := Vdm.Token

@[vdm]
def inv_Code (t : Code) : Prop :=
  True

-- Pair = compose Pair of lhs:Code, rhs:Code end  [in 'Extras' (corpus/Extras.vdmsl) at line 6:5]
structure Pair where
  lhs : Code
  rhs : Code
  deriving DecidableEq

@[vdm]
def inv_Pair (t : Pair) : Prop :=
  (inv_Code t.lhs) ∧ (inv_Code t.rhs)

-- Roster = set1 of (nat1)  [in 'Extras' (corpus/Extras.vdmsl) at line 9:5]
abbrev Roster := Finset Int

@[vdm]
def inv_Roster (t : Roster) : Prop :=
  (Vdm.inv_set1 t) ∧ (∀ t1 ∈ t, Vdm.inv_nat1 t1)

-- Same: Pair -> bool 	Same(p) == (if ((p.lhs) = (p.rhs)) then true else false)  [in 'Extras' (corpus/Extras.vdmsl) at line 12:5]
@[vdm]
def Same (p : Pair) : Prop :=
  if p.lhs = p.rhs then True else False

-- Size: Roster -> nat1 	Size(r) == (card r)  [in 'Extras' (corpus/Extras.vdmsl) at line 17:5]
@[vdm]
def Size (r : Roster) : Int :=
  Vdm.card r

-- MAX:nat1 = 100  [in 'Extras' (corpus/Extras.vdmsl) at line 24:5]
@[vdm]
def MAX : Int :=
  100

-- AllSmall: seq of (nat) -> bool 	AllSmall(s) == (forall x in seq s & (x < MAX))  [in 'Extras' (corpus/Extras.vdmsl) at line 20:5]
@[vdm]
def AllSmall (s : List Int) : Prop :=
  ∀ x ∈ s, x < MAX

