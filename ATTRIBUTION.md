# Attribution

Parts of this project derive from **VDM_Toolkit** by Leo Freitas (https://github.com/leouk/VDM_Toolkit), used under the MIT License.
The full licence text is in `LICENSE-VDM_Toolkit`.

Everything copied comes from VDM_Toolkit commit `ef88c60`, taken on 22-09-2026.

## What is copied, and where it lives

All copied material is held under `reference/`, outside `src/`, and is **not compiled**. It is kept in the repository because it is the dictionary this translator is written against, and because the report must be able to point at it.

| Path | Upstream origin |
|---|---|
| `reference/tc-tr.mappings` | `vdm2isa/src/main/resources/tc-tr.mappings` (main) |
| `reference/tc-tr-development.mappings` | the same file on the `development` branch |
| `reference/vdm2isa-tr/` | `vdm2isa/src/main/java/vdm2isa/tr/` |
| `reference/vdm2isa-lex/` | `vdm2isa/src/main/java/vdm2isa/lex/` |
| `reference/vdm2isa-messages/` | `vdm2isa/src/main/java/vdm2isa/messages/` |
| `reference/vdm2isa-pog/` | `vdm2isa/src/main/java/vdm2isa/pog/` |
| `reference/*-mappings-todo.txt` | the five coverage ledgers of the same name |

## What is not copied

**No Java source under `src/main/java/vdm2lean/` derives from VDM_Toolkit.** The LN tree, the Lean target tree and the two VDMJ commands are written for this project.

## The one real derivation in the build

`src/main/resources/tc-ln.mappings` is an original file. Its **field lists** are read off `reference/tc-tr-development.mappings`, which is the only place that information is written down. The file's own header says so. No directive is copied: the package targets, the class names and the choice of which fields to read are specific to this translator, and every line was arrived at by iterating against `ClassMapper`'s diagnostics.

## Provenance in the history

- `ef88c60` — verbatim copy of the upstream files into this repository.
- `4cfaddf`, `c85d650` — mechanical package renames `vdm2isa` -> `vdm2lean`, including the ten package directives in the mappings file.
- Everything after `c85d650` is my own work: `git diff c85d650 HEAD` shows it exactly, and the later commit that moves the copies into `reference/` shows the retreat from the fork.
