# ltdiff

A difference viewer that compares Java and Scheme sources by their syntax
and other files by words.

## Building

    mvn package

builds `target/ltdiff-0.0.1-SNAPSHOT.jar`, which `bin/ltdiff` starts.

## Running

    bin/ltdiff [-language] [--title name] [base variant]

* `base variant`: two files, or two directories.  For directories, a tab
  opens for each file that differs; a file on one side only is compared
  with an empty file.  Without files, ltdiff asks for them.
* `-language`: `-java`, `-scheme`, `-word` or `-byte`; by default from the
  `.java` or `.scm` extension, else word.
* `--title`: the name for the tab instead of the file names.

As in a web browser, a tab can be dragged to another place in its row,
onto another ltdiff window, or out of the window into a new one; Ctrl+W
or its close button closes it.  ltdiff returns when its last window is
closed.  It runs with the `java` on the `PATH` (Java 17 or later), or with
`$LTDIFF_JAVA`.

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
