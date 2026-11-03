import Generated.Bank

theorem po2_by_hand :
  ∃ a : Account, (inv_Account a) ∧ (a.balance ≥ (-1000)) :=
  ⟨⟨['X'], 0, ∅⟩, by simp [vdm]⟩
