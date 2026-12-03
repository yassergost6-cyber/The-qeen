package com.example.data

import com.example.R
import com.example.model.CityLandmark
import com.example.model.CityLocationInfo
import com.example.model.CourseItem
import com.example.model.ExpertProfile
import com.example.model.OfferTickerItem
import com.example.model.PartnerCompany
import com.example.model.PortfolioCategory
import com.example.model.PortfolioItem
import com.example.model.ServiceItem
import com.example.model.TraineeReview

object HibaRepository {
  val expertProfile =
    ExpertProfile(
      brandName = "Hiba cristal",
      tagline = "اكتشفي جمالك… وطوّري مهاراتك",
      fullName = "الآنسة زيان صفاء سهام",
      shortName = "زيان صفاء سهام",
      specialty = "خبيرة في التجميل والماكياج وتكوين المتدربات",
      phone = "0553010990",
      email = "zianesafaa6",
      quote =
        "خبيرة في مجال التجميل والماكياج، تقدم خدمات تجميلية ودورات تكوينية لمساعدة النساء على تطوير مهاراتهن واكتشاف أسلوبهن الخاص في عالم الجمال.",
      experiences =
        listOf(
          "تطبيق فنون الماكياج وإطلالات المناسبات بأسلوب عصري متوازن",
          "الإشراف المباشر على تكوين المتدربات خطوة بخطوة في الورشات العملية",
          "التدريب المكثف في رشم الحنة، تركيب الرموش، الحواجب، والأظافر",
        ),
      specializations =
        listOf(
          "التجميل والماكياج",
          "رشم الحنة",
          "تركيب الرموش",
          "تركيب الأظافر",
          "أظافر الصلاة",
          "باك الحواجب",
        ),
    )

  val courses: List<CourseItem> =
    listOf(
      CourseItem(
        id = "beauty_pack",
        title = "دورة التجميل",
        duration = "3 أيام",
        priceText = "17000 دج",
        originalPriceText = "21000 دج",
        priceNote = "كلشي مع بعض (أو كل حاجة وحدها بـ 700 ألف)",
        description =
          "تكوين عملي متكامل في أساسيات وتقنيات التجميل، مع إمكانية دراسة كل وحدة بمفردها أو الاستفادة من الباك الشامل بسعر مخفض.",
        badgeLabel = "تخفيض الباك الشامل",
        isFeaturedOffer = true,
      ),
      CourseItem(
        id = "henna",
        title = "رشم الحنة",
        duration = "3 أيام",
        priceText = "700 ألف",
        priceNote = "7,000 دج — تكوين وتطبيق عملي",
        description =
          "تعلم فنون رشم الحنة التقليدية والعصرية، وإتقان الخطوط والزخارف الدقيقة باحترافية على مدى 3 أيام.",
        badgeLabel = "ورشة تطبيقية",
      ),
      CourseItem(
        id = "lashes",
        title = "تركيب الرموش",
        duration = "يومين",
        priceText = "700 ألف",
        priceNote = "7,000 دج — تدريب عملي مكثف",
        description =
          "تقنيات تركيب الرموش بأنواعها بأسلوب آمن ومتقن يراعي شكل العين ويمنح نظرة جذابة وطبيعية.",
        badgeLabel = "تطبيق مباشر",
      ),
      CourseItem(
        id = "nails",
        title = "تركيب الأظافر",
        duration = "4 أيام",
        priceText = "17000 دج",
        priceNote = "دورة شاملة لمدة 4 أيام",
        description =
          "برنامج شامل لمدة 4 أيام لتعلم تحضير الظفر، التركيب، التشكيل، والتزيين الاحترافي بلمسات عصرية ثابتة.",
        badgeLabel = "تكوين متكامل",
      ),
      CourseItem(
        id = "prayer_nails",
        title = "أظافر الصلاة",
        duration = "يومين",
        priceText = "تواصلي للاستفسار",
        priceNote = "دورة تطبيقية لمدة يومين",
        description =
          "تقنية عملية ومرتبة لتنفيذ أظافر الصلاة بمظهر طبيعي وأنيق وسهولة في التركيب والإزالة.",
        badgeLabel = "دورة متخصصة",
      ),
      CourseItem(
        id = "brows_pack",
        title = "باك الحواجب",
        duration = "يوم كامل",
        priceText = "700 ألف",
        priceNote = "7,000 دج — يوم تكويني مكثف",
        description =
          "تكوين مكثف ليوم كامل لإتقان رسم وتنسيق الحواجب بما يتناسب مع تقاسيم الوجه وإبراز جمال النظرة.",
        badgeLabel = "ورشة مكثفة",
      ),
    )

