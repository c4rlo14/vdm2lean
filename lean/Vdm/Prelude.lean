import Mathlib
import Vdm.Attr

namespace Vdm

abbrev inv_nat (n : Int) : Prop := 0 ≤ n
abbrev inv_nat1 (n : Int) : Prop := 0 < n

abbrev inv_seq1 {α : Type} (s : List α) : Prop := s ≠ []
abbrev inv_set1 {α : Type} (s : Finset α) : Prop := s.Nonempty

def div (x y : Int) : Int := Int.tdiv x y
def rem (x y : Int) : Int := Int.tmod x y
def mod (x y : Int) : Int := Int.fmod x y

-- Tests against the manual's examples.
#guard div (-14) 3 = -4
#guard rem (-14) 3 = -2
#guard mod (-14) 3 = 1
#guard div 14 (-3) = -4
#guard rem 14 (-3) = 2
#guard mod 14 (-3) = -1

abbrev len {α : Type} (s : List α) : Int := (s.length : Int)

@[simp, vdm] theorem len_nonneg (s : List α) : 0 ≤ len s := by
  simp [len]

example : len ['a', 'b', 'c'] = 3 := by decide

abbrev elems {α : Type} [DecidableEq α] (s : List α) : Finset α := s.toFinset

example : elems ['a', 'b', 'a'] = {'a', 'b'} := by decide

abbrev tl {α : Type} (s : List α) : List α := s.tail

def hd {α : Type} (s : List α) (h : s ≠ []) : α := s.head h

def inds {α : Type} (s : List α) : Finset Int := Finset.Icc 1 (s.length : Int)

example : inds [10, 20, 30] = {1, 2, 3} := by decide

def index {α : Type} (s : List α) (i : Int) (h : i ∈ inds s) : α :=
  have h' : 1 ≤ i ∧ i ≤ (s.length : Int) := Finset.mem_Icc.mp h
  s[(i - 1).toNat]'(by omega)

@[simp, vdm] theorem mem_inds {α : Type} (s : List α) (i : Int) :
  i ∈ inds s ↔ 1 ≤ i ∧ i ≤ len s := Finset.mem_Icc

example : index [10, 20, 30] 1 (by simp) = 10 := rfl
example : index [10, 20, 30] 3 (by simp) = 30 := rfl

abbrev card {α : Type} (S : Finset α) : Int := (S.card : Int)

@[simp, vdm] theorem card_nonneg (S : Finset α) : 0 ≤ card S := by
  simp [card]

example : card ({1, 2, 3} : Finset Nat) = 3 := by decide

abbrev dunion {α : Type} [DecidableEq α] (S : Finset (Finset α)) : Finset α :=
  S.biUnion id

example : dunion {{1, 2}, {2, 3}} = {1, 2, 3} := by decide

structure Token where
  rep :  Int
  deriving DecidableEq, Inhabited

structure VMap (K V : Type) [DecidableEq K] where
  dom : Finset K
  get : K → V

namespace VMap

variable {K V : Type} [DecidableEq K]

def rng [DecidableEq V] (m : VMap K V) : Finset V :=
  m.dom.image m.get

end VMap

-- Propositional glue. A generated proof unfolds with the vdm set and then to
-- finish needs these. They are core identities.
attribute [vdm] Int.floor_le Int.lt_floor_add_one Int.cast_add Int.cast_one
attribute [vdm] and_true true_and and_self ne_eq not_false_iff
attribute [vdm] lt_add_iff_pos_right

@[simp, vdm] theorem len_eq_zero {α : Type} (s : List α) : len s = 0 ↔ s = [] := by
  simp [len]

abbrev conc {α : Type} (ss: List (List α)) : List α := ss.flatten

-- The value inside an optional, given a proof that there is one.
def the {α : Type} (o : Option α) (h : o ≠ none) : α :=
  match o, h with
  | some a, _ => a
  | none, h => absurd rfl h

@[simp, vdm] theorem len_tl_lt {α : Type} (s: List α) (h : s ≠ []) :
    (len (tl s)).toNat < (len s).toNat := by
  cases s with
  | nil => exact absurd rfl h
  | cons a t => simp [len, tl]

end Vdm
