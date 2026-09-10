# Translating a subset of VDM-SL into Lean 4 — design note

**Carlo Rende** · R&D Project in Computer Engineering, Aarhus University
For: project supervisor, and Nick Battle
10 September 2026 · milestones M0 and M1 reached

---

## Where the project stands

Two milestones are done, both ahead of the plan agreed at the start.

**M0 — the toolchain loop is closed.** A VDMJ analysis plugin of my own (`V2Lean`, console command
`lean`) builds into a jar, is loaded by VDMJ, and writes every proof obligation of a specification
to a file, including each obligation's type-checked expression tree. Cross-checked against VDMJ's
built-in `pog`.

**M1 — the encoding is designed and the subset is frozen.** A VDM-SL specification and all 20 of
its proof obligations have been translated into Lean 4 **by hand**. The first version of the corpus
covered five characteristics but, on review, exercised none of the postconditions, `cases`, quote
or optional types, so it was extended before anything was frozen. Ten
design decisions came out of the exercise, each with an argument. The
supported subset is frozen and documented in `SUBSET.md`.

Nothing has been generated automatically yet. That is Phase 3, and it starts now with the design
settled — which was the point of doing the translation by hand first.

## The approach

A **shallow embedding**: VDM types become Lean types, VDM functions become Lean definitions, VDM
proof obligations become Lean theorems. A deep embedding — VDM's syntax and semantics as inductive
types inside Lean, with proofs about an interpreter — is scientifically stronger and out of reach
in this project.

The translator works on VDMJ's **type-checked trees**, not on obligation source text.
`ProofObligation.getCheckedExpression()` returns the obligation as a resolved `TCExpression`, so
types, names and scope come for free and no VDM parser has to be reimplemented on the Lean side.

## The five decisions that matter

**Invariant types become a carrier plus a separate predicate, never a Lean `Subtype`.** The
argument is VDMJ's own output. The obligation generated for `Small = nat inv s == s < 100` is
`(forall s:Small! & is_(inv_Small(s), bool))`, and the `!` marks the *maximal* type — the carrier
without its invariant. It must, or the obligation would assume the invariant in order to justify
it. Under a subtype encoding the values that quantifier ranges over are exactly the ones the
subtype excludes, so the obligation is not expressible at all.

This generalises into a single translation rule: a VDM binder `x : T` becomes a Lean binder over
the carrier **plus a hypothesis `inv_T x`**; a binder `x : T!` becomes the same binder **without**
it. VDMJ's `!` annotation is the flag that selects between the two cases.

**`inv_T` must include the invariants induced by the field types, not only the declared clause.**
`Account.fullName : seq1 of char` means a valid VDM `Account` has a non-empty name, but a Lean
`structure` with `fullName : List Char` admits the empty list. The first satisfiability witness I
wrote was an account VDMJ would reject. On an existential this weakens the translated obligation;
on a universal it strengthens it; on the subtype obligation for `Debit` it would have hidden a real
violation.

**Guards that are internal to an expression become dependent binders; preconditions do not.** A
plain `if` discards the branch condition, and the faithful translation of `if s = [] then … else hd
s …` is then not just uglier but *undefinable* — the termination goal arrives with an empty
context and is false for the empty sequence. With `if h :` it closes. Preconditions are different:
making them dependent arguments would change the arity of every translated function and move the
proof burden from the single point where the obligation is generated onto every call site. The line
between the two: a dependent binder earns its place when the guard is needed to *define* the
function, not when it only *justifies* it.

Worth noting: VDMJ already tracks exactly this information, in the PO context stack. The antecedent
it builds for an obligation and the hypothesis Lean needs inside the branch are the same fact.

**Totalisation with junk values is sound if and only if the corresponding obligation is
discharged.** `1/0 = 0`, `head!` on `[]`, a map read outside its domain: Lean returns an arbitrary
value where VDM has none. The arbitrary value is harmless *because* the obligation rules out ever
reaching it. The mirror image is the limitation, and it belongs in the report: if the obligation
is not provable, the generated Lean still compiles and silently computes a wrong answer where VDM
would be undefined. Lean does not protect you here; the obligation does.

**VDM `bool`-valued functions become `Prop`, not `Bool`.** `Bool` requires decidability and fails
as soon as a boolean expression quantifies over an infinite type, and the obligations themselves
are `Prop`. The price is that the translated specification cannot be executed — acceptable for a
project aimed at proof rather than animation.

## The result, and a warning about it

