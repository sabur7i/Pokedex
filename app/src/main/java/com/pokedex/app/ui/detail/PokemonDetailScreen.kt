package com.pokedex.app.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pokedex.app.R
import com.pokedex.app.domain.Pokemon
import com.pokedex.app.ui.component.BackButton
import com.pokedex.app.ui.component.BezelLeds
import com.pokedex.app.ui.component.BezelShape
import com.pokedex.app.ui.component.ErrorContent
import com.pokedex.app.ui.component.Led
import com.pokedex.app.ui.component.LoadingContent
import com.pokedex.app.ui.component.MessageContent
import com.pokedex.app.ui.component.TypeBadge
import com.pokedex.app.ui.imageRes
import com.pokedex.app.ui.theme.JetBrainsMono
import com.pokedex.app.ui.theme.PokedexBezel
import com.pokedex.app.ui.theme.PokedexRed
import com.pokedex.app.ui.theme.PokedexScreen
import com.pokedex.app.ui.theme.PokedexSpeaker

/** Tela 3: informações e treino de um Pokémon */
@Composable
fun PokemonDetailScreen(viewModel: PokemonDetailViewModel, onBackClick: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val levelScale = remember { Animatable(1f) }

    val messageText = message?.let { trainingMessageText(it) }
    LaunchedEffect(message) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            viewModel.onMessageShown()
        }
    }
    // O nível dá um "pulo" quando o Pokémon sobe de nível
    LaunchedEffect(message) {
        if (message is TrainingMessage.LeveledUp) {
            levelScale.animateTo(1.3f, tween(150))
        }
        levelScale.animateTo(1f, tween(150))
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            BackButton(onBackClick, Modifier.padding(horizontal = 4.dp, vertical = 8.dp))
            when (val state = uiState) {
                PokemonDetailUiState.Loading -> LoadingContent()
                PokemonDetailUiState.Error -> ErrorContent(viewModel::load)
                PokemonDetailUiState.NotFound ->
                    MessageContent(stringResource(R.string.pokemon_not_found))

                is PokemonDetailUiState.Success -> Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PokemonImage(state.pokemon)
                    PokemonHeader(state.pokemon)
                    DescriptionCard(state.pokemon)
                    TrainingCard(
                        pokemon = state.pokemon,
                        evolution = state.evolution,
                        levelScale = { levelScale.value },
                        onTrainClick = viewModel::train,
                        onRareCandyClick = viewModel::useRareCandy,
                        onEvolveClick = viewModel::evolve,
                        onRegisterClick = viewModel::toggleRegistered,
                    )
                    DetailsCard(state.pokemon)
                }
            }
        }
    }
}

@Composable
private fun trainingMessageText(message: TrainingMessage): String = when (message) {
    is TrainingMessage.ExperienceGained ->
        stringResource(R.string.experience_gained, message.experience)

    is TrainingMessage.LeveledUp ->
        stringResource(R.string.level_up_message, message.name, message.level)

    is TrainingMessage.MaxLevelReached ->
        stringResource(R.string.max_level_message, message.name)

    is TrainingMessage.Evolved ->
        stringResource(R.string.evolved_message, message.previousName, message.newName)
}

/** Tela da Pokédex com a imagem do Pokémon: moldura cinza, botão vermelho e alto-falante */
@Composable
private fun PokemonImage(pokemon: Pokemon) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PokedexBezel, BezelShape)
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 14.dp),
    ) {
        BezelLeds(Modifier.padding(bottom = 10.dp))
        // Ao evoluir, a imagem antiga some e a da evolução aparece
        AnimatedContent(
            targetState = pokemon.imageRes,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(PokedexScreen),
            transitionSpec = {
                (fadeIn(tween(350, delayMillis = 250)) + scaleIn(tween(350, delayMillis = 250), 0.6f))
                    .togetherWith(fadeOut(tween(250)) + scaleOut(tween(250), 0.6f))
            },
            label = "pokemonImage",
        ) { imageRes ->
            Image(
                painter = painterResource(imageRes),
                contentDescription = stringResource(R.string.pokemon_sprite),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        Row(
            modifier = Modifier.padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Led(color = PokedexRed, size = 22.dp)
            Spacer(Modifier.weight(1f))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) {
                    Box(
                        Modifier
                            .size(width = 32.dp, height = 3.dp)
                            .background(PokedexSpeaker)
                    )
                }
            }
        }
    }
}

/** Número, nome e badges de tipo e de fraquezas sobre o corpo vermelho */
@Composable
private fun PokemonHeader(pokemon: Pokemon) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Text(
            text = stringResource(R.string.pokemon_number, pokemon.number),
            color = Color.White,
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
        )
        Text(
            text = pokemon.name,
            modifier = Modifier.padding(bottom = 6.dp),
            color = Color.White,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
        )
        BadgeRow(pokemon.types)
        Text(
            text = stringResource(R.string.weaknesses),
            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
            color = Color.White,
            fontSize = 12.sp,
        )
        BadgeRow(pokemon.weaknesses.take(3))
    }
}

@Composable
private fun BadgeRow(types: List<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        types.forEach { TypeBadge(it) }
    }
}
