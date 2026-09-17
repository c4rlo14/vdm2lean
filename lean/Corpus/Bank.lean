import Mathlib
import Vdm.Prelude

-- Bank.vdmsl : AccountId, CardNumber, CardStatus, Overdraft
abbrev AccountId  := List Char
abbrev CardNumber := List Char
inductive CardStatus where
  | ACTIVE
  | BLOCKED
  | EXPIRED
abbrev Overdraft  := Option Rat

-- seq1 is a hidden invariant
def inv_AccountId  (s : AccountId)  : Prop := s ≠ []
def inv_CardNumber (s : CardNumber) : Prop := s ≠ []

-- Bank.vdmsl : Account :: ... inv a == a.balance >= -1000
structure Account where
  fullName : List Char
  balance  : Rat
  cards    : Finset CardNumber

def inv_Account (a : Account) : Prop :=
  a.fullName ≠ [] ∧ a.balance ≥ -1000

-- Bank.vdmsl : Card
structure Card where
  number  : CardNumber
  ownerId : AccountId
  status  : CardStatus

def inv_Card (c : Card) : Prop :=
  c.number ≠ [] ∧ c.ownerId ≠ []

-- Bank.vdmsl : Instalment
def pre_Instalment (amount : Rat) (months : Nat) : Prop :=
  amount > 0 ∧ months > 0

def Instalment (amount : Rat) (months : Nat) : Rat :=
  amount / (months : Rat)

-- PO 4: Instalment non-zero
theorem po4_Instalment_nonZero (amount : Rat) (months : Nat) :
  pre_Instalment amount months → months ≠ 0 := by
  intro h
  obtain ⟨_, hm⟩ := h
  omega

-- PO 2: Account invariant satisfiability
theorem po2_Account_invSatisfiable : ∃ a : Account, inv_Account a := by
  exact ⟨⟨['X'], 0, ∅⟩, by simp[inv_Account]⟩

-- Bank.vdmsl : TotalBalance
-- 3 different strategies

-- Strategy A
-- deriving instance Inhabited for Account
-- def TotalBalance_A (accounts : List Account) : Rat :=
--   if accounts = [] then 0
--   else (Vdm.hd accounts).balance + TotalBalance_A accounts.tail
-- termination_by accounts.length
-- decreasing_by sorry

-- Strategy B : good compromise
def TotalBalance_B (accounts : List Account) : Rat :=
  if h : accounts = [] then 0
  else (Vdm.hd accounts h).balance + TotalBalance_B accounts.tail
termination_by Vdm.len accounts
decreasing_by
  cases accounts with
  | nil => simp at h
  | cons a t => simp

-- Strategy C
def TotalBalance_C : List Account → Rat
  | [] => 0
  | a :: rest => a.balance + TotalBalance_C rest


-- -- Bank.vdmsl : Debit (wrong version)
-- def pre_Debit_v1 (a : Account) (amount : Rat) : Prop := amount > 0

-- def Debit_v1 (a : Account) (amount : Rat) : Account :=
--   ⟨a.fullName, a.balance - amount, a.cards⟩
-- -- PO 8: Debit subtype - not provable
-- theorem po8_Debit_subtype_v1 (a : Account) (amount : Rat) :
--   inv_Account a → pre_Debit_v1 a amount → inv_Account (Debit_v1 a amount) := by
--   intro ha hpre
--   refine ⟨?_, ?_⟩
--   · simpa [Debit_v1] using ha.1
--   · sorry
-- -- PO 8 is not provable: counterexample
-- example : ¬ (∀ (a : Account) (amount : Rat),
--   inv_Account a → pre_Debit_v1 a amount → inv_Account (Debit_v1 a amount)) := by
--   intro hAll
--   have h := hAll ⟨['X'], -1000, ∅⟩ 1 (by simp [inv_Account]) (by norm_num [pre_Debit_v1])
--   simp [inv_Account, Debit_v1] at h

-- Bank.vdmsl : Debit (correct version)
def pre_Debit (a : Account) (amount : Rat) : Prop :=
  amount > 0 ∧ a.balance - amount ≥ -1000

