# 前置：从 bundletool 的 GitHub Releases 页下载 jar 放到命令执行目录，
# 下文统一以 bundletool.jar 指代（版本自取最新，命令形态长期稳定）

# 第一步：由 AAB 生成 .apks——按各设备的屏幕密度与 ABI 拆好的 APK 集合档案；
# 本例的 AAB 已按清单 24-4 挂上传签名，此处无须再传任何签名参数
java -jar bundletool.jar build-apks \
  --bundle=app/build/outputs/bundle/prodRelease/app-prod-release.aab \
  --output=bookshelf.apks

# 第二步：报各密度档位的下载体积——对齐商店实际下发的压缩基准，
# 上传前就能看到低端小屏用户要下多大，而不是等上架后从数据里猜
java -jar bundletool.jar get-size total --apks=bookshelf.apks

# 第三步：装机冒烟——自动识别当前连接的设备，挑出与之匹配的 APK 组合并安装；
# 多台设备同时在线时，用 --device-id=<serial-id> 点名目标（ adb devices 可查 serial-id）
java -jar bundletool.jar install-apks --apks=bookshelf.apks