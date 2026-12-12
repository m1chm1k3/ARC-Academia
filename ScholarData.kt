package com.arc.academia.ui

data class Scholarship(
    val id: String,
    val name: String,
    val region: String,
    val place: String,
    val coverage: String,
    val level: String,
    val summary: String,
    val eligibility: String,
    val covers: String,
    val how: String,
    val timeline: String,
    val tips: String,
    val url: String
)

data class PrepItem(val id: String, val text: String)
data class PrepPhase(val title: String, val items: List<PrepItem>)
data class MajorGuide(val name: String, val about: String, val build: String, val careers: String, val examples: String)
data class GuideLink(val title: String, val desc: String, val url: String)

object ScholarDb {
    val regions = listOf("USA", "UK", "Canada", "Asia", "Europe")

    const val CHECKED = "Built for students who graduate high school in 2030 and start university in 2030. The 2030 rules are not published yet, so the details show recent cycles. Only fully or partially funded programs are listed. Confirm on each official page, and use Refresh and Search to find new ones."

    val all: List<Scholarship> = listOf(
        Scholarship("us_needblind", "Need-blind US universities", "USA", "United States",
            "Need-based, full need met", "Undergraduate",
            "A small group of US universities admit international students without looking at their ability to pay, then give grants that cover the financial need your family shows. This is the most realistic route to a nearly free US degree.",
            "Any international student who is admitted. Admission is very competitive: top grades, strong test results, standout projects and essays.",
            "Grant aid sized to your family's demonstrated need, which can cover tuition, housing, food and more. Grants, not loans.",
            "Apply through the Common App, submit the financial aid forms the school requires (often the CSS Profile) and apply for aid at the same time as admission.",
            "Recent cycles: early round closed around 1 November, regular round around early January. Expect the 2030 entry to follow the same pattern.",
            "Commonly listed as need-blind for international applicants: Harvard, Yale, Princeton, MIT, Amherst, Dartmouth, Bowdoin and Brown. Policies change, so verify each one.",
            "https://studyinternational.com/news/need-blind-universities-in-the-us/"),
        Scholarship("us_merit", "Merit aid at US universities", "USA", "United States",
            "Partial to large", "Undergraduate",
            "Many US universities that are not need-blind still give merit scholarships to strong international applicants, sometimes covering a large share of tuition.",
            "Varies by university. Usually strong grades, test scores and a clear academic profile.",
            "Usually partial tuition, often renewable each year if you keep your grades.",
            "Apply to each university and read its international financial aid page. Some awards need a separate form or essay.",
            "Merit consideration is often tied to early application deadlines in the autumn, so apply early.",
            "Compare net price, not sticker price. EducationUSA advisers (in Indonesia through AMINEF) give free guidance.",
            "https://educationusa.state.gov"),
        Scholarship("uk_ucas", "UK university international scholarships", "UK", "United Kingdom",
            "Partial", "Undergraduate",
            "Most UK undergraduate funding for international students comes from individual universities as partial awards. Fully funded undergraduate places are rare, so plan to combine a partial award with other support.",
            "Set by each university. Typically strong predicted grades or IB scores, a high English test result, and sometimes an essay or interview.",
            "Often a fee reduction or a fixed amount per year. Living costs are usually not covered.",
            "Apply through UCAS. Many universities consider you for scholarships automatically; others need a form after an offer.",
            "UCAS main deadline is in January. Oxford, Cambridge and some courses close in mid-October.",
            "Strong courses for your interests: Economics, Finance, Mathematics, Actuarial Science and Computer Science.",
            "https://www.ucas.com"),
        Scholarship("ca_pearson", "Lester B. Pearson International Scholarship", "Canada", "University of Toronto",
            "Full ride", "Undergraduate",
            "One of the largest scholarships for international undergraduates in Canada. About 37 students a year receive four years of support at the University of Toronto.",
            "International students in their final year of high school who need a Canadian study permit. Your school must nominate you. Selection looks at academics, creativity, leadership and impact on your school and community.",
            "Tuition, books, incidental fees and full residence support for four years.",
            "Ask your school to nominate you, apply to Toronto, then complete the scholarship application using your private link. Applications written with generative AI are disqualified.",
            "Recent cycle (2027 entry): nomination by 9 October 2026, admission by 16 October, scholarship application by 6 November. The 2030 cycle will likely fall in autumn 2029.",
            "Ask your school counsellor early whether your school takes part in nominations. Show real leadership, not just a long activity list.",
            "https://future.utoronto.ca/scholarships/lester-b-pearson-international-scholarship-program"),
        Scholarship("ca_ubc", "UBC International Scholars Program", "Canada", "University of British Columbia",
            "Need-based, partial to full", "Undergraduate",
            "UBC offers need-and-merit awards to exceptional international undergraduates, including the Karen McKellin International Leader of Tomorrow Award. The value depends on financial need.",
            "International students who will study in Canada on a study permit. A teacher or school nominates you. You show academic strength, leadership and financial need.",
            "Amounts depend on financial need and can cover tuition and living costs. Renewable if you keep your standing.",
            "Your nominator and referees support the International Scholars Program application, and you also apply for admission to UBC.",
            "Recent cycles: program application around mid-November, admission around 1 December. Check the official page each year.",
            "UBC has strong Economics, Statistics, Computer Science and Commerce programs. Nominated students are not considered for other UBC merit awards.",
            "https://you.ubc.ca"),
        Scholarship("ca_entrance", "Canadian university entrance scholarships", "Canada", "Canada",
            "Partial", "Undergraduate",
            "Many Canadian universities give entrance scholarships to international students based on grades, often awarded automatically when you apply.",
            "Set by each university. Usually based on strong final grades or IB scores.",
            "Typically a one-time or renewable amount toward tuition.",
            "Apply to the university and check its international scholarship page for any extra forms.",
            "Most Canadian applications close between December and February. Scholarship forms can close earlier.",
            "Look at Waterloo, McGill, Toronto and UBC for Mathematics, Actuarial Science, Statistics and Computer Science.",
            "https://www.educanada.ca"),
        Scholarship("as_asean", "ASEAN Undergraduate Scholarship (NUS, NTU, SMU)", "Asia", "Singapore",
            "Tuition plus allowances", "Undergraduate",
            "Singapore's major universities offer ASEAN Undergraduate Scholarships for strong students from ASEAN countries, including Indonesia. Taught in English, with strong Finance, Business, Economics, Computer Science and Statistics programs.",
            "Citizens of an ASEAN country other than Singapore, with outstanding high school results, strong co-curricular records and leadership potential.",
            "At NUS: tuition after the MOE Tuition Grant, a yearly living allowance, accommodation allowance and a one-time computer allowance. Recipients must take the MOE Tuition Grant, which includes a work requirement in a Singapore company.",
            "Admission applications open early in the year and close in spring. Scholarship interviews usually take place between March and May.",
            "Recent cycles: applications open early in the year. Expect the 2030 intake to follow the same timing.",
            "A strong fit for your interests. Prepare for the university's admission requirements and show leadership beyond grades.",
            "https://nus.edu.sg/oam/scholarships/scholarships-for-freshmen-international-students/asean-undergraduate-scholarship"),
        Scholarship("as_csc", "Chinese Government Scholarship (CSC)", "Asia", "China",
            "Full", "Undergraduate",
            "A fully funded scholarship from China's government for international students. Some universities offer English-taught undergraduate programs in business, economics, finance and computer science.",
            "Indonesian citizens in good health who meet academic requirements. Many undergraduate programs need an HSK level, so look for English-taught programs.",
            "Typically tuition, accommodation, a monthly living allowance and medical insurance. Confirm the current package.",
            "Apply online through the official CSC portal and, depending on the route, through the embassy or the university.",
            "Applications generally run roughly from January to April for the September intake. Verify the exact dates each year.",
            "Choose universities with strong English-taught finance or computer science programs, and check language requirements closely.",
            "https://www.campuschina.org"),
        Scholarship("eu_sh", "Stipendium Hungaricum", "Europe", "Hungary",
            "Full (tuition plus stipend)", "Bachelor, Master, PhD",
            "The Hungarian government's flagship scholarship. Indonesia is a partner country and bachelor's degrees are included. Many universities offer English-taught programs in business, economics, computer science and mathematics.",
            "Citizens of partner countries. Indonesia selects candidates through its government sending partner, so also follow Indonesia's own announcement.",
            "Full tuition, a monthly stipend (listed at HUF 43,700 for bachelor's students in 2026/27) and housing support. Medical insurance is included.",
            "Apply on the official online platform and complete the sending partner's national step for Indonesia.",
            "Recent cycles opened in mid-November and closed on 15 January. The 2027/28 call was listed as opening soon in November 2026.",
            "Competition varies by program. Prepare English proof and motivation letters early.",
            "https://stipendiumhungaricum.hu"),
        Scholarship("eu_holland", "Holland Scholarship", "Europe", "Netherlands",
            "Partial", "Bachelor, Master",
            "A scholarship for international students from outside the European Economic Area who study in the Netherlands, offered together with Dutch universities. Many programs in economics, finance, business and computer science are taught in English.",
            "Non-EEA students admitted to a participating Dutch university. Each university sets its own selection.",
            "A one-time contribution, typically around EUR 5,000. Confirm the current amount.",
            "Apply for admission first, then follow the scholarship instructions at your chosen university.",
            "Dutch deadlines are often between January and May, depending on the program.",
            "Treat it as partial support and combine it with other funding.",
            "https://www.studyinholland.nl"),
        Scholarship("eu_turkiye", "Turkiye Burslari", "Europe", "Turkey",
            "Full", "Undergraduate, Master, PhD",
            "Turkey's government scholarship for international students, covering undergraduate degrees and offering programs in English at some universities.",
            "Citizens of eligible countries within the age and grade limits set each year. Check the current call for Indonesia.",
            "Usually tuition, accommodation, a monthly stipend, health insurance, a flight ticket and a language year. Confirm the current package.",
            "Apply online on the official portal during the application window.",
            "Applications usually open in the first months of the year. Confirm the exact dates on the official page.",
            "Check whether your target program is taught in English and what the language year involves.",
            "https://turkiyeburslari.gov.tr")
    )

