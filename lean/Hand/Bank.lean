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
@[vdm]
def inv_AccountId  (s : AccountId)  : Prop := Vdm.inv_seq1 s

@[vdm]
def inv_CardNumber (s : CardNumber) : Prop := Vdm.inv_seq1 s

-- Bank.vdmsl : Account :: ... inv a == a.balance >= -1000
structure Account where
  fullName : List Char
  balance  : Rat
  cards    : Finset CardNumber

@[vdm]
def inv_Account (a : Account) : Prop :=
  Vdm.inv_seq1 a.fullName ∧ a.balance ≥ -1000
  ∧ ∀ c ∈ a.cards, inv_CardNumber c

-- Bank.vdmsl : Card
structure Card where
  number  : CardNumber
  ownerId : AccountId
  status  : CardStatus

@[vdm]
def inv_Card (c : Card) : Prop :=
  inv_CardNumber c.number ∧ inv_AccountId c.ownerId

-- Bank.vdmsl : SummaryRow
structure SummaryRow where
  name      : List Char
  balance   : Rat
  cardsHeld : Int

@[vdm]
def inv_SummaryRow (r : SummaryRow) : Prop :=
  Vdm.inv_seq1 r.name ∧ Vdm.inv_nat r.cardsHeld

-- Bank.vdmsl : Instalment
@[vdm]
def pre_Instalment (amount : Rat) (months : Int) : Prop :=
  amount > 0 ∧ months > 0

@[vdm]
def Instalment (amount : Rat) (months : Int) : Rat :=
  amount / (months : Rat)

-- PO 4: Instalment non-zero
theorem po4_Instalment_nonZero (amount : Rat) (months : Int) :
  Vdm.inv_nat months → pre_Instalment amount months → months ≠ 0 := by
  intro _ h
  obtain ⟨_, hm⟩ := h
  omega

-- PO 2: Account invariant satisfiability
theorem po2_Account_invSatisfiable : ∃ a : Account, inv_Account a := by
  exact ⟨⟨['X'], 0, ∅⟩, by simp[vdm]⟩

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
  else (Vdm.hd accounts h).balance + TotalBalance_B (Vdm.tl accounts)
termination_by (Vdm.len accounts).toNat
decreasing_by
  cases accounts with
  | nil => simp at h
  | cons a t => simp

-- Strategy C
def TotalBalance_C : List Account → Rat
  | [] => 0
  | a :: rest => a.balance + TotalBalance_C rest

-- Bank.vdmsl : Debit (wrong version)
@[vdm]
def pre_Debit_v1 (_a : Account) (amount : Rat) : Prop := amount > 0

@[vdm]
def Debit_v1 (a : Account) (amount : Rat) : Account :=
  ⟨a.fullName, a.balance - amount, a.cards⟩

-- PO 8: Debit subtype - not provable
-- theorem po8_Debit_subtype_v1 (a : Account) (amount : Rat) :
--   inv_Account a → pre_Debit_v1 a amount → inv_Account (Debit_v1 a amount) := by
--   intro ha hpre
--   refine ⟨?_, ?_⟩
--   · simpa [Debit_v1] using ha.1
--   · sorry

-- PO 8 is not provable: counterexample
example : ¬ (∀ (a : Account) (amount : Rat),
  inv_Account a → pre_Debit_v1 a amount → inv_Account (Debit_v1 a amount)) := by
  intro hAll
  have h := hAll ⟨['X'], -1000, ∅⟩ 1 (by simp [vdm]) (by norm_num [vdm])
  simp [vdm] at h
  norm_num at h

-- Bank.vdmsl : Debit (correct version)
@[vdm]
def pre_Debit (a : Account) (amount : Rat) : Prop :=
  amount > 0 ∧ a.balance - amount ≥ -1000

@[vdm]
def Debit (a : Account) (amount : Rat) : Account :=
  ⟨a.fullName, a.balance - amount, a.cards⟩

