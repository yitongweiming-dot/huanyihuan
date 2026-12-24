package com.xinjing.kit

import androidx.compose.ui.graphics.Color

enum class Kind { BREATH, STEP, TIMER, WRITE }

data class Phase(val label: String, val seconds: Int, val kind: String)

data class Tool(
    val id: String,
    val name: String,
    val minutes: Int,
    val tag: String,
    val summary: String,
    val science: String,
    val source: String,
    val kind: Kind,
    val phases: List<Phase> = emptyList(),
    val rounds: Int = 0,
    val steps: List<String> = emptyList(),
    val stepSeconds: Int = 0,
    val timerSeconds: Int = 0,
    val prompt: String = "",
    val coach: String = ""
)

data class State(
    val id: String,
    val label: String,
    val sub: String,
    val color: Color,
    val emoji: String,
    val tools: List<String>
)

object Kit {

    val tools: List<Tool> = listOf(

        Tool(
            id = "sigh",
            name = "生理性叹息",
            minutes = 2,
            tag = "呼吸",
            summary = "两次吸气，一次很长的呼气。重复 15 次。",
            science = "第一次吸气后不吐气、再短吸一口，能把肺里塌陷的小气囊重新撑开；随后的长呼气带走更多二氧化碳，心率与交感张力会在一分钟内掉下来。斯坦福 2023 年的对照研究里，它是把唤醒度压下来最快的一种方法，而且当场就能感到。",
            source = "Hu et al., Cell Reports Medicine, 2023",
            kind = Kind.BREATH,
            phases = listOf(
                Phase("吸第一口", 2, "in"),
                Phase("再吸一口", 1, "hold"),
                Phase("长呼出去", 6, "out")
            ),
            rounds = 15,
            coach = "用鼻子吸，呼气用嘴，像叹气一样松掉。"
        ),

        Tool(
            id = "b478",
            name = "4-7-8 呼吸",
            minutes = 5,
            tag = "呼吸",
            summary = "吸 4 秒、屏 7 秒、呼 8 秒。做 8 轮。",
            science = "让呼气长于吸气，会抬高胸腔内压、延长副交感占优的时间，心率随之下降。每分钟约 5-6 次的慢呼吸正好接近多数人的 HRV 共振频率，对入睡前的过度换气尤其有效。",
            source = "Zaccaro et al., Frontiers in Human Neuroscience, 2018（慢呼吸综述）",
            kind = Kind.BREATH,
            phases = listOf(
                Phase("吸气", 4, "in"),
                Phase("屏住", 7, "hold"),
                Phase("呼气", 8, "out")
            ),
            rounds = 8,
            coach = "全程鼻子进出气，舌头顶在上颚。屏息不舒服就缩短到 4 秒。"
        ),

        Tool(
            id = "box",
            name = "箱式呼吸 4-4-4-4",
            minutes = 4,
            tag = "呼吸",
            summary = "吸、屏、呼、屏各 4 秒，像画一个方框。做 8 轮。",
            science = "对称的节律把呼吸频率锁在每分钟约 7.5 次，进入 HRV 共振区间，交感与副交感被拉成同一条正弦波。适合需要「稳住手」的场合，比如上台前。缺点是屏息会勾起一部分人的焦虑，若越做越慌就换生理性叹息。",
            source = "Lehrer & Gevirtz, 2014（共振频率呼吸）",
            kind = Kind.BREATH,
            phases = listOf(
                Phase("吸气", 4, "in"),
                Phase("屏住", 4, "hold"),
                Phase("呼气", 4, "out"),
                Phase("屏住", 4, "hold2")
            ),
            rounds = 8,
            coach = "如果屏息难受，把两个「屏住」都改成 2 秒。"
        ),

        Tool(
            id = "reach",
            name = "说一句「我现在不太好」",
            minutes = 2,
            tag = "找人",
            summary = "找一个看到你消息会回的人，只发这一句，不解释。",
            science = "长期追踪研究里，社会关系质量对健康的保护作用比很多单项干预都强；孤独本身是独立的风险因素。这也是为什么在危机干预里，第一步永远不是「教他方法」，而是「让他不要一个人」。",
            source = "Holt-Lunstad et al., PLOS Medicine, 2010（社会关系与死亡风险元分析）",
            kind = Kind.STEP,
            steps = listOf(
                "先挑一个人：不用最亲，只要是「看到你消息会回」的那个。同学、表哥表姐、某个老师、网友都算。",
                "只发一句：「我现在不太好。」后面不用解释，不用编理由。",
                "如果打不出字，发一个句号、一个表情，或者直接打过去响一声挂掉，都行。",
                "对方问怎么了，你可以只说：「先陪我一会儿。」",
                "不想找熟人，就打 12356（24 小时免费），跟陌生人说也可以。"
            ),
            coach = "这一步不是求助技巧，是把「一个人扛」换成「有人知道」。"
        ),

        Tool(
            id = "cold",
            name = "冷水敷脸 / 潜水反射",
            minutes = 1,
            tag = "身体刹车",
            summary = "用凉水拍脸，或用冷水袋敷在额头和眼周 30-60 秒。",
            science = "面部突然遇冷会触发哺乳动物潜水反射：三叉神经反射性让心率慢下来、外周血管收缩。这是少数能在 30 秒内把生理唤醒强行压下去的物理手段，适合情绪即将失控的那一刻。有心脏疾病的人不要做。",
            source = "潜水反射（diving reflex）生理学；Schmidt & Bünemann 相关研究",
            kind = Kind.TIMER,
            timerSeconds = 45,
            coach = "屏住呼吸，把凉水泼在脸上，或把冷毛巾压在额头和眼周。不要憋太久。"
        ),

        Tool(
            id = "ground",
            name = "5-4-3-2-1 感官接地",
            minutes = 5,
            tag = "拉回当下",
            summary = "用五种感官，把注意力从脑子里搬回到房间里。",
            science = "惊恐或解离时，注意力被「反刍—威胁」回路占满。强迫自己按数量枚举具体的感官信息，会占满工作记忆通道，把抽象的恐惧挤出局。这是创伤知情照护里最常用的即时稳定技术。",
            source = "创伤知情接地技术（Fisher, 1999；van der Kolk 相关临床实践）",
            kind = Kind.STEP,
            steps = listOf(
                "看：说出你眼前 5 样具体的东西，越具体越好（白色的杯子、墙上的裂纹）。",
                "听：说出你耳朵里 4 种声音（空调、远处车、自己呼吸）。",
                "摸：说出 3 样能碰到的东西，并真的用手碰一下（桌沿、裤子的布）。",
                "闻：说出 2 种气味，或者深呼吸两次，描述空气的味道。",
                "尝：说出 1 种嘴里的味道，或者喝一口水。",
                "说完这 15 项，你会发现心率已经比刚才稳了。"
            ),
            stepSeconds = 0,
            coach = "慢慢来，每一项都真的去做，不是在心里默念。"
        ),

        Tool(
            id = "label",
            name = "给情绪命名",
            minutes = 3,
            tag = "认知",
            summary = "把「难受」拆成更具体的词，再说清因为什么。",
            science = "能用准确词汇标注情绪时，杏仁核的激活会下降，前额叶参与上升——这叫 affect labeling。相反，压住不描述、只喊「烦」，激活反而维持。词越具体，效果越强。",
            source = "Lieberman et al., Psychological Science, 2007",
            kind = Kind.STEP,
            steps = listOf(
                "先定位：这个情绪在身体的哪个位置？胸口、喉咙、胃、肩？有多大？",
                "再命名：从这几个词里挑最接近的——委屈、羞耻、失落、被抛弃、愤怒、恐惧、疲惫、无力、内疚、嫉妒。",
                "说全句：「我现在感到的是 ____，因为 ____。」把因为填完，不要停在「不知道」。",
                "补一句：「这种感觉在保护我，它想让我 ____。」",
                "最后一句：「它现在在，但它会过去。」说完深呼吸一次。"
            ),
            coach = "不要评价自己「该不该」这样，只是陈述。"
        ),

        Tool(
            id = "third",
            name = "第三人称自问",
            minutes = 5,
            tag = "认知",
            summary = "用你自己的名字问自己，而不是用「我」。",
            science = "把「我为什么这么难受」换成「某某现在为什么这么难受」，会在自我与情绪之间插入一段心理距离，让人更容易用旁观者的视角重新解释处境。Kross 的研究显示，这种细小的语言切换就能降低情绪卷入、提升理性重评，而且不需要任何训练。",
            source = "Kross et al., Journal of Personality and Social Psychology, 2014",
            kind = Kind.STEP,
            steps = listOf(
                "把刚才的念头换成第三人称：「某某现在正在为什么事难受？」",
                "继续问：「这件事里，哪一部分是事实，哪一部分是他自己补出来的？」",
                "再问：「如果是最好的朋友处在这个位置，某某会给他什么建议？」",
                "把那条建议写成一句能今天执行的话。",
                "用名字对自己说一遍这句话。"
            ),
            coach = "叫自己的名字，出声说，效果比心里想强。"
        ),

        Tool(
            id = "write",
            name = "表达性写作 15 分钟",
            minutes = 15,
            tag = "表达",
            summary = "连续写 15 分钟，不修饰、不发表、写完可以撕掉。",
            science = "连续 3-4 天、每天 15-20 分钟，写下最深的感受和想法，被证实能降低压抑带来的生理负荷、改善睡眠与就诊次数。关键不在文笔，而在「把没说完的话说完」。写完不一定要保留，写完就结束。",
            source = "Pennebaker & Beall, 1986；Pennebaker, 1997（表达性写作范式）",
            kind = Kind.WRITE,
            timerSeconds = 900,
            prompt = "写下此刻最真实的东西：发生了什么、身体什么感觉、你不敢说出口的那部分。不用通顺，不用给别人看。",
            coach = "不要停笔超过十秒，写不出来就重复上一句。"
        ),

        Tool(
            id = "pmr",
            name = "渐进式肌肉放松",
            minutes = 10,
            tag = "身体",
            summary = "每个部位先绷紧 5 秒，再彻底松开 15 秒。跟着提示走。",
            science = "焦虑时全身肌张力升高，但人往往察觉不到。先主动绷紧再松开，靠强烈对比让身体学会辨认「放松是什么感觉」，整体唤醒度会跟着下降。这是 Jacobson 1938 年提出、至今仍是焦虑障碍一线辅助技术的做法。",
            source = "Jacobson, 1938；Bernstein & Borkovec, 1973",
            kind = Kind.STEP,
            steps = listOf(
                "双手：握拳，绷紧 5 秒，松开 15 秒。",
                "前臂与上臂：手肘微屈用力，5 秒，松开。",
                "肩膀：耸肩到耳朵，5 秒，落下。",
                "脸：皱眉、咬紧牙，5 秒，全部松掉。",
                "胸腹：深吸气绷住，5 秒，慢慢吐。",
                "大腿：坐直压紧大腿，5 秒，松开。",
                "小腿与脚：勾脚尖，5 秒，松开，感受那股热。"
            ),
            stepSeconds = 20,
            coach = "松开的那 15 秒才是重点，注意热和沉的差别。"
        ),

        Tool(
            id = "hum",
            name = "哼唱 3 分钟",
            minutes = 3,
            tag = "身体",
            summary = "闭嘴哼一个低沉的长音，让鼻腔和胸腔一起振。",
            science = "哼唱是天然的延长呼气：声带振动会刺激迷走神经，鼻息共振还能提升一氧化氮、改善通气。比单纯静坐更容易把心率降下来，也不容易走神。",
            source = "Weitzberg & Lundberg, 2002（鼻呼吸与一氧化氮）；迷走神经振动刺激研究",
            kind = Kind.TIMER,
            timerSeconds = 180,
            coach = "嘴闭上，哼 mmm，一口气哼到底，再吸。循环 3 分钟。"
        ),

        Tool(
            id = "act",
            name = "两分钟行动",
            minutes = 2,
            tag = "行为",
            summary = "立刻做一件两分钟内能做完的小事。",
            science = "低落时人本能地停下来，而停下来会让低落更深——这是行为激活疗法的核心观察。动作先于情绪：完成一件极小的具体任务，能打断「越不动越不想动」的循环。它不解决根本问题，但它把你从停摆里拽出来，而这一步是后续一切的前提。",
            source = "行为激活疗法（Jacobson et al., 1996；Dimidjian et al., 2006）",
            kind = Kind.STEP,
            steps = listOf(
                "选一件两分钟内能结束的事：倒一杯水、洗一个杯子、把桌上的东西收成一堆、站起来走到窗边。",
                "现在就做，不评判做得好不好。",
                "做完后说一句：「我动了。」",
                "如果还有力气，再做第二件。没有就停，今天到这里够了。"
            ),
            coach = "越小越好。别选「整理房间」这种，一定完不成。"
        ),

        Tool(
            id = "cry",
            name = "允许自己哭",
            minutes = 10,
            tag = "表达",
            summary = "没有没人的地方也行：被窝里、戴耳机、不出声地哭。",
            science = "情绪性哭泣之后，多数人报告紧张感下降，这与哭泣后期的副交感反弹和催产素释放有关。长期压住不哭，反而维持高唤醒和肌肉紧张。哭不是软弱，是身体自带的降压机制；关键是哭完有人接住你，哪怕是你自己。",
            source = "Gračanin et al., 2014（哭泣的生理后效研究）",
            kind = Kind.TIMER,
            timerSeconds = 600,
            coach = "找得到独处就在外面哭；找不到就蒙在被子里、戴耳机放一首歌，不出声也可以。哭完喝口温水。"
        ),

        Tool(
            id = "cool20",
            name = "走开 3 分钟",
            minutes = 3,
            tag = "愤怒",
            summary = "能走就走：厕所、楼道、阳台。走不开就趴桌上数 20 个呼吸。",
            science = "愤怒时的心率和血压需要大约 20 分钟才能回落到基线。在这之前做的任何「沟通」都容易被生理唤醒劫持。更关键的是：捶枕头、喊出来这类「发泄」会强化而非释放愤怒（Bushman 2002 的实验）。这段时间适合慢走、冷水洗脸、慢呼吸，而不是复盘对方有多过分。",
            source = "Bushman, 2002（发泄加剧愤怒的实验）；生理唤醒回落时长",
            kind = Kind.TIMER,
            timerSeconds = 180,
            coach = "别打开聊天框，别复盘，别写小作文。三分钟只做一件事：让身体先冷下来。"
        ),

        Tool(
            id = "scan",
            name = "身体扫描",
            minutes = 12,
            tag = "入睡",
            summary = "从脚到头顶，逐段把注意力放上去，再放掉。",
            science = "睡不着多半不是身体不累，而是认知唤醒太高——大脑在反复处理白天的事。把注意力强制分配到身体的具体感觉上，会占用同一套注意资源，把「想事情」挤出去。这是 MBSR 里最常用于入睡前的练习。",
            source = "MBSR 身体扫描（Kabat-Zinn, 1990）",
            kind = Kind.STEP,
            steps = listOf(
                "躺平，手放在身体两侧。先注意脚趾，10 秒。",
                "脚掌、脚踝，一段一段往上。",
                "小腿、膝盖、大腿，注意温度和重量。",
                "髋部、腰、后背贴着床的那一面。",
                "腹部随着呼吸起伏，注意它自己会动。",
                "胸口、肩膀，让肩膀往下沉。",
                "手臂、手腕、手指。",
                "脖子、下巴、脸颊、眼皮。",
                "整个身体一起，像一整块。",
                "如果这时已经迷糊了，就睡，不用做完。"
            ),
            stepSeconds = 45,
            coach = "走神了就拉回来，不用责怪自己。"
        )
    )

