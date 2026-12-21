package ir.jadvalyar.app

import kotlin.random.Random

enum class WordDirection { ACROSS, DOWN }

enum class PuzzleDifficulty(val label: String) { EASY("ساده"), MEDIUM("متوسط"), HARD("سخت") }

data class ClueEntry(
    val word: String,
    val clue: String,
    val direction: WordDirection,
    val row: Int,
    val col: Int,
    val number: Int
)

data class CrosswordPuzzle(
    val size: Int,
    val solution: Array<Array<Char?>>,
    val entries: List<ClueEntry>
)

private data class WordClue(val word: String, val clue: String)
private data class Placement(val row: Int, val col: Int, val direction: WordDirection, val source: WordClue, val crossings: Int, val score: Int)

object CrosswordEngine {
    private val bank = listOf(
        WordClue("بهار", "فصل شکوفه و نو شدن طبیعت"),
        WordClue("تابستان", "فصل گرم سال"),
        WordClue("پاییز", "فصل برگ‌ریزان"),
        WordClue("زمستان", "فصل سرد و برفی"),
        WordClue("آسمان", "فضای بالای سر ما"),
        WordClue("باران", "قطره‌های آب از ابر"),
        WordClue("برف", "بارش سفید زمستانی"),
        WordClue("رود", "جریان طبیعی آب"),
        WordClue("دریا", "پهنه بزرگ آب شور"),
        WordClue("کوه", "بلندی طبیعی زمین"),
        WordClue("جنگل", "ناحیه‌ای پوشیده از درخت"),
        WordClue("گل", "بخش زیبای بسیاری از گیاهان"),
        WordClue("درخت", "گیاه چوبی و بلند"),
        WordClue("خورشید", "ستاره روشن‌کننده روز"),
        WordClue("ماه", "قمر طبیعی زمین"),
        WordClue("ستاره", "جرمی نورانی در آسمان شب"),
        WordClue("زمین", "سیاره محل زندگی ما"),
        WordClue("جهان", "مجموعه هستی"),
        WordClue("پرنده", "جانوری دارای بال و پر"),
        WordClue("گنجشک", "پرنده کوچک شهری"),
        WordClue("کبوتر", "پرنده‌ای آشنا و دانه‌خوار"),
        WordClue("ماهی", "جانور آبزی"),
        WordClue("اسب", "جانوری تیزرو و اهلی"),
        WordClue("شیر", "جانور نیرومند و معروف به سلطان جنگل"),
        WordClue("روباه", "جانوری با دم پشمالو و زیرک"),
        WordClue("خرس", "جانوری بزرگ و پشمالو"),
        WordClue("گربه", "حیوان خانگیِ شکارچی موش"),
        WordClue("سگ", "حیوان باوفای خانگی"),
        WordClue("کتاب", "وسیله‌ای برای خواندن"),
        WordClue("دفتر", "وسیله نوشتن و یادداشت"),
        WordClue("مداد", "ابزار نوشتن و طراحی"),
        WordClue("دانش", "آگاهی و شناخت"),
        WordClue("مدرسه", "محل آموزش دانش‌آموزان"),
        WordClue("دانشگاه", "مرکز آموزش عالی"),
        WordClue("معلم", "آموزگار و راهنمای دانش‌آموز"),
        WordClue("دانشجو", "فردی که در دانشگاه درس می‌خواند"),
        WordClue("زبان", "وسیله گفت‌وگو و بیان"),
        WordClue("واژه", "واحدی از زبان دارای معنی"),
        WordClue("شعر", "سخن آهنگین و خیال‌انگیز"),
        WordClue("داستان", "روایتی از رویدادها"),
        WordClue("هنر", "آفرینش زیبایی"),
        WordClue("موسیقی", "هنر آواها و نواها"),
        WordClue("نقاشی", "هنر تصویرسازی با رنگ"),
        WordClue("سینما", "هنر نمایش فیلم"),
        WordClue("تاریخ", "دانش بررسی گذشته"),
        WordClue("فرهنگ", "آداب و اندیشه‌های یک جامعه"),
        WordClue("ایران", "کشوری در غرب آسیا"),
        WordClue("تهران", "پایتخت ایران"),
        WordClue("شیراز", "شهر شعر و باغ"),
        WordClue("اصفهان", "شهر تاریخی با زاینده‌رود"),
        WordClue("تبریز", "مرکز استان آذربایجان شرقی"),
        WordClue("مشهد", "شهر زیارتی خراسان رضوی"),
        WordClue("گیلان", "استان سرسبز شمال ایران"),
        WordClue("مازندران", "استان ساحلی جنوب خزر"),
        WordClue("انسان", "موجود اندیشمند"),
        WordClue("زندگی", "بودن و زیستن"),
        WordClue("امید", "انتظار خوشایند برای آینده"),
        WordClue("آزادی", "رهایی از اجبار"),
        WordClue("دوستی", "رابطه مهرآمیز میان دوستان"),
        WordClue("مهربانی", "رفتار همراه با مهر"),
        WordClue("خانواده", "گروه نزدیکان و خویشاوندان"),
        WordClue("مادر", "والد مهربان"),
        WordClue("پدر", "والد خانواده"),
        WordClue("کودک", "انسان خردسال"),
        WordClue("بازی", "سرگرمی و فعالیت تفریحی"),
        WordClue("ورزش", "فعالیت بدنی برای تندرستی"),
        WordClue("فوتبال", "ورزش گروهی با توپ"),
        WordClue("شنا", "ورزش و حرکت در آب"),
        WordClue("دوچرخه", "وسیله نقلیه دوچرخ"),
        WordClue("قطار", "وسیله نقلیه ریلی"),
        WordClue("هواپیما", "وسیله پرواز"),
        WordClue("کشتی", "وسیله بزرگ سفر دریایی"),
        WordClue("خیابان", "راهی درون شهر"),
        WordClue("بازار", "محل خرید و فروش"),
        WordClue("خانه", "محل زندگی خانواده"),
        WordClue("پنجره", "گشودگی دیوار برای نور و هوا"),
        WordClue("چراغ", "وسیله روشنایی"),
        WordClue("آینه", "وسیله بازتاب تصویر"),
        WordClue("ساعت", "وسیله سنجش زمان"),
        WordClue("تقویم", "جدول روزها و ماه‌های سال"),
        WordClue("بهداشت", "دانش حفظ تندرستی"),
        WordClue("سلامت", "تندرستی و بی‌بیماری"),
        WordClue("پزشک", "درمانگر بیماری‌ها"),
        WordClue("دارو", "ماده‌ای برای درمان یا پیشگیری"),
        WordClue("نان", "خوراکی تهیه‌شده از آرد"),
        WordClue("پنیر", "فرآورده لبنی"),
        WordClue("سیب", "میوه‌ای گرد و خوش‌خوراک"),
        WordClue("انار", "میوه‌ای سرخ و دانه‌دار"),
        WordClue("انگور", "میوه‌ای خوشه‌ای"),
        WordClue("هندوانه", "میوه بزرگ و آبدار تابستانی"),
        WordClue("خرما", "میوه شیرین نخل"),
        WordClue("زعفران", "ادویه خوش‌رنگ ایرانی"),
        WordClue("چای", "نوشیدنی گرم و پرطرفدار"),
        WordClue("قهوه", "نوشیدنی تهیه‌شده از دانه برشته"),
        WordClue("بهارستان", "نامی برای باغ و جایگاه بهاری"),
        WordClue("کتابخانه", "محل نگهداری و امانت کتاب"),
        WordClue("آفتاب", "نور و گرمای خورشید"),
        WordClue("سپیده", "روشنایی آغاز صبح"),
        WordClue("غروب", "پایان روشنایی روز"),
        WordClue("شب", "زمان تاریکی پس از روز"),
        WordClue("صبح", "آغاز روز"),
        WordClue("دما", "میزان گرمی یا سردی"),
        WordClue("باد", "هوای در حال حرکت"),
        WordClue("ابر", "توده شناور بخار آب در آسمان"),
        WordClue("رنگ", "ویژگی دیداری مانند سرخ و آبی"),
        WordClue("لبخند", "نشانه شادی بر چهره"),
        WordClue("خنده", "واکنش شادمانه انسان"),
        WordClue("اندیشه", "فرایند فکر کردن"),
        WordClue("خرد", "توانایی تشخیص و داوری"),
        WordClue("دانایی", "داشتن دانش و آگاهی"),
        WordClue("پرسش", "جمله‌ای برای درخواست پاسخ"),
        WordClue("پاسخ", "جواب یک پرسش")
    )

