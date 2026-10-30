# kDiffViewer

![kDiffViewer in the Dim appearance, showing the file tree and a syntax-highlighted unified diff](./docs/images/dim-screen.png)

kDiffViewer is a desktop viewer for macOS (and, experimentally, Linux) for the git diff of a branch and its working tree, built with Kotlin Multiplatform and Compose Desktop. It shows everything since the branch point, including uncommitted work, in a GitHub-like view, and lets you leave review comments that a coding agent can read and answer from the terminal.

## Features

- One diff of committed, staged, unstaged, and untracked changes against the branch point, in a unified or split view
- A file tree with a filter field that narrows it by path, and collapsible files with sticky headers
- Hidden context lines expand in place, and large diffs stream in as they load; files with 1,000 or more changed lines start collapsed
- Syntax highlighting for Kotlin, Ruby, Go, Rust, Swift, Python, Java, JavaScript (including JSX), TypeScript (including TSX), Markdown, JSON, YAML, HTML, CSS, XML, TOML, and shell scripts (Bash)
- Select and copy code from the diff without line numbers or `+`/`-` markers
- Review comments on lines or line ranges, with GitHub-style Markdown, that coding agents read and answer through the `kdv` command
- A rendered view of the changed blocks in Markdown files, per file, where comments work the same as in the raw diff
- System, Light, Dark, Dim, and Neon appearances

## Requirements