    val prep: List<PrepPhase> = listOf(
        PrepPhase(
            "Foundations (start now)", listOf(
                PrepItem("p1", "Keep grades high, especially math and English"),
                PrepItem("p2", "Study calculus, probability and statistics basics early"),
                PrepItem("p3", "Learn Python and build small programs regularly"),
                PrepItem("p4", "Read one finance, economics or math book each quarter"),
                PrepItem("p5", "Study English every day and keep a word bank")
            )
        ),
        PrepPhase(
            "Profile building (Grade 10 to 11)", listOf(
                PrepItem("p6", "Join a math, economics, business or coding competition"),
                PrepItem("p7", "Build a real project, such as a market analysis tool or a backtested strategy"),
                PrepItem("p8", "Take a leadership role at school or in your community"),
                PrepItem("p9", "Do volunteering, tutoring or a service project you care about"),
                PrepItem("p10", "Find a teacher or mentor who knows your work well"),
                PrepItem("p11", "Keep a simple record of achievements, dates and results")
            )
        ),
        PrepPhase(
            "Tests (Grade 11)", listOf(
                PrepItem("p12", "Choose an English test: IELTS, TOEFL or Duolingo English Test"),
                PrepItem("p13", "Check each target university's English score requirement"),
                PrepItem("p14", "Decide whether you need the SAT and check each school's test policy"),
                PrepItem("p15", "Take a first practice test and note your weak areas"),
                PrepItem("p16", "Book your official test dates with time for a retake")
            )
        ),
        PrepPhase(
            "Applications (Grade 12)", listOf(
                PrepItem("p17", "Build a shortlist of 10 to 12 universities across reach, match and safe"),
                PrepItem("p18", "Compare net price and scholarship options for each school"),
                PrepItem("p19", "Draft your main personal essay and revise it several times"),
                PrepItem("p20", "Ask two teachers for recommendation letters early"),
                PrepItem("p21", "Prepare transcripts, translations and certified documents"),
                PrepItem("p22", "Prepare financial aid forms such as the CSS Profile where needed"),
                PrepItem("p23", "Ask your school about Pearson and UBC nominations"),
                PrepItem("p24", "Note every deadline in the calendar with a buffer of one week")
            )
        ),
        PrepPhase(
            "After offers", listOf(
                PrepItem("p25", "Compare full financial packages, not just headline scholarships"),
                PrepItem("p26", "Accept your offer and pay any deposit by the deadline"),
                PrepItem("p27", "Apply for your student visa or permit"),
                PrepItem("p28", "Plan housing, insurance and travel")
            )
        )
    )

