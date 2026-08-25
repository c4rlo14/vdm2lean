# VDM-SL → Lean — Project Roadmap

**Carlo Rende — R&D Project in Computer Engineering, Aarhus University**
Start: 24 August 2026 · Report deadline: 5 December 2026 · 15 weeks

---

## 0. What this project actually is

Strip away the framing and there are three deliverables:

1. **A translator** from a well-defined subset of VDM-SL into Lean 4 — both the *specification*
   (types, invariants, functions, pre/post) and the *proof obligations* VDMJ generates from it.
2. **A plugin** that makes that translator usable from `vdm-vscode`, built on the VDMJ plugin
   architecture.
3. **A technical report** evaluating expressiveness, limitations, trade-offs and future extensions.

The research content is not "write a compiler". It is: *what is the right way to represent VDM in
Lean so that the resulting proof obligations are actually provable, and how many of them can be
discharged automatically?* Everything else is engineering in service of that question.

---

## 1. Correction to the starting assumption: your template is not `vdm2c`

The `vdm2c` repository you cloned is the **Overture / Eclipse** code generator. It is built on the
old Overture codegen framework (Eclipse plugin XML, Tycho, `ide/cgen`). The project contract asks
you to build on the **VDMJ / vdm-vscode** ecosystem, which is a different, newer architecture.
`vdm2c` is still worth an hour of reading for *how a translation is structured*, but do not use it
as a code template — you would be building on a stack the contract does not target.

**Your real template is inside VDMJ itself.** Clone `github.com/nickbattle/vdmj` and look at:

| Path | What it is | Why it matters |
|---|---|---|
| `examples/v2c/` | A VDM→C translator, ~35 classes, as both a VDMJ plugin *and* an LSP plugin | This is `vdm2c` reborn in the architecture you must use. It is your skeleton. |
| `examples/lspplugin/` | Minimal LSP plugin: registers for every event, adds a code lens, adds a command | Your "hello world" for the vdm-vscode side |
| `examples/vdmjplugin/` | Minimal command-line VDMJ plugin | Your "hello world" for the CLI side |
| `quickcheck/` | A real, production plugin that consumes proof obligations | Closest existing thing to what you are building |
| `lsp/documentation/PluginWritersGuide.pdf` | 21-page LSP plugin guide, issue 0.3, dated 26/04/2026, © Aarhus University | **Read this first.** It is current and it is by your collaborator. |
| `vdmj/documentation/PluginWritersGuide.pdf` | Command-line plugin equivalent | Read second |

`examples/v2c` is the single most useful artefact in this project. It demonstrates the
**ClassMapper**: a declarative mapping file (`src/main/resources/tc-tr.mappings`) that turns
VDMJ's type-checked `TC*` tree into your own parallel `TR*` tree, where each `TR` node knows how
to print itself in the target language. You will write `tc-lean.mappings` and a `lean/` node
hierarchy the same way.

### Prior art you must read and position against

The closest existing work is **vdm2isa** (Leo Freitas, Newcastle) — VDM-SL to **Isabelle/HOL**,
delivered as a VDMJ plugin. It is mentioned by name in the LSP Plugin Writer's Guide as one of
three reference plugins. Every hard problem you will hit, that project hit first. Read:

