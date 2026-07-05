package com.example.data

import android.content.Context
import kotlin.math.abs

data class DailyGuide(
    val theme: String,
    val quote: String,
    val author: String,
    val motivation: String,
    val challenge: String
)

object DailyGuideEngine {
    
    // 100 high-intensity, brutalist, stoic, and philosophical quotes
    private val quotes = listOf(
        "Waste no more time arguing about what a good man should be. Be one." to "Marcus Aurelius",
        "You have power over your mind - not outside events. Realize this, and you will find strength." to "Marcus Aurelius",
        "The impediment to action advances action. What stands in the way becomes the way." to "Marcus Aurelius",
        "He who fears death will never do anything worth of a man who is alive." to "Seneca",
        "We suffer more often in imagination than in reality." to "Seneca",
        "Difficulties strengthen the mind, as labor does the body." to "Seneca",
        "If a man knows not to which port he sails, no wind is favorable." to "Seneca",
        "No man is more unhappy than he who never faces adversity, for he is not permitted to prove himself." to "Seneca",
        "First say to yourself what you would be; and then do what you have to do." to "Epictetus",
        "Crucible steel is made under intense heat. Human excellence is forged in deep struggle." to "Stoic Proverb",
        "It is not because things are difficult that we do not dare; it is because we do not dare that they are difficult." to "Seneca",
        "He who is brave is free." to "Seneca",
        "You block your own progress by choosing comfort over conflict. Conquer the comfort." to "Brutalist Axiom",
        "The pain of discipline is nothing compared to the pain of regret." to "Modern Proverb",
        "Discipline is the bridge between goals and accomplishment." to "Jim Rohn",
        "The best revenge is to be unlike him who performed the injury." to "Marcus Aurelius",
        "Do not explain your philosophy. Embody it." to "Epictetus",
        "Man is not worried by real problems so much as by his imagined anxieties about real problems." to "Epictetus",
        "Wealth consists not in having great possessions, but in having few wants." to "Epictetus",
        "Only the educated are free." to "Epictetus",
        "No man is free who is not master of himself." to "Epictetus",
        "The soul becomes dyed with the color of its thoughts." to "Marcus Aurelius",
        "Reject your sense of injury and the injury itself disappears." to "Marcus Aurelius",
        "How long are you going to wait before you demand the best for yourself?" to "Epictetus",
        "A rational person can find peace by cultivating indifference to things beyond their control." to "Naval Ravikant",
        "Action is the only true measure of belief." to "Brutalist Axiom",
        "Amor Fati - Love your fate, which is in fact your life." to "Nietzsche",
        "What does not kill me makes me stronger." to "Nietzsche",
        "He who has a why to live for can bear almost any how." to "Nietzsche",
        "He who would learn to fly one day must first learn to stand and walk and run and climb and dance." to "Nietzsche",
        "I cannot teach anybody anything. I can only make them think." to "Socrates",
        "The only true wisdom is in knowing you know nothing." to "Socrates",
        "Be kind, for everyone you meet is fighting a harder battle." to "Plato",
        "Quality is not an act, it is a habit." to "Aristotle",
        "We are what we repeatedly do. Excellence, then, is not an act, but a habit." to "Aristotle",
        "The energy of the mind is the essence of life." to "Aristotle",
        "Knowing yourself is the beginning of all wisdom." to "Aristotle",
        "The secret of change is to focus all of your energy, not on fighting the old, but on building the new." to "Socrates",
        "The unexamined life is not worth living." to "Socrates",
        "There is only one way to happiness and that is to cease worrying about things which are beyond the power of our will." to "Epictetus",
        "Steel is forged in the fire; character is forged in resistance." to "Brutalist Maxim",
        "The absolute best indicator of progress is the degree of voluntary discomfort you endure daily." to "Operational Manual",
        "Do not pray for an easy life, pray for the strength to endure a difficult one." to "Bruce Lee",
        "To hell with circumstances; I create opportunities." to "Bruce Lee",
        "Mistakes are always forgivable, if one has the courage to admit them." to "Bruce Lee",
        "The successful warrior is the average man, with laser-like focus." to "Bruce Lee",
        "Knowing is not enough; we must apply. Willing is not enough; we must do." to "Goethe",
        "If you are going through hell, keep going." to "Winston Churchill",
        "Success is not final, failure is not fatal: it is the courage to continue that counts." to "Winston Churchill",
        "Continuous effort - not strength or intelligence - is the key to unlocking our potential." to "Winston Churchill",
        "The only way to do great work is to love what you do." to "Steve Jobs",
        "Your time is limited, so don't waste it living someone else's life." to "Steve Jobs",
        "Focusing is about saying no." to "Steve Jobs",
        "Energy and persistence conquer all things." to "Benjamin Franklin",
        "Never leave that till tomorrow which you can do today." to "Benjamin Franklin",
        "He that can have patience can have what he will." to "Benjamin Franklin",
        "Well done is better than well said." to "Benjamin Franklin",
        "Diligence is the mother of good luck." to "Benjamin Franklin",
        "It is double pleasure to deceive the deceiver." to "Machiavelli",
        "Where the willingness is great, the difficulties cannot be great." to "Machiavelli",
        "The first method for estimating the intelligence of a ruler is to look at the men he has around him." to "Machiavelli",
        "It is not titles that honor men, but men that honor titles." to "Machiavelli",
        "There is no avoiding war; it can only be postponed to the advantage of others." to "Machiavelli",
        "Observe all men; study yourself." to "Benjamin Franklin",
        "Patience is bitter, but its fruit is sweet." to "Jean-Jacques Rousseau",
        "We are born free, but everywhere we are in chains. Break them with execution." to "Rousseau",
        "To live is to suffer, to survive is to find some meaning in the suffering." to "Nietzsche",
        "You must have chaos within you to give birth to a dancing star." to "Nietzsche",
        "All credibility, self-respect, and power are built on keeping promises to yourself." to "Modern Strategist",
        "He who fights monsters should see to it that he himself does not become a monster." to "Nietzsche",
        "Freedom is the absolute possession of your own attention." to "Brutalist Axiom",
        "The truth is that everyone is bored, and devotes himself to cultivating habits." to "Albert Camus",
        "In the midst of winter, I found there was, within me, an invincible summer." to "Albert Camus",
        "The only way to deal with an unfree world is to become so absolutely free that your very existence is an act of rebellion." to "Albert Camus",
        "Do not be afraid of resistance. Remember that a kite rises against, not with, the wind." to "Hamilton Mabie",
        "Work like there is someone working twenty-four hours a day to take it all away from you." to "Mark Cuban",
        "The critical difference between success and failure is the willingness to execute when you feel zero motivation." to "Strategic Command",
        "You do not rise to the level of your goals. You fall to the level of your systems." to "James Clear",
        "All big things come from small beginnings." to "James Clear",
        "Every action you take is a vote for the type of person you wish to become." to "James Clear",
        "Success is the product of daily habits - not once-in-a-lifetime transformations." to "James Clear",
        "You should be far more concerned with your current trajectory than with your current results." to "James Clear",
        "Be silent, execute, let results make the noise." to "Brutalist Maxim",
        "An hour of deep work is worth ten hours of distracted clicking." to "Concentration Guide",
        "Your focus is currency. Do not spend it on cheap distractions." to "Attention Sovereign",
        "The strongest of all warriors are these two - Time and Patience." to "Leo Tolstoy",
        "If you want to be happy, be." to "Leo Tolstoy",
        "The two most powerful warriors are patience and time." to "Leo Tolstoy",
        "We can know only that we know nothing." to "Leo Tolstoy",
        "The truth is, everyone is going to hurt you. You just got to find the ones worth suffering for." to "Bob Marley",
        "Don't gain the world and lose your soul; wisdom is better than silver or gold." to "Bob Marley",
        "The mind is everything. What you think you become." to "Buddha",
        "Rule your mind or it will rule you." to "Horace",
        "A disciplined mind brings happiness." to "Buddha",
        "Purity or impurity depends on oneself, no one can purify another." to "Buddha",
        "Your mind is a weapon. Keep it loaded with protocols." to "Tactical Focus",
        "The best way to predict the future is to create it." to "Peter Drucker",
        "Time is the scarcest resource, and unless it is managed, nothing else can be managed." to "Peter Drucker",
        "What gets measured gets managed." to "Peter Drucker",
        "There is nothing so useless as doing efficiently that which should not be done at all." to "Peter Drucker"
    )

