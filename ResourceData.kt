package com.arc.academia.ui

data class Resource(
    val id: String,
    val cat: String,
    val kind: String,
    val title: String,
    val desc: String,
    val url: String
)

object ResourceDb {
    val categories = listOf(
        "Grammar", "Vocabulary", "Listening", "Speaking", "Pronunciation",
        "Reading", "Writing", "Exam Prep", "Academic and Finance"
    )

    private fun r(id: String, cat: String, kind: String, title: String, desc: String, url: String) =
        Resource(id, cat, kind, title, desc, url)

    private fun yt(q: String) = ytSearch(q)

    val all: List<Resource> by lazy {
        listOf(
            // Grammar
            r("g1", "Grammar", "Channel", "engVid", "Hundreds of grammar and vocabulary lessons from different teachers.", "https://www.youtube.com/@engVid"),
            r("g2", "Grammar", "Channel", "English with Lucy", "Clear, friendly lessons on grammar, vocabulary and common mistakes.", "https://www.youtube.com/@EnglishwithLucy"),
            r("g3", "Grammar", "Channel", "BBC Learning English", "Short grammar and language lessons from the BBC.", "https://www.youtube.com/@bbclearningenglish"),
            r("g4", "Grammar", "Website", "British Council LearnEnglish Grammar", "Grammar explanations with exercises by level.", "https://learnenglish.britishcouncil.org/grammar"),
            r("g5", "Grammar", "Search", "All English tenses explained", "Video lessons covering every tense with examples.", yt("english tenses explained all tenses")),
            r("g6", "Grammar", "Search", "Articles: a, an, the", "Fix one of the most common mistakes.", yt("english articles a an the lesson")),
            r("g7", "Grammar", "Search", "Conditionals and wish clauses", "First, second and third conditional made simple.", yt("english conditionals lesson advanced")),
            r("g8", "Grammar", "Search", "Prepositions of time and place", "In, on, at and more.", yt("english prepositions in on at lesson")),
            // Vocabulary
            r("v1", "Vocabulary", "Website", "Vocabulary.com", "Adaptive word practice that learns what you know.", "https://www.vocabulary.com"),
            r("v2", "Vocabulary", "Website", "Cambridge Dictionary", "Definitions, examples and pronunciation for learners.", "https://dictionary.cambridge.org"),
            r("v3", "Vocabulary", "Website", "Oxford Learner's Dictionaries", "Learner-friendly definitions with the Oxford 3000 and 5000 word lists.", "https://www.oxfordlearnersdictionaries.com"),
            r("v4", "Vocabulary", "Website", "Merriam-Webster Learner's Dictionary", "Simple definitions with real example sentences.", "https://www.learnersdictionary.com"),
            r("v5", "Vocabulary", "Search", "Phrasal verbs you need", "Common phrasal verbs with clear examples.", yt("most common phrasal verbs english lesson")),
            r("v6", "Vocabulary", "Search", "Idioms for daily life", "Natural expressions native speakers use.", yt("common english idioms and meanings")),
            r("v7", "Vocabulary", "Search", "Collocations", "Which words go together naturally.", yt("english collocations lesson")),
            // Listening
            r("l1", "Listening", "Website", "BBC 6 Minute English", "Short conversations about interesting topics with transcripts.", "https://www.bbc.co.uk/learningenglish/english/features/6-minute-english"),
            r("l2", "Listening", "Website", "Elllo", "Thousands of real conversations with speakers from many countries.", "https://elllo.org"),
            r("l3", "Listening", "Website", "VOA Learning English", "News read slowly with clear English and transcripts.", "https://learningenglish.voanews.com"),
            r("l4", "Listening", "Website", "News in Levels", "The same news story written at three levels.", "https://www.newsinlevels.com"),
            r("l5", "Listening", "Channel", "TED", "Talks on every topic. Turn on English subtitles and shadow the speaker.", "https://www.youtube.com/@TED"),
            r("l6", "Listening", "Channel", "TED-Ed", "Short animated lessons with clear narration.", "https://www.youtube.com/@TEDEd"),
            r("l7", "Listening", "Search", "English podcasts for intermediate learners", "Find a podcast to listen to on the go.", yt("english podcast for intermediate learners")),
            r("l8", "Listening", "Search", "Slow English news", "Daily news at a learner-friendly pace.", yt("slow english news for learners")),
            // Speaking
            r("s1", "Speaking", "Channel", "Speak English With Vanessa", "Speaking confidence, fluency and real-life conversation.", "https://www.youtube.com/@SpeakEnglishWithVanessa"),
            r("s2", "Speaking", "Channel", "Oxford Online English", "Practical lessons for speaking, listening and exam English.", "https://www.youtube.com/@OxfordOnlineEnglish"),
            r("s3", "Speaking", "Search", "Shadowing technique", "Repeat after native speakers to build rhythm and fluency.", yt("english shadowing technique practice")),
            r("s4", "Speaking", "Search", "Small talk and conversation", "Phrases for everyday conversations.", yt("english small talk conversation practice")),
            r("s5", "Speaking", "Search", "Job and university interview English", "Answer common interview questions clearly.", yt("english interview questions and answers")),
            r("s6", "Speaking", "Search", "Presentation English", "Open, structure and close a presentation.", yt("english presentation skills phrases")),
            // Pronunciation
            r("p1", "Pronunciation", "Channel", "Rachel's English", "American English pronunciation, stress and rhythm in detail.", "https://www.youtube.com/@rachelsenglish"),
            r("p2", "Pronunciation", "Channel", "Pronunciation with Emma", "Clear lessons on sounds that learners find hard.", "https://www.youtube.com/@PronunciationwithEmma"),
            r("p3", "Pronunciation", "Website", "YouGlish", "Hear any word or phrase spoken in real videos.", "https://youglish.com"),
            r("p4", "Pronunciation", "Search", "American English vowel sounds", "Master the vowels that change meaning.", yt("american english vowel sounds pronunciation")),
            r("p5", "Pronunciation", "Search", "Word stress and intonation", "Sound more natural by stressing the right syllables.", yt("english word stress intonation lesson")),
            // Reading
            r("r1", "Reading", "Website", "Project Gutenberg", "Free classic books. Start with short stories.", "https://www.gutenberg.org"),
            r("r2", "Reading", "Website", "British Council LearnEnglish Reading", "Texts and exercises sorted by level.", "https://learnenglish.britishcouncil.org/skills/reading"),
            r("r3", "Reading", "Website", "Breaking News English", "News stories with reading, vocabulary and speaking activities.", "https://breakingnewsenglish.com"),
            r("r4", "Reading", "Search", "Graded readers online", "Stories written for your level.", googleSearch("free graded readers english online pdf")),
            r("r5", "Reading", "Search", "How to read faster in English", "Skimming and scanning strategies.", yt("how to read faster english skimming scanning")),
            // Writing
            r("w1", "Writing", "Website", "Purdue OWL", "The classic guide to essays, grammar and citation.", "https://owl.purdue.edu"),
            r("w2", "Writing", "Search", "Paragraph and essay structure", "Topic sentences, evidence and conclusions.", yt("how to write an essay structure english")),
            r("w3", "Writing", "Search", "Formal vs informal writing", "Choose the right tone for emails and essays.", yt("formal vs informal english writing")),
            r("w4", "Writing", "Search", "Write a strong personal statement", "Useful for university and scholarship applications.", yt("how to write personal statement undergraduate")),
            r("w5", "Writing", "Search", "Linking words and transitions", "Make your writing flow.", yt("english linking words transitions essay")),
            // Exam prep
            r("e1", "Exam Prep", "Website", "British Council IELTS preparation", "Free practice tests and tips from the IELTS co-owner.", "https://takeielts.britishcouncil.org"),
            r("e2", "Exam Prep", "Website", "IELTS official", "Test format, dates and official sample materials.", "https://ielts.org"),
            r("e3", "Exam Prep", "Website", "TOEFL iBT from ETS", "Official preparation resources and free practice.", "https://www.ets.org/toefl"),
            r("e4", "Exam Prep", "Website", "Duolingo English Test", "Official practice test and information.", "https://englishtest.duolingo.com"),
            r("e5", "Exam Prep", "Search", "IELTS speaking sample answers", "Listen to model answers at different band scores.", yt("ielts speaking sample answers band 7")),
            r("e6", "Exam Prep", "Search", "TOEFL speaking and writing templates", "Structures that organize your answers.", yt("toefl speaking writing tips templates")),
            r("e7", "Exam Prep", "Search", "SAT reading and writing practice", "Prepare for the digital SAT.", yt("digital sat reading and writing practice")),
            r("e8", "Exam Prep", "Channel", "Khan Academy", "Free official SAT prep partner, plus math and economics courses.", "https://www.youtube.com/@khanacademy"),
            // Academic and finance
            r("a1", "Academic and Finance", "Channel", "Crash Course", "Fast, clear academic videos that also build academic English.", "https://www.youtube.com/@crashcourse"),
            r("a2", "Academic and Finance", "Search", "Finance vocabulary in English", "Terms like equity, liquidity, yield and leverage.", yt("finance vocabulary english lesson")),
            r("a3", "Academic and Finance", "Search", "Business English essentials", "Meetings, emails and negotiations.", yt("business english vocabulary lesson")),
            r("a4", "Academic and Finance", "Search", "Economics concepts explained", "Supply, demand, inflation and interest rates.", yt("economics explained for beginners")),
            r("a5", "Academic and Finance", "Search", "Academic vocabulary list", "The Academic Word List used in university texts.", yt("academic word list english vocabulary")),
            r("a6", "Academic and Finance", "Search", "Programming vocabulary in English", "Read documentation and talk about code.", yt("english for programmers vocabulary")),
            r("a7", "Academic and Finance", "Search", "Statistics and math terms in English", "Say formulas and graphs out loud correctly.", yt("math vocabulary english how to say equations"))
        )
    }
}