    fun generate(size: Int = 11, difficulty: PuzzleDifficulty = PuzzleDifficulty.MEDIUM, seed: Long = System.nanoTime()): CrosswordPuzzle {
        // Generate several independent layouts and keep the one with the most
        // genuinely playable (white) cells, rather than accepting the first sparse layout.
        return (0 until 24).map { attempt ->
            generateOnce(size, difficulty, seed + attempt * 104729L)
        }.maxWithOrNull(
            compareBy<CrosswordPuzzle> { occupiedCellCount(it.solution) }
                .thenBy { it.entries.size }
        ) ?: generateOnce(size, difficulty, seed)
    }

    private fun generateOnce(size: Int, difficulty: PuzzleDifficulty, seed: Long): CrosswordPuzzle {
        val random = Random(seed)
        val grid = Array(size) { arrayOfNulls<Char>(size) }
        val placed = mutableListOf<Placement>()
        val allWords = bank.mapNotNull { item ->
            val normalized = normalize(item.word)
            if (normalized.length in 2..size && normalized.all { it in 'آ'..'ی' || it == 'ء' }) WordClue(normalized, item.clue) else null
        }.distinctBy { it.word }
        val words = allWords.filter { item ->
            when (difficulty) {
                PuzzleDifficulty.EASY -> item.word.length in 2..5
                PuzzleDifficulty.MEDIUM -> item.word.length in 4..7
                PuzzleDifficulty.HARD -> item.word.length >= 6
            }
        }.ifEmpty { allWords }.shuffled(random).sortedByDescending { it.word.length }

        val first = words.firstOrNull { it.word.length <= size } ?: WordClue("جدول", "بازی واژه‌های متقاطع")
        val firstCol = (size - first.word.length) / 2
        for (i in first.word.indices) grid[size / 2][firstCol + i] = first.word[i]
        placed += Placement(size / 2, firstCol, WordDirection.ACROSS, first, 0, 0)

        val remaining = words.filterNot { it.word == first.word }.toMutableList()
        // Prioritize a fuller, playable crossword: allow more intersecting entries
        // and do not stop generation while most of the grid is still black.
        val maxWords = when {
            size <= 11 -> 36
            size <= 13 -> 48
            else -> 60
        }
        val maxFillRatio = when {
            size <= 11 -> 0.90
            size <= 13 -> 0.91
            else -> 0.92
        }
        val maxFilledCells = (size * size * maxFillRatio).toInt()
        var progress = true
        while (remaining.isNotEmpty() && progress && placed.size < maxWords) {
            progress = false
            val candidates = remaining.toList()
            for (word in candidates) {
                if (placed.size >= maxWords) break
                val options = findPlacements(grid, word, size, random, placed)
                val best = options.sortedByDescending { it.score }.firstOrNull { candidate ->
                    val addedCells = word.word.indices.count { i ->
                        val rr = candidate.row + if (candidate.direction == WordDirection.DOWN) i else 0
                        val cc = candidate.col + if (candidate.direction == WordDirection.ACROSS) i else 0
                        grid[rr][cc] == null
                    }
                    occupiedCellCount(grid) + addedCells <= maxFilledCells
                }
                if (best != null) {
                    for (i in word.word.indices) {
                        val r = best.row + if (best.direction == WordDirection.DOWN) i else 0
                        val c = best.col + if (best.direction == WordDirection.ACROSS) i else 0
                        grid[r][c] = word.word[i]
                    }
                    placed += best
                    remaining.remove(word)
                    progress = true
                }
            }
        }

        val sorted = placed.sortedWith(compareBy<Placement> { it.row }.thenBy { it.col }.thenBy { it.direction.ordinal })
        val numberByStart = linkedMapOf<Int, Int>()
        sorted.forEach { p ->
            val key = p.row * size + p.col
            if (key !in numberByStart) numberByStart[key] = numberByStart.size + 1
        }
        val numbered = sorted.map { p ->
            ClueEntry(p.source.word, p.source.clue, p.direction, p.row, p.col, numberByStart[p.row * size + p.col] ?: 0)
        }
        return CrosswordPuzzle(size, grid, numbered)
    }