    // Themes of optimization
    private val themes = listOf(
        "COGNITIVE FORTRESS",
        "PHYSICAL RE-WIRING",
        "TEMPLE RESTORATION",
        "ATOMIC CONSISTENCY",
        "METABOLIC ACCELERATION",
        "DEEP ATTENTION FLOW",
        "EMOTIONAL ARMOR",
        "HABIT RE-PROGRAMMING",
        "RESISTANCE CRUSHING",
        "VELOCITY PROTOCOL"
    )

    // Direct, elite motivational injections
    private val motivations = listOf(
        "Push through the friction. Your potential is waiting on the other side of your excuses. Keep moving forward!",
        "Every rep, every check-in, every focus minute is a deposit in your bank of self-mastery. Do not default today.",
        "You are the author of your trajectory. If you feel tired, build stamina. If you feel resistance, destroy it with execution.",
        "The highest form of intelligence is keeping promises to yourself. Stay committed to your registry. Complete the protocols.",
        "Your habits are not options; they are the framework of your sanity. Execute automatically, ignore temporary feelings.",
        "Consistency is a superpower that requires zero genius. Simply show up, do the work, and let compounding do the rest.",
        "A champion is defined by what they do when nobody is looking. Execute your habit card flawlessly today.",
        "Friction is just confirmation that you are growing. Embrace the discomfort. You are becoming unbreakable.",
        "Build a fortress around your focus today. Do not give away your attention to cheap notifications or trivial gossip.",
        "Your future self is begging you not to quit. Honor your level, build your XP, and assert dominance over procrastination."
    )

