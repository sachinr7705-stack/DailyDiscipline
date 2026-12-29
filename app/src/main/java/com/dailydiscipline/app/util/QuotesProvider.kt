package com.dailydiscipline.app.util

import java.time.LocalDate

data class MotivationalQuote(
    val text: String,
    val author: String
)

object QuotesProvider {
    val quotes = listOf(
        MotivationalQuote("Discipline is choosing between what you want now and what you want most.", "Abraham Lincoln"),
        MotivationalQuote("We are what we repeatedly do. Excellence, then, is not an act, but a habit.", "Will Durant"),
        MotivationalQuote("Small daily improvements over time lead to stunning results.", "Robin Sharma"),
        MotivationalQuote("You do not rise to the level of your goals. You fall to the level of your systems.", "James Clear"),
        MotivationalQuote("The secret of your future is hidden in your daily routine.", "Mike Murdock"),
        MotivationalQuote("First forget inspiration. Habit is more dependable.", "Octavia Butler"),
        MotivationalQuote("Mastering others is strength; mastering yourself is true power.", "Lao Tzu"),
        MotivationalQuote("Win the morning, win the day.", "Tim Ferriss"),
        MotivationalQuote("Motivation gets you going, but discipline keeps you growing.", "John C. Maxwell"),
        MotivationalQuote("Consistency is what transforms average into excellence.", "Unknown"),
        MotivationalQuote("One day or day one. You decide.", "Paulo Coelho"),
        MotivationalQuote("Calm mind brings inner strength and self-confidence.", "Dalai Lama"),
        MotivationalQuote("Action expresses priorities.", "Mahatma Gandhi"),
        MotivationalQuote("Do something today that your future self will thank you for.", "Sean Patrick Flanery"),
        MotivationalQuote("The pain of discipline weighs ounces, while the pain of regret weighs tons.", "Jim Rohn"),
        MotivationalQuote("Focus on progress, not perfection.", "Bill Phillips"),
        MotivationalQuote("Your mind is a powerful thing. When you fill it with positive thoughts, your life changes.", "Unknown"),
        MotivationalQuote("Self-control is strength. Right thought is mastery. Calmness is power.", "James Allen"),
        MotivationalQuote("Greatness is built in the quiet hours when nobody is watching.", "Unknown"),
        MotivationalQuote("Show up every single day, especially when you do not feel like it.", "Unknown"),
        MotivationalQuote("Be stronger than your strongest excuse.", "Unknown"),
        MotivationalQuote("A year from now you may wish you had started today.", "Karen Lamb"),
        MotivationalQuote("Silence the noise, honor your routine, and trust the process.", "Unknown"),
        MotivationalQuote("Success is the sum of small efforts, repeated day in and day out.", "Robert Collier")
    )

    fun quoteForDate(date: LocalDate, offset: Int = 0): MotivationalQuote {
        val index = Math.floorMod(date.dayOfYear + offset, quotes.size)
        return quotes[index]
    }
}