- L. Freitas, *Topologically sorting VDM-SL definitions for Isabelle/HOL translation*,
  [arXiv:2304.15006](https://arxiv.org/abs/2304.15006) — dependency ordering, a problem you will
  have too (Lean, like Isabelle, requires definitions before use; VDM does not).
- L. Freitas, *VDM recursive functions in Isabelle/HOL* — termination, measures, well-foundedness.
- N. Battle & L. Freitas, *Verification Technology for VDM: Craft and Automation* (2024).
- N. Battle et al., *QuickCheck for VDM*, [arXiv:2410.02046](https://arxiv.org/abs/2410.02046) —
  how VDMJ's PO machinery is consumed by a plugin, and what "discharging an obligation" means in
  practice.
- Vermolen, Hooman & Larsen, *Automating Consistency Proofs of VDM++ Models using HOL* (2010) —
  from your contract; older, but establishes the framing.

Your novelty claim is: *the same idea, targeting Lean 4 and Mathlib instead of Isabelle/HOL, and
an assessment of whether Lean's automation (`simp`, `omega`, `decide`, `aesop`, `grind`) closes
more or fewer obligations than Isabelle's `sledgehammer`-centric workflow.* That is a defensible,
honest, self-contained contribution. Say it in these words in your introduction.

---

## 2. The technical insight that makes this tractable

**VDMJ proof obligations are not strings — they are type-checked expression trees.**

In `com.fujitsu.vdmj.pog.ProofObligation`:

```java
public String getSource()                     // the human-readable PO text
public TCExpression getCheckedExpression()    // the PO as a type-checked AST
public PODefinition getDefinition()           // the definition it came from
public POType kind                            // which category of PO
public LexLocation location                   // where in the source
```

This means you translate **trees to trees**, never text to text. You get types, resolved names and
scope for free. QuickCheck relies on exactly this API, so it is exercised and reasonably stable.

The authoritative list of PO categories is the `POType` enum
(`vdmj/src/main/java/com/fujitsu/vdmj/pog/POType.java`) — 47 kinds, one class each in the same
package. For the functional subset the relevant ones are roughly:

`SUB_TYPE` · `INVARIANT` · `FUNC_POST_CONDITION` · `FUNC_APPLY` · `SEQ_APPLY` · `MAP_APPLY` ·
`NON_ZERO` · `NON_EMPTY_SET` · `NON_EMPTY_SEQ` · `FINITE_SET` · `FINITE_MAP` · `MAP_COMPATIBLE` ·
`SET_MEMBER` · `SEQ_MEMBER` · `VALUE_BINDING` · `CASES_EXHAUSTIVE` · `LET_BE_EXISTS` ·
`UNIQUE_EXISTENCE` · `FUNC_PATTERNS` · `FUNC_RECURSIVE` · `TOTAL_FUNCTION` ·
`FUNC_COMPOSE` / `FUNC_ITERATION` · `ORDERED` / `STRICT_ORDER` / `TOTAL_ORDER`

(The `OP_*`, `STATE_*`, `LOOP_*` and `STMT_*` kinds are exactly the ones your scope decision puts
out of reach — which is a clean, defensible boundary to draw in the report.)

**This list is your evaluation table.** Structure your results by PO kind. That single decision
turns a vague "it mostly works" conclusion into a table an examiner can read.

---

## 3. The design decisions that shape everything

Make these consciously, write down the alternatives you rejected, and put that discussion in the
report. This section *is* your research contribution; the Java is just how you demonstrate it.

### 3.1 Shallow vs. deep embedding — **choose shallow**

- **Deep embedding**: define VDM's syntax and semantics *inside* Lean as inductive types, then
  prove things about the interpreter. Scientifically the stronger position; completely out of reach
  in 15 weeks.
- **Shallow embedding**: VDM types become Lean types, VDM functions become Lean `def`s, VDM proof
  obligations become Lean `theorem`s. This is what vdm2isa does. Choose it, and say explicitly in
  the report that you considered and rejected the deep embedding, and why.

### 3.2 Write a Lean support library before you write any Java

This is the highest-leverage decision on the list. Create a hand-written Lean package —
`Vdm/Prelude.lean` — that defines VDM's vocabulary in Lean: `dom`, `rng`, `inds`, `elems`, `hd`,
`tl`, map override `†`, map restriction `<:` / `:>`, sequence concatenation, `**` iteration, and so
on, each with the simp lemmas that make them behave.

The translator then emits code *against this library* rather than inlining Lean idioms. Two
consequences, both good: the generated Lean stays readable (it looks like the VDM did), and when a
proof does not go through you fix a lemma in the library instead of touching the code generator.
Every hour spent here saves three later.

### 3.3 Type mapping — a first proposal, to be validated by hand in Phase 1

| VDM-SL | Lean 4 | Note |
|---|---|---|
| `bool` | `Bool` / `Prop` | You need *both*: VDM expressions are `Bool`-valued, POs are `Prop`. Decide where the boundary is and be consistent. This is a real design point, not a detail. |
| `nat`, `nat1` | `Nat` (+ predicate for `nat1`) | `nat1` as a subtype invites proof obligations inside terms; prefer `Nat` plus `0 < n` as a hypothesis |
| `int` | `Int` | |
| `rat` | `Rat` | |
| `real` | `Rat`, or `Real` | `Real` is `noncomputable` in Lean and drags in analysis. `Rat` keeps things decidable. Trade-off worth a paragraph in the report. |
| `char`, `seq of char` | `Char`, `String`/`List Char` | |
| `T1 * T2` | `T1 × T2` | |
| `T1 | T2` (union) | inductive type, or `Sum` | Awkward. Consider restricting to quote-type unions in v1. |
| `set of T` | `Finset T` | Requires `DecidableEq T`. Note this constraint early; it propagates. |
| `seq of T` | `List T` | `seq1` → `List` + non-emptiness predicate |
| `map K to V` | `Finmap` (Mathlib), or your own `Vdm.Map K V` | Validate by hand first — Mathlib's `Finmap` is not heavily developed. Your own wrapper over `Finset (K × V)` with a functionality invariant may prove easier. |
| record type | `structure` | Straightforward, and a good place to start |
| type invariant `inv_T` | **a separate predicate**, not a `Subtype` | See below |

### 3.4 Invariants: predicate, not subtype

Tempting: `def T := { x : Nat // inv_T x }`. Resist it. Subtypes force every construction site to
carry a proof, which entangles translation with proving and makes generated code unreadable.

Instead emit:

```lean
def T := Nat
def inv_T (x : T) : Prop := ...
```

and let the invariant appear as a **hypothesis** in the theorems you generate from POs. This
mirrors exactly what VDMJ does — it generates a `SubTypeObligation` rather than making the
type-checker reject the program — so your Lean output stays faithful to VDM's own semantics.

### 3.5 Partial functions and preconditions

VDM `f(x) == e  pre P(x)` becomes:

```lean
def pre_f (x : T) : Prop := ...
def f (x : T) : U := ...            -- total in Lean
theorem f_post (x : T) (h : pre_f x) : post_f x (f x) := by ...
```

Lean has no undefinedness: `1/0 = 0`, `List.head!` on `[]` returns junk. VDM handles this with
proof obligations (`NonZeroObligation`, `NonEmptySeqObligation`). So does your translation: Lean's
totality is fine *because* the obligation that guards it is generated separately. State this
argument explicitly in the report — it is the crux of why a shallow embedding is sound enough here.

### 3.6 The LPF problem — your best report section

VDM's logic is **LPF**, a three-valued logic of partial functions where `undefined ∧ false = false`
and `x/0 = x/0` is neither true nor false. Lean is classical and two-valued. These do not agree.

Concretely, VDM accepts `x <> 0 and 1/x > 1` under LPF's non-strict `and`; the naive Lean
translation of the same expression relies on `1/0 = 0` and happens to work — for the wrong reason.
Other cases will not be so lucky.

You will not solve this in 15 weeks and you should not try. What you *should* do:

- Identify the specific expression forms where LPF and classical logic diverge.
- Handle the common ones by translating VDM's `and`/`or`/`=>` to Lean's short-circuiting forms and
  by relying on the guarding POs.
- **Document the residual gap honestly**, with examples, as a "Limitations" section.

An examiner reading a report that clearly identifies a semantic gap, bounds it, and explains the
mitigation will rate it above one that quietly ignores it.

### 3.7 Recursion and termination

VDM's `measure` clause maps naturally to Lean's `termination_by`. But Lean will demand a proof that
the measure decreases, and that proof is not always automatic. Budget for this: either restrict v1
to structural recursion, or emit `termination_by` + `decreasing_by sorry` and count the `sorry`s as
part of your results. **Never hide a `sorry`** — surface them in the evaluation.

### 3.8 Definition ordering

VDM-SL modules allow definitions in any order; Lean requires use-after-definition. You need a
topological sort of the dependency graph, and mutual recursion needs `mutual ... end` blocks.
Freitas' arXiv:2304.15006 paper is entirely about this problem — read it before you implement it,
not after.

---

## 4. Scope: freeze the subset by Week 4

Per your choice, the target is the **functional core**. Proposed boundary:

**In scope (v1)**
- Modules, `imports`/`exports` at least parsed and flattened
- Basic types: `bool`, `nat`, `nat1`, `int`, `rat`, `real`, `char`
- Composite types: record (`::`), product, `set of`, `seq of`, `seq1 of`, `map to`, optional `[T]`
- Quote types and unions of quote types
- Named types with `inv`
- `values` definitions
- Explicit function definitions with `pre` / `post`, including recursive with `measure`
- Expression language: arithmetic, relational, logical, `if-then-else`, `let`, `let be st`,
  `cases`, quantifiers `forall`/`exists`/`exists1`, set/seq/map comprehensions, all standard
  set/seq/map operators, function application, lambda
- The POs generated for all of the above

**Out of scope (v1) — say so explicitly, with a sentence of justification each**
- State definitions, operations, statements, `RESULT`/`old` state references
- VDM++ / VDM-RT (classes, inheritance, concurrency)
- Implicit function definitions (`post` only, no body)
- Polymorphic (`[@T]`) functions
- Higher-order function values, `token`, `is_` type judgements
- Non-quote union types beyond a simple `Sum`
- The standard libraries (`MATH`, `IO`, `VDMUtil`)

Write this as a two-column table in the report. "What we support and what we do not, and why" is
Task 8a of your contract answered directly.

---

## 5. Week-by-week plan

15 weeks, 24 Aug → 5 Dec. The phases overlap deliberately; the dates are the *end* of each week.

### Phase 0 — Close the toolchain loop (Weeks 1–2, to 6 Sep)

The goal is emphatically **not** to translate anything. It is to have a plugin of your own,
compiled into a jar, loaded by vdm-vscode, that responds to a command. Until that loop closes,
everything else is theory.

- [ ] Make `~/Desktop/vdm2lean` a git repository today. Commit the contract. Push somewhere.
- [ ] Read `lsp/documentation/PluginWritersGuide.pdf` cover to cover
- [ ] `git clone https://github.com/nickbattle/vdmj && mvn clean install` (JDK 17+)
- [ ] Run `examples/lspplugin` — its jar, its `lspx.plugins` resource, its `META-INF/plugin.json`
- [ ] Load it into vdm-vscode: VDM context menu → **Manage VDM Plugins**, or the settings
      `vdm-vscode.server.classPathAdditions` / `vdm-vscode.server.extensionSearchPaths` /
      `vdm-vscode.server.plugins.enabled`
- [ ] Read and *run* `examples/v2c`; understand `tc-tr.mappings` and `ClassMapper`
- [ ] Create your own `vdm2lean` Maven module (copy `examples/v2c/pom.xml`) that registers a
      plugin named `LEAN`, adds a `translate lean` command, and **dumps the POs of the current
      spec to a file**. Nothing more.
- [ ] Start `notes.md` and add to it every day. Your report is written from these notes.

**Milestone M0 (6 Sep): a jar of your own, loaded by vdm-vscode, printing proof obligations.**

### Phase 1 — Hand translation (Weeks 2–4, to 20 Sep)

Design by doing it manually. This is where the real thinking happens.

- [ ] Pick 4–5 tiny VDM-SL specs, escalating: (1) a record + invariant; (2) a function with a
      precondition and a division; (3) set/seq operations; (4) a map-based lookup; (5) a recursive
      function with a measure
- [ ] For each: run VDMJ, capture every generated PO
- [ ] Translate spec **and** POs to Lean **by hand**, in a `by-hand/` folder. Try to prove them.
- [ ] Every time something is awkward, write down *why* — that list becomes §3 of your report
- [ ] Freeze the supported subset table
- [ ] Prepare a 2-page design note and take it to your supervisor and to Nick Battle

**Milestone M1 (20 Sep): frozen subset + design note + a hand-written corpus of VDM/Lean pairs
that compiles.**

### Phase 2 — The Lean support library (Weeks 4–5, to 27 Sep)

- [ ] `lake new vdm-lean`, pin the toolchain, depend on Mathlib
- [ ] `Vdm/Prelude.lean`: the VDM operator vocabulary + simp set
- [ ] Re-prove the Phase 1 hand corpus *using the library*; it should get noticeably shorter
- [ ] The hand corpus becomes your **golden test suite** for the translator

**Milestone M2 (27 Sep): a Lean package that builds, with the hand corpus proved against it.**

### Phase 3 — Build the translator (Weeks 5–9, to 25 Oct)

Incremental, test-driven. After each step the golden outputs must still compile.

- [ ] `tc-lean.mappings` + `LeanNode` hierarchy, mirroring `examples/v2c`
- [ ] Types and record definitions → Lean `structure` / `def`
- [ ] Expressions: arithmetic → boolean → conditionals → `let` → comprehensions → quantifiers
- [ ] Function definitions with `pre_` / `post_` companions
- [ ] Dependency ordering (topological sort, `mutual` blocks)
- [ ] Proof obligations → `theorem ... := by sorry` skeletons
- [ ] JUnit tests, in the style of `examples/v2c/src/test/java/plugins/TranslateTest.java`

**Milestone M3 (25 Oct): `vdm2lean spec.vdmsl` produces a Lean file that compiles, with every PO
present as a `theorem` (bodies may be `sorry`).**

*This is the point of no return. If M3 slips past 1 November, cut scope — drop maps, drop
comprehensions — rather than the report.*

### Phase 4 — Plugin integration (Weeks 9–11, to 8 Nov)

- [ ] LSP plugin: `slsp/translate` style handler writing `.lean` files into the project
- [ ] A code lens or command on the PO view: "Translate to Lean"
- [ ] Sensible output layout: one file per module, plus an `Obligations.lean`
- [ ] Settings, error handling, a README, install instructions

**Milestone M4 (8 Nov): a user can right-click in vdm-vscode and get Lean files.**

### Phase 5 — Proof automation experiment (Weeks 11–12, to 15 Nov)

This produces the results section. Contract Task 7.

- [ ] Build a corpus: 3–5 real VDM-SL specs (vdm-vscode examples, VDMJ `examples/`, and something
      like the `single-watertank` case from `vdm2c` for a real-world flavour)
- [ ] Translate all of them; for every generated obligation, try a fixed tactic ladder:
      `rfl` → `simp` → `omega` → `decide` → `aesop` → `grind` → manual
- [ ] Record, **per PO kind**: total, auto-discharged, manually discharged, failed/`sorry`
- [ ] Analyse: which kinds are easy (`NonZero`, `NonEmptySeq` — usually arithmetic), which are hard
      (`Invariant`, `FuncPostCondition`, `Recursive` — need domain reasoning)

**Milestone M5 (15 Nov): the results table.**

### Phase 6 — Report (Weeks 12–15, to 5 Dec)

Start writing in Week 1, not Week 12. This phase is *finishing*, not starting.

- [ ] **21 Nov: code freeze.** Whatever works, works. The last two weeks are writing only.
- [ ] Full draft to supervisor by **28 Nov** — leave a week for feedback
- [ ] Revise, proofread, submit **5 Dec**

---

## 6. Evaluation plan — decide the metrics now

Deciding in November what to measure means measuring whatever you happen to have. Decide now:

1. **Coverage** — VDM-SL constructs supported / attempted, as a table
2. **Translation success** — per case study: modules, definitions, POs translated without error
3. **Compilation** — do the generated Lean files typecheck? (a binary, per file)
4. **Automation rate** — % of obligations discharged with no human input, **broken down by PO kind**
5. **Failure taxonomy** — of the ones that fail: LPF gap? missing library lemma? genuinely hard?
   translator bug? This classification is more interesting than the percentage.

Metric 5 is what makes the report research rather than a tool description.

---

## 7. Report skeleton

Maps directly onto the contract's nine tasks.

1. **Introduction** — problem, why VDM POs are worth machine-checking, contribution statement
2. **Background** — VDM-SL and proof obligations; Lean 4 and Mathlib; VDMJ and vdm-vscode
3. **Related work** — vdm2isa and the Isabelle line; Vermolen et al. HOL; positioning
4. **The supported subset** — the in/out table with justifications *(Task 2)*
5. **Translation design** — shallow embedding; type mapping; invariants as predicates;
   preconditions; the LPF discussion; ordering *(Tasks 2, 4)*
6. **The Lean support library** — vocabulary and lemmas *(Task 4)*
7. **Implementation** — VDMJ plugin architecture, ClassMapper, LSP integration *(Tasks 3, 5)*
8. **Verifying obligations in Lean** — worked examples end to end *(Task 6)*
9. **Proof automation** — the tactic ladder, the results table, the failure taxonomy *(Task 7)*
10. **Evaluation and limitations** — expressiveness, trade-offs, what breaks *(Task 8a, 8b)*
11. **Future work** — state and operations, deep embedding, PO round-tripping back into
    vdm-vscode, `sledgehammer`-style automation *(Task 8c)*
12. **Conclusion**

---

## 8. Supervision — how to use your two experts

You have a supervisor and access to Nick Battle, who wrote VDMJ. That is an unusual amount of
leverage; use it deliberately.

- **Cadence**: every two weeks with the supervisor, and *always* with a written page in advance —
  what you did, what you decided, what you are stuck on, what you need a decision on. Meetings
  where you improvise waste both of you.
- **Ask Nick early** (first two weeks, while it is cheap):
  - Is anyone already working on VDM→Lean? (Avoid a collision; the Formal Verification wiki page
    already mentions Lean as a possible target, so the idea is in the air.)
  - Is `ProofObligation.getCheckedExpression()` stable, and are there PO kinds where it returns
    something surprising or `null`?
  - Any advice from the vdm2isa experience that did *not* make it into the papers?
  - Is `ClassMapper` still the recommended approach, or would he write `examples/v2c` differently
    today with the visitor infrastructure (`TCExpressionVisitor` / `POLeafExpressionVisitor`)?
- **Show working software early.** A demo at M0 buys you goodwill and catches architectural
  mistakes while they are still cheap.

---

## 9. Risks

| Risk | Impact | Mitigation |
|---|---|---|
| Sinking weeks into the LPF/classical mismatch | High | Time-box it. Scope it out, document it as a limitation. It is a *result*, not a failure. |
| VDM `real` → Lean `Real` drags in noncomputable analysis | Medium | Use `Rat` in v1; discuss the trade-off in the report |
| Mathlib's `Finmap` is underdeveloped and proofs stall | Medium | Spike this in Phase 1, *by hand*. If it fights you, define your own `Vdm.Map` over `Finset (K × V)`. |
| Termination proofs for recursive functions | Medium | Restrict to structural recursion in v1; count `sorry`s honestly |
| Scope creep into state and operations | High | The subset is frozen at Week 4. Additions go in "Future work", not in the code. |
| Polishing the plugin UI at the expense of the translation core | High | Phase 4 is time-boxed to two weeks. The plugin only has to work, not delight. |
| Report started too late | **Highest** | Notes from day one; code freeze 21 Nov; draft to supervisor 28 Nov |
| Mathlib/toolchain version churn mid-project | Low | Pin `lean-toolchain` and the Mathlib commit on day one; do not update |

The realistic failure mode for this project is not "the translation is wrong". It is "the
translator was still being improved on 1 December and the report is thin". Every deadline above is
set to prevent that specific outcome.

---

## 10. Do these five things this week

1. `git init` in `~/Desktop/vdm2lean`, commit the contract, push to a remote.
2. Clone VDMJ and run `mvn clean install`.
3. Read `lsp/documentation/PluginWritersGuide.pdf` end to end.
4. Get `examples/lspplugin` loaded into vdm-vscode and see its output. This is the loop that has to
   close before anything else matters.
5. Write your first three-line VDM-SL spec, generate its POs, and stare at them.

Then come back and we will work through the type mapping design together, in detail.

---

## References

- VDMJ — https://github.com/nickbattle/vdmj
- VDMJ Plugin Architecture — https://github.com/nickbattle/vdmj/wiki/VDMJ-Plugin-Architecture
- VDMJ Plugin Writers Guide — https://github.com/nickbattle/vdmj/wiki/VDMJ-Plugin-Writers-Guide
- LSP Plugin Writers Guide — https://github.com/nickbattle/vdmj/wiki/LSP-Plugin-Writers-Guide
- VDMJ Formal Verification — https://github.com/nickbattle/vdmj/wiki/VDMJ-Formal-Verification
- Operation Obligations — https://github.com/nickbattle/vdmj/wiki/Operation-Obligations
- vdm-vscode — https://github.com/overturetool/vdm-vscode · Settings wiki:
  https://github.com/overturetool/vdm-vscode/wiki/Settings
- Freitas, *Topologically sorting VDM-SL definitions for Isabelle/HOL translation* —
  https://arxiv.org/abs/2304.15006
- Battle et al., *QuickCheck for VDM* — https://arxiv.org/abs/2410.02046
- Battle & Freitas, *Verification Technology for VDM: Craft and Automation* —
  https://link.springer.com/chapter/10.1007/978-3-031-66676-6_6
- Mathlib `Finmap` — https://leanprover-community.github.io/mathlib4_docs/Mathlib/Data/Finmap.html
