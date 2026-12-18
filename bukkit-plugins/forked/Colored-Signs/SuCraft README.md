This submodule was originally created using:
```bash
git remote add coloredsigns-upstream https://github.com/SirBlobman/Colored-Signs.git
git fetch --no-tags coloredsigns-upstream
git subtree add --squash --prefix=bukkit-plugins/forked/Colored-Signs coloredsigns-upstream main
```
Updates can be merged with:
```bash
git fetch --no-tags coloredsigns-upstream
git subtree pull --prefix=bukkit-plugins/forked/Colored-Signs coloredsigns-upstream main --squash
```