-- PO 8: Debit subtype
theorem po8_Debit_subtype (a : Account) (amount : Rat) :
  inv_Account a → pre_Debit a amount → inv_Account (Debit a amount) := by
  intro ha hpre
  obtain ⟨hname, hbal, hcards⟩ := ha
  obtain ⟨hpos, hfloor⟩ := hpre
  refine ⟨?_, ?_, ?_⟩
  · simpa [vdm] using hname
  · simpa [vdm] using hfloor
  · simpa [vdm] using hcards

-- Bank.vdmsl : Ledger
abbrev Ledger := Vdm.VMap AccountId Account

-- Bank.vdmsl : BalanceOf
@[vdm]
def pre_BalanceOf (l : Ledger) (id : AccountId) : Prop :=
  id ∈ l.dom

@[vdm]
def BalanceOf (l : Ledger) (id : AccountId) : Rat :=
  (l.get id).balance

-- PO 6: BalanceOf map apply
theorem po6_BalanceOf_mapApply (l : Ledger) (id : AccountId) :
  pre_BalanceOf l id → id ∈ l.dom := by
  intro h
  exact h

-- Bank.vdmsl : Overdrawn
@[vdm]
def Overdrawn (l : Ledger) : Finset AccountId :=
  l.dom.filter (fun id => (l.get id).balance < 0)

-- PO 17: Overdrawn map apply
theorem po17_Overdrawn_mapApply (l : Ledger) :
  ∀ id ∈ l.dom, id ∈ l.dom := by
  intro id h
  exact h

-- Bank.vdmsl : ValidCard
@[vdm]
def ValidCard (c : Card) (l : Ledger) : Prop :=
  c.ownerId ∈ l.dom ∧ c.number ∈ (l.get c.ownerId).cards

-- PO 18: ValidCard map apply
theorem po18_ValidCard_mapApply (c : Card) (l : Ledger) :
  c.ownerId ∈ l.dom → c.ownerId ∈ l.dom := by
  intro h
  exact h

-- Bank.vdmsl : Deposit
@[vdm]
def pre_Deposit (_acc : Account) (am : Rat) : Prop :=
  am > 0

@[vdm]
def Deposit (acc : Account) (am : Rat) : Account :=
  ⟨acc.fullName, acc.balance + am, acc.cards⟩

@[vdm]
def post_Deposit (acc : Account) (_am : Rat) (RESULT : Account) : Prop :=
  RESULT.balance > acc.balance

-- Bank.vdmsl : Fee
@[vdm]
def Fee : CardStatus -> Rat
  | .ACTIVE  => 2
  | .BLOCKED => 1
  | .EXPIRED => 0

-- Bank.vdmsl : LimitOf
def LimitOf (o : Overdraft) : Rat :=
  if h : o = none then 0
  else o.get (by cases o with
    | none    => exact absurd rfl h
    | some v  => rfl)

-- Bank.vdmsl : NameLength
@[vdm]
def NameLength (a : Account) : Int :=
  Vdm.len a.fullName

-- No PO reference: VDMJ resolves this in the TC, since len of seq1 is a nat1
theorem nameLength_pos (a : Account) : inv_Account a → 0 < NameLength a := by
  intro ha
  simpa [vdm, List.length_pos_iff] using ha.1

-- PO 10 : Deposit postcondition
theorem po10_Deposit_post (a : Account) (amount : Rat) :
  inv_Account a → pre_Deposit a amount → post_Deposit a amount (Deposit a amount) := by
  intro _ hpre
  have h : amount > 0 := hpre
  simp only [vdm]
  linarith

-- PO 12 : Deposit subtype
theorem po12_Deposit_subtype (a : Account) (amount : Rat) :
  inv_Account a → pre_Deposit a amount → inv_Account (Deposit a amount) := by
  intro ha hpre
  obtain ⟨hname, hbal, hcards⟩ := ha
  have h : amount > 0 := hpre
  refine ⟨?_, ?_, ?_⟩
  · simpa [vdm] using hname
  · simp only [vdm]; linarith
  · simpa [vdm] using hcards

