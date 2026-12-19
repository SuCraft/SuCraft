This submodule was originally created using:
```bash
git remote add permissionsbukkit-upstream https://github.com/SpaceManiac/PermissionsBukkit.git
git fetch --no-tags permissionsbukkit-upstream
```
followed by
```bash
git subtree add --squash --prefix=bukkit-plugins/forked/PermissionsBukkit permissionsbukkit-upstream master
```
If you newly cloned the SuCraft repository, you can add the remote with the same `git remote add` + `git fetch` commands as above.
