# The supported subset of VDM-SL

**Frozen 21 September 2026.** Reviewed, after Phase 2: no construct entered or left the subset. What changed is cross-references to findings made while building the support library, and the new section describing that library. Anything that moves the boundary itself is a scope change and must be recorded in `notes.md` with a reason.

It is written as "what we support, what we do not, and why".

## How the boundary is drawn

The subset is defined on **two levels**.

The first is the obvious one: which VDM-SL constructs may appear in an input specification. The
second is which **proof obligation kinds** the translator will produce a Lean statement for.
They are not the same: a construct that is in scope can generate an obligation whose *body* contains a construct that is out of scope (F4), and an obligation kind can be in scope as a statement while being impossible to state faithfully in a total logic (F12).

Every obligation the translator meets falls into one of four categories:

| category | meaning |
|---|---|
| **proved** | emitted as a Lean `theorem`, discharged by tactic or by hand |
| **absorbed** | Lean's own checker requires the same property; no separate theorem is emitted |
| **inexpressible** | the question cannot be asked in a total logic; reported, not emitted |
| **out of scope** | only from constructs excluded below |

The translator must **report** every obligation it does not emit, with its category. Silently dropping an obligation would make the output not faithful.

---

## Types

| VDM-SL | in | Lean | note |
|---|:--:|---|---|
| `bool` | YES | `Prop` | D8 — not `Bool`; loses executability, keeps quantifiers. A `Prop` field also makes a record's `DecidableEq` noncomputable, costing `decide` and `#guard` (D12) |
| `nat`, `nat1` | YES | `Nat` | `nat1` as `Nat` plus `0 < n` in `inv_T`, never a `Subtype` |
| `int` | YES | `Int` | |
| `rat`, `real` | YES | `Rat` | see below |
| `char` | YES | `Char` | |
| `seq of char` | YES | `List Char` | not `String`, so the sequence operators stay uniform |
| product `T1 * T2` | YES | `T1 × T2` | |
| record `::` | YES | `structure` | plus `inv_T` (F7) |
| named type `T = U inv ...` | YES | `abbrev` + `inv_T` | `abbrev`, never `def` (F9); `abbrev` also reproduces VDM-SL's structural type equivalence, so two synonyms of one carrier stay interchangeable exactly as they are in VDM (F17) |
| `set of T` | YES | `Finset T` | requires `DecidableEq T`; propagates to every element type |
| `set1 of T` | NO | — | trivially addable as a `S ≠ ∅` clause in `inv_T`, but absent from the corpus; candidate extension, Q5 |
| `seq of T`, `seq1 of T` | YES | `List T` | `seq1` as a non-emptiness clause in `inv_T` |
| `map K to V` | YES | `VMap K V` | D7 |
| optional `[T]` | YES | `Option T` | access via dependent `if h :` (D6a) |
| quote types, unions of quotes | YES | `inductive` | exhaustiveness absorbed by `match` |
| general union `T1 \| T2` | NO | — | needs injections plus `is_` tests at every use; the `is_` is exactly what D6a lets us avoid elsewhere |
| `token` | NO | — | no VDM-side structure to translate |
| polymorphic `[@T]` | NO | — | would require translating VDM's type parameters onto Lean's universe-polymorphic binders |
| function types (higher-order values) | NO | — | excludes `lambda` as a value; see expressions |

**On `real` → `Rat`.** Within this subset the only arithmetic operators are `+ - * / div rem mod
abs`, and the rationals are closed under all of them. No reachable value is irrational, so `Rat` is
a *faithful* model of `real` here, not an approximation. This argument holds as long as the
`MATH` library stays out of scope; if it is introduced, `real` must become Mathlib's `Real` and this line must change. Future work. Note that closure under the operators is not the same as agreement on them: `div`, `rem` and `mod` are the VDM operators, not Lean's (F16).

## Definitions

| VDM-SL | in | note |
|---|:--:|---|
| modules, `imports` / `exports` | YES | flattened; module structure is not modelled in Lean |
| `values` | YES | |
| explicit functions with `pre` / `post` | YES | `pre_f`, `post_f` as separate `Prop`s (D6b) |
| recursive functions with `measure` | YES | `termination_by`; `FUNC_RECURSIVE` absorbed |
| implicit functions (`post` only) | NO | no body to translate; would need a choice principle |
| state, operations, statements | NO | the scope decision of the project |
| classes, inheritance, concurrency (VDM++/RT) | NO | out of the dialect |
| standard libraries (`MATH`, `IO`, `VDMUtil`) | NO | each would need a hand-written Lean counterpart |

