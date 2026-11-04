/- Generated from Bank by vdm2lean. -/

import Vdm.Prelude
set_option linter.unreachableTactic false
set_option linter.unusedTactic false

-- AccountId = seq1 of (char)  [in 'Bank' (corpus/Bank.vdmsl) at line 7:5]
abbrev AccountId := List Char

@[vdm]
def inv_AccountId (t : AccountId) : Prop :=
  Vdm.inv_seq1 t

-- CardNumber = seq1 of (char)  [in 'Bank' (corpus/Bank.vdmsl) at line 8:5]
abbrev CardNumber := List Char

@[vdm]
def inv_CardNumber (t : CardNumber) : Prop :=
  Vdm.inv_seq1 t

-- CardStatus = (<ACTIVE> | <BLOCKED> | <EXPIRED>)  [in 'Bank' (corpus/Bank.vdmsl) at line 9:5]
inductive CardStatus where
  | ACTIVE
  | BLOCKED
  | EXPIRED
  deriving DecidableEq

@[vdm]
def inv_CardStatus (_t : CardStatus) : Prop :=
  True

-- Overdraft = [real]  [in 'Bank' (corpus/Bank.vdmsl) at line 10:5]
abbrev Overdraft := Option Rat

@[vdm]
def inv_Overdraft (_t : Overdraft) : Prop :=
  True

-- Account = compose Account of fullName:seq1 of (char), balance:real, cards:set of (CardNumber) end 	inv a == ((a.balance) >= -1000)  [in 'Bank' (corpus/Bank.vdmsl) at line 12:5]
structure Account where
  fullName : List Char
  balance : Rat
  cards : Finset CardNumber
  deriving DecidableEq

@[vdm]
def inv_Account (a : Account) : Prop :=
  (Vdm.inv_seq1 a.fullName) ∧ ((∀ cards1 ∈ a.cards, inv_CardNumber cards1) ∧ (a.balance ≥ (-1000)))

-- Card = compose Card of number:CardNumber, ownerId:AccountId, status:CardStatus end  [in 'Bank' (corpus/Bank.vdmsl) at line 18:5]
structure Card where
  number : CardNumber
  ownerId : AccountId
  status : CardStatus
  deriving DecidableEq

@[vdm]
def inv_Card (t : Card) : Prop :=
  (inv_CardNumber t.number) ∧ ((inv_AccountId t.ownerId) ∧ (inv_CardStatus t.status))

-- Ledger = map (AccountId) to (Account)  [in 'Bank' (corpus/Bank.vdmsl) at line 23:5]
abbrev Ledger := Vdm.VMap AccountId Account

@[vdm]
def inv_Ledger (t : Ledger) : Prop :=
  ∀ t1 ∈ t.dom, (inv_AccountId t1) ∧ (inv_Account (t.get t1))

-- SummaryRow = compose SummaryRow of name:seq1 of (char), balance:real, cardsHeld:nat end  [in 'Bank' (corpus/Bank.vdmsl) at line 25:5]
structure SummaryRow where
  name : List Char
  balance : Rat
  cardsHeld : Int
  deriving DecidableEq

@[vdm]
def inv_SummaryRow (t : SummaryRow) : Prop :=
  (Vdm.inv_seq1 t.name) ∧ (Vdm.inv_nat t.cardsHeld)

@[vdm]
def pre_Instalment (amount : Rat) (months : Int) : Prop :=
  (amount > 0) ∧ (months > 0)

-- Instalment: real * nat -> real 	Instalment(amount, months) == (amount / months) 	pre ((amount > 0) and (months > 0))  [in 'Bank' (corpus/Bank.vdmsl) at line 32:5]
@[vdm]
def Instalment (amount : Rat) (months : Int) : Rat :=
  amount / (months : Rat)

@[vdm]
def pre_BalanceOf (ledger : Ledger) (id : AccountId) : Prop :=
  id ∈ ledger.dom

-- BalanceOf: Ledger * AccountId -> real 	BalanceOf(ledger, id) == (ledger(id).balance) 	pre (id in set (dom ledger))  [in 'Bank' (corpus/Bank.vdmsl) at line 37:5]
@[vdm]
def BalanceOf (ledger : Ledger) (id : AccountId) : Rat :=
  (ledger.get id).balance

@[vdm]
def pre_Debit (a : Account) (amount : Rat) : Prop :=
  (amount > 0) ∧ ((a.balance - amount) ≥ (-1000))

