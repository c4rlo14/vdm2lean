# The supported subset of VDM-SL

**Frozen 10 September 2026.** Changes to this document after this date are scope changes and must
be recorded in `notes.md` with a reason.

This is the seed of chapter 4 of the report. It is written as "what we support, what we do not, and
why", because the *why* is the part that has to be defended.

## How the boundary is drawn

The subset is defined on **two levels**, not one.

The first is the obvious one: which VDM-SL constructs may appear in an input specification. The
second is which **proof obligation kinds** the translator commits to producing a Lean statement for.
They do not coincide: a construct that is in scope can generate an obligation whose *body* contains
a construct that is out of scope (F4), and an obligation kind can be in scope as a statement while
being impossible to state faithfully in a total logic (F12).

Every obligation the translator meets falls into one of four buckets:

| bucket | meaning |
|---|---|
| **proved** | emitted as a Lean `theorem`, discharged by tactic or by hand |
| **absorbed** | Lean's own checker demands the same property; no separate theorem is emitted |
| **inexpressible** | the question cannot be asked in a total logic; reported, not emitted |
| **out of scope** | arises only from constructs excluded below |

The translator must **report** every obligation it does not emit, with its bucket. Silently
dropping an obligation would make the output dishonest.

---

## Types

| VDM-SL | in | Lean | note |
|---|:--:|---|---|
| `bool` | ✔ | `Prop` | D8 — not `Bool`; loses executability, keeps quantifiers |
| `nat`, `nat1` | ✔ | `Nat` | `nat1` as `Nat` plus `0 < n` in `inv_T`, never a `Subtype` |
| `int` | ✔ | `Int` | |
| `rat`, `real` | ✔ | `Rat` | see below |
| `char` | ✔ | `Char` | |
| `seq of char` | ✔ | `List Char` | not `String`, so the sequence operators stay uniform |
| product `T1 * T2` | ✔ | `T1 × T2` | |
| record `::` | ✔ | `structure` | plus `inv_T` (F7) |
| named type `T = U inv …` | ✔ | `abbrev` + `inv_T` | `abbrev`, never `def` (F9) |
| `set of T` | ✔ | `Finset T` | requires `DecidableEq T`; propagates to every element type |
| `seq of T`, `seq1 of T` | ✔ | `List T` | `seq1` as a non-emptiness clause in `inv_T` |
| `map K to V` | ✔ | `VMap K V` | D7 |
| optional `[T]` | ✔ | `Option T` | access via dependent `if h :` (D6a) |
| quote types, unions of quotes | ✔ | `inductive` | exhaustiveness absorbed by `match` |
| general union `T1 \| T2` | ✘ | — | needs injections plus `is_` tests at every use; the `is_` machinery is exactly what D6a lets us avoid elsewhere |
| `token` | ✘ | — | no VDM-side structure to translate |
| polymorphic `[@T]` | ✘ | — | would require translating VDM's type parameters onto Lean's universe-polymorphic binders |
| function types (higher-order values) | ✘ | — | excludes `lambda` as a value; see expressions |

**On `real` → `Rat`.** Within this subset the only arithmetic operators are `+ - * / div rem mod
abs`, and the rationals are closed under all of them. No reachable value is irrational, so `Rat` is
a *faithful* model of `real` here, not an approximation. This argument holds exactly as long as the
`MATH` library stays out of scope; if it is ever admitted, `real` must become Mathlib's `Real` and
this line must change. Recorded as future work.

## Definitions

| VDM-SL | in | note |
|---|:--:|---|
| modules, `imports` / `exports` | ✔ | flattened; module structure is not modelled in Lean |
| `values` | ✔ | |
| explicit functions with `pre` / `post` | ✔ | `pre_f`, `post_f` as separate `Prop`s (D6b) |
| recursive functions with `measure` | ✔ | `termination_by`; `FUNC_RECURSIVE` absorbed |
| mutual recursion | ✔ | `mutual … end`; requires the dependency sort |
| implicit functions (`post` only) | ✘ | no body to translate; would need a choice principle |
| state, operations, statements | ✘ | the scope decision of the project; see the roadmap |
| classes, inheritance, concurrency (VDM++/RT) | ✘ | out of the dialect |
| standard libraries (`MATH`, `IO`, `VDMUtil`) | ✘ | each would need a hand-written Lean counterpart |

## Expressions

