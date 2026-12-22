# ltdiff

A difference viewer that compares Java, Scheme, and Meson sources by their
syntax, C by its tokens, and other files by words.

## Building

    mvn package

builds `target/ltdiff-0.0.1-SNAPSHOT.jar`, which `bin/ltdiff` starts.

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