  val services: List<ServiceItem> =
    listOf(
      ServiceItem(
        id = "srv_makeup",
        title = "خدمات التجميل والماكياج",
        description = "إطلالات ناعمة أو فاخرة للمناسبات والسهرات والعرائس مع ثبات وتناسق عالٍ.",
        tag = "حجز مسبق",
      ),
      ServiceItem(
        id = "srv_henna_lashes_brows",
        title = "رشم الحنة وتركيب الرموش والحواجب",
        description = "جلسات متقنة لرشم الحنة، تركيب الرموش، وتنسيق الحواجب لإبراز جمالكِ الطبيعي.",
        tag = "خدمة متاحة",
      ),
      ServiceItem(
        id = "srv_nails",
        title = "العناية وتركيب الأظافر وأظافر الصلاة",
        description = "تصاميم أنيقة ومرتبة للأظافر حسب اختياركِ سواء التركيب الكامل أو أظافر الصلاة.",
        tag = "مواعيد خاصة",
      ),
    )

  val portfolioItems: List<PortfolioItem> =
    listOf(
      PortfolioItem(
        id = "port_1",
        title = "إطلالة تجميل متكاملة",
        categoryLabel = "التجميل والماكياج",
        category = PortfolioCategory.MAKEUP_LASHES,
        description = "تطبيق متوازن للماكياج يبرز الملامح الطبيعية مع إضاءة ناعمة وثبات طويل.",
        imageRes = R.drawable.img_portfolio_makeup,
      ),
      PortfolioItem(
        id = "port_2",
        title = "رشم حنة وزخارف دقيقة",
        categoryLabel = "الأظافر والحنة",
        category = PortfolioCategory.NAILS_HENNA,
        description = "نقوش حنة أنيقة بتفاصيل عصرية وتقليدية متقنة تناسب المناسبات والأفراح.",
        imageRes = R.drawable.img_portfolio_henna_nails,
      ),
      PortfolioItem(
        id = "port_3",
        title = "باك الحواجب وتركيب الرموش",
        categoryLabel = "التجميل والرموش والحواجب",
        category = PortfolioCategory.MAKEUP_LASHES,
        description = "إبراز جمال العين بتركيب رموش متوازن مع رسم وتنسيق الحواجب بدقة.",
        imageRes = R.drawable.img_portfolio_makeup,
      ),
      PortfolioItem(
        id = "port_4",
        title = "تركيب الأظافر وأظافر الصلاة",
        categoryLabel = "الأظافر والحنة",
        category = PortfolioCategory.NAILS_HENNA,
        description = "تشطيب أنيق للأظافر بألوان هادئة مع خيارات عملية لأظافر الصلاة.",
        imageRes = R.drawable.img_portfolio_henna_nails,
      ),
      PortfolioItem(
        id = "port_5",
        title = "ورشة التطبيق العملي للمتدربات",
        categoryLabel = "ورشات التكوين",
        category = PortfolioCategory.TRAINING,
        description = "جلسات تطبيق مباشر بإشراف الآنسة زيان صفاء سهام لتصحيح الخطوات وإتقان المهارة.",
        imageRes = R.drawable.img_hero_beauty,
      ),
    )

  val reviews: List<TraineeReview> =
    listOf(
      TraineeReview(
        id = "rev_1",
        quote =
          "أخذت باك التجميل كامل بـ 17000 دج وكانت الدورة غنية جدًا بالتطبيق العملي. شرح الآنسة زيان صفاء سهام واضح ومشجع.",
        author = "متدربة في دورة التجميل",
      ),
      TraineeReview(
        id = "rev_2",
        quote =
          "تعلمت رشم الحنة في 3 أيام بطريقة سلسة وبسيطة، واليوم أصبحت أشتغل بثقة كبيرة في المناسبات.",
        author = "متدربة في دورة رشم الحنة",
      ),
      TraineeReview(
        id = "rev_3",
        quote =
          "دورة تركيب الأظافر لمدة 4 أيام ممتازة جدًا، والتدريب على أظافر الصلاة وتركيب الرموش كان عمليًا خطوة بخطوة.",
        author = "خريجة دورات الأظافر والرموش",
      ),
    )

  val bookingSubjectOptions: List<String> =
    courses.map { "${it.title} — ${it.duration} (${it.priceText})" } +
      services.map { it.title }

