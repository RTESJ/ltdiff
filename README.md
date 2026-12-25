# ltdiff

A difference viewer that compares Java, Scheme, and Meson sources by their
syntax, C by its tokens, and other files by words.

## Building

    mvn package

builds `target/ltdiff-0.0.1-SNAPSHOT.jar`, which `bin/ltdiff` starts,
and the distribution `target/ltdiff-0.0.1-SNAPSHOT.tar.gz`.  It unpacks
into `ltdiff`, with the scripts in `bin`, the jar as `lib/ltdiff.jar`,
and the manual page in `man`:

    tar xzf target/ltdiff-0.0.1-SNAPSHOT.tar.gz -C /opt
    /opt/ltdiff/bin/ltdiff
    man -M /opt/ltdiff/man ltdiff

The scripts take the jar from `lib` beside them, or else from `target`.
Before packing, `mvn package` runs the tests in `src/test/java`;
`-DskipTests` leaves them out.

## Running

    bin/ltdiff [--language=name] [--title=name] [base variant]

* `base variant`: two files, or two directories.  For directories, a tab
  opens for each file that differs; a file on one side only is compared
  with an empty file.  Without files, ltdiff opens an empty window, and
  its folder button chooses files or directories to compare in new tabs.
* `--language`: `java`, `c`, `scheme`, `meson`, `word`, or `byte`; by
  default from the `.java`, `.c`/`.h`, or `.scm` extension or the
  `meson.build`, `meson.options`, or `meson_options.txt` name, else word.  Java and
  Scheme find renamings with a symbol table.  C is compared token by
  token, without expanding the preprocessor, and a renaming is a name that
  consistently changed into another one, where the old name is gone or the
  new one was not used before.  Meson is parsed, so that `if` … `endif`
  and `foreach` … `endforeach` are matched as pairs, as brackets are, and
  finds renamings as C does.
* `--title`: the name for the tab instead of the file names.

As in a web browser, a tab can be dragged to another place in its row,
onto another ltdiff window, or out of the window into a new one; Ctrl+W
or its close button closes it.  ltdiff returns when its last window is
closed.  It runs with the `java` on the `PATH` (Java 17 or later), or with
`$LTDIFF_JAVA`.

