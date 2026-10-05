# vdm2lean — working notes

Running record of what I learned, what I decided, and what is still open.
The report is written from this file, so entries record *facts with evidence*, not activity.

**Conventions.** A **Finding** is something true about VDM, VDMJ or Lean, with a pointer to the
evidence (class, file, or captured output). A **Decision** records what was chosen *and what was
rejected*, because the rejected alternative is what the report has to justify. An **Open question**
carries a deadline.

---

## Phase 0 — Closing the toolchain loop

**24–28 August 2026.** Goal: a plugin of my own, built into a jar, loaded by VDMJ, that dumps the
proof obligations of a specification to a file. No translation of any kind.

Reached 28 August

### Findings

**F1 — Proof obligations are type-checked expression trees, not strings.**
`com.fujitsu.vdmj.pog.ProofObligation` exposes `getCheckedExpression()`, returning a `TCExpression`:
the obligation as a resolved, type-checked AST. `getSource()` returns the human-readable text, but
that is a rendering, not the data.

For VDM-SL the expression is already populated by the time the obligation list reaches a plugin:
`POModule.getProofObligations()` calls `ProofObligationList.typeCheck(MultiModuleEnvironment)`,
which type-checks each obligation and calls `setCheckedExpression()`. It is `null` in two cases
only: `isCheckable == false`, or the obligation itself failed to type-check
(`markUnchecked(PO_HAS_ERRORS)`).

*Why it matters:* the translator walks trees, not text. Types, resolved names and scope come for
free, and no VDM parser has to be reimplemented on the Lean side. This is the fact the whole
architecture rests on. QuickCheck uses the same API, so it is exercised in production.

**F2 — VDMJ quantifies total-function obligations over the *maximal* type.**
The obligation generated for the invariant of `Small = nat inv s == s < 100` is:

```
(forall s:Small! & is_(inv_Small(s), bool))
```

The `!` suffix marks a *maximal* type: the named type **without** its invariant applied
(`TCNamedType.toString()`, field `maximal`; also `TCExplicitTypeVisitor.isMaximal()`). It has to be
this way: an obligation stating "the invariant is total" cannot assume the invariant without
becoming circular.

*Why it matters:* this is direct evidence, from the obligation generator itself, against modelling
VDM invariant types as Lean `Subtype`s. Under a subtype encoding the domain of this quantifier is
not expressible, the values it must range over are exactly the ones the subtype excludes. Encoding
`Small` as a plain `def Small := Nat` plus a separate `inv_Small : Small -> Prop` makes the
obligation write itself. Decision D5 below; this argument goes into the design chapter.

**F3 — A ten-line specification produces four obligations, not two.**
Prediction before running: two obligations — `NON_ZERO` for `a / b` and `SUB_TYPE` for
`mk(n) == n`. Actual: four. The invariant on `Small` alone generates two more, `TOTAL_FUNCTION`
and `INV_SATISFIABILITY`, neither of which corresponds to anything I wrote explicitly.

*Why it matters:* obligation count cannot be estimated by counting constructs in the specification.
Every construct in scope drags in obligations I did not ask for, and each of those is a separate
translation target. Record this when estimating Phase 3 and Phase 5 effort. Raw output in
Appendix B.

**F4 — An obligation generated from an in-scope construct can contain an out-of-scope construct.**
The `TOTAL_FUNCTION` obligation in F2 uses `is_`, a type judgement. Named type definitions with
invariants are *in* the planned subset; `is_` is explicitly *out* of it.

*Why it matters:* the supported-subset boundary cannot be drawn on VDM-SL surface syntax alone. It
has to be drawn on the obligation language too, and the two do not coincide. Open question Q1.

**F5 — vdm-vscode discovers plugins only through `META-INF/plugin.json`.**
`VDMJExtensionsHandler` opens every candidate jar and calls
`filterExtensionSources(sources, "META-INF/plugin.json")`; a jar without that entry is dropped
silently and never appears in *Manage VDMJ Plugins*. `ManagePluginsHandler.getAllPluginInfo` then
applies a second filter, `pluginInfo.dialects.includes(dialect) && pluginInfo.precision ===
precision`, so a wrong `dialects` or `precision` value also makes the plugin vanish without a
message. `examples/v2c` in the VDMJ tree has no `plugin.json` and therefore cannot be discovered
this way.

Two further mechanics worth recording. `resolveJarPathsFromSettings` caches resolved jar paths in a
static field that is never invalidated, so any change to `extensionSearchPaths` requires a window
reload. And `vdm-vscode.server.classPathAdditions` is a different mechanism entirely: it extends
the server classpath but does not feed the plugin UI, though a jar placed there still gets loaded,
because the LSP server reads `lspx.plugins` resources from the whole classpath.

**F6 — The reference implementation is `examples/v2c` inside VDMJ, not the Overture `vdm2c` repo.**
The `vdm2c` repository is built on the Overture/Eclipse codegen framework and does not use the VDMJ plugin architecture the project targets.
`examples/v2c` is a VDM -> C translator implemented as both a VDMJ plugin and an LSP plugin, and it
demonstrates the `ClassMapper`: a declarative mappings file (`tc-tr.mappings`) that converts the
type-checked `TC*` tree into a parallel tree of target-language nodes.

The LSP Plugin Writer's Guide (`lsp/documentation/PluginWritersGuide.pdf`)
names three reference plugins: the UML translator, QuickCheck, and **the Isabelle translation**
(i.e. vdm2isa). That is the closest prior art and the work this project has to position against.

### Decisions

**D1 — Build on the VDMJ / LSP plugin architecture.** Rejected: the Overture codegen framework used
by `vdm2c`. The project contract names the VDMJ and vdm-vscode ecosystem, and the Overture stack is
a different, older toolchain.

**D2 — Translate the type-checked tree, not the obligation source text.** Rejected: re-parsing
`getSource()`. Justified by F1.

**D3 — Command-line plugin first, LSP plugin second.** The command-line side can be exercised with
a plain `java -cp` invocation, which separates "my code is wrong" from "the plugin is not being
loaded". The LSP side (`lspx.plugins`, `META-INF/plugin.json`, RPC handler) is deferred.

**D4 — Naming.** Registry name `V2Lean`, console command `lean`. Not `translate`: `examples/v2c`
registers that word, and if both plugins are ever loaded the lower-priority one loses its command
silently.