  val contractedPartners: List<PartnerCompany> =
    listOf(
      PartnerCompany(
        id = "partner_nibal",
        name = "شركة Nibal",
        subtitle = "شريك استراتيجي في تجهيز مستحضرات التجميل الاحترافية ودعم الورشات التطبيقية.",
        sectorTag = "تعاقد رسمي",
      ),
      PartnerCompany(
        id = "partner_hasnaoui",
        name = "شركة حسناوي",
        subtitle = "شريك التطوير المؤسسي والمشاريع المعتمدة لتمكين المتدربات ودعم الفعاليات.",
        sectorTag = "تعاقد رسمي",
      ),
      PartnerCompany(
        id = "partner_infinity",
        name = "شركة Infinity",
        subtitle = "شريك البرامج التكوينية الحديثة والتقنيات المتطورة في التجميل والماكياج.",
        sectorTag = "تعاقد رسمي",
      ),
    )

  val animatedOffers: List<OfferTickerItem> =
    listOf(
      OfferTickerItem(
        id = "offer_beauty_pack",
        badge = "تخفيض الباك",
        title = "عرض دورة التجميل (3 أيام) بـ 17000 دج بدلًا من 21000 دج — كلشي مع بعض!",
        targetSubject = "دورة التجميل — 3 أيام (17000 دج)",
      ),
      OfferTickerItem(
        id = "offer_henna",
        badge = "700 ألف",
        title = "ورشة رشم الحنة لمدة 3 أيام بـ 700 ألف فقط مع تطبيق عملي مباشر",
        targetSubject = "رشم الحنة — 3 أيام (700 ألف)",
      ),
      OfferTickerItem(
        id = "offer_lashes",
        badge = "عرض مميز",
        title = "دورة تركيب الرموش لمدة يومين بـ 700 ألف — احترافية وثبات عالٍ",
        targetSubject = "تركيب الرموش — يومين (700 ألف)",
      ),
      OfferTickerItem(
        id = "offer_brows",
        badge = "يوم مكثف",
        title = "باك الحواجب ليوم كامل بـ 700 ألف — رسم وتنسيق متقن",
        targetSubject = "باك الحواجب — يوم كامل (700 ألف)",
      ),
      OfferTickerItem(
        id = "offer_nails",
        badge = "4 أيام",
        title = "دورة تركيب الأظافر 4 أيام بـ 17000 دج + ورشة أظافر الصلاة (يومين)",
        targetSubject = "تركيب الأظافر — 4 أيام (17000 دج)",
      ),
      OfferTickerItem(
        id = "offer_partners",
        badge = "تعاقد رسمي",
        title = "مشروع متعاقد مع شركات Nibal و حسناوي و Infinity — مزايا وعروض حصرية بسيدي بلعباس",
        targetSubject = "دورة التجميل — 3 أيام (17000 دج)",
      ),
    )

  val sidiBelAbbesInfo =
    CityLocationInfo(
      cityName = "سيدي بلعباس",
      countryName = "الجزائر",
      districtName = "وسط مدينة سيدي بلعباس",
      coordinatesText = "35.1977° N, 0.6305° W",
      latitude = 35.1977,
      longitude = -0.6305,
    )

  val sidiBelAbbesLandmarks: List<CityLandmark> =
    listOf(
      CityLandmark(
        id = "lm_hiba_studio",
        name = "Hiba cristal — مقر التكوين والجمال",
        subtitle = "وسط مدينة سيدي بلعباس • خدمات وتكوين بإشراف الآنسة زيان صفاء سهام",
        relX = 0.50f,
        relY = 0.48f,
        isMainStudio = true,
      ),
      CityLandmark(
        id = "lm_1er_novembre",
        name = "ساحة أول نوفمبر 1954",
        subtitle = "قلب مدينة سيدي بلعباس التجاري",
        relX = 0.43f,
        relY = 0.35f,
      ),
      CityLandmark(
        id = "lm_rocher",
        name = "حي الصخرة",
        subtitle = "الجهة الشرقية لمدينة سيدي بلعباس",
        relX = 0.72f,
        relY = 0.30f,
      ),
      CityLandmark(
        id = "lm_oran_road",
        name = "طريق وهران",
        subtitle = "المحور الشمالي لمدخل سيدي بلعباس",
        relX = 0.28f,
        relY = 0.22f,
      ),
      CityLandmark(
        id = "lm_wiam",
        name = "حي الوئام والحديقة",
        subtitle = "المنطقة الجامعية والمساحات الخضراء",
        relX = 0.28f,
        relY = 0.70f,
      ),
      CityLandmark(
        id = "lm_tlemcen_road",
        name = "طريق تلمسان",
        subtitle = "المحور الجنوبي الغربي للمدينة",
        relX = 0.72f,
        relY = 0.74f,
      ),
    )
}

