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

**1–3 September 2026.** Goal: translate a VDM-SL specification and all of its proof obligations
into Lean 4 **by hand**, to settle the encoding decisions before writing any code generator.

Corpus: `Bank.vdmsl` (60 lines) and `Bank/Basic.lean`. The specification was written to cover
five characteristrics: record with invariant, precondition with a division,
set and sequence operations, map lookup, recursion with a measure, from a single coherent domain
rather than five disjoint items. It generates **14 obligations over 7 `POType` kinds**.

Milestone M1 reached 3 September.

### Results

The first real data of the project. Every obligation, and what became of it:

| PO | kind | outcome | how |
|---|---|---|---|
| 1 | `TOTAL_FUNCTION` (Account inv) | **inexpressible** | see F12 |
| 2 | `INV_SATISFIABILITY` | proved | `exact ⟨witness, by simp [inv_Account]⟩` |
| 3 | `TOTAL_FUNCTION` (pre_Instalment) | **inexpressible** | |
| 4 | `NON_ZERO` | proved | `intro` / `obtain` / `omega` |
| 5 | `TOTAL_FUNCTION` (pre_BalanceOf) | **inexpressible** | |
| 6 | `MAP_APPLY` (BalanceOf) | proved — tautology | `exact h` |
| 7 | `TOTAL_FUNCTION` (pre_Debit) | **inexpressible** | |
| 8 | `SUB_TYPE` (Debit) | **refuted**, then proved | see below |
| 9 | `TOTAL_FUNCTION` (measure) | **inexpressible** | |
| 10 | `NON_EMPTY_SEQ` | absorbed | dependent `if h :` |
| 11 | `FUNC_RECURSIVE` | absorbed | `termination_by` + `decreasing_by` |
| 12 | `NON_EMPTY_SEQ` | absorbed | dependent `if h :` |
| 13 | `MAP_APPLY` (Overdrawn) | proved — tautology | `exact h` |
| 14 | `MAP_APPLY` (ValidCard) | proved — tautology | `exact h` |

**6 proved, 3 absorbed, 5 inexpressible.** Two numbers deserve a warning label before they ever
reach a percentage in the report:

- **All five inexpressible obligations are `TOTAL_FUNCTION`** — 36% of the corpus. Any headline
  automation figure has to state what happened to them (F12).
- **Four of the six proved obligations are tautologies** (POs 6, 10-as-stated, 13, 14): the guard
  and the requirement coincide, so `exact h` closes them. They must be isolated in the Phase 5
  statistics or they will inflate the automation rate without Lean having done anything.

PO 8 is the one obligation with real content, and it was **false** on the first version of the
specification: `Debit` promised an `Account` while its precondition only required `amount > 0`, so
a balance of -1000 minus 1 breaks the invariant. The obligation caught a genuine specification bug.
Both versions are kept in the corpus — `pre_Debit_v1`/`Debit_v1` with a machine-checked refutation,
and the corrected version with a proof. That refutation is the reference point for Phase 5: the one
failure known not to be a translation error.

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

- *Absorbed*: Lean's own checker demands the same property. PO 11 (`FUNC_RECURSIVE`) becomes the
  `decreasing_by` goal; POs 10 and 12 (`NON_EMPTY_SEQ`) become the proof argument to `List.head`.
  The obligation is discharged, just somewhere else. Note that "absorbed" is not free: the
  `decreasing_by` for PO 11 still needed a hand-written case analysis.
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

### Open questions

**Q1 — resolved.** The subset boundary is drawn on **both** the specification syntax and the
obligation language, and the two are reconciled by the three-bucket classification of F12. `is_`
does not need translating: the obligations that contain it are `TOTAL_FUNCTION`, which are
inexpressible in a total logic regardless. They are declared out of scope and the exclusion is
argued from F12, not from convenience.

**Q2 — partially answered.** The corpus generates 7 kinds from 14 obligations: `TOTAL_FUNCTION`,
`INV_SATISFIABILITY`, `NON_ZERO`, `MAP_APPLY`, `SUB_TYPE`, `NON_EMPTY_SEQ`, `FUNC_RECURSIVE`. Still
open for the wider corpus of Phase 5; re-measure there.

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

## Appendix C — `Bank.vdmsl` obligations

Generated with the plugin and cross-checked against VDMJ's built-in `pog`. Full text in
`project/P1/Bank-pog.txt`; the corpus itself is `project/P1/lean/Bank/Bank/Basic.lean`.
