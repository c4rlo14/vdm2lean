import Lean

/-!
# `Vdm.Attr` — the `vdm` simp set

Definitions in the prelude are tagged `@[vdm]`, and the proofs the translator emits unfold
them with `simp [vdm]`. When a generated proof fails, the fix is a lemma tagged here rather
than a change to the code generator (D9: prefer name-free tactics, so that generated proofs
do not age with Mathlib).
-/

register_simp_attr vdm