**D5 — Invariant types become a plain type plus a separate predicate, not a Lean `Subtype`.**
Provisional, to be confirmed by hand translation in Phase 1. Justified by F2.

### Open questions

**Q1 — Is the supported-subset boundary drawn on VDM-SL syntax, or on PO kinds?** F4 shows the two
do not coincide. Either `is_` gets translated, or `TOTAL_FUNCTION` is declared out of scope and the
exclusion is justified in the report. *Decide by week 4 (20 September)* — this changes chapter 4.

**Q2 — Which of the 47 `POType` kinds does the functional-core subset actually generate?** F3 shows
I cannot predict this. Establish it empirically in Phase 1 by running `pog` over the hand-translation
corpus, and use the result to size Phase 3. *By 20 September.*

**Q3 — For Nick Battle**, at the first meeting:
- Is `getCheckedExpression()` stable across PO kinds — are there kinds where it returns something
  surprising, or `null` for reasons other than the two in F1?
- Is `ClassMapper` still the recommended approach, or would he write `examples/v2c` today using the
  visitor infrastructure (`TCExpressionVisitor`, `POLeafExpressionVisitor`)?
- Anything from the vdm2isa experience that did not make it into the papers?

### Environment (pinned)

| | |
|---|---|
| VDMJ | 4.8.0-SNAPSHOT (matches the jars bundled in vdm-vscode) |
| JDK | 17 |
| `maven-compiler-plugin` | pinned to 3.13.0 in `pom.xml` |

The compiler plugin has to be pinned explicitly. Without a `<build>` section, Maven 3.8 takes
version 3.1 from its super-POM; that version predates the `release` parameter, so
`maven.compiler.release` is ignored in silence and the build falls back to `source/target = 1.5`,
which modern JDKs refuse. Pinning also protects against the super-POM defaults shifting underneath
the project later.

User plugins register after all built-in ones — the `plugins` console command shows
`V2Lean = plugins.LeanPluginVDMJ, priority 1000` against 100–600 for AST/TC/IN/PO/CT/CMD.

### Log

- **24 Aug** — Read the project contract. Surveyed the VDMJ ecosystem; found `examples/v2c` and the
  LSP Plugin Writer's Guide. Identified vdm2isa as the prior art (F6). Wrote the project roadmap.
- **27 Aug** — First attempt at loading a plugin into vdm-vscode failed silently; traced it to the
  missing `META-INF/plugin.json` (F5).
- **28 Aug** — Scaffolded the `vdm2lean` Maven module. Wrote `LeanPluginVDMJ` and `LeanCommand`.
  Build failed on the compiler plugin default; pinned it. **M0 reached**: `lean` writes the
  obligations of a specification, including each one's checked expression tree, and the output
  cross-checks against VDMJ's own `pog` command.

---

## Appendix A — the test specification

`Test.vdmsl`, chosen to produce more than one obligation kind from as few lines as possible.

```vdmsl
module Test
definitions
types
    Small = nat
    inv s == s < 100;

functions
    ratio: nat * nat -> real
    ratio(a, b) == a / b;

    mk: nat -> Small
    mk(n) == n;
end Test
```

## Appendix B — `lean` output, 28 August 2026

Cross-checked against VDMJ's built-in `pog`: same four obligations, same numbering, same source
locations.

```
Proof obligations: 4

=========================================================
PO #1   TOTAL_FUNCTION   Small
module Test, line 5   checkable=true   status=Unproved
--- source ---
(forall s:Small! &
  is_(inv_Small(s), bool))

--- checked expression ---
TCForAllExpression :: (forall s:Small! & is_(inv_Small(s), bool))

=========================================================
PO #2   INV_SATISFIABILITY   Small
module Test, line 5   checkable=true   status=Unproved
--- source ---
exists s : nat & (s < 100)

--- checked expression ---
TCExistsExpression :: (exists [s:nat] & (s < 100))

=========================================================
PO #3   NON_ZERO   ratio
module Test, line 9   checkable=true   status=Unproved
--- source ---
(forall a:nat, b:nat &
  b <> 0)

--- checked expression ---
TCForAllExpression :: (forall a:nat, b:nat & (b <> 0))

=========================================================
PO #4   SUB_TYPE   mk
module Test, line 11   checkable=true   status=Unproved
--- source ---
(forall n:nat &
  inv_Small(n))

--- checked expression ---
TCForAllExpression :: (forall n:nat & inv_Small(n))
```

All four obligations carry a non-null checked expression, and all four are `TCForAllExpression` or
`TCExistsExpression` at the root — the first hint that the top level of a translated obligation is
almost always a quantifier over the free variables of the definition it came from.

---

## Phase 1 — Hand translation

**1–10 September 2026.** Goal: translate a VDM-SL specification and all of its proof obligations
into Lean 4 **by hand**, to settle the encoding decisions before writing any code generator.

Corpus: `corpus/Bank.vdmsl` (95 lines) and `lean/Corpus/Bank.lean`, from a single coherent domain rather than
several disjoint items. The first version covered five characteristics — record with invariant,
precondition with a division, set and sequence operations, map lookup, recursion with a measure —
and generated 14 obligations over 7 kinds. A review on 10 September showed it exercised **none** of
the postconditions, `cases`, comprehensions, quote or optional types,
so it was extended before the subset was frozen. It now generates **20 obligations over 9
`POType` kinds**.

Milestone M1 reached 10 September.

### Results

The first real data of the project. Every obligation, and what became of it:

