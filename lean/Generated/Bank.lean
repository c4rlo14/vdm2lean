/- Generated from Bank by vdm2lean. -/

import Vdm.Prelude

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

/- NOT TRANSLATED: TCUnionType
   CardStatus = (<ACTIVE> | <BLOCKED> | <EXPIRED>)  [in 'Bank' (corpus/Bank.vdmsl) at line 9:5] -/

/- NOT TRANSLATED: TCOptionalType
   Overdraft = [real]  [in 'Bank' (corpus/Bank.vdmsl) at line 10:5] -/

-- Account = compose Account of fullName:seq1 of (char), balance:real, cards:set of (CardNumber) end 	inv a == ((a.balance) >= -1000)  [in 'Bank' (corpus/Bank.vdmsl) at line 12:5]
structure Account where
  fullName : List Char
  balance : Rat
  cards : Finset CardNumber

@[vdm]
def inv_Account (a : Account) : Prop :=
  (Vdm.inv_seq1 a.fullName) ∧ ((∀ cards1 ∈ a.cards, inv_CardNumber cards1) ∧ (a.balance ≥ (-1000)))

-- Card = compose Card of number:CardNumber, ownerId:AccountId, status:CardStatus end  [in 'Bank' (corpus/Bank.vdmsl) at line 18:5]
structure Card where
  number : CardNumber
  ownerId : AccountId
  status : CardStatus

@[vdm]
def inv_Card (t : Card) : Prop :=
  (inv_CardNumber t.number) ∧ ((inv_AccountId t.ownerId) ∧ (inv_CardStatus t.status))

/- NOT TRANSLATED: TCMapType
   Ledger = map (AccountId) to (Account)  [in 'Bank' (corpus/Bank.vdmsl) at line 23:5] -/

-- SummaryRow = compose SummaryRow of name:seq1 of (char), balance:real, cardsHeld:nat end  [in 'Bank' (corpus/Bank.vdmsl) at line 25:5]
structure SummaryRow where
  name : List Char
  balance : Rat
  cardsHeld : Int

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

/- NOT TRANSLATED: pre clause: binary operator in set
   BalanceOf: Ledger * AccountId -> real 	BalanceOf(ledger, id) == (ledger(id).balance) 	pre (id in set (dom ledger))  [in 'Bank' (corpus/Bank.vdmsl) at line 37:5] -/

/- NOT TRANSLATED: body: TCApplyExpression
   BalanceOf: Ledger * AccountId -> real 	BalanceOf(ledger, id) == (ledger(id).balance) 	pre (id in set (dom ledger))  [in 'Bank' (corpus/Bank.vdmsl) at line 37:5] -/

-- BalanceOf: Ledger * AccountId -> real 	BalanceOf(ledger, id) == (ledger(id).balance) 	pre (id in set (dom ledger))  [in 'Bank' (corpus/Bank.vdmsl) at line 37:5]
def BalanceOf (ledger : Ledger) (id : AccountId) : Rat :=
  sorry

@[vdm]
def pre_Debit (a : Account) (amount : Rat) : Prop :=
  (amount > 0) ∧ ((a.balance - amount) ≥ (-1000))

/- NOT TRANSLATED: body: TCMuExpression
   Debit: Account * real -> Account 	Debit(a, amount) == mu(a, balance |-> ((a.balance) - amount)) 	pre ((amount > 0) and (((a.balance) - amount) >= -1000))  [in 'Bank' (corpus/Bank.vdmsl) at line 43:5] -/

-- Debit: Account * real -> Account 	Debit(a, amount) == mu(a, balance |-> ((a.balance) - amount)) 	pre ((amount > 0) and (((a.balance) - amount) >= -1000))  [in 'Bank' (corpus/Bank.vdmsl) at line 43:5]
def Debit (a : Account) (amount : Rat) : Account :=
  sorry

@[vdm]
def pre_Deposit (a : Account) (amount : Rat) : Prop :=
  amount > 0

/- NOT TRANSLATED: body: TCMuExpression
   Deposit: Account * real -> Account 	Deposit(a, amount) == mu(a, balance |-> ((a.balance) + amount)) 	pre (amount > 0) 	post ((RESULT.balance) > (a.balance))  [in 'Bank' (corpus/Bank.vdmsl) at line 49:5] -/

