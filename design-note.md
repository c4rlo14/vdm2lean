# Translating a subset of VDM-SL into Lean 4 — design note

**Carlo Rende** · R&D Project in Computer Engineering, Aarhus University
For: Peter Gorm Larsen, and Nick Battle
21 September 2026 · milestones M0 and M1 reached

---

## Where the project stands

Two milestones are done.

**M0 — the toolchain loop is closed.** A VDMJ analysis plugin of my own (`V2Lean`, console command `lean`) builds into a jar, is loaded by VDMJ, and writes every proof obligation of a specification to a file. Cross-checked against VDMJ's built-in `pog`.

**M1 — the encoding is designed and the subset is frozen.** A VDM-SL specification and all 20 of its proof obligations have been translated into Lean 4 **by hand**. The first version of the corpus covered five characteristics but, on review, there were no postconditions, `cases`, and quote or optional types, so it was extended. Ten design decisions came out of the exercise, each with an argument. The supported subset is documented in `SUBSET.pdf`.

Nothing has been generated automatically yet. That is the next phase, and it starts now with the design settled, which was the point of doing the translation by hand first.

## The approach

A **shallow embedding**: VDM types become Lean types, VDM functions become Lean definitions, VDM proof obligations become Lean theorems. A deep embedding (VDM's syntax and semantics as inductive types inside Lean, with proofs about an interpreter) is stronger and out of reach in this project.

The translator works on VDMJ's **type-checked trees**, not on obligation source text. `ProofObligation.getCheckedExpression()` returns the obligation as a resolved `TCExpression`, so types, names and scope come for free and no VDM parser has to be reimplemented on the Lean side.

## The five decisions that matter

**Invariant types become a carrier plus a separate predicate, never a Lean `Subtype`.** The argument is VDMJ's own output. The obligation generated for `Small = nat inv s == s < 100` is `(forall s:Small! & is_(inv_Small(s), bool))`, and the `!` marks the *maximal* type: the carrier without its invariant. The obligation would assume the invariant in order to justify it. With a subtype encoding the values that quantifier ranges over are exactly the ones the subtype excludes, so the obligation is not expressible at all.

This becomes a single translation rule: a VDM binder `x : T` becomes a Lean binder over the carrier **plus a hypothesis `inv_T x`**; a binder `x : T!` becomes the same binder **without** it. VDMJ's `!` selects between the two cases.

**`inv_T` must include the invariants induced by the field types, not only the declared clause.** `Account.fullName : seq1 of char` means a valid VDM `Account` has a non-empty name, but a Lean `structure` with `fullName : List Char` admits the empty list. The first satisfiability witness I wrote was an account VDMJ would reject.

**Guards that are internal to an expression become dependent binders; preconditions do not.** A plain `if` discards the branch condition, and the faithful translation of `if s = [] then ... else hd s ...` is then not just uglier but *undefinable* because the termination goal has an empty context and is false for the empty sequence. With `if h :` it closes. Preconditions are different: making them dependent arguments would change the arity of every translated function and move the proof responsibility from the single point where the obligation is generated to every call site.

Worth noting: VDMJ already tracks exactly this information, in the PO context stack. The antecedent it builds for an obligation and the hypothesis Lean needs inside the branch are the same fact.

**Totalisation with junk values is safe if and only if the corresponding obligation is discharged.** `1/0 = 0`, `head!` on `[]`, a map read outside its domain: Lean returns an arbitrary value where VDM has none. The arbitrary value is harmless *because* the obligation rules out reaching it. This is a limitation: if the obligation is not provable, the generated Lean still compiles and silently computes a wrong answer where VDM would be undefined. Lean does not protect you here but the obligation does.

**VDM `bool`-returning functions become `Prop`, not `Bool`.** `Bool` requires decidability and fails as soon as a boolean expression quantifies over an infinite type, and the obligations themselves are `Prop`. The price is that the translated specification cannot be executed, this is acceptable since the project aims at proof rather than animation.

## The result, and a warning about it

Of the 20 obligations in the corpus, we cover 9 of VDMJ's 47 obligation kinds: **8 proved, 5 absorbed by Lean's own checker, 7 inexpressible.**

That third category is the finding I did not expect. An obligation can disappear for two opposite reasons. It can be *absorbed*, meaning Lean's type checker requires the same property somewhere else: the recursion obligation becomes the `decreasing_by` goal, the non-empty-sequence obligations become the proof argument to `List.head`. Or it can be *inexpressible*: `TOTAL_FUNCTION` obligations ask whether an invariant is defined everywhere, and every Lean function is total by construction, so the statement becomes `True` while nothing is verified. Where VDM says `100/0` is undefined, Lean says it is 0 and the question disappears with the answer.

Counting these together as "did not require a proof" would make the automation process meaningless. The evaluation will then show three columns, and the third is the Limitations chapter.

Two more numbers belong to this result. All seven inexpressible obligations are `TOTAL_FUNCTION`, 35% of the corpus. And three of the eight proved obligations are tautologies, where the specification's precondition literally states what the obligation requires, so `exact h` closes them. That leaves **five obligations with real content**: a satisfiability witness, a non-zero divisor, two subtype obligations and a postcondition. Four of the five closed with a single tactic: `omega`, `simp`, `linarith`.

The fifth was **false**. The subtype obligation for `Debit` failed because the function promised an `Account` while its precondition only required a positive amount, so a balance at the lower limit breaks the invariant. The obligation caught an actual specification bug. Both the old and the corrected versions are kept in the corpus.

That example is an evidence that the approach is worth something. It also shows a capability worth noting: the translated artefact lets obligations be **refuted**, not only proved. Lean disproves by proof just like QuickCheck disproves by searching for counterexamples.

One further anomaly is worth noting early. `NameLength: Account -> nat1` with body `len a.fullName` generates **no obligation at all**. `fullName` is `seq1 of char`, so VDMJ knows statically that its length is positive. In Lean that knowledge is gone and the fact has to be re-derived from the invariant. Where the *absorbed* column is Lean doing work VDM asked for, this is Lean requiring work VDM had already done in its type system, and the translator has to expect obligations VDMJ never generates.

## The subset

Full draft table with justifications in `SUBSET.pdf`. In summary: the functional core (basic types, records with invariants, sets, sequences, maps, optionals, quote types, explicit functions with pre/post and measures). Out: state and operations, VDM++/RT, implicit and polymorphic functions, higher-order values,`token`, the standard libraries, comprehensions with a type bind, and `let be st`.

The subset is defined on two levels: which constructs may appear in a specification, and which obligation kinds the translator will produce. They are not the same: a construct that is in scope can generate an obligation whose body contains one that is not.

## Questions for you

**For Peter.** Is this subset acceptable for an R&D project of this size? Anything you would add or remove? Is the three-category evaluation approach fine, or does it look like a way of excusing obligations that were not proved?

**For Nick.**
1. Isabelle is also a total logic, so vdm2isa should have met the `TOTAL_FUNCTION` obligations and the same problem. Do you know how were they handled there? This can decide whether "inexpressible" is a limitation of my encoding or of the whole work of translating VDM into a total logic.
2. Is `getCheckedExpression()` stable across obligation kinds? Any kinds where it returns something surprising, or `null` for reasons other than `isCheckable == false` and a type-check failure?
3. `FINITE_SET` obligations are expressed through an enumerating finite map. Is a translator expected to render that formula faithfully, or to recognise the pattern and discharge it in the target logic?

## Next

Phase 2, the Lean support library `Vdm/Prelude.lean`, then Phase 3, the generator, with M3 (generated Lean that compiles, every obligation present as a theorem) due late October. Code freeze and full draft late November, submission early December.
