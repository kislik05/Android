package com.example.recallapp.domain.srs

import com.example.recallapp.data.Flashcard
import java.util.Calendar
import java.util.Date
import kotlin.math.round

object SrsCalculator {

    fun calculateNextReview(
        card: Flashcard,
        rating: SrsRating,
        currentDate: Date = Date()
    ): Flashcard {
        val currentEase = maxOf(1.3, card.easeFactor)
        val currentRepetitions = maxOf(0, card.repetitions)
        val currentInterval = maxOf(0, card.intervalDays)

        val newRepetitions: Int
        val newInterval: Int
        val newEaseFactor: Double
        val newMastered: Boolean

        when (rating) {
            SrsRating.AGAIN -> {
                newRepetitions = 0
                newInterval = 1
                newEaseFactor = maxOf(1.3, currentEase - 0.2)
                newMastered = false
            }

            SrsRating.HARD -> {
                newRepetitions = currentRepetitions + 1
                val prevInterval = if (currentInterval > 0) currentInterval else 1
                newInterval = maxOf(1, round(prevInterval * 1.2).toInt())
                newEaseFactor = maxOf(1.3, currentEase - 0.15)
                newMastered = card.mastered
            }

            SrsRating.GOOD -> {
                newRepetitions = currentRepetitions + 1
                newInterval = when (newRepetitions) {
                    1 -> 1
                    2 -> 3
                    else -> {
                        val prevInterval = if (currentInterval > 0) currentInterval else 1
                        maxOf(1, round(prevInterval * currentEase).toInt())
                    }
                }
                newEaseFactor = maxOf(1.3, currentEase)
                newMastered = true
            }

            SrsRating.EASY -> {
                newRepetitions = currentRepetitions + 1
                newInterval = when (newRepetitions) {
                    1 -> 4
                    2 -> 6
                    else -> {
                        val prevInterval = if (currentInterval > 0) currentInterval else 1
                        maxOf(1, round(prevInterval * (currentEase + 0.3)).toInt())
                    }
                }
                newEaseFactor = maxOf(1.3, currentEase + 0.15)
                newMastered = true
            }
        }

        val calendar = Calendar.getInstance().apply {
            time = currentDate
            add(Calendar.DAY_OF_YEAR, newInterval)
        }
        val nextReviewDate = calendar.time

        return card.copy(
            mastered = newMastered,
            repetitions = newRepetitions,
            intervalDays = newInterval,
            easeFactor = newEaseFactor,
            nextReviewAt = nextReviewDate,
            lastReviewedAt = currentDate
        )
    }
}