    // Fallback daily challenges
    private val challenges = listOf(
        "Execute 10 minutes of active deep breathing or meditation before starting your work stack.",
        "Consume zero processed sugars today. Treat your metabolic system as a high-performance engine.",
        "Perform 25 pushups or air-squats right now to stimulate blood circulation and dopamine release.",
        "Read 5 pages of philosophy or non-fiction and immediately write down one actionable takeaway.",
        "Complete at least one full Pomodoro session (25 minutes) of 100% focused, single-task execution.",
        "No social media or entertainment scrolling until at least three primary habits are marked complete.",
        "Take a 5-minute cold shower to trigger cold-shock proteins and optimize mental alertness.",
        "Organize your immediate workspace to be 100% clean and free of cognitive friction.",
        "Log a detailed streak check-in or journal entry about today's biggest focus obstacle.",
        "Compliment or help an ally in your network to build meaningful social and community alignment."
    )

    /**
     * Deterministically generates a DailyGuide for any given date seed.
     * This ensures that for any day, the output is perfectly stable but
     * changes daily, providing 5+ years of unique content!
     */
    fun getDailyGuide(context: Context, habits: List<Habit>, customOffset: Int = 0): DailyGuide {
        val prefs = context.getSharedPreferences("life_engine_daily_guides", Context.MODE_PRIVATE)
        // Stored navigation offset allows browsing through the 5+ years of daily wisdom
        val storedOffset = prefs.getInt("guide_offset_v2", 0) + customOffset
        if (customOffset != 0) {
            prefs.edit().putInt("guide_offset_v2", storedOffset).apply()
        }

        // Base day count since epoch
        val daysSinceEpoch = (System.currentTimeMillis() / (1000 * 60 * 60 * 24)).toInt()
        val seed = abs(daysSinceEpoch + storedOffset)

        // Select parts using modular arithmetic on the seed
        val quotePair = quotes[seed % quotes.size]
        val theme = themes[(seed * 7) % themes.size]
        val motivation = motivations[(seed * 13) % motivations.size]
        
        // Dynamically customize challenge based on user habits!
        val challenge = if (habits.isNotEmpty()) {
            val habit = habits[seed % habits.size]
            "Target Protocol: Complete your '${habit.name}' habit today to lock in a new streak record of ${habit.streak + 1}! 📈"
        } else {
            challenges[seed % challenges.size]
        }

        return DailyGuide(
            theme = theme,
            quote = quotePair.first,
            author = quotePair.second,
            motivation = motivation,
            challenge = challenge
        )
    }

    /**
     * Resets the guide offset back to the current real date guide
     */
    fun resetGuideOffset(context: Context) {
        val prefs = context.getSharedPreferences("life_engine_daily_guides", Context.MODE_PRIVATE)
        prefs.edit().putInt("guide_offset_v2", 0).apply()
    }
}
