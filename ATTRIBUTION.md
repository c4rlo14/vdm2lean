# Attribution

Parts of this project derive from **VDM_Toolkit** by Leo Freitas (https://github.com/leouk/VDM_Toolkit), used under the MIT License.
The full licence text is in `LICENSE-VDM_Toolkit`.

Copied from VDM_Toolkit commit `ef88c60`, 22-09-2026:

- `src/main/java/vdm2lean/**` from `vdm2isa/src/main/java/vdm2isa/**`
- `src/main/resources/tc-tr.mappings`
- `src/main/resources/*-mappings-todo.txt`

The copy is commit `ef88c60` of this repository, verbatim.
Commits `4cfaddf` and `c85d650` are mechanical package renames.
Everything after `c85d650` is my own work; `git diff c85d650 HEAD` shows it exactly.

The Isabelle back end (`translate() : String`, the `Isa*` templates and token set) is replaced by a Lean target AST; see chapter 6 of the report.