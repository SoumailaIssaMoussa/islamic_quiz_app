package com.islamic_game.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String URL = "jdbc:sqlite:src/main/resources/database/islamic_game.db";

    // 1️⃣ Connection
    // 5️⃣ Check and add the 'reference' column if missing
    public static void ensureReferenceColumn() {
        String checkColumn = "PRAGMA table_info(documentation);";
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            var rs = stmt.executeQuery(checkColumn);
            boolean columnExists = false;
            while (rs.next()) {
                String columnName = rs.getString("name");
                if ("reference".equalsIgnoreCase(columnName)) {
                    columnExists = true;
                    break;
                }
            }
            if (!columnExists) {
                String alterTable = "ALTER TABLE documentation ADD COLUMN reference TEXT NOT NULL DEFAULT '';";
                stmt.execute(alterTable);
                System.out.println("Column 'reference' added successfully!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Connection connect() {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection(URL);
            System.out.println("SQLite connection successful!");
            return conn;
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 2️⃣ Create tables (structure faithful to your request)
    public static void createTables() {
        String sqlDocumentation = """
            CREATE TABLE IF NOT EXISTS documentation (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                category TEXT NOT NULL,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                reference TEXT NOT NULL
            );
            """;

        String sqlQuestions = """
            CREATE TABLE IF NOT EXISTS questions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                category TEXT NOT NULL,
                level INTEGER NOT NULL,
                question_text TEXT NOT NULL,
                option1 TEXT NOT NULL,
                option2 TEXT NOT NULL,
                option3 TEXT NOT NULL,
                option4 TEXT NOT NULL,
                correct_option INTEGER NOT NULL
            );
            """;

        String sqlUserProgress = """
            CREATE TABLE IF NOT EXISTS user_progress (
                user_id INTEGER NOT NULL,
                category TEXT NOT NULL,
                level_unlocked INTEGER NOT NULL,
                PRIMARY KEY (user_id, category)
            );
            """;

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlDocumentation);
            stmt.execute(sqlQuestions);
            stmt.execute(sqlUserProgress);
            System.out.println("Tables created successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 2️⃣.1 Add the 'reference' column if it does not exist
    public static void addReferenceColumn() {
        String sql = "ALTER TABLE documentation ADD COLUMN reference TEXT NOT NULL DEFAULT '';";
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Column 'reference' added successfully!");
        } catch (SQLException e) {
            if (e.getMessage().contains("duplicate column name")) {
                System.out.println("The 'reference' column already exists.");
            } else {
                System.out.println("Error while adding column: " + e.getMessage());
            }
        }
    }
    // 4️⃣ Create the results table + add 'level' column if missing
    public static void ensureResultsTable() {
        String sqlResults = """
            CREATE TABLE IF NOT EXISTS results (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                score INTEGER NOT NULL,
                category TEXT NOT NULL
            );
            """;

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            // create the table if it doesn't exist
            stmt.execute(sqlResults);

            // add the "level" column if it doesn't exist
            try {
                stmt.execute("ALTER TABLE results ADD COLUMN level INTEGER DEFAULT 1");
                System.out.println("Column 'level' added successfully!");
            } catch (SQLException ignore) {
                // already present → ignore
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // 3️⃣ Insert all data (25 paragraphs + 125 questions)
    public static void insertAllData() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {

            // ----------------- DOCUMENTATION (25 paragraphs) -----------------
            String sqlDocs = """
            -- QURAN (5 paragraphs)
            INSERT INTO documentation (category, title, content) VALUES
            ('quran','The Divine Word','The Qur’an is the eternal word of Allah revealed to Prophet Muhammad (peace be upon him) as a mercy to the worlds. This Book is not a human work: it guides to the truth, distinguishes between right and wrong, and elevates the soul of the one who reads it with humility. It illuminates the path of faith and frees the heart from confusion. (Ref: Qur’an 2:2, 17:9)'),
            ('quran','A Universal Guide','The Qur’an addresses all humanity, without distinction of language, culture, or time. It calls to justice, compassion, and balance in both individual and social life. Its teachings apply to all situations—from worship to ethics, economy, and family. (Ref: Qur’an 6:155, 16:89)'),
            ('quran','A Living Miracle','The Qur’anic challenge to all humankind and the jinn remains unanswered: no one has ever produced the like of this Book in perfection, coherence, and eloquence. Memorized and recited by millions of believers, the Qur’an remains a living miracle until the end of time. (Ref: Qur’an 17:88, 2:23)'),
            ('quran','Preserved by Allah','Allah has promised to preserve His Reminder. Despite the centuries, the Qur’an has undergone no alteration; its oral and written transmission is continuous, verified, and unanimous. This preservation guarantees for the believer a pure and reliable source for faith and practice. (Ref: Qur’an 15:9, 41:42)'),
            ('quran','Light and Healing','The Qur’an is a light that dispels the darkness of ignorance and a remedy for the diseases of the heart. It strengthens patience, inspires gratitude, and consoles in trials. Whoever reflects upon it finds peace, clarity, and hope. (Ref: Qur’an 10:57, 17:82)');

            -- RAMADAN (5 paragraphs)
            INSERT INTO documentation (category, title, content) VALUES
            ('ramadan','An Obligation of Piety','Fasting the month of Ramadan is an obligation upon believers through which Allah educates souls and elevates them toward piety. By abstaining from food, drink, and desires, the believer learns self-control and awareness of Allah at every moment. (Ref: Qur’an 2:183)'),
            ('ramadan','Ease and Mercy','The law of fasting is full of mercy: the sick and travelers have concessions, and those who cannot fast feed the needy for each missed day. Allah does not will hardship for us, but goodness and purification. (Ref: Qur’an 2:184–185)'),
            ('ramadan','Ramadan, the Month of the Qur’an','Ramadan is the month in which the Qur’an was revealed as guidance for mankind and clear proofs of guidance. Fasting is accompanied by night prayer, recitation, contemplation, and the search for the Night of Decree, better than a thousand months. (Ref: Qur’an 2:185; 97:1–5)'),
            ('ramadan','Closeness to Allah and Supplication','At the heart of the verses on fasting, Allah reminds us of His nearness: He answers the call of the supplicant when he calls upon Him. The believer takes advantage of fasting to multiply supplications, seek forgiveness, and renew commitment to obedience and sincerity. (Ref: Qur’an 2:186)'),
            ('ramadan','Ethics of the Fasting Person','The day of the fasting person is marked by patience, restraint, and benevolence; his night by gratitude, prayer, and generosity. The limits set by Allah protect the purity of fasting and remind us of the nobility of this act of worship. (Ref: Qur’an 2:187)');

            -- PRAYER (5 paragraphs)
            INSERT INTO documentation (category, title, content) VALUES
            ('prayer','The Pillar of the Religion','The ritual prayer (salat) is the central pillar of the religion after the testimony of faith. It connects the servant to his Lord five times a day, structures time, and purifies deeds. A community that observes prayer builds justice, mutual aid, and serenity. (Ref: Qur’an 2:43, 4:103)'),
            ('prayer','Humility and Presence of Heart','Success belongs to the believers who are humble in their prayer—attentive, present, and sincere. This attitude transforms prayer into a moment of intimacy with Allah, where the heart is at peace and the soul refocuses on its purpose. (Ref: Qur’an 23:1–2)'),
            ('prayer','Protection from the Blameworthy','Regular prayer prevents indecency and wrongdoing, as it disciplines the gaze, the tongue, and the limbs. It reminds the believer that Allah sees and hears him and invites him to rise above temptations. (Ref: Qur’an 29:45)'),
            ('prayer','Divine Command','Prayer is not optional but a divine command, addressed to prophets and believers alike. It is prescribed at set times with rules of purification, direction (qibla), and reverence. (Ref: Qur’an 20:14, 4:103)'),
            ('prayer','Light on the Last Day','Prayer performed sincerely becomes a light for the believer in this world and the Hereafter. Through it, he constantly renews his covenant with Allah, acknowledging His sovereignty and seeking His pleasure. (Ref: Qur’an 2:238, 23:9)');

            -- PROPHETS (5 paragraphs)
            INSERT INTO documentation (category, title, content) VALUES
            ('prophets','Guides of Humanity','Allah sent prophets as guides and warners so that no one could claim ignorance. They conveyed the truth with patience, faced rejection, yet persevered through trust in Allah. (Ref: Qur’an 2:213, 6:48)'),
            ('prophets','One Message','The message of the prophets is one: worship Allah alone without associating partners, establish justice, and cultivate piety. Each community received a messenger who spoke its language and reality, yet the fundamental call remained the same. (Ref: Qur’an 21:25, 14:4)'),
            ('prophets','Examples to Follow','The prophets are models of ethics, sincerity, and compassion. Prophet Muhammad (peace be upon him) is the best example for those who hope in Allah and the Last Day and remember Allah often. (Ref: Qur’an 33:21)'),
            ('prophets','Trials and Patience','The lives of the prophets are marked by trials: Noah facing denial, Abraham against the idols, Joseph against injustice, Ayyub in severe hardship. Their patience and reliance upon Allah inspire believers of all times. (Ref: Qur’an 11:36–49; 21:69; 12:19–56; 21:83–84)'),
            ('prophets','Transmission and Mercy','The prophets brought scriptures, wisdoms, and laws—illuminating the paths of divine mercy. Their mission is proof of Allah’s kindness toward His servants so they may be guided and purified. (Ref: Qur’an 4:163–165, 57:25)');

            -- BELIEF (5 paragraphs)
            INSERT INTO documentation (category, title, content) VALUES
            ('belief','Foundations of Faith','Islamic faith rests on clear pillars: belief in Allah, His angels, His books, His messengers, the Last Day, and divine decree—good and evil. This belief structures the Muslim’s worldview and guides his actions. (Ref: Qur’an 2:285, 4:136)'),
            ('belief','Oneness of Allah (Tawhid)','Believing in the oneness of Allah means worshiping Him without partners, acknowledging Him as Creator, Sovereign, and Lawgiver, and purifying intention and deeds for Him alone. Tawhid frees the soul from servitude to anything besides God. (Ref: Qur’an 112:1–4, 2:255)'),
            ('belief','Noble Servants: The Angels','Angels are obedient creatures of light, each with a mission: Jibril for revelation, Mika’il for provision, Israfil for the Trumpet. They never disobey Allah and carry out His commands. (Ref: Qur’an 66:6, 2:97–98)'),
            ('belief','Books and Messengers','Faith includes revealed scriptures (the Qur’an, the Torah, the Gospel, the Psalms) and the messengers who conveyed them. A Muslim honors all prophets without discrimination while following the final law brought by Muhammad (peace be upon him). (Ref: Qur’an 2:4, 2:136, 5:48)'),
            ('belief','The Last Day and Decree','Belief in the Last Day reminds us of moral responsibility: every soul will be recompensed according to its deeds. Divine decree encompasses all; nothing occurs outside Allah’s knowledge and decree—this faith grants serenity and trust. (Ref: Qur’an 22:7, 57:22–23)');
        """;
            stmt.executeUpdate(sqlDocs);

            // ----------------- QUESTIONS (125 questions) -----------------
            String sqlQuestions = """
                -- QURAN — LEVEL 1
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('quran',1,'To whom was the Qur’an revealed?','Abraham','Moses','Muhammad (peace be upon him)','Jesus',3),
                ('quran',1,'How many surahs are in the Qur’an?','114','120','100','99',1),
                ('quran',1,'Original language of the Qur’an:','Arabic','Persian','Turkish','Latin',1),
                ('quran',1,'What is the first word revealed?','Iqra (Read)','Bismillah','Allahu Akbar','Subhanallah',1),
                ('quran',1,'The Qur’an is foremost:','A collection of stories','A book of guidance','A math book','A novel',2);

                -- QURAN — LEVEL 2
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('quran',2,'Which surah is nicknamed “Mother of the Book”?','Al-Baqarah','An-Nas','Al-Fatiha','Al-Kahf',3),
                ('quran',2,'Angel of revelation:','Jibril (Gabriel)','Israfil','Mika’il (Michael)','Angel of Death',1),
                ('quran',2,'Longest surah:','Al-Baqarah','Ya-Sin','Ar-Rahman','An-Nas',1),
                ('quran',2,'Number of Juz (parts):','20','25','30','15',3),
                ('quran',2,'Surah that speaks extensively about fasting:','Al-Baqarah','Al-Mulk','Al-Ikhlas','Maryam',1);

                -- QURAN — LEVEL 3
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('quran',3,'The “Verse of the Throne” is:','Al-Baqarah 2:255','Al Imran 3:18','An-Nisa 4:1','Al-Ma’idah 5:3',1),
                ('quran',3,'Number of prophets mentioned by name in the Qur’an:','15','20','25','30',3),
                ('quran',3,'“The heart of the Qur’an” per many scholars:','Ya-Sin','Al-Kahf','Al-Waqi’ah','Al-Ikhlas',1),
                ('quran',3,'Two protective surahs (“Mu’awwidatayn”):','Al-Falaq and An-Nas','Al-Fil and Quraysh','Al-Ikhlas and Al-Kawthar','An-Najm and Al-Qamar',1),
                ('quran',3,'Surah relating the story of Dhul-Qarnayn:','Al-Anbiya','Al-Kahf','Yusuf','Maryam',2);

                -- QURAN — LEVEL 4
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('quran',4,'How many times does “Bismillah” appear in the Qur’an?','113','114','115','112',1),
                ('quran',4,'Surah recommended on Friday:','Al-Kahf','Al-Qiyamah','Al-Hadid','Al-Hashr',1),
                ('quran',4,'Approximate duration of revelation:','10 years','20 years','23 years','30 years',3),
                ('quran',4,'Surah that begins without “Bismillah”:','At-Tawbah','An-Naml','Al-Falaq','Al-‘Alaq',1),
                ('quran',4,'Surah recounting the story of Yusuf:','Yunus','Yusuf','Hud','Al-Qasas',2);

                -- QURAN — LEVEL 5
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('quran',5,'The shortest surah:','Al-Ikhlas','Al-Kawthar','Al-‘Asr','An-Nas',2),
                ('quran',5,'Surah dedicated to Maryam:','Maryam','An-Nisa','Al Imran','Al-Mumtahanah',1),
                ('quran',5,'Approximate number of Meccan surahs:','86','28','44','72',1),
                ('quran',5,'Surah recommended before sleeping:','Al-Mulk','Al-Jumu’ah','Al-Fajr','Al-Balad',1),
                ('quran',5,'“The Night of Decree” is mentioned in:','Al-Qadr','Al-Layl','Ad-Duha','Al-Qadr and Al-Layl',1);

                -- FASTING (RAMADAN) — LEVEL 1
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('ramadan',1,'Fasting in Ramadan is:','Obligatory','Recommended','Forbidden','Optional',1),
                ('ramadan',1,'Month of fasting:','Muharram','Ramadan','Sha’ban','Shawwal',2),
                ('ramadan',1,'Start of the daily fast:','Sunrise','Dawn (Fajr)','Noon','After Asr',2),
                ('ramadan',1,'End of the daily fast:','Sunset (Maghrib)','Midnight','Isha','At Fajr prayer',1),
                ('ramadan',1,'Intention for fasting is:','Unnecessary','Required','Optional','Forbidden',2);

                -- FASTING (RAMADAN) — LEVEL 2
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('ramadan',2,'Who is exempt from fasting?','A pubescent child','A sick traveler','A healthy adult','Everyone',2),
                ('ramadan',2,'One who can never fast due to chronic illness:','Qada (make-up)','Fidyah (feed one poor/day)','Expiation 60 days','Nothing',2),
                ('ramadan',2,'If one discovers dawn has arrived while eating out of forgetfulness:','Fast is broken','Fast remains valid','Canceled and must make up','Expiation required',2),
                ('ramadan',2,'Marital relations at night in Ramadan:','Forbidden','Permissible','Makruh','Invalidate the next day’s fast',2),
                ('ramadan',2,'The Night of Decree occurs:','Always on the 27th','Within the last odd ten nights','The first night','On Eid night',2);

                -- FASTING (RAMADAN) — LEVEL 3
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('ramadan',3,'Breaking the fast out of forgetfulness:','Invalidates and expiation','Invalidates without expiation','Does not invalidate','Invalidates if repeated',3),
                ('ramadan',3,'Type of travel permitting breaking the fast:','Any travel','Hard travel only','Legally recognized travel','Only group travel',3),
                ('ramadan',3,'Sunnah at the time of breaking fast:','Delay it','Hasten it','Wait until Isha','Do not drink water',2),
                ('ramadan',3,'Night prayer in Ramadan:','Witr','Taraweeh/Qiyam','Duha','Istikhara',2),
                ('ramadan',3,'Zakat al-Fitr is:','An obligation linked to fasting','Charity on savings','Optional','A replacement for fasting',1);

                -- FASTING (RAMADAN) — LEVEL 4
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('ramadan',4,'Unintentional vomiting:','Invalidates the fast','Does not invalidate','Invalidates if excessive','Requires expiation',2),
                ('ramadan',4,'Non-nutritive (medical) injection:','Invalidates','Does not invalidate','Makruh','Forbidden',2),
                ('ramadan',4,'Chewing food then intentionally swallowing:','Does not invalidate','Invalidates','Only makruh','Depends on madhhab',2),
                ('ramadan',4,'Missed make-up until next Ramadan without excuse:','Make-up + Fidyah (per opinion)','Nothing','60-day expiation','Only make-up',1),
                ('ramadan',4,'Who must expiate by fasting 60 consecutive days?','Simple forgetfulness','Intentional intercourse in the day','Chronic illness','Travel',2);

                -- FASTING (RAMADAN) — LEVEL 5
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('ramadan',5,'Avoiding vain speech and obscenity while fasting is:','Unimportant','Part of fasting ethics','Forbidden','Invalidates the fast',2),
                ('ramadan',5,'I’tikaf is performed:','Only all year','Especially in the last 10 nights','Never in Ramadan','Only on Friday',2),
                ('ramadan',5,'Suhoor (pre-dawn meal) is:','Worthless','A blessed Sunnah','Forbidden','Obligatory',2),
                ('ramadan',5,'Breaking fast with dates/water is:','Innovation','Sunnah','Disliked','Obligatory',2),
                ('ramadan',5,'Reading the Qur’an in Ramadan is:','Unrelated','Recommended and meritorious','Forbidden','Optional without merit',2);

                -- PRAYER — LEVEL 1
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('prayer',1,'How many obligatory daily prayers are there?','3','4','5','6',3),
                ('prayer',1,'Prerequisite for prayer:','None','Ablution (wudu) for minor impurity','Eat before praying','Remove shoes',2),
                ('prayer',1,'Direction of prayer:','Jerusalem','Kaaba (Qibla)','North','East',2),
                ('prayer',1,'The dawn prayer is:','Dhuhr','Asr','Maghrib','Fajr',4),
                ('prayer',1,'Obligatory recitation in:','All units','Only the first two units','Never','Last unit only',2);

                -- PRAYER — LEVEL 2
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('prayer',2,'Pillars of prayer include:','Intention and opening takbir','Only salams','Free supplication','Facing any direction',1),
                ('prayer',2,'What nullifies wudu:','Deep sleep, discharge','Perfume','Touching a book','Looking at a clock',1),
                ('prayer',2,'Number of rak’ahs in Dhuhr:','2','3','4','5',3),
                ('prayer',2,'Adhan and Iqamah are:','Obligatory for each individual','Announcements for congregational prayer','Forbidden','Replace prayer',2),
                ('prayer',2,'The final Tashahhud is said:','After salam','Before salam while sitting','While standing up','Never',2);

                -- PRAYER — LEVEL 3
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('prayer',3,'Congregational prayer is worth:','Same as alone','Less than alone','More than alone','Forbidden',3),
                ('prayer',3,'Forgetting an obligation in prayer:','Always restart','Sujud as-sahw (prostration of forgetfulness) may suffice','No consequence','Stop and leave',2),
                ('prayer',3,'Standing (qiyam) is:','Always optional','A pillar for obligatory prayer for those able','Forbidden','Only supererogatory',2),
                ('prayer',3,'Silent recitation:','Always','Never','In Dhuhr and Asr','In Fajr, Maghrib, Isha',3),
                ('prayer',3,'Reciting a surah after Al-Fatiha is:','Obligatory','Recommended','Forbidden','Makruh',2);

                -- PRAYER — LEVEL 4
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('prayer',4,'Losing the qibla by mistake then correcting it:','Prayer invalid','Correct and continue','Restart afterward','Leave and return',2),
                ('prayer',4,'Touching one’s clothes during prayer:','Invalidates','Does not invalidate','Forbidden','Obligatory',2),
                ('prayer',4,'Prayer of the traveler (qasr):','Shorten Dhuhr, Asr, Isha to 2','Drop Fajr','Drop Maghrib','Shorten all to 2',1),
                ('prayer',4,'Making up a missed prayer:','No order required','To be done as soon as possible','Useless','Replaced by supplications',2),
                ('prayer',4,'Friday prayer replaces:','Dhuhr','Asr','Maghrib','Isha',1);

                -- PRAYER — LEVEL 5
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('prayer',5,'Witr is:','Obligatory','A strongly recommended Sunnah','Forbidden','Makruh',2),
                ('prayer',5,'Tasbih after prayer is:','Innovation','Recommended (dhikr)','Obligatory','Forbidden',2),
                ('prayer',5,'Tahiyyat al-Masjid is:','Greeting the mosque prayer','Dawn prayer','Funeral prayer','Eclipse prayer',1),
                ('prayer',5,'Conditions of validity include:','Covering awrah, purity, qibla, time','Eating before','Running before','Walking a lot',1),
                ('prayer',5,'Prostration of recitation (tilawah) is:','Baseless','Legislated for certain verses','Always obligatory','Forbidden in congregation',2);

                -- PROPHETS — LEVEL 1
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('prophets',1,'The last of the prophets is:','Moses','Jesus','Muhammad (peace be upon him)','Abraham',3),
                ('prophets',1,'The mission of prophets is to:','Rule kingdoms','Convey Allah’s message','Accumulate wealth','Wage war',2),
                ('prophets',1,'Prophet in the Ark:','Ibrahim','Nuh (Noah)','Yusuf (Joseph)','Dawud (David)',2),
                ('prophets',1,'Prophet swallowed by a great fish:','Yunus (Jonah)','Yaqub (Jacob)','Sulaiman (Solomon)','Shu’ayb',1),
                ('prophets',1,'The ultimate role model:','Muhammad (peace be upon him)','Qarun','Pharaoh','Haman',1);

                -- PROPHETS — LEVEL 2
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('prophets',2,'Father of Yusuf (Joseph):','Yaqub (Jacob)','Ishaq (Isaac)','Ibrahim (Abraham)','Isma’il (Ishmael)',1),
                ('prophets',2,'Prophet who spoke to birds:','Musa','Isa (Jesus)','Sulaiman (Solomon)','Idris',3),
                ('prophets',2,'Prophet saved from the fire:','Ayyub (Job)','Ibrahim (Abraham)','Zakariyya (Zechariah)','Yahya (John)',2),
                ('prophets',2,'People of Musa:','Bani Isra’il (Children of Israel)','Ad','Thamud','Madyan',1),
                ('prophets',2,'Prophet known for exemplary patience:','Ayyub (Job)','Yunus (Jonah)','Lut (Lot)','Hud',1);

                -- PROPHETS — LEVEL 3
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('prophets',3,'Prophet to whom the Torah was revealed:','Musa (Moses)','Isa (Jesus)','Dawud (David)','Ibrahim (Abraham)',1),
                ('prophets',3,'Prophet who received the Psalms (Zabur):','Sulaiman (Solomon)','Dawud (David)','Ilyas','Al-Yasa’ (Elisha)',2),
                ('prophets',3,'Miracle of Isa (Jesus) by Allah’s permission:','Speaking in the cradle','Stopping the sun','Parting the sea','Slaying Goliath',1),
                ('prophets',3,'Prophet sent to the people of Nineveh:','Hud','Yunus (Jonah)','Shu’ayb','Salih',2),
                ('prophets',3,'Prophet companion of fishermen and kings:','Sulaiman (Solomon)','Yusuf (Joseph)','Dawud (David)','Idris',3);

                -- PROPHETS — LEVEL 4
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('prophets',4,'Two sons of Adam mentioned:','Habil and Qabil','Ishaq and Isma’il','Yaqub and Esau','Harun and Musa',1),
                ('prophets',4,'Who built the Kaaba with his son?','Ibrahim and Isma’il','Ibrahim and Ishaq','Dawud and Sulaiman','Musa and Harun',1),
                ('prophets',4,'Prophet who defeated Goliath:','Yusuf','Sulaiman','Dawud','Zakariyya',3),
                ('prophets',4,'Prophet who received tablets:','Musa','Isa','Yunus','Ilyas',1),
                ('prophets',4,'People of Hud:','Thamud','Ad','Madyan','Quraysh',2);

                -- PROPHETS — LEVEL 5
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('prophets',5,'“Khalil Allah” (the intimate friend of Allah):','Musa','Ibrahim','Dawud','Sulaiman',2),
                ('prophets',5,'Prophet whose whale trial illustrates patience:','Yunus','Ayyub','Yahya','Zakariyya',1),
                ('prophets',5,'Prophet of chastity and elevation in Egypt:','Yusuf','Idris','Nuh','Ilyas',1),
                ('prophets',5,'Prophet raised to the heavens without being killed:','Isa','Musa','Dawud','Sulaiman',1),
                ('prophets',5,'Prophet sent to the people of the sabotaged well:','Shu’ayb','Salih','Lut','Hud',1);

                -- BELIEF — LEVEL 1
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('belief',1,'How many pillars of faith (iman) are there?','4','5','6','7',3),
                ('belief',1,'Believing in Allah means:','Associating equals with Him','Recognizing Him as One and worshiped alone','Limiting Him to a place','Depicting Him',2),
                ('belief',1,'The angels:','Sometimes disobey','Are unseen and obey','Are pious humans','Are free spirits',2),
                ('belief',1,'The revealed Books include:','Only the Qur’an','Torah, Gospel, Psalms and other revelations','Storybooks','Only the Torah',2),
                ('belief',1,'Belief in the Last Day implies:','Denial of resurrection','Accountability and judgment','That everything ends here','That deeds do not matter',2);

                -- BELIEF — LEVEL 2
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('belief',2,'Tawhid means:','Multiplicity of lords','Oneness of Allah','Incarnation of Allah','Worship of saints',2),
                ('belief',2,'Qadar (divine decree):','Outside Allah’s knowledge','Under Allah’s knowledge and decree','Pure chance','Unrelated to faith',2),
                ('belief',2,'Jibril is responsible for:','Death','Provision','Revelation','Blowing the Trumpet',3),
                ('belief',2,'The Qur’an is:','Created by humans','The word of Allah revealed','A historical book','A poem',2),
                ('belief',2,'Belief in the prophets entails:','Unjustly favoring some','Granting all respect and truthfulness','Rejecting all but three','Following only ancient ones',2);

                -- BELIEF — LEVEL 3
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('belief',3,'Malak al-Mawt is:','Angel of death','Angel of rain','Angel of the mountain','Angel of the sea',1),
                ('belief',3,'Faith increases and decreases:','Always fixed','Increases with obedience and decreases with disobedience','Only decreases','Only increases',2),
                ('belief',3,'The last revealed Book:','Gospel','Psalms','Qur’an','Tablets',3),
                ('belief',3,'Major signs of the Last Day:','Do not exist','Concern only prophets','Are part of creed','Forbidden to believe in',3),
                ('belief',3,'Shirk (associationism) is:','The gravest sin','Unimportant','Always forgiven without repentance','A simple mistake',1);

                -- BELIEF — LEVEL 4
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('belief',4,'Al-Qadr includes:','Knowledge, writing, will, creation','Only knowledge','Only creation','None of these',1),
                ('belief',4,'The angels write:','Dreams','Human deeds','Only good deeds','Only sins',2),
                ('belief',4,'The believer facing trials:','Despairs','Knows all is Allah’s decree and is patient','Blames destiny','Denies divine wisdom',2),
                ('belief',4,'Faith in the unseen (al-ghayb) is:','Rejected','A foundation of piety','Forbidden','Superstition',2),
                ('belief',4,'The last of the messengers:','Ibrahim','Musa','Muhammad (peace be upon him)','Isa',3);

                -- BELIEF — LEVEL 5
                INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_option) VALUES
                ('belief',5,'“La ilaha illallah” means:','There are many gods','None has the right to be worshiped except Allah','Allah is one among others','Allah does not exist',2),
                ('belief',5,'Correct belief in Names and Attributes:','Deny all','Resemble Him to creation','Affirm what Allah affirmed without distortion or likening','Invent names',3),
                ('belief',5,'The scale of deeds on the Last Day is:','Allegory','Real according to Islamic belief','Useless','Limited to prophets',2),
                ('belief',5,'Intercession (shafa’ah) is:','Nonexistent','Only by Allah’s permission','By anyone','Automatic',2),
                ('belief',5,'Vision of Allah in the Hereafter:','Impossible','Affirmed for believers in a manner befitting Him','Reserved for angels','For everyone',2);
            """;
            stmt.executeUpdate(sqlQuestions);

            // ----------------- User progression (start at level 1) -----------------
            String sqlProgress = """
                INSERT INTO user_progress (category, level_unlocked) VALUES
                ('quran',1),
                ('ramadan',1),
                ('prayer',1),
                ('prophets',1),
                ('belief',1);
            """;
            stmt.executeUpdate(sqlProgress);

            System.out.println("All data (docs + quiz) have been inserted!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 4️⃣ Main method to run
    public static void main(String[] args) {
        createTables();
        insertAllData();
    }
}
