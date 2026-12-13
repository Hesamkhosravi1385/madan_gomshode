package com.example.game

import com.example.R

object TempleContentCatalog {

    private fun parseGrid(
        levelId: Int,
        expectedRows: Int,
        expectedCols: Int,
        rows: List<String>
    ): Triple<List<List<TileType>>, GridPos, GridPos> {
        require(rows.size == expectedRows) {
            "Level $levelId grid row count mismatch: expected $expectedRows, got ${rows.size}"
        }
        var startPos: GridPos? = null
        var altarPos: GridPos? = null
        var startCount = 0
        var altarCount = 0

        val matrix = rows.mapIndexed { r, line ->
            val tokens = line.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            require(tokens.size == expectedCols) {
                "Level $levelId row $r column count mismatch: expected $expectedCols, got ${tokens.size}"
            }
            tokens.mapIndexed { c, token ->
                when (token) {
                    "E" -> {
                        startPos = GridPos(r, c)
                        startCount += 1
                        TileType.ENTRANCE
                    }
                    "." -> TileType.PATH
                    "#" -> TileType.WALL
                    "T" -> TileType.TRAP
                    "C" -> TileType.CHEST
                    "S" -> TileType.SHRINE
                    "G" -> TileType.RUNE_GATE
                    "A" -> {
                        altarPos = GridPos(r, c)
                        altarCount += 1
                        TileType.RELIC_ALTAR
                    }
                    else -> throw IllegalArgumentException(
                        "Level $levelId contains unknown grid token '$token' at ($r, $c)"
                    )
                }
            }
        }

        val resolvedStart = requireNotNull(startPos) {
            "Level $levelId must define exactly one Entrance ('E'), found $startCount"
        }
        val resolvedAltar = requireNotNull(altarPos) {
            "Level $levelId must define exactly one Relic Altar ('A'), found $altarCount"
        }
        require(startCount == 1) {
            "Level $levelId must define exactly one Entrance ('E'), found $startCount"
        }
        require(altarCount == 1) {
            "Level $levelId must define exactly one Relic Altar ('A'), found $altarCount"
        }

        return Triple(matrix, resolvedStart, resolvedAltar)
    }