-- Debit: Account * real -> Account 	Debit(a, amount) == mu(a, balance |-> ((a.balance) - amount)) 	pre ((amount > 0) and (((a.balance) - amount) >= -1000))  [in 'Bank' (corpus/Bank.vdmsl) at line 43:5]
@[vdm]
def Debit (a : Account) (amount : Rat) : Account :=
  { a with balance := a.balance - amount }

@[vdm]
def pre_Deposit (_a : Account) (amount : Rat) : Prop :=
  amount > 0

-- Deposit: Account * real -> Account 	Deposit(a, amount) == mu(a, balance |-> ((a.balance) + amount)) 	pre (amount > 0) 	post ((RESULT.balance) > (a.balance))  [in 'Bank' (corpus/Bank.vdmsl) at line 49:5]
@[vdm]
def Deposit (a : Account) (amount : Rat) : Account :=
  { a with balance := a.balance + amount }

@[vdm]
def post_Deposit (a : Account) (_amount : Rat) (RESULT : Account) : Prop :=
  RESULT.balance > a.balance

@[vdm]
def measure_TotalBalance (accounts : List Account) : Int :=
  Vdm.len accounts

-- TotalBalance: seq of (Account) -> real 	TotalBalance(accounts) == (if (accounts = []) then 0 else (((hd accounts).balance) + TotalBalance((tl accounts)))) 	measure (len accounts)  [in 'Bank' (corpus/Bank.vdmsl) at line 55:5]
def TotalBalance (accounts : List Account) : Rat :=
  if h1 : accounts = [] then 0 else (Vdm.hd accounts h1).balance + (TotalBalance (Vdm.tl accounts))
termination_by (measure_TotalBalance accounts).toNat
decreasing_by first | (simp_all only [vdm]) | sorry

-- Overdrawn: Ledger -> set of (AccountId) 	Overdrawn(ledger) == {id | id in set (dom ledger) & ((ledger(id).balance) < 0)}  [in 'Bank' (corpus/Bank.vdmsl) at line 62:5]
@[vdm]
def Overdrawn (ledger : Ledger) : Finset AccountId :=
  ledger.dom.filter (fun id => (ledger.get id).balance < 0)

-- ValidCard: Card * Ledger -> bool 	ValidCard(c, ledger) == (((c.ownerId) in set (dom ledger)) and ((c.number) in set (ledger((c.ownerId)).cards)))  [in 'Bank' (corpus/Bank.vdmsl) at line 66:5]
@[vdm]
def ValidCard (c : Card) (ledger : Ledger) : Prop :=
  (c.ownerId ∈ ledger.dom) ∧ (c.number ∈ (ledger.get c.ownerId).cards)

-- Fee: CardStatus -> real 	Fee(s) == (cases s : <ACTIVE> -> 2, <BLOCKED> -> 0, <EXPIRED> -> 0 end)  [in 'Bank' (corpus/Bank.vdmsl) at line 71:5]
@[vdm]
def Fee (s : CardStatus) : Rat :=
  match s with
  | .ACTIVE => 2
  | .BLOCKED => 0
  | .EXPIRED => 0

-- LimitOf: Overdraft -> real 	LimitOf(o) == (if (o = nil) then 0 else o)  [in 'Bank' (corpus/Bank.vdmsl) at line 79:5]
@[vdm]
def LimitOf (o : Overdraft) : Rat :=
  if h1 : o = .none then 0 else Vdm.the o h1

-- NameLength: Account -> nat1 	NameLength(a) == (len (a.fullName))  [in 'Bank' (corpus/Bank.vdmsl) at line 83:5]
@[vdm]
def NameLength (a : Account) : Int :=
  Vdm.len a.fullName

@[vdm]
def pre_AverageBalance (accounts : List Account) : Prop :=
  accounts ≠ []

-- AverageBalance: seq of (Account) -> real 	AverageBalance(accounts) == (TotalBalance(accounts) / (len accounts)) 	pre (accounts <> [])  [in 'Bank' (corpus/Bank.vdmsl) at line 86:5]
@[vdm]
def AverageBalance (accounts : List Account) : Rat :=
  (TotalBalance accounts) / ((Vdm.len accounts : Int) : Rat)

@[vdm]
def pre_CardShare (held : Int) (total : Int) : Prop :=
  held ≤ total

-- CardShare: nat * nat1 -> real 	CardShare(held, total) == (held / total) 	pre (held <= total)  [in 'Bank' (corpus/Bank.vdmsl) at line 91:5]
@[vdm]
def CardShare (held : Int) (total : Int) : Rat :=
  (held : Rat) / (total : Rat)

