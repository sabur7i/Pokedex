package com.pokedex.app.ui.list

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pokedex.app.R
import com.pokedex.app.ui.component.Led
import com.pokedex.app.ui.theme.LedGreen
import com.pokedex.app.ui.theme.LedRed
import com.pokedex.app.ui.theme.LedYellow
import com.pokedex.app.ui.theme.LensBlue
import com.pokedex.app.ui.theme.LensBorder
import com.pokedex.app.ui.theme.LensLight
import com.pokedex.app.ui.theme.PokedexRedDark

/** Tela 1: todos os Pokémon da Pokédex */
@Composable
fun HomeScreen(
    viewModel: PokemonListViewModel,
    onPokemonClick: (String) -> Unit,
    onRegisteredClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        // Topo da Pokédex: lente azul grande, as três luzes e o acesso aos registrados
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PokedexLens(Modifier.padding(end = 8.dp))
            Led(color = LedRed, size = 14.dp)
            Led(color = LedYellow, size = 14.dp)
            Led(color = LedGreen, size = 14.dp)
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onRegisteredClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PokedexRedDark,
                    contentColor = Color.White,
                ),
            ) {
                Text(stringResource(R.string.registered_title))
            }
        }
        Text(
            text = stringResource(R.string.app_name),
            modifier = Modifier.padding(horizontal = 16.dp),
            color = Color.White,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.home_subtitle),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            color = Color.White,
            fontSize = 13.sp,
        )
        // Linha escura que lembra a dobradiça da Pokédex
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(PokedexRedDark)
        )
        PokemonListContent(
            uiState = uiState,
            emptyMessage = stringResource(R.string.empty_list),
            onRetryClick = viewModel::load,
            onPokemonClick = onPokemonClick,
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),
        )
    }
}

/** Lente azul grande do topo da Pokédex: aro branco, vidro azul e um reflexo */
@Composable
private fun PokedexLens(modifier: Modifier = Modifier) {
    Canvas(modifier.size(72.dp)) {
        val glassRadius = size.minDimension / 2 - 5.dp.toPx()
        drawCircle(Color.White)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(LensLight, LensBlue),
                center = Offset(size.width * 0.38f, size.height * 0.38f),
                radius = 40.dp.toPx(),
            ),
            radius = glassRadius,
        )
        drawCircle(LensBorder, radius = glassRadius - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
        drawCircle(
            color = Color.White.copy(alpha = 0.8f),
            radius = 7.dp.toPx(),
            center = Offset(23.dp.toPx(), 23.dp.toPx()),
        )
    }
}