    private fun findPlacements(
        grid: Array<Array<Char?>>,
        word: WordClue,
        size: Int,
        random: Random,
        placed: List<Placement>
    ): List<Placement> {
        val options = mutableListOf<Placement>()
        for (r in 0 until size) for (c in 0 until size) {
            val existing = grid[r][c] ?: continue
            for (i in word.word.indices) {
                if (word.word[i] != existing) continue
                for (direction in WordDirection.values()) {
                    val startR = r - if (direction == WordDirection.DOWN) i else 0
                    val startC = c - if (direction == WordDirection.ACROSS) i else 0
                    if (!isValid(grid, word.word, startR, startC, direction, size)) continue
                    val crossingCoordinates = word.word.indices.map { j ->
                        (startR + if (direction == WordDirection.DOWN) j else 0) to
                            (startC + if (direction == WordDirection.ACROSS) j else 0)
                    }.filter { (rr, cc) -> grid[rr][cc] != null }
                    val perpendicularCells = placed.filter { it.direction != direction }.flatMap { p ->
                        p.source.word.indices.map { j ->
                            (p.row + if (p.direction == WordDirection.DOWN) j else 0) to
                                (p.col + if (p.direction == WordDirection.ACROSS) j else 0)
                        }
                    }.toSet()
                    if (crossingCoordinates.any { it !in perpendicularCells }) continue
                    val crossings = crossingCoordinates.count { it in perpendicularCells }
                    if (crossings == 0) continue
                    val center = size / 2
                    val distance = kotlin.math.abs(startR - center) + kotlin.math.abs(startC - center)
                    options += Placement(startR, startC, direction, word, crossings, crossings * 100 - distance + random.nextInt(0, 12))
                }
            }
        }
        return options
    }

