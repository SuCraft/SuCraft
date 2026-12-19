This submodule was originally created using:
```bash
git remote add lwcx-upstream https://github.com/pop4959/LWCX.git
git fetch --no-tags lwcx-upstream
```
followed by
```bash
git subtree add --squash --prefix=bukkit-plugins/forked/LWCX lwcx-upstream paper
```
If you newly cloned the SuCraft repository, you can add the remote with the same `git remote add` + `git fetch` commands as above.

Updates can be merged with:
```bash
git fetch --no-tags lwcx-upstream
git subtree pull --prefix=bukkit-plugins/forked/LWCX lwcx-upstream paper --squash
```
