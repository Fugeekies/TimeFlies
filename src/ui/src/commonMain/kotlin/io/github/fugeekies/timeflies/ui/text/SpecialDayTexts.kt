package io.github.fugeekies.timeflies.ui.text

import io.github.fugeekies.timeflies.domain.model.SpecialDay
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.resources.special_days_names
import org.jetbrains.compose.resources.getStringArray
import org.jetbrains.compose.resources.stringArrayResource
import androidx.compose.runtime.Composable

object SpecialDayTexts {
    @Composable
    fun name(day: SpecialDay): String =
        stringArrayResource(Res.array.special_days_names)[day.ordinal]

    suspend fun nameOutsideCompose(day: SpecialDay): String =
        getStringArray(Res.array.special_days_names)[day.ordinal]
}