-- Deposit: Account * real -> Account 	Deposit(a, amount) == mu(a, balance |-> ((a.balance) + amount)) 	pre (amount > 0) 	post ((RESULT.balance) > (a.balance))  [in 'Bank' (corpus/Bank.vdmsl) at line 49:5]
def Deposit (a : Account) (amount : Rat) : Account :=
  sorry

@[vdm]
def post_Deposit (a : Account) (amount : Rat) (RESULT : Account) : Prop :=
  RESULT.balance > a.balance

/- NOT TRANSLATED: recursive function TotalBalance
   TotalBalance: seq of (Account) -> real 	TotalBalance(accounts) == (if (accounts = []) then 0 else (((hd accounts).balance) + TotalBalance((tl accounts)))) 	measure (len accounts)  [in 'Bank' (corpus/Bank.vdmsl) at line 55:5] -/

/- NOT TRANSLATED: body: TCSetCompExpression
   Overdrawn: Ledger -> set of (AccountId) 	Overdrawn(ledger) == {id | id in set (dom ledger) & ((ledger(id).balance) < 0)}  [in 'Bank' (corpus/Bank.vdmsl) at line 62:5] -/

-- Overdrawn: Ledger -> set of (AccountId) 	Overdrawn(ledger) == {id | id in set (dom ledger) & ((ledger(id).balance) < 0)}  [in 'Bank' (corpus/Bank.vdmsl) at line 62:5]
def Overdrawn (ledger : Ledger) : Finset AccountId :=
  sorry

/- NOT TRANSLATED: body: binary operator in set
   ValidCard: Card * Ledger -> bool 	ValidCard(c, ledger) == (((c.ownerId) in set (dom ledger)) and ((c.number) in set (ledger((c.ownerId)).cards)))  [in 'Bank' (corpus/Bank.vdmsl) at line 66:5] -/

-- ValidCard: Card * Ledger -> bool 	ValidCard(c, ledger) == (((c.ownerId) in set (dom ledger)) and ((c.number) in set (ledger((c.ownerId)).cards)))  [in 'Bank' (corpus/Bank.vdmsl) at line 66:5]
def ValidCard (c : Card) (ledger : Ledger) : Prop :=
  sorry

/- NOT TRANSLATED: body: TCCasesExpression
   Fee: CardStatus -> real 	Fee(s) == (cases s : <ACTIVE> -> 2, <BLOCKED> -> 0, <EXPIRED> -> 0 end)  [in 'Bank' (corpus/Bank.vdmsl) at line 71:5] -/

-- Fee: CardStatus -> real 	Fee(s) == (cases s : <ACTIVE> -> 2, <BLOCKED> -> 0, <EXPIRED> -> 0 end)  [in 'Bank' (corpus/Bank.vdmsl) at line 71:5]
def Fee (s : CardStatus) : Rat :=
  sorry

/- NOT TRANSLATED: body: TCIfExpression
   LimitOf: Overdraft -> real 	LimitOf(o) == (if (o = nil) then 0 else o)  [in 'Bank' (corpus/Bank.vdmsl) at line 79:5] -/

-- LimitOf: Overdraft -> real 	LimitOf(o) == (if (o = nil) then 0 else o)  [in 'Bank' (corpus/Bank.vdmsl) at line 79:5]
def LimitOf (o : Overdraft) : Rat :=
  sorry

-- NameLength: Account -> nat1 	NameLength(a) == (len (a.fullName))  [in 'Bank' (corpus/Bank.vdmsl) at line 83:5]
@[vdm]
def NameLength (a : Account) : Int :=
  Vdm.len a.fullName

@[vdm]
def pre_AverageBalance (accounts : List Account) : Prop :=
  accounts ≠ []

/- NOT TRANSLATED: body: TCApplyExpression
   AverageBalance: seq of (Account) -> real 	AverageBalance(accounts) == (TotalBalance(accounts) / (len accounts)) 	pre (accounts <> [])  [in 'Bank' (corpus/Bank.vdmsl) at line 86:5] -/

