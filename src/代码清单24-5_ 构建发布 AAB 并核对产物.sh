# bundle<Flavor><BuildType> 的任务名规律：dev/prod 与 debug/release 两两组合出四个任务，
# 这里点名 prodRelease——商店上传只认这一枚
./gradlew bundleProdRelease

# 产物核对：AAB 应落在 app/build/outputs/bundle/prodRelease/ 下，
# 默认名 app-prod-release.aab；ls 确认存在与大小（几 MB 量级，0 字节即构建异常）
ls -lh app/build/outputs/bundle/prodRelease/

# Windows 命令提示符下的等价核对写法：
# dir app\build\outputs\bundle\prodRelease\