| VDM-SL | in | note |
|---|:--:|---|
| arithmetic `+ - * / div rem mod abs` | ✔ | explicit coercions at every widening site (F10) |
| relational and equality | ✔ | |
| `and`, `or`, `not`, `=>`, `<=>` | ✔ | translated with dependent binders where they guard a partial operation (D6a) |
| `if … then … else`, `elseif` | ✔ | always emitted as dependent `if h :` (D6a) |
| `let` | ✔ | |
| `let be st` | ✘ | nondeterministic in VDM; see below |
| `cases` | ✔ | `match`; `CASES_EXHAUSTIVE` absorbed for quote unions |
| `forall`, `exists`, `exists1` | ✔ | |
| comprehensions with a **set bind** (`x in set S`) | ✔ | `Finset.filter` / `Finset.image`; finiteness is free |
| comprehensions with a **type bind** (`x : nat`) | ✘ | see below |
| set operators `union inter \ subset in set card dunion` | ✔ | |
| sequence operators `hd tl len elems inds ^` and indexing | ✔ | `hd` and indexing via dependent access |
| map operators `dom rng` and application | ✔ | |
| map operators `munion ++ <: :> inverse comp **` | **deferred** | need map equality, which `VMap` does not yet support (Q4). Decide at Phase 3. |
| `mk_T`, field access | ✔ | |
| `lambda` | ✘ | follows from excluding function values |
| `is_` as an expression | ✘ | see below |

**On type-bind comprehensions.** `{ x | x : nat & x < n and x mod 2 = 0 }` generates

```
(forall n:nat & exists finmap1:map nat to (nat) & forall x:nat &
  ((x < n) and ((x mod 2) = 0)) => exists findex2 in set dom finmap1 & finmap1(findex2) = x)
```

VDMJ expresses finiteness as the existence of an enumerating finite map. The deeper problem is
upstream: the binder ranges over an infinite type, so there is no finite carrier to filter, and a
faithful translation would have to infer the bound from the predicate. Set-bind comprehensions have
neither problem. Excluded, with this obligation quoted in the report as the justification.

**On `is_`.** Excluded as an expression form, for two different reasons depending on where it
appears — which is worth stating precisely, because the two are not the same argument.

In `TOTAL_FUNCTION` obligations (`is_(inv_T(x), bool)`) it asks whether an invariant or
precondition is *defined everywhere*. Every Lean function is total by construction, so the
statement degenerates to `True` and nothing is verified: **inexpressible**.

In `SUB_TYPE` obligations arising from optional and union types (`is_nat(if m = nil then 0 else
m)`) it has real content — the result really is a `nat` and not `nil`. Translating `[T]` to
`Option T` and accessing it through a dependent `if h :` makes the Lean definition total and the
property a consequence of the definition: **absorbed**.

Neither case requires `is_` as a translatable expression.

---

## Obligation kinds

Measured on `Bank.vdmsl` (20 obligations), which covers **9 of the 47 `POType` kinds**. This
answers Q2 for the functional core, and is the number that sizes Phase 3.

| `POType` | bucket | note |
|---|---|---|
| `NON_ZERO` | proved | `omega`, from the precondition |
| `INV_SATISFIABILITY` | proved | needs a witness — the modeller's job, not a tactic's |
| `SUB_TYPE` | proved | the kind with real content; caught a genuine specification bug |
| `FUNC_POST_CONDITION` | proved | `RESULT` substituted by the function body |
| `MAP_APPLY` | proved | tautological when the precondition states domain membership |
| `NON_EMPTY_SEQ` | absorbed | proof argument to `List.head` (D6a) |
| `FUNC_RECURSIVE` | absorbed | becomes the `decreasing_by` goal — absorbed is not free, the proof is still written |
| `CASES_EXHAUSTIVE` | absorbed | `match` exhaustiveness on an `inductive`, for quote unions |
| `TOTAL_FUNCTION` | **inexpressible** | 7 of 20 — 35%. Reported, never emitted. |
| `FINITE_SET` | out of scope | follows from excluding type-bind comprehensions |
| `LET_BE_EXISTS` | out of scope | follows from excluding `let be st` |
| `OP_*`, `STATE_*`, `LOOP_*`, `STMT_*` | out of scope | follows from excluding state and operations |

**`let be st`, and why it is excluded.** `let id in set S be st P(id) in id` denotes *any* element
of `S` satisfying `P`, and a specification is not supposed to depend on which. Lean has no such
expression: a translation must pick one, so the translated function is strictly more deterministic
than the original — a silent refinement of the specification's meaning rather than a translation of
it. Independently, under D6b the translated function cannot see its own precondition, so it would
also need a junk value for the empty case. Two problems from one construct, and neither has a
satisfying answer within this encoding.

**An obligation the translator will never see.** `NameLength: Account -> nat1` with body `len
a.fullName` generates **no obligation**: `fullName` is `seq1 of char`, so VDMJ settles statically
that its length is a `nat1`. In Lean `List.length` returns a bare `Nat` and the fact is gone, so
`0 < NameLength a` has to be re-derived from `inv_Account`. This is the converse of the *absorbed*
column — there Lean does work VDM asked for, here Lean demands work VDM had already settled in its
type system — and the translator has to expect it.

**The warning that must accompany any headline number.** Of the 20 obligations, 7 are
`TOTAL_FUNCTION` and inexpressible, and 3 of the 8 proved ones are tautologies where the
precondition literally states what the obligation requires. That leaves **five obligations with
real content** — a satisfiability witness, a non-zero divisor, two subtype obligations and a
postcondition. Four of the five closed with a single tactic; the fifth was false, which is how a
specification bug was found. Any automation percentage reported without this breakdown would be
meaningless.