-- AverageBalance: seq of (Account) -> real 	AverageBalance(accounts) == (TotalBalance(accounts) / (len accounts)) 	pre (accounts <> [])  [in 'Bank' (corpus/Bank.vdmsl) at line 86:5]
def AverageBalance (accounts : List Account) : Rat :=
  sorry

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

/- NOT TRANSLATED: pre clause: binary operator in set
   MonthlyPlan: Ledger * AccountId * nat1 -> real 	MonthlyPlan(ledger, id, months) == Instalment(BalanceOf(ledger, id), months) 	pre ((id in set (dom ledger)) and (BalanceOf(ledger, id) > 0))  [in 'Bank' (corpus/Bank.vdmsl) at line 100:5] -/

/- NOT TRANSLATED: body: TCApplyExpression
   MonthlyPlan: Ledger * AccountId * nat1 -> real 	MonthlyPlan(ledger, id, months) == Instalment(BalanceOf(ledger, id), months) 	pre ((id in set (dom ledger)) and (BalanceOf(ledger, id) > 0))  [in 'Bank' (corpus/Bank.vdmsl) at line 100:5] -/

-- MonthlyPlan: Ledger * AccountId * nat1 -> real 	MonthlyPlan(ledger, id, months) == Instalment(BalanceOf(ledger, id), months) 	pre ((id in set (dom ledger)) and (BalanceOf(ledger, id) > 0))  [in 'Bank' (corpus/Bank.vdmsl) at line 100:5]
def MonthlyPlan (ledger : Ledger) (id : AccountId) (months : Int) : Rat :=
  sorry

/- NOT TRANSLATED: recursive function Summarise
   Summarise: seq of (Account) -> seq of (SummaryRow) 	Summarise(accounts) == (if (accounts = []) then [] else ([mk_SummaryRow(((hd accounts).fullName), ((hd accounts).balance), (card ((hd accounts).cards)))] ^ Summarise((tl accounts)))) 	measure (len accounts)  [in 'Bank' (corpus/Bank.vdmsl) at line 105:5] -/

/- NOT TRANSLATED: body: TCApplyExpression
   FeeFor: CardStatus -> (nat1 -> real) 	FeeFor(s)(months) == (Fee(s) * months)  [in 'Bank' (corpus/Bank.vdmsl) at line 114:5] -/

-- FeeFor: CardStatus -> (nat1 -> real) 	FeeFor(s)(months) == (Fee(s) * months)  [in 'Bank' (corpus/Bank.vdmsl) at line 114:5]
def FeeFor (s : CardStatus) (months : Int) : Rat :=
  sorry

/- NOT TRANSLATED: body: unary operator TCFloorExpression
   Rounded((x:real))r:int == 	(floor x) 	post ((r <= x) and (x < (r + 1)))  [in 'Bank' (corpus/Bank.vdmsl) at line 118:5] -/

-- Rounded((x:real))r:int == 	(floor x) 	post ((r <= x) and (x < (r + 1)))  [in 'Bank' (corpus/Bank.vdmsl) at line 118:5]
def Rounded (x : Rat) : Int :=
  sorry

@[vdm]
def post_Rounded (x : Rat) (r : Int) : Prop :=
  ((r : Rat) ≤ x) ∧ (x < ((r + 1 : Int) : Rat))

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall a:Account! &   is_(inv_Account(a), bool))  [PO 1, in 'Bank' (corpus/Bank.vdmsl) at line 16:9]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

-- exists a : Account & ((a.balance) >= -1000)  [PO 2, in 'Bank' (corpus/Bank.vdmsl) at line 16:9]
theorem po2_Account_inv_satisfiability :
  ∃ a : Account, (inv_Account a) ∧ (a.balance ≥ (-1000)) := by
  sorry

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall amount:real, months:nat &   is_(pre_Instalment(amount, months), bool))  [PO 3, in 'Bank' (corpus/Bank.vdmsl) at line 35:20]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

