# 逐参数交底（命令本体在下方，一整条不可拆行执行）：
# -genkeypair          生成一对密钥（私钥 + 自签证书），上传签名用的就是它
# -v                   过程信息照实打印，出错时能看到具体卡在哪一步
# -keystore            生成的密钥库文件名：upload-keystore.jks，落在当前目录
# -alias               密钥别名 upload：一个库里可存多把钥匙，别名是这一把的名字
# -keyalg RSA          算法选 RSA：现行发行渠道接受的非对称算法基线
# -keysize 2048        长度 2048 位：更长更安全但签名变慢，2048 是通行折中
# -validity 10000      有效期约 27 年：应用全生命周期都得能持续出更新包，
#                      直接分发场景下证书过期 = 无法再出更新包，有效期宁可给足
# -storetype PKCS12    密钥库格式用 PKCS12（跨工具可迁移），不沿用老旧的 JKS
#
# 回车后 keytool 会交互式询问口令与证书字段：口令即签名密码，只记在脑子里
# 和本地密码管理器里，绝不写进命令行历史、脚本或任何入库文件
keytool -genkeypair -v -keystore upload-keystore.jks -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000 -storetype PKCS12

# 生成完立即核对：文件在不在、体积对不对（几 KB 量级，0 字节说明生成失败）
ls -lh upload-keystore.jks