| PO | kind | outcome | how |
|---|---|---|---|
| 1 | `TOTAL_FUNCTION` (`inv_Account`) | **inexpressible** | see F12 |
| 2 | `INV_SATISFIABILITY` | proved | witness + `simp [vdm]` |
| 3 | `TOTAL_FUNCTION` (`pre_Instalment`) | **inexpressible** | |
| 4 | `NON_ZERO` | proved | `intro` / `obtain` / `omega` |
| 5 | `TOTAL_FUNCTION` (`pre_BalanceOf`) | **inexpressible** | |
| 6 | `MAP_APPLY` (BalanceOf) | proved — tautology | `exact h` |
| 7 | `TOTAL_FUNCTION` (`pre_Debit`) | **inexpressible** | |
| 8 | `SUB_TYPE` (Debit) | **refuted**, then proved | see below |
| 9 | `TOTAL_FUNCTION` (`pre_Deposit`) | **inexpressible** | |
| 10 | `FUNC_POST_CONDITION` (Deposit) | proved | `simp only [vdm]` + `linarith` |
| 11 | `TOTAL_FUNCTION` (`post_Deposit`) | **inexpressible** | |
| 12 | `SUB_TYPE` (Deposit) | proved | `simp only [vdm]` + `linarith` |
| 13 | `TOTAL_FUNCTION` (`measure_TotalBalance`) | **inexpressible** | |
| 14 | `NON_EMPTY_SEQ` | absorbed | dependent `if h :`, proof argument to `List.head` |
| 15 | `FUNC_RECURSIVE` | absorbed | `termination_by` + `decreasing_by` |
| 16 | `NON_EMPTY_SEQ` | absorbed | as PO 14 |
| 17 | `MAP_APPLY` (Overdrawn) | proved — tautology | `exact h` |
| 18 | `MAP_APPLY` (ValidCard) | proved — tautology | `exact h` |
| 19 | `CASES_EXHAUSTIVE` (Fee) | absorbed | `match` exhaustiveness on an `inductive` |
| 20 | `SUB_TYPE` (LimitOf, from `[real]`) | absorbed | `Option` + dependent `if h :` |

**8 proved, 5 absorbed, 7 inexpressible.** Three things have to be said next to those numbers
before any of them becomes a percentage:

- **All seven inexpressible obligations are `TOTAL_FUNCTION`** — 35% of the corpus. Any headline
  automation figure has to state what happened to them (F12).
- **Three of the eight proved obligations are tautologies** (POs 6, 17, 18): the precondition
  literally states what the obligation requires, so `exact h` closes them. Isolate them in the
  Phase 5 statistics or they will inflate the automation rate without Lean doing anything.
- That leaves **five obligations with real content**: the satisfiability witness, the non-zero
  divisor, both subtype obligations, and the postcondition. Four of the five closed with one
  tactic (`omega`, `simp`, `linarith`); the fifth was false.

PO 8 is the obligation that earns the project its keep. On the first version of the specification
it was **false**: `Debit` promised an `Account` while its precondition only required `amount > 0`,
so a balance of -1000 minus 1 breaks the invariant. The obligation caught a genuine specification
bug. Both versions are kept — `pre_Debit_v1`/`Debit_v1` with a machine-checked refutation, and the
corrected version with a proof. That refutation is the fixed reference point for Phase 5: the one
failure known not to be a translation error.

PO 12 is its mirror image: the same `SUB_TYPE` shape on `Deposit`, and **true**, because a deposit
cannot push a balance below the floor. The pair is worth quoting in the report — it shows the
obligation discriminating rather than performing a ritual.

### Findings

**F7 — `inv_T` must include the invariants induced by the field types, not just the declared `inv`
clause.** `Account.fullName` is `seq1 of char`, so a valid VDM `Account` has a non-empty name. A
Lean `structure` with `fullName : List Char` admits the empty list, and the first witness for PO 2
was `⟨[], 0, ∅⟩` — an account VDMJ would reject. In VDM the binder `a : Account` carries the field
constraints; in Lean it does not.

*Why it matters:* on an `∃` this makes the translated obligation weaker; on a `∀` it makes it
stronger; either way it is not the same statement. On PO 8 it would have hidden a real violation.
The generator must emit `inv_T` = (declared clause) ∧ (field-type invariants), for every type,
including record types with no `inv` clause of their own (e.g `inv_Card` exists even though `Card`
declares no invariant).

**F8 — The binder rule, and what the `!` is for.** A VDM binder `x : T` in an obligation translates
to a Lean binder over the carrier **plus a hypothesis `inv_T x`**. A binder `x : T!`, the maximal
type, translates to the carrier binder **without** the hypothesis.

*Why it matters:* one uniform rule, and VDMJ's own `!` annotation is the flag that selects between
its two cases. This closes the loop with F2 and settles D5: under a `Subtype` encoding, `T` and
`T!` are not two views of one carrier but two unrelated types, and the distinction the `!` marks
becomes inexpressible.

**F9 — VDM type synonyms must be emitted as `abbrev`, not `def`.** `def CardNumber := List Char`
creates a name that typeclass resolution will not unfold, so `DecidableEq CardNumber` fails to
synthesise even though `List Char` has the instance. `abbrev` marks the definition reducible and
the instances flow through. Discovered by an instance-resolution failure, not by reasoning.

**F10 — Numeric widening is implicit in VDM and explicit in Lean.** VDM has `nat ⊂ int ⊂ rat ⊂
real` and widens silently; `amount / months` needs no annotation. Lean needs `amount / (months :
Rat)`. Every widening site in a VDM expression is a coercion the generator must insert.

**F11 — A non-dependent `if` loses the guard, and the faithful translation of `hd`/`tl` is then not
definable.** Verified experimentally. Translating

```vdmsl
if accounts = [] then 0 else (hd accounts).balance + TotalBalance(tl accounts)
```

with a plain `if` leaves the termination goal `0 < accounts.length` with **nothing in the context**
and it is false for the empty list, so it can never be discharged. With `if h :`, the dependent
form, the goal comes with `h : ¬accounts = []` and closes by case analysis. The function is not
merely uglier without the dependent form: it is not definable.

*Why it matters:* it generalises well beyond `if`. See D6a.

**F12 — An obligation can disappear for two opposite reasons, and conflating them would invalidate
the evaluation.**

- *Absorbed*: Lean's own checker demands the same property. PO 15 (`FUNC_RECURSIVE`) becomes the
  `decreasing_by` goal; POs 14 and 16 (`NON_EMPTY_SEQ`) become the proof argument to `List.head`.
  The obligation is discharged, just somewhere else. Note that "absorbed" is not free: the
  `decreasing_by` for PO 15 still needed a hand-written case analysis.
- *Inexpressible*: the question cannot be asked. `TOTAL_FUNCTION` obligations ask whether an
  invariant or precondition is *defined everywhere*. Every Lean function is total by construction,
  so the statement degenerates to `True` but nothing has been verified. Where VDM says
  `100 / 0` is undefined, Lean says it is 0 and the concern evaporates along with the question.

*Why it matters:* the Phase 5 table needs three columns: proved / absorbed / inexpressible, not
two. The third column is the Limitations chapter.

