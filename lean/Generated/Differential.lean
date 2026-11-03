import Generated.Bank

#guard Instalment 100 4 = 25
#guard CardShare 1 4 = (1 : Rat) / 4
#guard Shortfall 3 5 = -2
#guard Rounded ((5 : Rat) / 2) = 2
#guard Rounded ((-5 : Rat) / 2) = -3
#guard Fee .ACTIVE = 2
#guard NameLength ⟨['A', 'B'], 0, ∅⟩ = 2
#guard Debit ⟨['A'], 10, ∅⟩ 3 = ⟨['A'], 7, ∅⟩
