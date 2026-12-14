# Spatial LFS Demo

Android Spatial 示例工程。应用启动后读取 `app/src/main/assets/sample_cube.glb`，在主界面显示这份 Git LFS 资产是已经还原的 glTF Binary，还是仍停留在指针文件。

## 界面判定

- 文件以 `version https://git-lfs.github.com/spec/v1` 开头：显示 `FAIL: LFS Pointer File Detected (NOT restored)`，并给出实际字节数。
- 文件头为 `glTF`，且字节数、SHA-256 与工程内常量一致：显示 `PASS: LFS Binary Restored`、字节数、MB，以及 SHA-256 前 16 位。
- 其余情况：显示 `FAIL: Size/Hash Mismatch`。

## 推送到 GitHub 私有仓库

解压后进入工程根目录。先把私有仓库地址配成 `origin`，再执行下面 6 条命令。`git lfs ls-files` 应列出 `app/src/main/assets/sample_cube.glb`。

```sh
git init
git lfs install
git add .
git lfs ls-files
git commit -m "init"
git push -u origin main
```