**F13 — Totalisation with junk values is sound if and only if the corresponding obligation is
discharged.** `l.get id` outside the domain, `head!` on `[]`, `1/0 = 0`: in each case Lean returns
an arbitrary value where VDM has none. `ValidCard` makes the consequence concrete: with a total
`get`, `c.ownerId in set dom ledger and c.number in set ledger(c.ownerId).cards` is well-formed
even when the first conjunct is false, and could return `true` for a card whose owner does not
exist, if the junk account happened to contain that number. VDM would say "undefined".

The arbitrary value is harmless *because* the obligation rules out ever reaching it. The mirror
image is the limitation: if the obligation is **not** provable, the generated Lean still compiles
and silently computes a wrong answer. Lean does not protect you here; the obligation does.

**F14 — `let be st` is nondeterministic in VDM, and no Lean translation can be.** `let id in set S
be st P(id) in id` denotes *any* element of `S` satisfying `P`; a specification is not supposed to
depend on which. Lean has no such expression: any translation has to pick one — the first of
`Finset.toList`, a `Classical.choose`, anything — so the translated function is strictly *more*
deterministic than the original. It is a refinement, not an equivalent.

**F15 — Some facts are discharged by VDMJ's type checker and never appear as obligations, but still
have to be proved in Lean.** `NameLength: Account -> nat1` with body `len a.fullName` generates
**no obligation at all**: `fullName` is `seq1 of char`, so VDMJ knows statically that its length is
a `nat1`. In Lean `List.length` returns a bare `Nat` and that knowledge is gone; `0 < NameLength a`
has to be re-derived, and the only place it can come from is `inv_Account`.

*Why it matters:* this is the exact converse of the "absorbed" column. There, Lean's checker does
work VDM asked for; here, Lean demands work VDM had already settled in its type system. The
translator must therefore expect obligations that VDMJ never generates, and the only source for
them is `inv_T`. Demonstrated by `nameLength_pos` in the corpus, a theorem with no PO behind it.

### Decisions

**D5 — confirmed.** Invariant types become a plain type plus a separate `Prop` predicate, not a
`Subtype`. Now justified by F8 as well as F2: the `T` / `T!` distinction is inexpressible under a
subtype encoding.

**D6a — Guards internal to an expression become dependent binders.** `if` becomes `if h :`,
and the same applies in principle to `and`, `or`, `=>` and `cases`. Rejected: plain `if`, which is
not merely less elegant but leaves the function undefinable (F11). The generator should emit the
dependent form **unconditionally**: an unused binder costs nothing, and deciding case by case when
it is needed is work with no benefit.

*Connection worth keeping:* VDMJ tracks exactly this information already, in the PO context stack
(`POImpliesContext`, `PONotImpliesContext`). The antecedent it builds for an obligation and the
hypothesis Lean needs in the branch are the same fact.

**D6b — Preconditions stay separate predicates, and the function stays total.** Rejected: making
the precondition a dependent argument, i.e. `BalanceOf (l) (id) (h : id ∈ l.dom)`. That absorbs the
obligation but changes the arity of every translated function and pushes the proof burden from the
single point where the obligation is generated onto every call site. D6b preserves the one-to-one
correspondence between VDM and Lean signatures.

The line between D6a and D6b: **a dependent binder is worth it when the guard is needed to *define*
the function, not when it only *justifies* it.**

**D7 — Maps are a structure bundling a `Finset` domain and a total accessor.**

```lean
structure VMap (K V : Type) [DecidableEq K] where
  dom : Finset K
  get : K → V
```

Rejected: `K → Option V` (loses finiteness, so `FINITE_MAP` obligations become inexpressible);
`Finmap` (evaluated, see Q4); a dependent accessor `get : (k : K) → k ∈ dom → V`.

The dependent accessor was measured, not guessed. On `Overdrawn` it absorbs PO 13 but forces
`Finset.attach` and a `Subtype.val` image, turning a line that mirrors the VDM comprehension into
one that mirrors nothing, and the obligation it absorbs costs `exact h`. Readability of the
generated Lean is an evaluation criterion; trading it away for a tautology is a bad deal.

**D8 — VDM `bool`-valued functions translate to `Prop`, not `Bool`.** Rejected: `Bool`, which
requires decidability and will fail the moment a boolean expression quantifies over an infinite
type. `Prop` also keeps `inv_T`, `pre_f` and ordinary boolean functions in one category, and
matches the obligations, which are `Prop`. Price: the translated specification cannot be executed.
Acceptable for a project aimed at proof rather than animation, but state the trade-off.

**D9 — Emitted proofs should avoid Mathlib lemma names where a name-free tactic exists.** The
`decreasing_by` for PO 11 closes with `cases` plus `simp`, which depends on no lemma name, rather
than with `List.length_pos_of_ne_nil`, whose name has changed more than once across Mathlib
versions. Generated proofs that name lemmas age with the library.

**D10 — `let be st` is excluded from the subset.** Rejected: translating it with an arbitrary
choice function. Two independent reasons, both from F14. The construct is nondeterministic and
Lean's would not be, so the translation would be a silent refinement of the specification's
meaning. And under D6b the translated function cannot see its precondition, so it would need a junk
value for the empty case — acceptable under F13 only because an obligation excludes it, but here
the junk would also be the *only* thing distinguishing two runs of a nondeterministic construct.
`LET_BE_EXISTS` therefore leaves the corpus as out-of-scope rather than as a bucket entry.

### Open questions

**Q1 — resolved, and the first answer was wrong.** The boundary is drawn on **both** the
specification syntax and the obligation language, reconciled by the three-bucket classification of
F12. `is_` still does not need translating — but not for the reason first recorded here.

The original answer said `is_` appears only in `TOTAL_FUNCTION` obligations. The extended corpus
disproved it: `LimitOf: Overdraft -> real` with body `if o = nil then 0 else o` generates
`(forall o:Overdraft & is_real((if (o = nil) then 0 else o)))`, a `SUB_TYPE` obligation in which
`is_` has real content — it asserts the result really is a `real` and not `nil`.

The conclusion survives for two distinct reasons, and the report has to give both. In
`TOTAL_FUNCTION` obligations `is_` asks whether a function is defined everywhere, which a total
logic cannot ask: **inexpressible**. In `SUB_TYPE` obligations from optional and union types it
asks a real question, and translating `[T]` to `Option T` with a dependent `if h :` makes the
answer a consequence of the definition: **absorbed**. Neither case needs `is_` as a translatable
expression form.