## Expressions

| VDM-SL | in | note |
|---|:--:|---|
| arithmetic `+ - * / div rem mod abs` | YES | explicit coercions at every widening site (F10); `div`, `rem` and `mod` are **not** Lean's `/` and `%` — see below (F16) |
| relational and equality | YES | |
| `and`, `or`, `not`, `=>`, `<=>` | YES | translated with dependent binders where they guard a partial operation (D6a) |
| `if ... then ... else`, `elseif` | YES | always emitted as dependent `if h :` (D6a) |
| `let` | YES | |
| `let be st` | NO | nondeterministic in VDM; see below |
| `cases` | YES | `match`; `CASES_EXHAUSTIVE` absorbed for quote unions |
| `forall`, `exists`, `exists1` | YES | |
| comprehensions with a **set bind** (`x in set S`) | YES | `Finset.filter` / `Finset.image`; finiteness is free |
| comprehensions with a **type bind** (`x : nat`) | NO | see below |
| set operators `union inter \ subset in set card dunion` | YES | only `dunion` gets a wrapper; the rest are emitted as Lean notation (D11) |
| `dinter` | NO | the intersection of an empty family is not a `Finset`, so it needs a non-emptiness proof argument in the style of `hd`; absent from the corpus. Candidate extension, Q5 |
| sequence operators `hd tl len elems inds ^` and indexing | YES | `hd` and indexing via dependent access; indexing is one-based, and `Vdm.index` is the single place in the project where the base is converted |
| map operators `dom rng` and application | YES | |
| map operators `munion ++ <: :> inverse comp **` | **deferred** | need map equality, which `VMap` does not yet support (Q4) |
| `mk_T`, field access | YES | |
| `lambda` | NO | follows from excluding function values |
| `is_` as an expression | NO | see below |

**On `div`, `rem` and `mod`.** None of the three is Lean's operator. Lean's `Int` division floors, so `-14 / 3 = -5`, where VDM truncates towards zero and `-14 div 3 = -4`; Lean's `%` is the Euclidean modulus, always in `[0, |y|)`, so it agrees with VDM's `mod` only for a positive divisor and with VDM's `rem` only for a positive dividend. The translator emits `Vdm.div`, `Vdm.rem` and `Vdm.mod`, which are `Int.tdiv`, `Int.tmod` and `Int.fmod`.

This is the one place in the subset where **no proof obligation protects the translation**. `div`is total on the integers, so VDMJ generates nothing about it, and a translator that emitted `/` would produce Lean that compiles, discharges every obligation, and computes the wrong number. Obligations guard partiality, not semantic fidelity (F16). The conformance `#guard`s in the preludeare the only check there is, which is why they are part of the deliverable rather than decoration.

**On type-bind comprehensions.** `{ x | x : nat & x < n and x mod 2 = 0 }` generates

```
(forall n:nat & exists finmap1:map nat to (nat) & forall x:nat &
  ((x < n) and ((x mod 2) = 0)) => exists findex2 in set dom finmap1 & finmap1(findex2) = x)
```

VDMJ expresses finiteness as the existence of an enumerating finite map. The deeper problem is that the binder ranges over an infinite type, so there is no finite carrier to filter, and a
faithful translation would have to infer the bound from the predicate. Set-bind comprehensions have no problem. Excluded, with this obligation reported as the justification.

**On `is_`.** Excluded as an expression form, for two different reasons depending on where it
appears.

In `TOTAL_FUNCTION` obligations (`is_(inv_T(x), bool)`) it asks whether an invariant or
precondition is *defined everywhere*. Every Lean function is total by construction, so the
statement becomes `True` and nothing is verified: **inexpressible**.

In `SUB_TYPE` obligations generated from optional and union types (`is_nat(if m = nil then 0 else m)`) it has real content: the result is a `nat` and not `nil`. Translating `[T]` to `Option T` and accessing it through a dependent `if h :` makes the Lean definition total and the
property a consequence of the definition: **absorbed**.

No case requires `is_` as a translatable expression.

---

## The support library

`Vdm.Prelude` is the vocabulary the translator emits calls into. It is deliberately small: an operator earns an entry **only** if its semantics differ from Lean's, or if Lean has no standard notation for it (D11).