-- PO 19 : Absorbed
theorem po19_Fee_casesExhaustive (s : CardStatus) :
  s = .ACTIVE ∨ s = .BLOCKED ∨ s = .EXPIRED := by
  cases s <;> simp

-- Bank.vdmsl : AverageBalance
@[vdm]
def pre_AverageBalance (accounts : List Account) : Prop :=
  accounts ≠ []

@[vdm]
def AverageBalance (accounts : List Account) : Rat :=
  TotalBalance_B accounts / (Vdm.len accounts : Rat)

-- Bank.vdmsl : CardShare
@[vdm]
def pre_CardShare (held total : Int) : Prop :=
  held ≤ total

@[vdm]
def cardShare (held total : Int) : Rat :=
  (held : Rat) / (total : Rat)

-- Bank.vdmsl : Shortfall
@[vdm]
def Shortfall (needed available : Int) : Int :=
  needed - available

-- Bank.vdmsl : MonthlyPlan
@[vdm]
def pre_MonthlyPlan (l : Ledger) (id : AccountId) (_months : Int) : Prop :=
  id ∈ l.dom ∧ BalanceOf l id > 0

@[vdm]
def MonthlyPlan (l : Ledger) (id : AccountId) (months : Int) : Rat :=
  Instalment (BalanceOf l id) months

-- Bank.vdmsl : Summarise
def Summarise (accounts : List Account) : List SummaryRow :=
  if h : accounts = [] then []
  else
    [ ⟨(Vdm.hd accounts h).fullName,
       (Vdm.hd accounts h).balance,
       Vdm.card (Vdm.hd accounts h).cards⟩ ] ++ Summarise (Vdm.tl accounts)
  termination_by (Vdm.len accounts).toNat
  decreasing_by
    cases accounts with
    | nil => simp at h
    | cons x t => simp

-- Bank.vdmsl : FeeFor
@[vdm]
def FeeFor (s : CardStatus) (months : Int) : Rat :=
  Fee s * (months : Rat)

-- Bank.vdmsl : Rounded
@[vdm]
def Rounded (x : Rat) : Int :=
  ⌊x⌋

@[vdm]
def post_Rounded (x : Rat) (r : Int) : Prop :=
  (r : Rat) ≤ x ∧ x < (r : Rat) + 1

-- PO 20 : AverageBalance non-zero
theorem po20_AverageBalance_nonZero (accounts : List Account) :
  pre_AverageBalance accounts → Vdm.len accounts ≠ 0 := by
  intro h
  simp only [vdm] at h
  simpa [Vdm.len, List.length_eq_zero_iff] using h

-- PO 23, 24, 25 : FUNC_APPLY
theorem po23_MonthlyPlan_preApply (l : Ledger) (id : AccountId) (_months : Int) :
  id ∈ l.dom → pre_BalanceOf l id := by
  intro h
  exact h

theorem po24_MonthlyPlan_instalmentApply (l : Ledger) (id : AccountId) (months : Int) :
  Vdm.inv_nat1 months → pre_MonthlyPlan l id months →
    pre_Instalment (BalanceOf l id) months := by
  intro hm h
  exact ⟨h.2, hm⟩

theorem po25_MonthlyPlan_balanceOfApply (l : Ledger) (id : AccountId) (months : Int) :
  pre_MonthlyPlan l id months → pre_BalanceOf l id := by
  intro h
  exact h.1

-- PO 26 : TOTAL_FUNCTION on nat
theorem po26_Summarise_measureIsNat (accounts : List Account) :
  Vdm.inv_nat (Vdm.len accounts) := by
  simp [vdm]

-- PO 32 : postcondition on result
theorem po32_Rounded_post (x : Rat) : post_Rounded x (Rounded x) := by
  constructor
  · exact Int.floor_le x
  · exact_mod_cast Int.lt_floor_add_one x
