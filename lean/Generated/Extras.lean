/- Generated from Extras by vdm2lean. -/

import Vdm.Prelude
set_option linter.unreachableTactic false
set_option linter.unusedTactic false

-- Code = token  [in 'Extras' (corpus/Extras.vdmsl) at line 4:5]
abbrev Code := Vdm.Token

@[vdm]
def inv_Code (_t : Code) : Prop :=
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

-- Doubled: nat -> real 	Doubled(n) == let half:real = (1 / 2) in (n * half)  [in 'Extras' (corpus/Extras.vdmsl) at line 23:5]
@[vdm]
def Doubled (n : Int) : Rat :=
  let half : Rat := (1 : Rat) / (2 : Rat)
  (n : Rat) * half

-- Shuffle: seq of (seq of (nat)) -> seq of (nat) 	Shuffle(ss) == (reverse (conc ss))  [in 'Extras' (corpus/Extras.vdmsl) at line 28:5]
@[vdm]
def Shuffle (ss : List (List Int)) : List Int :=
  (Vdm.conc ss).reverse

-- SmallSet: nat1 -> set of (nat) 	SmallSet(n) == ({1, ..., n} union {0})  [in 'Extras' (corpus/Extras.vdmsl) at line 31:5]
@[vdm]
def SmallSet (n : Int) : Finset Int :=
  (Finset.Icc 1 n) ∪ {0}

-- Subsets: set of (nat) -> set of (set of (nat)) 	Subsets(s) == (power s)  [in 'Extras' (corpus/Extras.vdmsl) at line 34:5]
@[vdm]
def Subsets (s : Finset Int) : Finset (Finset Int) :=
  Finset.powerset s

-- MAX:nat1 = 100  [in 'Extras' (corpus/Extras.vdmsl) at line 38:5]
@[vdm]
def MAX : Int :=
  100

-- AllSmall: seq of (nat) -> bool 	AllSmall(s) == (forall x in seq s & (x < MAX))  [in 'Extras' (corpus/Extras.vdmsl) at line 20:5]
@[vdm]
def AllSmall (s : List Int) : Prop :=
  ∀ x ∈ s, x < MAX