-- Shortfall: nat * nat -> int 	Shortfall(needed, have) == (needed - have)  [in 'Bank' (corpus/Bank.vdmsl) at line 96:5]
@[vdm]
def Shortfall (needed : Int) («have» : Int) : Int :=
  needed - «have»

@[vdm]
def pre_MonthlyPlan (ledger : Ledger) (id : AccountId) (_months : Int) : Prop :=
  (id ∈ ledger.dom) ∧ ((BalanceOf ledger id) > 0)

-- MonthlyPlan: Ledger * AccountId * nat1 -> real 	MonthlyPlan(ledger, id, months) == Instalment(BalanceOf(ledger, id), months) 	pre ((id in set (dom ledger)) and (BalanceOf(ledger, id) > 0))  [in 'Bank' (corpus/Bank.vdmsl) at line 100:5]
@[vdm]
def MonthlyPlan (ledger : Ledger) (id : AccountId) (months : Int) : Rat :=
  Instalment (BalanceOf ledger id) months

@[vdm]
def measure_Summarise (accounts : List Account) : Int :=
  Vdm.len accounts

-- Summarise: seq of (Account) -> seq of (SummaryRow) 	Summarise(accounts) == (if (accounts = []) then [] else ([mk_SummaryRow(((hd accounts).fullName), ((hd accounts).balance), (card ((hd accounts).cards)))] ^ Summarise((tl accounts)))) 	measure (len accounts)  [in 'Bank' (corpus/Bank.vdmsl) at line 105:5]
def Summarise (accounts : List Account) : List SummaryRow :=
  if h1 : accounts = [] then [] else [⟨(Vdm.hd accounts h1).fullName, (Vdm.hd accounts h1).balance, Vdm.card (Vdm.hd accounts h1).cards⟩] ++ (Summarise (Vdm.tl accounts))
termination_by (measure_Summarise accounts).toNat
decreasing_by first | (simp_all only [vdm]) | sorry

-- FeeFor: CardStatus -> (nat1 -> real) 	FeeFor(s)(months) == (Fee(s) * months)  [in 'Bank' (corpus/Bank.vdmsl) at line 114:5]
@[vdm]
def FeeFor (s : CardStatus) (months : Int) : Rat :=
  (Fee s) * (months : Rat)

-- Rounded((x:real))r:int == 	(floor x) 	post ((r <= x) and (x < (r + 1)))  [in 'Bank' (corpus/Bank.vdmsl) at line 118:5]
@[vdm]
def Rounded (x : Rat) : Int :=
  Int.floor x

@[vdm]
def post_Rounded (x : Rat) (r : Int) : Prop :=
  ((r : Rat) ≤ x) ∧ (x < ((r + 1 : Int) : Rat))

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall a:Account! &   is_(inv_Account(a), bool))  [PO 1, in 'Bank' (corpus/Bank.vdmsl) at line 16:9]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

-- exists a : Account & ((a.balance) >= -1000)  [PO 2, in 'Bank' (corpus/Bank.vdmsl) at line 16:9]
theorem po2_Account_inv_satisfiability :
  ∃ a : Account, (inv_Account a) ∧ (a.balance ≥ (-1000)) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall amount:real, months:nat &   is_(pre_Instalment(amount, months), bool))  [PO 3, in 'Bank' (corpus/Bank.vdmsl) at line 35:20]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

-- (forall amount:real, months:nat & pre_Instalment(amount, months) =>   months <> 0)  [PO 4, in 'Bank' (corpus/Bank.vdmsl) at line 34:16]
theorem po4_Instalment_non_zero :
  ∀ amount : Rat, ∀ months : Int, (Vdm.inv_nat months) → ((pre_Instalment amount months) → (months ≠ 0)) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall ledger:Ledger, id:AccountId &   is_(pre_BalanceOf(ledger, id), bool))  [PO 5, in 'Bank' (corpus/Bank.vdmsl) at line 40:12]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

-- (forall ledger:Ledger, id:AccountId & pre_BalanceOf(ledger, id) =>   id in set dom ledger)  [PO 6, in 'Bank' (corpus/Bank.vdmsl) at line 39:9]
theorem po6_BalanceOf_map_apply :
  ∀ ledger : Ledger, (inv_Ledger ledger) → (∀ id : AccountId, (inv_AccountId id) → ((pre_BalanceOf ledger id) → (id ∈ ledger.dom))) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall a:Account, amount:real &   is_(pre_Debit(a, amount), bool))  [PO 7, in 'Bank' (corpus/Bank.vdmsl) at line 47:20]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall a:Account, amount:real &   is_(pre_Deposit(a, amount), bool))  [PO 8, in 'Bank' (corpus/Bank.vdmsl) at line 52:16]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

