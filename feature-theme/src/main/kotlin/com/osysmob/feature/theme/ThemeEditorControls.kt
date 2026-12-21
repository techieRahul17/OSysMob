package com.osysmob.feature.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.osysmob.core.data.theme.AccentChoice
import com.osysmob.core.design.Tokens

// The building blocks of the theme editor.

/** A round color sample. The chosen one has a ring around it. */
@Composable
internal fun Swatch(choice: AccentChoice, selected: Boolean, enabled: Boolean, onSelect: () -> Unit) {
    val accent = choice.toAccent()
    val name = stringResource(ACCENT_NAMES.getValue(choice))
    Box(
        modifier =
            Modifier
                .size(Tokens.size.touchTarget)
                .clip(CircleShape)
                .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect)
                .semantics { contentDescription = name }
                .then(if (selected) Modifier.border(Tokens.size.ring, Tokens.color.text, CircleShape) else Modifier)
                .padding(Tokens.size.ring * 2)
                .background(if (Tokens.color.isDark) accent.dark else accent.light, CircleShape)
    )
}

@Composable
internal fun <T : Enum<T>> ChoiceSection(title: Int, options: Map<T, Int>, selected: T, onSelect: (T) -> Unit) {
    Section(title) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.entries.forEachIndexed { index, (choice, label) ->
                SegmentedButton(
                    selected = choice == selected,
                    onClick = { onSelect(choice) },
                    shape = SegmentedButtonDefaults.itemShape(index, options.size, baseShape = Tokens.shape.control),
                    modifier = Modifier.heightIn(min = Tokens.size.touchTarget),
                    colors = segmentColors(),
                    // The accent fill shows the choice, so the check mark would only take room from the label.
                    icon = {}
                ) {
                    Text(stringResource(label))
                }
            }
        }
    }
}

@Composable
private fun segmentColors() = SegmentedButtonDefaults.colors(
    activeContainerColor = Tokens.color.accent,
    activeContentColor = Tokens.color.onAccent,
    activeBorderColor = Tokens.color.accent,
    inactiveContainerColor = Tokens.color.background,
    inactiveContentColor = Tokens.color.text,
    inactiveBorderColor = Tokens.color.outline
)

@Composable
internal fun Section(title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Tokens.spacing.s)) {
        Text(stringResource(title), style = Tokens.type.heading)
        content()
    }
}

private val ACCENT_NAMES =
    mapOf(
        AccentChoice.SEA_GLASS to R.string.theme_accent_sea_glass,
        AccentChoice.CORAL to R.string.theme_accent_coral,
        AccentChoice.IRIS to R.string.theme_accent_iris,
        AccentChoice.MOSS to R.string.theme_accent_moss,
        AccentChoice.AMBER to R.string.theme_accent_amber
    )
