This submodule was originally created using:
```bash
git remote add coloredsigns-upstream https://github.com/SirBlobman/Colored-Signs.git
git fetch --no-tags coloredsigns-upstream
```
followed by
```bash
git subtree add --squash --prefix=bukkit-plugins/forked/Colored-Signs coloredsigns-upstream main
```
If you newly cloned the SuCraft repository, you can add the remote with the same `git remote add` + `git fetch` commands as above.

Updates can be merged with:
```bash
git fetch --no-tags coloredsigns-upstream
git subtree pull --prefix=bukkit-plugins/forked/Colored-Signs coloredsigns-upstream main --squash
```