    private fun isValid(
        grid: Array<Array<Char?>>,
        word: String,
        row: Int,
        col: Int,
        direction: WordDirection,
        size: Int
    ): Boolean {
        val endR = row + if (direction == WordDirection.DOWN) word.length - 1 else 0
        val endC = col + if (direction == WordDirection.ACROSS) word.length - 1 else 0
        if (row < 0 || col < 0 || endR >= size || endC >= size) return false

        val beforeR = row - if (direction == WordDirection.DOWN) 1 else 0
        val beforeC = col - if (direction == WordDirection.ACROSS) 1 else 0
        val afterR = endR + if (direction == WordDirection.DOWN) 1 else 0
        val afterC = endC + if (direction == WordDirection.ACROSS) 1 else 0
        if (beforeR in 0 until size && beforeC in 0 until size && grid[beforeR][beforeC] != null) return false
        if (afterR in 0 until size && afterC in 0 until size && grid[afterR][afterC] != null) return false

        for (i in word.indices) {
            val r = row + if (direction == WordDirection.DOWN) i else 0
            val c = col + if (direction == WordDirection.ACROSS) i else 0
            val current = grid[r][c]
            if (current != null && current != word[i]) return false
            if (current == null) {
                if (direction == WordDirection.ACROSS) {
                    if (r > 0 && grid[r - 1][c] != null) return false
                    if (r < size - 1 && grid[r + 1][c] != null) return false
                } else {
                    if (c > 0 && grid[r][c - 1] != null) return false
                    if (c < size - 1 && grid[r][c + 1] != null) return false
                }
            }
        }
        return true
    }

    private fun occupiedCellCount(grid: Array<Array<Char?>>): Int =
        grid.sumOf { row -> row.count { it != null } }

    private fun occupiedCellCount(solution: Array<Array<Char?>>): Int =
        solution.sumOf { row -> row.count { it != null } }

    private fun normalize(value: String): String =
        value.replace("‌", "").replace("ي", "ی").replace("ك", "ک").trim()
}