| wrapped | why |
|---|---|
| `div`, `rem`, `mod` | different results from Lean's `/` and `%` (F16) |
| `hd`, `index` | carry the obligation as a proof argument (D6a) |
| `inds` | one-based where Lean is zero-based |
| `len`, `elems`, `tl`, `dunion`, `inv_nat1`, `inv_seq1` | Lean has no notation for them; emitted as `abbrev`, so `simp` and unification still see through them |
| `VMap`, `VMap.rng` | VDM maps have no Lean counterpart (D7) |

Everything else is emitted as ordinary Lean: `union`, `inter`, `\`, `subset`, `in set`, `<>`, `^` and `abs` become `∪`, `∩`, `\`, `⊆`, `∈`, `≠`, `++` and `|·|`, and `card`, set comprehension and the arithmetic become `Finset.card`, `Finset.filter` / `Finset.image` and Lean's own operators. Wrapping these would cost readability and buy nothing.

**How generated proofs unfold what the generator writes.** Every definition the translator emits is tagged `@[vdm]`, and every generated proof uses `simp only [vdm]` with no per-obligation lemma list (D14, D15). Two rules constrain this, and both have to be implemented rather than remembered:

- recursive definitions, and definitions with a dependent `if`, are **not** tagged: the first makes
  `simp` non-terminating, the second makes it unpredictable (D16). Both conditions are decidable from the tree the generator already has.
- a support lemma added to the prelude carries `@[simp, vdm]`, never `@[simp]` alone. `simp only` ignores the default simp set, so a lemma tagged `@[simp]` is invisible to every generated proof (F18).

Measured on the corpus: 19 definitions tagged, 3 excluded, and all six proofs that previously carried explicit lemma lists still close under the uniform tactic. Removing a single tag makes the corresponding proof fail, so the set is demonstrably what closes them.

---

## Obligation kinds

Measured on `Bank.vdmsl` (20 obligations), which covers **9 of the 47 `POType` kinds**. This answers Q2 for the functional core.

| `POType` | bucket | note |
|---|---|---|
| `NON_ZERO` | proved | `omega`, from the precondition |
| `INV_SATISFIABILITY` | proved | needs a witness — the modeller's job, not a tactic's |
| `SUB_TYPE` | proved | the kind with real content; caught a genuine specification bug |
| `FUNC_POST_CONDITION` | proved | `RESULT` substituted by the function body |
| `MAP_APPLY` | proved | tautology when the precondition states domain membership |
| `NON_EMPTY_SEQ` | absorbed | proof argument to `List.head` (D6a) |
| `FUNC_RECURSIVE` | absorbed | becomes the `decreasing_by` goal — absorbed is not free, the proof is still written |
| `CASES_EXHAUSTIVE` | absorbed | `match` exhaustiveness on an `inductive`, for quote unions |
| `TOTAL_FUNCTION` | **inexpressible** | 7 of 20 — 35%. Reported, never emitted. |
| `FINITE_SET` | out of scope | follows from excluding type-bind comprehensions |
| `LET_BE_EXISTS` | out of scope | follows from excluding `let be st` |
| `OP_*`, `STATE_*`, `LOOP_*`, `STMT_*` | out of scope | follows from excluding state and operations |

**`let be st`, and why it is excluded.** `let id in set S be st P(id) in id` denotes *any* element of `S` satisfying `P`, and a specification is not supposed to depend on which. Lean has no such expression: a translation must pick one, so the translated function is more deterministic than the original, a silent refinement of the specification's meaning rather than a translation of it. Independently, under D6b the translated function cannot see its own precondition, so it would also need a junk value for the empty case.

**An obligation the translator will never see.** `NameLength: Account -> nat1` with body `len a.fullName` generates **no obligation**: `fullName` is `seq1 of char`, so VDMJ knows statically
that its length is a `nat1`. In Lean `List.length` returns a bare `Nat` and the fact is gone, so `0 < NameLength a` has to be re-derived from `inv_Account`. This is the opposite of the *absorbed* column: there Lean does work VDM asked for, here Lean demands work VDM had already done in its type system, and the translator has to expect it.

**A warning to specify.** Of the 20 obligations, 7 are `TOTAL_FUNCTION` and inexpressible, and 3 of the 8 proved ones are tautologies where the precondition literally states what the obligation requires — and those three, together with the `NON_ZERO` obligation, close by definitional unfolding alone, with no tactic support and without consulting the simp set at all (F19). That leaves **five obligations with real content**: a satisfiability witness, a non-zero divisor, two subtype obligations and a postcondition. Four of the five closed with a single tactic; the fifth was false, which is how a specification bug was found. A possible automation percentage should be reported with this breakdown.
