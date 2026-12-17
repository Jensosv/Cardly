package dev.emlabs.cardly.domain.usecase

import dev.emlabs.cardly.domain.model.GreetingPeriod
import java.util.Calendar

class GetGreetingPeriodUseCase(
    private val currentHourProvider: () -> Int = {
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }
) {
    operator fun invoke(): GreetingPeriod {
        return when (currentHourProvider()) {
            in 0..11 -> GreetingPeriod.MORNING
            in 12..17 -> GreetingPeriod.AFTERNOON
            else -> GreetingPeriod.NIGHT
        }
    }
}