- macOS on Apple Silicon. Linux on x64 or arm64 is experimental (see [Linux](#linux))
- On macOS, macOS 26 or later for syntax highlighting, because the bundled grammar libraries are built for it
- git 2.36 or later at runtime (blobs are read through `git cat-file --batch-command`)
- To build: JDK 25 to run Gradle. The build and the bundled runtime use the JetBrains Runtime 25 toolchain, which Gradle downloads automatically when it is not installed; the custom title bar needs JBR. Homebrew's OpenJDK is not suitable for packaging because it links font libraries from Homebrew into the bundled runtime ([Compose issue #3107](https://github.com/JetBrains/compose-multiplatform/issues/3107))

## Install

There is no prebuilt release; build the app from source. The app bundles the `kdv` command.

### macOS

```sh
make install
```

This builds the app, replaces `/Applications/kDiffViewer.app` with it, and links `kdv` into `~/.local/bin`, which must be on your `PATH`. Run it again to update. Set `APPDIR` or `BINDIR` to install elsewhere, for example `make install BINDIR=/usr/local/bin`.

To install by hand instead, run `./gradlew :app:createDistributable`, copy `app/build/compose/binaries/main/app/kDiffViewer.app` to `/Applications`, then link `kdv` onto your `PATH`:

```sh
ln -s /Applications/kDiffViewer.app/Contents/app/resources/kdv ~/.local/bin/kdv
```

### Linux

Linux support is experimental. It exists mainly so the project can be built and tested in Linux environments such as CI and cloud development sandboxes; I develop and use kDiffViewer on macOS. It is built and tested in CI on Ubuntu 26.04 (x64) only, may break without notice, and may be dropped in the future.

Building the package needs `dpkg-deb` and `fakeroot`:

```sh
./gradlew :app:packageDeb
sudo apt install ./app/build/compose/binaries/main/deb/kdiffviewer_1.0.0_amd64.deb
```

The package installs the app under `/opt/kdiffviewer`, adds it to the desktop menu, and links `/usr/bin/kdv`. Without the package, `./gradlew :app:createDistributable` creates `app/build/compose/binaries/main/app/kDiffViewer`; link its `lib/app/resources/kdv` onto your `PATH`.

`kdv` finds the app next to itself. To start another copy, set `KDV_APP` to its launcher, for example `KDV_APP=/opt/kdiffviewer/bin/kDiffViewer`; on macOS, set it to the `.app` bundle.

## Usage

### Opening a repository

`kdv ./repo` opens a repository in kDiffViewer, and `kdv` with no argument opens the current directory. Bare words are commands (`thread`, `review`, `reload`, `windows`, `agent-guide`), so write relative paths as `./repo`. Run `kdv --help` for the full list. From the app, File ▸ Open… (<kbd>⌘</kbd><kbd>O</kbd>) opens a repository with a folder picker.

Any directory inside a repository shows the whole repository's diff. The diff does not reload by itself; press <kbd>⌘</kbd><kbd>R</kbd> or run `kdv reload` after changing files.

### Choosing the base

The diff shows everything since the branch point plus staged, unstaged, and untracked changes, like a pull request that also includes uncommitted work. The base is the merge-base of `HEAD` and the branch `origin/HEAD` points at (usually the repository's default branch, such as `origin/main`); without `origin/HEAD` it is `HEAD`, which shows only uncommitted changes. The toolbar shows the base next to the current branch.

Pass `--base <ref>` to compare against the merge-base with another ref, for example the parent of a stacked branch or a few commits back:

```sh
kdv ./ --base feature-a-base
kdv ./ --base HEAD~3
kdv ./ --base HEAD
```

`--base HEAD` shows only uncommitted changes.

The base can also be changed from the toolbar: click the base tag to open a popup that lists local and remote branches and accepts a typed revision.

## Reviewing with a coding agent

You review a coding agent's changes in the app the way you would review a pull request, and the agent reads and answers your comments from the terminal through the `kdv` command.

![A review thread in kDiffViewer with a comment on a line and a reply from a coding agent, a branch conversation above the review bar, and the bar with Approve and Send to Agent](./docs/images/agent-review.png)

To get started, install the `kdv-review` agent skill from this repository. It has the agent run `kdv agent-guide` and follow the instructions it prints, so `kdv` must be on your `PATH` (see [Install](#install)).

In Claude Code:

```
/plugin marketplace add mataku/kDiffViewer
/plugin install kdv@kdiffviewer
```

In Codex:

```sh
codex plugin marketplace add mataku/kDiffViewer --sparse .claude-plugin --sparse plugins/kdv
codex plugin add kdv@kdiffviewer
```

For other agents, with [skills](https://github.com/vercel-labs/skills):

```sh
npx skills add mataku/kDiffViewer
```

The skill does not grant itself any permissions, so your agent's usual permission rules apply to each `kdv` command. To let Claude Code run them without asking, add `"Bash(kdv *)"` to `permissions.allow` in your settings.

Without the skill, tell the agent to run `kdv agent-guide`, or put that instruction in the agent's instructions file. If you pasted the output of `kdv agent-guide` into an instructions file before, remove it after installing the skill so the agent follows the guide that matches your `kdv`.

A typical round looks like this:

```mermaid
sequenceDiagram
    actor You
    participant App as kDiffViewer
    participant Agent as Coding agent

    Agent->>Agent: Edit code
    Agent->>App: kdv review wait
    Note over Agent: Blocks until you send
    You->>App: Comment on lines (Start a review)
    You->>App: Send to Agent
    App-->>Agent: Comments
    Agent->>Agent: Address comments
    Agent->>App: kdv thread reply #lt;id#gt;
    Agent->>App: kdv thread resolve #lt;id#gt;
    Agent->>App: kdv review wait
    You->>App: Approve
    App-->>Agent: state: approved
```

### Leaving comments

Click the add-comment button next to a line to comment on it, or drag the button over several lines to comment on the range. Comment bodies render as GitHub-style Markdown: headings, emphasis, lists, task lists, block quotes, links, and code blocks, with fenced code in the bundled languages syntax-highlighted. Tables and images are not rendered. The composer has Write / Preview tabs; press <kbd>⌘</kbd><kbd>⇧</kbd><kbd>P</kbd> to switch between them.

Comments are kept in memory while the app runs and are not saved, so they are gone after the app quits. When quitting would lose a review, the app asks first.

### Markdown files

A Markdown file's header has a toggle between the raw diff and a rendered view. The rendered view shows only the blocks with changes, each marked with a bar. Unchanged blocks collapse into one row, and deleted lines show as a row with their count. Switch back to the raw diff to read deleted text or surrounding context.

Comment in the rendered view the same way: hover a block or a deleted-lines row and click the add-comment button, or drag it across rows of one hunk. A comment attaches to the block's source lines that the diff includes, so it appears in both views and agents read it with the same line numbers. Comments on lines with no rendered row appear at the top of the file. Find and text selection apply only to the raw diff.

### Sending comments to the agent

In the composer, Add single comment (<kbd>⌘</kbd><kbd>⇧</kbd><kbd>Return</kbd>) sends the comment to the agent right away, while Start a review (<kbd>⌘</kbd><kbd>Return</kbd>) keeps it pending, hidden from the agent, so you can collect several comments first. While comments are pending or an agent is waiting, a bar under the diff sends them with Send to Agent, optionally with a message, or tells the agent you are done with Approve.

A message sent with Send to Agent becomes a thread about the whole branch, so you can ask the agent what the branch does or why it took an approach, and its answer appears in the app. Conversation at the left of the bar opens these threads in a panel above it, and shows a dot when the agent answered while the panel was closed. A message sent with Approve stays a note to the agent and does not start a thread.

### The kdv command

A coding agent waits for your review with `kdv review wait`, which blocks until you send comments or approve. It reads threads with `kdv thread list`, answers one with `kdv thread reply`, and marks it done with `kdv thread resolve`; replies show up in the app. `kdv agent-guide` prints the full instructions for a coding agent; the `kdv-review` skill makes the agent read them.

## Keyboard shortcuts

The shortcuts below are for macOS. On Linux, <kbd>Ctrl</kbd> takes the place of <kbd>⌘</kbd>, <kbd>F9</kbd> hides or shows the sidebar, and only <kbd>Ctrl</kbd><kbd>Home</kbd> and <kbd>Ctrl</kbd><kbd>End</kbd> scroll to the top and bottom.

| Shortcut | Action |
| --- | --- |
| <kbd>⌘</kbd><kbd>O</kbd> | Open a repository |
| <kbd>⌘</kbd><kbd>R</kbd> | Reload the diff |
| <kbd>⌘</kbd><kbd>,</kbd> | Open Settings |
| <kbd>⌃</kbd><kbd>⌘</kbd><kbd>S</kbd> | Hide or show the sidebar |
| <kbd>⌘</kbd><kbd>C</kbd> | Copy the selected code or comment text |
| <kbd>⌘</kbd><kbd>↑</kbd> | Scroll to the top of the diff |
| <kbd>⌘</kbd><kbd>↓</kbd> | Scroll to the bottom of the diff |
| <kbd>⌘</kbd><kbd>Return</kbd> | In the composer: start a review, or save an edited comment |
| <kbd>⌘</kbd><kbd>⇧</kbd><kbd>Return</kbd> | In the composer: add a single comment |
| <kbd>⌘</kbd><kbd>⇧</kbd><kbd>P</kbd> | In the composer: switch between Write and Preview |
| <kbd>Esc</kbd> | In the composer: cancel. In the file tree filter: clear it. In the base popup: close it |
| <kbd>Return</kbd> | In the base popup: compare against the typed revision |
| <kbd>Return</kbd> or <kbd>Esc</kbd> | In the quit confirmation: cancel and keep the app open |

The scroll shortcuts do not apply while a text field or the comment preview has focus; there they keep their usual meaning.

Reload, the sidebar, scroll, and composer shortcuts can be changed under Settings ▸ Keyboard Shortcuts: click a shortcut and press the new combination, press <kbd>Delete</kbd> to remove it, or press <kbd>Esc</kbd> to cancel. A shortcut must include <kbd>⌘</kbd> or <kbd>⌃</kbd> (a function key alone is fine), and combinations another shortcut, a menu item, or macOS already uses are refused. Restore Defaults goes back to the defaults above.

## Settings

Settings… in the application menu (<kbd>⌘</kbd><kbd>,</kbd>) changes these, and every change applies immediately:

- Appearance: System, Light, Dark, Dim, or Neon
- Diff font family and size, and tab width (2, 4, or 8)
- File tree font size
- Copy on select (off by default)
- The git executable, when the one on `PATH` is not the one you want
- Keyboard shortcuts

Settings are stored in `~/Library/Application\ Support/kDiffViewer/settings.json`. Changed shortcuts are kept per platform, so one file can be shared between macOS and Linux:

```json
"shortcuts": {
  "macos": { "reload": "shift+cmd+r", "toggleSidebar": "ctrl+cmd+b" },
  "linux": { "reload": "ctrl+shift+r" }
}
```

An empty string removes a shortcut. Each entry is checked on its own; one that cannot be read, is refused, or collides with another falls back to its default, and Settings shows why on that shortcut's row. The main window's size and the file tree's width are saved on quit to `~/Library/Application\ Support/kDiffViewer/window-state.json`; delete it to go back to the defaults.

## Opening untrusted repositories

kDiffViewer runs git, and git reads the repository's own `.git/config` and `.gitattributes`, so a directory that was not cloned (a zip, a tarball, a copied `.git`, a nested submodule) can run commands through git's clean filters, exactly as `git status` would. kDiffViewer disables the fsmonitor hook and never runs external diff, textconv or hooks, but it cannot disable filters. Open such directories only after inspecting `.git/config` and `.gitattributes`.

## Development

Run the app from source:

```sh
./gradlew :app:run --args=/absolute/path/to/repo
./gradlew :app:run --args=..
./gradlew :app:run --args="/absolute/path/to/repo --base develop"
```

Gradle runs the app with `app/` as its working directory, so a relative path is resolved from there, not from where you ran `./gradlew`. `--args=..` opens this repository with its own name in the header, while `--args=./` shows the same diff under the name `app`.

`./gradlew check` runs all tests, and CI runs the same on pushes to develop and on pull requests.

## License

MIT