    val levels: List<LevelDefinition> = listOf(
        run {
            val (grid, start, altar) = parseGrid(
                levelId = 1,
                expectedRows = 5,
                expectedCols = 5,
                rows = listOf(
                    "E . # C .",
                    ". T # . .",
                    ". . S . #",
                    "# T # . C",
                    "C . . . A"
                )
            )
            LevelDefinition(
                id = 1,
                title = "تالار ورودی",
                subtitle = "فصل اول • آستانه خاموش",
                rows = 5,
                cols = 5,
                baseTorches = 15,
                threeStarTorchThreshold = 8,
                grid = grid,
                startPos = start,
                altarPos = altar,
                relicName = "مُهر خورشیدِ مفرغی",
                introClue = "حسام، عجله نکن! سنگ‌فرش‌های ترک‌خورده ممکنه تله باشن. از چشمه فیروزه‌ای انرژی مشعل بگیر.",
                trapClue = "آخ! حسام حواست باشه، شتاب‌زدگی تله‌های باستانی رو بیدار می‌کنه. مسیر امن‌تر رو بسنج!",
                gateClue = "نمادهای روی لوح رو هم‌راستا کن تا دروازه باز شه!",
                guardianQuote = "نگهبان: نخستین آستانه را گذشتی؛ اما معبد تنها به آنان که شکیبایی دارند، رازش را می‌سپارد."
            )
        },
        run {
            val (grid, start, altar) = parseGrid(
                levelId = 2,
                expectedRows = 5,
                expectedCols = 5,
                rows = listOf(
                    "E . C # C",
                    "# . T # .",
                    "S . . G .",
                    ". # T # .",
                    "C . . . A"
                )
            )
            LevelDefinition(
                id = 2,
                title = "گذرگاه نگهبان",
                subtitle = "فصل دوم • دروازه کتیبه‌ها",
                rows = 5,
                cols = 5,
                baseTorches = 17,
                threeStarTorchThreshold = 9,
                grid = grid,
                startPos = start,
                altarPos = altar,
                relicName = "جام فیروزه‌ای اشکانی",
                introClue = "جلوتر یه دروازه طلسم‌شده می‌بینم! وقتی کنارش برسی می‌تونیم حلقه‌های کتیبه رو هم‌راستا کنیم.",
                trapClue = "تله وسط گذرگاه کار گذاشته شده؛ از لبه‌های تالار و کنار چشمه حرکت کن.",
                gateClue = "حسام، نمادهای روی لوح رو هم‌راستا کن تا دروازه باز شه! هر حلقه رو بچرخون تا نور فیروزه‌ای به بالا برسه.",
                guardianQuote = "نگهبان: دروازه سنگین گشوده شد، زیرا ذهن تو پیش از گام‌هایت راه را دید."
            )
        },
        run {
            val (grid, start, altar) = parseGrid(
                levelId = 3,
                expectedRows = 6,
                expectedCols = 6,
                rows = listOf(
                    "E . T . C #",
                    ". # # . # C",
                    ". S . . G .",
                    "# # T # # .",
                    "C . . S T .",
                    "# . # . . A"
                )
            )
            LevelDefinition(
                id = 3,
                title = "دالان آینه‌ها",
                subtitle = "فصل سوم • هزارتوی نور",
                rows = 6,
                cols = 6,
                baseTorches = 20,
                threeStarTorchThreshold = 10,
                grid = grid,
                startPos = start,
                altarPos = altar,
                relicName = "آینه مفرغی ناهید",
                introClue = "دالان بزرگ‌تر شده حسام! راه مستقیم بالا پر از خطره؛ اگر از پایین به چشمه سر بزنی، مشعلت دوام میاره.",
                trapClue = "شتاب در دالان آینه‌ها فقط مشعلت رو می‌سوزونه. از قطب‌نمای نور یا ساعت شنی کمک بگیر!",
                gateClue = "سه حلقه باستانی دالان آینه‌ها رو هم‌راستا کن تا نور فیروزه‌ای قفل رو بشکنه.",
                guardianQuote = "نگهبان: آینه‌های تاریک تنها چهره کسی را می‌تابانند که در تاریکی هراسان نشود."
            )
        },
        run {
            val (grid, start, altar) = parseGrid(
                levelId = 4,
                expectedRows = 6,
                expectedCols = 6,
                rows = listOf(
                    "E . # C G C",
                    ". T # . # .",
                    ". . S . # .",
                    "# T # . T #",
                    "C . . . G .",
                    "# S # # . A"
                )
            )
            LevelDefinition(
                id = 4,
                title = "خزانه فیروزه‌ای",
                subtitle = "فصل چهارم • دو قفل باستانی",
                rows = 6,
                cols = 6,
                baseTorches = 22,
                threeStarTorchThreshold = 11,
                grid = grid,
                startPos = start,
                altarPos = altar,
                relicName = "تاج زرین سیمرغ",
                introClue = "اینجا دو دروازه کتیبه‌ای داریم! یکی به خزانه مخفی سکه می‌رسه و دیگری به محراب. هوشمندانه انتخاب کن.",
                trapClue = "مواظب باش حسام! طمعِ مسیر کوتاه تو رو روی تیغه‌های پنهان می‌ندازه.",
                gateClue = "این قفل خزانه‌ست! با صبر حلقه‌ها رو تراز کن یا اگه عجله داری از شاه‌کلید باستانی استفاده کن.",
                guardianQuote = "نگهبان: گنجینه واقعی نه در صندوق‌های زر، بلکه در سنجیدگی هر گام تو نهفته است."
            )
        },
        run {
            val (grid, start, altar) = parseGrid(
                levelId = 5,
                expectedRows = 6,
                expectedCols = 6,
                rows = listOf(
                    "E . T C # C",
                    ". # . # S .",
                    ". S . G . T",
                    "# T # # . #",
                    "C . . T G .",
                    "# . # C # A"
                )
            )
            LevelDefinition(
                id = 5,
                title = "محراب فراموش‌شده",
                subtitle = "فصل پنجم • نشانِ جاودان",
                rows = 6,
                cols = 6,
                baseTorches = 24,
                threeStarTorchThreshold = 12,
                grid = grid,
                startPos = start,
                altarPos = altar,
                relicName = "نشانِ معبد فراموش‌شده",
                introClue = "به قلب معبد رسیدیم حسام! دو چشمه و دو دروازه پیش رومونه. آرامش و برنامه‌ریزی کلید رسیدن به نشان نهایی‌ست.",
                trapClue = "تیغه‌های محراب بی‌رحمن! از ساعت شنی برای برگشت و اصلاح مسیر استفاده کن.",
                gateClue = "آخرین مهرهای معبد! سه حلقه فیروزه‌ای رو دقیقاً هم‌راستا کن تا راه محراب باز بشه.",
                guardianQuote = "نگهبان: تو نشان معبد فراموش‌شده را یافتی؛ نور دانایی و شکیبایی اکنون از آنِ توست."
            )
        }
    )

