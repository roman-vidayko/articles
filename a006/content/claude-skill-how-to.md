# What is a Claude Skill and How to Build One?

Each skill centers on a SKILL.md file with step-by-step guidance for Claude, plus optional templates, examples, or checklists.

Each skill centers on a SKILL.md file with step-by-step guidance for Claude, plus optional templates, examples, or checklists.

When you send a prompt, Claude scans your skills' names and descriptions. On a match, it loads the skill and applies the rules automatically, keeping everyday chats free of extra setup.

```mermaid
---
title: AI Skill Discovery and Execution Workflow
---
flowchart LR
    A[Your Prompt] --> B{Matches a Skill?}
    B -- No --> C[Standard Chat]
    B -- Yes --> D[Open SKILL.md]
    D --> E{Need Templates?}
    E -- Yes --> F[Load assets / scripts]
    E -- No --> G[Apply Rules & Reply]
    F --> G
```
## How to Build Your Own Skill
No coding required, just a text editor and clear instructions.
### 1. Pick One Everyday Routine
Focus on one repeatable job rather than bundling unrelated tasks. A skill for refining email drafts triggers more reliably than a broad "writing helper."

### 2. Create the Skill Folder
Make a folder named for the task, such as refine-email/, and put SKILL.md inside. Add an assets/ subfolder if you have reusable templates, sample drafts, or sign-off blocks.

### 3. Add Trigger Cues at the Top
Start SKILL.md with YAML frontmatter containing a name and description. Claude uses the description to decide when to load the skill, so include natural phrases like "polish this email," "make this sound friendlier," or "tighten up this draft."

### 4. Write Clear Instructions and Test the Skill

Below the frontmatter, spell out how Claude should handle the task across four areas:
- **Define the tone**: State the voice you want, such as warm and polite or short and direct, instead of vague asks like "make it better."
- **Set clear boundaries**: List facts that must stay intact (names, dates, amounts, specific requests) and filler you want cut (wordy intros, extra apologies).
- **Specify the format**: Define layout choices, such as adding a subject line, keeping paragraphs brief, or using bullets for action items.
- **Include examples**: Pair a rough draft with your ideal result so Claude sees the exact editing bar you expect.

Drop the folder into Claude's skills directory or upload it in settings. Run a few real prompts and tweak the rules if the output misses the mark.

**Example:** https://github.com/roman-vidayko/articles/blob/main/a006/content/refine-email/SKILL.md

**Original article:** https://github.com/roman-vidayko/articles/blob/main/a006/content/claude-skill-how-to.md