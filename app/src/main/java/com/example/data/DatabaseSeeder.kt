package com.example.data

object DatabaseSeeder {
    suspend fun seedDatabase(database: AppDatabase) {
        // --- SMS Messages Seed ---
        val smsMessages = listOf(
            // --- For Her (English) ---
            SmsMessage(
                category = "For Her",
                language = "English",
                content = "Every moment with you feels like a dream I never want to wake up from. You are my everything."
            ),
            SmsMessage(
                category = "For Her",
                language = "English",
                content = "My heart smiles whenever I think about you. You bring so much sunshine into my life."
            ),
            SmsMessage(
                category = "For Her",
                language = "English",
                content = "Loving you is the easiest thing I have ever done. It feels as natural as breathing."
            ),
            SmsMessage(
                category = "For Her",
                language = "English",
                content = "You are the poetry I never knew how to write, and this life is the story I always wanted to tell."
            ),
            SmsMessage(
                category = "For Her",
                language = "English",
                content = "If I could hold you forever, I would. You have captured my soul and made me a better man."
            ),
            // --- For Her (Luganda) ---
            SmsMessage(
                category = "For Her",
                language = "Luganda",
                content = "Mutima gwange buli lunaku gukwagala nga bwe kitasoboka kubala. Oli kyama kya bulamu gwange."
            ),
            SmsMessage(
                category = "For Her",
                language = "Luganda",
                content = "Okwagala kwo kumpa emirembe mu mutima. Oli musana ogwakira obulamu gwange buli ssaawa."
            ),

            // --- For Him (English) ---
            SmsMessage(
                category = "For Him",
                language = "English",
                content = "You are my safe place, my strength, and my forever. I am so blessed to be yours."
            ),
            SmsMessage(
                category = "For Him",
                language = "English",
                content = "Every heartbeat reminds me how lucky I am to have you by my side. You complete me."
            ),
            SmsMessage(
                category = "For Him",
                language = "English",
                content = "No matter where I go, my heart always finds its way back to you. You are my true home."
            ),
            // --- For Him (Luganda) ---
            SmsMessage(
                category = "For Him",
                language = "Luganda",
                content = "Oli musajja ow'amaanyi n'omukwano gunguza. Siriimu kubanga oli nange obulamu bwange bwonna."
            ),

            // --- Good Morning (English) ---
            SmsMessage(
                category = "Good Morning",
                language = "English",
                content = "Good morning, my love! I hope your day is as beautiful and bright as your smile."
            ),
            SmsMessage(
                category = "Good Morning",
                language = "English",
                content = "Waking up and knowing you are mine is the best feeling in the world. Have an amazing morning!"
            ),
            // --- Good Morning (Luganda) ---
            SmsMessage(
                category = "Good Morning",
                language = "Luganda",
                content = "Wasuze otyanno mukwano gwange? Nsubira wasuze bulungi buli kintu kijja kuba kirungi leero."
            ),

            // --- Good Night (English) ---
            SmsMessage(
                category = "Good Night",
                language = "English",
                content = "Good night, my sweet angel. Sleep tight and dream of us. I'll be loving you in my dreams."
            ),
            SmsMessage(
                category = "Good Night",
                language = "English",
                content = "May the stars bring you sweet dreams and the moon guide your sleep. I love you to the moon and back."
            ),
            // --- Good Night (Luganda) ---
            SmsMessage(
                category = "Good Night",
                language = "Luganda",
                content = "Webake bulungi muwagizi wange. Mutima gwange gukusindika ebirowoozo ebirungi eby'otulo."
            ),

            // --- Missing You (English) ---
            SmsMessage(
                category = "Missing You",
                language = "English",
                content = "Every second without you feels like an eternity. I miss your warm hugs and sweet laughter so much."
            ),
            SmsMessage(
                category = "Missing You",
                language = "English",
                content = "Distance may keep us apart, but you are always the first and last thought on my mind."
            ),
            // --- Missing You (Luganda) ---
            SmsMessage(
                category = "Missing You",
                language = "Luganda",
                content = "Nkusubwa buli lunaku n'okusaba mutima gwange gukubeere okumpi. Oli munene nnyo mu bulamu bwange."
            ),

            // --- Birthday Love Wishes (English) ---
            SmsMessage(
                category = "Birthday Love",
                language = "English",
                content = "Happy birthday to the ruler of my heart! May this year bring you all the endless joy you deserve."
            ),
            SmsMessage(
                category = "Birthday Love",
                language = "English",
                content = "Happy birthday, my love! Celebrating you is my absolute favorite thing. Thank you for being born."
            ),

            // --- Anniversary (English) ---
            SmsMessage(
                category = "Anniversary Messages",
                language = "English",
                content = "Happy Anniversary, my darling! Every day with you is a celebration of true love and deep companionship."
            ),

            // --- Valentine's (English) ---
            SmsMessage(
                category = "Valentine's Messages",
                language = "English",
                content = "You are my forever Valentine. Thank you for filling my life with sweet romance and unconditional love."
            ),

            // --- Apology (English) ---
            SmsMessage(
                category = "Apology Messages",
                language = "English",
                content = "I am so sorry for hurting you, my love. Your happiness is everything to me, please forgive me."
            ),

            // --- Long Romantic (English) ---
            SmsMessage(
                category = "Long Romantic Messages",
                language = "English",
                content = "From the moment our eyes first met, I knew that you were destined to change my life forever. Your laughter is my melody, your touch is my comfort, and your presence is my peace. I promise to stand by you through every high and low, keeping my heart wrapped inside your love forever."
            ),

            // --- Flirty Texts (English) ---
            SmsMessage(
                category = "Flirty Texts",
                language = "English",
                content = "Are you a magician? Because whenever I look at you, everyone else disappears."
            ),

            // --- Pickup Lines (English) ---
            SmsMessage(
                category = "Pickup Lines",
                language = "English",
                content = "Do you have a map? Because I keep getting lost in your eyes."
            ),

            // --- Wedding Wishes (English) ---
            SmsMessage(
                category = "Wedding Wishes",
                language = "English",
                content = "Wishing you both a lifetime of shared dreams, happy horizons, and deep romantic devotion. Congratulations on your marriage!"
            )
        )
        database.smsDao().insertAll(smsMessages)

        // --- Poems Seed ---
        val poems = listOf(
            LovePoem(
                title = "Forever in Your Eyes",
                author = "Snique",
                language = "English",
                category = "Forever Love Poems",
                body = "In your eyes, I find my home,\n" +
                        "A tranquil place where shadows fade.\n" +
                        "No longer bound to walk alone,\n" +
                        "Beside the vows that we have made.\n\n" +
                        "Your gentle touch, a soothing breeze,\n" +
                        "That calms the tempests in my soul.\n" +
                        "With you, my heart is at its ease,\n" +
                        "Your love has come to make me whole."
            ),
            LovePoem(
                title = "A Symphony of Hearts",
                author = "Sophie",
                language = "English",
                category = "Deep Love Poems",
                body = "Like two rivers rushing to the sea,\n" +
                        "Our currents merge in rhythmic grace.\n" +
                        "A sacred bond, forever free,\n" +
                        "Locked in a warm and sweet embrace.\n\n" +
                        "You are the whisper in the quiet night,\n" +
                        "The guiding star when paths are dark.\n" +
                        "Within your arms, the world is bright,\n" +
                        "Ignited by a divine and holy spark."
            ),
            LovePoem(
                title = "Omukwano Ogw'amazima",
                author = "Sophie",
                language = "Luganda",
                category = "Deep Poems",
                body = "Okwagala kwo kusinga eby'obugagga,\n" +
                        "Kundeese emirembe mu mutima gwange.\n" +
                        "Buli kaseera nkungiriza n'omukwano,\n" +
                        "Ggwe musana ogwakira obulamu bwange.\n\n" +
                        "Siriimu nnyo kubanga oli wange,\n" +
                        "Nze nkusaba obeerenga nange bulijjo.\n" +
                        "Obulamu buno mbuwagira gy'oli,\n" +
                        "Oli mutima gwange, oli ddembe lyange."
            ),
            LovePoem(
                title = "Omutima Gukwagala",
                author = "Snique",
                language = "Luganda",
                category = "Short Poems",
                body = "Omutima gwange gukwagala buli lunaku,\n" +
                        "Oli musana ogwakira obulamu bwange.\n" +
                        "Siriimu kubanga oli naawe,\n" +
                        "Oli munnyo ogubala ennyonta y'okwagala."
            )
        )
        database.poemDao().insertAll(poems)

        // --- Stories Seed ---
        val stories = listOf(
            // Snique & Sophie Series
            LoveStory(
                series = "Snique & Sophie",
                chapterNumber = 1,
                chapterTitle = "How They Met",
                content = "It was a rainy Tuesday afternoon in the bustling city of Kampala. Sophie was sitting by the window of a small coffee shop, writing in her journal. She looked out at the rain, watching people run for cover.\n\n" +
                        "Suddenly, the door flew open, and in walked Snique, drenched from head to toe. The coffee shop was packed, and the only vacant seat was the one opposite Sophie. With an apologetic smile, Snique asked if he could share the table. Sophie nodded and smiled.\n\n" +
                        "As Snique dried his glasses, he noticed Sophie's journal. To break the ice, he asked what she was writing. That single question sparked a conversation that lasted for three hours. They talked about books, music, dreams, and life. By the time the rain stopped, they both knew that this random meeting was the beginning of something magical.",
                moralLesson = "Sometimes, the most beautiful chapters of our lives begin with an unexpected shower."
            ),
            LoveStory(
                series = "Snique & Sophie",
                chapterNumber = 2,
                chapterTitle = "Secret Crush",
                content = "Weeks passed, and Snique and Sophie became inseparable friends. They met for coffee every weekend, visited museums, and explored the city. However, beneath the friendship, a deep, secret crush was brewing.\n\n" +
                        "Snique would spend hours searching for the perfect music to recommend to Sophie, while Sophie would dress up a little extra whenever they were scheduled to meet. Neither of them wanted to say anything, fearing that expressing their romantic interest might ruin the beautiful friendship they had built.\n\n" +
                        "One day, Sophie left her journal on the table while going to the restroom. On the open page, Snique saw a sketch of himself, surrounded by hearts and a small poem about falling in love. His heart skipped a beat. When she returned, he held her hand and whispered, 'I feel exactly the same way.'",
                moralLesson = "Honesty and vulnerability are the golden keys that unlock hidden romance."
            ),
            LoveStory(
                series = "Snique & Sophie",
                chapterNumber = 3,
                chapterTitle = "First Date",
                content = "For their first official date, Snique planned a surprise. He drove Sophie to a beautiful hilltop overlooking Kampala. He had set up a private, elegant picnic under a large canopy decorated with fairy lights.\n\n" +
                        "As the sun set, painting the sky in deep shades of gold and purple, they laughed, shared delicious local delicacies, and played sweet romantic tunes. It was the perfect evening. In that moment, surrounded by the soft breeze, Snique asked Sophie to be his girlfriend, and she happily agreed with a warm, unforgettable kiss.",
                moralLesson = "Effort and thoughtfulness mean far more than expensive gestures."
            ),
            // Other stories
            LoveStory(
                series = "James & Maria",
                chapterNumber = 1,
                chapterTitle = "The Shared Bookshelf",
                content = "James and Maria were rival book collectors in town. They always ended up at the same old bookstore, fighting over the rarest first editions. One day, they both grabbed the same copy of a classic romantic novel. Instead of arguing, they decided to share it, reading it chapter by chapter together. That shared bookshelf soon became a shared life.",
                moralLesson = "Shared passions have a powerful way of bridging differences and breeding love."
            ),
            LoveStory(
                series = "Brian & Lydia",
                chapterNumber = 1,
                chapterTitle = "Love Across the Waves",
                content = "Brian lived in the quiet countryside, while Lydia was a marine biologist stationed on a remote island. For two years, they communicated solely through handwritten letters carried by coastal ferries. Every letter was a piece of their souls. When Lydia finally returned to the mainland, their connection was stronger than couples who saw each other every day.",
                moralLesson = "True love is not measured by physical proximity, but by the depth of emotional commitment."
            )
        )
        database.storyDao().insertAll(stories)

        // --- Quotes Seed ---
        val quotes = listOf(
            LoveQuote(
                text = "The best thing to hold onto in life is each other.",
                author = "Audrey Hepburn",
                category = "Love Quotes"
            ),
            LoveQuote(
                text = "We loved with a love that was more than love.",
                author = "Edgar Allan Poe",
                category = "Love Quotes"
            ),
            LoveQuote(
                text = "A successful marriage requires falling in love many times, always with the same person.",
                author = "Mignon McLaughlin",
                category = "Marriage Quotes"
            ),
            LoveQuote(
                text = "To be fully seen by somebody, then, and be loved anyhow - this is a human offering that can border on miraculous.",
                author = "Elizabeth Gilbert",
                category = "Relationship Quotes"
            ),
            LoveQuote(
                text = "Omukwano gwe gusinga eby'obugagga mu bulamu.",
                author = "Traditional",
                category = "Luganda Love Quotes"
            )
        )
        database.quoteDao().insertAll(quotes)

        // --- Riddles Seed ---
        val riddles = listOf(
            LoveRiddle(
                question = "Ani annyiba omutima buli lunaku nga talina mukono?",
                answer = "Omukwano (Love)"
            ),
            LoveRiddle(
                question = "Kiki ekitambula okuva ku mutima okutuuka ku mutima?",
                answer = "Okwagala (Affection)"
            ),
            LoveRiddle(
                question = "Kintu ki ekisinga okuba ekigagga naye nga tekigulibwa ssente mu nsi?",
                answer = "Omukwano gw'amazima (True Love)"
            )
        )
        database.riddleDao().insertAll(riddles)

        // --- Proverbs Seed ---
        val proverbs = listOf(
            LoveProverb(
                proverb = "Okwagala tekulonda.",
                translation = "Love does not discriminate or select.",
                explanation = "True love falls on anyone, regardless of their status, wealth, or background. It is blind to superficial differences."
            ),
            LoveProverb(
                proverb = "Omutima tegugulibwa ssente.",
                translation = "The heart cannot be bought with money.",
                explanation = "Gifts and money can buy comfort, but they cannot force a heart to genuinely love. Real romantic affection is priceless."
            ),
            LoveProverb(
                proverb = "Omukwano gwe gusinga eby'obugagga.",
                translation = "Love is greater than material wealth.",
                explanation = "Happiness in life comes from loving relationships and peace of mind, not from piles of gold and silver."
            )
        )
        database.proverbDao().insertAll(proverbs)

        // --- Relationship Tips Seed ---
        val tips = listOf(
            RelationshipTip(
                topic = "Building Trust",
                content = "Trust is built in small moments, not major milestones. Be consistent, keep your promises, show up when you say you will, and be completely honest about your mistakes. Apologizing sincerely is a major brick in the wall of trust."
            ),
            RelationshipTip(
                topic = "Communication",
                content = "Effective communication is more about listening than speaking. Focus on active listening, validate your partner's feelings instead of immediately defending yourself, and use 'I feel' statements instead of accusing 'You always' statements."
            ),
            RelationshipTip(
                topic = "Respect",
                content = "Respect means honoring your partner's boundaries, differences, and independence. Never mock or dismiss their concerns in public or private. Treat their aspirations and worries with the exact same weight as your own."
            ),
            RelationshipTip(
                topic = "Long Distance",
                content = "Maintain a shared routine even when physically apart. Watch movies together online, send small surprise packages, communicate regularly but don't over-smother, and always have a clear, agreed-upon timeline for when you will see each other next."
            )
        )
        database.tipDao().insertAll(tips)
    }
}