-- (forall a:Account, amount:real &   pre_Deposit(a, amount) => post_Deposit(a, amount, mu(a, balance |-> ((a.balance) + amount))))  [PO 9, in 'Bank' (corpus/Bank.vdmsl) at line 49:5]
theorem po9_post_Deposit_func_post_condition :
  ∀ a : Account, (inv_Account a) → (∀ amount : Rat, (pre_Deposit a amount) → (post_Deposit a amount { a with balance := a.balance + amount })) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall a:Account, amount:real, RESULT:Account &   is_(post_Deposit(a, amount, RESULT), bool))  [PO 10, in 'Bank' (corpus/Bank.vdmsl) at line 53:25]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

-- (forall accounts:seq of Account &   is_(measure_TotalBalance(accounts), nat))  [PO 11, in 'Bank' (corpus/Bank.vdmsl) at line 60:13]
theorem po11_measure_TotalBalance_total_function :
  ∀ accounts : List Account, (∀ accounts1 ∈ accounts, inv_Account accounts1) → (Vdm.inv_nat (measure_TotalBalance accounts)) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 12, in 'Bank' (corpus/Bank.vdmsl) at line 59:18]
  NON_EMPTY_SEQ -- no separate theorem is needed: a dependent accessor (hd, index) takes the non-emptiness proof as an argument, and a total one (tl) requires nothing because Vdm.tl is defined on the empty sequence -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     measure_TotalBalance(accounts) > measure_TotalBalance(tl accounts)))  [PO 13, in 'Bank' (corpus/Bank.vdmsl) at line 59:38]
  FUNC_RECURSIVE -- absorbed: Lean will not accept the recursive definition without a termination argument, which is the decreasing_by goal -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 14, in 'Bank' (corpus/Bank.vdmsl) at line 59:54]
  NON_EMPTY_SEQ -- no separate theorem is needed: a dependent accessor (hd, index) takes the non-emptiness proof as an argument, and a total one (tl) requires nothing because Vdm.tl is defined on the empty sequence -/

-- (forall ledger:Ledger &   (forall id in set (dom ledger) &     id in set dom ledger))  [PO 15, in 'Bank' (corpus/Bank.vdmsl) at line 64:39]
theorem po15_Overdrawn_map_apply :
  ∀ ledger : Ledger, (inv_Ledger ledger) → (∀ id ∈ ledger.dom, id ∈ ledger.dom) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

-- (forall c:Card, ledger:Ledger &   (((c.ownerId) in set (dom ledger)) =>     (c.ownerId) in set dom ledger))  [PO 16, in 'Bank' (corpus/Bank.vdmsl) at line 69:25]
theorem po16_ValidCard_map_apply :
  ∀ c : Card, (inv_Card c) → (∀ ledger : Ledger, (inv_Ledger ledger) → ((c.ownerId ∈ ledger.dom) → (c.ownerId ∈ ledger.dom))) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall s:CardStatus &   s = <ACTIVE> or s = <BLOCKED> or s = <EXPIRED>)  [PO 17, in 'Bank' (corpus/Bank.vdmsl) at line 73:9]
  CASES_EXHAUSTIVE -- absorbed: match is checked for exhaustiveness by Lean's elaborator -/

-- (forall o:Overdraft &   is_real((if (o = nil) then 0 else o)))  [PO 18, in 'Bank' (corpus/Bank.vdmsl) at line 79:5]
theorem po18_LimitOf_sub_type :
  ∀ o : Overdraft, (inv_Overdraft o) → True := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall accounts:seq of Account &   is_(pre_AverageBalance(accounts), bool))  [PO 19, in 'Bank' (corpus/Bank.vdmsl) at line 89:18]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

-- (forall accounts:seq of Account & pre_AverageBalance(accounts) =>   (len accounts) <> 0)  [PO 20, in 'Bank' (corpus/Bank.vdmsl) at line 88:32]
theorem po20_AverageBalance_non_zero :
  ∀ accounts : List Account, (∀ accounts1 ∈ accounts, inv_Account accounts1) → ((pre_AverageBalance accounts) → ((Vdm.len accounts) ≠ 0)) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall held:nat, total:nat1 &   is_(pre_CardShare(held, total), bool))  [PO 21, in 'Bank' (corpus/Bank.vdmsl) at line 94:14]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall ledger:Ledger, id:AccountId, months:nat1 &   is_(pre_MonthlyPlan(ledger, id, months), bool))  [PO 22, in 'Bank' (corpus/Bank.vdmsl) at line 103:30]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