**Q2 — answered for the frozen subset.** The corpus generates **9 of the 47 kinds** across 20
obligations: `TOTAL_FUNCTION`, `INV_SATISFIABILITY`, `NON_ZERO`, `MAP_APPLY`, `SUB_TYPE`,
`FUNC_POST_CONDITION`, `NON_EMPTY_SEQ`, `FUNC_RECURSIVE`, `CASES_EXHAUSTIVE`. `FINITE_SET` does not
appear, which confirms the set-bind-only decision; `LET_BE_EXISTS` left with D10. Re-measure on the
wider Phase 5 corpus, but this is the number that sizes Phase 3.

**Q3 — Was `Finmap` evaluated, and what was the outcome?** Record the result of the timeboxed spike
in this entry, positive or negative, before it is forgotten. A negative result stated in one line
is worth as much in the report as the decision itself.

**Q4 — `VMap` with a total accessor is too fine an encoding.** Two maps agreeing on their domain
but differing outside it are distinct Lean values, while in VDM they are the same map. Nothing in
the current corpus reasons about map equality, so it does not bite yet. It will as soon as map
override and union enter the subset. *Decide by Phase 3.*

### Log

- **1 Sep** — Wrote `Bank.vdmsl`.
- **2 Sep** — Lean project set up. First attempt used `lake new Bank` without Mathlib, which cost
  an hour: `Finset` and `norm_num` are both Mathlib. F9, F10 found here. POs 1–4 done.
- **2 Sep** — `TotalBalance` in three strategies. F11, F12, D6a.
- **3 Sep** — `Debit`: PO 8 refuted, specification corrected, re-proved. F7 confirmed on a `∀`.
- **3 Sep** — Maps: `BalanceOf`, `Overdrawn`, `ValidCard`. D6b, D7, D8. F13.
- **10 Sep** — Reviewed the corpus against the subset it claims to cover and found it exercised
  none of postconditions, `cases`, quote or optional types. Extended `Bank.vdmsl` with
  `Deposit`, `Fee`, `LimitOf`, `NameLength`; 14 obligations became 20 and 7 kinds became 9. F14,
  F15, D10. Q1's answer corrected, Q2 answered. Subset frozen in `SUBSET.md`; design note written
  for the supervisor and Nick Battle.

## Appendix C — `Bank.vdmsl` obligations

Generated with the plugin and cross-checked against VDMJ's built-in `pog`. Full text in
`corpus/Bank-pog.txt`; the corpus itself is `lean/Corpus/Bank.lean`.

---

## Phase 2 — The Lean support library

**11–19 September 2026.** Goal: move the VDM vocabulary out of the hand-translated corpus into a module the generator can emit calls into, and settle how generated proofs will unfold what the generator writes. No code generation yet.

Milestone M2 reached 19 September: `lake build` green with `defaultTargets = ["Vdm", "Corpus"]`, `Corpus/Bank.lean` importing `Vdm.Prelude` and calling into it.

### What the library is

`lean/Vdm/Prelude.lean` holds 15 declarations: 6 `abbrev`, 7 `def`, one `structure` (`VMap`) and
one lemma (`mem_inds`). `lean/Vdm/Attr.lean` is a 12-line leaf module whose only job is `register_simp_attr vdm`; it has to be a separate module, see F18's neighbour below.

The split between `abbrev` and `def` is not stylistic, it is the whole design of the module:

| entries | form | reason |
|---|---|---|
| `inv_nat1`, `inv_seq1` | `abbrev` | a predicate spelled out; no semantics of its own |
| `len`, `elems`, `tl`, `dunion` | `abbrev` | pure renaming of `List.length` / `List.toFinset` / `List.tail` / `Finset.biUnion id` |
| `div`, `rem`, `mod` | `def` | semantics genuinely different from Lean's `/` and `%` (F16) |
| `hd`, `index` | `def` | carry a proof argument the Lean original does not have (D6a) |
| `inds` | `def` | one-based where Lean is zero-based |
| `VMap.rng` | `def` | defined over a structure of our own (D7) |