    val majors: List<MajorGuide> = listOf(
        MajorGuide(
            "Economics",
            "How people, firms and governments make decisions. Strong programs are math-heavy and statistics-heavy.",
            "Calculus, probability, statistics, basic coding in Python or R, clear writing.",
            "Banking, consulting, policy, research, data analysis, graduate study.",
            "Universities known for economics include LSE, Chicago, MIT, NUS, Toronto and UBC."
        ),
        MajorGuide(
            "Finance and Investment",
            "Valuation, markets, risk and portfolios. Programs differ by how quantitative they are.",
            "Algebra, statistics, accounting basics, Excel and Python, market knowledge.",
            "Investment banking, asset management, trading, corporate finance, fintech.",
            "Look at business school programs at NUS, SMU, Toronto, UBC, Warwick and Dutch universities."
        ),
        MajorGuide(
            "Actuarial Science",
            "Using math and statistics to measure risk for insurance and pensions. Exams from professional bodies are part of the career path.",
            "Calculus, probability, statistics, financial math, Excel, programming.",
            "Insurance, reinsurance, pensions, risk management, consulting.",
            "Well-known programs include Waterloo, Toronto, Heriot-Watt, UNSW, Manchester and NUS (Statistics)."
        ),
        MajorGuide(
            "Applied Math and Statistics",
            "The strongest foundation for quant careers. Heavy on proofs, probability and modeling.",
            "Calculus, linear algebra, probability, proof writing, Python or R.",
            "Quantitative research, data science, risk, trading, graduate study.",
            "Strong options include Waterloo, Toronto, Imperial, Warwick, NUS and many US research universities."
        ),
        MajorGuide(
            "Computer Science",
            "Programming, algorithms, systems and machine learning. Pairs very well with finance.",
            "Python or Java, data structures, discrete math, projects on GitHub.",
            "Software engineering, quant development, fintech, data engineering.",
            "Look at Waterloo, Toronto, UBC, NUS, NTU, Imperial and top US programs."
        ),
        MajorGuide(
            "Quantitative Finance (via Math, CS or Economics)",
            "Few universities offer this as an undergraduate degree, so most quant paths start from math, statistics, CS or economics with finance electives.",
            "Probability, stochastic basics, programming, algorithms, market projects with careful backtesting.",
            "Quant research, quant trading, risk, structured products.",
            "Choose a strong math or CS degree, then add finance courses and projects."
        )
    )

