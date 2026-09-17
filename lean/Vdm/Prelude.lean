import Mathlib

/-!
# `Vdm.Prelude` - the VDM-SL vocabulary in Lean 4

The translator emits calls into this module rather than inlining Lean idioms. Two reasons:
the generated Lean can be read like the VDM it came from, and when a proof fails the fix is a lemma
here rather than a change to the code generator.

**What belongs here.** Only the operators whose semantics differ from Lean's, and some
aliases where Lean has no standard notation. Operators with identical semantics and standard
notation (`∪`, `∩`, `⊆`, `∈`, `≠`, `++`, `|·|`) are emitted directly as Lean
notation: wrapping them would reduce readability for nothing. See D11.

**References.** Sign conventions and the indexing base are from the VDM-10 Language Manual.
Design decisions D5–D12 are recorded in `notes.md`.
-/

namespace Vdm

/-! ## Invariants induced by the built-in types

VDM's `nat1` and `seq1` are hidden invariants. Following D5 they are predicates, never
`Subtype`s, and following F7 the generator conjoins them into the `inv_T` of any type that
uses them as a field.
-/

abbrev inv_nat1 (n : Nat) : Prop := 0 < n

abbrev inv_seq1 {α : Type} (s : List α) : Prop := s ≠ []

/-! ## Integer division, remainder and modulus

**Neither `/` nor `%` on `Int` is the VDM operator.** Lean's `/` floors (`-14 / 3 = -5`) where
VDM truncates towards zero (`-14 div 3 = -4`), and Lean's `%` is the Euclidean modulus, whose
result is always in `[0, |y|)`, so it agrees with VDM's `mod` only for a positive divisor and
with VDM's `rem` only for a positive dividend.

From the VDM-10 manual:

```
x div y = -floor(abs(-x/y))   when x/y < 0
x rem y = x - y * (x div y)   -- takes the sign of x
x mod y = x - y * floor(x/y)  -- takes the sign of y
```

No proof obligation guards this: `div` is total on the integers, so VDMJ generates nothing
about it. Obligations guard partiality, not semantic fidelity (F16). The `#guard`s below are
the only thing between the translator and silently wrong arithmetic.
-/

/-- VDM `div`: integer division truncating towards zero. Not Lean's `/`. -/
def div (x y : Int) : Int := Int.tdiv x y

/-- VDM `rem`: remainder taking the sign of the dividend. -/
def rem (x y : Int) : Int := Int.tmod x y

/-- VDM `mod`: modulus taking the sign of the divisor. Not Lean's `%`. -/
def mod (x y : Int) : Int := Int.fmod x y

-- Tests against the manual's examples.
#guard div (-14) 3 = -4
#guard rem (-14) 3 = -2
#guard mod (-14) 3 = 1
#guard div 14 (-3) = -4
#guard rem 14 (-3) = 2
#guard mod 14 (-3) = -1

/-! ## Sequences

VDM indexes sequences from **1**: the manual gives `inds l : seq of A -> set of nat1`, and
`inds` of a seven-element sequence is `{1,…,7}`. Lean's `List` indexes from 0. The offset
lives in `index` and nowhere else.
-/

/-- VDM `len`. -/
abbrev len {α : Type} (s : List α) : Nat := s.length

/-- VDM `elems`. Needs `DecidableEq`: the constraint propagates to every element type that
can appear in a set (see the note on `Finset` in `SUBSET.md`). -/
abbrev elems {α : Type} [DecidableEq α] (s : List α) : Finset α := s.toFinset

/-- VDM `tl`. An alias, it inherits a junk value: `List.tail []` is `[]` where VDM's
`tl []` is undefined. Safe only because the `NON_EMPTY_SEQ` obligation excludes the case.
This is F13. -/
abbrev tl {α : Type} (s : List α) : List α := s.tail

/-- VDM `hd`, with the non-emptiness carried as a proof argument (D6a). -/
def hd {α : Type} (s : List α) (h : s ≠ []) : α := s.head h

/-- VDM `inds`: the index set, `{1, …, len s}`. One-based. -/
def inds {α : Type} (s : List α) : Finset Nat := Finset.Icc 1 s.length

/-- VDM sequence application `s(i)`, one-based, with membership carried as a proof (D6a).

The single place in the project where the index base is converted. From `h` one gets
`1 ≤ i` and `i ≤ s.length` via `Finset.mem_Icc`, hence `i - 1 < s.length`. -/
def index {α : Type} (s : List α) (i : Nat) (h : i ∈ inds s) : α :=
  have h' : 1 ≤ i ∧ i ≤ s.length := Finset.mem_Icc.mp h
  s[i - 1]'(by omega)

@[simp] theorem mem_inds {α : Type} (s : List α) (i : Nat) :
  i ∈ inds s ↔ 1 ≤ i ∧ i ≤ len s := Finset.mem_Icc

example : index [10, 20, 30] 1 (by simp) = 10 := rfl
example : index [10, 20, 30] 3 (by simp) = 30 := rfl

/-! ## Sets

`set of T` is `Finset T`, so `∪`, `∩`, `\`, `⊆`, `∈` and `Finset.card` are emitted directly.
Only the distributed union needs a name.
-/

/-- VDM `dunion`: the union of a set of sets. -/
abbrev dunion {α : Type} [DecidableEq α] (S : Finset (Finset α)) : Finset α :=
  S.biUnion id

/-! ## Maps

A finite domain plus a **total** accessor (D7). The accessor returns a junk value outside the
domain, which is safe because the `MAP_APPLY` obligation excludes that case (F13).

Rejected: a dependent accessor `get : (k : K) → k ∈ dom → V`. It absorbs the obligation, but
it turns every comprehension over a map into `Finset.attach` plus a `Subtype.val` image, and
the obligation it absorbs costs `exact h`. Reduced readability.

Known gap (Q4): two maps agreeing on their domain but differing outside it are distinct Lean
values, while in VDM they are the same map. Nothing in the current corpus reasons about map
equality. It will matter when `munion` and override enter the subset.
-/

structure VMap (K V : Type) [DecidableEq K] where
  dom : Finset K
  get : K → V

namespace VMap

variable {K V : Type} [DecidableEq K]

/-- VDM `rng`: the range of a map, as the image of its domain. -/
def rng [DecidableEq V] (m : VMap K V) : Finset V :=
  m.dom.image m.get

end VMap

end Vdm

/-!
# `Vdm.Attr` — the `vdm` simp set

Definitions in the prelude are tagged `@[vdm]`, and the proofs the translator emits unfold
them with `simp [vdm]`. When a generated proof fails, the fix is a lemma tagged here rather
than a change to the code generator (D9: prefer name-free tactics, so that generated proofs
do not age with Mathlib).
-/

register_simp_attr vdm