def Debit (a : Account) (amount : Rat) : Account :=
  ⟨a.fullName, a.balance - amount, a.cards⟩

-- PO 8: Debit subtype
theorem po8_Debit_subtype (a : Account) (amount : Rat) :
  inv_Account a → pre_Debit a amount → inv_Account (Debit a amount) := by
  intro ha hpre
  refine ⟨?_, ?_⟩
  · simpa [Debit] using ha.1
  · simpa [Debit] using hpre.2

-- Map definition
-- structure VMap (K V : Type) [DecidableEq K] where
--   dom : Finset K
--   get : K → V

-- Bank.vdmsl : Ledger
abbrev Ledger := Vdm.VMap AccountId Account

-- Bank.vdmsl : BalanceOf
def pre_BalanceOf (l : Ledger) (id : AccountId) : Prop :=
  id ∈ l.dom

def BalanceOf (l : Ledger) (id : AccountId) : Rat :=
  (l.get id).balance

-- PO 6: BalanceOf map apply
theorem po6_BalanceOf_mapApply (l : Ledger) (id : AccountId) :
  pre_BalanceOf l id → id ∈ l.dom := by
  intro h
  exact h

-- Bank.vdmsl : Overdrawn
def Overdrawn (l : Ledger) : Finset AccountId :=
  l.dom.filter (fun id => (l.get id).balance < 0)

-- PO 17: Overdrawn map apply
theorem po17_Overdrawn_mapApply (l : Ledger) :
  ∀ id ∈ l.dom, id ∈ l.dom := by
  intro id h
  exact h

-- Bank.vdmsl : ValidCard
def ValidCard (c : Card) (l : Ledger) : Prop :=
  c.ownerId ∈ l.dom ∧ c.number ∈ (l.get c.ownerId).cards

-- PO 18: ValidCard map apply
theorem po18_ValidCard_mapApply (c : Card) (l : Ledger) :
  c.ownerId ∈ l.dom → c.ownerId ∈ l.dom := by
  intro h
  exact h

-- Bank.vdmsl : Deposit
def pre_Deposit (_acc : Account) (am : Rat) : Prop :=
  am > 0

def Deposit (acc : Account) (am : Rat) : Account :=
  ⟨acc.fullName, acc.balance + am, acc.cards⟩

def post_Deposit (acc : Account) (_am : Rat) (RESULT : Account) : Prop :=
  RESULT.balance > acc.balance

-- Bank.vdmsl : Fee
def Fee : CardStatus -> Rat
  | .ACTIVE  => 2
  | .BLOCKED => 0
  | .EXPIRED => 0

-- Bank.vdmsl : LimitOf
def LimitOf (o : Overdraft) : Rat :=
  if h : o = none then 0
  else o.get (by cases o with
    | none    => exact absurd rfl h
    | some v  => rfl)

-- Bank.vdmsl : NameLength
def NameLength (a : Account) : Nat :=
  Vdm.len a.fullName

-- No PO reference: VDMJ resolves this in the TC, since len of seq1 is a nat1
theorem nameLength_pos (a : Account) : inv_Account a → 0 < NameLength a := by
  intro ha
  simpa [NameLength, List.length_pos_iff] using ha.1

-- PO 10 : Deposit postcondition
theorem po10_Deposit_post (a : Account) (amount : Rat) :
  inv_Account a → pre_Deposit a amount → post_Deposit a amount (Deposit a amount) := by
  intro _ hpre
  have h : amount > 0 := hpre
  simp [post_Deposit, Deposit]
  linarith

-- PO 12 : Deposit subtype
theorem po12_Deposit_subtype (a : Account) (amount : Rat) :
  inv_Account a → pre_Deposit a amount → inv_Account (Deposit a amount) := by
  intro ha hpre
  have h : amount > 0 := hpre
  have hb := ha.2
  refine ⟨?_, ?_⟩
  · simpa [Deposit] using ha.1
  · simp [Deposit]; linarith

-- PO 19 : Absorbed
theorem po19_Fee_casesExhaustive (s : CardStatus) :
  s = .ACTIVE ∨ s = .BLOCKED ∨ s = .EXPIRED := by
  cases s <;> simp