    val tests: List<GuideLink> = listOf(
        GuideLink("IELTS Academic", "Scores run from 0 to 9. Many competitive programs ask for about 6.5 to 7.5 overall, but each university sets its own minimum.", "https://ielts.org"),
        GuideLink("TOEFL iBT", "Scored 0 to 120. Competitive programs often ask for around 90 to 110 or higher. Check each university.", "https://www.ets.org/toefl"),
        GuideLink("Duolingo English Test", "Scored 10 to 160 and accepted by many universities. Not accepted everywhere, so verify first.", "https://englishtest.duolingo.com"),
        GuideLink("SAT", "Some top US universities require test scores again while others stay test-optional. Check every school's current policy.", "https://satsuite.collegeboard.org"),
        GuideLink("Khan Academy SAT prep", "Free official preparation in partnership with the College Board.", "https://www.khanacademy.org/test-prep/sat")
    )

    val portals: List<GuideLink> = listOf(
        GuideLink("EducationUSA", "Official US government advising network for international students.", "https://educationusa.state.gov"),
        GuideLink("AMINEF", "Fulbright Indonesia and EducationUSA advising in Indonesia.", "https://www.aminef.or.id"),
        GuideLink("Common App", "One application for many US universities.", "https://www.commonapp.org"),
        GuideLink("UCAS", "The UK undergraduate application service.", "https://www.ucas.com"),
        GuideLink("Study in Canada", "Official Canadian portal for international students.", "https://www.educanada.ca"),
        GuideLink("Study in Holland", "Official Dutch study portal with scholarship info.", "https://www.studyinholland.nl"),
        GuideLink("Scholars4Dev", "Large scholarship news site. Verify details on official pages.", "https://www.scholars4dev.com"),
        GuideLink("Opportunity Desk", "Scholarship and opportunity listings.", "https://opportunitydesk.org"),
        GuideLink("Study International", "News and guides on studying abroad.", "https://studyinternational.com")
    )
}


/** Fully funded means no "Partial" in its coverage. Otherwise it is partially funded. */
val Scholarship.fully: Boolean
    get() = !coverage.contains("Partial", ignoreCase = true)