/- NOT TRANSLATED: NON_ZERO -- provable, but the statement did not translate: TCApplyExpression
   (forall amount:real, months:nat & pre_Instalment(amount, months) =>   months <> 0)  [PO 4, in 'Bank' (corpus/Bank.vdmsl) at line 34:16] -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall ledger:Ledger, id:AccountId &   is_(pre_BalanceOf(ledger, id), bool))  [PO 5, in 'Bank' (corpus/Bank.vdmsl) at line 40:12]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

/- NOT TRANSLATED: MAP_APPLY -- provable, but the statement did not translate: TCApplyExpression
   (forall ledger:Ledger, id:AccountId & pre_BalanceOf(ledger, id) =>   id in set dom ledger)  [PO 6, in 'Bank' (corpus/Bank.vdmsl) at line 39:9] -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall a:Account, amount:real &   is_(pre_Debit(a, amount), bool))  [PO 7, in 'Bank' (corpus/Bank.vdmsl) at line 47:20]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall a:Account, amount:real &   is_(pre_Deposit(a, amount), bool))  [PO 8, in 'Bank' (corpus/Bank.vdmsl) at line 52:16]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

/- NOT TRANSLATED: FUNC_POST_CONDITION -- provable, but the statement did not translate: TCApplyExpression
   (forall a:Account, amount:real &   pre_Deposit(a, amount) => post_Deposit(a, amount, mu(a, balance |-> ((a.balance) + amount))))  [PO 9, in 'Bank' (corpus/Bank.vdmsl) at line 49:5] -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall a:Account, amount:real, RESULT:Account &   is_(post_Deposit(a, amount, RESULT), bool))  [PO 10, in 'Bank' (corpus/Bank.vdmsl) at line 53:25]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

/- NOT TRANSLATED: TOTAL_FUNCTION -- provable, but the statement did not translate: TCApplyExpression
   (forall accounts:seq of Account &   is_(measure_TotalBalance(accounts), nat))  [PO 11, in 'Bank' (corpus/Bank.vdmsl) at line 60:13] -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 12, in 'Bank' (corpus/Bank.vdmsl) at line 59:18]
  NON_EMPTY_SEQ -- absorbed: the library's sequence accessors take the non-emptiness proof as an argument, so Lean requires the same property at the point of use -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     measure_TotalBalance(accounts) > measure_TotalBalance(tl accounts)))  [PO 13, in 'Bank' (corpus/Bank.vdmsl) at line 59:38]
  FUNC_RECURSIVE -- absorbed: Lean will not accept the recursive definition without a termination argument, which is the decreasing_by goal -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 14, in 'Bank' (corpus/Bank.vdmsl) at line 59:54]
  NON_EMPTY_SEQ -- absorbed: the library's sequence accessors take the non-emptiness proof as an argument, so Lean requires the same property at the point of use -/

/- NOT TRANSLATED: MAP_APPLY -- provable, but the statement did not translate: binary operator in set
   (forall ledger:Ledger &   (forall id in set (dom ledger) &     id in set dom ledger))  [PO 15, in 'Bank' (corpus/Bank.vdmsl) at line 64:39] -/

/- NOT TRANSLATED: MAP_APPLY -- provable, but the statement did not translate: binary operator in set
   (forall c:Card, ledger:Ledger &   (((c.ownerId) in set (dom ledger)) =>     (c.ownerId) in set dom ledger))  [PO 16, in 'Bank' (corpus/Bank.vdmsl) at line 69:25] -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall s:CardStatus &   s = <ACTIVE> or s = <BLOCKED> or s = <EXPIRED>)  [PO 17, in 'Bank' (corpus/Bank.vdmsl) at line 73:9]
  CASES_EXHAUSTIVE -- absorbed: match is checked for exhaustiveness by Lean's elaborator -/

/- NOT TRANSLATED: SUB_TYPE -- provable, but the statement did not translate: TCIfExpression
   (forall o:Overdraft &   is_real((if (o = nil) then 0 else o)))  [PO 18, in 'Bank' (corpus/Bank.vdmsl) at line 79:5] -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall accounts:seq of Account &   is_(pre_AverageBalance(accounts), bool))  [PO 19, in 'Bank' (corpus/Bank.vdmsl) at line 89:18]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

