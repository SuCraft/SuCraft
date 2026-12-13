This submodule was originally created using:
```bash
git remote add coreprotect-upstream https://github.com/PlayPro/CoreProtect.git
git fetch --no-tags coreprotect-upstream
git subtree add --squash --prefix=bukkit-plugins/forked/CoreProtect coreprotect-upstream master
```
Updates can be merged with:
```bash
git fetch --no-tags coreprotect-upstream
git subtree pull --prefix=bukkit-plugins/forked/CoreProtect coreprotect-upstream master --squash
```
