package com.pokedex.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pokedex.app.R
import com.pokedex.app.ui.theme.BadgeText
import com.pokedex.app.ui.theme.JetBrainsMono
import com.pokedex.app.ui.theme.PokedexRed
import com.pokedex.app.ui.typeColor

/** Moldura cinza da tela, com o canto inferior esquerdo mais arredondado como na Pokédex do anime */
val BezelShape = RoundedCornerShape(
    topStart = 12.dp,
    topEnd = 12.dp,
    bottomEnd = 12.dp,
    bottomStart = 40.dp,
)

/** Luz redonda da Pokédex */
@Composable
fun Led(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .background(color, CircleShape)
    )
}

/** Os dois pontos vermelhos no topo da moldura */
@Composable
fun BezelLeds(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
    ) {
        Led(color = PokedexRed, size = 8.dp)
        Led(color = PokedexRed, size = 8.dp)
    }
}

/** Badge de um tipo ou de uma fraqueza, com a cor correspondente */
@Composable
fun TypeBadge(type: String, modifier: Modifier = Modifier) {
    Text(
        text = type.uppercase(),
        modifier = modifier
            .background(typeColor(type), RoundedCornerShape(13.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        color = BadgeText,
        fontFamily = JetBrainsMono,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(R.drawable.chevron_backward_24px),
            contentDescription = stringResource(R.string.back_action),
            tint = Color.White,
        )
    }
}