/- NOT TRANSLATED: NON_ZERO -- provable, but the statement did not translate: TCApplyExpression
   (forall accounts:seq of Account & pre_AverageBalance(accounts) =>   (len accounts) <> 0)  [PO 20, in 'Bank' (corpus/Bank.vdmsl) at line 88:32] -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall held:nat, total:nat1 &   is_(pre_CardShare(held, total), bool))  [PO 21, in 'Bank' (corpus/Bank.vdmsl) at line 94:14]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall ledger:Ledger, id:AccountId, months:nat1 &   is_(pre_MonthlyPlan(ledger, id, months), bool))  [PO 22, in 'Bank' (corpus/Bank.vdmsl) at line 103:30]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

/- NOT TRANSLATED: FUNC_APPLY -- provable, but the statement did not translate: binary operator in set
   (forall ledger:Ledger, id:AccountId, months:nat1 &   ((id in set (dom ledger)) =>     pre_BalanceOf(ledger, id)))  [PO 23, in 'Bank' (corpus/Bank.vdmsl) at line 103:34] -/

/- NOT TRANSLATED: FUNC_APPLY -- provable, but the statement did not translate: TCApplyExpression
   (forall ledger:Ledger, id:AccountId, months:nat1 & pre_MonthlyPlan(ledger, id, months) =>   pre_Instalment(BalanceOf(ledger, id), months))  [PO 24, in 'Bank' (corpus/Bank.vdmsl) at line 102:9] -/

/- NOT TRANSLATED: FUNC_APPLY -- provable, but the statement did not translate: TCApplyExpression
   (forall ledger:Ledger, id:AccountId, months:nat1 & pre_MonthlyPlan(ledger, id, months) =>   pre_BalanceOf(ledger, id))  [PO 25, in 'Bank' (corpus/Bank.vdmsl) at line 102:20] -/

/- NOT TRANSLATED: TOTAL_FUNCTION -- provable, but the statement did not translate: TCApplyExpression
   (forall accounts:seq of Account &   is_(measure_Summarise(accounts), nat))  [PO 26, in 'Bank' (corpus/Bank.vdmsl) at line 112:13] -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 27, in 'Bank' (corpus/Bank.vdmsl) at line 109:34]
  NON_EMPTY_SEQ -- absorbed: the library's sequence accessors take the non-emptiness proof as an argument, so Lean requires the same property at the point of use -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 28, in 'Bank' (corpus/Bank.vdmsl) at line 110:34]
  NON_EMPTY_SEQ -- absorbed: the library's sequence accessors take the non-emptiness proof as an argument, so Lean requires the same property at the point of use -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 29, in 'Bank' (corpus/Bank.vdmsl) at line 111:39]
  NON_EMPTY_SEQ -- absorbed: the library's sequence accessors take the non-emptiness proof as an argument, so Lean requires the same property at the point of use -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     measure_Summarise(accounts) > measure_Summarise(tl accounts)))  [PO 30, in 'Bank' (corpus/Bank.vdmsl) at line 111:60]
  FUNC_RECURSIVE -- absorbed: Lean will not accept the recursive definition without a termination argument, which is the decreasing_by goal -/

/- ABSORBED BY LEAN'S OWN CHECKER
  (forall accounts:seq of Account &   (not (accounts = []) =>     accounts <> []))  [PO 31, in 'Bank' (corpus/Bank.vdmsl) at line 111:73]
  NON_EMPTY_SEQ -- absorbed: the library's sequence accessors take the non-emptiness proof as an argument, so Lean requires the same property at the point of use -/

/- NOT TRANSLATED: FUNC_POST_CONDITION -- provable, but the statement did not translate: TCApplyExpression
   (forall x:real &   post_Rounded(x, (floor x)))  [PO 32, in 'Bank' (corpus/Bank.vdmsl) at line 118:5] -/

/- INEXPRESSIBLE IN A TOTAL LOGIC
  (forall x:real, r:int &   is_(post_Rounded(x, r), bool))  [PO 33, in 'Bank' (corpus/Bank.vdmsl) at line 119:17]
  TOTAL_FUNCTION -- is_(p(x), bool) asks whether a predicate is defined everywhere. Every Lean function into Prop is total by construction, so the question degenerates -/