Everything else (`∪`, `∩`, `\`, `⊆`, `∈`, `≠`, `++`, `|·|`, `Finset.card`, `Finset.filter`, ordinary arithmetic) is emitted as Lean notation with no wrapper at all (D11).

### Results

**The migration cost nothing.** Rewriting the corpus to call into the prelude broke **zero** proofs.
The prediction before starting was one or two, because the `abbrev` entries are reducible and therefore invisible to `simp` and to unification, while the `def` entries are opaque, and of the opaque ones the corpus uses only `hd` and `VMap`. Both turned out to be safe for these reasons: `hd` takes its non-emptiness proof as an explicit argument, so the call site changes name but not shape; and `VMap` was already structurally identical to the local definition it replaced. Centralising the vocabulary is cheaper than it looks.

**The corpus exercises less than a third of the library.** Of the 13 vocabulary entries, the Bank corpus uses **4**: `inv_seq1`, `len`, `tl`, `hd`, and `VMap`. The other **9** (`inv_nat1`, `elems`, `dunion`, `div`, `rem`, `mod`, `inds`, `index`, `VMap.rng`) have no use anywhere in the corpus, so nothing in the project would notice if they were wrong. Their only verification is 6 `#guard`s and 5 `example`s written directly in the prelude. That is a real limitation of the evidence, and it is the direct consequence of F16: obligations guard partiality, not semantic fidelity, so no proof obligation will ever catch a mistranslated operator.

**One uniform tactic works for every proof in the corpus.** 19 definitions tagged `@[vdm]`, 3 excluded by D16, 6 proofs rewritten to drop their per-proof lemma lists in favour of `simp [vdm]` or `simp only [vdm]`: **6 of 6 still close**, and the build time does not change.

The claim being tested was not "the simp set helps" but the stronger and more useful one: *an indiscriminately populated simp set does not damage proofs that do not need it.* When `po8` closes with `simpa [vdm]`, that set also contains `Fee`, `Overdrawn`, `pre_Deposit` and `inv_Card`, none of which have anything to do with `Debit`. This is the property Phase 3 depends on, because the generator will tag everything it emits without knowing which obligation will need what (D15).

**Negative control.** Removing `@[vdm]` from `Debit` alone makes `po8` fail, and restoring it makes it pass. The set is genuinely consulted; the result above is not an artefact of the proofs closing for some unrelated reason.

**Support lemmas demanded by a proof: zero.** Applying the discipline rule honestly, a lemma enters the simp set only when a corpus proof demands one. The set contains no lemmas at all, only definition tags. One lemma was added anyway, `mem_inds`, and it was demanded by the architecture rather than by a proof (F18). The two categories should stay separate in the statistics.

**Four of the eight proved obligations never touch the simp set.** POs 6, 17 and 18 close with `exact h` and PO 4 with `obtain` plus `omega`. None contains a `simp`: Lean unfolds the definitions itself during unification, because the obligation is definitionally its own hypothesis (F19). For those the generator needs no tactic machinery.

**Net size.** The corpus and the prelude together came out **8 lines shorter** after centralising the vocabulary and unifying the tactics. Line counts are weak evidence and should be quoted as such, but the sign is the interesting part: the abstraction did not cost lines.

### Findings

**F16 — VDM's `div`, `rem` and `mod` are none of them Lean's `/` or `%`, and no obligation will ever catch the difference.** Lean's `Int./` floors, so `-14 / 3 = -5`, where VDM truncates towards zero and `-14 div 3 = -4`. Lean's `Int.%` is the Euclidean modulus, always in `[0, |y|)`, so it agrees with VDM's `mod` only when the divisor is positive and with VDM's `rem` only when the dividend is. The three VDM operators map to `Int.tdiv`, `Int.tmod` and `Int.fmod`, verified against the VDM-10 manual's own worked examples by the six `#guard`s in the prelude.

*Why it matters:* this is the first mistranslation found in the project that **generates no proof obligation at all**. `div` is total on the integers, so VDMJ has nothing to say about it, and a generator that emitted `/` would produce Lean that compiles, proves every obligation, and computes the wrong number. Proof obligations guard *partiality*; they do not guard *semantic fidelity*. The two are independent, and only the first is covered by the machinery this project is built on.
Everything in the prelude that is not exercised by the corpus sits in this blind spot, which is why the `#guard`s and `example`s are part of the deliverable.

**F17 — The `abbrev` forced by F9 also happens to reproduce VDM's structural type equivalence.** `AccountId` and `CardNumber` are both `abbrev … := List Char`, so to Lean they are *the same type*: `Card.number` and `Card.ownerId` are interchangeable and a generator that swapped them would not be caught. That looks like a defect of the encoding until one checks VDM-SL, which is **structurally** typed: there too the two names denote one type and the swap is equally legal. The translation is faithful.

*Why it matters:* `abbrev` was forced on us for a purely mechanical reason (F9: typeclass resolution does not unfold a plain `def`, so `DecidableEq CardNumber` fails to synthesise). It turns out to be
the semantically correct choice as well: a `def` would have given opaque, distinct types, i.e. *nominal* equivalence, which is the wrong type system for VDM-SL. A constraint from Lean's elaborator and a fact about VDM's semantics happened to point the same way.

**F18 — `simp only [vdm]` does not see `@[simp]` lemmas, so every prelude lemma needs both tags.** `simp only` never includes the default simp set; it uses exactly what is listed. A lemma tagged only `@[simp]` is therefore invisible to every generated proof, since those will use `simp only [vdm]` (D14, D15). `mem_inds` was written `@[simp]` and had to become `@[simp, vdm]`.

*Why it matters:* nothing in the corpus reveals this, because no obligation in it touches a sequence index. It would have surfaced in Phase 3 as an incomprehensible failure inside a machine-generated proof. It is a structural trap of the architecture rather than a local slip: the generator cannot detect it, and the rule ("a support lemma carries `@[simp, vdm]`, never `@[simp]` alone") has to be written down and followed by hand.

**F19 — Tautological obligations close by definitional unfolding and need no tactic support atall.** POs 6, 17 and 18 are `MAP_APPLY` obligations whose precondition literally states domain membership; `exact h` closes them, because Lean unfolds `pre_BalanceOf` during unification without being asked. PO 4 is the same story with `obtain` and `omega`. None of the four contains a `simp`, and adding 19 entries to the simp set changed nothing about them.

*Why it matters:* it splits the generator's job in two. For obligations that are definitionally their own hypothesis, emitting `exact h` is correct and needs no analysis. The simp set only earns its keep on the remaining ones. It also sharpens the tautology warning already recorded in Phase 1: those three obligations are not merely easy, they are discharged by the type checker doing substitution, which is not "Lean proving something".

### Decisions

**D11 — The prelude wraps an operator only when the operator's semantics differ from Lean's, or when Lean has no standard notation for it.** `abbrev` for anything that is a pure renaming, `def` for
anything with semantics of its own; the table above is the full classification. Rejected: wrapping the whole VDM operator vocabulary uniformly, which would have given `Vdm.union`, `Vdm.card`,
`Vdm.plus` and so on.

The rejected option is the tempting one, because uniformity in the generator is worth something. It loses on two points. Readability of the generated Lean, and `s ∪ t` reads better than `Vdm.union s t` to anyone who knows Lean. And every wrapper is a new opaque constant that `simp` cannot see through unless something unfolds it, so uniform wrapping would have *created* the need for the support lemmas that the honest discipline rule then found to be unnecessary (zero, see Results). The wrappers would have paid for themselves and nothing else.

**D12 — A `Prop`-valued field makes a structure's `DecidableEq` noncomputable.** Under D8, VDM `bool` becomes `Prop`, so a record with a boolean field gets a `DecidableEq` instance that Lean *will* derive but only via Mathlib's classical `«Prop».linearOrder`, i.e. noncomputably. Nothing breaks in proof, but `decide`, `#guard` and `native_decide` stop working on such a type.

*Recorded because the first version of this note said the instance was not derivable at all, which is false.* The real consequence is narrower and worth stating precisely: the corpus's tests use `decide` and `#guard`, so any future type with a `Prop` field loses that form of checking and must fall back on `simp` or `rfl`.

**D13 — Generated Lean uses fully qualified `Vdm.*` names and never `open Vdm`.** Rejected: opening the namespace at the top of each generated file, which would make the output shorter. `Vdm.len`,
`Vdm.tl` and `Vdm.hd` collide by name with `List.length`, `List.tail` and `List.head`, and under an `open` a reader cannot tell from the call site whether the VDM semantics or Lean's are in play, which is exactly the distinction F16 shows to be invisible and dangerous. The qualified name is the only marker that the VDM-specific version is meant.

**D14 — Generated proofs use `simp only`, never a non-terminal `simp`.** A `simp` followed by another tactic is the most fragile construction available: if a later Mathlib version teaches `simp` one more step, the goal closes early and the following tactic fails with *no goals*, in a proof nobody touched. `simp only [vdm]` uses the project's own set and stops there. This is D9 applied to a specific shape: `simp only [vdm]` then `linarith` is name-free *and* version-stable, where `simp [post_Deposit, Deposit]` then `linarith` is neither.

**D15 — The generator tags every definition it emits with `@[vdm]`, and emits one uniform tactic instead of per-obligation lemma lists.** Rejected: computing, for each obligation, which definitions its statement depends on, and emitting `simp [inv_Account, Debit]` and so forth. That is a dependency analysis over the obligation's expression tree: feasible, but real work, and it breaks whenever the analysis and the proof disagree.

Under D15 the generator needs no such analysis: it tags what it writes, and every proof reads `simp only [vdm]`. Justified by the measurement above: 6 of 6 proofs survive a simp set containing 19 entries, most of them irrelevant to any given proof, and by the negative control, which confirms the tags are what makes those proofs close.

**D16 — Recursive definitions and definitions with a dependent `if` are not tagged.** A recursive definition's equation rewrites a term into one containing itself, so as a simp lemma it does not terminate; a dependent `if` carries its hypothesis into the equation, which behaves unpredictably in a general set. In the corpus this excludes `TotalBalance_B`, `TotalBalance_C` and `LimitOf`.

*Why it matters:* D15 says "tag everything", and this is the exception that makes it implementable. Both conditions are decidable from the tree the generator already has: it knows whether it emitted `termination_by`, and it knows whether it emitted `if h :`. So the rule costs the generator nothing. Recording it as a decision rather than a footnote because forgetting it produces a non-terminating `simp` in generated output, which is the hardest kind of failure to attribute.

### Open questions

**Q5 — Should `set1 of` and `dinter` enter the subset?** Both were noticed while writing the prelude and deliberately left out: `inv_set1` is trivial to add (`S ≠ ∅`), and `dinter` needs a non-emptiness proof argument in the style of `hd`, since the intersection of an empty family is not a `Finset`. Neither appears in `Bank.vdmsl`, so adding them would mean extending the corpus too.

**Q6 — Does the uniform simp set scale past the corpus?** The D15 measurement is 19 tagged definitions against 20 obligations, all from one 95-line specification. A larger corpus will have hundreds of tags, and `simp only [vdm]` has to try each one. Watch for two failure modes:
proof time growing super-linearly, and two definitions from unrelated modules whose equations interact. If either appears, the fallback is per-module simp sets rather than one global `vdm`.
*Re-measure later.*

### Log

- **11–14 Sep** — Wrote `Vdm/Prelude.lean`. Classified the VDM operator vocabulary into "same semantics as Lean" and "different", which became D11. F16 found here, while checking `div` against the VDM-10 manual instead of assuming it matched `/`.
- **15 Sep** — Closed `index` with the one-based conversion and `mem_inds`. D12 recorded after the `DecidableEq` claim in the previous draft turned out to be wrong.
- **17 Sep** — Migrated `Corpus/Bank.lean` onto the prelude. Zero proofs broke against a prediction of one or two. F17 noticed while checking why `AccountId` and `CardNumber` never conflict.
- **18 Sep** — `register_simp_attr` moved into its own module after an "unexpected identifier" that turned out to be a missing `import Lean`, not the `initialize` restriction. F18 found while working out why the module had to be separate at all.
- **19 Sep** — Tagged 19 definitions, converted 6 proofs to the uniform tactic, all still close. Negative control confirms the set is consulted. F19, D13–D16. **M2 reached.**

---

## Interlude — Review, reuse, and the report (20 September – 5 October 2026)

Not a phase of the plan. A review by Nick and Peter on 21 September changed two things about the project, and a decision taken in response changed a third.

The **report became the primary deliverable** rather than the working notes: from M3 onwards what is shown to anyone is a draft in report form. This file keeps its role as the evidence log the report cites, and `SUBSET.md` becomes chapter 4, but neither is shown again as such.

The **subset was found to have gaps** that the earlier draft did not mention — entire grammatical groups, not individual constructs. See F21.

And the **translator is now built on vendored infrastructure** rather than written from scratch. See D20.

### Findings

**F20 — `Nat` subtraction and division truncate, and no obligation guards either.** In Lean `(2 : Nat) - 5 = 0` and `(7 : Nat) / 2 = 3`; in VDM `nat - nat` has type `int` and gives -3, and `/` on two `nat`s gives a `real`. A translator that emits the Lean operator directly produces code that compiles, discharges every obligation, and returns the wrong number.

*Why it matters:* this is the same class as F16 — obligations guard *partiality*, not *semantic fidelity* — but it applies to `-` and `/`, which are far more common than `div`, `rem` and `mod`. Together F16 and F20 identify **the only known way this tool can be incorrect rather than merely incomplete**, and that is a different and worse category. The mitigation is D17, and it is non-negotiable before code freeze.

**F21 — Looseness is a property of patterns, not of one construct.** `let be st` was excluded by D10 because it is non-deterministic. But `let {x} union rest = S in ...` denotes *any* element of `S`, through a construct — `let` — that the subset admits. Set-union, sequence-concatenation and map patterns are all loose in the same way.

*Why it matters:* D10's exclusion was drawn in the wrong place. The boundary belongs on the **patterns**, and the subset document had no pattern section at all to draw it in. Raised by Nick, who also pointed out that the grammar has a Binds group the subset did not mention, and that `mu` — the natural translation of `Debit` and `Deposit` — was missing from the expression list. `SUBSET.md` is now organised by grammatical group for this reason.

**F22 — vdm2isa reaches four of the same encoding decisions independently.** Running `T = nat inv t == t < 100` through the Isabelle translator produces: a `type_synonym` over the carrier rather than a subtype (D5); an `inv_T` conjoining the carrier's own invariant with the declared clause (F7); a support theory imported by every generated file (the counterpart of `Vdm.Prelude`); and a per-definition bundle of unfolding lemmas so that generated proofs need no per-obligation lemma list (D15). The hand translation here was complete before that output was
examined.

*Why it matters:* independent agreement is evidence that these are properties of the problem rather than preferences. It is also worth noting where the two differ: the Isabelle translator scopes its unfolding bundle **per definition** where this project uses one global simp set, which bears directly on Q6.

**F23 — The carrier-invariant rule is target-relative.** F7 says `inv_T` conjoins the invariants induced by the carrier. How much that amounts to depends on the target. Isabelle's toolkit models `nat` as an invariant over the integers, so `inv_VDMNat` has real content; Lean's `Nat` is a type in its own right, so the induced invariant is vacuous and nothing is emitted. The two targets agree again on `nat1` and `seq1`, which neither has natively.

*Why it matters:* the rule the generator implements is the same, but the amount of work it does varies with how much of the VDM type the target's own type system already captures. Found while writing §2.4 of the report, by writing a Lean listing that mirrored the Isabelle one too closely and noticing it asserted something meaningless.

**F24 — `TOTAL_FUNCTION` obligations are not expressible in any total target.** Confirmed, not conjectured. The generated Isabelle `inv_T` is an ordinary total function, so the obligation has no more purchase there than in Lean; the SMT work reports the same difficulty; and the authors confirm that these obligations were **accepted** in vdm2isa rather than addressed.

*Why it matters:* this converts the largest single entry in the *inexpressible* bucket from a weakness of this encoding into a property of translating VDM into a total logic. It is the difference between a limitations chapter that excuses and one that reports, and the report must state it in those terms — with the correspondence cited.

### Decisions

**D17 — Numeric coercions are driven by the type-checked type of the expression node, not by the types of its operands.** `card s - used` has VDM type `int`, so both operands are cast to `Int` even though both are `Nat` on the Lean side. Rejected: inferring the coercion from the operands, which cannot distinguish `nat - nat` (widening to `int`) from `int - int`.

This is only possible because the translator works on type-checked trees (D2, F1) — the information does not exist in the obligation's textual form. Justified by F20.

**D18 — The VDMJ and LSP plugins are scaffolded together over a shared translator core.** Revises D3, which deferred the LSP side. Recommended by Nick on the grounds that the scaffolding then never changes again; the argument that decided it is different and better: a translator core with no dependency on the plugin API is unit-testable without starting VDMJ, and that property is lost if the core is extracted from a command class later rather than separated from the start.

**D19 — Every generated declaration carries a comment with its VDM source and location.** Taken directly from vdm2isa, which does this already. Costs nothing, and readability of the generated Lean is an explicit evaluation criterion.

**D20 — The translation layer is vendored from VDM_Toolkit rather than written.** `tc-tr.mappings` (26 KB, 206 mappings, 10 package directives) and the TR class skeletons are copied under the MIT licence and stripped to the subset. Rejected: writing visitors over the TC tree and building the Lean AST directly.

The reuse is a **fork, not a plug-in back end**, and the inspection that established this is worth recording because the directory layout suggests otherwise. Isabelle is woven into the TR classes: `isaToken()` is abstract on the base class, `getBestGuessType()` switches on it, validation uses `VALID_BINARY_OPS` over it, `TRTypeDefinition` reads `IsaProperties` and calls `IsaTemplates` directly, and `TRBinaryExpression` imports the Isabelle plugin's command class. `vdm2dafny` reuses essentially the same mappings file under a different package root, which is what shows the *mapping* to be target-neutral even though the classes are not.

What transfers: the mappings file, the class skeletons, the ClassMapper gotchas (the two-phase `setup()` exists because the mapper demands type-specific constructors), the structured message system, the per-group coverage ledgers, and the `TestV2I*` corpus. What does not: every method body that touches `IsaToken`, `IsaTemplates`, `IsaProperties` or `IsaErrorMessage`.

Provenance is recorded in `ATTRIBUTION.md` and in the vendoring commits: a verbatim copy, then a mechanical package rename, then original work. `git diff` between the second and HEAD is the boundary.

**D21 — The translator builds an explicit Lean target AST; it does not render to text.** `toLean() : LeanNode` in place of vdm2isa's `translate() : String`. Rejected: following the reference implementation, which has no target tree at all.

The justification is not taste. Inserting the coercions of D17 requires deciding, for a subtree, what its Lean type is and whether it must be wrapped — which is a pass over the target tree, and a string has already discarded it. Second consequence: an unsupported construct becomes a `LeanUnsupported` node rather than an exception, which is what makes the coverage ledger fall out of the design instead of being added to it.

This is the architectural difference from the prior art and the report should claim it as one.

### Open questions

**Q9 — Does `tc-tr.mappings` apply to the VDMJ in use?** vdm2isa targets 4.4.4; this project targets 4.8 to match the jars in vdm-vscode. The mappings resolve TC fields **by name**, so a renamed, removed or added field fails at mapping time rather than at compile time. *Validate the ~20 classes of the M3 slice on day 1 of the next block; decide at the end of day 2.* If the answer is bad, the fallback is visitors over the TC tree, which Nick's recent framework changes (null-safe `apply<kind>Visitor`, leaf visitors carrying a default visitor set) have made cheaper than it was. Question put to Nick.

**Q7, Q8 — unchanged.** The `undefined` encoding via `Classical.arbitrary`, time-boxed to one day; curried and extended-explicit functions, to be settled by two examples.

### Resolved

**The `TOTAL_FUNCTION` question put to Nick in the September design note is answered.** They were accepted in vdm2isa, not addressed. Recorded as F24.

**The question of whether anyone is already translating VDM to Lean is answered: no.** The Lean files in VDM_Toolkit (`experiments/lean/Playground.lean`, `vdmlib/test.lean`) are exercises from the Lean tutorials, not a translator.

### Environment (addition)

| | |
|---|---|
| VDM_Toolkit | vendored at commit `ef88c60`, MIT, Leo Freitas |
| vdm2isa targets | VDMJ 4.4.4 — see Q9 |

### Log

- **21 Sep** — Review with Nick Battle and the supervisor. Report becomes the deliverable; patterns and binds found missing from the subset; `mu` restored after having been removed on a mistaken belief that it is rarely used.
- **22 Sep** — Inspected VDM_Toolkit. D20 and D21 decided. Roadmap revised (revision 2); the three decisions revision 1 got wrong recorded rather than deleted.
- **23 Sep** — TR layer vendored in three commits.
- **24 Sep – 4 Oct** — Report chapters 1 and 2 written. F23 found while writing §2.4.
- **5 Oct** — Supervisor confirms the presentational conventions are acceptable. F24 confirmed by correspondence. Q9 put to Nick.