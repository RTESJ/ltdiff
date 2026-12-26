# Merges from the OSGi specification project

The files under this directory come from the history of the OSGi
specification project, <https://github.com/osgi/osgi>, as of its `main`
branch at commit 8c7184dad43779668052afe5b29a2a201e527b52.  They are
test data for the three-way merge of ltdiff, which `OsgiMergeTest` runs.

## Licenses

The project releases its content under the Apache License, Version 2.0;
see `LICENSE` and `NOTICE`, copied from the project.  Each file keeps the
header it has in the project.  Most name the Apache License 2.0; those of
`e236cd050c_PoolEntry`, `cea4bbc5a3_Activator`, and
`cea4bbc5a3_FrameworkOperationsTestCase` are older and carry the OSGi
Alliance's copyright and disclaimer instead.  No file of a third party, such as those that
the OSGi Alliance distributed to its members under its member agreement,
is included.

## Cases

Each directory holds one file of one merge commit of the project:

* `base.java`, the file at the merge base of the commit's two parents,
* `local.java`, the file at its first parent,
* `remote.java`, the file at its second parent, and
* `expected.java`, the merge that lamerge is expected to make of them.

`cases.txt` lists the directories with the exit status that lamerge is
expected to return, the merge commit, and the path of the file in the
project.  The directory name begins with the abbreviated commit.  There
are three kinds of case:

* git merges the file cleanly: `expected.java` is git's merge, and
  lamerge must make the same text.  The last two cases of this kind in
  `cases.txt` are merges in which lamerge once put wrong tokens: the
  differencer matched a token to a different one of the base, and the
  merge dropped a renamed token as if it were deleted.
* git's merge conflicts, but lamerge merges the file: `expected.java` is
  the file of the merge commit, as committed.
* both conflict: `expected.java` is the merge with conflicts that lamerge
  made when the case was added, or after a change that improved it, with
  the labels `local`, `base`, and `remote`, so that a change of the merge
  shows.  The conflict of `1bd65c91a3_Deferred` holds whole methods since
  the ends of a difference no longer match the end of a moved method to
  another one.  `bdd9ce24d5_XmlDoclet`, at 19 KB larger than the others,
  was added for a difference that matched a base token twice, which put
  the layout of the base into a merged `} else`; its `local.java` has a
  syntax error as committed.  A token matches only under a parent of
  the same type, so after that error the methods `simplify` and
  `flatten` of `local.java` match nothing in the base, and the second
  conflict holds them whole on each side.

The cases were chosen from the 632 files that both parents of a merge
changed: files under 15 KB, of the project's own licenses, from as many
merges as possible, and with changes on both sides.
