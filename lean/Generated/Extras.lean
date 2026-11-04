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

@[vdm]
def measure_Count (s : List Int) : Int :=
  Vdm.len s

-- Count((s:seq of (nat)))r:nat == 	(if (s = []) then 0 else (1 + Count((tl s)))) 	measure (len s)  [in 'Extras' (corpus/Extras.vdmsl) at line 37:5]
def Count (s : List Int) : Int :=
  if h1 : s = [] then 0 else 1 + (Count (Vdm.tl s))
termination_by (measure_Count s).toNat
decreasing_by first | (simp_all only [vdm]) | sorry

-- MAX:nat1 = 100  [in 'Extras' (corpus/Extras.vdmsl) at line 42:5]
@[vdm]
def MAX : Int :=
  100

-- AllSmall: seq of (nat) -> bool 	AllSmall(s) == (forall x in seq s & (x < MAX))  [in 'Extras' (corpus/Extras.vdmsl) at line 20:5]
@[vdm]
def AllSmall (s : List Int) : Prop :=
  ∀ x ∈ s, x < MAX

-- (forall s:seq of nat &   is_(measure_Count(s), nat))  [PO 1, in 'Extras' (corpus/Extras.vdmsl) at line 39:13]
theorem po1_measure_Count_total_function :
  ∀ s : List Int, (∀ s1 ∈ s, Vdm.inv_nat s1) → (Vdm.inv_nat (measure_Count s)) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall s:seq of nat &   (not (s = []) =>     measure_Count(s) > measure_Count(tl s)))  [PO 2, in 'Extras' (corpus/Extras.vdmsl) at line 38:34]
  FUNC_RECURSIVE -- absorbed: Lean will not accept the recursive definition without a termination argument, which is the decreasing_by goal -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall s:seq of nat &   (not (s = []) =>     s <> []))  [PO 3, in 'Extras' (corpus/Extras.vdmsl) at line 38:43]
  NON_EMPTY_SEQ -- absorbed where the accessor is dependent (hd, index), because Lean takes the non-emptiness proof as an argument; meaningless where it is not (tl), because Vdm.tl is total on the empty sequence. -/

