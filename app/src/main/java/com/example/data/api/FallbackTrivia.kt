package com.example.data.api

import com.example.data.model.Question
import com.example.data.model.QuizCategory

object FallbackTrivia {
    val backupQuestions: Map<String, List<Question>> = mapOf(
        "general" to listOf(
            Question(
                questionText = "پایتخت تاریخی و زیبای کشور ایتالیا کدام شهر است؟",
                options = listOf("پاریس", "رم", "مادرید", "برلین"),
                correctAnswerIndex = 1,
                category = "general",
                fact = "رُم به عنوان 'شهر ابدی' شناخته می‌شود و تاریخی بالغ بر ۲۵۰۰ سال دارد."
            ),
            Question(
                questionText = "بزرگ‌ترین اقیانوس روی کره زمین چه نام دارد؟",
                options = listOf("اقیانوس اطلس", "اقیانوس هند", "اقیانوس آرام", "اقیانوس منجمد شمالی"),
                correctAnswerIndex = 2,
                category = "general",
                fact = "اقیانوس آرام بیش از یک سوم تمام پهنه کره زمین را پوشش می‌دهد و عمیق‌ترین بخش‌های جهان در آن قرار دارد."
            ),
            Question(
                questionText = "کدام رنگ حاصل ترکیب دو رنگ زرد و آبی است؟",
                options = listOf("قرمز", "نارنجی", "بنفش", "سبز"),
                correctAnswerIndex = 3,
                category = "general",
                fact = "سبز یک رنگ ثانویه است و در طبیعت به دلیل وجود کلروفیل در گیاهان بسیار رایج است."
            ),
            Question(
                questionText = "کدام حیوان به عنوان سلطان جنگل شناخته می‌شود اما معمولاً در دشت‌ها زندگی می‌کند؟",
                options = listOf("ببر", "شیر", "پلنگ", "فیل"),
                correctAnswerIndex = 1,
                category = "general",
                fact = "شیرها خلاف لقب خود بیشتر در چمنزارها و دشت‌های باز آفریقا اتراق می‌کنند تا جنگل‌های انبوه."
            ),
            Question(
                questionText = "طولانی‌ترین رودخانه جهان چه نام دارد؟",
                options = listOf("آمازون", "نیل", "یانگ‌تسه", "میسیسیپی"),
                correctAnswerIndex = 1,
                category = "general",
                fact = "رود نیل حدود ۶,۶۹۵ کیلومتر طول دارد و از میان یازده کشور آفریقایی عبور می‌کند."
            )
        ),
        "science" to listOf(
            Question(
                questionText = "کدام سیاره در منظومه شمسی به عنوان 'سیاره سرخ' معروف است؟",
                options = listOf("زهره", "مشتری", "مریخ", "زحل"),
                correctAnswerIndex = 2,
                category = "science",
                fact = "رنگ سرخ سیاره مریخ ناشی از مقادیر زیاد اکسید آهن (زنگ آهن) در سطح آن است."
            ),
            Question(
                questionText = "سخت‌ترین ماده طبیعی کشف‌شده روی زمین چیست؟",
                options = listOf("آهن", "گرافیت", "کوارتز", "الماس"),
                correctAnswerIndex = 3,
                category = "science",
                fact = "الماس از اتم‌های کربن تحت فشار شدید زمین ساخته می‌شود و تنها توسط الماس دیگری برش می‌خورد."
            ),
            Question(
                questionText = "چه نیرویی باعث می‌شود اجسام به سمت زمین سقوط کنند؟",
                options = listOf("نیروی گرانش", "نیروی مغناطیسی", "نیروی اصطکاک", "نیروی گریز از مرکز"),
                correctAnswerIndex = 0,
                category = "science",
                fact = "قانون جهانی گرانش اولین بار توسط اسحاق نیوتن به جامعه علمی معرفی شد."
            ),
            Question(
                questionText = "کدام گاز بخش اعظم جو زمین را تشکیل می‌دهد؟",
                options = listOf("اکسیژن", "نیتروژن", "دی‌اکسید کربن", "هیدروژن"),
                correctAnswerIndex = 1,
                category = "science",
                fact = "حدود ۷۸ درصد اتمسفر زمین از نیتروژن و تنها ۲۱ درصد آن از اکسیژن ساخته شده است."
            ),
            Question(
                questionText = "کدام اندام در بدن انسان وظیفه پمپاژ خون را بر عهده دارد؟",
                options = listOf("مغز", "ریه", "کبد", "قلب"),
                correctAnswerIndex = 3,
                category = "science",
                fact = "قلب انسان در طول روز حدود ۱۰۰,۰۰۰ بار می‌تپد تا اکسیژن لازم را به تمام بافت‌ها برساند."
            )
        ),
        "art" to listOf(
            Question(
                questionText = "اثر معروف 'مونالیزا' کار کدام هنرمند برجسته تاریخ است؟",
                options = listOf("میکل‌آنژ", "ون‌گوگ", "لئوناردو داوینچی", "پابلو پیکاسو"),
                correctAnswerIndex = 2,
                category = "art",
                fact = "لئوناردو داوینچی این شاهکار را در قرن ۱۶ میلادی خلق کرد و هم‌اکنون در موزه لوور پاریس نگهداری می‌شود."
            ),
            Question(
                questionText = "کدام کشور به عنوان زادگاه هنر تئاتر و بازیگری باستان شناخته می‌شود؟",
                options = listOf("ایتالیا", "یونان", "مصر", "فرانسه"),
                correctAnswerIndex = 1,
                category = "art",
                fact = "تئاتر غربی ریشه در یونان باستان و جشن‌های آئینی آنها در حدود ۲۵۰۰ سال پیش دارد."
            ),
            Question(
                questionText = "فیلم سینمایی ایرانی 'جدایی نادر از سیمین' برنده جایزه اسکار توسط کدام کارگردان ساخته شده است؟",
                options = listOf("عباس کیارستمی", "جعفر پناهی", "اصغر فرهادی", "داریوش مهرجویی"),
                correctAnswerIndex = 2,
                category = "art",
                fact = "این فیلم اولین فیلم تاریخ سینمای ایران بود که توانست جایزه اسکار بهترین فیلم بین‌المللی را برنده شود."
            ),
            Question(
                questionText = "ساز زهی اصیل ایرانی که با مضراب نواخته می‌شود و دارای سه سیم اصلی (و بعداً چهار سیم) است چیست؟",
                options = listOf("سه تار", "سنتور", "کمانچه", "قانون"),
                correctAnswerIndex = 0,
                category = "art",
                fact = "سیم چهارم سه‌تار توسط ابوالحسن صبا به نام 'سیم مشتاق' نامگذاری و رواج پیدا کرد."
            ),
            Question(
                questionText = "سبک هنری 'پابلو پیکاسو' که در آن اشکال هندسی برای ترسیم چهره و اجسام به کار می‌رود چه نام دارد؟",
                options = listOf("امپرسیونیسم", "سوررئالیسم", "کوبیسم", "رئالیسم"),
                correctAnswerIndex = 2,
                category = "art",
                fact = "کوبیسم انقلابی در نقاشی و مجسمه‌سازی اروپا پدید آورد و فضا را به شکل دوبعدی بازسازی کرد."
            )
        ),
        "sports" to listOf(
            Question(
                questionText = "پرافتخارترین کشور در تاریخ مسابقات جام جهانی فوتبال کدام است؟",
                options = listOf("آلمان", "برزیل", "ایتالیا", "آرژانتین"),
                correctAnswerIndex = 1,
                category = "sports",
                fact = "برزیل با کسب ۵ عنوان قهرمانی در سال‌های ۱۹۵۸، ۱۹۶۲، ۱۹۷۰، ۱۹۹۴ و ۲۰۰۲ پرافتخارترین تیم فوتبال دنیاست."
            ),
            Question(
                questionText = "هر مسابقه استاندارد بسکتبال شامل چند کوارتر است؟",
                options = listOf("۲ کوارتر", "۳ کوارتر", "۴ کوارتر", "۶ کوارتر"),
                correctAnswerIndex = 2,
                category = "sports",
                fact = "در مسابقات NBA هر کوارتر ۱۲ دقیقه و در مسابقات فیبا (FIBA) ده دقیقه طول می‌کشد."
            ),
            Question(
                questionText = "ورزش سنتی و باستانی ایرانیان که در 'زورخانه' انجام می‌شود چه نام دارد؟",
                options = listOf("چوگان", "کشتی پهلوانی", "وزنه‌برداری", "کبدی"),
                correctAnswerIndex = 1,
                category = "sports",
                fact = "کشتی پهلوانی و آیین‌های زورخانه‌ای در یونسکو به عنوان میراث فرهنگی ناملموس ایران به ثبت رسیده است."
            ),
            Question(
                questionText = "مسابقات المپیک تابستانی به طور معمول هر چند سال یک‌بار برگزار می‌شود؟",
                options = listOf("۲ سال", "۴ سال", "۵ سال", "۳ سال"),
                correctAnswerIndex = 1,
                category = "sports",
                fact = "مسابقات المپیک ریشه در یونان باستان دارد و از سال ۱۸۹۶ به شکل نوین امروزی احیا شده است."
            ),
            Question(
                questionText = "در شطرنج، کدام مهره بیشترین آزادی حرکت را به صورت قطری، افقی و عمودی دارد؟",
                options = listOf("شاه", "وزیر", "رخ", "اسب"),
                correctAnswerIndex = 1,
                category = "sports",
                fact = "وزیر قوی‌ترین مهره هجومی شطرنج است و ترکیب قدرت رخ و فیل را دارد."
            )
        ),
        "history" to listOf(
            Question(
                questionText = "پایه‌گذار سلسله هخامنشیان و نویسنده اولین منشور حقوق بشر جهان که بود؟",
                options = listOf("داریوش بزرگ", "خشایارشا", "کوروش بزرگ", "اردشیر اول"),
                correctAnswerIndex = 2,
                category = "history",
                fact = "منشور کوروش بزرگ پس از فتح بابل در سال ۵۳۹ پیش از میلاد نگاشته شد و استوانه گلی آن در موزه بریتانیا است."
            ),
            Question(
                questionText = "کدام رویداد تاریخی در سال ۱۹۱۴ آغاز شد و بخش عمده اروپا و جهان را درگیر خود کرد؟",
                options = listOf("جنگ جهانی اول", "جنگ جهانی دوم", "انقلاب فرانسه", "کشف قاره آمریکا"),
                correctAnswerIndex = 0,
                category = "history",
                fact = "جنگ جهانی اول با ترور آرشیدوک فرانتس فردیناند ولیعهد اتریش آغاز شد و تا سال ۱۹۱۸ ادامه داشت."
            ),
            Question(
                questionText = "سلسله تاریخی 'صفویان' کدام مذهب را به عنوان مذهب رسمی کشور ایران اعلام کردند؟",
                options = listOf("تسنن", "مسیحیت", "تشیع", "زرتشتی"),
                correctAnswerIndex = 2,
                category = "history",
                fact = "شاه اسماعیل اول با تاج‌گذاری در تبریز، تشیع را مذهب رسمی ایران قرار داد و کشور را متحد ساخت."
            ),
            Question(
                questionText = "دیوار بزرگ چین در ابتدا برای محافظت در برابر حملات کدام اقوام ساخته شده بود؟",
                options = listOf("رومی‌ها", "مغول‌ها و صحرانشینان شمالی", "ایرانی‌ها", "هندی‌ها"),
                correctAnswerIndex = 1,
                category = "history",
                fact = "این دیوار عظیم بیش از ۲۱ هزار کیلومتر طول دارد و یکی از عجایب هفتگانه جدید جهان است."
            ),
            Question(
                questionText = "کدام دانشمند بزرگ ایرانی در دوران سامانیان کتاب قوانین پزشکی 'قانون' را تالیف کرد؟",
                options = listOf("زکریای رازی", "ابوریحان بیرونی", "خیام", "ابوعلی سینا"),
                correctAnswerIndex = 3,
                category = "history",
                fact = "ابوعلی سینا (پورسینا) پدر علوم پزشکی مدرن شناخته می‌شود و کتاب قانون او قرن‌ها در دانشگاه‌های اروپا تدریس می‌شد."
            )
        ),
        "literature" to listOf(
            Question(
                questionText = "نویسنده اثر حماسی گران‌قدر 'شاهنامه' که زبان فارسی را زنده نگه داشت کیست؟",
                options = listOf("حافظ", "سعدی", "مولوی", "فردوسی"),
                correctAnswerIndex = 3,
                category = "literature",
                fact = "فردوسی بزرگ حدود ۳۰ سال از عمر خود را صرف سرایش شاهنامه کرد تا تاریخ و زبان پارسی را زنده کند."
            ),
            Question(
                questionText = "کتاب شعر جاودان 'گلستان' و 'بوستان' شاهکار کدام شاعر شیوا سخن ایرانی است؟",
                options = listOf("سعدی شیرازی", "حافظ شیرازی", "عطار نیشابوری", "محتشم کاشانی"),
                correctAnswerIndex = 0,
                category = "literature",
                fact = "سعدی شیرازی ملقب به 'استاد سخن' بوستان را به نظم و گلستان را به نثر مسجع تالیف نمود."
            ),
            Question(
                questionText = "کدام شاعر نامدار ایرانی به داشتن غزل‌های عرفانی و دیوان فال مشهور است؟",
                options = listOf("سهراب سپهری", "حافظ شیرازی", "رودکی", "خیام نیشابوری"),
                correctAnswerIndex = 1,
                category = "literature",
                fact = "شمس‌الدین محمد حافظ شیرازی ملقب به لسان‌الغیب، محبوب‌ترین دیوان غزل را در بین خانواده‌های ایرانی دارد."
            ),
            Question(
                questionText = "شاعر پرآوازه ربایات که محاسبات تقویم دقیق جلالی را نیز انجام داد که بود؟",
                options = listOf("سنایی", "خیام نیشابوری", "نظامی گنجوی", "صائب تبریزی"),
                correctAnswerIndex = 1,
                category = "literature",
                fact = "غیاث‌الدین ابوالفتح عُمَر خیام، ستاره‌شناس، ریاضی‌دان و شاعر بود که رباعیات تامل‌برانگیزی سروده است."
            ),
            Question(
                questionText = "کتاب مثنوی معنوی اثر گران‌بهای کدام عارف گران‌قدر جهان اسلام است؟",
                options = listOf("جامی", "باباطاهر", "مولانا جلال‌الدین بلخی", "وحشی بافقی"),
                correctAnswerIndex = 2,
                category = "literature",
                fact = "مولانا با شمس تبریزی دیداری تاریخی داشت که طوفانی بزرگ در شعر و سلوک معنوی او به راه انداخت."
            )
        )
    )

    fun getQuestionsForCategory(categoryId: String, count: Int = 5): List<Question> {
        val questions = backupQuestions[categoryId] ?: backupQuestions["general"]!!
        return questions.shuffled().take(count)
    }
}