Of the 20 obligations in the corpus, covering 9 of VDMJ's 47 obligation kinds: **8 proved, 5
absorbed by Lean's own checker, 7 inexpressible.**

That third bucket is the finding I did not expect.
An obligation can disappear for two opposite reasons. It can be *absorbed*, meaning
Lean's type checker demands the same property somewhere else — the recursion obligation becomes the
`decreasing_by` goal, the non-empty-sequence obligations become the proof argument to `List.head`.
Or it can be *inexpressible*: `TOTAL_FUNCTION` obligations ask whether an invariant is defined
everywhere, and every Lean function is total by construction, so the statement degenerates to
`True` while nothing is verified. Where VDM says `100/0` is undefined, Lean says it is 0 and the
question evaporates with the answer.

Counting these together under "did not require a proof" would make any automation figure
meaningless. The evaluation therefore reports three columns, and the third is the Limitations
chapter.

Two more numbers belong next to any headline result. All seven inexpressible obligations are
`TOTAL_FUNCTION` — 35% of the corpus. And three of the eight proved obligations are tautologies,
where the specification's precondition literally states what the obligation requires, so `exact h`
closes them. That leaves **five obligations with real content**: a satisfiability witness, a
non-zero divisor, two subtype obligations and a postcondition. Four of the five closed with a
single tactic — `omega`, `simp`, `linarith`.

The fifth was **false**. The subtype obligation for `Debit` failed because the function promised an
`Account` while its precondition only required a positive amount, so a balance at the lower limit
breaks the invariant. The obligation caught a genuine specification bug. Both the refuted and the
corrected versions are kept in the corpus, the refutation machine-checked, and its mirror image —
the same obligation shape on `Deposit`, where it is true — sits next to it.

That example is, so far, the strongest evidence that the approach is worth something. It also shows
a capability worth stating: the translated artefact lets obligations be **refuted**, not only
proved. QuickCheck disproves by searching for counterexamples; Lean disproves by proof.

One further asymmetry is worth flagging early, because it cuts the other way. `NameLength: Account
-> nat1` with body `len a.fullName` generates **no obligation at all** — `fullName` is `seq1 of
char`, so VDMJ settles statically that its length is positive. In Lean that knowledge is gone and
the fact has to be re-derived from the invariant. Where the *absorbed* column is Lean doing work
VDM asked for, this is Lean demanding work VDM had already settled in its type system, and the
translator has to expect obligations VDMJ never generates.

## The subset

Frozen today; full table with justifications in `SUBSET.md`. In summary: the functional core —
basic types, records with invariants, sets, sequences, maps, optionals, quote types, explicit
functions with pre/post and measures, and the expression language over them. Out: state and
operations, VDM++/RT, implicit and polymorphic functions, higher-order values, general unions,
`token`, the standard libraries, comprehensions with a type bind, and `let be st` — the last
because it is nondeterministic in VDM and no Lean translation can be, so any translation would be a
silent refinement of the specification's meaning rather than a rendering of it.

The subset is defined on two levels — which constructs may appear in a specification, and which
obligation kinds the translator commits to emitting. They do not coincide, and saying so is part of
the contribution: a construct that is in scope can generate an obligation whose body contains one
that is not.

## Questions for you

**For Peter.** Is a subset at this scope defensible for an R&D project of this size —
anything you would add or, more usefully, cut? Is the three-bucket evaluation framing sound, or
does it look like a way of excusing obligations that simply were not proved?

**For Nick.**
1. Isabelle/HOL is also a total logic, so vdm2isa must have met the `TOTAL_FUNCTION` obligations
   and the same problem. How were they handled there? This is the question I would most like
   answered, because it decides whether "inexpressible" is a limitation of my encoding or of the
   whole enterprise of translating VDM into a total logic.
2. Is `getCheckedExpression()` stable across obligation kinds — any kinds where it returns
   something surprising, or `null` for reasons other than `isCheckable == false` and a
   type-check failure?
3. Is `ClassMapper` still what you would use for a translator today, or would you write
   `examples/v2c` with the visitor infrastructure (`TCExpressionVisitor`, `POLeafExpressionVisitor`)?
4. `FINITE_SET` obligations are expressed through an enumerating finite map. Is a translator
   expected to render that formula faithfully, or to recognise the pattern and discharge it in the
   target logic?

## Next

Phase 2, the Lean support library `Vdm/Prelude.lean`, then Phase 3, the generator, with M3 —
generated Lean that compiles, every obligation present as a theorem — due late October. Code freeze
late November, full draft to the supervisor late November, submission early December.
