package personal.zaytiri.foodtracker.ui.overviewPage

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import personal.zaytiri.foodtracker.ui.theme.Turquoise

@Composable
fun PageTitle(
    text: String,
    imageId: Int? = null,
    iconDesc: String = ""
) {
    Row(
        Modifier
            .padding(top = 5.dp, start = 20.dp, bottom = 20.dp),
    ) {
        if (imageId != null) {
            Icon(
                painter = painterResource(id = imageId),
                contentDescription = iconDesc,
                modifier = Modifier.size(24.dp),
                tint = Turquoise
            )
        }
        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
        )
    }
}