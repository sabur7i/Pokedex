package com.pokedex.app.ui.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.pokedex.app.R
import com.pokedex.app.domain.Pokemon
import com.pokedex.app.ui.component.BezelLeds
import com.pokedex.app.ui.component.BezelShape
import com.pokedex.app.ui.component.ErrorContent
import com.pokedex.app.ui.component.LoadingContent
import com.pokedex.app.ui.component.MessageContent
import com.pokedex.app.ui.component.TypeBadge
import com.pokedex.app.ui.imageRes
import com.pokedex.app.ui.theme.JetBrainsMono
import com.pokedex.app.ui.theme.LedRed
import com.pokedex.app.ui.theme.LedYellow
import com.pokedex.app.ui.theme.PokedexBezel
import com.pokedex.app.ui.theme.PokedexScreen

/** Moldura cinza com a "tela" da Pokédex, que mostra o conteúdo de acordo com o [uiState] */
@Composable
fun PokemonListContent(
    uiState: PokemonListUiState,
    emptyMessage: String,
    onRetryClick: () -> Unit,
    onPokemonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(PokedexBezel, BezelShape)
            .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 24.dp),
    ) {
        BezelLeds(Modifier.padding(bottom = 10.dp))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .background(PokedexScreen),
        ) {
            when (uiState) {
                PokemonListUiState.Loading -> LoadingContent()
                PokemonListUiState.Error -> ErrorContent(onRetryClick)
                PokemonListUiState.Empty -> MessageContent(emptyMessage)
                is PokemonListUiState.Success -> PokemonList(uiState.pokemonList, onPokemonClick)
            }
        }
    }
}

@Composable
private fun PokemonList(pokemonList: List<Pokemon>, onPokemonClick: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(pokemonList, key = { it.id }) { pokemon ->
            PokemonListItem(pokemon, onClick = { onPokemonClick(pokemon.id) })
        }
    }
}

@Composable
private fun PokemonListItem(pokemon: Pokemon, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(pokemon.imageRes),
            contentDescription = stringResource(R.string.pokemon_sprite),
            modifier = Modifier
                .size(72.dp)
                .border(3.dp, Color.White, CircleShape)
                .padding(3.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.pokemon_number, pokemon.number),
                    color = LedRed,
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                )
                Text(
                    text = stringResource(R.string.level, pokemon.level),
                    color = LedYellow,
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                )
            }
            Text(
                text = pokemon.name,
                modifier = Modifier.padding(bottom = 6.dp),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TypeBadge(pokemon.mainType)
                Text(
                    text = pokemon.category,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.sp,
                )
            }
        }
        Icon(
            painter = painterResource(R.drawable.chevron_forward_24px),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}