The highlight colors are set with the colors button and kept in
`~/.ltdiff`, a Lisp S-expression:

    (ltdiff-configuration
      (highlight
        (add (color #x99ccff))
        (delete (color orange))))

The manual page describes the window, the colors, the keys,
and the three-way merge:

    man -l man/man1/ltdiff.1

## As a git difftool

In `~/.gitconfig`:

    [difftool "ltdiff"]
        cmd = /path/to/ltdiff/bin/ltdiff --title \"$MERGED\" \"$LOCAL\" \"$REMOTE\"
        trustExitCode = false
    [alias]
        ltdiff = difftool --dir-diff --tool=ltdiff

Then

* `git ltdiff [commit...]` opens a tab for each changed file at once;
* `git difftool --tool=ltdiff [commit...]` opens one window after the
  other, as kdiff3 does.

## Merging from the command line

    bin/lamerge [--language=name] [--path=name] [--marker-size=n]
                [-L local-label [-L base-label [-L remote-label]]]
                base local remote [merged]

merges the changes from `base` to `local` with those from `base` to
`remote`, and writes the result to `merged`, or to standard output.  The
language comes from `--language`, or else from the name of `--path`, of
`merged`, or of the three inputs, as for ltdiff.  A place where the
changes conflict holds both, and the base between them, marked as git
marks a conflict in its diff3 style.  The markers are `--marker-size`
characters long, 7 by default; the `-L` options label them in the order
of `git merge-file`, and the file names label them by default.  Unlike
git's, a conflict begins and ends with the tokens that conflict, not
with whole lines.  The exit status is 0 without conflicts, 1 with
conflicts, and 2 without a merge, which leaves `merged` as it was.

### As a git merge driver

`bin/lamerge-driver` lets git merge with lamerge during `git merge`,
`git rebase`, and `git cherry-pick` themselves.  In `~/.gitconfig` or
`.git/config`:

    [merge "lamerge"]
        name = language-aware merge of ltdiff
        driver = /path/to/ltdiff/bin/lamerge-driver %O %A %B %P %L %S %X %Y

and in `.gitattributes`, or `.git/info/attributes` to keep it to
yourself:

    *.java merge=lamerge
    *.c    merge=lamerge
    *.h    merge=lamerge

git then calls lamerge for each such file that both sides changed.  A
merge without conflicts is taken; one with conflicts leaves the file
unmerged, holding the conflicts of lamerge, labelled as git labels its
own.  Where lamerge cannot merge, or cannot run, the driver merges the
file by lines with `git merge-file`, as git would.  Each file starts a
Java virtual machine and parses three versions, so a merge takes a few
seconds per file.

### As a git mergetool

In `~/.gitconfig`:

    [mergetool "lamerge"]
        cmd = /path/to/ltdiff/bin/lamerge \"$BASE\" \"$LOCAL\" \"$REMOTE\" \"$MERGED\"
        trustExitCode = true

Then `git mergetool --tool=lamerge` takes each merge that lamerge
completes without conflicts.  For one with conflicts, git reports that
the merge failed and keeps its own conflicted file.

## With Eclipse

Eclipse can use ltdiff in two ways: inside its compare editor, through
the plug-in in `eltdiff`, and as an external diff and merge tool of
EGit, through the scripts in `bin`.

### In the compare editor

The plug-in offers ltdiff as a viewer of the compare editor for `.java`,
`.c`, `.h`, `.scm`, `meson.build`, and `meson.options` files.  It is a
sketch: it shows the difference of the two sides but neither edits nor
saves, and it ignores the ancestor of a three-way comparison.

To build it, copy the jar into the plug-in:

    mvn package
    mkdir -p eltdiff/lib
    cp target/ltdiff-0.0.1-SNAPSHOT.jar eltdiff/lib/ltdiff.jar

then import `eltdiff` into Eclipse as an existing project, and export it
with File > Export > Plug-in Development > Deployable plug-ins and
fragments, into the `dropins` folder of the Eclipse installation, and
restart Eclipse.  Help > About Eclipse IDE > Installation Details >
Plug-ins then lists "ltdiff compare viewer".  The plug-in carries its
own copy of the jar: after rebuilding ltdiff, copy the jar and export
the plug-in again.

Any comparison of such files, from Compare With or from the Git views,
can then show ltdiff.  Where another viewer is the default, as the Java
viewer is for `.java` files, the Switch Compare Viewer menu at the top
right of the comparison switches to ltdiff.  The viewer embeds the
Swing panels of ltdiff through SWT_AWT, which needs X11; under Wayland,
Eclipse must run with `GDK_BACKEND=x11`.

### As external tools of EGit

EGit can run ltdiff and lamerge in place of its own compare and merge
editors.  Define the tools in `~/.gitconfig` as for git, above, and
name them as the tools of git:

    [diff]
        tool = ltdiff
    [merge]
        tool = lamerge

Then, in Window > Preferences > Version Control (Team) > Git >
Diff/Merge, choose "External, use git configuration" both as the diff
tool and as the merge tool.  "Use external tool if configured by git or
product" instead takes a tool only where `.gitattributes` names one,
with an attribute of EGit's own:

    *.java difftool=ltdiff mergetool=lamerge

Compare With then opens ltdiff in its own window, and Team > Merge Tool
on a file with conflicts runs lamerge on the base, ours, and theirs.
Eclipse waits for lamerge, a few seconds per file.  As in git,
`trustExitCode = true` matters, but EGit treats the exit status
differently:

* status 0: the file holds the merge, and EGit adds it to the index if
  "Add external merged file to the index" is set;
* status 1: the file holds the conflicts of lamerge, which replace
  those of EGit; EGit logs a warning and leaves the file unmerged;
* status 2: the file keeps the conflicts of EGit, and stays unmerged.

Without `trustExitCode`, EGit would take a file with conflicts as
merged, since lamerge has changed it.  As git does with
`mergetool.keepBackup`, EGit keeps the file before the merge as
`.orig`.

lamerge-driver does not help in Eclipse: EGit merges with JGit, which
knows only the merge attributes `binary`, `union`, and `-merge`, and
merges every other file by lines, ignoring the drivers of the git
configuration.  A merge, rebase, or cherry-pick that should use lamerge
must run in git itself, for example in a terminal; Team > Merge Tool
then works on what remains.
