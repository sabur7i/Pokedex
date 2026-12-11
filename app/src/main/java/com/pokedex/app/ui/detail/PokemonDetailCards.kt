package com.pokedex.app.ui.detail

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pokedex.app.R
import com.pokedex.app.domain.Pokemon
import com.pokedex.app.ui.theme.BadgeText
import com.pokedex.app.ui.theme.JetBrainsMono
import com.pokedex.app.ui.theme.LedGreen
import com.pokedex.app.ui.theme.LedYellow

/** Valor que enche a barra de um status (Snorlax nível 100 tem 430 de HP) */
private const val STAT_BAR_MAX = 450f

@Composable
fun DescriptionCard(pokemon: Pokemon) {
    DetailCard(title = stringResource(R.string.description_card_header)) {
        CardText(pokemon.description)
    }
}

/** Nível, XP, evolução, status e registro. [evolution] é `null` se ela não estiver na Pokédex */
@Composable
fun TrainingCard(
    pokemon: Pokemon,
    evolution: Pokemon?,
    levelScale: () -> Float,
    onTrainClick: () -> Unit,
    onRareCandyClick: () -> Unit,
    onEvolveClick: () -> Unit,
    onRegisterClick: () -> Unit,
) {
    DetailCard(title = stringResource(R.string.training_card_header)) {
        Row(
            modifier = Modifier.padding(bottom = 4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(R.string.level, pokemon.level),
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        // Cresce a partir do canto esquerdo, onde o texto começa
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        scaleX = levelScale()
                        scaleY = levelScale()
                    },
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (pokemon.isMaxLevel) {
                    stringResource(R.string.experience_max)
                } else {
                    stringResource(
                        R.string.experience,
                        pokemon.experience,
                        pokemon.experienceToNextLevel,
                    )
                },
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = JetBrainsMono,
                fontSize = 11.sp,
            )
        }
        val experienceProgress by animateFloatAsState(
            targetValue = pokemon.experiencePercentage / 100f,
            label = "experienceProgress",
        )
        LinearProgressIndicator(
            progress = { experienceProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = LedYellow,
        )
        Row(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = onTrainClick, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.train_action))
            }
            OutlinedButton(
                onClick = onRareCandyClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text(stringResource(R.string.rare_candy_action))
            }
        }

        // Dica de evolução ou, quando já é possível evoluir, o botão para evoluir
        if (pokemon.canEvolve && evolution != null) {
            Button(
                onClick = onEvolveClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LedGreen,
                    contentColor = BadgeText,
                ),
            ) {
                Text(stringResource(R.string.evolve_action, evolution.name))
            }
        } else {
            CardText(evolutionHint(pokemon), Modifier.padding(top = 8.dp))
        }

        HorizontalDivider(Modifier.padding(vertical = 12.dp))

        // Status de batalha: crescem conforme o Pokémon sobe de nível
        Text(
            text = stringResource(R.string.stats_header),
            modifier = Modifier.padding(bottom = 8.dp),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
        val stats = pokemon.stats
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StatRow(stringResource(R.string.stat_hp), stats.hp)
            StatRow(stringResource(R.string.stat_attack), stats.attack)
            StatRow(stringResource(R.string.stat_defense), stats.defense)
            StatRow(stringResource(R.string.stat_speed), stats.speed)
        }

        HorizontalDivider(Modifier.padding(vertical = 12.dp))

        CardText(
            stringResource(
                if (pokemon.isRegistered) R.string.registered_status else R.string.unregistered_status
            )
        )
        Button(
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(
                stringResource(
                    if (pokemon.isRegistered) R.string.unregister_action else R.string.register_action
                )
            )
        }
    }
}

@Composable
fun DetailsCard(pokemon: Pokemon) {
    // Campos opcionais: quando não existem, a tela mostra um traço no lugar
    val notAvailable = stringResource(R.string.not_available)

    DetailCard(title = stringResource(R.string.details)) {
        HorizontalDivider(Modifier.padding(bottom = 8.dp))
        DetailRow(stringResource(R.string.category), pokemon.category)
        DetailRow(
            stringResource(R.string.height),
            stringResource(R.string.height_format, pokemon.heightInMeters),
        )
        DetailRow(
            stringResource(R.string.weight),
            stringResource(R.string.weight_format, pokemon.weightInKilograms),
        )
        DetailRow(stringResource(R.string.ability), pokemon.ability)
        DetailRow(stringResource(R.string.hidden_ability), pokemon.hiddenAbility ?: notAvailable)
        DetailRow(stringResource(R.string.evolves_to), pokemon.evolvesTo ?: notAvailable)
        DetailRow(stringResource(R.string.weaknesses), pokemon.weaknesses.joinToString(", "))
    }
}

/** Explica como o Pokémon evolui, tratando os casos em que não há evolução ou nível de evolução */
@Composable
private fun evolutionHint(pokemon: Pokemon): String {
    val evolvesTo = pokemon.evolvesTo
    val evolutionLevel = pokemon.evolutionLevel
    return when {
        evolvesTo == null -> stringResource(R.string.evolution_final)
        evolutionLevel == null -> stringResource(R.string.evolution_other_way, evolvesTo)
        pokemon.canEvolve -> stringResource(R.string.evolution_missing, evolvesTo)
        else -> stringResource(R.string.evolution_hint, evolvesTo, evolutionLevel)
    }
}

@Composable
private fun DetailCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(bottom = 8.dp),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 24.sp,
            lineHeight = 30.sp,
        )
        content()
    }
}

@Composable
private fun CardText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun StatRow(label: String, value: Int) {
    val progress by animateFloatAsState(targetValue = value / STAT_BAR_MAX, label = "statProgress")
    Row(verticalAlignment = Alignment.CenterVertically) {
        CardText(label, Modifier.width(96.dp))
        Text(
            text = stringResource(R.string.stat_value, value),
            modifier = Modifier
                .width(48.dp)
                .padding(end = 8.dp),
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = JetBrainsMono,
            fontSize = 13.sp,
            textAlign = TextAlign.End,
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .weight(1f)
                .height(6.dp),
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        CardText(label)
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
        )
    }
}
