package com.lightweight.daiji.data

import com.lightweight.daiji.model.HighSchoolSubject
import com.lightweight.daiji.model.QuizQuestion

/**
 * 台灣 108 課綱高中 9 科精選核心離線題庫（每科 5 題，共 45 題）。
 */
object QuestionBankData {

    val questions: List<QuizQuestion> = listOf(
        // ==================== 國文 (5) ====================
        QuizQuestion(
            id = "zh-01",
            subject = HighSchoolSubject.CHINESE,
            unit = "古文十五",
            concept = "《赤壁賦》文意與主客問答",
            prompt = "蘇軾《赤壁賦》中，以「蓋將自其變者而觀之，則天地曾不能以一瞬；自其不變者而觀之，則物與我皆無盡也」回應客之悲嘆，此段主要蘊含何種人生觀？",
            options = listOf(
                "及時行樂、逃避現實的享樂主義",
                "超脫物我對立、以豁達心境看待宇宙消長",
                "感嘆人生苦短、功業未竟的無奈",
                "強調人定勝天、積極入世建功立業"
            ),
            correctIndex = 1,
            explanation = "蘇軾借水與月說明萬物「變」與「不變」是一體兩面：從不變的角度看，萬物與人皆與宇宙同存而無窮盡，藉此化解人生短促的哀愁，展現超脫豁達的哲思。"
        ),
        QuizQuestion(
            id = "zh-02",
            subject = HighSchoolSubject.CHINESE,
            unit = "古文十五",
            concept = "《師說》句式與詞類活用",
            prompt = "韓愈《師說》：「吾師道也，夫庸知其年之先後生於吾乎？」句中「師」字與下列何者詞性及用法最相近？",
            options = listOf(
                "古之學者必有「師」",
                "惑而不從「師」，其為惑也終不解矣",
                "於其身也，則恥「師」焉",
                "巫醫樂「師」百工之人，不恥相師"
            ),
            correctIndex = 2,
            explanation = "題幹「吾師道也」的「師」為名詞轉品作動詞，意為「學習、效法」。(C)「恥師焉」的「師」同樣作動詞「從師學習」；其餘皆為名詞「老師／專業人士」。"
        ),
        QuizQuestion(
            id = "zh-03",
            subject = HighSchoolSubject.CHINESE,
            unit = "修辭與應用文",
            concept = "借代修辭辨識",
            prompt = "下列詩句中，何者「沒有」使用借代修辭？",
            options = listOf(
                "何以解憂，唯有杜康",
                "朱門酒肉臭，路有凍死骨",
                "孤帆遠影碧山盡，唯見長江天際流",
                "春風又綠江南岸，明月何時照我還"
            ),
            correctIndex = 3,
            explanation = "(A)「杜康」借代酒；(B)「朱門」借代富貴人家；(C)「孤帆」借代船隻。(D)「綠」字為形容詞轉品作動詞（使……變綠），並未使用借代。"
        ),
        QuizQuestion(
            id = "zh-04",
            subject = HighSchoolSubject.CHINESE,
            unit = "國學常識",
            concept = "先秦諸子思想配對",
            prompt = "關於先秦諸子核心主張的配對，下列何者完全正確？",
            options = listOf(
                "墨子：兼愛非攻、尚賢節用",
                "韓非子：無為而治、小國寡民",
                "荀子：性善論、推恩保民",
                "莊子：明法審令、法術勢並重"
            ),
            correctIndex = 0,
            explanation = "(A)正確。(B)無為而治為老子（道家）；(C)性善論為孟子，荀子主張性惡與隆禮重法；(D)法術勢並重為韓非子（法家），莊子屬道家。"
        ),
        QuizQuestion(
            id = "zh-05",
            subject = HighSchoolSubject.CHINESE,
            unit = "字音字形與成語",
            concept = "常見誤用成語辨析",
            prompt = "下列文句中，成語使用最恰當的是哪一項？",
            options = listOf(
                "這座老車站承載三代人記憶，如今已成為「明日黃花」，每日遊客絡繹不絕。",
                "他在辯論賽中「首鼠兩端」、立場堅定，贏得評審一致好評。",
                "面對突如其來的實驗失敗，團隊成員不推諉責任，反而「集思廣益」找出癥結。",
                "這家巷口小店餐點美味，但因巷道狹窄，每天「門可羅雀」，一位難求。"
            ),
            correctIndex = 2,
            explanation = "(A)「明日黃花」比喻過時事物，與遊客絡繹不絕矛盾；(B)「首鼠兩端」形容猶豫不決；(D)「門可羅雀」形容冷清無人。(C)「集思廣益」指匯集眾人智慧以收更大效益，使用正確。"
        ),

        // ==================== 英文 (5) ====================
        QuizQuestion(
            id = "en-01",
            subject = HighSchoolSubject.ENGLISH,
            unit = "核心文法",
            concept = "分詞構句（主被動判斷）",
            prompt = "______ from the top of Taipei 101, the city looks like a glittering ocean of lights at night.",
            options = listOf(
                "Seeing",
                "Seen",
                "To see",
                "Having seen"
            ),
            correctIndex = 1,
            explanation = "主要子句主詞是 the city，城市是「被看見」而非主動看，因此分詞構句需用過去分詞 Seen（原句為 When the city is seen from...）。"
        ),
        QuizQuestion(
            id = "en-02",
            subject = HighSchoolSubject.ENGLISH,
            unit = "核心文法",
            concept = "假設語氣（與過去事實相反）",
            prompt = "If Ryan ______ earlier yesterday, he would not have missed the last train home.",
            options = listOf(
                "leaves",
                "left",
                "had left",
                "would leave"
            ),
            correctIndex = 2,
            explanation = "由 yesterday 與主要子句 would not have missed 可知為「與過去事實相反」的假設語氣，If 子句動詞需使用過去完成式 had + p.p.，故選 had left。"
        ),
        QuizQuestion(
            id = "en-03",
            subject = HighSchoolSubject.ENGLISH,
            unit = "高頻字彙",
            concept = "學測核心動詞辨析",
            prompt = "Regular exercise and sufficient sleep can greatly ______ students' concentration during long exam weeks.",
            options = listOf(
                "enhance",
                "abolish",
                "hesitate",
                "neglect"
            ),
            correctIndex = 0,
            explanation = "enhance 意為「提升、增強」，符合語意（規律運動與充足睡眠可大幅提升專注力）。abolish（廢除）、hesitate（猶豫）、neglect（忽略）皆不合句意。"
        ),
        QuizQuestion(
            id = "en-04",
            subject = HighSchoolSubject.ENGLISH,
            unit = "核心文法",
            concept = "關係代名詞與介系詞",
            prompt = "The library in ______ we spent the whole weekend preparing for finals is being renovated.",
            options = listOf(
                "that",
                "where",
                "which",
                "what"
            ),
            correctIndex = 2,
            explanation = "介系詞 in 後方不可接 that 或 where，需接關係代名詞 which（in which = where），先行詞為 The library。"
        ),
        QuizQuestion(
            id = "en-05",
            subject = HighSchoolSubject.ENGLISH,
            unit = "句型倒裝",
            concept = "否定副詞放句首倒裝",
            prompt = "Not only ______ the math contest, but she also broke the school record.",
            options = listOf(
                "she won",
                "did she win",
                "she did win",
                "won she"
            ),
            correctIndex = 1,
            explanation = "否定副詞片語 Not only 置於句首時，該子句須倒裝成疑問句語序（助動詞 + 主詞 + 原形動詞），故選 did she win。"
        ),

        // ==================== 數學 (5) ====================
        QuizQuestion(
            id = "ma-01",
            subject = HighSchoolSubject.MATH,
            unit = "指對數",
            concept = "對數運算與換底性質",
            prompt = "已知 log₂ 3 = a，log₃ 5 = b，則 log₂ 15 可表示為下列何者？",
            options = listOf(
                "a + b",
                "a + ab",
                "ab",
                "a + b + 1"
            ),
            correctIndex = 1,
            explanation = "log₂ 15 = log₂(3 × 5) = log₂ 3 + log₂ 5。由換底公式 log₂ 5 = (log₂ 3)(log₃ 5) = ab，因此 log₂ 15 = a + ab。"
        ),
        QuizQuestion(
            id = "ma-02",
            subject = HighSchoolSubject.MATH,
            unit = "數列與級數",
            concept = "等比數列與前 n 項和",
            prompt = "一等比數列首項 a₁ = 3，公比 r = 2，則此數列前 6 項的和 S₆ 為多少？",
            options = listOf(
                "93",
                "186",
                "189",
                "192"
            ),
            correctIndex = 2,
            explanation = "等比級數和公式 Sₙ = a₁(rⁿ - 1)/(r - 1)。代入得 S₆ = 3 × (2⁶ - 1)/(2 - 1) = 3 × (64 - 1) = 3 × 63 = 189。"
        ),
        QuizQuestion(
            id = "ma-03",
            subject = HighSchoolSubject.MATH,
            unit = "三角函數",
            concept = "餘弦定理求邊長",
            prompt = "在 △ABC 中，已知 AB = 5，AC = 8，且 ∠A = 60°，則對邊 BC 的長度為何？",
            options = listOf(
                "6",
                "7",
                "√49 = 7（同 B）",
                "√89"
            ).let { listOf("6", "7", "8", "√89") },
            correctIndex = 1,
            explanation = "由餘弦定理 BC² = AB² + AC² - 2·AB·AC·cos60° = 25 + 64 - 2×5×8×(1/2) = 89 - 40 = 49，故 BC = 7。"
        ),
        QuizQuestion(
            id = "ma-04",
            subject = HighSchoolSubject.MATH,
            unit = "平面向量",
            concept = "向量內積與垂直條件",
            prompt = "已知平面向量 u = (2, k) 與 v = (3, -6) 互相垂直，則實數 k 的值為何？",
            options = listOf(
                "-1",
                "1",
                "3",
                "-4"
            ),
            correctIndex = 1,
            explanation = "兩非零向量垂直的充要條件為內積 u · v = 0。計算 2×3 + k×(-6) = 0 → 6 - 6k = 0 → k = 1。"
        ),
        QuizQuestion(
            id = "ma-05",
            subject = HighSchoolSubject.MATH,
            unit = "排列組合與機率",
            concept = "條件機率計算",
            prompt = "擲一顆公正六面骰子一次，已知出現的點數為偶數，則此點數大於 3 的機率為何？",
            options = listOf(
                "1/3",
                "1/2",
                "2/3",
                "5/6"
            ),
            correctIndex = 2,
            explanation = "條件事件「偶數」的樣本空間縮減為 {2, 4, 6} 共 3 種，其中大於 3 的有 {4, 6} 共 2 種，故條件機率為 2/3。"
        ),

        // ==================== 物理 (5) ====================
        QuizQuestion(
            id = "ph-01",
            subject = HighSchoolSubject.PHYSICS,
            unit = "運動學",
            concept = "自由落體位移與時間平方正比",
            prompt = "一物體由靜止自由落下（忽略空氣阻力，g = 10 m/s²），則物體在第 3 秒內（t = 2 s 至 t = 3 s）落下的距離為多少公尺？",
            options = listOf(
                "15 公尺",
                "25 公尺",
                "30 公尺",
                "45 公尺"
            ),
            correctIndex = 1,
            explanation = "前 3 秒總位移 s₃ = ½ × 10 × 3² = 45 m；前 2 秒總位移 s₂ = ½ × 10 × 2² = 20 m。第 3 秒內位移 = s₃ - s₂ = 45 - 20 = 25 公尺。"
        ),
        QuizQuestion(
            id = "ph-02",
            subject = HighSchoolSubject.PHYSICS,
            unit = "牛頓運動定律",
            concept = "作用力與反作用力特性",
            prompt = "一本書靜止放在水平桌面上，下列哪一對力互為「作用力與反作用力」？",
            options = listOf(
                "地球拉書的重力 與 桌面撐書的正向力",
                "書壓桌面的力 與 桌面撐書的正向力",
                "書的重力 與 桌子的重力",
                "桌面撐書的正向力 與 地面撐桌子的力"
            ),
            correctIndex = 1,
            explanation = "作用力與反作用力必作用於「兩個不同物體」且性質相同。「書壓桌面」與「桌面撐書」互為作用力與反作用力；(A)則是作用在書上的二力平衡。"
        ),
        QuizQuestion(
            id = "ph-03",
            subject = HighSchoolSubject.PHYSICS,
            unit = "功與能",
            concept = "力學能守恆計算",
            prompt = "質量 2 kg 的球從距地面 5 m 高處由靜止自由滑下光滑曲面（g = 10 m/s²），到達地面瞬間的速率為何？",
            options = listOf(
                "5 m/s",
                "10 m/s",
                "14.1 m/s",
                "20 m/s"
            ),
            correctIndex = 1,
            explanation = "光滑曲面無摩擦，力學能守恆：mgh = ½mv² → v = √(2gh) = √(2 × 10 × 5) = √100 = 10 m/s。"
        ),
        QuizQuestion(
            id = "ph-04",
            subject = HighSchoolSubject.PHYSICS,
            unit = "波動與光學",
            concept = "波速、頻率與波長關係",
            prompt = "一列水波的頻率為 4 Hz，相鄰兩波峰的距離為 0.5 公尺，則此水波的波速為多少 m/s？",
            options = listOf(
                "0.125 m/s",
                "2 m/s",
                "4.5 m/s",
                "8 m/s"
            ),
            correctIndex = 1,
            explanation = "相鄰兩波峰距離即為一個波長 λ = 0.5 m。由波速公式 v = fλ = 4 × 0.5 = 2 m/s。"
        ),
        QuizQuestion(
            id = "ph-05",
            subject = HighSchoolSubject.PHYSICS,
            unit = "電學基礎",
            concept = "歐姆定律與電功率",
            prompt = "將一個電阻為 10 Ω 的電熱器接在 20 V 的直流電源上，其消耗的電功率為多少瓦特（W）？",
            options = listOf(
                "2 W",
                "20 W",
                "40 W",
                "200 W"
            ),
            correctIndex = 2,
            explanation = "由電功率公式 P = V² / R = 20² / 10 = 400 / 10 = 40 W（或先算 I = V/R = 2 A，再算 P = IV = 2 × 20 = 40 W）。"
        ),

        // ==================== 化學 (5) ====================
        QuizQuestion(
            id = "ch-01",
            subject = HighSchoolSubject.CHEMISTRY,
            unit = "原子結構",
            concept = "同位素的定義",
            prompt = "碳-12（¹²₆C）與碳-14（¹⁴₆C）互為同位素，兩者具有相同的何種粒子數目？",
            options = listOf(
                "質子數相同，中子數不同",
                "中子數相同，質子數不同",
                "質量數相同，電子數不同",
                "質子數與中子數皆相同"
            ),
            correctIndex = 0,
            explanation = "同位素（Isotopes）是指質子數（原子序）相同、但中子數（因而質量數）不同的同一元素原子，其化學性質幾乎相同。"
        ),
        QuizQuestion(
            id = "ch-02",
            subject = HighSchoolSubject.CHEMISTRY,
            unit = "化學計量",
            concept = "莫耳數與限量試劑",
            prompt = "在反應 2H₂ + O₂ → 2H₂O 中，若將 4 莫耳 H₂ 與 3 莫耳 O₂ 完全反應，最多可生成多少莫耳的 H₂O？",
            options = listOf(
                "2 莫耳",
                "3 莫耳",
                "4 莫耳",
                "6 莫耳"
            ),
            correctIndex = 2,
            explanation = "依係數比 H₂ : O₂ = 2 : 1，4 莫耳 H₂ 僅需 2 莫耳 O₂ 就會完全用完（H₂ 為限量試劑，O₂ 剩 1 莫耳），故最多生成 4 莫耳 H₂O。"
        ),
        QuizQuestion(
            id = "ch-03",
            subject = HighSchoolSubject.CHEMISTRY,
            unit = "溶液與酸鹼",
            concept = "pH 值與氫離子濃度換算",
            prompt = "在 25°C 時，將 0.01 M 的強酸 HCl 水溶液稀釋為原體積的 10 倍，稀釋後的 pH 值最接近下列何者？",
            options = listOf(
                "1",
                "2",
                "3",
                "4"
            ),
            correctIndex = 2,
            explanation = "原溶液 [H⁺] = 0.01 M = 10⁻² M（pH = 2）。稀釋 10 倍後 [H⁺] = 10⁻³ M，因此 pH = -log(10⁻³) = 3。"
        ),
        QuizQuestion(
            id = "ch-04",
            subject = HighSchoolSubject.CHEMISTRY,
            unit = "化學鍵結",
            concept = "離子化合物與共價分子判斷",
            prompt = "下列哪一種物質在常溫常壓下主要是由「離子鍵」結合而成的晶體？",
            options = listOf(
                "CO₂",
                "CH₄",
                "NaCl",
                "H₂O"
            ),
            correctIndex = 2,
            explanation = "NaCl 由金屬元素鈉（Na⁺）與非金屬元素氯（Cl⁻）以靜電引力形成離子鍵；CO₂、CH₄、H₂O 皆由非金屬間共用電子對形成共價分子。"
        ),
        QuizQuestion(
            id = "ch-05",
            subject = HighSchoolSubject.CHEMISTRY,
            unit = "氧化還原",
            concept = "氧化劑與還原劑判斷",
            prompt = "在反應 Zn + Cu²⁺ → Zn²⁺ + Cu 中，下列敘述何者正確？",
            options = listOf(
                "Zn 獲得電子，發生還原反應",
                "Zn 失去電子，扮演還原劑",
                "Cu²⁺ 失去電子，扮演氧化劑",
                "此反應不涉及電子轉移"
            ),
            correctIndex = 1,
            explanation = "Zn 的氧化數由 0 升至 +2，表示失去 2 個電子發生「氧化反應」，自身使 Cu²⁺ 還原，因此 Zn 為「還原劑」。"
        ),

        // ==================== 生物 (5) ====================
        QuizQuestion(
            id = "bi-01",
            subject = HighSchoolSubject.BIOLOGY,
            unit = "細胞構造",
            concept = "真核細胞胞器功能",
            prompt = "下列哪一種胞器具有雙層膜構造，且是真核細胞進行有氧呼吸產生大量 ATP 的主要場所？",
            options = listOf(
                "高基氏體",
                "溶體",
                "粒線體",
                "核糖體"
            ),
            correctIndex = 2,
            explanation = "粒線體為雙層膜胞器，負責有氧呼吸（克氏循環與電子傳遞鏈）產生大部分 ATP。核糖體無膜；高基氏體與溶體為單層膜。"
        ),
        QuizQuestion(
            id = "bi-02",
            subject = HighSchoolSubject.BIOLOGY,
            unit = "細胞分裂",
            concept = "減數分裂與基因重組",
            prompt = "減數分裂過程中，「同源染色體聯會並可能發生互換（基因重組）」主要發生於哪一時期？",
            options = listOf(
                "第一減數分裂前期（前期 I）",
                "第一減數分裂後期（後期 I）",
                "第二減數分裂中期（中期 II）",
                "有絲分裂後期"
            ),
            correctIndex = 0,
            explanation = "同源染色體配對形成四分體（聯會）並發生非姊妹染色分體間的互換，是「第一減數分裂前期（Prophase I）」的獨有特徵，可大幅增加配子遺傳變異。"
        ),
        QuizQuestion(
            id = "bi-03",
            subject = HighSchoolSubject.BIOLOGY,
            unit = "遺傳學",
            concept = "孟德爾分離律與測交",
            prompt = "某植物高莖（T）對矮莖（t）為完全顯性。將兩株異型合子（Tt × Tt）雜交，子代中表現型為「高莖」的比例為何？",
            options = listOf(
                "1/4",
                "1/2",
                "3/4",
                "100%"
            ),
            correctIndex = 2,
            explanation = "Tt × Tt 的基因型比例為 TT : Tt : tt = 1 : 2 : 1。因 T 為完全顯性，TT 與 Tt 皆表現高莖，故高莖比例為 3/4（75%）。"
        ),
        QuizQuestion(
            id = "bi-04",
            subject = HighSchoolSubject.BIOLOGY,
            unit = "分子生物學",
            concept = "中心法則：轉錄與轉譯",
            prompt = "真核細胞內，以 DNA 一股為模板合成 mRNA 的過程稱為何？主要發生於何處？",
            options = listOf(
                "轉譯，細胞質核糖體",
                "轉錄，細胞核",
                "複製，粒線體",
                "轉錄，高基氏體"
            ),
            correctIndex = 1,
            explanation = "DNA → mRNA 稱為「轉錄（Transcription）」，在真核細胞中主要於細胞核內由 RNA 聚合酶催化進行；之後 mRNA 移至細胞質核糖體進行轉譯。"
        ),
        QuizQuestion(
            id = "bi-05",
            subject = HighSchoolSubject.BIOLOGY,
            unit = "生態與演化",
            concept = "能量金字塔與十分之一法則",
            prompt = "在一條陸域食物鏈「草 → 蝗蟲 → 青蛙 → 蛇」中，若草固定了 10,000 大卡能量，依生態效率約 10% 估算，青蛙約可獲得多少大卡能量？",
            options = listOf(
                "1,000 大卡",
                "100 大卡",
                "10 大卡",
                "1 大卡"
            ),
            correctIndex = 1,
            explanation = "每往上一營養階層約僅傳遞 10% 能量：草（10,000）→ 蝗蟲（1,000）→ 青蛙（100 大卡）→ 蛇（10 大卡）。"
        ),

        // ==================== 歷史 (5) ====================
        QuizQuestion(
            id = "hi-01",
            subject = HighSchoolSubject.HISTORY,
            unit = "臺灣史",
            concept = "清領時期開港通商影響",
            prompt = "1860 年代臺灣開港通商後，下列哪三項成為當時臺灣最主要的出口大宗商品，並帶動北部經濟地位崛起？",
            options = listOf(
                "稻米、鹿皮、蔗糖",
                "茶葉、蔗糖、樟腦",
                "鳳梨、香蕉、木材",
                "煤礦、黃金、鹽巴"
            ),
            correctIndex = 1,
            explanation = "臺灣開港通商後出口以「茶、糖、樟腦」為主，其中茶葉與樟腦集中於中北部山區，促使大稻埕與淡水興起，台灣政治經濟重心逐漸北移。"
        ),
        QuizQuestion(
            id = "hi-02",
            subject = HighSchoolSubject.HISTORY,
            unit = "臺灣史",
            concept = "日治時期政治社會運動",
            prompt = "1921 年林獻堂、蔣渭水等人成立「臺灣文化協會」，其成立初期的主要訴求與活動方式為何？",
            options = listOf(
                "發動武裝抗日推翻總督府",
                "透過演講、讀報社與夏季學校啟迪民智、推動議會設置請願",
                "配合總督府推動皇民化改姓名運動",
                "主張立即實施地方普選與完全獨立建國"
            ),
            correctIndex = 1,
            explanation = "臺灣文化協會初期採非武裝文化啟蒙路線，藉由文化演講、讀報社、《臺灣民報》與支援臺灣議會設置請願運動來提升臺灣人政治與文化自覺。"
        ),
        QuizQuestion(
            id = "hi-03",
            subject = HighSchoolSubject.HISTORY,
            unit = "東亞史",
            concept = "唐代科舉與社會變遷",
            prompt = "中國歷代選官制度從魏晉南北朝的「九品官人法」演變為隋唐的「科舉制度」，最主要的社會影響為何？",
            options = listOf(
                "門閥世族壟斷政權更加穩固",
                "打破世族壟斷，促進寒門士人向上流動與皇權集中",
                "軍功成為唯一入仕管道",
                "地方豪強得以自行任命中央官員"
            ),
            correctIndex = 1,
            explanation = "科舉以公開考試取士，取代看重家世門第的九品官人法，削弱門閥世族對仕途的壟斷，擴大統治基礎並將選官權收歸中央。"
        ),
        QuizQuestion(
            id = "hi-04",
            subject = HighSchoolSubject.HISTORY,
            unit = "世界史",
            concept = "啟蒙運動思想家",
            prompt = "提出「行政、立法、司法三權分立與制衡」理論，對美國憲法與現代民主憲政影響深遠的啟蒙思想家是誰？",
            options = listOf(
                "孟德斯鳩",
                "盧梭",
                "伏爾泰",
                "亞當斯密"
            ),
            correctIndex = 0,
            explanation = "法國啟蒙思想家孟德斯鳩於《論法的精神》提出三權分立學說；盧梭主張主權在民與社會契約；伏爾泰提倡言論與宗教自由；亞當斯密為古典經濟學之父。"
        ),
        QuizQuestion(
            id = "hi-05",
            subject = HighSchoolSubject.HISTORY,
            unit = "世界史",
            concept = "冷戰時期重要事件",
            prompt = "二戰後美國為協助西歐經濟復興並防堵共產主義擴張，於 1947 年推動的經濟援助方案稱為什麼？",
            options = listOf(
                "羅斯福新政",
                "馬歇爾計畫",
                "華沙公約",
                "門羅宣言"
            ),
            correctIndex = 1,
            explanation = "「馬歇爾計畫（歐洲復興計畫）」提供西歐巨額經濟援助，快速恢復戰後經濟並鞏固美歐民主陣營；華沙公約則是蘇聯陣營的軍事同盟。"
        ),

        // ==================== 地理 (5) ====================
        QuizQuestion(
            id = "ge-01",
            subject = HighSchoolSubject.GEOGRAPHY,
            unit = "地形系統",
            concept = "板塊邊界與臺灣地形",
            prompt = "臺灣本島位處哪兩個板塊的聚合交界處，因而造就高聳的中央山脈與頻繁的地震活動？",
            options = listOf(
                "歐亞板塊與太平洋板塊",
                "歐亞板塊與菲律賓海板塊",
                "印澳板塊與太平洋板塊",
                "北美板塊與歐亞板塊"
            ),
            correctIndex = 1,
            explanation = "臺灣位於「歐亞板塊」與「菲律賓海板塊」的聚合（擠壓）邊界上，蓬萊造山運動使島嶼劇烈隆起並形成多山與多地震環境。"
        ),
        QuizQuestion(
            id = "ge-02",
            subject = HighSchoolSubject.GEOGRAPHY,
            unit = "氣候系統",
            concept = "地中海型氣候特徵",
            prompt = "南歐義大利、西班牙沿岸屬於「溫帶地中海型氣候」，其最顯著的降水季節特徵為何？",
            options = listOf(
                "全年有雨，季節分配均勻",
                "夏雨冬乾，雨熱同期",
                "夏乾冬雨，冬季受西風帶影響帶來降水",
                "終年乾燥少雨，年雨量低於 250 mm"
            ),
            correctIndex = 2,
            explanation = "地中海型氣候位於緯度 30°～40° 大陸西岸，夏季受副熱帶高壓籠罩而炎熱乾燥，冬季行星風系南移受西風帶影響而溫和多雨（夏乾冬雨）。"
        ),
        QuizQuestion(
            id = "ge-03",
            subject = HighSchoolSubject.GEOGRAPHY,
            unit = "地圖與 GIS",
            concept = "比例尺大小與涵蓋範圍",
            prompt = "在相同紙張大小下，比較 1:5,000 與 1:50,000 兩張地圖，下列敘述何者正確？",
            options = listOf(
                "1:5,000 比例尺較小，涵蓋範圍較廣",
                "1:5,000 比例尺較大，地物描繪較詳細",
                "1:50,000 比例尺較大，地物描繪較詳細",
                "兩者涵蓋的實際面積完全相同"
            ),
            correctIndex = 1,
            explanation = "分母越小代表比例尺「越大」（1/5,000 > 1/50,000），相同圖幅下涵蓋的實際範圍較小，但能呈現更精細的街道與建築資訊。"
        ),
        QuizQuestion(
            id = "ge-04",
            subject = HighSchoolSubject.GEOGRAPHY,
            unit = "人口與都市",
            concept = "人口轉型模式階段",
            prompt = "人口轉型模式中，某國呈現「低出生率、低死亡率、人口自然增加率趨近於零甚至負成長」，此現象屬於哪一階段？",
            options = listOf(
                "高穩定階段（第一階段）",
                "早期擴張階段（第二階段）",
                "晚期擴張階段（第三階段）",
                "低穩定階段（第四階段）"
            ),
            correctIndex = 3,
            explanation = "第四階段（低穩定階段）常見於高度已開發國家（如臺灣、日本、西歐），伴隨少子化與高齡化挑戰。"
        ),
        QuizQuestion(
            id = "ge-05",
            subject = HighSchoolSubject.GEOGRAPHY,
            unit = "產業區位",
            concept = "韋伯工業區位理論",
            prompt = "製糖廠、水泥廠與罐頭工廠通常設在「原料產地」附近，主要是因為這些產業具有何種特性？",
            options = listOf(
                "產品體積大、易碎或易腐，運費遠高於原料",
                "原料失重率高或易腐敗，就近加工可大幅節省運費",
                "需要大量高階研發工程師聚集",
                "高度依賴港口轉口貿易"
            ),
            correctIndex = 1,
            explanation = "甘蔗製糖、石灰石製水泥在加工後重量大幅減輕（失重率高），若長途運送原料成本極高，故屬「原料區位」導向工業。"
        ),

        // ==================== 公民 (5) ====================
        QuizQuestion(
            id = "ci-01",
            subject = HighSchoolSubject.CIVICS,
            unit = "憲法與人權",
            concept = "比例原則三子原則",
            prompt = "國家限制人民基本權利時須符合《憲法》第 23 條之「比例原則」，其中要求「在多種同樣能達成目的的手段中，應選擇對人民侵害最小者」稱為哪一原則？",
            options = listOf(
                "適當性原則",
                "必要性原則（最小侵害原則）",
                "衡量性原則（狹義比例原則）",
                "信賴保護原則"
            ),
            correctIndex = 1,
            explanation = "比例原則包含三項子原則：適當性（手段有助於達成目的）、必要性（選擇侵害最小手段）、衡量性（公益與私益損害不成比例則不得為之）。"
        ),
        QuizQuestion(
            id = "ci-02",
            subject = HighSchoolSubject.CIVICS,
            unit = "經濟學基礎",
            concept = "機會成本計算",
            prompt = "小倫週末有 2 小時空檔，有三個互斥選擇：打工賺 400 元、去聽價值 350 元的免費講座、或在家睡覺（主觀價值 200 元）。若他選擇「去聽講座」，其機會成本為多少？",
            options = listOf(
                "200 元",
                "350 元",
                "400 元",
                "600 元"
            ),
            correctIndex = 2,
            explanation = "機會成本是指「所放棄的選項中，價值最高的那一項」。選擇聽講座放棄了「打工 400 元」與「睡覺 200 元」，最高者為 400 元。"
        ),
        QuizQuestion(
            id = "ci-03",
            subject = HighSchoolSubject.CIVICS,
            unit = "經濟學基礎",
            concept = "需求法則與替代品變動",
            prompt = "假設手搖飲店的「紅茶」與「綠茶」互為替代品。在其他條件不變下，若紅茶大幅漲價，對「綠茶」市場會產生何種影響？",
            options = listOf(
                "綠茶的需求線向右移動，均衡價格上升",
                "綠茶的需求線向左移動，均衡價格下降",
                "綠茶的供給線向右移動，均衡價格下降",
                "綠茶的需求量沿著原需求線向下移動"
            ),
            correctIndex = 0,
            explanation = "替代品（紅茶）漲價會使消費者轉而購買綠茶，導致「綠茶的需求增加」（整條需求線右移），進而使均衡價格與均衡交易量雙雙上升。"
        ),
        QuizQuestion(
            id = "ci-04",
            subject = HighSchoolSubject.CIVICS,
            unit = "法律與生活",
            concept = "民法行為能力分級",
            prompt = "依現行中華民國《民法》規定，自民國 112 年（2023 年）起，自然人滿幾歲即為成年並具備完全行為能力？",
            options = listOf(
                "16 歲",
                "18 歲",
                "20 歲",
                "21 歲"
            ),
            correctIndex = 1,
            explanation = "《民法》第 12 條修正後，自 112 年 1 月 1 日起成年年齡由 20 歲下修為「18 歲」，滿 18 歲即具完全行為能力，可獨立簽約、開戶與申辦手機門號。"
        ),
        QuizQuestion(
            id = "ci-05",
            subject = HighSchoolSubject.CIVICS,
            unit = "政治與選舉",
            concept = "我國立法委員選舉制度",
            prompt = "我國現行立法委員選舉採「單一選區兩票並立制」，其中「政黨票」主要用於分配哪一類席次，且政黨得票率須達多少門檻才能參與分配？",
            options = listOf(
                "區域立委，門檻 3%",
                "全國不分區及僑居國外國民立委，門檻 5%",
                "原住民立委，門檻 5%",
                "全國不分區立委，無得票率門檻"
            ),
            correctIndex = 1,
            explanation = "第二張選票（政黨票）用於分配 34 席全國不分區及僑居國外國民立委，政黨須獲得 5% 以上有效政黨票始可參與席次分配。"
        )
    )
}
