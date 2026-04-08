# RunWithTerminal

RunWithTerminal 是一个面向 Windows 的命令行工具，用来把命令发送到新的 Windows Terminal 标签页中执行。

项目当前使用 `GraalVM Native Image` 构建为原生 `exe`，最终用户运行成品时不需要额外安装 Java。

## 功能概览

- 在新的 Windows Terminal 标签页中执行命令
- 支持命令行参数覆盖默认配置
- 支持自动探测 `wt.exe`，也支持手动指定终端路径
- 支持生成原生 `exe` 与便携分发包

## 使用方式

推荐语法：

```powershell
rwt run -- java -jar server.jar
rwt run -- npm run dev
rwt run --close-policy auto-close --working-dir C:\apps --window-mode new-window -- java -jar server.jar --nogui
```

查看帮助：

```powershell
rwt help
rwt run --help
rwt config --help
```

## 命令说明

`rwt run` 支持的主要选项：

- `--close-policy keep-open|auto-close`
- `--working-dir <path>`
- `--window-mode existing-window-tab|new-window`
- `--terminal-path <path>`

说明：

- `--` 用于分隔 RunWithTerminal 自己的参数和实际要执行的命令
- 不再支持把整条命令写成一个带双引号的单参数
- `existing-window-tab` 表示优先复用现有 Windows Terminal 窗口并新建标签页
- `new-window` 表示直接创建新的 Windows Terminal 窗口

## 配置文件

默认配置文件位置：

```text
%APPDATA%\RunWithTerminal\config.yml
```

可以通过下面的命令查看配置文件路径：

```powershell
rwt config path
```

可以通过下面的命令查看当前生效配置：

```powershell
rwt config show
```

## 构建要求

- Windows
- GraalVM JDK 21
- `native-image` 已安装，并且可由当前 Gradle 使用的 GraalVM 工具链访问

如果你的 GraalVM 没有自带 Native Image，可以先执行：

```powershell
gu install native-image
```

建议让 Gradle 运行在 GraalVM JDK 21 上，例如正确设置 `JAVA_HOME`。

## 构建命令

运行测试：

```powershell
.\gradlew.bat :app:test
```

构建原生可执行文件：

```powershell
.\gradlew.bat :app:nativeCompile
```

构建便携分发包：

```powershell
.\gradlew.bat :app:nativePortableZip
```

如果只是做常规编译与测试校验，也可以使用：

```powershell
.\gradlew.bat :app:build
```

## 构建产物

- 原生可执行文件：`app/build/native/nativeCompile/RunWithTerminal.exe`
- 便携目录：`app/build/native/portable/`
- 便携压缩包：`app/build/distributions/RunWithTerminal-1.0.0-native-portable.zip`

便携目录中包含：

- `RunWithTerminal.exe`
- `runwithterminal.bat`
- `rwt.bat`

其中两个批处理脚本会保留调用者当前工作目录，并将参数转发给原生可执行文件。

## 适用场景

- 从脚本、批处理或命令行中快速把任务丢到新的 Windows Terminal 标签页
- 为本地开发命令提供统一入口
- 在保留当前工作目录语义的前提下，简化对 `wt.exe` 的调用
