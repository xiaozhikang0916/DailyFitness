package site.xiaozk.dailyfitness.utils

import org.jetbrains.compose.resources.StringResource
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import site.xiaozk.dailyfitness.repository.model.BodyField
import site.xiaozk.dailyfitness.resources.*

/**
 * @author: xiaozhikang
 * @create: 2023/4/15
 */

/**
 * Display mapping for [BodyField], kept in the UI layer so the repository model stays free
 * of Android resources.
 */
val BodyField.labelRes: StringResource
    get() = when (this) {
        BodyField.Weight -> Res.string.label_body_weight
        BodyField.Bust -> Res.string.label_bust_size
        BodyField.Waist -> Res.string.label_waist_size
        BodyField.Hip -> Res.string.label_hip_size
        BodyField.BodyFat -> Res.string.label_body_fat
    }

val BodyField.trailingRes: StringResource
    get() = when (this) {
        BodyField.Weight -> Res.string.label_weight_unit_kg
        BodyField.Bust, BodyField.Waist, BodyField.Hip -> Res.string.label_length_unit_cm
        BodyField.BodyFat -> Res.string.label_count_unit_percentage
    }

val BodyField.label: String
    @Composable get() = stringResource(labelRes)

val BodyField.trailing: String
    @Composable get() = stringResource(trailingRes)
