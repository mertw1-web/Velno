# Minecraft Nexus — Development Rulebook

This file is the permanent development rulebook for every AI model working on this project.

## Project

Minecraft Nexus is an original, open-source Minecraft launcher for Android and Windows.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the architecture and [docs/ROADMAP.md](docs/ROADMAP.md) for the development roadmap.

## Design

- Original branding.
- Purple-to-blue gradient: `#6C5CE7` → `#0984E3`.
- Modern, clean interface.
- Responsive desktop and mobile layouts.

## Development rules

1. Always inspect existing files before editing.
2. Never overwrite working code without a reason.
3. Keep Android and Windows components modular.
4. Maintain consistent naming conventions.
5. Document important architectural decisions.
6. Never invent test results.
7. Never claim a feature works without verification.
8. Never expose API keys, passwords or credentials.
9. Never execute destructive commands without explicit approval.
10. Use Git checkpoints when available.
11. Do not modify unrelated files.
12. Keep all project documentation updated.

## AI collaboration

| Model | Role |
| --- | --- |
| GPT Astra | Architecture and planning |
| Claude Haiku 5.5 | Primary implementation |
| DeepSeek V4.1 Flash 1017 | Debugging and code review |
| Grok 4.6 | Alternative approaches and critical review |
| GLM | Testing strategy and independent review |
| Luna | UI/UX and usability review |

- Only one model should implement changes at a time.
- Reviewers should be read-only unless explicitly authorized.

## Before each major implementation

- Explain the intended changes.
- Identify affected files.
- Identify risks.
- Request approval when necessary.

Do not start implementing the complete launcher until the architecture and first prototype are approved.