    val lorePages: List<JournalLorePage> = listOf(
        JournalLorePage(
            id = "lore_1",
            chapterLabel = "برگ ۱ • پیش‌گفتار سفر",
            title = "نقشه سوخته در بازار قدیم یزد",
            eraStamp = "سده سوم پیش از میلاد",
            transcript = "در میان اوراق کهنه یک کتاب‌فروش قدیمی، نقشه زیرزمینی معبدی را یافتیم که نامش در هیچ کتیبه‌ای نیامده بود. تنها یک جمله با مرکب فیروزه‌ای در حاشیه آن نوشته شده بود: «آن‌که با شتاب بدود، در تاریکی می‌لغزد.»",
            mahnoushReflection = "یادداشت مهنوش: از همان لحظه اول فهمیدم این معبد آزمون سرعت نیست؛ آزمون دقت و مدیریت نور است."
        ),
        JournalLorePage(
            id = "lore_2",
            chapterLabel = "برگ ۲ • تالار ورودی",
            title = "مُهر خورشید و آیین مشعل",
            eraStamp = "تالار نخست • عمق ۱۲ متری",
            transcript = "معماران این معبد، تالار ورودی را طوری ساخته‌اند که هوای زیرزمین تنها شعله‌های سنجیده را زنده نگه می‌دارد. چشمه‌های فیروزه‌ای در واقع حوضچه‌های روغن معدنی درخشان هستند که مشعل کاوشگران را دوباره جان می‌بخشند.",
            mahnoushReflection = "یادداشت مهنوش: هر جا مسیر مستقیم وسوسه‌انگیزتر بود، تله‌ای زیر سنگ‌فرش پنهان کرده بودند. صبر همیشه مشعل بیشتری ذخیره می‌کند."
        ),
        JournalLorePage(
            id = "lore_3",
            chapterLabel = "برگ ۳ • گذرگاه نگهبان",
            title = "راز حلقه‌های سه‌گانه فیروزه",
            eraStamp = "گذرگاه دوم • دروازه سنگی",
            transcript = "قفل‌های این معبد با زور باز نمی‌شوند. سه حلقه هم‌مرکز به نشانه آسمان، زمین و خرد طراحی شده‌اند؛ هنگامی که هر سه خط انرژی فیروزه‌ای هم‌راستا شوند، سنگ‌های سنگین بی‌هیچ صدایی کنار می‌روند.",
            mahnoushReflection = "یادداشت مهنوش: حسام ابتدا می‌خواست دروازه را با اهرم باز کند، اما وقتی حلقه‌ها را هم‌راستا کردیم، حتی گردوغبار هم آرام گرفت."
        ),
        JournalLorePage(
            id = "lore_4",
            chapterLabel = "برگ ۴ • دالان آینه‌ها",
            title = "فریب کوتاه‌ترین مسیر",
            eraStamp = "دالان سوم • عمق ۲۴ متری",
            transcript = "در دالان آینه‌ها، انعکاس نور طلایی از شکاف سقف باعث می‌شود خط مستقیم به محراب ساده به نظر برسد؛ اما سازندگان عمداً تله‌های تیغه‌ای را در مسیر کوتاه چیده‌اند تا رهگذران شتاب‌زده متوقف شوند.",
            mahnoushReflection = "یادداشت مهنوش: استفاده به‌موقع از قطب‌نمای نور و ساعت شنی نشان داد که گاهی یک قدم به عقب، دو قدم به پیروزی نزدیک‌تر است."
        ),
        JournalLorePage(
            id = "lore_5",
            chapterLabel = "برگ ۵ • خزانه فیروزه‌ای",
            title = "ترازو میان گنج و بقا",
            eraStamp = "خزانه چهارم • تالار دو قفل",
            transcript = "سکه‌های باستانی و یاقوت‌های فیروزه‌ای در گوشه‌های دنج معبد پنهان شده‌اند. کاوشگرانی که تنها به گنج چشم می‌دوختند بی‌مشعل می‌ماندند، و آنان که هر دو را با حساب‌وکتاب می‌سنجیدند با دست پر بیرون می‌آمدند.",
            mahnoushReflection = "یادداشت مهنوش: تعادل میان شجاعت برای برداشتن گنج و خرد برای حفظ مشعل، درس اصلی این خزانه است."
        ),
        JournalLorePage(
            id = "lore_6",
            chapterLabel = "برگ ۶ • محراب فراموش‌شده",
            title = "نشانِ جاودان معبد",
            eraStamp = "قلب معبد • عمق ۴۰ متری",
            transcript = "نشان معبد فراموش‌شده نه یک سلاح است و نه جواهری معمولی؛ بلکه اسطرلابی از طلا و فیروزه است که به صاحبش یادآوری می‌کند در هر تاریکی، نورِ اندیشه و آرامش راه را خواهد گشود.",
            mahnoushReflection = "یادداشت مهنوش: نگهبان معبد در سکوت سر خم کرد. ما نه به عنوان غارتگر، بلکه به عنوان جویندگان دانایی به محراب رسیدیم."
        )
    )

