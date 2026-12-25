# 符號 單獨唸 例詞 (字) 圖片
T='''ㄅ 玻 爸爸 爸 1f468-1f3fb
ㄆ 坡 葡萄 葡 1f347
ㄇ 摸 貓咪 貓 1f431
ㄈ 佛 飛機 飛 2708-fe0f
ㄉ 得 大象 大 1f418
ㄊ 特 兔子 兔 1f430
ㄋ 訥 牛奶 牛 1f95b
ㄌ 勒 老虎 老 1f42f
ㄍ 哥 鴿子 鴿 1f54a-fe0f
ㄎ 科 咖啡 咖 2615
ㄏ 喝 河馬 河 1f99b
ㄐ 機 小雞 雞 1f425
ㄑ 七 氣球 氣 1f388
ㄒ 西 西瓜 西 1f349
ㄓ 知 蜘蛛 蜘 1f577-fe0f
ㄔ 吃 車子 車 1f697
ㄕ 詩 獅子 獅 1f981
ㄖ 日 熱狗 熱 1f32d
ㄗ 資 嘴巴 嘴 1f444
ㄘ 疵 草莓 草 1f353
ㄙ 絲 雨傘 傘 2602-fe0f
ㄧ 衣 衣服 衣 1f455
ㄨ 烏 烏龜 烏 1f422
ㄩ 迂 小魚 魚 1f41f
ㄚ 啊 阿公 阿 1f474-1f3fb
ㄛ 喔 公雞喔喔叫 喔 1f413
ㄜ 鵝 天鵝 鵝 1f9a2
ㄝ 欸 椰子 椰 1f965
ㄞ 哀 愛心 愛 2764-fe0f
ㄟ 誒 杯子 杯 1f964
ㄠ 凹 書包 包 1f392
ㄡ 歐 海鷗 鷗 gull
ㄢ 安 飯 飯 1f35a
ㄣ 恩 門 門 1f6aa
ㄤ 骯 小羊 羊 1f411
ㄥ 鞥 燈 燈 1f4a1
ㄦ 兒 耳朵 耳 1f442-1f3fb'''
S=[l.split() for l in T.splitlines()]
import hashlib
def key(t): return hashlib.md5(t.encode()).hexdigest()[:16]
V='/home/claude/jerry6983/zhuyinquest/app/src/main/assets/voice/'
