# Zaped (Android)

Multi-module Android app: `:app`, `:core:auth`, `:core:theme`. Kotlin + Jetpack Compose, Hilt, Navigation 3.

# Codebase Navigation & Search Rules
- For codebase questions (how does X work, what calls Y, data flow through Z), ALWAYS run `graphify query "<question>"` (or `graphify path "<A>" "<B>"` / `graphify explain "<symbol>"`) BEFORE using built-in `grep` or file search tools.
- Only fall back to `grep`/file search for symbols, literals, or resources not answerable from the graph (e.g., strings inside layouts, build config values). Do not parse `graphify-out/graph.json` directly — use the CLI, which wraps it.

## graphify

This project has a knowledge graph at `graphify-out/` (god nodes, community structure, cross-file relationships). `graphify-out/graph.json` is committed, and a git post-commit hook auto-rebuilds it after every `git commit` (AST-only, no API cost).

For codebase questions, run `graphify query "<question>"` instead of grepping the whole repo. Use `graphify path "<A>" "<B>"` for relationships between symbols/modules and `graphify explain "<symbol>"` for a focused concept. These return a scoped subgraph — usually much smaller than raw grep output. Works for "how does X work?", "what calls Y?", "trace the data flow through Z".

Examples:
- `graphify query "how does login flow reach navigation"`
- `graphify path "HomeViewModel" "AuthRepositoryImpl"`
- `graphify explain "AuthState"`

Dirty `graphify-out/` files are expected after the hook or incremental updates; dirty graph files are not a reason to skip graphify. Only skip graphify if the task is about stale or incorrect graph output, or the user explicitly says not to use it.

For broad navigation, read `graphify-out/GRAPH_REPORT.md` (architecture overview, god nodes, suggested questions), or open `graphify-out/graph.html` in a browser.

After modifying code, the post-commit hook refreshes the graph automatically. If you modified code outside a commit (or the hook is not installed), run `graphify update .` to re-extract only changed files. Binary resources (`*.webp`) are excluded from the graph.

Requires the `graphify` CLI (`uv tool install graphifyy`, binary at `~/.local/bin/graphify`).
