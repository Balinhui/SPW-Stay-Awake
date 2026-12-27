# 让 Salt Player for Windows 在播放时系统不会息屏

如果你的 Windows 系统设置了屏幕超时，但在播放音乐时想要一直让屏幕亮着，而你又不想频繁更改设置，那就试试这个插件吧！

启用插件后，如果处于播放状态，并且窗口处于桌面，Windows就不会息屏，暂停或关闭窗口后，Windows 就会遵守你的屏幕超时设置。

## 注意
此插件使用了win32 api，所以只能在 Windows 系统上启用。

对于非 Windows 系统，将不会有任何效果。

## 权限
插件通过使用`LIBRARY_READ`权限来寻找窗口。给予此权限能够帮助插件精准找到窗口。否则，如果桌面上存在其它`Java`窗口，就会将其它`Java`认定为播放窗口。

## 设置
可以通过设置启用或关闭对窗口的监听。插件通过对窗口的监听来决定是否启用息屏。如果关闭，则只会通过播放状态来决定是否息屏。
由于实现对窗口的监听是通过调用`FindWindow`这个 win32 函数，关闭后能减少系统调用，对于性能较低的设备会有些许性能提升。

## 构建
前置条件：
+ Java 25
+ Gradle 9.6.1

```powershell
git clone https://github.com/Balinhui/SPW-Stay-Awake.git
cd .\SPW-Stay-Awake\
.\gradlew.bat plugin
```