-- (forall ledger:Ledger, id:AccountId, months:nat1 &   ((id in set (dom ledger)) =>     pre_BalanceOf(ledger, id)))  [PO 23, in 'Bank' (corpus/Bank.vdmsl) at line 103:34]
theorem po23_pre_MonthlyPlan_func_apply :
  ∀ ledger : Ledger, (inv_Ledger ledger) → (∀ id : AccountId, (inv_AccountId id) → (∀ months : Int, (Vdm.inv_nat1 months) → ((id ∈ ledger.dom) → (pre_BalanceOf ledger id)))) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

-- (forall ledger:Ledger, id:AccountId, months:nat1 & pre_MonthlyPlan(ledger, id, months) =>   pre_Instalment(BalanceOf(ledger, id), months))  [PO 24, in 'Bank' (corpus/Bank.vdmsl) at line 102:9]
theorem po24_MonthlyPlan_func_apply :
  ∀ ledger : Ledger, (inv_Ledger ledger) → (∀ id : AccountId, (inv_AccountId id) → (∀ months : Int, (Vdm.inv_nat1 months) → ((pre_MonthlyPlan ledger id months) → (pre_Instalment (BalanceOf ledger id) months)))) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

-- (forall ledger:Ledger, id:AccountId, months:nat1 & pre_MonthlyPlan(ledger, id, months) =>   pre_BalanceOf(ledger, id))  [PO 25, in 'Bank' (corpus/Bank.vdmsl) at line 102:20]
theorem po25_MonthlyPlan_func_apply :
  ∀ ledger : Ledger, (inv_Ledger ledger) → (∀ id : AccountId, (inv_AccountId id) → (∀ months : Int, (Vdm.inv_nat1 months) → ((pre_MonthlyPlan ledger id months) → (pre_BalanceOf ledger id)))) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

-- (forall accounts:seq of Account &   is_(measure_Summarise(accounts), nat))  [PO 26, in 'Bank' (corpus/Bank.vdmsl) at line 112:13]
theorem po26_measure_Summarise_total_function :
  ∀ accounts : List Account, (∀ accounts1 ∈ accounts, inv_Account accounts1) → (Vdm.inv_nat (measure_Summarise accounts)) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 27, in 'Bank' (corpus/Bank.vdmsl) at line 109:34]
  NON_EMPTY_SEQ -- no separate theorem is needed: a dependent accessor (hd, index) takes the non-emptiness proof as an argument, and a total one (tl) requires nothing because Vdm.tl is defined on the empty sequence -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 28, in 'Bank' (corpus/Bank.vdmsl) at line 110:34]
  NON_EMPTY_SEQ -- no separate theorem is needed: a dependent accessor (hd, index) takes the non-emptiness proof as an argument, and a total one (tl) requires nothing because Vdm.tl is defined on the empty sequence -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 29, in 'Bank' (corpus/Bank.vdmsl) at line 111:39]
  NON_EMPTY_SEQ -- no separate theorem is needed: a dependent accessor (hd, index) takes the non-emptiness proof as an argument, and a total one (tl) requires nothing because Vdm.tl is defined on the empty sequence -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     measure_Summarise(accounts) > measure_Summarise(tl accounts)))  [PO 30, in 'Bank' (corpus/Bank.vdmsl) at line 111:60]
  FUNC_RECURSIVE -- absorbed: Lean will not accept the recursive definition without a termination argument, which is the decreasing_by goal -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 31, in 'Bank' (corpus/Bank.vdmsl) at line 111:73]
  NON_EMPTY_SEQ -- no separate theorem is needed: a dependent accessor (hd, index) takes the non-emptiness proof as an argument, and a total one (tl) requires nothing because Vdm.tl is defined on the empty sequence -/

-- (forall x:real &   post_Rounded(x, (floor x)))  [PO 32, in 'Bank' (corpus/Bank.vdmsl) at line 118:5]
theorem po32_post_Rounded_func_post_condition :
  ∀ x : Rat, post_Rounded x (Int.floor x) := by
  try (first
   | (intros; simp_all only [vdm]; done)
   | (intros; try simp_all only [vdm]; omega)
   | (intros; try simp_all only [vdm]; linarith))
  all_goals sorry

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall x:real, r:int &   is_(post_Rounded(x, r), bool))  [PO 33, in 'Bank' (corpus/Bank.vdmsl) at line 119:17]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