    val states: List<State> = listOf(
        State("oppressed", "憋着", "心里堵，说不出", Color(0xFF9B8CFF), "🤐", listOf("write", "label", "sigh")),
        State("sad", "伤心", "难过、想哭、失落", Color(0xFF6FA8FF), "🌧️", listOf("cry", "reach", "act")),
        State("anxious", "焦虑", "心跳快、坐不住", Color(0xFFE9A55B), "💓", listOf("sigh", "ground", "b478")),
        State("angry", "愤怒", "火大、想爆发", Color(0xFFF0776E), "🔥", listOf("cool20", "cold", "sigh")),
        State("numb", "麻木", "空、没感觉", Color(0xFF8FA0B5), "🌫️", listOf("ground", "act", "label")),
        State("panic", "撑不住了", "急性应激，快撑不住", Color(0xFFE2605C), "🌀", listOf("cold", "reach", "sigh")),
        State("sleep", "睡不着", "脑子停不下来", Color(0xFF7FC8A9), "🌙", listOf("scan", "b478", "hum")),
        State("irritated", "烦躁", "没耐心、一点就着", Color(0xFFD6A45B), "⚡", listOf("box", "hum", "act"))
    )

    /** 把文献结论翻译成人话 */
    val plain: Map<String, String> = mapOf(
        "sigh" to "斯坦福的团队让几百人试了各种呼吸法，这个降唤醒最快，当天就有效。",
        "b478" to "几百项研究一致发现：呼气比吸气长的时候，心率会跟着降下来，睡前做最有用。",
        "box" to "呼吸节奏稳在每分钟 7 次左右时，心跳的波动最规整，人也最容易稳住。",
        "cold" to "脸一遇冷，身体会自动把心率压下来救急，这是生理反射，30 秒内见效。",
        "ground" to "惊恐时脑子被恐惧占满，逼自己数清楚眼前的东西，等于把恐惧挤出去。",
        "label" to "能说出具体情绪名字的人，情绪反应会明显变弱，比硬憋着有效。",
        "third" to "用自己名字问自己，会拉开一点距离，判断会更清楚，也更好受一点。",
        "write" to "连续几天把最难受的事写出来，睡眠和身体负担都会变好，写不写给别人看无所谓。",
        "pmr" to "先绷紧再松开，身体才知道「松」是什么感觉，紧张感会跟着掉下去。",
        "hum" to "哼唱是天然的慢呼气，声音振动还会刺激迷走神经，比干坐着更容易降心率。",
        "act" to "低落时越不动越低落，完成一件极小的事就能把这个循环打断。",
        "cry" to "哭完多数人会更松，这是身体自带的降压机制，憋着反而更累。",
        "cool20" to "愤怒时身体需要 20 分钟才回落，这期间「发泄」只会更火，走开才是有效做法。",
        "scan" to "睡不着通常不是身体累不够，是脑子停不下来；把注意力放到身体上，脑子就没空转了。"
    )

    /** 证据强度：3 有对照实验，2 有研究样本较小，1 临床经验 */
    val evidence: Map<String, Int> = mapOf(
        "sigh" to 3, "b478" to 3, "box" to 2, "cold" to 2, "ground" to 2,
        "label" to 3, "third" to 2, "write" to 3, "pmr" to 3, "hum" to 2,
        "act" to 3, "cry" to 2, "cool20" to 2, "scan" to 2
    )

    /** 首页只留四个高频，其余收进「更多状态」 */
    val primary = listOf("oppressed", "anxious", "panic", "sleep")
    val secondary = listOf("sad", "angry", "numb", "irritated")

    fun tool(id: String): Tool = tools.first { it.id == id }

    fun state(id: String): State = states.first { it.id == id }

    fun toolsOf(stateId: String): List<Tool> = state(stateId).tools.map { tool(it) }
}