    val characterDossiers: List<CharacterDossier> = listOf(
        CharacterDossier(
            id = "char_hesam",
            name = "حسام رادمنش",
            role = "کاوشگر و سرپرست میدانی",
            badgeText = "شخصیت قابل بازی",
            portraitRes = R.drawable.img_portrait_hesam_1797115284467,
            signatureGear = "مشعل برنزی، قطب‌نمای نور و ساعت شنی کهن",
            backstory = "حسام از جوانی در کویرها و غارهای باستانی ایران بزرگ شده است. پس از ناپدید شدن پدر باستان‌شناسش در جست‌وجوی «نشان معبد فراموش‌شده»، کوله‌پشتی و مشعل او را به ارث برد تا این راز ناتمام را با دقت و شجاعت به سرانجام برساند.",
            quote = "«تا وقتی شعله‌ای در دست داریم، هیچ راهی در این معبد بن‌بست نیست.»"
        ),
        CharacterDossier(
            id = "char_mahnoush",
            name = "دکتر مهنوش فرهادی",
            role = "کتیبه‌شناس و همسفر پژوهشی",
            badgeText = "راهنمای تاکتیکی",
            portraitRes = R.drawable.img_portrait_mahnoush_1797115286192,
            signatureGear = "دفترچه چرمی کاوش، ذره‌بین برنجی و کلید رمز کتیبه‌ها",
            backstory = "مهنوش متخصص خطوط باستانی و معماری معابد زیرزمینی فلات ایران است. ذهن تحلیلی او بارها حسام را از تله‌های مرگبار نجات داده و هر سنگ‌نوشته را به سرنخی زنده برای عبور از دروازه‌های فیروزه‌ای تبدیل می‌کند.",
            quote = "«سنگ‌ها حرف می‌زنند حسام؛ فقط باید پیش از برداشتن قدم بعدی به آن‌ها گوش بدهیم.»"
        ),
        CharacterDossier(
            id = "char_guardian",
            name = "نگهبان معبد",
            role = "پاسدار کهنِ تالارهای زیرزمینی",
            badgeText = "شخصیت مرموز",
            portraitRes = R.drawable.img_portrait_guardian_1797115284996,
            signatureGear = "نقاب مفرغی طلسم‌شده و ردای کتیبه‌دوزی فیروزه‌ای",
            backstory = "هیچ‌کس نمی‌داند نگهبان معبد از کدام قرن در این تالارها حضور دارد. او تنها در گذار میان فصل‌ها یا زمانی که آخرین شعله مشعل کاوشگران خاموش می‌شود پدیدار می‌گردد تا اراده آنان را در برابر تاریکی بسنجد.",
            quote = "«مشعل‌ها خاموش شدند... آیا با یاقوت راه را روشن می‌کنی؟»"
        )
    )

    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition(
            id = "ach_first_relic",
            title = "نخستین گام در تاریکی",
            description = "اولین مرحله معبد را با موفقیت به پایان برسانید.",
            target = 1,
            coinReward = 80,
            gemReward = 10
        ),
        AchievementDefinition(
            id = "ach_chest_hunter",
            title = "شکارچی گنجینه",
            description = "۳ صندوقچه باستانی را در طول کاوش‌ها باز کنید.",
            target = 3,
            coinReward = 120,
            gemReward = 15
        ),
        AchievementDefinition(
            id = "ach_rune_master",
            title = "استاد کتیبه‌های فیروزه‌ای",
            description = "۲ دروازه کتیبه‌ای را بازگشایی کنید.",
            target = 2,
            coinReward = 150,
            gemReward = 20
        ),
        AchievementDefinition(
            id = "ach_flawless_step",
            title = "کاوشگر شکیبا",
            description = "یک مرحله را بدون برخورد به هیچ تله‌ای به پایان برسانید.",
            target = 1,
            coinReward = 140,
            gemReward = 20
        ),
        AchievementDefinition(
            id = "ach_shrine_keeper",
            title = "نگهبان شعله",
            description = "۳ بار مشعل خود را از چشمه‌های فیروزه‌ای شارژ کنید.",
            target = 3,
            coinReward = 100,
            gemReward = 12
        ),
        AchievementDefinition(
            id = "ach_strategist",
            title = "طراح هوشمند مسیر",
            description = "۲ بار از ابزارهای کوله‌پشتی (قطب‌نما، ساعت شنی یا شاه‌کلید) استفاده کنید.",
            target = 2,
            coinReward = 110,
            gemReward = 15
        ),
        AchievementDefinition(
            id = "ach_star_collector",
            title = "ستاره‌چین معبد",
            description = "در مجموع ۹ ستاره از فصل‌های معبد کسب کنید.",
            target = 9,
            coinReward = 220,
            gemReward = 30
        ),
        AchievementDefinition(
            id = "ach_temple_conqueror",
            title = "فاتح محراب فراموش‌شده",
            description = "هر ۵ فصل معبد را به پایان رسانده و نشان جاودان را بیابید.",
            target = 5,
            coinReward = 400,
            gemReward = 50
        )
    )

    val gemChestPacks: List<GemChestPack> = listOf(
        GemChestPack(
            id = "gems_small",
            title = "کیسه یاقوت فیروزه‌ای",
            gemsAmount = 60,
            bonusGems = 0,
            tomanPrice = 29_000
        ),
        GemChestPack(
            id = "gems_popular",
            title = "صندوقچه یاقوت نگهبان",
            gemsAmount = 160,
            bonusGems = 25,
            tomanPrice = 69_000,
            badge = "محبوب‌ترین"
        ),
        GemChestPack(
            id = "gems_vault",
            title = "گنجینه تالار آینه‌ها",
            gemsAmount = 360,
            bonusGems = 70,
            tomanPrice = 139_000
        ),
        GemChestPack(
            id = "gems_royal",
            title = "خزانه شاهانه فیروزه",
            gemsAmount = 750,
            bonusGems = 200,
            tomanPrice = 249_000,
            badge = "به‌صرفه‌ترین",
            isBestValue = true
        )
    )

    val explorerPassTiers: List<ExplorerPassTier> = listOf(
        ExplorerPassTier(1, 2, "۶۰ سکه", 60, 0, "۳۰ یاقوت + ۱ شاه‌کلید", 0, 30, 1),
        ExplorerPassTier(2, 5, "۱۰۰ سکه", 100, 0, "۵۰ یاقوت + ۱۵۰ سکه", 150, 50, 0),
        ExplorerPassTier(3, 8, "۱۵ یاقوت", 0, 15, "۷۵ یاقوت + ۱ شاه‌کلید", 0, 75, 1),
        ExplorerPassTier(4, 12, "۱۸۰ سکه", 180, 0, "۱۲۰ یاقوت + ۲ شاه‌کلید", 0, 120, 2),
        ExplorerPassTier(5, 15, "۳۵ یاقوت", 0, 35, "۲۰۰ یاقوت + ۵۰۰ سکه", 500, 200, 1)
    )
}
